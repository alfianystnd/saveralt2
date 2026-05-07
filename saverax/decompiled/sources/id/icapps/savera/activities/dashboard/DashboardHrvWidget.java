package id.icapps.savera.activities.dashboard;

import android.os.Bundle;
import androidx.core.content.ContextCompat;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.DashboardFragment;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.HrvSummarySample;
import java.io.Serializable;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes12.dex */
public class DashboardHrvWidget extends AbstractGaugeWidget {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) DashboardHrvWidget.class);

    public DashboardHrvWidget() {
        super(C1661R.string.hrv, "hrvstatus");
    }

    public static DashboardHrvWidget newInstance(DashboardFragment.DashboardData dashboardData) {
        DashboardHrvWidget fragment = new DashboardHrvWidget();
        Bundle args = new Bundle();
        args.putSerializable(ARG_DASHBOARD_DATA, dashboardData);
        fragment.setArguments(args);
        return fragment;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.dashboard.AbstractDashboardWidget
    public boolean isSupportedBy(GBDevice device) {
        return device.getDeviceCoordinator().supportsHrvMeasurement();
    }

    @Override // id.icapps.savera.activities.dashboard.AbstractGaugeWidget
    protected void populateData(DashboardFragment.DashboardData dashboardData) {
        List<GBDevice> devices = getSupportedDevices(dashboardData);
        HrvSummarySample latestSummary = null;
        try {
            DBHandler dbHandler = GBApplication.acquireDB();
            try {
                for (GBDevice dev : devices) {
                    List<? extends HrvSummarySample> deviceLatestSummaries = dev.getDeviceCoordinator().getHrvSummarySampleProvider(dev, dbHandler.getDaoSession()).getAllSamples(dashboardData.timeFrom * 1000, dashboardData.timeTo * 1000);
                    if (!deviceLatestSummaries.isEmpty() && (latestSummary == null || latestSummary.getTimestamp() < deviceLatestSummaries.get(deviceLatestSummaries.size() - 1).getTimestamp())) {
                        latestSummary = deviceLatestSummaries.get(deviceLatestSummaries.size() - 1);
                    }
                }
                HrvData hrvData = new HrvData();
                if (latestSummary != null) {
                    hrvData.weeklyAverage = latestSummary.getWeeklyAverage() != null ? latestSummary.getWeeklyAverage().intValue() : 0;
                    hrvData.lastNightAverage = latestSummary.getLastNightAverage() != null ? latestSummary.getLastNightAverage().intValue() : 0;
                    hrvData.lastNight5MinHigh = latestSummary.getLastNight5MinHigh() != null ? latestSummary.getLastNight5MinHigh().intValue() : 0;
                    hrvData.baselineLowUpper = latestSummary.getBaselineLowUpper() != null ? latestSummary.getBaselineLowUpper().intValue() : 0;
                    hrvData.baselineBalancedLower = latestSummary.getBaselineBalancedLower() != null ? latestSummary.getBaselineBalancedLower().intValue() : 0;
                    hrvData.baselineBalancedUpper = latestSummary.getBaselineBalancedUpper() != null ? latestSummary.getBaselineBalancedUpper().intValue() : 0;
                    dashboardData.put("hrv", hrvData);
                }
                if (dbHandler != null) {
                    dbHandler.close();
                }
            } finally {
            }
        } catch (Exception e) {
            LOG.error("Could not get hrv sample", (Throwable) e);
        }
    }

    @Override // id.icapps.savera.activities.dashboard.AbstractGaugeWidget
    protected void draw(DashboardFragment.DashboardData dashboardData) {
        int[] colors = getColors();
        float[] segments = getSegments();
        HrvData hrvData = (HrvData) dashboardData.get("hrv");
        float value = hrvData != null ? calculateGaugeValue(hrvData.weeklyAverage, hrvData.baselineLowUpper, hrvData.baselineBalancedLower, hrvData.baselineBalancedUpper) : -1.0f;
        String valueText = value > 0.0f ? getString(C1661R.string.hrv_status_unit, Integer.valueOf(hrvData.weeklyAverage)) : getString(C1661R.string.stats_empty_value);
        setText(valueText);
        drawSegmentedGauge(colors, segments, value, false, true);
    }

    public static int[] getColors() {
        return new int[]{ContextCompat.getColor(GBApplication.getContext(), C1661R.color.hrv_status_low), ContextCompat.getColor(GBApplication.getContext(), C1661R.color.hrv_status_unbalanced), ContextCompat.getColor(GBApplication.getContext(), C1661R.color.hrv_status_balanced), ContextCompat.getColor(GBApplication.getContext(), C1661R.color.hrv_status_unbalanced)};
    }

    public static float[] getSegments() {
        return new float[]{0.125f, 0.125f, 0.5f, 0.25f};
    }

    public static float calculateGaugeValue(int weeklyAverage, int baselineLowUpper, int baselineBalancedLower, int baselineBalancedUpper) {
        if (weeklyAverage == 0 || baselineLowUpper == 0 || baselineBalancedLower == 0 || baselineBalancedUpper == 0) {
            return -1.0f;
        }
        if (weeklyAverage < baselineLowUpper) {
            float value = ((float) GaugeDrawer.normalize(weeklyAverage, 0.0d, baselineLowUpper)) * 0.125f;
            return value;
        }
        if (weeklyAverage < baselineBalancedLower) {
            float value2 = (((float) GaugeDrawer.normalize(weeklyAverage, baselineLowUpper, baselineBalancedLower)) * 0.125f) + 0.125f;
            return value2;
        }
        if (weeklyAverage < baselineBalancedUpper) {
            float value3 = 0.25f + (((float) GaugeDrawer.normalize(weeklyAverage, baselineBalancedLower, baselineBalancedUpper)) * 0.5f);
            return value3;
        }
        float value4 = weeklyAverage;
        return (((float) GaugeDrawer.normalize(value4, baselineBalancedUpper, baselineBalancedUpper * 2)) * 0.125f) + 0.75f;
    }

    /* loaded from: classes12.dex */
    private static class HrvData implements Serializable {
        private int baselineBalancedLower;
        private int baselineBalancedUpper;
        private int baselineLowUpper;
        private int lastNight5MinHigh;
        private int lastNightAverage;
        private int statusNum;
        private int weeklyAverage;

        private HrvData() {
        }

        public boolean hasBaselines() {
            return (this.baselineLowUpper == 0 || this.baselineBalancedLower == 0 || this.baselineBalancedUpper == 0) ? false : true;
        }
    }
}
