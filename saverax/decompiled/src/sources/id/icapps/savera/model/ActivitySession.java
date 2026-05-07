package id.icapps.savera.model;

import java.io.Serializable;
import java.util.Date;

/* loaded from: classes15.dex */
public class ActivitySession implements Serializable {
    private final int activeSteps;
    private final ActivityKind activityKind;
    private final float distance;
    private final Date endTime;
    private final int heartRateAverage;
    private final float intensity;
    private boolean isEmptySummary;
    private int sessionCount;
    private int sessionType;
    private final Date startTime;
    private int totalDaySteps;
    public static int SESSION_NORMAL = 1;
    public static int SESSION_SUMMARY = 2;
    public static int SESSION_ONGOING = 3;
    public static int SESSION_EMPTY = 4;

    public ActivitySession(Date startTime, Date endTime, int steps, int heartRateAverage, float intensity, float distance, ActivityKind activityKind) {
        this.sessionCount = 0;
        this.sessionType = SESSION_NORMAL;
        this.isEmptySummary = false;
        this.startTime = startTime;
        this.endTime = endTime;
        this.activeSteps = steps;
        this.heartRateAverage = heartRateAverage;
        this.intensity = intensity;
        this.distance = distance;
        this.activityKind = activityKind;
    }

    public ActivitySession() {
        this.sessionCount = 0;
        this.sessionType = SESSION_NORMAL;
        this.isEmptySummary = false;
        this.startTime = null;
        this.endTime = null;
        this.activeSteps = 0;
        this.heartRateAverage = 0;
        this.intensity = 0.0f;
        this.distance = 0.0f;
        this.activityKind = ActivityKind.UNKNOWN;
    }

    public Date getStartTime() {
        return this.startTime;
    }

    public Date getEndTime() {
        return this.endTime;
    }

    public int getActiveSteps() {
        return this.activeSteps;
    }

    public int getHeartRateAverage() {
        return this.heartRateAverage;
    }

    public ActivityKind getActivityKind() {
        return this.activityKind;
    }

    public float getIntensity() {
        return this.intensity;
    }

    public float getDistance() {
        return this.distance;
    }

    public int getSessionCount() {
        return this.sessionCount;
    }

    public void setSessionCount(int sessionCount) {
        this.sessionCount = sessionCount;
    }

    public int getSessionType() {
        return this.sessionType;
    }

    public void setSessionType(int sessionType) {
        this.sessionType = sessionType;
    }

    public boolean getIsEmptySummary() {
        return this.isEmptySummary;
    }

    public void setEmptySummary(boolean emptySummary) {
        this.isEmptySummary = emptySummary;
    }

    public int getTotalDaySteps() {
        return this.totalDaySteps;
    }

    public void setTotalDaySteps(int totalDaySteps) {
        this.totalDaySteps = totalDaySteps;
    }
}
