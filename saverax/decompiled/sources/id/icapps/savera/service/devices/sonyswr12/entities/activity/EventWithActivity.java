package id.icapps.savera.service.devices.sonyswr12.entities.activity;

import id.icapps.savera.service.devices.sonyswr12.SonySWR12Util;
import id.icapps.savera.service.devices.sonyswr12.util.ByteArrayReader;
import id.icapps.savera.service.devices.sonyswr12.util.IntFormat;
import id.icapps.savera.service.devices.sonyswr12.util.UIntBitReader;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes17.dex */
public class EventWithActivity extends EventBase {
    public final List<ActivityBase> activityList;
    public final long timeStampSec;

    private EventWithActivity(long timeStampSec, List<ActivityBase> activityList) {
        super(EventCode.ACTIVITY_DATA);
        this.timeStampSec = timeStampSec;
        this.activityList = activityList;
    }

    public static EventWithActivity fromByteArray(ByteArrayReader byteArrayReader) {
        ActivityBase activityPayload;
        long timeOffset = byteArrayReader.readInt(IntFormat.UINT32);
        long timeStampSec = SonySWR12Util.secSince2013() + timeOffset;
        ArrayList<ActivityBase> activities = new ArrayList<>();
        while (byteArrayReader.getBytesLeft() > 0) {
            UIntBitReader uIntBitReader = new UIntBitReader(byteArrayReader.readInt(IntFormat.UINT32), 32);
            ActivityType activityType = ActivityType.fromInt(uIntBitReader.read(4));
            int offsetMin = uIntBitReader.read(12);
            switch (activityType) {
                case SLEEP:
                    int duration = uIntBitReader.read(14);
                    SleepLevel sleepLevel = SleepLevel.fromInt(uIntBitReader.read(2));
                    ActivityBase activityPayload2 = new ActivitySleep(offsetMin, duration, sleepLevel, Long.valueOf(timeStampSec));
                    activityPayload = activityPayload2;
                    break;
                case HEART_RATE:
                    int bpm = uIntBitReader.read(16);
                    activityPayload = new ActivityHeartRate(offsetMin, bpm, Long.valueOf(timeStampSec));
                    break;
                default:
                    int data = uIntBitReader.read(16);
                    activityPayload = new ActivityWithData(activityType, offsetMin, data, Long.valueOf(timeStampSec));
                    break;
            }
            activities.add(activityPayload);
        }
        return new EventWithActivity(timeStampSec, activities);
    }
}
