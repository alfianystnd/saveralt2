package id.icapps.savera.activities.dashboard;

import android.os.Bundle;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.DashboardFragment;
import id.icapps.savera.activities.charts.StressChartFragment;
import id.icapps.savera.activities.dashboard.data.DashboardStressData;
import id.icapps.savera.devices.sony.wena3.SonyWena3Constants;
import id.icapps.savera.impl.GBDevice;
import java.io.Serializable;
import java.util.function.Supplier;

/* loaded from: classes12.dex */
public class DashboardStressSimpleWidget extends AbstractGaugeWidget {
    public DashboardStressSimpleWidget() {
        super(C1661R.string.menuitem_stress, SonyWena3Constants.DB_FIELD_STRESS);
    }

    public static DashboardStressSimpleWidget newInstance(DashboardFragment.DashboardData dashboardData) {
        DashboardStressSimpleWidget fragment = new DashboardStressSimpleWidget();
        Bundle args = new Bundle();
        args.putSerializable(ARG_DASHBOARD_DATA, dashboardData);
        fragment.setArguments(args);
        return fragment;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.dashboard.AbstractDashboardWidget
    public boolean isSupportedBy(GBDevice device) {
        return device.getDeviceCoordinator().supportsStressMeasurement();
    }

    @Override // id.icapps.savera.activities.dashboard.AbstractGaugeWidget
    protected void populateData(final DashboardFragment.DashboardData dashboardData) {
        dashboardData.computeIfAbsent(SonyWena3Constants.DB_FIELD_STRESS, new Supplier() { // from class: id.icapps.savera.activities.dashboard.DashboardStressSimpleWidget$$ExternalSyntheticLambda0
            @Override // java.util.function.Supplier
            public final Object get() {
                Serializable compute;
                compute = DashboardStressData.compute(DashboardFragment.DashboardData.this);
                return compute;
            }
        });
    }

    @Override // id.icapps.savera.activities.dashboard.AbstractGaugeWidget
    protected void draw(DashboardFragment.DashboardData dashboardData) {
        DashboardStressData stressData = (DashboardStressData) dashboardData.get(SonyWena3Constants.DB_FIELD_STRESS);
        if (stressData == null) {
            drawSimpleGauge(0, -1.0f);
            return;
        }
        int color = StressChartFragment.StressType.fromStress(stressData.value, stressData.ranges).getColor(GBApplication.getContext());
        float value = stressData.value / 100.0f;
        String valueText = String.valueOf(stressData.value);
        setText(valueText);
        drawSimpleGauge(color, value);
    }
}
