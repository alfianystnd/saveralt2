package id.icapps.savera.devices.huami.zeppos;

import com.google.protobuf.InvalidProtocolBufferException;
import id.icapps.savera.activities.workouts.entries.ActivitySummaryProgressEntry;
import id.icapps.savera.devices.huami.HuamiActivitySummaryParser;
import id.icapps.savera.entities.BaseActivitySummary;
import id.icapps.savera.model.ActivityKind;
import id.icapps.savera.model.ActivitySummaryEntries;
import id.icapps.savera.proto.HuamiProtos;
import id.icapps.savera.service.devices.huami.AbstractHuamiActivityDetailsParser;
import id.icapps.savera.service.devices.huami.zeppos.ZeppOsActivityDetailsParser;
import id.icapps.savera.service.devices.huami.zeppos.ZeppOsActivityType;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.function.ToIntFunction;
import org.apache.commons.lang3.ArrayUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.util.Collection;

/* loaded from: classes9.dex */
public class ZeppOsActivitySummaryParser extends HuamiActivitySummaryParser {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) ZeppOsActivitySummaryParser.class);

    @Override // id.icapps.savera.devices.huami.HuamiActivitySummaryParser
    public AbstractHuamiActivityDetailsParser getDetailsParser(BaseActivitySummary summary) {
        return new ZeppOsActivityDetailsParser(summary);
    }

    @Override // id.icapps.savera.devices.huami.HuamiActivitySummaryParser
    protected void parseBinaryData(BaseActivitySummary summary, Date startTime) {
        ActivityKind activityKind;
        byte[] rawData = summary.getRawSummaryData();
        if (rawData == null) {
            return;
        }
        int version = (rawData[0] & 255) | ((rawData[1] & 255) << 8);
        if (version != 32768) {
            LOG.warn("Unexpected binary data version {}, parsing might fail", Integer.valueOf(version));
        }
        byte[] protobufData = ArrayUtils.subarray(rawData, 2, rawData.length);
        try {
            HuamiProtos.WorkoutSummary summaryProto = HuamiProtos.WorkoutSummary.parseFrom(protobufData);
            if (summaryProto.hasType()) {
                ZeppOsActivityType activityType = ZeppOsActivityType.fromCode((byte) summaryProto.getType().getType());
                if (activityType != null) {
                    activityKind = activityType.toActivityKind();
                } else {
                    LOG.warn("Unknown workout activity type code {}", String.format("0x%X", Integer.valueOf(summaryProto.getType().getType())));
                    activityKind = ActivityKind.UNKNOWN;
                }
                summary.setActivityKind(activityKind.getCode());
            }
            if (summaryProto.hasTime()) {
                int totalDuration = summaryProto.getTime().getTotalDuration();
                summary.setEndTime(new Date(startTime.getTime() + (totalDuration * 1000)));
                this.summaryData.add(ActivitySummaryEntries.ACTIVE_SECONDS, Integer.valueOf(summaryProto.getTime().getWorkoutDuration()), ActivitySummaryEntries.UNIT_SECONDS);
            }
            if (summaryProto.hasLocation()) {
                summary.setBaseLongitude(Integer.valueOf(summaryProto.getLocation().getBaseLongitude()));
                summary.setBaseLatitude(Integer.valueOf(summaryProto.getLocation().getBaseLatitude()));
                summary.setBaseAltitude(Integer.valueOf(summaryProto.getLocation().getBaseAltitude() / 2));
                this.summaryData.add(ActivitySummaryEntries.ALTITUDE_BASE, Float.valueOf(summaryProto.getLocation().getBaseAltitude() / 2.0f), ActivitySummaryEntries.UNIT_METERS);
            }
            if (summaryProto.hasHeartRate()) {
                this.summaryData.add(ActivitySummaryEntries.HR_AVG, Integer.valueOf(summaryProto.getHeartRate().getAvg()), ActivitySummaryEntries.UNIT_BPM);
                this.summaryData.add(ActivitySummaryEntries.HR_MAX, Integer.valueOf(summaryProto.getHeartRate().getMax()), ActivitySummaryEntries.UNIT_BPM);
                this.summaryData.add(ActivitySummaryEntries.HR_MIN, Integer.valueOf(summaryProto.getHeartRate().getMin()), ActivitySummaryEntries.UNIT_BPM);
            }
            if (summaryProto.hasSteps()) {
                this.summaryData.add(ActivitySummaryEntries.CADENCE_MAX, Float.valueOf(summaryProto.getSteps().getMaxCadence() * 60.0f), ActivitySummaryEntries.UNIT_SPM);
                this.summaryData.add(ActivitySummaryEntries.CADENCE_AVG, Float.valueOf(summaryProto.getSteps().getAvgCadence() * 60.0f), ActivitySummaryEntries.UNIT_SPM);
                this.summaryData.add(ActivitySummaryEntries.STRIDE_AVG, Integer.valueOf(summaryProto.getSteps().getAvgStride()), ActivitySummaryEntries.UNIT_CM);
                this.summaryData.add("steps", Integer.valueOf(summaryProto.getSteps().getSteps()), ActivitySummaryEntries.UNIT_STEPS);
            }
            if (summaryProto.hasDistance()) {
                this.summaryData.add(ActivitySummaryEntries.DISTANCE_METERS, Float.valueOf(summaryProto.getDistance().getDistance()), ActivitySummaryEntries.UNIT_METERS);
            }
            if (summaryProto.hasPace()) {
                this.summaryData.add(ActivitySummaryEntries.PACE_MAX, Float.valueOf(summaryProto.getPace().getBest()), ActivitySummaryEntries.UNIT_SECONDS_PER_M);
                this.summaryData.add(ActivitySummaryEntries.PACE_AVG_SECONDS_KM, Float.valueOf(summaryProto.getPace().getAvg() * 1000.0f), ActivitySummaryEntries.UNIT_SECONDS_PER_KM);
            }
            if (summaryProto.hasCalories()) {
                this.summaryData.add(ActivitySummaryEntries.CALORIES_BURNT, Integer.valueOf(summaryProto.getCalories().getCalories()), ActivitySummaryEntries.UNIT_KCAL);
            }
            if (summaryProto.hasHeartRateZones()) {
                if (summaryProto.getHeartRateZones().getZoneTimeCount() == 6) {
                    double totalTime = Collection.EL.stream(summaryProto.getHeartRateZones().getZoneTimeList()).mapToInt(new ToIntFunction() { // from class: id.icapps.savera.devices.huami.zeppos.ZeppOsActivitySummaryParser$$ExternalSyntheticLambda0
                        @Override // java.util.function.ToIntFunction
                        public final int applyAsInt(Object obj) {
                            int intValue;
                            intValue = ((Integer) obj).intValue();
                            return intValue;
                        }
                    }).sum();
                    List<String> zoneOrder = Arrays.asList(ActivitySummaryEntries.HR_ZONE_NA, ActivitySummaryEntries.HR_ZONE_WARM_UP, ActivitySummaryEntries.HR_ZONE_FAT_BURN, ActivitySummaryEntries.HR_ZONE_AEROBIC, ActivitySummaryEntries.HR_ZONE_ANAEROBIC, ActivitySummaryEntries.HR_ZONE_EXTREME);
                    int i = 0;
                    while (i < zoneOrder.size()) {
                        this.summaryData.add(zoneOrder.get(i), new ActivitySummaryProgressEntry(Integer.valueOf(summaryProto.getHeartRateZones().getZoneTime(i)), ActivitySummaryEntries.UNIT_SECONDS, (int) ((summaryProto.getHeartRateZones().getZoneTime(i) * 100) / totalTime)));
                        i++;
                        zoneOrder = zoneOrder;
                        rawData = rawData;
                    }
                } else {
                    LOG.warn("Unexpected number of HR zones {}", Integer.valueOf(summaryProto.getHeartRateZones().getZoneTimeCount()));
                }
            }
            if (summaryProto.hasTrainingEffect()) {
                this.summaryData.add(ActivitySummaryEntries.TRAINING_EFFECT_AEROBIC, Float.valueOf(summaryProto.getTrainingEffect().getAerobicTrainingEffect()), "");
                this.summaryData.add(ActivitySummaryEntries.TRAINING_EFFECT_ANAEROBIC, Float.valueOf(summaryProto.getTrainingEffect().getAnaerobicTrainingEffect()), "");
                this.summaryData.add(ActivitySummaryEntries.WORKOUT_LOAD, Integer.valueOf(summaryProto.getTrainingEffect().getCurrentWorkoutLoad()), "");
                this.summaryData.add(ActivitySummaryEntries.MAXIMUM_OXYGEN_UPTAKE, Integer.valueOf(summaryProto.getTrainingEffect().getMaximumOxygenUptake()), ActivitySummaryEntries.UNIT_ML_KG_MIN);
            }
            if (summaryProto.hasAltitude()) {
                this.summaryData.add(ActivitySummaryEntries.ALTITUDE_MAX, Float.valueOf(summaryProto.getAltitude().getMaxAltitude() / 200.0f), ActivitySummaryEntries.UNIT_METERS);
                this.summaryData.add(ActivitySummaryEntries.ALTITUDE_MIN, Float.valueOf(summaryProto.getAltitude().getMinAltitude() / 200.0f), ActivitySummaryEntries.UNIT_METERS);
                this.summaryData.add(ActivitySummaryEntries.ALTITUDE_AVG, Float.valueOf(summaryProto.getAltitude().getAvgAltitude() / 200.0f), ActivitySummaryEntries.UNIT_METERS);
                this.summaryData.add(ActivitySummaryEntries.ELEVATION_GAIN, Float.valueOf(summaryProto.getAltitude().getElevationGain() / 100.0f), ActivitySummaryEntries.UNIT_METERS);
                this.summaryData.add(ActivitySummaryEntries.ELEVATION_LOSS, Float.valueOf(summaryProto.getAltitude().getElevationLoss() / 100.0f), ActivitySummaryEntries.UNIT_METERS);
            }
            if (summaryProto.hasElevation()) {
                this.summaryData.add(ActivitySummaryEntries.ASCENT_SECONDS, Integer.valueOf(summaryProto.getElevation().getUphillTime()), ActivitySummaryEntries.UNIT_SECONDS);
                this.summaryData.add(ActivitySummaryEntries.DESCENT_SECONDS, Integer.valueOf(summaryProto.getElevation().getDownhillTime()), ActivitySummaryEntries.UNIT_SECONDS);
            }
            if (summaryProto.hasSwimmingData()) {
                this.summaryData.add("laps", Integer.valueOf(summaryProto.getSwimmingData().getLaps()), ActivitySummaryEntries.UNIT_LAPS);
                switch (summaryProto.getSwimmingData().getLaneLengthUnit()) {
                    case 0:
                        this.summaryData.add(ActivitySummaryEntries.LANE_LENGTH, Integer.valueOf(summaryProto.getSwimmingData().getLaneLength()), ActivitySummaryEntries.UNIT_METERS);
                        break;
                    case 1:
                        this.summaryData.add(ActivitySummaryEntries.LANE_LENGTH, Integer.valueOf(summaryProto.getSwimmingData().getLaneLength()), ActivitySummaryEntries.UNIT_YARD);
                        break;
                }
                switch (summaryProto.getSwimmingData().getStyle()) {
                    case 1:
                        this.summaryData.add(ActivitySummaryEntries.SWIM_STYLE, "breaststroke");
                        break;
                    case 2:
                        this.summaryData.add(ActivitySummaryEntries.SWIM_STYLE, "freestyle");
                        break;
                }
                this.summaryData.add(ActivitySummaryEntries.STROKES, Integer.valueOf(summaryProto.getSwimmingData().getStrokes()), ActivitySummaryEntries.UNIT_STROKES);
                this.summaryData.add(ActivitySummaryEntries.STROKE_RATE_AVG, Integer.valueOf(summaryProto.getSwimmingData().getAvgStrokeRate()), ActivitySummaryEntries.UNIT_STROKES_PER_MINUTE);
                this.summaryData.add(ActivitySummaryEntries.STROKE_RATE_MAX, Integer.valueOf(summaryProto.getSwimmingData().getMaxStrokeRate()), ActivitySummaryEntries.UNIT_STROKES_PER_MINUTE);
                this.summaryData.add(ActivitySummaryEntries.STROKE_DISTANCE_AVG, Integer.valueOf(summaryProto.getSwimmingData().getAvgDps()), ActivitySummaryEntries.UNIT_CM);
                this.summaryData.add(ActivitySummaryEntries.SWOLF_INDEX, Integer.valueOf(summaryProto.getSwimmingData().getSwolf()), "");
            }
        } catch (InvalidProtocolBufferException e) {
            LOG.error("Failed to parse summary protobuf data", (Throwable) e);
        }
    }
}
