package id.icapps.savera.service.devices.sonyswr12.entities.activity;

/* loaded from: classes17.dex */
public class ActivityHeartRate extends ActivityBase {
    public final int bpm;

    public ActivityHeartRate(int timeOffsetMin, int bpm, Long timeStampSec) {
        super(ActivityType.HEART_RATE, timeOffsetMin, timeStampSec.longValue());
        if (bpm < 0 || bpm > 65535) {
            throw new IllegalArgumentException("bpm out of range: " + bpm);
        }
        this.bpm = bpm;
    }
}
