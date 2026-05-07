package id.icapps.savera.service.devices.sonyswr12.entities.activity;

/* loaded from: classes17.dex */
public class ActivitySleep extends ActivityBase {
    public final int durationMin;
    public final SleepLevel sleepLevel;

    public ActivitySleep(int timeOffsetMin, int durationMin, SleepLevel sleepLevel, Long timeStampSec) {
        super(ActivityType.SLEEP, timeOffsetMin, timeStampSec.longValue());
        this.durationMin = durationMin;
        this.sleepLevel = sleepLevel;
    }
}
