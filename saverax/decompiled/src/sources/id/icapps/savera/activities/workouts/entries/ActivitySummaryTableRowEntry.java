package id.icapps.savera.activities.workouts.entries;

import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.gridlayout.widget.GridLayout;
import id.icapps.savera.activities.workouts.WorkoutValueFormatter;
import java.util.List;

/* loaded from: classes8.dex */
public class ActivitySummaryTableRowEntry extends ActivitySummaryEntry {
    private final boolean boldFirstColumn;
    private final List<ActivitySummaryValue> columns;
    private final boolean isHeader;

    public ActivitySummaryTableRowEntry(List<ActivitySummaryValue> columns) {
        this(null, columns, false, false);
    }

    public ActivitySummaryTableRowEntry(String group, List<ActivitySummaryValue> columns, boolean isHeader, boolean boldFirstColumn) {
        super(group);
        this.columns = columns;
        this.isHeader = isHeader;
        this.boldFirstColumn = boldFirstColumn;
    }

    @Override // id.icapps.savera.activities.workouts.entries.ActivitySummaryEntry
    public int getColumnSpan() {
        return 2;
    }

    @Override // id.icapps.savera.activities.workouts.entries.ActivitySummaryEntry
    public void populate(String key, LinearLayout linearLayout, WorkoutValueFormatter workoutValueFormatter) {
        GridLayout gridLayout = new GridLayout(linearLayout.getContext());
        gridLayout.setColumnCount(this.columns.size());
        gridLayout.setLayoutParams(new ViewGroup.LayoutParams(-1, -2));
        for (int i = 0; i < this.columns.size(); i++) {
            LinearLayout cellLayout = new LinearLayout(linearLayout.getContext());
            GridLayout.LayoutParams columnParams = new GridLayout.LayoutParams();
            columnParams.columnSpec = GridLayout.spec(i, this.columns.size());
            GridLayout.LayoutParams layoutParams = new GridLayout.LayoutParams(GridLayout.spec(Integer.MIN_VALUE, GridLayout.FILL, 1.0f), GridLayout.spec(Integer.MIN_VALUE, 1, GridLayout.FILL, 1.0f));
            layoutParams.width = 0;
            cellLayout.setLayoutParams(layoutParams);
            cellLayout.setOrientation(1);
            cellLayout.setGravity(17);
            TextView columnTextView = new TextView(linearLayout.getContext());
            columnTextView.setLayoutParams(new LinearLayout.LayoutParams(-2, -2));
            columnTextView.setText(this.columns.get(i).format(workoutValueFormatter));
            columnTextView.setTextSize(12.0f);
            if (this.isHeader || (i == 0 && this.boldFirstColumn)) {
                columnTextView.setTypeface(null, 1);
            }
            cellLayout.addView(columnTextView);
            gridLayout.addView(cellLayout);
        }
        linearLayout.addView(gridLayout);
    }
}
