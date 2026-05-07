package id.icapps.savera.activities.workouts.entries;

import android.R;
import android.content.Context;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.core.view.GravityCompat;
import id.icapps.savera.activities.workouts.WorkoutValueFormatter;

/* loaded from: classes8.dex */
public class ActivitySummaryProgressEntry extends ActivitySummarySimpleEntry {
    private final int progress;

    public ActivitySummaryProgressEntry(Object value, String unit, int progress) {
        this(null, value, unit, progress);
    }

    public ActivitySummaryProgressEntry(String group, Object value, String unit, int progress) {
        super(group, value, unit);
        this.progress = progress;
    }

    public int getProgress() {
        return this.progress;
    }

    @Override // id.icapps.savera.activities.workouts.entries.ActivitySummarySimpleEntry, id.icapps.savera.activities.workouts.entries.ActivitySummaryEntry
    public int getColumnSpan() {
        return 2;
    }

    @Override // id.icapps.savera.activities.workouts.entries.ActivitySummarySimpleEntry, id.icapps.savera.activities.workouts.entries.ActivitySummaryEntry
    public void populate(String key, LinearLayout linearLayout, WorkoutValueFormatter workoutValueFormatter) {
        Context context = linearLayout.getContext();
        TextView labelTextView = new TextView(context);
        labelTextView.setLayoutParams(new LinearLayout.LayoutParams(-2, -2));
        labelTextView.setTextSize(12.0f);
        labelTextView.setText(workoutValueFormatter.getStringResourceByName(key));
        TextView valueTextView = new TextView(context);
        valueTextView.setLayoutParams(new LinearLayout.LayoutParams(-1, -2));
        valueTextView.setText(String.format("%s", "-"));
        valueTextView.setTextSize(12.0f);
        valueTextView.setGravity(GravityCompat.END);
        valueTextView.setText(workoutValueFormatter.formatValue(getValue(), getUnit()));
        LinearLayout labelsLinearLayout = new LinearLayout(context);
        labelsLinearLayout.setOrientation(0);
        labelsLinearLayout.addView(labelTextView);
        labelsLinearLayout.addView(valueTextView);
        LinearLayout progressLayout = new LinearLayout(context);
        ProgressBar progressBar = new ProgressBar(context, null, R.attr.progressBarStyleHorizontal);
        progressBar.setIndeterminate(false);
        progressBar.setProgress(this.progress);
        progressBar.setVisibility(0);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        progressLayout.addView(progressBar, params);
        linearLayout.addView(labelsLinearLayout);
        linearLayout.addView(progressLayout);
    }
}
