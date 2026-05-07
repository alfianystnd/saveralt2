package id.icapps.savera.activities.dashboard.data;

import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.DashboardFragment;
import id.icapps.savera.activities.charts.StressChartFragment;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.StressSample;
import java.io.Serializable;
import java.util.List;
import java.util.function.IntConsumer;
import java.util.function.ToIntFunction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.util.Collection;
import p010j$.util.function.IntConsumer$CC;

/* loaded from: classes10.dex */
public class DashboardStressData implements Serializable {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) DashboardStressData.class);
    public int[] ranges;
    public int[] totalTime;
    public int value;

    public static DashboardStressData compute(DashboardFragment.DashboardData dashboardData) {
        List<GBDevice> devices = GBApplication.app().getDeviceManager().getDevices();
        GBDevice stressDevice = null;
        double averageStress = -1.0d;
        final int[] totalTime = new int[StressChartFragment.StressType.values().length];
        try {
            DBHandler dbHandler = GBApplication.acquireDB();
            try {
                for (GBDevice dev : devices) {
                    if (dashboardData.showAllDevices || dashboardData.showDeviceList.contains(dev.getAddress())) {
                        if (dev.getDeviceCoordinator().supportsStressMeasurement()) {
                            List<? extends StressSample> samples = dev.getDeviceCoordinator().getStressSampleProvider(dev, dbHandler.getDaoSession()).getAllSamples(dashboardData.timeFrom * 1000, dashboardData.timeTo * 1000);
                            if (!samples.isEmpty()) {
                                stressDevice = dev;
                                final int[] stressRanges = dev.getDeviceCoordinator().getStressRanges();
                                averageStress = Collection.EL.stream(samples).mapToInt(new ToIntFunction() { // from class: id.icapps.savera.activities.dashboard.data.DashboardStressData$$ExternalSyntheticLambda0
                                    @Override // java.util.function.ToIntFunction
                                    public final int applyAsInt(Object obj) {
                                        return ((StressSample) obj).getStress();
                                    }
                                }).peek(new IntConsumer() { // from class: id.icapps.savera.activities.dashboard.data.DashboardStressData$$ExternalSyntheticLambda1
                                    @Override // java.util.function.IntConsumer
                                    public final void accept(int i) {
                                        DashboardStressData.lambda$compute$0(stressRanges, totalTime, i);
                                    }

                                    @Override // java.util.function.IntConsumer
                                    public /* synthetic */ IntConsumer andThen(IntConsumer intConsumer) {
                                        return IntConsumer$CC.$default$andThen(this, intConsumer);
                                    }
                                }).average().orElse(0.0d);
                            }
                        }
                    }
                }
                if (dbHandler != null) {
                    dbHandler.close();
                }
            } finally {
            }
        } catch (Exception e) {
            LOG.error("Could not compute stress", (Throwable) e);
        }
        if (stressDevice != null) {
            DashboardStressData stressData = new DashboardStressData();
            stressData.value = (int) Math.round(averageStress);
            stressData.ranges = stressDevice.getDeviceCoordinator().getStressRanges();
            stressData.totalTime = totalTime;
            return stressData;
        }
        return null;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ void lambda$compute$0(int[] stressRanges, int[] totalTime, int stress) {
        StressChartFragment.StressType stressType = StressChartFragment.StressType.fromStress(stress, stressRanges);
        if (stressType != StressChartFragment.StressType.UNKNOWN) {
            int ordinal = stressType.ordinal() - 1;
            totalTime[ordinal] = totalTime[ordinal] + 60;
        }
    }
}
