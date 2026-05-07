package id.icapps.savera.activities.dashboard;

import android.os.Bundle;
import android.text.SpannableString;
import android.text.TextUtils;
import android.text.format.DateUtils;
import android.text.style.RelativeSizeSpan;
import androidx.core.content.ContextCompat;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.DashboardFragment;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.BodyEnergySample;
import java.io.Serializable;
import java.util.List;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes12.dex */
public class DashboardBodyEnergyWidget extends AbstractGaugeWidget {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) DashboardBodyEnergyWidget.class);

    public DashboardBodyEnergyWidget() {
        super(C1661R.string.body_energy, "bodyenergy");
    }

    public static DashboardBodyEnergyWidget newInstance(DashboardFragment.DashboardData dashboardData) {
        DashboardBodyEnergyWidget fragment = new DashboardBodyEnergyWidget();
        Bundle args = new Bundle();
        args.putSerializable(ARG_DASHBOARD_DATA, dashboardData);
        fragment.setArguments(args);
        return fragment;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.dashboard.AbstractDashboardWidget
    public boolean isSupportedBy(GBDevice device) {
        return device.getDeviceCoordinator().supportsBodyEnergy();
    }

    @Override // id.icapps.savera.activities.dashboard.AbstractGaugeWidget
    protected void populateData(DashboardFragment.DashboardData dashboardData) {
        DBHandler dbHandler;
        List<GBDevice> devices = getSupportedDevices(dashboardData);
        long j = 1000;
        boolean isToday = DateUtils.isToday(dashboardData.timeTo * 1000);
        BodyEnergyData data = new BodyEnergyData();
        data.isToday = isToday;
        if (isToday) {
            BodyEnergySample sample = null;
            try {
                dbHandler = GBApplication.acquireDB();
                try {
                    for (GBDevice dev : devices) {
                        BodyEnergySample latestSample = dev.getDeviceCoordinator().getBodyEnergySampleProvider(dev, dbHandler.getDaoSession()).getLatestSample();
                        if (latestSample != null && (sample == null || latestSample.getTimestamp() > sample.getTimestamp())) {
                            sample = latestSample;
                        }
                    }
                    if (sample != null) {
                        data.value = sample.getEnergy();
                    }
                    if (dbHandler != null) {
                        dbHandler.close();
                    }
                } finally {
                    if (dbHandler == null) {
                        throw th;
                    }
                    try {
                        dbHandler.close();
                        throw th;
                    } catch (Throwable th) {
                        th.addSuppressed(th);
                    }
                }
            } catch (Exception e) {
                LOG.error("Could not get body energy for today", (Throwable) e);
            }
        } else {
            try {
                dbHandler = GBApplication.acquireDB();
                try {
                    for (GBDevice dev2 : devices) {
                        if ((dashboardData.showAllDevices || dashboardData.showDeviceList.contains(dev2.getAddress())) && dev2.getDeviceCoordinator().supportsBodyEnergy()) {
                            List<? extends BodyEnergySample> samples = dev2.getDeviceCoordinator().getBodyEnergySampleProvider(dev2, dbHandler.getDaoSession()).getAllSamples(dashboardData.timeFrom * j, dashboardData.timeTo * j);
                            if (samples.size() > 1) {
                                int gained = 0;
                                int lost = 0;
                                for (int i = 1; i < samples.size(); i++) {
                                    BodyEnergySample s1 = samples.get(i - 1);
                                    BodyEnergySample s2 = samples.get(i);
                                    if (s2.getEnergy() > s1.getEnergy()) {
                                        gained += s2.getEnergy() - s1.getEnergy();
                                    } else {
                                        lost += s1.getEnergy() - s2.getEnergy();
                                    }
                                }
                                data.gained = gained;
                                data.lost = lost;
                            }
                        }
                        j = 1000;
                    }
                    if (dbHandler != null) {
                        dbHandler.close();
                    }
                } finally {
                }
            } catch (Exception e2) {
                LOG.error("Could not calculate average stress", (Throwable) e2);
            }
        }
        dashboardData.put("bodyenergy", data);
    }

    @Override // id.icapps.savera.activities.dashboard.AbstractGaugeWidget
    protected void draw(DashboardFragment.DashboardData dashboardData) {
        BodyEnergyData bodyEnergyData = (BodyEnergyData) dashboardData.get("bodyenergy");
        if (bodyEnergyData == null) {
            drawSimpleGauge(0, -1.0f);
            return;
        }
        int colorEnergy = ContextCompat.getColor(GBApplication.getContext(), C1661R.color.body_energy_level_color);
        if (bodyEnergyData.isToday) {
            if (bodyEnergyData.value < 0) {
                drawSimpleGauge(0, -1.0f);
                return;
            } else {
                setText(String.valueOf(bodyEnergyData.value));
                drawSimpleGauge(colorEnergy, bodyEnergyData.value / 100.0f);
                return;
            }
        }
        if (bodyEnergyData.gained < 0 || bodyEnergyData.lost < 0) {
            drawSimpleGauge(0, -1.0f);
            return;
        }
        int diff = bodyEnergyData.gained - bodyEnergyData.lost;
        SpannableString spanGain = new SpannableString("↑" + bodyEnergyData.gained);
        SpannableString spanLost = new SpannableString("↓" + bodyEnergyData.lost);
        spanGain.setSpan(new RelativeSizeSpan(0.65f), 0, 1, 33);
        spanLost.setSpan(new RelativeSizeSpan(0.65f), 0, 1, 33);
        setText(TextUtils.concat(spanGain, StringUtils.SPACE, spanLost));
        drawSimpleGauge(colorEnergy, Math.abs(diff) / 100.0f);
        int[] colors = {colorEnergy, ContextCompat.getColor(GBApplication.getContext(), C1661R.color.body_energy_lost_color)};
        float[] segments = {bodyEnergyData.gained / (bodyEnergyData.gained + bodyEnergyData.lost), bodyEnergyData.lost / (bodyEnergyData.gained + bodyEnergyData.lost)};
        drawSegmentedGauge(colors, segments, -1.0f, false, true);
    }

    /* loaded from: classes12.dex */
    private static class BodyEnergyData implements Serializable {
        private int gained;
        private boolean isToday;
        private int lost;
        private int value;

        private BodyEnergyData() {
            this.value = -1;
            this.gained = -1;
            this.lost = -1;
        }
    }
}
