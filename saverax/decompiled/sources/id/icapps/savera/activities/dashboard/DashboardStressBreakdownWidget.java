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
public class DashboardStressBreakdownWidget extends AbstractGaugeWidget {
    public DashboardStressBreakdownWidget() {
        super(C1661R.string.menuitem_stress, SonyWena3Constants.DB_FIELD_STRESS);
    }

    public static DashboardStressBreakdownWidget newInstance(DashboardFragment.DashboardData dashboardData) {
        DashboardStressBreakdownWidget fragment = new DashboardStressBreakdownWidget();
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
        dashboardData.computeIfAbsent(SonyWena3Constants.DB_FIELD_STRESS, new Supplier() { // from class: id.icapps.savera.activities.dashboard.DashboardStressBreakdownWidget$$ExternalSyntheticLambda0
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
        int[] colors = {ContextCompat.getColor(GBApplication.getContext(), C1661R.color.chart_stress_relaxed), ContextCompat.getColor(GBApplication.getContext(), C1661R.color.chart_stress_mild), ContextCompat.getColor(GBApplication.getContext(), C1661R.color.chart_stress_moderate), ContextCompat.getColor(GBApplication.getContext(), C1661R.color.chart_stress_high)};
        float[] segments = new float[4];
        int sum = 0;
        for (int stressTime : stressData.totalTime) {
            sum += stressTime;
        }
        if (sum != 0) {
            for (int i = 0; i < 4; i++) {
                segments[i] = stressData.totalTime[i] / sum;
            }
        }
        int i2 = stressData.value;
        setText(String.valueOf(i2));
        drawSegmentedGauge(colors, segments, -1.0f, false, true);
    }
}
