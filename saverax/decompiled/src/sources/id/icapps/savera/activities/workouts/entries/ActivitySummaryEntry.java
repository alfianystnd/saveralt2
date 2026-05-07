package id.icapps.savera.activities.workouts.entries;

import android.widget.LinearLayout;
import id.icapps.savera.activities.workouts.WorkoutValueFormatter;

/* loaded from: classes8.dex */
public abstract class ActivitySummaryEntry {
    private final String group;

    public abstract int getColumnSpan();

    public abstract void populate(String str, LinearLayout linearLayout, WorkoutValueFormatter workoutValueFormatter);

    public ActivitySummaryEntry(String group) {
        this.group = group;
    }

    public String getGroup() {
        return this.group;
    }
}
