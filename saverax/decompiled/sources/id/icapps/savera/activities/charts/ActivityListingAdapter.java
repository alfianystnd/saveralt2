package id.icapps.savera.activities.charts;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.content.res.AppCompatResources;
import com.github.mikephil.charting.animation.Easing;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.utils.MPPointF;
import id.icapps.savera.C1661R;
import id.icapps.savera.adapter.AbstractActivityListingAdapter;
import id.icapps.savera.devices.pebble.PebbleIconID;
import id.icapps.savera.model.ActivityListItem;
import id.icapps.savera.model.ActivitySession;
import id.icapps.savera.model.ActivityUser;
import id.icapps.savera.util.DateTimeUtils;
import id.icapps.savera.util.FormatUtils;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes15.dex */
public class ActivityListingAdapter extends AbstractActivityListingAdapter<ActivitySession> {
    public static final String CHART_COLOR_END = "#2ecc71";
    public static final String CHART_COLOR_START = "#e74c3c";
    protected static final Logger LOG = LoggerFactory.getLogger((Class<?>) ActivityListingAdapter.class);
    protected final int ANIM_TIME;
    long activeTimeGoalTimeMillis;
    ActivityUser activityUser;
    int distanceGoalMeters;
    int stepsGoal;

    public ActivityListingAdapter(Context context) {
        super(context);
        this.ANIM_TIME = 250;
        this.activityUser = new ActivityUser();
        this.stepsGoal = this.activityUser.getStepsGoal();
        this.distanceGoalMeters = this.activityUser.getDistanceGoalMeters();
        this.activeTimeGoalTimeMillis = this.activityUser.getActiveTimeGoalMinutes() * 60 * 1000;
    }

