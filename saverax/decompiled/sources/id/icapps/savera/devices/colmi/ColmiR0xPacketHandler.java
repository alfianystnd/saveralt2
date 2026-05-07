package id.icapps.savera.devices.colmi;

import android.content.Context;
import android.content.Intent;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import cyanogenmod.alarmclock.ClockContract;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.deviceevents.GBDeviceEventUpdatePreferences;
import id.icapps.savera.devices.colmi.samples.ColmiActivitySampleProvider;
import id.icapps.savera.devices.colmi.samples.ColmiHeartRateSampleProvider;
import id.icapps.savera.devices.colmi.samples.ColmiHrvValueSampleProvider;
import id.icapps.savera.devices.colmi.samples.ColmiSpo2SampleProvider;
import id.icapps.savera.devices.colmi.samples.ColmiStressSampleProvider;
import id.icapps.savera.entities.ColmiActivitySample;
import id.icapps.savera.entities.ColmiHeartRateSample;
import id.icapps.savera.entities.ColmiHrvValueSample;
import id.icapps.savera.entities.ColmiSpo2Sample;
import id.icapps.savera.entities.ColmiStressSample;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivityKind;
import id.icapps.savera.model.ActivityUser;
import id.icapps.savera.model.DeviceService;
import id.icapps.savera.service.btle.BLETypeConversions;
import id.icapps.savera.service.devices.colmi.ColmiR0xDeviceSupport;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.StringUtils;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Iterator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes4.dex */
public class ColmiR0xPacketHandler {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) ColmiR0xPacketHandler.class);

    public static void hrIntervalSettings(ColmiR0xDeviceSupport support, byte[] value) {
        if (value[1] != 2) {
            boolean enabled = value[2] == 1;
            int minutes = value[3];
            LOG.info("Received HR interval preference: {} minutes, enabled={}", Integer.valueOf(minutes), Boolean.valueOf(enabled));
            GBDeviceEventUpdatePreferences eventUpdatePreferences = new GBDeviceEventUpdatePreferences();
            eventUpdatePreferences.withPreference("heartrate_measurement_interval", String.valueOf(minutes * 60));
            support.evaluateGBDeviceEvent(eventUpdatePreferences);
        }
    }

    public static void spo2Settings(ColmiR0xDeviceSupport support, byte[] value) {
        boolean enabled = value[2] == 1;
        LOG.info("Received SpO2 preference: {}", enabled ? ClockContract.AlarmsColumns.ENABLED : "disabled");
        GBDeviceEventUpdatePreferences eventUpdatePreferences = new GBDeviceEventUpdatePreferences();
        eventUpdatePreferences.withPreference(DeviceSettingsPreferenceConst.PREF_SPO2_ALL_DAY_MONITORING, Boolean.valueOf(enabled));
        support.evaluateGBDeviceEvent(eventUpdatePreferences);
    }

    public static void stressSettings(ColmiR0xDeviceSupport support, byte[] value) {
        boolean enabled = value[2] == 1;
        LOG.info("Received stress preference: {}", enabled ? ClockContract.AlarmsColumns.ENABLED : "disabled");
        GBDeviceEventUpdatePreferences eventUpdatePreferences = new GBDeviceEventUpdatePreferences();
        eventUpdatePreferences.withPreference(DeviceSettingsPreferenceConst.PREF_HEARTRATE_STRESS_MONITORING, Boolean.valueOf(enabled));
        support.evaluateGBDeviceEvent(eventUpdatePreferences);
    }

    public static void hrvSettings(ColmiR0xDeviceSupport support, byte[] value) {
        boolean enabled = value[2] == 1;
        LOG.info("Received HRV preference: {}", enabled ? ClockContract.AlarmsColumns.ENABLED : "disabled");
        GBDeviceEventUpdatePreferences eventUpdatePreferences = new GBDeviceEventUpdatePreferences();
        eventUpdatePreferences.withPreference(DeviceSettingsPreferenceConst.PREF_HRV_ALL_DAY_MONITORING, Boolean.valueOf(enabled));
        support.evaluateGBDeviceEvent(eventUpdatePreferences);
    }

    public static void goalsSettings(byte[] value) {
        int steps = BLETypeConversions.toUint32(value[2], value[3], value[4], 0);
        int calories = BLETypeConversions.toUint32(value[5], value[6], value[7], 0);
        int distance = BLETypeConversions.toUint32(value[8], value[9], value[10], 0);
        int sport = BLETypeConversions.toUint16(value[11], value[12]);
        int sleep = BLETypeConversions.toUint16(value[13], value[14]);
        LOG.info("Received goals preferences: {} steps, {} calories, {}m distance, {}min sport, {}min sleep", Integer.valueOf(steps), Integer.valueOf(calories), Integer.valueOf(distance), Integer.valueOf(sport), Integer.valueOf(sleep));
    }

    public static void liveHeartRate(GBDevice device, Context context, byte[] value) {
        int errorCode = value[2];
        int hrResponse = value[3] & 255;
        switch (errorCode) {
            case 0:
                LOG.info("Received live heart rate response: {} bpm", Integer.valueOf(hrResponse));
                if (hrResponse > 0) {
                    try {
                        DBHandler db = GBApplication.acquireDB();
                        try {
                            ColmiHeartRateSampleProvider sampleProvider = new ColmiHeartRateSampleProvider(device, db.getDaoSession());
                            Long userId = DBHelper.getUser(db.getDaoSession()).getId();
                            Long deviceId = DBHelper.getDevice(device, db.getDaoSession()).getId();
                            ColmiHeartRateSample gbSample = new ColmiHeartRateSample();
                            gbSample.setDeviceId(deviceId.longValue());
                            gbSample.setUserId(userId.longValue());
                            gbSample.setTimestamp(Calendar.getInstance().getTimeInMillis());
                            gbSample.setHeartRate(hrResponse);
                            sampleProvider.addSample((ColmiHeartRateSampleProvider) gbSample);
                            Intent liveIntent = new Intent(DeviceService.ACTION_REALTIME_SAMPLES);
                            liveIntent.putExtra(GBDevice.EXTRA_DEVICE, device);
                            liveIntent.putExtra(DeviceService.EXTRA_REALTIME_SAMPLE, gbSample);
                            LocalBroadcastManager.getInstance(context).sendBroadcast(liveIntent);
                            if (db != null) {
                                db.close();
                                return;
                            }
                            return;
                        } finally {
                        }
                    } catch (Exception e) {
                        LOG.error("Error acquiring database for recording heart rate samples", (Throwable) e);
                        return;
                    }
                }
                return;
            case 1:
                C2505GB.toast(context.getString(C1661R.string.smart_ring_measurement_error_worn_incorrectly), 1, 3);
                LOG.warn("Live HR error code {} received from ring", Integer.valueOf(errorCode));
                return;
            case 2:
                LOG.warn("Live HR error 2 (temporary error / missing data) received");
                return;
            default:
                C2505GB.toast(String.format(context.getString(C1661R.string.smart_ring_measurement_error_unknown), Integer.valueOf(errorCode)), 1, 3);
                LOG.warn("Live HR error code {} received from ring", Integer.valueOf(errorCode));
                return;
        }
    }

    public static void liveActivity(byte[] value) {
        int steps = BLETypeConversions.toUint32(value[4], value[3], value[2], 0);
        int calories = BLETypeConversions.toUint32(value[7], value[6], value[5], 0) / 10;
        int distance = BLETypeConversions.toUint32(value[10], value[9], value[8], 0);
        LOG.info("Received live activity notification: {} steps, {} calories, {}m distance", Integer.valueOf(steps), Integer.valueOf(calories), Integer.valueOf(distance));
    }

    public static void historicalActivity(GBDevice device, Context context, byte[] value) {
        if ((value[1] & 255) == 255) {
            device.unsetBusyTask();
            device.sendDeviceUpdateIntent(context);
            LOG.info("Empty activity history, sync aborted");
            return;
        }
        if ((value[1] & 255) != 240) {
            Calendar sampleCal = Calendar.getInstance();
            sampleCal.set(1, Integer.valueOf(String.format("%02x", Byte.valueOf(value[1]))).intValue() + ActivityUser.defaultUserCaloriesBurntGoal);
            sampleCal.set(2, Integer.valueOf(String.format("%02x", Byte.valueOf(value[2]))).intValue() - 1);
            sampleCal.set(5, Integer.valueOf(String.format("%02x", Byte.valueOf(value[3]))).intValue());
            sampleCal.set(11, value[4] / 4);
            sampleCal.set(12, 0);
            sampleCal.set(13, 0);
            sampleCal.set(14, 0);
            int calories = BLETypeConversions.toUint16(value[7], value[8]);
            int steps = BLETypeConversions.toUint16(value[9], value[10]);
            int distance = BLETypeConversions.toUint16(value[11], value[12]);
            LOG.info("Received activity sample: {} - {} calories, {} steps, {} distance", sampleCal.getTime(), Integer.valueOf(calories), Integer.valueOf(steps), Integer.valueOf(distance));
            try {
                DBHandler db = GBApplication.acquireDB();
                try {
                    ColmiActivitySampleProvider sampleProvider = new ColmiActivitySampleProvider(device, db.getDaoSession());
                    Long userId = DBHelper.getUser(db.getDaoSession()).getId();
                    Long deviceId = DBHelper.getDevice(device, db.getDaoSession()).getId();
                    ColmiActivitySample gbSample = sampleProvider.createActivitySample();
                    gbSample.setProvider(sampleProvider);
                    gbSample.setDeviceId(deviceId.longValue());
                    gbSample.setUserId(userId.longValue());
                    gbSample.setRawKind(ActivityKind.ACTIVITY.getCode());
                    gbSample.setTimestamp((int) (sampleCal.getTimeInMillis() / 1000));
                    gbSample.setCalories(calories);
                    gbSample.setSteps(steps);
                    gbSample.setDistance(distance);
                    sampleProvider.addGBActivitySample(gbSample);
                    if (db != null) {
                        db.close();
                    }
                } finally {
                }
            } catch (Exception e) {
                LOG.error("Error acquiring database for recording activity samples", (Throwable) e);
            }
            int currentActivityPacket = value[5];
            int totalActivityPackets = value[6];
            if (currentActivityPacket == totalActivityPackets - 1) {
                device.unsetBusyTask();
                device.sendDeviceUpdateIntent(context);
            }
        }
    }

    public static void historicalStress(GBDevice device, Context context, byte[] value) {
        ArrayList<ColmiStressSample> stressSamples = new ArrayList<>();
        int stressPacketNr = value[1] & 255;
        if (stressPacketNr == 255) {
            device.unsetBusyTask();
            device.sendDeviceUpdateIntent(context);
            LOG.info("Empty stress history, sync aborted");
            return;
        }
        if (stressPacketNr == 0) {
            LOG.info("Received initial stress history response");
            return;
        }
        Calendar sampleCal = Calendar.getInstance();
        sampleCal.set(13, 0);
        sampleCal.set(14, 0);
        int startValue = stressPacketNr == 1 ? 3 : 2;
        int minutesInPreviousPackets = 0;
        if (stressPacketNr > 1) {
            minutesInPreviousPackets = 360 + ((stressPacketNr - 2) * 13 * 30);
        }
        for (int i = startValue; i < value.length - 1; i++) {
            if (value[i] != 0) {
                int minuteOfDay = ((i - startValue) * 30) + minutesInPreviousPackets;
                sampleCal.set(11, minuteOfDay / 60);
                sampleCal.set(12, minuteOfDay % 60);
                LOG.info("Stress level is {} at {}", Integer.valueOf(value[i] & 255), sampleCal.getTime());
                ColmiStressSample gbSample = new ColmiStressSample();
                gbSample.setTimestamp(sampleCal.getTimeInMillis());
                gbSample.setStress(value[i] & 255);
                stressSamples.add(gbSample);
            }
        }
        if (!stressSamples.isEmpty()) {
            try {
                DBHandler db = GBApplication.acquireDB();
                try {
                    ColmiStressSampleProvider sampleProvider = new ColmiStressSampleProvider(device, db.getDaoSession());
                    Long userId = DBHelper.getUser(db.getDaoSession()).getId();
                    Long deviceId = DBHelper.getDevice(device, db.getDaoSession()).getId();
                    Iterator<ColmiStressSample> it = stressSamples.iterator();
                    while (it.hasNext()) {
                        ColmiStressSample sample = it.next();
                        sample.setDeviceId(deviceId.longValue());
                        sample.setUserId(userId.longValue());
                    }
                    LOG.info("Will persist {} stress samples", Integer.valueOf(stressSamples.size()));
                    sampleProvider.addSamples(stressSamples);
                    if (db != null) {
                        db.close();
                    }
                } finally {
                }
            } catch (Exception e) {
                LOG.error("Error acquiring database for recording stress samples", (Throwable) e);
            }
        }
        if (stressPacketNr == 4) {
            device.unsetBusyTask();
            device.sendDeviceUpdateIntent(context);
        }
    }

    public static void historicalSpo2(GBDevice device, byte[] value) {
        int spo2_days_ago;
        ArrayList<ColmiSpo2Sample> spo2Samples = new ArrayList<>();
        int i = 0;
        int length = BLETypeConversions.toUint16(value[2], value[3]);
        int index = 6;
        int spo2_days_ago2 = -1;
        while (spo2_days_ago2 != 0 && index - 6 < length) {
            int spo2_days_ago3 = value[index];
            Calendar syncingDay = Calendar.getInstance();
            syncingDay.add(5, 0 - spo2_days_ago3);
            syncingDay.set(12, i);
            syncingDay.set(13, i);
            syncingDay.set(14, i);
            index++;
            int hour = 0;
            while (true) {
                if (hour > 23) {
                    spo2_days_ago = spo2_days_ago3;
                    break;
                }
                syncingDay.set(11, hour);
                float spo2_min = value[index];
                int index2 = index + 1;
                float spo2_max = value[index2];
                index = index2 + 1;
                if (spo2_min <= 0.0f || spo2_max <= 0.0f) {
                    spo2_days_ago = spo2_days_ago3;
                } else {
                    Logger logger = LOG;
                    Integer valueOf = Integer.valueOf(spo2_days_ago3);
                    Integer valueOf2 = Integer.valueOf(hour);
                    Float valueOf3 = Float.valueOf(spo2_min);
                    Float valueOf4 = Float.valueOf(spo2_max);
                    Object[] objArr = new Object[4];
                    objArr[i] = valueOf;
                    objArr[1] = valueOf2;
                    objArr[2] = valueOf3;
                    objArr[3] = valueOf4;
                    logger.info("Received SpO2 data from {} days ago at {}:00: min={}, max={}", objArr);
                    ColmiSpo2Sample spo2Sample = new ColmiSpo2Sample();
                    spo2_days_ago = spo2_days_ago3;
                    spo2Sample.setTimestamp(syncingDay.getTimeInMillis());
                    spo2Sample.setSpo2(Math.round((spo2_min + spo2_max) / 2.0f));
                    spo2Samples.add(spo2Sample);
                }
                if (index - 6 >= length) {
                    break;
                }
                hour++;
                spo2_days_ago3 = spo2_days_ago;
                i = 0;
            }
            spo2_days_ago2 = spo2_days_ago;
            i = 0;
        }
        if (!spo2Samples.isEmpty()) {
            try {
                DBHandler db = GBApplication.acquireDB();
                try {
                    ColmiSpo2SampleProvider sampleProvider = new ColmiSpo2SampleProvider(device, db.getDaoSession());
                    Long userId = DBHelper.getUser(db.getDaoSession()).getId();
                    Long deviceId = DBHelper.getDevice(device, db.getDaoSession()).getId();
                    Iterator<ColmiSpo2Sample> it = spo2Samples.iterator();
                    while (it.hasNext()) {
                        ColmiSpo2Sample sample = it.next();
                        sample.setDeviceId(deviceId.longValue());
                        sample.setUserId(userId.longValue());
                    }
                    LOG.info("Will persist {} SpO2 samples", Integer.valueOf(spo2Samples.size()));
                    sampleProvider.addSamples(spo2Samples);
                    if (db != null) {
                        db.close();
                    }
                } finally {
                }
            } catch (Exception e) {
                LOG.error("Error acquiring database for recording SpO2 samples", (Throwable) e);
            }
        }
    }

    /* JADX WARN: Removed duplicated region for block: B:35:0x01d6 A[Catch: all -> 0x01ff, LOOP:2: B:33:0x01d0->B:35:0x01d6, LOOP_END, TryCatch #8 {all -> 0x01ff, blocks: (B:32:0x01bb, B:33:0x01d0, B:35:0x01d6, B:37:0x01e3), top: B:31:0x01bb, outer: #2 }] */
    /* JADX WARN: Removed duplicated region for block: B:39:0x01f9 A[Catch: Exception -> 0x020d, TRY_ENTER, TRY_LEAVE, TryCatch #2 {Exception -> 0x020d, blocks: (B:29:0x01b6, B:39:0x01f9, B:47:0x020c, B:55:0x0209, B:51:0x0203, B:32:0x01bb, B:33:0x01d0, B:35:0x01d6, B:37:0x01e3), top: B:28:0x01b6, inners: #5, #8 }] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public static void historicalSleep(id.icapps.savera.impl.GBDevice r28, android.content.Context r29, byte[] r30) {
        /*
            Method dump skipped, instructions count: 551
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: id.icapps.savera.devices.colmi.ColmiR0xPacketHandler.historicalSleep(id.icapps.savera.impl.GBDevice, android.content.Context, byte[]):void");
    }

    public static void historicalHRV(GBDevice device, Context context, byte[] value, int daysAgo) {
        LOG.info("Received HRV history sync packet: {}", StringUtils.bytesToHex(value));
        int i = 1;
        int hrvPacketNr = value[1] & 255;
        if (hrvPacketNr == 255) {
            LOG.info("Empty HRV history, sync aborted");
            device.unsetBusyTask();
            device.sendDeviceUpdateIntent(context);
            return;
        }
        char c = 2;
        if (hrvPacketNr == 0) {
            int packetsTotalNr = value[2];
            LOG.info("HRV history packet {} out of total {}", Integer.valueOf(hrvPacketNr), Integer.valueOf(packetsTotalNr));
            return;
        }
        LOG.info("HRV history packet {}", Integer.valueOf(hrvPacketNr));
        Calendar sampleCal = Calendar.getInstance();
        int i2 = 12;
        int i3 = 11;
        char c2 = 0;
        if (daysAgo != 0) {
            sampleCal.add(5, 0 - daysAgo);
            sampleCal.set(11, 0);
            sampleCal.set(12, 0);
        }
        sampleCal.set(13, 0);
        sampleCal.set(14, 0);
        int i4 = 3;
        int startValue = hrvPacketNr == 1 ? 3 : 2;
        int minutesInPreviousPackets = 0;
        if (hrvPacketNr > 1) {
            minutesInPreviousPackets = 360 + ((hrvPacketNr - 2) * 13 * 30);
        }
        int i5 = startValue;
        while (i5 < value.length - i) {
            if (value[i5] != 0) {
                int minuteOfDay = minutesInPreviousPackets + ((i5 - startValue) * 30);
                sampleCal.set(i3, minuteOfDay / 60);
                sampleCal.set(i2, minuteOfDay % 60);
                Logger logger = LOG;
                Integer valueOf = Integer.valueOf(i5);
                Integer valueOf2 = Integer.valueOf(value[i5] & 255);
                Date time = sampleCal.getTime();
                Object[] objArr = new Object[i4];
                objArr[c2] = valueOf;
                objArr[i] = valueOf2;
                objArr[c] = time;
                logger.info("Value {} is {} ms, time of day is {}", objArr);
                try {
                    DBHandler db = GBApplication.acquireDB();
                    try {
                        ColmiHrvValueSampleProvider sampleProvider = new ColmiHrvValueSampleProvider(device, db.getDaoSession());
                        Long userId = DBHelper.getUser(db.getDaoSession()).getId();
                        Long deviceId = DBHelper.getDevice(device, db.getDaoSession()).getId();
                        ColmiHrvValueSample gbSample = new ColmiHrvValueSample();
                        gbSample.setDeviceId(deviceId.longValue());
                        gbSample.setUserId(userId.longValue());
                        gbSample.setTimestamp(sampleCal.getTimeInMillis());
                        gbSample.setValue(value[i5] & 255);
                        sampleProvider.addSample((ColmiHrvValueSampleProvider) gbSample);
                        if (db != null) {
                            db.close();
                        }
                    } catch (Throwable th) {
                        if (db != null) {
                            try {
                                db.close();
                            } catch (Throwable th2) {
                                th.addSuppressed(th2);
                            }
                        }
                        throw th;
                        break;
                    }
                } catch (Exception e) {
                    LOG.error("Error acquiring database for recording HRV samples", (Throwable) e);
                }
            }
            i5++;
            i = 1;
            c = 2;
            i2 = 12;
            i3 = 11;
            c2 = 0;
            i4 = 3;
        }
        if (hrvPacketNr == 4) {
            device.unsetBusyTask();
            device.sendDeviceUpdateIntent(context);
        }
    }
}
