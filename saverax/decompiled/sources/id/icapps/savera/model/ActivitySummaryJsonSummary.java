package id.icapps.savera.model;

import id.icapps.savera.activities.workouts.entries.ActivitySummaryEntry;
import id.icapps.savera.entities.BaseActivitySummary;
import java.util.Arrays;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import org.apache.commons.lang3.tuple.Pair;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes15.dex */
public class ActivitySummaryJsonSummary {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) ActivitySummaryJsonSummary.class);
    private final BaseActivitySummary baseActivitySummary;
    private Map<String, List<String>> groupData;
    private ActivitySummaryData summaryData;
    private Map<String, List<Pair<String, ActivitySummaryEntry>>> summaryGroupedList;
    private final ActivitySummaryParser summaryParser;

    public ActivitySummaryJsonSummary(ActivitySummaryParser summaryParser, BaseActivitySummary baseActivitySummary) {
        this.summaryParser = summaryParser;
        this.baseActivitySummary = baseActivitySummary;
    }

    private ActivitySummaryData setSummaryData(BaseActivitySummary item, boolean forDetails) {
        ActivitySummaryData summary = ActivitySummaryData.fromJson(getCorrectSummary(item, forDetails));
        if (summary == null) {
            return null;
        }
        if (item.getBaseAltitude() != null && item.getBaseAltitude().intValue() != -20000 && !summary.has(ActivitySummaryEntries.ALTITUDE_BASE)) {
            summary.add(ActivitySummaryEntries.ALTITUDE_BASE, item.getBaseAltitude(), ActivitySummaryEntries.UNIT_METERS);
        }
        if (!summary.has(ActivitySummaryEntries.PACE_AVG_SECONDS_KM) && !summary.has(ActivitySummaryEntries.SPEED_AVG) && summary.has(ActivitySummaryEntries.DISTANCE_METERS) && summary.has(ActivitySummaryEntries.ACTIVE_SECONDS)) {
            double distance = summary.getNumber(ActivitySummaryEntries.DISTANCE_METERS, 0).doubleValue();
            double duration = summary.getNumber(ActivitySummaryEntries.ACTIVE_SECONDS, 1).doubleValue();
            summary.add(ActivitySummaryEntries.SPEED_AVG, Double.valueOf(distance / duration), ActivitySummaryEntries.UNIT_METERS_PER_SECOND);
        }
        return summary;
    }

    public ActivitySummaryData getSummaryData(boolean forDetails) {
        if (this.summaryData == null) {
            this.summaryData = setSummaryData(this.baseActivitySummary, forDetails);
        }
        return this.summaryData;
    }

    private String getCorrectSummary(BaseActivitySummary item, boolean forDetails) {
        if (this.summaryParser == null) {
            return item.getSummaryData();
        }
        try {
            item = this.summaryParser.parseBinaryData(item, forDetails);
        } catch (Exception e) {
            LOG.error("Failed to re-parse corrected summary", (Throwable) e);
        }
        return item.getSummaryData();
    }

    public Map<String, List<Pair<String, ActivitySummaryEntry>>> getSummaryGroupedList() {
        if (this.summaryData == null) {
            this.summaryData = setSummaryData(this.baseActivitySummary, true);
        }
        if (this.summaryGroupedList == null) {
            this.summaryGroupedList = setSummaryGroupedList(this.summaryData);
        }
        return this.summaryGroupedList;
    }

    private Map<String, List<Pair<String, ActivitySummaryEntry>>> setSummaryGroupedList(ActivitySummaryData activitySummaryData) {
        this.groupData = createActivitySummaryGroups();
        if (activitySummaryData == null) {
            return null;
        }
        Map<String, List<Pair<String, ActivitySummaryEntry>>> activeGroups = new LinkedHashMap<>();
        Iterator<String> it = this.groupData.keySet().iterator();
        while (it.hasNext()) {
            activeGroups.put(it.next(), new LinkedList<>());
        }
        for (String key : activitySummaryData.getKeys()) {
            if (!key.startsWith("internal")) {
                ActivitySummaryEntry item = activitySummaryData.get(key);
                String groupName = item.getGroup() != null ? item.getGroup() : getDefaultGroup(key);
                List<Pair<String, ActivitySummaryEntry>> group = activeGroups.get(groupName);
                if (group == null) {
                    group = new LinkedList<>();
                    activeGroups.put(groupName, group);
                }
                group.add(Pair.m947of(key, item));
            }
        }
        Map<String, List<Pair<String, ActivitySummaryEntry>>> grouped = new LinkedHashMap<>();
        for (Map.Entry<String, List<Pair<String, ActivitySummaryEntry>>> entry : activeGroups.entrySet()) {
            if (!entry.getValue().isEmpty()) {
                grouped.put(entry.getKey(), entry.getValue());
            }
        }
        return grouped;
    }

    private String getDefaultGroup(String searchItem) {
        if (this.groupData == null) {
            return ActivitySummaryEntries.GROUP_ACTIVITY;
        }
        for (String groupKey : this.groupData.keySet()) {
            List<String> itemList = this.groupData.get(groupKey);
            if (itemList != null) {
                for (String itemKey : itemList) {
                    if (itemKey.equals(searchItem)) {
                        return groupKey;
                    }
                }
            }
        }
        return ActivitySummaryEntries.GROUP_ACTIVITY;
    }

    private static Map<String, List<String>> createActivitySummaryGroups() {
        return new LinkedHashMap<String, List<String>>() { // from class: id.icapps.savera.model.ActivitySummaryJsonSummary.1
            {
                put(ActivitySummaryEntries.GROUP_ACTIVITY, Arrays.asList(ActivitySummaryEntries.DISTANCE_METERS, "steps", ActivitySummaryEntries.STEP_RATE_SUM, ActivitySummaryEntries.ACTIVE_SECONDS, ActivitySummaryEntries.CALORIES_BURNT, ActivitySummaryEntries.STRIDE_TOTAL, ActivitySummaryEntries.HR_AVG, ActivitySummaryEntries.HR_MAX, ActivitySummaryEntries.HR_MIN, ActivitySummaryEntries.STRIDE_AVG, ActivitySummaryEntries.STRIDE_MAX, ActivitySummaryEntries.STRIDE_MIN, ActivitySummaryEntries.STEP_LENGTH_AVG));
                put(ActivitySummaryEntries.GROUP_SPEED, Arrays.asList(ActivitySummaryEntries.SPEED_AVG, ActivitySummaryEntries.SPEED_MAX, ActivitySummaryEntries.SPEED_MIN, ActivitySummaryEntries.PACE_AVG_SECONDS_KM, ActivitySummaryEntries.PACE_MIN, ActivitySummaryEntries.PACE_MAX, "averageSpeed2", ActivitySummaryEntries.CADENCE_AVG, ActivitySummaryEntries.CADENCE_MAX, ActivitySummaryEntries.CADENCE_MIN, ActivitySummaryEntries.STEP_RATE_AVG));
                put(ActivitySummaryEntries.GROUP_ELEVATION, Arrays.asList(ActivitySummaryEntries.ASCENT_METERS, ActivitySummaryEntries.DESCENT_METERS, ActivitySummaryEntries.ALTITUDE_MAX, ActivitySummaryEntries.ALTITUDE_MIN, ActivitySummaryEntries.ALTITUDE_AVG, ActivitySummaryEntries.ALTITUDE_BASE, ActivitySummaryEntries.ASCENT_SECONDS, ActivitySummaryEntries.DESCENT_SECONDS, ActivitySummaryEntries.FLAT_SECONDS, ActivitySummaryEntries.ASCENT_DISTANCE, ActivitySummaryEntries.DESCENT_DISTANCE, ActivitySummaryEntries.FLAT_DISTANCE, ActivitySummaryEntries.ELEVATION_GAIN, ActivitySummaryEntries.ELEVATION_LOSS));
                put(ActivitySummaryEntries.GROUP_STROKES, Arrays.asList(ActivitySummaryEntries.STROKE_DISTANCE_AVG, ActivitySummaryEntries.STROKE_AVG_PER_SECOND, ActivitySummaryEntries.STROKES, ActivitySummaryEntries.STROKE_RATE_AVG, ActivitySummaryEntries.STROKE_RATE_MAX));
                put(ActivitySummaryEntries.GROUP_SWIMMING, Arrays.asList(ActivitySummaryEntries.SWOLF_INDEX, ActivitySummaryEntries.SWOLF_AVG, ActivitySummaryEntries.SWOLF_MAX, ActivitySummaryEntries.SWOLF_MIN, ActivitySummaryEntries.SWIM_STYLE));
                put(ActivitySummaryEntries.GROUP_TRAINING_EFFECT, Arrays.asList(ActivitySummaryEntries.TRAINING_EFFECT_AEROBIC, ActivitySummaryEntries.TRAINING_EFFECT_ANAEROBIC, ActivitySummaryEntries.WORKOUT_LOAD, ActivitySummaryEntries.MAXIMUM_OXYGEN_UPTAKE, ActivitySummaryEntries.RECOVERY_TIME, ActivitySummaryEntries.LACTATE_THRESHOLD_HR));
                put("laps", Arrays.asList(ActivitySummaryEntries.LAP_PACE_AVERAGE, "laps", ActivitySummaryEntries.LANE_LENGTH));
                put(ActivitySummaryEntries.GROUP_PACE, Arrays.asList(new String[0]));
                put(ActivitySummaryEntries.GROUP_RUNNING_FORM, Arrays.asList(ActivitySummaryEntries.GROUND_CONTACT_TIME_AVG, ActivitySummaryEntries.IMPACT_AVG, ActivitySummaryEntries.IMPACT_MAX, ActivitySummaryEntries.SWING_ANGLE_AVG, ActivitySummaryEntries.FORE_FOOT_LANDINGS, ActivitySummaryEntries.MID_FOOT_LANDINGS, ActivitySummaryEntries.BACK_FOOT_LANDINGS, ActivitySummaryEntries.EVERSION_ANGLE_AVG, ActivitySummaryEntries.EVERSION_ANGLE_MAX));
                put(ActivitySummaryEntries.GROUP_HEART_RATE_ZONES, Arrays.asList(ActivitySummaryEntries.HR_ZONE_NA, ActivitySummaryEntries.HR_ZONE_WARM_UP, ActivitySummaryEntries.HR_ZONE_FAT_BURN, ActivitySummaryEntries.HR_ZONE_EASY, ActivitySummaryEntries.HR_ZONE_AEROBIC, ActivitySummaryEntries.HR_ZONE_ANAEROBIC, ActivitySummaryEntries.HR_ZONE_THRESHOLD, ActivitySummaryEntries.HR_ZONE_EXTREME, ActivitySummaryEntries.HR_ZONE_MAXIMUM));
                put(ActivitySummaryEntries.SETS, Arrays.asList(new String[0]));
            }
        };
    }
}
