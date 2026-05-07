package id.icapps.savera.model;

import java.util.Date;

/* loaded from: classes15.dex */
public class ActivityAmount {
    private final ActivityKind activityKind;
    private short percent;
    private long totalDistance;
    private long totalSeconds;
    private long totalSteps;
    private Date startDate = null;
    private Date endDate = null;

    public ActivityAmount(ActivityKind activityKind) {
        this.activityKind = activityKind;
    }

    public void addSeconds(long seconds) {
        this.totalSeconds += seconds;
    }

    public void addSteps(long steps) {
        this.totalSteps += steps;
    }

    public void addDistance(long distance) {
        this.totalDistance += distance;
    }

    public long getTotalSeconds() {
        return this.totalSeconds;
    }

    public long getTotalSteps() {
        return this.totalSteps;
    }

    public long getTotalDistance() {
        return this.totalDistance;
    }

    public ActivityKind getActivityKind() {
        return this.activityKind;
    }

    public short getPercent() {
        return this.percent;
    }

    public void setPercent(short percent) {
        this.percent = percent;
    }

    public Date getStartDate() {
        return this.startDate;
    }

    public void setStartDate(int seconds) {
        if (this.startDate == null) {
            this.startDate = new Date(seconds * 1000);
        }
    }

    public Date getEndDate() {
        return this.endDate;
    }

    public void setEndDate(int seconds) {
        this.endDate = new Date(seconds * 1000);
    }
}
