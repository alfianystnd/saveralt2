package id.icapps.savera.activities.charts;

import id.icapps.savera.GBApplication;
import id.icapps.savera.model.ActivityKind;
import id.icapps.savera.model.ActivitySample;
import id.icapps.savera.model.ActivitySession;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes15.dex */
public class StepAnalysis {
    protected static final Logger LOG = LoggerFactory.getLogger((Class<?>) StepAnalysis.class);
    private int totalDailySteps = 0;

    /* JADX WARN: Removed duplicated region for block: B:35:0x01e6  */
    /* JADX WARN: Removed duplicated region for block: B:47:0x0266  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public java.util.List<id.icapps.savera.model.ActivitySession> calculateStepSessions(java.util.List<? extends id.icapps.savera.model.ActivitySample> r50) {
        /*
            Method dump skipped, instructions count: 795
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: id.icapps.savera.activities.charts.StepAnalysis.calculateStepSessions(java.util.List):java.util.List");
    }

    public ActivitySession calculateSummary(List<ActivitySession> sessions, boolean empty) {
        int stepsSum = 0;
        int heartRateAverage = 0;
        List<Integer> heartRateSum = new ArrayList<>();
        int distanceSum = 0;
        float intensitySum = 0.0f;
        long durationSum = 0;
        for (ActivitySession session : sessions) {
            Date startTime = session.getStartTime();
            Date endTime = session.getEndTime();
            durationSum += endTime.getTime() - startTime.getTime();
            stepsSum += session.getActiveSteps();
            distanceSum = (int) (distanceSum + session.getDistance());
            heartRateSum.add(Integer.valueOf(session.getHeartRateAverage()));
            intensitySum += session.getIntensity();
        }
        int sessionCount = sessions.toArray().length;
        if (heartRateSum.toArray().length > 0) {
            heartRateAverage = calculateSumOfInts(heartRateSum) / heartRateSum.toArray().length;
        }
        Date startTime2 = new Date(0L);
        Date endTime2 = new Date(durationSum);
        ActivitySession stepSessionSummary = new ActivitySession(startTime2, endTime2, stepsSum, heartRateAverage, intensitySum, distanceSum, ActivityKind.UNKNOWN);
        stepSessionSummary.setSessionCount(sessionCount);
        stepSessionSummary.setSessionType(ActivitySession.SESSION_SUMMARY);
        stepSessionSummary.setEmptySummary(empty);
        stepSessionSummary.setTotalDaySteps(this.totalDailySteps);
        return stepSessionSummary;
    }

    public ActivitySession getOngoingSessions(List<ActivitySession> sessions) {
        for (ActivitySession session : sessions) {
            if (session.getSessionType() == ActivitySession.SESSION_ONGOING) {
                return session;
            }
        }
        return null;
    }

    private int calculateSumOfInts(List<Integer> samples) {
        int result = 0;
        for (Integer sample : samples) {
            result += sample.intValue();
        }
        return result;
    }

    private ActivityKind detect_activity_kind(int session_length, int activeSteps, int heartRateAverage, float intensity) {
        int MIN_STEPS_PER_MINUTE_FOR_RUN = GBApplication.getPrefs().getInt("chart_list_min_steps_per_minute_for_run", 120);
        int spm = activeSteps / (session_length / 60);
        if (spm > MIN_STEPS_PER_MINUTE_FOR_RUN) {
            return ActivityKind.RUNNING;
        }
        if (activeSteps > 200) {
            return ActivityKind.WALKING;
        }
        if (heartRateAverage > 90 && intensity > 15.0f) {
            return ActivityKind.EXERCISE;
        }
        return ActivityKind.ACTIVITY;
    }

    private Date getDateFromSample(ActivitySample sample) {
        return new Date(sample.getTimestamp() * 1000);
    }
}
