package id.icapps.savera.activities.dashboard;

import androidx.core.content.ContextCompat;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.DashboardFragment;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.devices.Vo2MaxSampleProvider;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.Vo2MaxSample;
import java.io.Serializable;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes12.dex */
public abstract class AbstractDashboardVO2MaxWidget extends AbstractGaugeWidget implements DashboardVO2MaxWidgetInterface {
    protected static final Logger LOG = LoggerFactory.getLogger((Class<?>) AbstractDashboardVO2MaxWidget.class);

    public AbstractDashboardVO2MaxWidget(int label, String targetActivityTab) {
        super(label, targetActivityTab);
    }

    @Override // id.icapps.savera.activities.dashboard.AbstractGaugeWidget
    protected void populateData(DashboardFragment.DashboardData dashboardData) {
        List<GBDevice> devices = getSupportedDevices(dashboardData);
        VO2MaxData data = new VO2MaxData();
        Vo2MaxSample sample = null;
        try {
            DBHandler dbHandler = GBApplication.acquireDB();
            try {
                for (GBDevice dev : devices) {
                    Vo2MaxSampleProvider sampleProvider = (Vo2MaxSampleProvider) dev.getDeviceCoordinator().getVo2MaxSampleProvider(dev, dbHandler.getDaoSession());
                    Vo2MaxSample latestSample = sampleProvider.getLatestSample(getVO2MaxType(), dashboardData.timeTo * 1000);
                    if (latestSample != null && (sample == null || latestSample.getTimestamp() > sample.getTimestamp())) {
                        sample = latestSample;
                    }
                }
                if (sample != null) {
                    data.value = sample.getValue();
                }
                if (dbHandler != null) {
                    dbHandler.close();
                }
            } finally {
            }
        } catch (Exception e) {
            LOG.error("Could not get vo2max for today", (Throwable) e);
        }
        dashboardData.put(getWidgetKey(), data);
    }

    public static int[] getColors() {
        return new int[]{ContextCompat.getColor(GBApplication.getContext(), C1661R.color.vo2max_value_poor_color), ContextCompat.getColor(GBApplication.getContext(), C1661R.color.vo2max_value_fair_color), ContextCompat.getColor(GBApplication.getContext(), C1661R.color.vo2max_value_good_color), ContextCompat.getColor(GBApplication.getContext(), C1661R.color.vo2max_value_excellent_color), ContextCompat.getColor(GBApplication.getContext(), C1661R.color.vo2max_value_superior_color)};
    }

    public static float[] getSegments() {
        return new float[]{0.2f, 0.2f, 0.2f, 0.2f, 0.2f};
    }

    public static float[] getVO2MaxRanges() {
        return new float[]{55.4f, 51.1f, 45.4f, 41.7f, 0.0f};
    }

    @Override // id.icapps.savera.activities.dashboard.AbstractGaugeWidget
    protected void draw(DashboardFragment.DashboardData dashboardData) {
        VO2MaxData vo2MaxData = (VO2MaxData) dashboardData.get(getWidgetKey());
        if (vo2MaxData == null) {
            drawSimpleGauge(0, -1.0f);
            return;
        }
        int[] colors = getColors();
        float[] segments = getSegments();
        float[] vo2MaxRanges = getVO2MaxRanges();
        float vo2MaxValue = calculateVO2maxGaugeValue(vo2MaxRanges, vo2MaxData.value != -1.0f ? vo2MaxData.value : 0.0f);
        setText(String.valueOf(vo2MaxData.value != -1.0f ? Integer.valueOf(Math.round(vo2MaxData.value)) : "-"));
        drawSegmentedGauge(colors, segments, vo2MaxValue, false, true);
    }

    private float calculateVO2maxGaugeValue(float[] vo2MaxRanges, float vo2MaxValue) {
        for (int i = 0; i < vo2MaxRanges.length; i++) {
            if (vo2MaxValue - vo2MaxRanges[i] > 0.0f) {
                float rangeValue = i + (-1) >= 0 ? vo2MaxRanges[i - 1] : 60.0f;
                float rangeDiff = rangeValue - vo2MaxRanges[i];
                float valueDiff = vo2MaxValue - vo2MaxRanges[i];
                float multiplayer = valueDiff / rangeDiff;
                float value = ((4 - i) * 0.2f) + ((multiplayer <= 1.0f ? multiplayer : 1.0f) * 0.2f);
                return value;
            }
        }
        return -1.0f;
    }

    /* loaded from: classes12.dex */
    private static class VO2MaxData implements Serializable {
        private float value;

        private VO2MaxData() {
            this.value = -1.0f;
        }
    }
}
