package id.icapps.savera.devices.banglejs;

import android.content.Context;
import id.icapps.savera.entities.BaseActivitySummary;
import id.icapps.savera.model.ActivitySummaryData;
import id.icapps.savera.model.ActivitySummaryEntries;
import id.icapps.savera.model.ActivitySummaryParser;
import id.icapps.savera.model.ActivityUser;
import id.icapps.savera.util.Accumulator;
import id.icapps.savera.util.FileUtils;
import java.io.File;
import java.util.Iterator;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes6.dex */
public class BangleJSWorkoutParser implements ActivitySummaryParser {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) BangleJSWorkoutParser.class);
    private final Context mContext;

    public BangleJSWorkoutParser(Context context) {
        this.mContext = context;
    }

    @Override // id.icapps.savera.model.ActivitySummaryParser
    public BaseActivitySummary parseBinaryData(BaseActivitySummary summary, boolean forDetails) {
        if (!forDetails) {
            return summary;
        }
        if (summary.getRawDetailsPath() == null) {
            return summary;
        }
        File inputFile = FileUtils.tryFixPath(new File(summary.getRawDetailsPath()));
        if (inputFile == null) {
            return summary;
        }
        List<BangleJSActivityPoint> points = BangleJSActivityPoint.fromCsv(inputFile);
        if (points == null) {
            return summary;
        }
        summary.setSummaryData(dataFromPoints(points).toString());
        return summary;
    }

    public static ActivitySummaryData dataFromPoints(List<BangleJSActivityPoint> points) {
        Accumulator accSpeed;
        Accumulator accAltitude;
        Iterator<BangleJSActivityPoint> it;
        ActivityUser activityUser;
        double distanceDiff;
        boolean hasGps;
        boolean hasGps2;
        Accumulator accHeartRate = new Accumulator();
        Accumulator accSpeed2 = new Accumulator();
        Accumulator accAltitude2 = new Accumulator();
        Accumulator accStride = new Accumulator();
        double totalDistance = 0.0d;
        int totalSteps = 0;
        long totalTime = 0;
        long totalActiveTime = 0;
        boolean hasGps3 = false;
        ActivityUser activityUser2 = new ActivityUser();
        BangleJSActivityPoint previousPoint = null;
        Iterator<BangleJSActivityPoint> it2 = points.iterator();
        while (it2.hasNext()) {
            BangleJSActivityPoint p = it2.next();
            if (p.getHeartRate() <= 0) {
                accSpeed = accSpeed2;
                accAltitude = accAltitude2;
                it = it2;
            } else {
                it = it2;
                accSpeed = accSpeed2;
                accAltitude = accAltitude2;
                accHeartRate.add(p.getHeartRate());
            }
            long timeDiff = previousPoint != null ? p.getTime() - previousPoint.getTime() : 0L;
            if (previousPoint == null || previousPoint.getLocation() == null || p.getLocation() == null) {
                activityUser = activityUser2;
                distanceDiff = 0.01d * p.getSteps() * activityUser2.getStepLengthCm();
                hasGps = hasGps3;
            } else {
                distanceDiff = p.getLocation().getDistance(previousPoint.getLocation());
                hasGps = true;
                activityUser = activityUser2;
            }
            if (p.getSteps() <= 0) {
                hasGps2 = hasGps;
            } else {
                hasGps2 = hasGps;
                accStride.add(distanceDiff / p.getSteps());
            }
            totalTime += timeDiff;
            totalDistance += distanceDiff;
            if (distanceDiff != 0.0d) {
                totalActiveTime += timeDiff;
            }
            if (timeDiff > 0) {
                double d = distanceDiff / (timeDiff / 1000.0d);
                accSpeed2 = accSpeed;
                accSpeed2.add(d);
            } else {
                accSpeed2 = accSpeed;
            }
            totalSteps += p.getSteps();
            previousPoint = p;
            activityUser2 = activityUser;
            it2 = it;
            accAltitude2 = accAltitude;
            hasGps3 = hasGps2;
        }
        Accumulator accAltitude3 = accAltitude2;
        boolean hasGps4 = hasGps3;
        ActivitySummaryData summaryData = new ActivitySummaryData();
        if (totalDistance != 0.0d) {
            summaryData.add(ActivitySummaryEntries.DISTANCE_METERS, Float.valueOf((float) totalDistance), ActivitySummaryEntries.UNIT_METERS);
        }
        if (totalActiveTime > 0) {
            double totalDistance2 = totalActiveTime;
            summaryData.add(ActivitySummaryEntries.ACTIVE_SECONDS, Long.valueOf(Math.round(totalDistance2 / 1000.0d)), ActivitySummaryEntries.UNIT_SECONDS);
        }
        if (totalSteps != 0) {
            summaryData.add("steps", Integer.valueOf(totalSteps), ActivitySummaryEntries.UNIT_STEPS);
        }
        if (accHeartRate.getCount() > 0) {
            summaryData.add(ActivitySummaryEntries.HR_AVG, Double.valueOf(accHeartRate.getAverage()), ActivitySummaryEntries.UNIT_BPM);
            summaryData.add(ActivitySummaryEntries.HR_MAX, Integer.valueOf((int) accHeartRate.getMax()), ActivitySummaryEntries.UNIT_BPM);
            summaryData.add(ActivitySummaryEntries.HR_MIN, Integer.valueOf((int) accHeartRate.getMin()), ActivitySummaryEntries.UNIT_BPM);
        }
        if (accStride.getCount() > 0) {
            summaryData.add(ActivitySummaryEntries.STRIDE_AVG, Double.valueOf(accStride.getAverage()), ActivitySummaryEntries.UNIT_METERS);
            summaryData.add(ActivitySummaryEntries.STRIDE_MAX, Double.valueOf(accStride.getMax()), ActivitySummaryEntries.UNIT_METERS);
            summaryData.add(ActivitySummaryEntries.STRIDE_MIN, Double.valueOf(accStride.getMin()), ActivitySummaryEntries.UNIT_METERS);
        }
        if (accSpeed2.getCount() > 0) {
            summaryData.add(ActivitySummaryEntries.SPEED_AVG, Double.valueOf(accSpeed2.getAverage()), ActivitySummaryEntries.UNIT_METERS_PER_SECOND);
            summaryData.add(ActivitySummaryEntries.SPEED_MAX, Double.valueOf(accSpeed2.getMax()), ActivitySummaryEntries.UNIT_METERS_PER_SECOND);
            summaryData.add(ActivitySummaryEntries.SPEED_MIN, Double.valueOf(accSpeed2.getMin()), ActivitySummaryEntries.UNIT_METERS_PER_SECOND);
        }
        if (accAltitude3.getCount() != 0) {
            summaryData.add(ActivitySummaryEntries.ALTITUDE_MAX, Double.valueOf(accAltitude3.getMax()), ActivitySummaryEntries.UNIT_METERS);
            summaryData.add(ActivitySummaryEntries.ALTITUDE_MIN, Double.valueOf(accAltitude3.getMin()), ActivitySummaryEntries.UNIT_METERS);
            summaryData.add(ActivitySummaryEntries.ALTITUDE_AVG, Double.valueOf(accAltitude3.getAverage()), ActivitySummaryEntries.UNIT_METERS);
        }
        if (totalTime > 0) {
            summaryData.add(ActivitySummaryEntries.CADENCE_AVG, Double.valueOf((totalSteps * 30.0d) / (totalTime / 1000.0d)), ActivitySummaryEntries.UNIT_SPM);
        }
        summaryData.add(ActivitySummaryEntries.INTERNAL_HAS_GPS, String.valueOf(hasGps4));
        return summaryData;
    }
}
