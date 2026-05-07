package id.icapps.savera.service;

import android.content.Context;
import android.content.Intent;
import id.icapps.savera.GBApplication;
import id.icapps.savera.devices.SleepAsAndroidFeature;
import id.icapps.savera.externalevents.sleepasandroid.SleepAsAndroidAction;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.util.Prefs;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Set;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes14.dex */
public class SleepAsAndroidSender {
    private ScheduledExecutorService accDataScheduler;
    private GBDevice device;
    private Set<SleepAsAndroidFeature> features;
    private ScheduledExecutorService trackingPauseScheduler;
    private final Logger LOG = LoggerFactory.getLogger((Class<?>) SleepAsAndroidSender.class);
    private final String PACKAGE_SLEEP_AS_ANDROID = "com.urbandroid.sleep";
    private final String ACTION_EXTRA_DATA_UPDATE = "com.urbandroid.sleep.ACTION_EXTRA_DATA_UPDATE";
    private final String ACTION_MOVEMENT_DATA_UPDATE = "com.urbandroid.sleep.watch.DATA_UPDATE";
    private final String ACTION_HEART_RATE_DATA_UPDATE = "com.urbandroid.sleep.watch.HR_DATA_UPDATE";
    private final String ACTION_RESUME_FROM_WATCH = "com.urbandroid.sleep.watch.RESUME_FROM_WATCH";
    private final String ACTION_PAUSE_FROM_WATCH = "com.urbandroid.sleep.watch.PAUSE_FROM_WATCH";
    private final String ACTION_SNOOZE_FROM_WATCH = "com.urbandroid.sleep.watch.SNOOZE_FROM_WATCH";
    private final String ACTION_DISMISS_FROM_WATCH = "com.urbandroid.sleep.watch.DISMISS_FROM_WATCH";
    private final String MAX_RAW_DATA = "MAX_RAW_DATA";
    private final String DATA = "DATA";
    private final String EXTRA_DATA_HR = "com.urbandroid.sleep.EXTRA_DATA_HR";
    private final String EXTRA_DATA_RR = "com.urbandroid.sleep.EXTRA_DATA_RR";
    private final String EXTRA_DATA_SPO2 = "com.urbandroid.sleep.EXTRA_DATA_SPO2";
    private final String EXTRA_DATA_SDNN = "com.urbandroid.sleep.EXTRA_DATA_SDNN";
    private final String EXTRA_DATA_TIMESTAMP = "com.urbandroid.sleep.EXTRA_DATA_TIMESTAMP";
    private final String EXTRA_DATA_FRAMERATE = "com.urbandroid.sleep.EXTRA_DATA_FRAMERATE";
    private final String EXTRA_DATA_BATCH = "com.urbandroid.sleep.EXTRA_DATA_BATCH";
    private boolean trackingOngoing = false;
    private boolean trackingPaused = false;
    private long batchSize = 1;
    private long lastRawDataMs = 0;
    private float maxRawData = 0.0f;
    private long lastHrDataMs = 0;
    private ArrayList<Float> hrData = new ArrayList<>();
    private ArrayList<Float> accData = new ArrayList<>();

    public SleepAsAndroidSender(GBDevice gbDevice) {
        this.device = gbDevice;
        this.features = gbDevice.getDeviceCoordinator().getSleepAsAndroidFeatures();
    }

    public boolean hasFeature(SleepAsAndroidFeature feature) {
        return this.features.contains(feature);
    }

    public boolean isFeatureEnabled(SleepAsAndroidFeature feature) {
        boolean enabled = isSleepAsAndroidEnabled();
        if (enabled) {
            switch (feature) {
                case ACCELEROMETER:
                    return GBApplication.getPrefs().getBoolean("pref_key_sleepasandroid_feat_movement", false);
                case HEART_RATE:
                    return GBApplication.getPrefs().getBoolean("pref_key_sleepasandroid_feat_hr", false);
                case SPO2:
                    return GBApplication.getPrefs().getBoolean("pref_key_sleepasandroid_feat_spo2", false);
                case OXIMETRY:
                    return GBApplication.getPrefs().getBoolean("pref_key_sleepasandroid_feat_oximetry", false);
                case NOTIFICATIONS:
                    return GBApplication.getPrefs().getBoolean("pref_key_sleepasandroid_feat_notifications", false);
                case ALARMS:
                    return GBApplication.getPrefs().getBoolean("pref_key_sleepasandroid_feat_alarms", false);
                default:
                    return enabled;
            }
        }
        return enabled;
    }

