package id.icapps.savera.util.preferences;

import android.R;
import android.content.Context;
import android.widget.TextView;
import androidx.preference.PreferenceCategory;
import androidx.preference.PreferenceViewHolder;

/* loaded from: classes11.dex */
public class PreferenceCategoryMultiline extends PreferenceCategory {
    private int maxSummaryLines;

    public PreferenceCategoryMultiline(Context ctx) {
        super(ctx, null);
        this.maxSummaryLines = 5;
    }

    public PreferenceCategoryMultiline(Context ctx, int maxSummaryLines) {
        super(ctx, null);
        this.maxSummaryLines = 5;
        this.maxSummaryLines = maxSummaryLines;
    }

    @Override // androidx.preference.PreferenceCategory, androidx.preference.Preference
    public void onBindViewHolder(PreferenceViewHolder holder) {
        super.onBindViewHolder(holder);
        TextView summary = (TextView) holder.findViewById(R.id.summary);
        if (summary == null || this.maxSummaryLines == 0 || this.maxSummaryLines == 1) {
            return;
        }
        summary.setSingleLine(false);
        summary.setMaxLines(this.maxSummaryLines);
    }
}
