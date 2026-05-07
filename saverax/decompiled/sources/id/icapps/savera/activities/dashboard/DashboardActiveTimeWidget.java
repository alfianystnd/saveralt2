package id.icapps.savera.activities.dashboard;

import android.os.Bundle;
import id.icapps.savera.C1661R;
import id.icapps.savera.activities.DashboardFragment;
import java.util.Locale;

/* loaded from: classes12.dex */
public class DashboardActiveTimeWidget extends AbstractGaugeWidget {
    public DashboardActiveTimeWidget() {
        super(C1661R.string.activity_list_summary_active_time, "activity");
    }

    public static DashboardActiveTimeWidget newInstance(DashboardFragment.DashboardData dashboardData) {
        DashboardActiveTimeWidget fragment = new DashboardActiveTimeWidget();
        Bundle args = new Bundle();
        args.putSerializable(ARG_DASHBOARD_DATA, dashboardData);
        fragment.setArguments(args);
        return fragment;
    }

    @Override // id.icapps.savera.activities.dashboard.AbstractGaugeWidget
    protected void populateData(DashboardFragment.DashboardData dashboardData) {
        dashboardData.getActiveMinutesTotal();
        dashboardData.getActiveMinutesGoalFactor();
    }

    @Override // id.icapps.savera.activities.dashboard.AbstractGaugeWidget
    protected void draw(DashboardFragment.DashboardData dashboardData) {
        long totalActiveMinutes = dashboardData.getActiveMinutesTotal();
        String valueText = String.format(Locale.ROOT, "%d:%02d", Integer.valueOf((int) Math.floor(((float) totalActiveMinutes) / 60.0f)), Integer.valueOf((int) (((float) totalActiveMinutes) % 60.0f)));
        setText(valueText);
        drawSimpleGauge(this.color_active_time, dashboardData.getActiveMinutesGoalFactor());
    }
}
