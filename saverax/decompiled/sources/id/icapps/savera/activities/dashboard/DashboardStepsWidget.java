package id.icapps.savera.activities.dashboard;

import android.os.Bundle;
import id.icapps.savera.C1661R;
import id.icapps.savera.activities.DashboardFragment;

/* loaded from: classes12.dex */
public class DashboardStepsWidget extends AbstractGaugeWidget {
    public DashboardStepsWidget() {
        super(C1661R.string.steps, "stepsweek");
    }

    public static DashboardStepsWidget newInstance(DashboardFragment.DashboardData dashboardData) {
        DashboardStepsWidget fragment = new DashboardStepsWidget();
        Bundle args = new Bundle();
        args.putSerializable(ARG_DASHBOARD_DATA, dashboardData);
        fragment.setArguments(args);
        return fragment;
    }

    @Override // id.icapps.savera.activities.dashboard.AbstractGaugeWidget
    protected void populateData(DashboardFragment.DashboardData dashboardData) {
        dashboardData.getStepsTotal();
        dashboardData.getStepsGoalFactor();
    }

    @Override // id.icapps.savera.activities.dashboard.AbstractGaugeWidget
    protected void draw(DashboardFragment.DashboardData dashboardData) {
        setText(String.valueOf(dashboardData.getStepsTotal()));
        drawSimpleGauge(this.color_activity, dashboardData.getStepsGoalFactor());
    }
}
