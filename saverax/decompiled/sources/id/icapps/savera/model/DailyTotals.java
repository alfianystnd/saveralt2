package id.icapps.savera.model;

import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.charts.ActivityAnalysis;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.devices.DeviceCoordinator;
import id.icapps.savera.devices.SampleProvider;
import id.icapps.savera.entities.AbstractActivitySample;
import id.icapps.savera.impl.GBDevice;
import java.io.Serializable;
import java.util.Calendar;
import java.util.List;
import org.apache.commons.lang3.tuple.Pair;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes15.dex */
public class DailyTotals implements Serializable {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) DailyTotals.class);
    private final long distance;
    private final long[] sleep;
    private final long steps;

    public DailyTotals() {
        this(0L, 0L, new long[]{0, 0, 0, 0});
    }

    public DailyTotals(long steps, long distance, long[] sleep) {
        this.steps = steps;
        this.distance = distance;
        this.sleep = sleep;
    }

    public long getSteps() {
        return this.steps;
    }

    public long getDistance() {
        return this.distance;
    }

    public long getSleep() {
        return this.sleep[0] + this.sleep[1] + this.sleep[2];
    }

    public static DailyTotals getDailyTotalsForDevice(GBDevice device, Calendar day) {
        try {
            DBHandler handler = GBApplication.acquireDB();
            try {
                DailyTotals dailyTotalsForDevice = getDailyTotalsForDevice(device, day, handler);
                if (handler != null) {
                    handler.close();
                }
                return dailyTotalsForDevice;
            } finally {
            }
        } catch (Exception e) {
            return new DailyTotals();
        }
    }

    public static DailyTotals getDailyTotalsForDevice(GBDevice device, Calendar day, DBHandler handler) {
        ActivityAnalysis analysis = new ActivityAnalysis();
        ActivityAmounts amountsSteps = analysis.calculateActivityAmounts(getSamplesOfDay(handler, day, 0, device));
        ActivityAmounts amountsSleep = analysis.calculateActivityAmounts(getSamplesOfDay(handler, day, -12, device));
        long[] sleep = getTotalsSleepForActivityAmounts(amountsSleep);
        Pair<Long, Long> stepsDistance = getTotalsStepsForActivityAmounts(amountsSteps);
        return new DailyTotals(stepsDistance.getLeft().longValue(), stepsDistance.getRight().longValue(), sleep);
    }

    public static long[] getTotalsSleepForActivityAmounts(ActivityAmounts activityAmounts) {
        long totalSecondsDeepSleep = 0;
        long totalSecondsLightSleep = 0;
        long totalSecondsRemSleep = 0;
        long totalSecondsAwakeSleep = 0;
        for (ActivityAmount amount : activityAmounts.getAmounts()) {
            if (amount.getActivityKind() == ActivityKind.DEEP_SLEEP) {
                totalSecondsDeepSleep += amount.getTotalSeconds();
            } else if (amount.getActivityKind() == ActivityKind.LIGHT_SLEEP) {
                totalSecondsLightSleep += amount.getTotalSeconds();
            } else if (amount.getActivityKind() == ActivityKind.REM_SLEEP) {
                totalSecondsRemSleep += amount.getTotalSeconds();
            } else if (amount.getActivityKind() == ActivityKind.AWAKE_SLEEP) {
                totalSecondsAwakeSleep += amount.getTotalSeconds();
            }
        }
        long totalMinutesDeepSleep = totalSecondsDeepSleep / 60;
        long totalMinutesLightSleep = totalSecondsLightSleep / 60;
        long totalMinutesRemSleep = totalSecondsRemSleep / 60;
        long totalMinutesAwakeSleep = totalSecondsAwakeSleep / 60;
        return new long[]{totalMinutesLightSleep, totalMinutesDeepSleep, totalMinutesRemSleep, totalMinutesAwakeSleep};
    }

    public static Pair<Long, Long> getTotalsStepsForActivityAmounts(ActivityAmounts activityAmounts) {
        long totalSteps = 0;
        long totalDistance = 0;
        for (ActivityAmount amount : activityAmounts.getAmounts()) {
            totalSteps += amount.getTotalSteps();
            totalDistance += amount.getTotalDistance();
        }
        return Pair.m947of(Long.valueOf(totalSteps), Long.valueOf(totalDistance));
    }

    private static List<? extends ActivitySample> getSamplesOfDay(DBHandler db, Calendar day, int offsetHours, GBDevice device) {
        Calendar day2 = (Calendar) day.clone();
        day2.set(11, 0);
        day2.set(12, 0);
        day2.set(13, 0);
        day2.add(10, offsetHours);
        int startTs = (int) (day2.getTimeInMillis() / 1000);
        int endTs = (86400 + startTs) - 1;
        return getSamples(db, device, startTs, endTs);
    }

    public static List<? extends ActivitySample> getSamples(DBHandler db, GBDevice device, int tsFrom, int tsTo) {
        return getAllSamples(db, device, tsFrom, tsTo);
    }

    protected static SampleProvider<? extends AbstractActivitySample> getProvider(DBHandler db, GBDevice device) {
        DeviceCoordinator coordinator = device.getDeviceCoordinator();
        return coordinator.getSampleProvider(device, db.getDaoSession());
    }

    protected static List<? extends ActivitySample> getAllSamples(DBHandler db, GBDevice device, int tsFrom, int tsTo) {
        SampleProvider<? extends ActivitySample> provider = getProvider(db, device);
        return provider.getAllActivitySamples(tsFrom, tsTo);
    }

    public static ActivitySample getFirstSample(DBHandler db, GBDevice device) {
        SampleProvider<? extends ActivitySample> provider = getProvider(db, device);
        return provider.getFirstActivitySample();
    }
}
