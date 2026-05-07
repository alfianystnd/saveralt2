package id.icapps.savera.activities.dashboard;

import android.os.Bundle;
import id.icapps.savera.C1661R;
import id.icapps.savera.activities.DashboardFragment;
import id.icapps.savera.util.FormatUtils;

/* loaded from: classes12.dex */
public class DashboardDistanceWidget extends AbstractGaugeWidget {
    public DashboardDistanceWidget() {
        super(C1661R.string.distance, "stepsweek");
    }

    public static DashboardDistanceWidget newInstance(DashboardFragment.DashboardData dashboardData) {
        DashboardDistanceWidget fragment = new DashboardDistanceWidget();
        Bundle args = new Bundle();
        args.putSerializable(ARG_DASHBOARD_DATA, dashboardData);
        fragment.setArguments(args);
        return fragment;
    }

    @Override // id.icapps.savera.activities.dashboard.AbstractGaugeWidget
    protected void populateData(DashboardFragment.DashboardData dashboardData) {
        dashboardData.getDistanceTotal();
        dashboardData.getDistanceGoalFactor();
    }

    @Override // id.icapps.savera.activities.dashboard.AbstractGaugeWidget
    protected void draw(DashboardFragment.DashboardData dashboardData) {
        setText(FormatUtils.getFormattedDistanceLabel(dashboardData.getDistanceTotal()));
        drawSimpleGauge(this.color_distance, dashboardData.getDistanceGoalFactor());
    }
}
