package id.icapps.savera.util;

import android.app.Activity;
import android.app.AppOpsManager;
import android.app.usage.UsageEvents;
import android.app.usage.UsageStats;
import android.app.usage.UsageStatsManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.os.Build;
import android.os.Process;
import android.provider.Settings;
import android.widget.Toast;

import androidx.core.content.FileProvider;

import java.io.File;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Comparator;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import id.icapps.savera.GBException;

public final class ScreenTimeReportExporter {
    private static final float PAGE_WIDTH = 595f;
    private static final float PAGE_HEIGHT = 842f;
    private static final float MARGIN = 32f;
    private static final float LINE_HEIGHT = 15f;

    private ScreenTimeReportExporter() {
    }

    public static void exportTodayScreenTimePdf(final Activity activity) {
        try {
            if (!hasUsageStatsPermission(activity)) {
                activity.startActivity(new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS));
                GB.toast(activity, "Aktifkan Akses Penggunaan untuk Savera", Toast.LENGTH_LONG, GB.WARN);
                return;
            }

            final UsageStatsManager usageStatsManager = (UsageStatsManager) activity.getSystemService(Context.USAGE_STATS_SERVICE);
            if (usageStatsManager == null) {
                GB.toast(activity, "UsageStats tidak tersedia", Toast.LENGTH_SHORT, GB.WARN);
                return;
            }

            final Calendar todayStart = Calendar.getInstance();
            todayStart.set(Calendar.HOUR_OF_DAY, 0);
            todayStart.set(Calendar.MINUTE, 0);
            todayStart.set(Calendar.SECOND, 0);
            todayStart.set(Calendar.MILLISECOND, 0);
            final long todayStartMs = todayStart.getTimeInMillis();
            final Calendar yesterdayStart = (Calendar) todayStart.clone();
            yesterdayStart.add(Calendar.DAY_OF_YEAR, -1);
            final long yesterdayStartMs = yesterdayStart.getTimeInMillis();
            final long endMs = System.currentTimeMillis();

            final ReportData todayData = buildReportData(activity, usageStatsManager, todayStartMs, endMs);
            final ReportData yesterdayData = buildReportData(activity, usageStatsManager, yesterdayStartMs, todayStartMs);

            if (isEmpty(todayData) && isEmpty(yesterdayData)) {
                activity.startActivity(new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS));
                GB.toast(activity, "Data screen time belum tersedia. Cek Akses Penggunaan.", Toast.LENGTH_LONG, GB.WARN);
                return;
            }

            final List<DailyReportSection> sections = new ArrayList<>();
            sections.add(new DailyReportSection("Hari Ini",
                    new SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(new Date(todayStartMs)),
                    todayData));
            sections.add(new DailyReportSection("Kemarin",
                    new SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(new Date(yesterdayStartMs)),
                    yesterdayData));

