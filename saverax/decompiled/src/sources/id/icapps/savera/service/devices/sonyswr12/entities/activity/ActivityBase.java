package id.icapps.savera.service.devices.sonyswr12.entities.activity;

/* loaded from: classes17.dex */
public abstract class ActivityBase {
    private final long timeStampSec;
    protected final ActivityType type;

    public ActivityBase(ActivityType type, int timeOffsetMin, long timeStampSec) {
        if (timeOffsetMin < 0 || timeOffsetMin > 1440) {
            throw new IllegalArgumentException("activity time offset out of range: " + timeOffsetMin);
        }
        this.type = type;
        this.timeStampSec = (timeOffsetMin * 60) + timeStampSec;
    }

    public final int getTimeStampSec() {
        return (int) this.timeStampSec;
    }

    public final ActivityType getType() {
        return this.type;
    }
}
