package id.icapps.savera.service.devices.sonyswr12.entities.activity;

/* loaded from: classes17.dex */
public class ActivityWithData extends ActivityBase {
    public final int data;

    public ActivityWithData(ActivityType activityType, int timeOffsetMin, int data, Long timeStampSec) {
        super(activityType, timeOffsetMin, timeStampSec.longValue());
        if (data < 0 || data > 65535) {
            throw new IllegalArgumentException("data out of range: " + data);
        }
        this.data = data;
    }
}