    @Override // id.icapps.savera.adapter.AbstractActivityListingAdapter, androidx.recyclerview.widget.RecyclerView.Adapter
    public AbstractActivityListingAdapter.AbstractActivityListingViewHolder<ActivitySession> onCreateViewHolder(ViewGroup parent, int viewType) {
        switch (viewType) {
            case 0:
                return new DashboardViewHolder(LayoutInflater.from(getContext()).inflate(C1661R.layout.activity_list_dashboard_item, parent, false));
            case 1:
            default:
                return super.onCreateViewHolder(parent, viewType);
            case 2:
                return new ActivityItemViewHolder(LayoutInflater.from(getContext()).inflate(C1661R.layout.activity_list_item, parent, false));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setChartsData(PieChart pieChart, float value, float target, String label, Context context) {
        ArrayList<PieEntry> entries = new ArrayList<>();
        entries.add(new PieEntry(value, AppCompatResources.getDrawable(context, C1661R.drawable.ic_star_gold)));
        Easing.EasingFunction animationEffect = Easing.EaseInOutSine;
        if (value < target) {
            entries.add(new PieEntry(target - value));
        }
        pieChart.setCenterText(String.format("%d%%\n%s", Integer.valueOf((int) ((100.0f * value) / target)), label));
        float colorValue = Math.max(0.0f, Math.min(1.0f, value / target));
        int chartColor = interpolateColor(Color.parseColor(CHART_COLOR_START), Color.parseColor(CHART_COLOR_END), colorValue);
        PieDataSet dataSet = new PieDataSet(entries, "");
        dataSet.setDrawIcons(false);
        dataSet.setIconsOffset(new MPPointF(0.0f, -66.0f));
        if (colorValue == 1.0f) {
            dataSet.setDrawIcons(true);
        }
        dataSet.setSliceSpace(0.0f);
        dataSet.setSelectionShift(5.0f);
        dataSet.setColors(chartColor, -3355444);
        PieData data = new PieData(dataSet);
        data.setValueTextSize(0.0f);
        data.setValueTextColor(-1);
        pieChart.setData(data);
        pieChart.invalidate();
        pieChart.animateY(250, animationEffect);
    }

    private float interpolate(float a, float b, float proportion) {
        return ((b - a) * proportion) + a;
    }

    private int interpolateColor(int a, int b, float proportion) {
        float[] hsva = new float[3];
        float[] hsvb = new float[3];
        Color.colorToHSV(a, hsva);
        Color.colorToHSV(b, hsvb);
        for (int i = 0; i < 3; i++) {
            hsvb[i] = interpolate(hsva[i], hsvb[i], proportion);
        }
        return Color.HSVToColor(hsvb);
    }

    /* loaded from: classes15.dex */
    public static class ActivityItemViewHolder extends AbstractActivityListingAdapter.AbstractActivityListingViewHolder<ActivitySession> {
        final ActivityListItem activityListItem;
        final View rootView;

        public ActivityItemViewHolder(View itemView) {
            super(itemView);
            this.rootView = itemView;
            this.activityListItem = new ActivityListItem(itemView);
        }

        @Override // id.icapps.savera.adapter.AbstractActivityListingAdapter.AbstractActivityListingViewHolder
        public void fill(int position, ActivitySession session, boolean selected) {
            this.activityListItem.update(session.getStartTime(), session.getEndTime(), session.getActivityKind(), null, session.getActiveSteps(), session.getDistance(), session.getHeartRateAverage(), session.getIntensity(), session.getEndTime().getTime() - session.getStartTime().getTime(), false, null, position % 2 == 1, selected);
        }
    }

    /* loaded from: classes15.dex */
    public class DashboardViewHolder extends AbstractActivityListingAdapter.AbstractActivityListingViewHolder<ActivitySession> {
        final PieChart ActiveStepsChart;
        final PieChart ActiveTimeChart;
        final PieChart DistanceChart;
        final LinearLayout countLayout;
        final TextView distanceLabel;
        final LinearLayout distanceLayout;
        final TextView durationLabel;
        final LinearLayout durationLayout;
        final TextView hrLabel;
        final View hrLayout;
        final TextView intensity2Label;
        final View intensity2Layout;
        final TextView intensityLabel;
        final View intensityLayout;
        final TextView sessionCountLabel;
        final TextView stepLabel;
        final TextView stepTotalLabel;
        final LinearLayout stepsLayout;
        final LinearLayout stepsTotalLayout;

        public DashboardViewHolder(View itemView) {
            super(itemView);
            this.ActiveStepsChart = (PieChart) itemView.findViewById(C1661R.id.activity_dashboard_piechart1);
            this.DistanceChart = (PieChart) itemView.findViewById(C1661R.id.activity_dashboard_piechart2);
            this.ActiveTimeChart = (PieChart) itemView.findViewById(C1661R.id.activity_dashboard_piechart3);
            this.stepLabel = (TextView) itemView.findViewById(C1661R.id.line_layout_step_label);
            this.stepTotalLabel = (TextView) itemView.findViewById(C1661R.id.line_layout_total_step_label);
            this.distanceLabel = (TextView) itemView.findViewById(C1661R.id.line_layout_distance_label);
            this.hrLabel = (TextView) itemView.findViewById(C1661R.id.heartrate_widget_label);
            this.intensityLabel = (TextView) itemView.findViewById(C1661R.id.intensity_widget_label);
            this.intensity2Label = (TextView) itemView.findViewById(C1661R.id.line_layout_intensity2_label);
            this.durationLabel = (TextView) itemView.findViewById(C1661R.id.line_layout_duration_label);
            this.sessionCountLabel = (TextView) itemView.findViewById(C1661R.id.line_layout_count_label);
            this.durationLayout = (LinearLayout) itemView.findViewById(C1661R.id.line_layout_duration);
            this.countLayout = (LinearLayout) itemView.findViewById(C1661R.id.line_layout_count);
            this.hrLayout = itemView.findViewById(C1661R.id.heartrate_widget_icon);
            this.stepsLayout = (LinearLayout) itemView.findViewById(C1661R.id.line_layout_step);
            this.stepsTotalLayout = (LinearLayout) itemView.findViewById(C1661R.id.line_layout_total_step);
            this.distanceLayout = (LinearLayout) itemView.findViewById(C1661R.id.line_layout_distance);
            this.intensityLayout = itemView.findViewById(C1661R.id.intensity_widget_icon);
            this.intensity2Layout = itemView.findViewById(C1661R.id.line_layout_intensity2);
        }

        @Override // id.icapps.savera.adapter.AbstractActivityListingAdapter.AbstractActivityListingViewHolder
        public void fill(int position, ActivitySession session, boolean selected) {
            setUpChart(this.ActiveStepsChart);
            int steps = session.getActiveSteps();
            ActivityListingAdapter.this.setChartsData(this.ActiveStepsChart, steps, ActivityListingAdapter.this.stepsGoal, ActivityListingAdapter.this.getContext().getString(C1661R.string.activity_list_summary_active_steps), ActivityListingAdapter.this.getContext());
            setUpChart(this.DistanceChart);
            float distance = session.getDistance();
            ActivityListingAdapter.this.setChartsData(this.DistanceChart, distance, ActivityListingAdapter.this.distanceGoalMeters, ActivityListingAdapter.this.getContext().getString(C1661R.string.distance), ActivityListingAdapter.this.getContext());
            setUpChart(this.ActiveTimeChart);
            long duration = session.getEndTime().getTime() - session.getStartTime().getTime();
            ActivityListingAdapter.this.setChartsData(this.ActiveTimeChart, (float) duration, (float) ActivityListingAdapter.this.activeTimeGoalTimeMillis, ActivityListingAdapter.this.getContext().getString(C1661R.string.activity_list_summary_active_time), ActivityListingAdapter.this.getContext());
            this.durationLabel.setText(DateTimeUtils.formatDurationHoursMinutes(duration, TimeUnit.MILLISECONDS));
            this.sessionCountLabel.setText(String.valueOf(session.getSessionCount()));
            if (session.getHeartRateAverage() > 0) {
                this.hrLabel.setText(String.valueOf(session.getHeartRateAverage()));
                this.hrLayout.setVisibility(0);
                this.hrLabel.setVisibility(0);
            } else {
                this.hrLayout.setVisibility(8);
                this.hrLabel.setVisibility(8);
            }
            if (session.getIntensity() > 0.0f) {
                DecimalFormat df = new DecimalFormat("###");
                this.intensityLabel.setText(df.format(session.getIntensity()));
                this.intensity2Label.setText(df.format(session.getIntensity()));
                this.intensityLayout.setVisibility(0);
                this.intensity2Layout.setVisibility(0);
                this.intensityLabel.setVisibility(0);
                this.intensity2Label.setVisibility(0);
            } else {
                this.intensityLayout.setVisibility(8);
                this.intensity2Layout.setVisibility(8);
                this.intensityLabel.setVisibility(8);
                this.intensity2Label.setVisibility(8);
            }
            if (session.getDistance() > 0.0f) {
                this.distanceLabel.setText(FormatUtils.getFormattedDistanceLabel(session.getDistance()));
                this.distanceLayout.setVisibility(0);
            } else {
                this.distanceLayout.setVisibility(8);
            }
            if (session.getActiveSteps() > 0) {
                this.stepLabel.setText(String.valueOf(session.getActiveSteps()));
                this.stepsLayout.setVisibility(0);
            } else {
                this.stepsLayout.setVisibility(8);
            }
            if (session.getTotalDaySteps() > 0) {
                this.stepTotalLabel.setText(String.valueOf(session.getTotalDaySteps()));
                this.stepsTotalLayout.setVisibility(0);
                this.countLayout.setVisibility(0);
                this.durationLayout.setVisibility(0);
                return;
            }
            this.stepsTotalLayout.setVisibility(8);
            this.countLayout.setVisibility(8);
            this.durationLayout.setVisibility(8);
        }

        private void setUpChart(PieChart DashboardChart) {
            DashboardChart.setNoDataText("");
            DashboardChart.getLegend().setEnabled(false);
            DashboardChart.setDrawHoleEnabled(true);
            DashboardChart.setHoleColor(-1);
            DashboardChart.getDescription().setText("");
            DashboardChart.setTransparentCircleColor(-1);
            DashboardChart.setTransparentCircleAlpha(PebbleIconID.NOTIFICATION_FACETIME);
            DashboardChart.setHoleRadius(70.0f);
            DashboardChart.setTransparentCircleRadius(75.0f);
            DashboardChart.setDrawCenterText(true);
            DashboardChart.setRotationEnabled(true);
            DashboardChart.setHighlightPerTapEnabled(true);
            DashboardChart.setCenterTextOffset(0.0f, 0.0f);
        }
    }
}
