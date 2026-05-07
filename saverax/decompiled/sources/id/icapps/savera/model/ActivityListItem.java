package id.icapps.savera.model;

import android.content.Context;
import android.content.res.Resources;
import android.util.TypedValue;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.core.content.ContextCompat;
import id.icapps.savera.C1661R;
import id.icapps.savera.util.DateTimeUtils;
import id.icapps.savera.util.FormatUtils;
import java.text.DecimalFormat;
import java.util.Date;
import java.util.concurrent.TimeUnit;
import org.apache.commons.lang3.StringUtils;

/* loaded from: classes15.dex */
public class ActivityListItem {
    private final ImageView activityIcon;
    private final TextView activityLabelText;
    private final TextView activityName;
    private final int alternateColor;
    private final int backgroundColor = 0;
    private final TextView dateLabel;
    private final TextView distanceLabel;
    private final LinearLayout distanceLayout;
    private final TextView durationLabel;
    private final ImageView gpsIcon;
    private final TextView hrLabel;
    private final LinearLayout hrLayout;
    private final TextView intensityLabel;
    private final LinearLayout intensityLayout;
    private final RelativeLayout parentLayout;
    private final View rootView;
    private final int selectedColor;
    private final TextView stepLabel;
    private final LinearLayout stepsLayout;
    private final TextView timeFromView;
    private final LinearLayout timeLayout;
    private final TextView timeToView;

    public ActivityListItem(View itemView) {
        this.rootView = itemView;
        this.timeFromView = (TextView) itemView.findViewById(C1661R.id.line_layout_time_from);
        this.timeToView = (TextView) itemView.findViewById(C1661R.id.line_layout_time_to);
        this.activityName = (TextView) itemView.findViewById(C1661R.id.line_layout_activity_name);
        this.activityLabelText = (TextView) itemView.findViewById(C1661R.id.line_layout_activity_label);
        this.stepLabel = (TextView) itemView.findViewById(C1661R.id.line_layout_step_label);
        this.distanceLabel = (TextView) itemView.findViewById(C1661R.id.line_layout_distance_label);
        this.hrLabel = (TextView) itemView.findViewById(C1661R.id.line_layout_hr_label);
        this.intensityLabel = (TextView) itemView.findViewById(C1661R.id.line_layout_intensity_label);
        this.durationLabel = (TextView) itemView.findViewById(C1661R.id.line_layout_duration_label);
        this.dateLabel = (TextView) itemView.findViewById(C1661R.id.line_layout_date_label);
        this.timeLayout = (LinearLayout) itemView.findViewById(C1661R.id.line_layout_time);
        this.hrLayout = (LinearLayout) itemView.findViewById(C1661R.id.line_layout_hr);
        this.stepsLayout = (LinearLayout) itemView.findViewById(C1661R.id.line_layout_step);
        this.distanceLayout = (LinearLayout) itemView.findViewById(C1661R.id.line_layout_distance);
        this.intensityLayout = (LinearLayout) itemView.findViewById(C1661R.id.line_layout_intensity);
        this.parentLayout = (RelativeLayout) itemView.findViewById(C1661R.id.list_item_parent_layout);
        this.activityIcon = (ImageView) itemView.findViewById(C1661R.id.line_layout_activity_icon);
        this.gpsIcon = (ImageView) itemView.findViewById(C1661R.id.line_layout_gps_icon);
        this.alternateColor = getThemedColor(itemView.getContext(), C1661R.attr.alternate_row_background);
        this.selectedColor = ContextCompat.getColor(itemView.getContext(), C1661R.color.accent);
    }

    public void update(Date timeFrom, Date timeTo, ActivityKind activityKind, String activityLabel, int steps, float distance, int heartRate, float intensity, long duration, boolean hasGps, Date date, boolean zebraStripe, boolean selected) {
        String activityKindLabel = activityKind.getLabel(this.activityName.getContext());
        if (StringUtils.isNotBlank(activityLabel)) {
            this.activityLabelText.setText(String.format("%s", activityKindLabel));
            this.activityName.setText(String.format("%s", activityLabel));
        } else {
            this.activityLabelText.setVisibility(8);
            this.activityName.setText(String.format("%s", activityKindLabel));
        }
        this.durationLabel.setText(DateTimeUtils.formatDurationHoursMinutes(duration, TimeUnit.MILLISECONDS));
        if (heartRate > 0) {
            this.hrLabel.setText(String.valueOf(heartRate));
            this.hrLayout.setVisibility(0);
        } else {
            this.hrLayout.setVisibility(8);
        }
        if (intensity >= 0.0f) {
            DecimalFormat df = new DecimalFormat("###");
            this.intensityLabel.setText(df.format(intensity));
            this.intensityLayout.setVisibility(0);
        } else {
            this.intensityLayout.setVisibility(8);
        }
        if (distance > 0.0f) {
            this.distanceLabel.setText(FormatUtils.getFormattedDistanceLabel(distance));
            this.distanceLayout.setVisibility(0);
        } else {
            this.distanceLayout.setVisibility(8);
        }
        if (steps > 0) {
            this.stepLabel.setText(String.valueOf(steps));
            this.stepsLayout.setVisibility(0);
        } else {
            this.stepsLayout.setVisibility(8);
        }
        if (date != null) {
            this.dateLabel.setText(DateTimeUtils.formatDateTimeRelative(this.rootView.getContext(), date));
            this.dateLabel.setVisibility(0);
        } else {
            this.dateLabel.setVisibility(8);
        }
        if (timeFrom != null && timeTo != null) {
            this.timeFromView.setText(DateTimeUtils.formatTime(timeFrom.getHours(), timeFrom.getMinutes()));
            this.timeToView.setText(DateTimeUtils.formatTime(timeTo.getHours(), timeTo.getMinutes()));
            this.timeLayout.setVisibility(0);
        } else {
            this.timeLayout.setVisibility(8);
        }
        if (hasGps) {
            this.gpsIcon.setVisibility(0);
        } else {
            this.gpsIcon.setVisibility(8);
        }
        this.activityIcon.setImageResource(activityKind.getIcon());
        if (this.parentLayout != null) {
            if (selected) {
                this.parentLayout.setBackgroundColor(this.selectedColor);
            } else {
                this.parentLayout.setBackgroundColor(this.backgroundColor);
            }
        }
    }

    public static int getThemedColor(Context context, int resid) {
        TypedValue typedValue = new TypedValue();
        Resources.Theme theme = context.getTheme();
        theme.resolveAttribute(resid, typedValue, true);
        return typedValue.data;
    }
}