    public Set<SleepAsAndroidFeature> getFeatures() {
        return this.features;
    }

    public void startTracking() {
        if (isDeviceDefault()) {
            stopTracking();
            this.accDataScheduler = Executors.newSingleThreadScheduledExecutor();
            this.accDataScheduler.scheduleAtFixedRate(new Runnable() { // from class: id.icapps.savera.service.SleepAsAndroidSender.1
                @Override // java.lang.Runnable
                public void run() {
                    SleepAsAndroidSender.this.aggregateAndSendAccelData();
                }
            }, 9999L, 9999L, TimeUnit.MILLISECONDS);
            this.lastRawDataMs = System.currentTimeMillis();
            this.lastHrDataMs = System.currentTimeMillis();
            this.trackingOngoing = true;
        }
    }

    public void stopTracking() {
        if (!isDeviceDefault() || !this.trackingOngoing) {
            return;
        }
        if (this.accDataScheduler != null) {
            this.accDataScheduler.shutdownNow();
            this.accDataScheduler = null;
        }
        this.trackingOngoing = false;
        this.hrData = new ArrayList<>();
        this.accData = new ArrayList<>();
        this.lastHrDataMs = 0L;
        this.lastRawDataMs = 0L;
    }

    public void pauseTracking(long timeout) {
        if (isDeviceDefault() && this.trackingOngoing) {
            if (timeout <= 0) {
                resumeTracking();
            } else {
                pauseTracking();
                this.trackingPauseScheduler = setPauseTracking(timeout);
            }
        }
    }

    public void pauseTracking(boolean suspended) {
        if (!isDeviceDefault() || !this.trackingOngoing) {
            return;
        }
        this.trackingPaused = suspended;
        if (!this.trackingPaused) {
            resumeTracking();
        }
    }

    private ScheduledExecutorService setPauseTracking(long delay) {
        this.trackingPaused = true;
        this.trackingPauseScheduler = Executors.newSingleThreadScheduledExecutor();
        this.trackingPauseScheduler.schedule(new Runnable() { // from class: id.icapps.savera.service.SleepAsAndroidSender.2
            @Override // java.lang.Runnable
            public void run() {
                SleepAsAndroidSender.this.resumeTracking();
            }
        }, delay, TimeUnit.MILLISECONDS);
        return this.trackingPauseScheduler;
    }

