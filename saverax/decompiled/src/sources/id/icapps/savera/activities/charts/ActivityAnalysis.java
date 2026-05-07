package id.icapps.savera.activities.charts;

import id.icapps.savera.model.ActivityAmount;
import id.icapps.savera.model.ActivityAmounts;
import id.icapps.savera.model.ActivityKind;
import id.icapps.savera.model.ActivitySample;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes15.dex */
public class ActivityAnalysis {
    public static final Logger LOG = LoggerFactory.getLogger((Class<?>) ActivityAnalysis.class);
    protected HashMap<Integer, Long> stats = new HashMap<>();
    private int maxSpeed = 0;

    public ActivityAmounts calculateActivityAmounts(List<? extends ActivitySample> samples) {
        ActivityAmount amount;
        Iterator<? extends ActivitySample> it;
        ActivityAnalysis activityAnalysis = this;
        ActivityAmount deepSleep = new ActivityAmount(ActivityKind.DEEP_SLEEP);
        ActivityAmount lightSleep = new ActivityAmount(ActivityKind.LIGHT_SLEEP);
        ActivityAmount remSleep = new ActivityAmount(ActivityKind.REM_SLEEP);
        ActivityAmount awakeSleep = new ActivityAmount(ActivityKind.AWAKE_SLEEP);
        ActivityAmount notWorn = new ActivityAmount(ActivityKind.NOT_WORN);
        ActivityAmount activity = new ActivityAmount(ActivityKind.ACTIVITY);
        ActivityAmount previousAmount = null;
        ActivitySample previousSample = null;
        Iterator<? extends ActivitySample> it2 = samples.iterator();
        while (it2.hasNext()) {
            ActivitySample sample = it2.next();
            switch (sample.getKind()) {
                case DEEP_SLEEP:
                    amount = deepSleep;
                    break;
                case LIGHT_SLEEP:
                    amount = lightSleep;
                    break;
                case REM_SLEEP:
                    amount = remSleep;
                    break;
                case AWAKE_SLEEP:
                    amount = awakeSleep;
                    break;
                case NOT_WORN:
                    amount = notWorn;
                    break;
                default:
                    amount = activity;
                    break;
            }
            int steps = sample.getSteps();
            if (steps > 0) {
                amount.addSteps(steps);
            }
            int distance = sample.getDistanceCm();
            if (distance >= 0) {
                amount.addDistance(distance);
            }
            if (previousSample != null) {
                long timeDifference = sample.getTimestamp() - previousSample.getTimestamp();
                it = it2;
                if (previousSample.getRawKind() == sample.getRawKind()) {
                    amount.addSeconds(timeDifference);
                } else {
                    long sharedTimeDifference = ((float) timeDifference) / 2.0f;
                    previousAmount.addSeconds(sharedTimeDifference);
                    amount.addSeconds(sharedTimeDifference);
                }
                if (steps > 0 && sample.getKind() == ActivityKind.ACTIVITY) {
                    if (steps > activityAnalysis.maxSpeed) {
                        activityAnalysis.maxSpeed = steps;
                    }
                    if (!activityAnalysis.stats.containsKey(Integer.valueOf(steps))) {
                        activityAnalysis.stats.put(Integer.valueOf(steps), Long.valueOf(timeDifference));
                    } else {
                        long time = activityAnalysis.stats.get(Integer.valueOf(steps)).longValue();
                        activityAnalysis.stats.put(Integer.valueOf(steps), Long.valueOf(timeDifference + time));
                    }
                }
            } else {
                it = it2;
            }
            amount.setStartDate(sample.getTimestamp());
            amount.setEndDate(sample.getTimestamp());
            previousAmount = amount;
            previousSample = sample;
            activityAnalysis = this;
            it2 = it;
        }
        ActivityAmounts result = new ActivityAmounts();
        if (deepSleep.getTotalSeconds() > 0) {
            result.addAmount(deepSleep);
        }
        if (lightSleep.getTotalSeconds() > 0) {
            result.addAmount(lightSleep);
        }
        if (remSleep.getTotalSeconds() > 0) {
            result.addAmount(remSleep);
        }
        if (awakeSleep.getTotalSeconds() > 0) {
            result.addAmount(awakeSleep);
        }
        if (activity.getTotalSeconds() > 0) {
            result.addAmount(activity);
        }
        if (notWorn.getTotalSeconds() > 0) {
            result.addAmount(notWorn);
        }
        result.calculatePercentages();
        return result;
    }

    int calculateTotalSteps(List<? extends ActivitySample> samples) {
        int totalSteps = 0;
        for (ActivitySample sample : samples) {
            int steps = sample.getSteps();
            if (steps > 0) {
                totalSteps += steps;
            }
        }
        return totalSteps;
    }
}
