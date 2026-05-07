package id.icapps.savera.devices.huami;

import id.icapps.savera.entities.BaseActivitySummary;
import id.icapps.savera.model.ActivityKind;
import id.icapps.savera.model.ActivitySummaryData;
import id.icapps.savera.model.ActivitySummaryEntries;
import id.icapps.savera.model.ActivitySummaryParser;
import id.icapps.savera.service.btle.BLETypeConversions;
import id.icapps.savera.service.devices.huami.AbstractHuamiActivityDetailsParser;
import id.icapps.savera.service.devices.huami.HuamiActivityDetailsParser;
import id.icapps.savera.service.devices.huami.HuamiSportsActivityType;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Date;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes4.dex */
public class HuamiActivitySummaryParser implements ActivitySummaryParser {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) HuamiActivityDetailsParser.class);
    protected ActivitySummaryData summaryData = new ActivitySummaryData();

    @Override // id.icapps.savera.model.ActivitySummaryParser
    public BaseActivitySummary parseBinaryData(BaseActivitySummary summary, boolean forDetails) {
        Date startTime = summary.getStartTime();
        if (startTime == null) {
            LOG.error("Due to a bug, we can only parse the summary when startTime is already set");
            return null;
        }
        this.summaryData = new ActivitySummaryData();
        parseBinaryData(summary, startTime);
        summary.setSummaryData(this.summaryData.toString());
        return summary;
    }

    public AbstractHuamiActivityDetailsParser getDetailsParser(BaseActivitySummary summary) {
        return new HuamiActivityDetailsParser(summary);
    }

    protected void parseBinaryData(BaseActivitySummary summary, Date startTime) {
        float distanceMeters;
        float ascentMeters;
        float descentMeters;
        float minAltitude;
        float maxAltitude;
        float caloriesBurnt;
        float maxSpeed;
        float maxPace;
        float minPace;
        int ascentSeconds;
        int ascentSeconds2;
        int steps;
        int descentSeconds;
        float averageStride;
        short averageKMPaceSeconds;
        short averageHR;
        int activeSeconds;
        int descentSeconds2;
        byte[] rawSummaryData = summary.getRawSummaryData();
        if (rawSummaryData == null) {
            return;
        }
        ByteBuffer buffer = ByteBuffer.wrap(rawSummaryData).order(ByteOrder.LITTLE_ENDIAN);
        short version = buffer.getShort();
        LOG.debug("Got sport summary version " + ((int) version) + " total bytes=" + buffer.capacity());
        ActivityKind activityKind = ActivityKind.UNKNOWN;
        int rawKind = BLETypeConversions.toUnsigned(buffer.getShort());
        try {
            HuamiSportsActivityType activityType = HuamiSportsActivityType.fromCode(rawKind);
            activityKind = activityType.toActivityKind();
        } catch (Exception ex) {
            LOG.error("Error mapping activity kind: " + ex.getMessage(), (Throwable) ex);
            this.summaryData.add("Raw Activity Kind", Integer.valueOf(rawKind), "");
        }
        summary.setActivityKind(activityKind.getCode());
        long timestamp_start = BLETypeConversions.toUnsigned(buffer.getInt()) * 1000;
        long timestamp_end = BLETypeConversions.toUnsigned(buffer.getInt()) * 1000;
        long duration = timestamp_end - timestamp_start;
        summary.setEndTime(new Date(startTime.getTime() + duration));
        int baseLongitude = buffer.getInt();
        int baseLatitude = buffer.getInt();
        int baseAltitude = buffer.getInt();
        summary.setBaseLongitude(Integer.valueOf(baseLongitude));
        summary.setBaseLatitude(Integer.valueOf(baseLatitude));
        summary.setBaseAltitude(Integer.valueOf(baseAltitude));
        float ascentDistance = 0.0f;
        float descentDistance = 0.0f;
        float flatDistance = 0.0f;
        float averageAltitude = 0.0f;
        float minSpeed = 0.0f;
        float averageSpeed = 0.0f;
        int maxCadence = 0;
        int minCadence = 0;
        int averageCadence = 0;
        int maxStride = 0;
        int minStride = 0;
        float totalStride = 0.0f;
        short maxHR = 0;
        short minHR = 0;
        int steps2 = 0;
        int activeSeconds2 = 0;
        int flatSeconds = 0;
        float averageStrokeDistance = 0.0f;
        float averageStrokesPerSecond = 0.0f;
        float averageLapPace = 0.0f;
        short strokes = 0;
        short swolfIndex = 0;
        byte swimStyle = 0;
        byte laps = 0;
        if (version >= 512) {
            if (version == 519) {
                buffer.get();
                minHR = buffer.getShort();
                buffer.position(140);
            } else if (version == 516) {
                buffer.position(buffer.position() + 4);
            }
            descentSeconds2 = buffer.getInt();
            activeSeconds = buffer.getInt();
            buffer.getInt();
            buffer.getInt();
            buffer.getInt();
            buffer.getInt();
            caloriesBurnt = buffer.getFloat();
            distanceMeters = buffer.getFloat();
            ascentMeters = buffer.getFloat();
            descentMeters = buffer.getFloat();
            maxAltitude = buffer.getFloat();
            minAltitude = buffer.getFloat();
            averageAltitude = buffer.getFloat();
            maxSpeed = buffer.getFloat();
            minSpeed = buffer.getFloat();
            averageSpeed = buffer.getFloat();
            minPace = buffer.getFloat();
            maxPace = buffer.getFloat();
            buffer.getFloat();
            maxCadence = Math.round(buffer.getFloat() * 60.0f);
            minCadence = Math.round(buffer.getFloat() * 60.0f);
            averageCadence = Math.round(buffer.getFloat() * 60.0f);
            maxStride = Math.round(buffer.getFloat() * 100.0f);
            minStride = Math.round(buffer.getFloat() * 100.0f);
            Math.round(buffer.getFloat() * 100.0f);
            buffer.getFloat();
            buffer.getInt();
            short averageHR2 = buffer.getShort();
            short averageKMPaceSeconds2 = buffer.getShort();
            float averageStride2 = buffer.getShort();
            maxHR = buffer.getShort();
            if (activityKind == ActivityKind.CYCLING || activityKind == ActivityKind.RUNNING || activityKind == ActivityKind.HIKING || activityKind == ActivityKind.CLIMBING) {
                buffer.getInt();
                ascentDistance = buffer.getFloat();
                int ascentSeconds3 = buffer.getInt() / 1000;
                descentDistance = buffer.getFloat();
                steps2 = ascentSeconds3;
                int descentSeconds3 = buffer.getInt() / 1000;
                flatDistance = buffer.getFloat();
                activeSeconds2 = descentSeconds3;
                int descentSeconds4 = buffer.getInt();
                flatSeconds = descentSeconds4 / 1000;
                averageStride = averageStride2;
                averageHR = averageHR2;
                averageKMPaceSeconds = averageKMPaceSeconds2;
            } else if (activityKind != ActivityKind.SWIMMING && activityKind != ActivityKind.SWIMMING_OPENWATER) {
                averageStride = averageStride2;
                averageHR = averageHR2;
                averageKMPaceSeconds = averageKMPaceSeconds2;
            } else {
                averageStrokeDistance = buffer.getFloat();
                buffer.getInt();
                buffer.getInt();
                buffer.getInt();
                buffer.getInt();
                buffer.getInt();
                averageStrokesPerSecond = buffer.getFloat();
                averageLapPace = buffer.getFloat();
                buffer.getInt();
                strokes = buffer.getShort();
                swolfIndex = buffer.getShort();
                swimStyle = buffer.get();
                laps = buffer.get();
                buffer.getInt();
                buffer.getInt();
                averageStride = averageStride2;
                averageHR = averageHR2;
                averageKMPaceSeconds = averageKMPaceSeconds2;
            }
        } else {
            distanceMeters = buffer.getFloat();
            ascentMeters = buffer.getFloat();
            descentMeters = buffer.getFloat();
            minAltitude = buffer.getFloat();
            maxAltitude = buffer.getFloat();
            buffer.getInt();
            buffer.getInt();
            buffer.getInt();
            buffer.getInt();
            int steps3 = buffer.getInt();
            int activeSeconds3 = buffer.getInt();
            caloriesBurnt = buffer.getFloat();
            maxSpeed = buffer.getFloat();
            maxPace = buffer.getFloat();
            minPace = buffer.getFloat();
            totalStride = buffer.getFloat();
            buffer.getInt();
            if (activityKind == ActivityKind.SWIMMING) {
                averageStrokeDistance = buffer.getFloat();
                averageStrokesPerSecond = buffer.getFloat();
                averageLapPace = buffer.getFloat();
                strokes = buffer.getShort();
                swolfIndex = buffer.getShort();
                swimStyle = buffer.get();
                laps = buffer.get();
                buffer.getInt();
                buffer.getInt();
                buffer.getShort();
                ascentSeconds = 0;
                ascentSeconds2 = steps3;
                steps = 0;
                descentSeconds = activeSeconds3;
            } else {
                buffer.getInt();
                buffer.getInt();
                ascentSeconds = buffer.getInt() / 1000;
                buffer.getInt();
                ascentSeconds2 = steps3;
                steps = buffer.getInt() / 1000;
                buffer.getInt();
                descentSeconds = activeSeconds3;
                int flatSeconds2 = buffer.getInt() / 1000;
                this.summaryData.add(ActivitySummaryEntries.ASCENT_SECONDS, Integer.valueOf(ascentSeconds), ActivitySummaryEntries.UNIT_SECONDS);
                this.summaryData.add(ActivitySummaryEntries.DESCENT_SECONDS, Integer.valueOf(steps), ActivitySummaryEntries.UNIT_SECONDS);
                this.summaryData.add(ActivitySummaryEntries.FLAT_SECONDS, Integer.valueOf(flatSeconds2), ActivitySummaryEntries.UNIT_SECONDS);
                flatSeconds = flatSeconds2;
            }
            short averageHR3 = buffer.getShort();
            short averageKMPaceSeconds3 = buffer.getShort();
            int i = ascentSeconds2;
            steps2 = ascentSeconds;
            averageStride = buffer.getShort();
            averageKMPaceSeconds = averageKMPaceSeconds3;
            averageHR = averageHR3;
            activeSeconds = descentSeconds;
            activeSeconds2 = steps;
            descentSeconds2 = i;
        }
        this.summaryData.add(ActivitySummaryEntries.ASCENT_SECONDS, Integer.valueOf(steps2), ActivitySummaryEntries.UNIT_SECONDS);
        this.summaryData.add(ActivitySummaryEntries.DESCENT_SECONDS, Integer.valueOf(activeSeconds2), ActivitySummaryEntries.UNIT_SECONDS);
        this.summaryData.add(ActivitySummaryEntries.FLAT_SECONDS, Integer.valueOf(flatSeconds), ActivitySummaryEntries.UNIT_SECONDS);
        this.summaryData.add(ActivitySummaryEntries.ASCENT_DISTANCE, Float.valueOf(ascentDistance), ActivitySummaryEntries.UNIT_METERS);
        this.summaryData.add(ActivitySummaryEntries.DESCENT_DISTANCE, Float.valueOf(descentDistance), ActivitySummaryEntries.UNIT_METERS);
        this.summaryData.add(ActivitySummaryEntries.FLAT_DISTANCE, Float.valueOf(flatDistance), ActivitySummaryEntries.UNIT_METERS);
        this.summaryData.add(ActivitySummaryEntries.DISTANCE_METERS, Float.valueOf(distanceMeters), ActivitySummaryEntries.UNIT_METERS);
        this.summaryData.add(ActivitySummaryEntries.ASCENT_METERS, Float.valueOf(ascentMeters), ActivitySummaryEntries.UNIT_METERS);
        this.summaryData.add(ActivitySummaryEntries.DESCENT_METERS, Float.valueOf(descentMeters), ActivitySummaryEntries.UNIT_METERS);
        if (maxAltitude != -100000.0f) {
            this.summaryData.add(ActivitySummaryEntries.ALTITUDE_MAX, Float.valueOf(maxAltitude), ActivitySummaryEntries.UNIT_METERS);
        }
        if (minAltitude != 100000.0f) {
            this.summaryData.add(ActivitySummaryEntries.ALTITUDE_MIN, Float.valueOf(minAltitude), ActivitySummaryEntries.UNIT_METERS);
        }
        if (minAltitude != 100000.0f) {
            this.summaryData.add(ActivitySummaryEntries.ALTITUDE_AVG, Float.valueOf(averageAltitude), ActivitySummaryEntries.UNIT_METERS);
        }
        this.summaryData.add("steps", Integer.valueOf(descentSeconds2), ActivitySummaryEntries.UNIT_STEPS);
        this.summaryData.add(ActivitySummaryEntries.ACTIVE_SECONDS, Integer.valueOf(activeSeconds), ActivitySummaryEntries.UNIT_SECONDS);
        this.summaryData.add(ActivitySummaryEntries.CALORIES_BURNT, Float.valueOf(caloriesBurnt), ActivitySummaryEntries.UNIT_KCAL);
        this.summaryData.add(ActivitySummaryEntries.SPEED_MAX, Float.valueOf(maxSpeed), ActivitySummaryEntries.UNIT_METERS_PER_SECOND);
        this.summaryData.add(ActivitySummaryEntries.SPEED_MIN, Float.valueOf(minSpeed), ActivitySummaryEntries.UNIT_METERS_PER_SECOND);
        this.summaryData.add(ActivitySummaryEntries.SPEED_AVG, Float.valueOf(averageSpeed), ActivitySummaryEntries.UNIT_METERS_PER_SECOND);
        this.summaryData.add(ActivitySummaryEntries.CADENCE_MAX, Integer.valueOf(maxCadence), ActivitySummaryEntries.UNIT_SPM);
        this.summaryData.add(ActivitySummaryEntries.CADENCE_MIN, Integer.valueOf(minCadence), ActivitySummaryEntries.UNIT_SPM);
        this.summaryData.add(ActivitySummaryEntries.CADENCE_AVG, Integer.valueOf(averageCadence), ActivitySummaryEntries.UNIT_SPM);
        if (activityKind != ActivityKind.ELLIPTICAL_TRAINER && activityKind != ActivityKind.JUMP_ROPING && activityKind != ActivityKind.EXERCISE && activityKind != ActivityKind.YOGA && activityKind != ActivityKind.INDOOR_CYCLING) {
            this.summaryData.add(ActivitySummaryEntries.PACE_MIN, Float.valueOf(minPace), ActivitySummaryEntries.UNIT_SECONDS_PER_M);
            this.summaryData.add(ActivitySummaryEntries.PACE_MAX, Float.valueOf(maxPace), ActivitySummaryEntries.UNIT_SECONDS_PER_M);
        }
        this.summaryData.add(ActivitySummaryEntries.STRIDE_TOTAL, Float.valueOf(totalStride), ActivitySummaryEntries.UNIT_METERS);
        this.summaryData.add(ActivitySummaryEntries.HR_AVG, Short.valueOf(averageHR), ActivitySummaryEntries.UNIT_BPM);
        this.summaryData.add(ActivitySummaryEntries.HR_MAX, Short.valueOf(maxHR), ActivitySummaryEntries.UNIT_BPM);
        this.summaryData.add(ActivitySummaryEntries.HR_MIN, Short.valueOf(minHR), ActivitySummaryEntries.UNIT_BPM);
        this.summaryData.add(ActivitySummaryEntries.PACE_AVG_SECONDS_KM, Short.valueOf(averageKMPaceSeconds), ActivitySummaryEntries.UNIT_SECONDS_PER_KM);
        this.summaryData.add(ActivitySummaryEntries.STRIDE_AVG, Float.valueOf(averageStride), ActivitySummaryEntries.UNIT_CM);
        this.summaryData.add(ActivitySummaryEntries.STRIDE_MAX, Integer.valueOf(maxStride), ActivitySummaryEntries.UNIT_CM);
        this.summaryData.add(ActivitySummaryEntries.STRIDE_MIN, Integer.valueOf(minStride), ActivitySummaryEntries.UNIT_CM);
        if (activityKind == ActivityKind.SWIMMING || activityKind == ActivityKind.SWIMMING_OPENWATER) {
            this.summaryData.add(ActivitySummaryEntries.STROKE_DISTANCE_AVG, Float.valueOf(averageStrokeDistance), ActivitySummaryEntries.UNIT_METERS);
            this.summaryData.add(ActivitySummaryEntries.STROKE_AVG_PER_SECOND, Float.valueOf(averageStrokesPerSecond), ActivitySummaryEntries.UNIT_STROKES_PER_SECOND);
            this.summaryData.add(ActivitySummaryEntries.LAP_PACE_AVERAGE, Float.valueOf(averageLapPace), "second");
            this.summaryData.add(ActivitySummaryEntries.STROKES, Short.valueOf(strokes), ActivitySummaryEntries.STROKES);
            this.summaryData.add(ActivitySummaryEntries.SWOLF_INDEX, Short.valueOf(swolfIndex), "swolf_index");
            String swimStyleName = "unknown";
            switch (swimStyle) {
                case 1:
                    swimStyleName = "breaststroke";
                    break;
                case 2:
                    swimStyleName = "freestyle";
                    break;
                case 3:
                    swimStyleName = "backstroke";
                    break;
                case 4:
                    swimStyleName = "medley";
                    break;
            }
            this.summaryData.add(ActivitySummaryEntries.SWIM_STYLE, swimStyleName);
            this.summaryData.add("laps", Byte.valueOf(laps), "laps");
        }
    }
}
