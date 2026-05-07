package id.icapps.savera.activities.workouts.entries;

import id.icapps.savera.activities.workouts.WorkoutValueFormatter;

/* loaded from: classes8.dex */
public class ActivitySummaryValue {
    private final String unit;
    private final Object value;

    public ActivitySummaryValue(Object value, String unit) {
        this.value = value;
        this.unit = unit;
    }

    public ActivitySummaryValue(String value) {
        this(value, "string");
    }

    public String format(WorkoutValueFormatter formatter) {
        return formatter.formatValue(this.value, this.unit);
    }
}
