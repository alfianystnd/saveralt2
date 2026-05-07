package id.icapps.savera.devices.miband;

import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivityKind;

/* loaded from: classes9.dex */
public class MiBandSampleProvider extends AbstractMiBandSampleProvider {
    public static final int TYPE_ACTIVITY = -1;
    public static final int TYPE_CHARGING = 6;
    public static final int TYPE_DEEP_SLEEP = 4;
    public static final int TYPE_LIGHT_SLEEP = 5;
    public static final int TYPE_NONWEAR = 3;
    public static final int TYPE_UNKNOWN = -1;

    public MiBandSampleProvider(GBDevice device, DaoSession session) {
        super(device, session);
    }

    @Override // id.icapps.savera.devices.SampleProvider
    public ActivityKind normalizeType(int rawType) {
        switch (rawType) {
            case -1:
                return ActivityKind.ACTIVITY;
            case 0:
            case 1:
            case 2:
            default:
                return ActivityKind.UNKNOWN;
            case 3:
                return ActivityKind.NOT_WORN;
            case 4:
                return ActivityKind.DEEP_SLEEP;
            case 5:
                return ActivityKind.LIGHT_SLEEP;
            case 6:
                return ActivityKind.NOT_WORN;
        }
    }

    @Override // id.icapps.savera.devices.SampleProvider
    public int toRawActivityKind(ActivityKind activityKind) {
        switch (activityKind) {
            case ACTIVITY:
                return -1;
            case DEEP_SLEEP:
                return 4;
            case LIGHT_SLEEP:
                return 5;
            case NOT_WORN:
                return 3;
            default:
                return -1;
        }
    }
}
