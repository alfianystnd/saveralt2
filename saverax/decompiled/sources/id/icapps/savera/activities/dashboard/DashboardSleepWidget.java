package id.icapps.savera.activities.dashboard;

import android.os.Bundle;
import id.icapps.savera.C1661R;
import id.icapps.savera.activities.DashboardFragment;
import id.icapps.savera.impl.GBDevice;
import java.util.Locale;

/* loaded from: classes12.dex */
public class DashboardSleepWidget extends AbstractGaugeWidget {
    public DashboardSleepWidget() {
        super(C1661R.string.menuitem_sleep, "sleep");
    }

    public static DashboardSleepWidget newInstance(DashboardFragment.DashboardData dashboardData) {
        DashboardSleepWidget fragment = new DashboardSleepWidget();
        Bundle args = new Bundle();
        args.putSerializable(ARG_DASHBOARD_DATA, dashboardData);
        fragment.setArguments(args);
        return fragment;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.dashboard.AbstractDashboardWidget
    public boolean isSupportedBy(GBDevice device) {
        return device.getDeviceCoordinator().supportsSleepMeasurement();
    }

    @Override // id.icapps.savera.activities.dashboard.AbstractGaugeWidget
    protected void populateData(DashboardFragment.DashboardData dashboardData) {
        dashboardData.getSleepMinutesTotal();
        dashboardData.getSleepMinutesGoalFactor();
    }

    @Override // id.icapps.savera.activities.dashboard.AbstractGaugeWidget
    protected void draw(DashboardFragment.DashboardData dashboardData) {
        long totalSleepMinutes = dashboardData.getSleepMinutesTotal();
        String valueText = String.format(Locale.ROOT, "%d:%02d", Integer.valueOf((int) Math.floor(((float) totalSleepMinutes) / 60.0f)), Integer.valueOf((int) (((float) totalSleepMinutes) % 60.0f)));
        setText(valueText);
        drawSimpleGauge(this.color_light_sleep, dashboardData.getSleepMinutesGoalFactor());
    }
}
