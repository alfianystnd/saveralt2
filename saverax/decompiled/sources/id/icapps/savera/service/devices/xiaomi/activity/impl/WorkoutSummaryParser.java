package id.icapps.savera.service.devices.xiaomi.activity.impl;

import ch.qos.logback.classic.spi.CallerData;
import id.icapps.savera.GBApplication;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.entities.BaseActivitySummary;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.Device;
import id.icapps.savera.entities.User;
import id.icapps.savera.model.ActivityKind;
import id.icapps.savera.model.ActivitySummaryEntries;
import id.icapps.savera.model.ActivitySummaryParser;
import id.icapps.savera.service.btle.BLETypeConversions;
import id.icapps.savera.service.devices.xiaomi.XiaomiSupport;
import id.icapps.savera.service.devices.xiaomi.activity.XiaomiActivityFileId;
import id.icapps.savera.service.devices.xiaomi.activity.XiaomiActivityParser;
import id.icapps.savera.service.devices.xiaomi.activity.impl.XiaomiSimpleActivityParser;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.CheckSums;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes13.dex */
public class WorkoutSummaryParser extends XiaomiActivityParser implements ActivitySummaryParser {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) WorkoutSummaryParser.class);

    @Override // id.icapps.savera.service.devices.xiaomi.activity.XiaomiActivityParser
    public boolean parse(XiaomiSupport support, XiaomiActivityFileId fileId, byte[] bytes) {
        BaseActivitySummary summary = new BaseActivitySummary();
        summary.setStartTime(fileId.getTimestamp());
        summary.setEndTime(fileId.getTimestamp());
        summary.setActivityKind(ActivityKind.UNKNOWN.getCode());
        summary.setRawSummaryData(bytes);
        try {
            BaseActivitySummary summary2 = parseBinaryData(summary, true);
            if (summary2 == null) {
                LOG.warn("summary is null - should never happen {}", fileId);
                return false;
            }
            summary2.setSummaryData(null);
            try {
                DBHandler dbHandler = GBApplication.acquireDB();
                try {
                    DaoSession session = dbHandler.getDaoSession();
                    Device device = DBHelper.getDevice(support.getDevice(), session);
                    User user = DBHelper.getUser(session);
                    BaseActivitySummary existingSummary = findOrCreateBaseActivitySummary(session, device, user, fileId);
                    existingSummary.setEndTime(summary2.getEndTime());
                    existingSummary.setActivityKind(summary2.getActivityKind());
                    existingSummary.setRawSummaryData(summary2.getRawSummaryData());
                    existingSummary.setSummaryData(null);
                    session.getBaseActivitySummaryDao().insertOrReplace(existingSummary);
                    if (dbHandler != null) {
                        dbHandler.close();
                    }
                    return true;
                } finally {
                }
            } catch (Exception e) {
                C2505GB.toast(support.getContext(), "Error saving activity summary", 1, 3, e);
                return false;
            }
        } catch (Exception e2) {
            LOG.error("Failed to parse workout summary", (Throwable) e2);
            C2505GB.toast(support.getContext(), "Failed to parse workout summary", 1, 3, e2);
            return false;
        }
    }

    @Override // id.icapps.savera.model.ActivitySummaryParser
    public BaseActivitySummary parseBinaryData(BaseActivitySummary summary, boolean forDetails) {
        ByteBuffer buf;
        byte[] data = summary.getRawSummaryData();
        if (data == null) {
            return summary;
        }
        int arrCrc32 = CheckSums.getCRC32(data, 0, data.length - 4);
        int expectedCrc32 = BLETypeConversions.toUint32(data, data.length - 4);
        if (arrCrc32 != expectedCrc32) {
            buf = ByteBuffer.allocate(data.length + 1).order(ByteOrder.LITTLE_ENDIAN);
            buf.put(data, 0, 7);
            buf.put((byte) 0);
            buf.put(data, 7, data.length - 7);
            buf.flip();
        } else {
            buf = ByteBuffer.wrap(data, 0, data.length - 4).order(ByteOrder.LITTLE_ENDIAN);
        }
        XiaomiActivityFileId fileId = XiaomiActivityFileId.from(buf);
        byte fileIdPadding = buf.get();
        if (fileIdPadding != 0) {
            LOG.warn("Expected 0 padding after fileId, got {} - parsing might fail", Byte.valueOf(fileIdPadding));
        }
        XiaomiSimpleActivityParser parser = null;
        switch (fileId.getSubtype()) {
            case SPORTS_OUTDOOR_WALKING_V1:
                summary.setActivityKind(ActivityKind.WALKING.getCode());
                parser = getOutdoorWalkingV1Parser(fileId);
                break;
            case SPORTS_OUTDOOR_RUNNING:
                summary.setActivityKind(ActivityKind.RUNNING.getCode());
                parser = getOutdoorWalkingV1Parser(fileId);
                break;
            case SPORTS_INDOOR_CYCLING:
                summary.setActivityKind(ActivityKind.INDOOR_CYCLING.getCode());
                parser = getIndoorCyclingParser(fileId);
                break;
            case SPORTS_FREESTYLE:
                summary.setActivityKind(ActivityKind.STRENGTH_TRAINING.getCode());
                parser = getFreestyleParser(fileId);
                break;
            case SPORTS_POOL_SWIMMING:
                summary.setActivityKind(ActivityKind.SWIMMING.getCode());
                parser = getPoolSwimmingParser(fileId);
                break;
            case SPORTS_HIIT:
                summary.setActivityKind(ActivityKind.EXERCISE.getCode());
                parser = getHiitParser(fileId);
                break;
            case SPORTS_ELLIPTICAL:
                summary.setActivityKind(ActivityKind.ELLIPTICAL_TRAINER.getCode());
                break;
            case SPORTS_OUTDOOR_WALKING_V2:
                parser = getOutdoorWalkingV2Parser(fileId);
                break;
            case SPORTS_OUTDOOR_CYCLING:
                parser = getOutdoorCyclingParser(fileId);
                break;
            default:
                LOG.warn("No workout summary parser for {}", Integer.valueOf(fileId.getSubtypeCode()));
                break;
        }
        if (parser != null) {
            parser.parse(summary, buf);
        }
        return summary;
    }

    private XiaomiSimpleActivityParser getFreestyleParser(XiaomiActivityFileId fileId) {
        int version = fileId.getVersion();
        switch (version) {
            case 8:
            case 9:
            case 10:
                XiaomiSimpleActivityParser.Builder builder = new XiaomiSimpleActivityParser.Builder();
                builder.setHeaderSize(6);
                builder.addInt(ActivitySummaryEntries.TIME_START, ActivitySummaryEntries.UNIT_UNIX_EPOCH_SECONDS);
                builder.addInt(ActivitySummaryEntries.TIME_END, ActivitySummaryEntries.UNIT_UNIX_EPOCH_SECONDS);
                builder.addInt(ActivitySummaryEntries.ACTIVE_SECONDS, ActivitySummaryEntries.UNIT_SECONDS);
                builder.addShort(ActivitySummaryEntries.CALORIES_BURNT, ActivitySummaryEntries.UNIT_KCAL);
                builder.addByte(ActivitySummaryEntries.HR_AVG, ActivitySummaryEntries.UNIT_BPM);
                builder.addByte(ActivitySummaryEntries.HR_MAX, ActivitySummaryEntries.UNIT_BPM);
                builder.addByte(ActivitySummaryEntries.HR_MIN, ActivitySummaryEntries.UNIT_BPM);
                builder.addUnknown(6);
                builder.addFloat(ActivitySummaryEntries.TRAINING_EFFECT_AEROBIC, "");
                builder.addUnknown(1);
                builder.addUnknown(1);
                builder.addShort(ActivitySummaryEntries.RECOVERY_TIME, ActivitySummaryEntries.UNIT_HOURS);
                builder.addInt(ActivitySummaryEntries.HR_ZONE_EXTREME, ActivitySummaryEntries.UNIT_SECONDS);
                builder.addInt(ActivitySummaryEntries.HR_ZONE_ANAEROBIC, ActivitySummaryEntries.UNIT_SECONDS);
                builder.addInt(ActivitySummaryEntries.HR_ZONE_AEROBIC, ActivitySummaryEntries.UNIT_SECONDS);
                builder.addInt(ActivitySummaryEntries.HR_ZONE_FAT_BURN, ActivitySummaryEntries.UNIT_SECONDS);
                builder.addInt(ActivitySummaryEntries.HR_ZONE_WARM_UP, ActivitySummaryEntries.UNIT_SECONDS);
                builder.addUnknown(2);
                builder.addUnknown(4);
                builder.addFloat(ActivitySummaryEntries.TRAINING_EFFECT_ANAEROBIC, "");
                builder.addUnknown(3);
                return builder.build();
            default:
                LOG.warn("Unable to parse workout summary version {}", Integer.valueOf(fileId.getVersion()));
                return null;
        }
    }

    private XiaomiSimpleActivityParser getIndoorCyclingParser(XiaomiActivityFileId fileId) {
        int version = fileId.getVersion();
        switch (version) {
            case 8:
                XiaomiSimpleActivityParser.Builder builder = new XiaomiSimpleActivityParser.Builder();
                builder.setHeaderSize(7);
                builder.addInt(ActivitySummaryEntries.TIME_START, ActivitySummaryEntries.UNIT_UNIX_EPOCH_SECONDS);
                builder.addInt(ActivitySummaryEntries.TIME_END, ActivitySummaryEntries.UNIT_UNIX_EPOCH_SECONDS);
                builder.addInt(ActivitySummaryEntries.ACTIVE_SECONDS, ActivitySummaryEntries.UNIT_SECONDS);
                builder.addUnknown(4);
                builder.addShort(ActivitySummaryEntries.CALORIES_BURNT, ActivitySummaryEntries.UNIT_KCAL);
                builder.addUnknown(4);
                builder.addByte(ActivitySummaryEntries.HR_AVG, ActivitySummaryEntries.UNIT_BPM);
                builder.addByte(ActivitySummaryEntries.HR_MAX, ActivitySummaryEntries.UNIT_BPM);
                builder.addByte(ActivitySummaryEntries.HR_MIN, ActivitySummaryEntries.UNIT_BPM);
                builder.addFloat(ActivitySummaryEntries.TRAINING_EFFECT_AEROBIC, "");
                builder.addUnknown(1);
                builder.addUnknown(1);
                builder.addShort(ActivitySummaryEntries.RECOVERY_TIME, ActivitySummaryEntries.UNIT_HOURS);
                builder.addInt(ActivitySummaryEntries.HR_ZONE_EXTREME, ActivitySummaryEntries.UNIT_SECONDS);
                builder.addInt(ActivitySummaryEntries.HR_ZONE_ANAEROBIC, ActivitySummaryEntries.UNIT_SECONDS);
                builder.addInt(ActivitySummaryEntries.HR_ZONE_AEROBIC, ActivitySummaryEntries.UNIT_SECONDS);
                builder.addInt(ActivitySummaryEntries.HR_ZONE_FAT_BURN, ActivitySummaryEntries.UNIT_SECONDS);
                builder.addInt(ActivitySummaryEntries.HR_ZONE_WARM_UP, ActivitySummaryEntries.UNIT_SECONDS);
                builder.addUnknown(2);
                builder.addUnknown(4);
                builder.addFloat(ActivitySummaryEntries.TRAINING_EFFECT_ANAEROBIC, "");
                builder.addUnknown(3);
                builder.addInt("configuredTimeGoal", ActivitySummaryEntries.UNIT_SECONDS);
                builder.addShort("configuredCaloriesGoal", ActivitySummaryEntries.UNIT_KCAL);
                builder.addShort("maximumCaloriesGoal", ActivitySummaryEntries.UNIT_KCAL);
                builder.addUnknown(28);
                builder.addShort(ActivitySummaryEntries.WORKOUT_LOAD, "");
                builder.addUnknown(24);
                builder.addByte("configuredSets", "");
                builder.addUnknown(13);
                builder.addInt("startTime2", ActivitySummaryEntries.UNIT_SECONDS);
                builder.addInt("endTime2", ActivitySummaryEntries.UNIT_SECONDS);
                builder.addInt("goal", "");
                builder.addInt("duration2", ActivitySummaryEntries.UNIT_SECONDS);
                builder.addInt("intervalTime", ActivitySummaryEntries.UNIT_SECONDS);
                builder.addUnknown(56);
                builder.addInt("hrZoneExtreme2", ActivitySummaryEntries.UNIT_SECONDS);
                builder.addInt("hrZoneAnaerobic2", ActivitySummaryEntries.UNIT_SECONDS);
                builder.addInt("hrZoneAerobic2", ActivitySummaryEntries.UNIT_SECONDS);
                builder.addInt("hrZoneFatBurn2", ActivitySummaryEntries.UNIT_SECONDS);
                builder.addInt("hrZoneWarmUp2", ActivitySummaryEntries.UNIT_SECONDS);
                builder.addUnknown(16);
                builder.addShort("vitality_gain", "");
                builder.addShort("training_load2", "");
                builder.addShort("recovery_time2", ActivitySummaryEntries.UNIT_HOURS);
                return builder.build();
            default:
                LOG.warn("Unable to parse workout summary version {}", Integer.valueOf(fileId.getVersion()));
                return null;
        }
    }

    private XiaomiSimpleActivityParser getOutdoorWalkingV1Parser(XiaomiActivityFileId fileId) {
        int version = fileId.getVersion();
        switch (version) {
            case 4:
                XiaomiSimpleActivityParser.Builder builder = new XiaomiSimpleActivityParser.Builder();
                builder.setHeaderSize(4);
                builder.addInt(ActivitySummaryEntries.TIME_START, ActivitySummaryEntries.UNIT_UNIX_EPOCH_SECONDS);
                builder.addInt(ActivitySummaryEntries.TIME_END, ActivitySummaryEntries.UNIT_UNIX_EPOCH_SECONDS);
                builder.addInt(ActivitySummaryEntries.ACTIVE_SECONDS, ActivitySummaryEntries.UNIT_SECONDS);
                builder.addInt(ActivitySummaryEntries.DISTANCE_METERS, ActivitySummaryEntries.UNIT_METERS);
                builder.addInt(ActivitySummaryEntries.CALORIES_BURNT, ActivitySummaryEntries.UNIT_KCAL);
                builder.addInt(ActivitySummaryEntries.PACE_MAX, ActivitySummaryEntries.UNIT_SECONDS_PER_M);
                builder.addInt(ActivitySummaryEntries.PACE_MIN, ActivitySummaryEntries.UNIT_SECONDS_PER_M);
                builder.addUnknown(4);
                builder.addInt("steps", ActivitySummaryEntries.UNIT_STEPS);
                builder.addUnknown(2);
                builder.addByte(ActivitySummaryEntries.HR_AVG, ActivitySummaryEntries.UNIT_BPM);
                builder.addByte(ActivitySummaryEntries.HR_MAX, ActivitySummaryEntries.UNIT_BPM);
                builder.addByte(ActivitySummaryEntries.HR_MIN, ActivitySummaryEntries.UNIT_BPM);
                builder.addUnknown(20);
                builder.addFloat("recoveryValue", "recoveryValue");
                builder.addUnknown(9);
                builder.addByte(ActivitySummaryEntries.RECOVERY_TIME, ActivitySummaryEntries.UNIT_SECONDS);
                builder.addUnknown(2);
                builder.addInt(ActivitySummaryEntries.HR_ZONE_EXTREME, ActivitySummaryEntries.UNIT_SECONDS);
                builder.addInt(ActivitySummaryEntries.HR_ZONE_ANAEROBIC, ActivitySummaryEntries.UNIT_SECONDS);
                builder.addInt(ActivitySummaryEntries.HR_ZONE_AEROBIC, ActivitySummaryEntries.UNIT_SECONDS);
                builder.addInt(ActivitySummaryEntries.HR_ZONE_FAT_BURN, ActivitySummaryEntries.UNIT_SECONDS);
                builder.addInt(ActivitySummaryEntries.HR_ZONE_WARM_UP, ActivitySummaryEntries.UNIT_SECONDS);
                builder.addInt("configured_time_goal", ActivitySummaryEntries.UNIT_SECONDS);
                return builder.build();
            default:
                LOG.warn("Unable to parse workout summary version {}", Integer.valueOf(fileId.getVersion()));
                return null;
        }
    }

    private XiaomiSimpleActivityParser getOutdoorWalkingV2Parser(XiaomiActivityFileId fileId) {
        int headerSize;
        int version = fileId.getVersion();
        switch (version) {
            case 4:
                headerSize = 7;
                break;
            case 5:
            case 6:
                headerSize = 9;
                break;
            default:
                LOG.warn("Unable to parse workout summary version {}", Integer.valueOf(fileId.getVersion()));
                return null;
        }
        XiaomiSimpleActivityParser.Builder builder = new XiaomiSimpleActivityParser.Builder();
        builder.setHeaderSize(headerSize);
        builder.addShort(XiaomiSimpleActivityParser.XIAOMI_WORKOUT_TYPE, XiaomiSimpleActivityParser.XIAOMI_WORKOUT_TYPE);
        builder.addInt(ActivitySummaryEntries.TIME_START, ActivitySummaryEntries.UNIT_UNIX_EPOCH_SECONDS);
        builder.addInt(ActivitySummaryEntries.TIME_END, ActivitySummaryEntries.UNIT_UNIX_EPOCH_SECONDS);
        builder.addInt(ActivitySummaryEntries.ACTIVE_SECONDS, ActivitySummaryEntries.UNIT_SECONDS);
        builder.addUnknown(4);
        builder.addInt(ActivitySummaryEntries.DISTANCE_METERS, ActivitySummaryEntries.UNIT_METERS);
        builder.addUnknown(2);
        builder.addShort(ActivitySummaryEntries.CALORIES_BURNT, ActivitySummaryEntries.UNIT_KCAL);
        if (version >= 5) {
            builder.addInt(ActivitySummaryEntries.PACE_AVG_SECONDS_KM, ActivitySummaryEntries.UNIT_SECONDS_PER_KM);
        }
        builder.addInt(ActivitySummaryEntries.PACE_MAX, ActivitySummaryEntries.UNIT_SECONDS_PER_KM);
        builder.addInt(ActivitySummaryEntries.PACE_MIN, ActivitySummaryEntries.UNIT_SECONDS_PER_KM);
        if (version >= 5) {
            builder.addFloat(ActivitySummaryEntries.SPEED_AVG, ActivitySummaryEntries.UNIT_KMPH);
        }
        builder.addFloat(ActivitySummaryEntries.SPEED_MAX, ActivitySummaryEntries.UNIT_KMPH);
        builder.addInt("steps", ActivitySummaryEntries.UNIT_STEPS);
        if (version >= 5) {
            builder.addUnknown(4);
        }
        builder.addUnknown(2);
        builder.addByte(ActivitySummaryEntries.HR_AVG, ActivitySummaryEntries.UNIT_BPM);
        builder.addByte(ActivitySummaryEntries.HR_MAX, ActivitySummaryEntries.UNIT_BPM);
        builder.addByte(ActivitySummaryEntries.HR_MIN, ActivitySummaryEntries.UNIT_BPM);
        builder.addUnknown(20);
        builder.addFloat("recoveryValue", CallerData.f129NA);
        builder.addUnknown(9);
        builder.addByte(ActivitySummaryEntries.RECOVERY_TIME, ActivitySummaryEntries.UNIT_HOURS);
        builder.addUnknown(2);
        builder.addInt(ActivitySummaryEntries.HR_ZONE_EXTREME, ActivitySummaryEntries.UNIT_SECONDS);
        builder.addInt(ActivitySummaryEntries.HR_ZONE_ANAEROBIC, ActivitySummaryEntries.UNIT_SECONDS);
        builder.addInt(ActivitySummaryEntries.HR_ZONE_AEROBIC, ActivitySummaryEntries.UNIT_SECONDS);
        builder.addInt(ActivitySummaryEntries.HR_ZONE_FAT_BURN, ActivitySummaryEntries.UNIT_SECONDS);
        builder.addInt(ActivitySummaryEntries.HR_ZONE_WARM_UP, ActivitySummaryEntries.UNIT_SECONDS);
        builder.addInt("configuredTimeGoal", ActivitySummaryEntries.UNIT_SECONDS);
        builder.addShort("configuredCaloriesGoal", ActivitySummaryEntries.UNIT_KCAL);
        builder.addInt("configuredDistanceGoal", ActivitySummaryEntries.UNIT_METERS);
        builder.addUnknown(11);
        builder.addShort(ActivitySummaryEntries.WORKOUT_LOAD, "");
        builder.addUnknown(24);
        builder.addByte("averageHR2", ActivitySummaryEntries.UNIT_BPM);
        builder.addByte("maxHR2", ActivitySummaryEntries.UNIT_BPM);
        builder.addByte("minHR2", ActivitySummaryEntries.UNIT_BPM);
        builder.addUnknown(2);
        builder.addByte(ActivitySummaryEntries.CADENCE_AVG, ActivitySummaryEntries.UNIT_SPM);
        return builder.build();
    }

    private XiaomiSimpleActivityParser getOutdoorCyclingParser(XiaomiActivityFileId fileId) {
        int version = fileId.getVersion();
        switch (version) {
            case 4:
            case 5:
                XiaomiSimpleActivityParser.Builder builder = new XiaomiSimpleActivityParser.Builder();
                builder.setHeaderSize(6);
                builder.addShort(XiaomiSimpleActivityParser.XIAOMI_WORKOUT_TYPE, XiaomiSimpleActivityParser.XIAOMI_WORKOUT_TYPE);
                builder.addInt(ActivitySummaryEntries.TIME_START, ActivitySummaryEntries.UNIT_UNIX_EPOCH_SECONDS);
                builder.addInt(ActivitySummaryEntries.TIME_END, ActivitySummaryEntries.UNIT_UNIX_EPOCH_SECONDS);
                builder.addInt(ActivitySummaryEntries.ACTIVE_SECONDS, ActivitySummaryEntries.UNIT_SECONDS);
                builder.addUnknown(4);
                builder.addInt(ActivitySummaryEntries.DISTANCE_METERS, ActivitySummaryEntries.UNIT_METERS);
                builder.addUnknown(2);
                builder.addShort(ActivitySummaryEntries.CALORIES_BURNT, ActivitySummaryEntries.UNIT_KCAL);
                builder.addUnknown(4);
                builder.addUnknown(4);
                if (version >= 5) {
                    builder.addFloat(ActivitySummaryEntries.SPEED_AVG, ActivitySummaryEntries.UNIT_KMPH);
                }
                builder.addFloat(ActivitySummaryEntries.SPEED_MAX, ActivitySummaryEntries.UNIT_KMPH);
                builder.addByte(ActivitySummaryEntries.HR_AVG, ActivitySummaryEntries.UNIT_BPM);
                builder.addByte(ActivitySummaryEntries.HR_MAX, ActivitySummaryEntries.UNIT_BPM);
                builder.addByte(ActivitySummaryEntries.HR_MIN, ActivitySummaryEntries.UNIT_BPM);
                builder.addFloat(ActivitySummaryEntries.ELEVATION_GAIN, ActivitySummaryEntries.UNIT_METERS);
                builder.addFloat(ActivitySummaryEntries.ELEVATION_LOSS, ActivitySummaryEntries.UNIT_METERS);
                builder.addFloat(ActivitySummaryEntries.ALTITUDE_AVG, ActivitySummaryEntries.UNIT_METERS);
                builder.addFloat(ActivitySummaryEntries.ALTITUDE_MAX, ActivitySummaryEntries.UNIT_METERS);
                builder.addFloat(ActivitySummaryEntries.ALTITUDE_MIN, ActivitySummaryEntries.UNIT_METERS);
                builder.addFloat(ActivitySummaryEntries.TRAINING_EFFECT_AEROBIC, "");
                builder.addUnknown(1);
                builder.addFloat(ActivitySummaryEntries.TRAINING_EFFECT_ANAEROBIC, "");
                builder.addUnknown(1);
                builder.addByte(ActivitySummaryEntries.MAXIMUM_OXYGEN_UPTAKE, ActivitySummaryEntries.UNIT_ML_KG_MIN);
                builder.addUnknown(1);
                builder.addUnknown(1);
                builder.addShort(ActivitySummaryEntries.RECOVERY_TIME, ActivitySummaryEntries.UNIT_HOURS);
                builder.addUnknown(1);
                builder.addInt(ActivitySummaryEntries.HR_ZONE_EXTREME, ActivitySummaryEntries.UNIT_SECONDS);
                builder.addInt(ActivitySummaryEntries.HR_ZONE_ANAEROBIC, ActivitySummaryEntries.UNIT_SECONDS);
                builder.addInt(ActivitySummaryEntries.HR_ZONE_AEROBIC, ActivitySummaryEntries.UNIT_SECONDS);
                builder.addInt(ActivitySummaryEntries.HR_ZONE_FAT_BURN, ActivitySummaryEntries.UNIT_SECONDS);
                builder.addInt(ActivitySummaryEntries.HR_ZONE_WARM_UP, ActivitySummaryEntries.UNIT_SECONDS);
                return builder.build();
            default:
                LOG.warn("Unable to parse workout summary version {}", Integer.valueOf(fileId.getVersion()));
                return null;
        }
    }

    private XiaomiSimpleActivityParser getHiitParser(XiaomiActivityFileId fileId) {
        int version = fileId.getVersion();
        switch (version) {
            case 5:
                XiaomiSimpleActivityParser.Builder builder = new XiaomiSimpleActivityParser.Builder();
                builder.setHeaderSize(4);
                builder.addInt(ActivitySummaryEntries.TIME_START, ActivitySummaryEntries.UNIT_UNIX_EPOCH_SECONDS);
                builder.addInt(ActivitySummaryEntries.TIME_END, ActivitySummaryEntries.UNIT_UNIX_EPOCH_SECONDS);
                builder.addInt(ActivitySummaryEntries.ACTIVE_SECONDS, ActivitySummaryEntries.UNIT_SECONDS);
                builder.addShort(ActivitySummaryEntries.CALORIES_BURNT, ActivitySummaryEntries.UNIT_KCAL);
                builder.addByte(ActivitySummaryEntries.HR_AVG, ActivitySummaryEntries.UNIT_BPM);
                builder.addByte(ActivitySummaryEntries.HR_MAX, ActivitySummaryEntries.UNIT_BPM);
                builder.addByte(ActivitySummaryEntries.HR_MIN, ActivitySummaryEntries.UNIT_BPM);
                builder.addFloat(ActivitySummaryEntries.TRAINING_EFFECT_AEROBIC, "");
                builder.addUnknown(1);
                builder.addUnknown(1);
                builder.addShort(ActivitySummaryEntries.RECOVERY_TIME, ActivitySummaryEntries.UNIT_HOURS);
                builder.addInt(ActivitySummaryEntries.HR_ZONE_EXTREME, ActivitySummaryEntries.UNIT_SECONDS);
                builder.addInt(ActivitySummaryEntries.HR_ZONE_ANAEROBIC, ActivitySummaryEntries.UNIT_SECONDS);
                builder.addInt(ActivitySummaryEntries.HR_ZONE_AEROBIC, ActivitySummaryEntries.UNIT_SECONDS);
                builder.addInt(ActivitySummaryEntries.HR_ZONE_FAT_BURN, ActivitySummaryEntries.UNIT_SECONDS);
                builder.addInt(ActivitySummaryEntries.HR_ZONE_WARM_UP, ActivitySummaryEntries.UNIT_SECONDS);
                return builder.build();
            default:
                LOG.warn("Unable to parse workout summary version {}", Integer.valueOf(fileId.getVersion()));
                return null;
        }
    }

    private XiaomiSimpleActivityParser getPoolSwimmingParser(XiaomiActivityFileId fileId) {
        int version = fileId.getVersion();
        switch (version) {
            case 6:
                XiaomiSimpleActivityParser.Builder builder = new XiaomiSimpleActivityParser.Builder();
                builder.setHeaderSize(4);
                builder.addInt(ActivitySummaryEntries.TIME_START, ActivitySummaryEntries.UNIT_UNIX_EPOCH_SECONDS);
                builder.addInt(ActivitySummaryEntries.TIME_END, ActivitySummaryEntries.UNIT_UNIX_EPOCH_SECONDS);
                builder.addInt(ActivitySummaryEntries.ACTIVE_SECONDS, ActivitySummaryEntries.UNIT_SECONDS);
                builder.addInt(ActivitySummaryEntries.DISTANCE_METERS, ActivitySummaryEntries.UNIT_METERS);
                builder.addShort(ActivitySummaryEntries.CALORIES_BURNT, ActivitySummaryEntries.UNIT_KCAL);
                builder.addUnknown(11);
                builder.addShort(ActivitySummaryEntries.STROKES, ActivitySummaryEntries.UNIT_STROKES);
                builder.addByte(ActivitySummaryEntries.SWIM_STYLE, "");
                builder.addUnknown(1);
                builder.addShort("laps", ActivitySummaryEntries.UNIT_LAPS);
                builder.addShort(ActivitySummaryEntries.SWOLF_AVG, "");
                builder.addUnknown(2);
                builder.addByte("configuredLaneLength", ActivitySummaryEntries.UNIT_METERS);
                builder.addUnknown(6);
                builder.addInt("configuredTimeGoal", ActivitySummaryEntries.UNIT_SECONDS);
                builder.addShort("configuredCaloriesGoal", ActivitySummaryEntries.UNIT_KCAL);
                builder.addUnknown(8);
                builder.addByte("configuredLengthsGoal", "");
                builder.addUnknown(14);
                builder.addByte("vitality_gain", "");
                builder.addUnknown(60);
                builder.addInt(ActivitySummaryEntries.LAP_PACE_AVERAGE, ActivitySummaryEntries.UNIT_SECONDS);
                builder.addInt(ActivitySummaryEntries.PACE_MAX, ActivitySummaryEntries.UNIT_SECONDS);
                builder.addUnknown(4);
                builder.addInt(ActivitySummaryEntries.STROKE_RATE_AVG, ActivitySummaryEntries.UNIT_STROKES_PER_MINUTE);
                builder.addUnknown(14);
                builder.addShort("minSWOLF", "");
                builder.addShort("maxSWOLF", "");
                return builder.build();
            default:
                LOG.warn("Unable to parse workout summary version {}", Integer.valueOf(fileId.getVersion()));
                return null;
        }
    }
}