            final File reportDir = new File(activity.getExternalFilesDir(null), "reports");
            if (!reportDir.exists() && !reportDir.mkdirs()) {
                throw new GBException("Gagal membuat folder report");
            }
            final String date = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
            final File file = new File(reportDir, "ScreenTime_" + date + ".pdf");
            writeScreenTimePdf(activity, file, sections);
            sharePdf(activity, file);
        } catch (Exception e) {
            GB.toast(activity, "Gagal export PDF screen time", Toast.LENGTH_LONG, GB.ERROR);
        }
    }

    private static boolean isEmpty(final ReportData data) {
        return data.totalForegroundMs <= 0L && data.sessions.isEmpty() && data.appTotals.isEmpty();
    }

    private static ReportData buildReportData(final Context context,
                                              final UsageStatsManager usageStatsManager,
                                              final long startMs,
                                              final long endMs) {
        final PackageManager packageManager = context.getPackageManager();
        final List<Session> sessions = new ArrayList<>();
        final Map<String, Long> appTotals = new HashMap<>();

        final UsageEvents events = usageStatsManager.queryEvents(startMs, endMs);
        final UsageEvents.Event event = new UsageEvents.Event();
        final Map<String, Long> activeByPackage = new HashMap<>();
        while (events != null && events.hasNextEvent()) {
            events.getNextEvent(event);
            final String pkg = event.getPackageName();
            if (pkg == null || pkg.equals(context.getPackageName())) {
                continue;
            }
            final int type = event.getEventType();
            if (isForegroundEvent(type)) {
                activeByPackage.put(pkg, event.getTimeStamp());
            } else if (isBackgroundEvent(type)) {
                final Long activeStart = activeByPackage.remove(pkg);
                if (activeStart != null && event.getTimeStamp() > activeStart) {
                    final long duration = event.getTimeStamp() - activeStart;
                    sessions.add(new Session(activeStart, event.getTimeStamp(), pkg, resolveAppLabel(packageManager, pkg)));
                    appTotals.put(pkg, appTotals.getOrDefault(pkg, 0L) + duration);
                }
            }
        }

        for (Map.Entry<String, Long> entry : activeByPackage.entrySet()) {
            final long start = entry.getValue();
            if (endMs > start) {
                final long duration = endMs - start;
                final String pkg = entry.getKey();
                sessions.add(new Session(start, endMs, pkg, resolveAppLabel(packageManager, pkg)));
                appTotals.put(pkg, appTotals.getOrDefault(pkg, 0L) + duration);
            }
        }

        final List<UsageStats> usageStatsList = usageStatsManager.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, startMs, endMs);
        if (usageStatsList != null) {
            for (UsageStats stats : usageStatsList) {
                if (stats == null || stats.getPackageName() == null || stats.getPackageName().equals(context.getPackageName())) {
                    continue;
                }
                final long duration = Math.max(0L, stats.getTotalTimeInForeground());
                if (duration <= 0L) {
                    continue;
                }
                final String pkg = stats.getPackageName();
                final long existing = appTotals.getOrDefault(pkg, 0L);
                if (duration > existing) {
                    appTotals.put(pkg, duration);
                }
            }
        }

        sessions.sort(Comparator.comparingLong(a -> a.startMs));

        long totalForegroundMs = 0L;
        for (Long value : appTotals.values()) {
            totalForegroundMs += value;
        }
        if (totalForegroundMs <= 0L) {
            for (Session session : sessions) {
                totalForegroundMs += session.endMs - session.startMs;
            }
        }

        final List<AppUsage> sortedApps = new ArrayList<>();
        for (Map.Entry<String, Long> entry : appTotals.entrySet()) {
            sortedApps.add(new AppUsage(entry.getKey(), resolveAppLabel(packageManager, entry.getKey()), entry.getValue()));
        }
        sortedApps.sort((a, b) -> Long.compare(b.durationMs, a.durationMs));

        return new ReportData(totalForegroundMs, sessions, sortedApps);
    }

    private static boolean isForegroundEvent(final int type) {
        if (type == UsageEvents.Event.MOVE_TO_FOREGROUND) {
            return true;
        }
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && type == UsageEvents.Event.ACTIVITY_RESUMED;
    }

    private static boolean isBackgroundEvent(final int type) {
        if (type == UsageEvents.Event.MOVE_TO_BACKGROUND) {
            return true;
        }
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
                && (type == UsageEvents.Event.ACTIVITY_PAUSED || type == UsageEvents.Event.ACTIVITY_STOPPED);
    }

    private static String resolveAppLabel(final PackageManager packageManager, final String packageName) {
        try {
            final ApplicationInfo appInfo = packageManager.getApplicationInfo(packageName, 0);
            final CharSequence label = packageManager.getApplicationLabel(appInfo);
            if (label != null && label.length() > 0) {
                return label.toString();
            }
        } catch (Exception ignored) {
        }
        return packageName;
    }

    private static void writeScreenTimePdf(final Context context, final File file, final List<DailyReportSection> sections) throws Exception {
        final PdfDocument pdfDocument = new PdfDocument();
        final Paint titlePaint = new Paint();
        titlePaint.setColor(Color.BLACK);
        titlePaint.setTextSize(18f);
        titlePaint.setFakeBoldText(true);

        final Paint bodyPaint = new Paint();
        bodyPaint.setColor(Color.DKGRAY);
        bodyPaint.setTextSize(11f);

        final Paint sectionPaint = new Paint(bodyPaint);
        sectionPaint.setTextSize(12f);
        sectionPaint.setFakeBoldText(true);

        final List<String> lines = new ArrayList<>();
        for (DailyReportSection section : sections) {
            final ReportData reportData = section.data;
            lines.add(section.label + " (" + section.dateLabel + ")");
            lines.add("Total screen time: " + formatDuration(reportData.totalForegroundMs));
            lines.add("Jumlah aplikasi aktif: " + reportData.appTotals.size());
            lines.add("");
            lines.add("Durasi Penggunaan per Aplikasi:");
            if (reportData.appTotals.isEmpty()) {
                lines.add("- Tidak ada data aplikasi.");
            } else {
                for (int i = 0; i < reportData.appTotals.size(); i++) {
                    final AppUsage usage = reportData.appTotals.get(i);
                    lines.add((i + 1) + ". " + usage.appLabel + " = " + formatDuration(usage.durationMs));
                }
            }
            lines.add("");
            lines.add("Ringkasan Jam Penggunaan per Aplikasi:");
            appendPerAppCompactLines(lines, reportData.sessions);
            lines.add("");
        }

        int pageNumber = 1;
        PdfDocument.Page page = pdfDocument.startPage(new PdfDocument.PageInfo.Builder((int) PAGE_WIDTH, (int) PAGE_HEIGHT, pageNumber).create());
        Canvas canvas = page.getCanvas();
        float y = MARGIN;
        canvas.drawText("Laporan Screen Time Harian", MARGIN, y, titlePaint);
        y += 24f;

        for (String line : lines) {
            if (y > PAGE_HEIGHT - MARGIN) {
                pdfDocument.finishPage(page);
                pageNumber++;
                page = pdfDocument.startPage(new PdfDocument.PageInfo.Builder((int) PAGE_WIDTH, (int) PAGE_HEIGHT, pageNumber).create());
                canvas = page.getCanvas();
                y = MARGIN;
                canvas.drawText("Laporan Screen Time Harian (lanjutan)", MARGIN, y, titlePaint);
                y += 24f;
            }
            final Paint paint = (line.endsWith(":") && !line.startsWith("-")) ? sectionPaint : bodyPaint;
            canvas.drawText(clipLine(line), MARGIN, y, paint);
            y += LINE_HEIGHT;
        }

        pdfDocument.finishPage(page);
        try (FileOutputStream fos = new FileOutputStream(file)) {
            pdfDocument.writeTo(fos);
        }
        pdfDocument.close();
    }

    private static String clipLine(final String value) {
        if (value == null) {
            return "";
        }
        if (value.length() <= 110) {
            return value;
        }
        return value.substring(0, 107) + "...";
    }

    private static void appendPerAppCompactLines(final List<String> lines, final List<Session> sessions) {
        if (sessions.isEmpty()) {
            lines.add("- Tidak ada sesi penggunaan terdeteksi.");
            return;
        }
        final Map<String, List<Session>> byApp = new LinkedHashMap<>();
        for (Session session : sessions) {
            final String key = session.appLabel + "||" + session.packageName;
            byApp.computeIfAbsent(key, k -> new ArrayList<>()).add(session);
        }

        int appIndex = 1;
        for (Map.Entry<String, List<Session>> entry : byApp.entrySet()) {
            final String[] split = entry.getKey().split("\\|\\|", 2);
            final String appLabel = split[0];
            final List<Session> appSessions = entry.getValue();
            appSessions.sort(Comparator.comparingLong(s -> s.startMs));

            long totalMs = 0L;
            long earliestStart = Long.MAX_VALUE;
            long latestEnd = 0L;
            for (Session s : appSessions) {
                final long duration = Math.max(0L, s.endMs - s.startMs);
                totalMs += duration;
                if (s.startMs < earliestStart) {
                    earliestStart = s.startMs;
                }
                if (s.endMs > latestEnd) {
                    latestEnd = s.endMs;
                }
            }
            lines.add(appIndex + ". " + appLabel + ": " + formatDuration(totalMs)
                    + ", jam " + formatTime(earliestStart) + "-" + formatTime(latestEnd));
            appIndex++;
        }
    }

    private static void sharePdf(final Context context, final File file) {
        final String authority = context.getPackageName() + ".screenshot_provider";
        final Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("application/pdf");
        intent.putExtra(Intent.EXTRA_STREAM, FileProvider.getUriForFile(context, authority, file));
        intent.putExtra(Intent.EXTRA_SUBJECT, "Laporan Screen Time Harian");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        context.startActivity(Intent.createChooser(intent, "Bagikan PDF"));
    }

    private static String formatTime(final long millis) {
        return new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date(millis));
    }

    private static String formatDuration(final long millis) {
        long totalMinutes = Math.max(0L, millis / 60000L);
        long h = totalMinutes / 60L;
        long m = totalMinutes % 60L;
        return h + "j " + m + "m";
    }

    private static boolean hasUsageStatsPermission(final Context context) {
        final AppOpsManager appOps = (AppOpsManager) context.getSystemService(Context.APP_OPS_SERVICE);
        if (appOps == null) {
            return false;
        }
        final int mode = appOps.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.getPackageName());
        if (mode == AppOpsManager.MODE_ALLOWED) {
            return true;
        }
        if (mode == AppOpsManager.MODE_DEFAULT) {
            return context.checkCallingOrSelfPermission(android.Manifest.permission.PACKAGE_USAGE_STATS) == PackageManager.PERMISSION_GRANTED;
        }
        return false;
    }

    private static final class ReportData {
        final long totalForegroundMs;
        final List<Session> sessions;
        final List<AppUsage> appTotals;

        ReportData(final long totalForegroundMs, final List<Session> sessions, final List<AppUsage> appTotals) {
            this.totalForegroundMs = totalForegroundMs;
            this.sessions = sessions;
            this.appTotals = appTotals;
        }
    }

    private static final class Session {
        final long startMs;
        final long endMs;
        final String packageName;
        final String appLabel;

        Session(final long startMs, final long endMs, final String packageName, final String appLabel) {
            this.startMs = startMs;
            this.endMs = endMs;
            this.packageName = packageName;
            this.appLabel = appLabel;
        }
    }

    private static final class AppUsage {
        final String packageName;
        final String appLabel;
        final long durationMs;

        AppUsage(final String packageName, final String appLabel, final long durationMs) {
            this.packageName = packageName;
            this.appLabel = appLabel;
            this.durationMs = durationMs;
        }
    }

    private static final class DailyReportSection {
        final String label;
        final String dateLabel;
        final ReportData data;

        DailyReportSection(final String label, final String dateLabel, final ReportData data) {
            this.label = label;
            this.dateLabel = dateLabel;
            this.data = data;
        }
    }
}
