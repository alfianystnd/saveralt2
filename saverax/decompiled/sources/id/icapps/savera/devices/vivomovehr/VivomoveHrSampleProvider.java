package id.icapps.savera.devices.vivomovehr;

import de.greenrobot.dao.AbstractDao;
import de.greenrobot.dao.Property;
import id.icapps.savera.devices.AbstractSampleProvider;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.VivomoveHrActivitySample;
import id.icapps.savera.entities.VivomoveHrActivitySampleDao;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivityKind;

/* loaded from: classes15.dex */
public class VivomoveHrSampleProvider extends AbstractSampleProvider<VivomoveHrActivitySample> {
    public static final int RAW_NOT_WORN = 251658240;
    public static final int RAW_TYPE_KIND_ACTIVITY = 0;
    public static final int RAW_TYPE_KIND_MASK = 251658240;
    public static final int RAW_TYPE_KIND_SLEEP = 16777216;

    public VivomoveHrSampleProvider(GBDevice device, DaoSession session) {
        super(device, session);
    }

    @Override // id.icapps.savera.devices.SampleProvider
    public ActivityKind normalizeType(int rawType) {
        if (rawType == 251658240) {
            return ActivityKind.NOT_WORN;
        }
        switch (251658240 & rawType) {
            case 0:
                return normalizeActivityType(rawType & (-251658241));
            case 16777216:
                return normalizeSleepType(rawType & (-251658241));
            default:
                return ActivityKind.UNKNOWN;
        }
    }

    private static ActivityKind normalizeActivityType(int rawType) {
        switch (rawType) {
            case 0:
                return ActivityKind.ACTIVITY;
            case 1:
                return ActivityKind.RUNNING;
            case 2:
                return ActivityKind.CYCLING;
            case 3:
                return ActivityKind.VIVOMOVE_HR_TRANSITION;
            case 4:
                return ActivityKind.EXERCISE;
            case 5:
                return ActivityKind.SWIMMING;
            case 6:
                return ActivityKind.WALKING;
            case 7:
            default:
                return ActivityKind.UNKNOWN;
            case 8:
                return ActivityKind.ACTIVITY;
        }
    }

    private static ActivityKind normalizeSleepType(int rawType) {
        switch (rawType) {
            case 0:
                return ActivityKind.DEEP_SLEEP;
            case 1:
                return ActivityKind.LIGHT_SLEEP;
            case 2:
            case 3:
                return ActivityKind.ACTIVITY;
            default:
                return ActivityKind.UNKNOWN;
        }
    }

    @Override // id.icapps.savera.devices.SampleProvider
    public int toRawActivityKind(ActivityKind activityKind) {
        switch (activityKind) {
            case NOT_WORN:
                return 251658240;
            case ACTIVITY:
                return 0;
            case RUNNING:
                return 1;
            case CYCLING:
                return 2;
            case VIVOMOVE_HR_TRANSITION:
                return 3;
            case EXERCISE:
                return 4;
            case SWIMMING:
                return 5;
            case WALKING:
                return 6;
            case LIGHT_SLEEP:
                return 16777217;
            case DEEP_SLEEP:
                return 16777216;
            default:
                return 0;
        }
    }

    @Override // id.icapps.savera.devices.SampleProvider
    public float normalizeIntensity(int rawIntensity) {
        return rawIntensity / 255.0f;
    }

    @Override // id.icapps.savera.devices.SampleProvider
    public VivomoveHrActivitySample createActivitySample() {
        return new VivomoveHrActivitySample();
    }

    @Override // id.icapps.savera.devices.AbstractSampleProvider
    public AbstractDao<VivomoveHrActivitySample, ?> getSampleDao() {
        return getSession().getVivomoveHrActivitySampleDao();
    }

    @Override // id.icapps.savera.devices.AbstractSampleProvider
    protected Property getRawKindSampleProperty() {
        return VivomoveHrActivitySampleDao.Properties.RawKind;
    }

    @Override // id.icapps.savera.devices.AbstractSampleProvider
    protected Property getTimestampSampleProperty() {
        return VivomoveHrActivitySampleDao.Properties.Timestamp;
    }

    @Override // id.icapps.savera.devices.AbstractSampleProvider
    protected Property getDeviceIdentifierSampleProperty() {
        return VivomoveHrActivitySampleDao.Properties.DeviceId;
    }

    public static String rawKindToString(int rawType) {
        if (rawType == 251658240) {
            return "not worn";
        }
        switch (251658240 & rawType) {
            case 0:
                return activityTypeToString(rawType & (-251658241));
            case 16777216:
                return sleepTypeToString(rawType & (-251658241));
            default:
                return "unknown " + rawType;
        }
    }

    private static String activityTypeToString(int rawType) {
        switch (rawType) {
            case 0:
                return "generic";
            case 1:
                return "running";
            case 2:
                return "cycling";
            case 3:
                return "transition";
            case 4:
                return "fitness equipment";
            case 5:
                return "swimming";
            case 6:
                return "walking";
            case 7:
            default:
                return "unknown activity " + rawType;
            case 8:
                return "sedentary";
        }
    }

    private static String sleepTypeToString(int rawType) {
        switch (rawType) {
            case 0:
                return "deep sleep";
            case 1:
                return "light sleep";
            case 2:
                return "awake";
            case 3:
                return "more awake";
            default:
                return "unknown sleep " + rawType;
        }
    }
}
