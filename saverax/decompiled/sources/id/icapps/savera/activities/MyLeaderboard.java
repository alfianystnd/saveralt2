package id.icapps.savera.activities;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;
import id.icapps.savera.BuildConfig;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.LocalStorage;
import id.icapps.savera.activities.MyLeaderboard;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.devices.qhybrid.PackageConfigHelper;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.DailyTotals;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.DateTimeUtils;
import id.icapps.savera.util.FileUtils;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes5.dex */
public class MyLeaderboard extends Fragment {
    private static final String KEY_DATA_CLEARED_V1 = "data_cleared_v1";
    private static final String KEY_WEEKLY_HISTORY = "weekly_history";
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) MyLeaderboard.class);
    private static final String PREFS_DEBT_SLEEP = "DEBT_SLEEP_STORAGE";
    private static final int TARGET_SLEEP_MINUTES = 420;
    private static final int WEEKLY_RETENTION_DAYS = 7;
    private String employeeCode;
    private String employeeName;
    private final SimpleDateFormat keyDateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
    private final SimpleDateFormat labelDateFormat = new SimpleDateFormat("EEE, dd MMM", new Locale(PackageConfigHelper.DB_ID, "ID"));
    private ProgressBar listProgress;
    private LinearLayout listView;
    private LocalStorage localStorage;
    private TextView textAverage;
    private TextView textEmployeeName2;
    private TextView textEmployeeNik2;
    private TextView textPeriod;
    private TextView textRank;
    private TextView textTotal;

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes5.dex */
    public static class DebtSleepEntry {
        private String dateKey;
        private long debtMinutes;
        private long sleepMinutes;
        private long timestamp;

        private DebtSleepEntry() {
        }
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(C1661R.layout.my_leaderboard, container, false);
        this.textPeriod = (TextView) view.findViewById(C1661R.id.textPeriod);
        this.textTotal = (TextView) view.findViewById(C1661R.id.textTotal);
        this.textAverage = (TextView) view.findViewById(C1661R.id.textAverage);
        this.textRank = (TextView) view.findViewById(C1661R.id.textRank);
        this.listView = (LinearLayout) view.findViewById(C1661R.id.listView);
        this.listProgress = (ProgressBar) view.findViewById(C1661R.id.listProgress);
        this.textEmployeeName2 = (TextView) view.findViewById(C1661R.id.textEmployeeName2);
        this.textEmployeeNik2 = (TextView) view.findViewById(C1661R.id.textEmployeeNik2);
        this.localStorage = new LocalStorage(view.getContext());
        if (!this.localStorage.getEmployee().isEmpty() && !IzinActivity$$ExternalSyntheticBackport0.m445m(this.localStorage.getEmployee())) {
            try {
                JSONObject jsonEmployee = new JSONObject(this.localStorage.getEmployee());
                if (jsonEmployee.has("code") && !jsonEmployee.getString("code").equals(BuildConfig.GIT_HASH_SHORT)) {
                    this.employeeCode = jsonEmployee.getString("code");
                }
                if (jsonEmployee.has("fullname") && !jsonEmployee.getString("fullname").equals(BuildConfig.GIT_HASH_SHORT)) {
                    this.employeeName = jsonEmployee.getString("fullname");
                }
            } catch (JSONException e) {
                throw new RuntimeException(e);
            }
        }
        ImageButton btnBack = (ImageButton) view.findViewById(C1661R.id.btnBack);
        btnBack.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.MyLeaderboard.1
            static final /* synthetic */ boolean $assertionsDisabled = false;

            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                if (MyLeaderboard.this.getActivity() == null) {
                    throw new AssertionError();
                }
                ((HomeActivity) MyLeaderboard.this.getActivity()).changeViewPagerPostition(0);
            }
        });
        ImageButton btnShare = (ImageButton) view.findViewById(C1661R.id.btnShare);
        TextView textShareLabel = (TextView) view.findViewById(C1661R.id.textShareLabel);
        View shareContainer = view.findViewById(C1661R.id.shareContainer);
        View.OnClickListener shareListener = new View.OnClickListener() { // from class: id.icapps.savera.activities.MyLeaderboard.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                MyLeaderboard.this.take_share_screenshot(MyLeaderboard.this.getActivity(), true);
            }
        };
        btnShare.setOnClickListener(shareListener);
        textShareLabel.setOnClickListener(shareListener);
        shareContainer.setOnClickListener(shareListener);
        ImageButton btnDownload = (ImageButton) view.findViewById(C1661R.id.btnDownload);
        btnDownload.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.MyLeaderboard.3
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                MyLeaderboard.this.take_share_screenshot(MyLeaderboard.this.getActivity(), false);
            }
        });
        clearDebtSleepOnce();
        loadDebtSleep();
        return view;
    }

    private void clearDebtSleepOnce() {
        SharedPreferences prefs = requireContext().getSharedPreferences(PREFS_DEBT_SLEEP, 0);
        if (!prefs.getBoolean(KEY_DATA_CLEARED_V1, false)) {
            prefs.edit().remove(KEY_WEEKLY_HISTORY).putBoolean(KEY_DATA_CLEARED_V1, true).apply();
        }
    }

    private void loadDebtSleep() {
        this.listProgress.setVisibility(0);
        new Thread(new Runnable() { // from class: id.icapps.savera.activities.MyLeaderboard$$ExternalSyntheticLambda2
            @Override // java.lang.Runnable
            public final void run() {
                MyLeaderboard.this.m1148lambda$loadDebtSleep$1$idicappssaveraactivitiesMyLeaderboard();
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$loadDebtSleep$1$id-icapps-savera-activities-MyLeaderboard, reason: not valid java name */
    public /* synthetic */ void m1148lambda$loadDebtSleep$1$idicappssaveraactivitiesMyLeaderboard() {
        final List<DebtSleepEntry> entries = calculateWeeklyDebtSleepFromWearable();
        Activity activity = getActivity();
        if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
            activity.runOnUiThread(new Runnable() { // from class: id.icapps.savera.activities.MyLeaderboard$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    MyLeaderboard.this.m1147lambda$loadDebtSleep$0$idicappssaveraactivitiesMyLeaderboard(entries);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$loadDebtSleep$0$id-icapps-savera-activities-MyLeaderboard, reason: not valid java name */
    public /* synthetic */ void m1147lambda$loadDebtSleep$0$idicappssaveraactivitiesMyLeaderboard(List finalEntries) {
        renderDebtSleep(finalEntries);
        this.listProgress.setVisibility(8);
    }

    private List<DebtSleepEntry> calculateWeeklyDebtSleepFromWearable() {
        List<DebtSleepEntry> result = new ArrayList<>();
        GBDevice trackedDevice = resolveTrackedDevice();
        if (trackedDevice == null) {
            return result;
        }
        try {
            DBHandler dbHandler = GBApplication.acquireDB();
            try {
                Calendar base = Calendar.getInstance();
                for (int dayOffset = 0; dayOffset < 7; dayOffset++) {
                    Calendar day = (Calendar) base.clone();
                    day.add(6, -dayOffset);
                    DailyTotals totals = DailyTotals.getDailyTotalsForDevice(trackedDevice, day, dbHandler);
                    long sleepMinutes = Math.max(0L, totals.getSleep());
                    if (sleepMinutes > 0) {
                        DebtSleepEntry entry = new DebtSleepEntry();
                        entry.timestamp = day.getTimeInMillis();
                        entry.dateKey = this.keyDateFormat.format(day.getTime());
                        entry.sleepMinutes = sleepMinutes;
                        entry.debtMinutes = Math.max(0L, 420 - sleepMinutes);
                        result.add(entry);
                    }
                }
                if (dbHandler != null) {
                    dbHandler.close();
                }
            } finally {
            }
        } catch (Exception e) {
            LOG.warn("Failed to calculate weekly debt sleep", (Throwable) e);
        }
        sortEntriesDesc(result);
        return result;
    }

    private GBDevice resolveTrackedDevice() {
        List<GBDevice> devices = GBApplication.app().getDeviceManager().getDevices();
        for (GBDevice device : devices) {
            if (device != null && device.getDeviceCoordinator().supportsActivityTracking()) {
                return device;
            }
        }
        return null;
    }

    private void renderDebtSleep(List<DebtSleepEntry> entries) {
        this.textPeriod.setText("Debt Sleep - 7 Hari");
        String str = "-";
        String nameVal = (this.employeeName == null || this.employeeName.isEmpty()) ? "-" : this.employeeName;
        String str2 = "NIK: ";
        String nikVal = "NIK: " + ((this.employeeCode == null || this.employeeCode.isEmpty()) ? "-" : this.employeeCode);
        this.textEmployeeName2.setText(nameVal);
        this.textEmployeeNik2.setText(nikVal);
        long totalDebt = 0;
        long totalSleep = 0;
        for (DebtSleepEntry entry : entries) {
            totalDebt += entry.debtMinutes;
            totalSleep += entry.sleepMinutes;
        }
        long avgSleep = entries.isEmpty() ? 0L : totalSleep / entries.size();
        this.textTotal.setText(formatMinutes(totalDebt));
        this.textAverage.setText(formatMinutes(avgSleep));
        this.textRank.setText("Target 7 jam/hari - Data " + entries.size() + "/7 hari");
        this.listView.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(getContext());
        if (entries.isEmpty()) {
            TextView empty = new TextView(getContext());
            empty.setText("Belum ada data tidur wearable untuk 7 hari terakhir.");
            empty.setTextColor(-9735552);
            empty.setTextSize(12.0f);
            this.listView.addView(empty);
            return;
        }
        for (DebtSleepEntry entry2 : entries) {
            String nameVal2 = nameVal;
            View itemView = inflater.inflate(C1661R.layout.my_debt_sleep_item, (ViewGroup) this.listView, false);
            TextView textDate = (TextView) itemView.findViewById(C1661R.id.textDebtDate);
            TextView textSleep = (TextView) itemView.findViewById(C1661R.id.textDebtSleep);
            String str3 = str;
            TextView textDebt = (TextView) itemView.findViewById(C1661R.id.textDebtValue);
            String nikVal2 = nikVal;
            TextView textItemName = (TextView) itemView.findViewById(C1661R.id.textDebtEmployeeName);
            long totalDebt2 = totalDebt;
            TextView textItemNik = (TextView) itemView.findViewById(C1661R.id.textDebtEmployeeNik);
            Calendar date = Calendar.getInstance();
            long totalSleep2 = totalSleep;
            long totalSleep3 = entry2.timestamp;
            date.setTimeInMillis(totalSleep3);
            textDate.setText(this.labelDateFormat.format(date.getTime()));
            textItemName.setText((this.employeeName == null || this.employeeName.isEmpty()) ? str3 : this.employeeName);
            textItemNik.setText(str2 + ((this.employeeCode == null || this.employeeCode.isEmpty()) ? str3 : this.employeeCode));
            textSleep.setText("Tidur: " + formatMinutes(entry2.sleepMinutes));
            textDebt.setText("Hutang: " + formatMinutes(entry2.debtMinutes));
            this.listView.addView(itemView);
            str2 = str2;
            nameVal = nameVal2;
            str = str3;
            nikVal = nikVal2;
            totalDebt = totalDebt2;
            totalSleep = totalSleep2;
        }
    }

    private String formatMinutes(long minutes) {
        long safeMinutes = Math.max(0L, minutes);
        long hours = safeMinutes / 60;
        long mins = safeMinutes % 60;
        if (hours <= 0) {
            return mins + " menit";
        }
        if (mins != 0) {
            return hours + " jam " + mins + " menit";
        }
        return hours + " jam";
    }

    private void sortEntriesDesc(List<DebtSleepEntry> entries) {
        Collections.sort(entries, new Comparator() { // from class: id.icapps.savera.activities.MyLeaderboard$$ExternalSyntheticLambda0
            @Override // java.util.Comparator
            public final int compare(Object obj, Object obj2) {
                int compare;
                compare = Long.compare(((MyLeaderboard.DebtSleepEntry) obj2).timestamp, ((MyLeaderboard.DebtSleepEntry) obj).timestamp);
                return compare;
            }
        });
    }

    /* JADX WARN: Removed duplicated region for block: B:40:0x00db  */
    /* JADX WARN: Removed duplicated region for block: B:42:0x00e9  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private java.util.List<id.icapps.savera.activities.MyLeaderboard.DebtSleepEntry> readWeeklyDebtSleepFromLocal() {
        /*
            Method dump skipped, instructions count: 237
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: id.icapps.savera.activities.MyLeaderboard.readWeeklyDebtSleepFromLocal():java.util.List");
    }

    private void storeWeeklyDebtSleep(List<DebtSleepEntry> entries) {
        Context context = getContext();
        if (context == null) {
            return;
        }
        sortEntriesDesc(entries);
        List<DebtSleepEntry> limitedEntries = entries;
        if (entries.size() > 7) {
            limitedEntries = new ArrayList(entries.subList(0, 7));
        }
        JSONArray array = new JSONArray();
        for (DebtSleepEntry entry : limitedEntries) {
            JSONObject item = new JSONObject();
            try {
                item.put("date", entry.dateKey);
                item.put("timestamp", entry.timestamp);
                item.put("sleep_minutes", entry.sleepMinutes);
                item.put("debt_minutes", entry.debtMinutes);
                array.put(item);
            } catch (JSONException e) {
            }
        }
        SharedPreferences prefs = context.getSharedPreferences(PREFS_DEBT_SLEEP, 0);
        prefs.edit().putString(KEY_WEEKLY_HISTORY, array.toString()).apply();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void take_share_screenshot(Context context, boolean share) {
        LinearLayout layout = (LinearLayout) getView().findViewById(C1661R.id.my_leaderboard);
        LinearLayout layoutInner = (LinearLayout) getView().findViewById(C1661R.id.my_leaderboard_inner);
        int width = layoutInner.getWidth();
        int height = layout.getHeight();
        Bitmap screenShot = getScreenShot(layoutInner, width, height, context);
        String fileName = FileUtils.makeValidFileName("Screenshot-DebtSleep-" + DateTimeUtils.formatIso8601(new Date(Calendar.getInstance().getTimeInMillis())) + ".png");
        try {
            File targetFile = new File(FileUtils.getExternalFilesDir(), fileName);
            FileOutputStream fOut = new FileOutputStream(targetFile);
            screenShot.compress(Bitmap.CompressFormat.PNG, 85, fOut);
            fOut.flush();
            fOut.close();
            if (share) {
                shareScreenshot(targetFile, context);
            }
            C2505GB.toast(getActivity(), "Screenshot saved", 1, 1);
        } catch (IOException e) {
            LOG.error("Error getting screenshot", (Throwable) e);
        }
    }

    private void shareScreenshot(File targetFile, Context context) {
        Uri contentUri = FileProvider.getUriForFile(context, context.getApplicationContext().getPackageName() + ".screenshot_provider", targetFile);
        getActivity().grantUriPermission(context.getApplicationContext().getPackageName(), contentUri, 3);
        Intent sharingIntent = new Intent("android.intent.action.SEND");
        sharingIntent.addFlags(1);
        sharingIntent.setType("image/*");
        String shareBody = this.textPeriod.getText().toString() + " - " + this.employeeCode + " - " + this.employeeName;
        sharingIntent.putExtra("android.intent.extra.SUBJECT", getString(C1661R.string.step_streaks_achievements_sharing_title));
        sharingIntent.putExtra("android.intent.extra.TEXT", shareBody);
        sharingIntent.putExtra("android.intent.extra.STREAM", contentUri);
        try {
            startActivity(Intent.createChooser(sharingIntent, "Share via"));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(context, C1661R.string.activity_error_no_app_for_png, 1).show();
        }
    }

    private static Bitmap getScreenShot(View view, int width, int height, Context context) {
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        canvas.drawColor(GBApplication.getWindowBackgroundColor(context));
        view.draw(canvas);
        return bitmap;
    }
}
