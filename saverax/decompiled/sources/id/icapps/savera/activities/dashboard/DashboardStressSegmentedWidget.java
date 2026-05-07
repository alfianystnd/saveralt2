package id.icapps.savera.activities.dashboard;

import android.os.Bundle;
import androidx.core.content.ContextCompat;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.DashboardFragment;
import id.icapps.savera.activities.dashboard.data.DashboardStressData;
import id.icapps.savera.devices.sony.wena3.SonyWena3Constants;
import id.icapps.savera.impl.GBDevice;
import java.io.Serializable;
import java.util.function.Supplier;

/* loaded from: classes12.dex */
public class DashboardStressSegmentedWidget extends AbstractGaugeWidget {
    public DashboardStressSegmentedWidget() {
        super(C1661R.string.menuitem_stress, SonyWena3Constants.DB_FIELD_STRESS);
    }

    public static DashboardStressSegmentedWidget newInstance(DashboardFragment.DashboardData dashboardData) {
        DashboardStressSegmentedWidget fragment = new DashboardStressSegmentedWidget();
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
        dashboardData.computeIfAbsent(SonyWena3Constants.DB_FIELD_STRESS, new Supplier() { // from class: id.icapps.savera.activities.dashboard.DashboardStressSegmentedWidget$$ExternalSyntheticLambda0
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
        float[] segments;
        float value;
        String valueText;
        int[] colors = {ContextCompat.getColor(GBApplication.getContext(), C1661R.color.chart_stress_relaxed), ContextCompat.getColor(GBApplication.getContext(), C1661R.color.chart_stress_mild), ContextCompat.getColor(GBApplication.getContext(), C1661R.color.chart_stress_moderate), ContextCompat.getColor(GBApplication.getContext(), C1661R.color.chart_stress_high)};
        DashboardStressData stressData = (DashboardStressData) dashboardData.get(SonyWena3Constants.DB_FIELD_STRESS);
        if (stressData != null) {
            segments = new float[]{(stressData.ranges[1] - stressData.ranges[0]) / 100.0f, (stressData.ranges[2] - stressData.ranges[1]) / 100.0f, (stressData.ranges[3] - stressData.ranges[2]) / 100.0f, 1.0f - (stressData.ranges[2] / 100.0f)};
            value = stressData.value / 100.0f;
            valueText = String.valueOf(stressData.value);
        } else {
            segments = new float[]{0.4f, 0.2f, 0.2f, 0.2f};
            value = -1.0f;
            valueText = GBApplication.getContext().getString(C1661R.string.stats_empty_value);
        }
        setText(valueText);
        drawSegmentedGauge(colors, segments, value, false, true);
    }
}