    private void pauseTracking() {
        if (isDeviceDefault() || !this.trackingPaused) {
            this.trackingPaused = true;
            stopTracking();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void resumeTracking() {
        if (isDeviceDefault() || this.trackingPaused) {
            if (this.trackingPauseScheduler != null) {
                this.trackingPauseScheduler.shutdownNow();
                this.trackingPauseScheduler = null;
            }
            this.trackingPaused = false;
            startTracking();
        }
    }

    public void setBatchSize(long batchSize) {
        if (isDeviceDefault()) {
            this.LOG.debug("Setting batch size to " + batchSize);
            this.batchSize = batchSize;
        }
    }

    public void confirmConnected() {
        if (isDeviceDefault()) {
            this.LOG.debug("Confirming connected");
            Intent intent = new Intent(SleepAsAndroidAction.CONFIRM_CONNECTED);
            broadcastToSleepAsAndroid(intent);
        }
    }

    public void onAccelChanged(float x, float y, float z) {
        if (!isDeviceDefault() || !isFeatureEnabled(SleepAsAndroidFeature.ACCELEROMETER) || !hasFeature(SleepAsAndroidFeature.ACCELEROMETER) || !this.trackingOngoing || this.trackingPaused) {
            return;
        }
        updateMaxRawData(x, y, z);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public synchronized void aggregateAndSendAccelData() {
        if (this.trackingOngoing && !this.trackingPaused) {
            if (this.maxRawData > 0.0f) {
                this.accData.add(Float.valueOf(this.maxRawData));
                this.maxRawData = 0.0f;
                if (this.accData.size() == this.batchSize) {
                    sendAccelData();
                }
            }
        }
    }

    private void sendAccelData() {
        this.LOG.debug("Sending movement data: " + this.accData + " batch size: " + this.batchSize + " array size: " + this.accData.size());
        Intent intent = new Intent("com.urbandroid.sleep.watch.DATA_UPDATE");
        intent.putExtra("MAX_RAW_DATA", convertToFloatArray(this.accData));
        this.accData.clear();
        broadcastToSleepAsAndroid(intent);
    }

    private void updateMaxRawData(float x, float y, float z) {
        float maxRaw = calculateAccelerationMagnitude(x, y, z);
        if (maxRaw > this.maxRawData) {
            this.maxRawData = maxRaw;
        }
    }

    protected float calculateAccelerationMagnitude(float x, float y, float z) {
        double sqrt = Math.sqrt((x * x) + (y * y) + (z * z));
        return (float) sqrt;
    }

    public void onHrChanged(float hr, long sendDelay) {
        if (isDeviceDefault() && isFeatureEnabled(SleepAsAndroidFeature.HEART_RATE) && hasFeature(SleepAsAndroidFeature.HEART_RATE) && this.trackingOngoing && !this.trackingPaused) {
            updateLastHrData(hr);
            if (this.lastHrDataMs == 0) {
                this.lastHrDataMs = System.currentTimeMillis();
            }
            long ms = System.currentTimeMillis();
            if (ms - this.lastHrDataMs >= sendDelay) {
                this.lastHrDataMs = ms;
                sendHrData();
            }
        }
    }

    private synchronized void sendHrData() {
        this.LOG.debug("Sending heart rate data: " + this.hrData);
        Intent intent = new Intent("com.urbandroid.sleep.watch.HR_DATA_UPDATE");
        intent.putExtra("DATA", convertToFloatArray(this.hrData));
        broadcastToSleepAsAndroid(intent);
        this.hrData.clear();
    }

    private void updateLastHrData(float hr) {
        this.hrData.add(Float.valueOf(hr));
    }

    public synchronized void sendExtra(Float hr, Long extraDataTimestamp, Long extraDataFramerate, ArrayList<Float> extraDataRR, ArrayList<Float> spo2Batch, Float sdnn, ArrayList<Float> extraDataBatch) {
        if (isDeviceDefault() && this.trackingOngoing) {
            if (this.trackingPaused) {
                return;
            }
            Context context = GBApplication.getContext();
            Intent intent = new Intent("com.urbandroid.sleep.ACTION_EXTRA_DATA_UPDATE");
            if (hr != null && hasFeature(SleepAsAndroidFeature.HEART_RATE) && isFeatureEnabled(SleepAsAndroidFeature.HEART_RATE)) {
                intent.putExtra("com.urbandroid.sleep.EXTRA_DATA_HR", hr);
            }
            if (spo2Batch != null && hasFeature(SleepAsAndroidFeature.SPO2) && isFeatureEnabled(SleepAsAndroidFeature.SPO2)) {
                intent.putExtra("com.urbandroid.sleep.EXTRA_DATA_SPO2", true);
                intent.putExtra("com.urbandroid.sleep.EXTRA_DATA_BATCH", convertToFloatArray(spo2Batch));
            }
            if (sdnn != null && hasFeature(SleepAsAndroidFeature.HEART_RATE) && isFeatureEnabled(SleepAsAndroidFeature.HEART_RATE)) {
                intent.putExtra("com.urbandroid.sleep.EXTRA_DATA_SDNN", sdnn);
            }
            if (extraDataRR != null && hasFeature(SleepAsAndroidFeature.HEART_RATE) && isFeatureEnabled(SleepAsAndroidFeature.HEART_RATE)) {
                intent.putExtra("com.urbandroid.sleep.EXTRA_DATA_RR", convertToFloatArray(extraDataRR));
            }
            if (extraDataBatch != null) {
                if (isDeviceDefault()) {
                    for (int i = 0; i < extraDataBatch.size(); i++) {
                        extraDataBatch.set(i, Float.valueOf(0.0f));
                    }
                }
                intent.putExtra("com.urbandroid.sleep.EXTRA_DATA_BATCH", convertToFloatArray(extraDataBatch));
            }
            if (extraDataTimestamp != null) {
                intent.putExtra("com.urbandroid.sleep.EXTRA_DATA_TIMESTAMP", extraDataTimestamp);
            }
            if (extraDataFramerate != null) {
                intent.putExtra("com.urbandroid.sleep.EXTRA_DATA_FRAMERATE", extraDataFramerate);
            }
            context.sendBroadcast(intent);
        }
    }

    public void sendExtra(Float hr, Float extraDataRR, Float spo2, Float sdnn, Long sdnnTimestamp) {
        if (isDeviceDefault() && this.trackingOngoing && !this.trackingPaused) {
            Intent intent = new Intent("com.urbandroid.sleep.ACTION_EXTRA_DATA_UPDATE");
            if (hr != null && hasFeature(SleepAsAndroidFeature.HEART_RATE) && isFeatureEnabled(SleepAsAndroidFeature.HEART_RATE)) {
                intent.putExtra("com.urbandroid.sleep.EXTRA_DATA_HR", hr);
            }
            if (spo2 != null && hasFeature(SleepAsAndroidFeature.SPO2) && isFeatureEnabled(SleepAsAndroidFeature.SPO2)) {
                intent.putExtra("com.urbandroid.sleep.EXTRA_DATA_SPO2", spo2);
            }
            if (sdnn != null && hasFeature(SleepAsAndroidFeature.HEART_RATE) && isFeatureEnabled(SleepAsAndroidFeature.HEART_RATE)) {
                intent.putExtra("com.urbandroid.sleep.EXTRA_DATA_SDNN", sdnn);
            }
            if (extraDataRR != null && hasFeature(SleepAsAndroidFeature.HEART_RATE) && isFeatureEnabled(SleepAsAndroidFeature.HEART_RATE)) {
                intent.putExtra("com.urbandroid.sleep.EXTRA_DATA_RR", extraDataRR);
            }
            if (sdnnTimestamp != null) {
                intent.putExtra("com.urbandroid.sleep.EXTRA_DATA_TIMESTAMP", sdnnTimestamp);
            }
            broadcastToSleepAsAndroid(intent);
        }
    }

    public void sendPauseTracking() {
        if (!isDeviceDefault() || !this.trackingOngoing) {
            return;
        }
        this.LOG.debug("Sending pause");
        Intent intent = new Intent("com.urbandroid.sleep.watch.PAUSE_FROM_WATCH");
        broadcastToSleepAsAndroid(intent);
    }

    public void sendResumeTracking() {
        if (!isDeviceDefault() || !this.trackingOngoing) {
            return;
        }
        this.LOG.debug("Sending resume");
        Intent intent = new Intent("com.urbandroid.sleep.watch.RESUME_FROM_WATCH");
        broadcastToSleepAsAndroid(intent);
    }

    public void sendSnoozeAlarm() {
        if (!isDeviceDefault() || !hasFeature(SleepAsAndroidFeature.ALARMS) || !isFeatureEnabled(SleepAsAndroidFeature.ALARMS)) {
            return;
        }
        this.LOG.debug("Sending snooze");
        Intent intent = new Intent("com.urbandroid.sleep.watch.SNOOZE_FROM_WATCH");
        broadcastToSleepAsAndroid(intent);
    }

    public void sendDismissAlarm() {
        if (!isDeviceDefault() || !hasFeature(SleepAsAndroidFeature.ALARMS) || !isFeatureEnabled(SleepAsAndroidFeature.ALARMS)) {
            return;
        }
        this.LOG.debug("Sending dismiss");
        Intent intent = new Intent("com.urbandroid.sleep.watch.DISMISS_FROM_WATCH");
        broadcastToSleepAsAndroid(intent);
    }

    private void broadcastToSleepAsAndroid(Intent intent) {
        if (isDeviceDefault()) {
            intent.setPackage("com.urbandroid.sleep");
            GBApplication.getContext().sendBroadcast(intent);
        }
    }

    public boolean isDeviceDefault() {
        if (this.device != null && this.device.isInitialized() && isSleepAsAndroidEnabled()) {
            return this.device.getAddress().equals(GBApplication.getPrefs().getString("sleepasandroid_device", ""));
        }
        return false;
    }

    public boolean isSleepAsAndroidEnabled() {
        return GBApplication.getPrefs().getBoolean("pref_key_sleepasandroid_enable", false);
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    public void validateAction(String action) {
        char c;
        if (isDeviceDefault()) {
            switch (action.hashCode()) {
                case -1934775263:
                    if (action.equals(SleepAsAndroidAction.START_TRACKING)) {
                        c = 5;
                        break;
                    }
                    c = 65535;
                    break;
                case -1921058751:
                    if (action.equals(SleepAsAndroidAction.STOP_ALARM)) {
                        c = 3;
                        break;
                    }
                    c = 65535;
                    break;
                case -1021645561:
                    if (action.equals(SleepAsAndroidAction.START_ALARM)) {
                        c = 2;
                        break;
                    }
                    c = 65535;
                    break;
                case -923916864:
                    if (action.equals(SleepAsAndroidAction.SHOW_NOTIFICATION)) {
                        c = 1;
                        break;
                    }
                    c = 65535;
                    break;
                case -52158809:
                    if (action.equals(SleepAsAndroidAction.STOP_TRACKING)) {
                        c = 6;
                        break;
                    }
                    c = 65535;
                    break;
                case -34004780:
                    if (action.equals(SleepAsAndroidAction.HINT)) {
                        c = 0;
                        break;
                    }
                    c = 65535;
                    break;
                case 463493168:
                    if (action.equals(SleepAsAndroidAction.SET_BATCH_SIZE)) {
                        c = 7;
                        break;
                    }
                    c = 65535;
                    break;
                case 865944712:
                    if (action.equals(SleepAsAndroidAction.UPDATE_ALARM)) {
                        c = 4;
                        break;
                    }
                    c = 65535;
                    break;
                default:
                    c = 65535;
                    break;
            }
            switch (c) {
                case 0:
                case 1:
                    if (!hasFeature(SleepAsAndroidFeature.NOTIFICATIONS) || !isFeatureEnabled(SleepAsAndroidFeature.NOTIFICATIONS)) {
                        throw new UnsupportedOperationException("Action not valid");
                    }
                    return;
                case 2:
                case 3:
                case 4:
                    if (!hasFeature(SleepAsAndroidFeature.ALARMS) || !isFeatureEnabled(SleepAsAndroidFeature.ALARMS)) {
                        throw new UnsupportedOperationException("Action not valid");
                    }
                    return;
                case 5:
                case 6:
                case 7:
                    if (!hasFeature(SleepAsAndroidFeature.ACCELEROMETER) || !isFeatureEnabled(SleepAsAndroidFeature.ACCELEROMETER)) {
                        throw new UnsupportedOperationException("Action not valid");
                    }
                    return;
                default:
                    return;
            }
        }
        throw new UnsupportedOperationException("Action not valid");
    }

    private float[] convertToFloatArray(ArrayList<Float> list) {
        float[] result = new float[list.size()];
        int i = 0;
        Iterator<Float> it = list.iterator();
        while (it.hasNext()) {
            float f = it.next().floatValue();
            result[i] = f;
            i++;
        }
        return result;
    }

    public static int getAlarmSlot() {
        Prefs prefs = GBApplication.getPrefs();
        String slotString = prefs.getString("sleepasandroid_alarm_slot", "");
        if (!slotString.isEmpty()) {
            return Integer.parseInt(slotString);
        }
        return 0;
    }
}
