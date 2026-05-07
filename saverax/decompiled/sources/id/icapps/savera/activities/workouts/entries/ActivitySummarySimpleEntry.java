package id.icapps.savera.activities.workouts.entries;

import android.content.Context;
import android.widget.LinearLayout;
import android.widget.TextView;
import id.icapps.savera.C1661R;
import id.icapps.savera.activities.workouts.WorkoutValueFormatter;

/* loaded from: classes8.dex */
public class ActivitySummarySimpleEntry extends ActivitySummaryEntry {
    private final String unit;
    private final Object value;

    public ActivitySummarySimpleEntry(Object value, String unit) {
        this(null, value, unit);
    }

    public ActivitySummarySimpleEntry(String group, Object value, String unit) {
        super(group);
        this.value = value;
        this.unit = unit;
    }

    public Object getValue() {
        return this.value;
    }

    public String getUnit() {
        return this.unit;
    }

    @Override // id.icapps.savera.activities.workouts.entries.ActivitySummaryEntry
    public int getColumnSpan() {
        return 1;
    }

    @Override // id.icapps.savera.activities.workouts.entries.ActivitySummaryEntry
    public void populate(String key, LinearLayout linearLayout, WorkoutValueFormatter workoutValueFormatter) {
        Context context = linearLayout.getContext();
        TextView valueTextView = new TextView(context);
        valueTextView.setLayoutParams(new LinearLayout.LayoutParams(-2, -2));
        valueTextView.setText(context.getString(C1661R.string.stats_empty_value));
        valueTextView.setTextSize(20.0f);
        valueTextView.setText(workoutValueFormatter.formatValue(this.value, this.unit));
        TextView labelTextView = new TextView(context);
        labelTextView.setLayoutParams(new LinearLayout.LayoutParams(-2, -2));
        labelTextView.setTextSize(12.0f);
        labelTextView.setText(workoutValueFormatter.getStringResourceByName(key));
        linearLayout.addView(valueTextView);
        linearLayout.addView(labelTextView);
    }
}
