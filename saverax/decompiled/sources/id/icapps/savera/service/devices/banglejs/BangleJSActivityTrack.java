package id.icapps.savera.service.devices.banglejs;

import android.content.Context;
import android.content.SharedPreferences;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.devices.banglejs.BangleJSActivityPoint;
import id.icapps.savera.devices.banglejs.BangleJSWorkoutParser;
import id.icapps.savera.devices.qhybrid.PackageConfigHelper;
import id.icapps.savera.entities.BaseActivitySummary;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.Device;
import id.icapps.savera.entities.User;
import id.icapps.savera.export.ActivityTrackExporter;
import id.icapps.savera.export.GPXExporter;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivityKind;
import id.icapps.savera.model.ActivitySummaryData;
import id.icapps.savera.model.ActivitySummaryEntries;
import id.icapps.savera.model.ActivityTrack;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.FileUtils;
import java.io.File;
import java.io.IOException;
import java.util.Calendar;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Timer;
import java.util.TimerTask;
import no.nordicsemi.android.dfu.DfuServiceInitiator;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes9.dex */
class BangleJSActivityTrack {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) BangleJSActivityTrack.class);
    private static int lastPacketCount = -1;
    private static Timer timeout;
    private static TimerTask timeoutTask;
    private static JSONArray tracksList;

    BangleJSActivityTrack() {
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static JSONObject compileTracksListRequest(GBDevice device, Context context) {
        stopAndRestartTimeout(device, context);
        signalFetchingStarted(device, context);
        String lastSyncedID = getLatestFetchedRecorderLog(device);
        JSONObject o = new JSONObject();
        try {
            o.put("t", "listRecs");
            o.put(PackageConfigHelper.DB_ID, lastSyncedID);
        } catch (JSONException e) {
            LOG.error("JSONException: " + e.getLocalizedMessage());
        }
        return o;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static JSONObject handleActTrksList(JSONObject json, GBDevice device, Context context) throws JSONException {
        stopAndRestartTimeout(device, context);
        tracksList = json.getJSONArray("list");
        LOG.debug("trksList says hi!");
        LOG.info("New recorder logs since last fetch: " + String.valueOf(tracksList));
        if (tracksList.length() == 0) {
            signalFetchingEnded(device, context);
            return null;
        }
        JSONObject requestTrackObj = compileTrackRequest(tracksList.getString(0), Boolean.valueOf(1 == tracksList.length()));
        tracksList.remove(0);
        return requestTrackObj;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static JSONObject handleActTrk(JSONObject json, GBDevice device, Context context) throws JSONException {
        int currPacketCount;
        stopAndRestartTimeout(device, context);
        JSONObject stopObj = new JSONObject().put("t", "fetchRec").put(PackageConfigHelper.DB_ID, "stop");
        if (!json.has("cnt")) {
            currPacketCount = 0;
        } else {
            currPacketCount = json.getInt("cnt");
        }
        if (currPacketCount != lastPacketCount + 1) {
            LOG.error("Activity Track Packets came out of order - aborting.");
            LOG.debug("packetCount Aborting: " + lastPacketCount);
            signalFetchingEnded(device, context);
            stopTimeoutTask();
            return stopObj;
        }
        LOG.debug("actTrk says hi!");
        String log = json.getString("log");
        LOG.debug(log);
        String filename = "recorder.log" + log + ".csv";
        try {
            File dir = new File(FileUtils.getExternalFilesDir() + "/" + FileUtils.makeValidFileName(device.getName()));
            if (!dir.isDirectory() && !dir.mkdir()) {
                throw new IOException("Cannot create device specific directory for " + device.getName());
            }
            if (!json.has("lines")) {
                setLatestFetchedRecorderLog(log, device);
                parseFetchedRecorderCSV(dir, filename, log, device, context);
                if (tracksList.length() == 0) {
                    signalFetchingEnded(device, context);
                    LOG.debug("packetCount reset1: " + lastPacketCount);
                    return null;
                }
                JSONObject returnObj = compileTrackRequest(tracksList.getString(0), Boolean.valueOf(1 == tracksList.length()));
                tracksList.remove(0);
                resetPacketCount();
                LOG.debug("packetCount reset2: " + lastPacketCount);
                return returnObj;
            }
            String lines = json.getString("lines");
            LOG.debug(lines);
            writeToRecorderCSV(lines, dir, filename);
            lastPacketCount++;
            LOG.debug("packetCount continue: " + lastPacketCount);
            return null;
        } catch (IOException e) {
            LOG.error("Failed at getting external files directory with error: " + e);
            resetPacketCount();
            return null;
        }
    }

    private static void parseFetchedRecorderCSV(File dir, String filename, String log, GBDevice device, Context context) {
        BaseActivitySummary summary;
        List<BangleJSActivityPoint> banglePoints;
        ActivityKind activityKind;
        ActivityTrack track;
        boolean hasGPXReading;
        ActivityTrackExporter exporter;
        String trackType;
        String fileName;
        File dir2;
        DBHandler dbHandler;
        stopTimeoutTask();
        File inputFile = new File(dir, filename);
        try {
            summary = new BaseActivitySummary();
            banglePoints = BangleJSActivityPoint.fromCsv(inputFile);
        } catch (IOException e) {
            e = e;
            LOG.error("IOException when parsing fetched CSV: " + e);
            stopAndRestartTimeout(device, context);
        }
        if (banglePoints != null && !banglePoints.isEmpty()) {
            Date startTime = new Date(banglePoints.get(0).getTime());
            Date endTime = new Date(banglePoints.get(banglePoints.size() - 1).getTime());
            summary.setName(log);
            summary.setStartTime(startTime);
            summary.setEndTime(endTime);
            ActivitySummaryData summaryData = BangleJSWorkoutParser.dataFromPoints(banglePoints);
            summary.setSummaryData(summaryData.toString());
            double speedAvg = summaryData.getNumber(ActivitySummaryEntries.SPEED_AVG, -1).doubleValue();
            try {
                if (speedAvg >= 10.0d) {
                    activityKind = ActivityKind.ACTIVITY;
                } else if (speedAvg >= 3.0d) {
                    activityKind = ActivityKind.RUNNING;
                } else if (speedAvg >= 0.0d) {
                    activityKind = ActivityKind.WALKING;
                } else {
                    ActivityKind activityKind2 = ActivityKind.ACTIVITY;
                    activityKind = activityKind2;
                }
                summary.setActivityKind(activityKind.getCode());
                summary.setRawDetailsPath(String.valueOf(inputFile));
                track = new ActivityTrack();
                track.startNewSegment();
                track.setBaseTime(startTime);
                track.setName(log);
                try {
                    try {
                        dbHandler = GBApplication.acquireDB();
                    } catch (Exception ex) {
                        C2505GB.toast(context, "Error setting user for activity track.", 1, 3, ex);
                    }
                    try {
                        DaoSession session = dbHandler.getDaoSession();
                        Device deviceDB = DBHelper.getDevice(device, session);
                        User user = DBHelper.getUser(session);
                        track.setDevice(deviceDB);
                        track.setUser(user);
                        if (dbHandler != null) {
                            dbHandler.close();
                        }
                        hasGPXReading = summaryData.has(ActivitySummaryEntries.INTERNAL_HAS_GPS);
                        summaryData.has(ActivitySummaryEntries.HR_AVG);
                        Iterator<BangleJSActivityPoint> it = banglePoints.iterator();
                        while (it.hasNext()) {
                            BangleJSActivityPoint banglePoint = it.next();
                            Iterator<BangleJSActivityPoint> it2 = it;
                            track.addTrackPoint(banglePoint.toActivityPoint());
                            it = it2;
                        }
                        exporter = new GPXExporter();
                        switch (ActivityKind.fromCode(summary.getActivityKind())) {
                            case CYCLING:
                                String trackType2 = context.getString(C1661R.string.activity_type_biking);
                                trackType = trackType2;
                                break;
                            case RUNNING:
                                String trackType3 = context.getString(C1661R.string.activity_type_running);
                                trackType = trackType3;
                                break;
                            case WALKING:
                                String trackType4 = context.getString(C1661R.string.activity_type_walking);
                                trackType = trackType4;
                                break;
                            case HIKING:
                                String trackType5 = context.getString(C1661R.string.activity_type_hiking);
                                trackType = trackType5;
                                break;
                            case CLIMBING:
                                String trackType6 = context.getString(C1661R.string.activity_type_climbing);
                                trackType = trackType6;
                                break;
                            case SWIMMING:
                                trackType = context.getString(C1661R.string.activity_type_swimming);
                                break;
                            default:
                                trackType = "track";
                                break;
                        }
                        fileName = FileUtils.makeValidFileName("saverawatch-" + trackType.toLowerCase() + "-" + summary.getName() + ".gpx");
                        try {
                            dir2 = new File(FileUtils.getExternalFilesDir() + "/" + FileUtils.makeValidFileName(device.getName()));
                        } catch (IOException e2) {
                            e = e2;
                        }
                    } finally {
                    }
                } catch (IOException e3) {
                    e = e3;
                    LOG.error("IOException when parsing fetched CSV: " + e);
                    stopAndRestartTimeout(device, context);
                }
            } catch (IOException e4) {
                e = e4;
            }
            try {
                File targetFile = new File(dir2, fileName);
                if (hasGPXReading) {
                    try {
                        exporter.performExport(track, targetFile);
                        summary.setGpxTrack(targetFile.getAbsolutePath());
                    } catch (ActivityTrackExporter.GPXTrackEmptyException ex2) {
                        C2505GB.toast(context, "This activity does not contain GPX tracks.", 1, 3, ex2);
                    }
                }
                try {
                    dbHandler = GBApplication.acquireDB();
                } catch (Exception ex3) {
                    C2505GB.toast(context, "Error saving activity summary", 1, 3, ex3);
                }
            } catch (IOException e5) {
                e = e5;
                LOG.error("IOException when parsing fetched CSV: " + e);
                stopAndRestartTimeout(device, context);
            }
            try {
                DaoSession session2 = dbHandler.getDaoSession();
                Device deviceDB2 = DBHelper.getDevice(device, session2);
                User user2 = DBHelper.getUser(session2);
                summary.setDevice(deviceDB2);
                summary.setUser(user2);
                session2.getBaseActivitySummaryDao().insertOrReplace(summary);
                if (dbHandler != null) {
                    dbHandler.close();
                }
                LOG.debug("Activity track:\n" + track.getSegments());
                stopAndRestartTimeout(device, context);
            } finally {
            }
        }
    }

    private static void resetPacketCount() {
        lastPacketCount = -1;
    }

    private static JSONObject compileTrackRequest(String id2, Boolean isLastId) {
        JSONObject o = new JSONObject();
        try {
            o.put("t", "fetchRec");
            o.put(PackageConfigHelper.DB_ID, id2);
            o.put("last", String.valueOf(isLastId));
        } catch (JSONException e) {
            LOG.error("JSONException: " + e.getLocalizedMessage());
        }
        return o;
    }

    private static void signalFetchingStarted(GBDevice device, Context context) {
        C2505GB.updateTransferNotification(context.getString(C1661R.string.activity_detail_start_label) + " : " + context.getString(C1661R.string.busy_task_fetch_sports_details), "", true, 0, context);
        device.setBusyTask(context.getString(C1661R.string.busy_task_fetch_sports_details));
        C2505GB.toast(context.getString(C1661R.string.activity_detail_start_label) + " : " + context.getString(C1661R.string.busy_task_fetch_sports_details), 0, 1);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void signalFetchingEnded(GBDevice device, Context context) {
        stopTimeoutTask();
        resetPacketCount();
        device.unsetBusyTask();
        device.sendDeviceUpdateIntent(context);
        C2505GB.signalActivityDataFinish(device);
        C2505GB.updateTransferNotification(null, "", false, 100, context);
        C2505GB.toast(context.getString(C1661R.string.activity_detail_end_label) + " : " + context.getString(C1661R.string.busy_task_fetch_sports_details), 0, 1);
    }

    private static void startTimeout(GBDevice device, Context context) {
        timeout = new Timer();
        initializeTimeoutTask(device, context);
        timeout.schedule(timeoutTask, DfuServiceInitiator.DEFAULT_SCAN_TIMEOUT);
    }

    private static void stopTimeoutTask() {
        if (timeout != null) {
            timeout.cancel();
            timeout = null;
        }
    }

    private static void initializeTimeoutTask(final GBDevice device, final Context context) {
        timeoutTask = new TimerTask() { // from class: id.icapps.savera.service.devices.banglejs.BangleJSActivityTrack.1
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                BangleJSActivityTrack.signalFetchingEnded(GBDevice.this, context);
                BangleJSActivityTrack.LOG.warn(context.getString(C1661R.string.busy_task_fetch_sports_details_interrupted));
                C2505GB.toast(context.getString(C1661R.string.busy_task_fetch_sports_details_interrupted), 1, 1);
            }
        };
    }

    private static void stopAndRestartTimeout(GBDevice device, Context context) {
        stopTimeoutTask();
        startTimeout(device, context);
    }

    private static String getLatestFetchedRecorderLog(GBDevice device) {
        String lastSyncedId = GBApplication.getDeviceSpecificSharedPrefs(device.getAddress()).getString("lastSportsActivityIdBangleJS", "19700101a");
        LOG.debug("lastSyncedId: " + lastSyncedId);
        long lastSportsActivityTimeMillis = GBApplication.getDeviceSpecificSharedPrefs(device.getAddress()).getLong("lastSportsActivityTimeMillis", 0L);
        LOG.debug("lastSportsActivityTimeMillis: " + lastSportsActivityTimeMillis);
        Calendar dateFromId = parseCalendarFromBangleJSLogId(lastSyncedId);
        Calendar dateFromMillis = parseCalendarFromMillis(lastSportsActivityTimeMillis);
        LOG.debug("lastSyncedIdMillis: " + dateFromId.getTimeInMillis());
        int intMillis = Integer.parseInt(compileDateStringFromCalendar(dateFromMillis));
        int intBangle = Integer.parseInt(lastSyncedId.substring(0, lastSyncedId.length() - 1));
        LOG.debug("intMillis: " + intMillis);
        LOG.debug("intBangle: " + intBangle);
        if (intMillis < intBangle) {
            dateFromMillis.add(5, -1);
            int year = dateFromMillis.get(1);
            int month = dateFromMillis.get(2);
            int dayBefore = dateFromMillis.get(5);
            String yearString = String.valueOf(year);
            String monthString = String.valueOf(month);
            if (month < 10) {
                monthString = "0" + monthString;
            }
            String dayBeforeString = String.valueOf(dayBefore);
            if (dayBefore < 10) {
                dayBeforeString = "0" + dayBeforeString;
            }
            return yearString + monthString + dayBeforeString + "z";
        }
        return lastSyncedId;
    }

    private static void setLatestFetchedRecorderLog(String log, GBDevice device) {
        Calendar date = parseCalendarFromBangleJSLogId(log);
        SharedPreferences.Editor editor = GBApplication.getDeviceSpecificSharedPrefs(device.getAddress()).edit();
        editor.remove("lastSportsActivityIdBangleJS");
        editor.remove("lastSportsActivityTimeMillis");
        editor.putString("lastSportsActivityIdBangleJS", log);
        editor.putLong("lastSportsActivityTimeMillis", date.getTimeInMillis());
        editor.apply();
    }

    private static Calendar parseCalendarFromBangleJSLogId(String log) {
        int year = Integer.parseInt(log.substring(0, 4));
        int month = Integer.parseInt(log.substring(4, 6));
        int day = Integer.parseInt(log.substring(6, 8));
        LOG.debug("DateFromId: " + year + "|" + month + "|" + day);
        Calendar date = Calendar.getInstance();
        date.set(year, month, day);
        return date;
    }

    private static Calendar parseCalendarFromMillis(long millis) {
        Calendar date = Calendar.getInstance();
        date.setTimeInMillis(millis);
        return date;
    }

    private static String compileDateStringFromCalendar(Calendar date) {
        int year = date.get(1);
        int month = date.get(2);
        int day = date.get(5);
        return String.format(Locale.ROOT, "%d%02d%02d", Integer.valueOf(year), Integer.valueOf(month), Integer.valueOf(day));
    }

    private static void writeToRecorderCSV(String lines, File dir, String filename) {
        String mode = "append";
        if (lines.equals("erase")) {
            mode = "write";
            lines = "";
        }
        File outputFile = new File(dir, filename);
        try {
            FileUtils.copyStringToFile(lines, outputFile, mode);
        } catch (IOException e) {
            LOG.error("Could not write to file", (Throwable) e);
        }
    }
}
