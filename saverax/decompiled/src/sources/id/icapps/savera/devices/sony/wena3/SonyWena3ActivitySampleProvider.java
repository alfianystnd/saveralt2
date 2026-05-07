package id.icapps.savera.devices.sony.wena3;

import de.greenrobot.dao.AbstractDao;
import de.greenrobot.dao.Property;
import id.icapps.savera.devices.AbstractSampleProvider;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.Wena3ActivitySample;
import id.icapps.savera.entities.Wena3ActivitySampleDao;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivityKind;
import id.icapps.savera.service.devices.sony.wena3.protocol.packets.activity.BehaviorSample;

/* loaded from: classes6.dex */
public class SonyWena3ActivitySampleProvider extends AbstractSampleProvider<Wena3ActivitySample> {
    public SonyWena3ActivitySampleProvider(GBDevice device, DaoSession session) {
        super(device, session);
    }

    @Override // id.icapps.savera.devices.AbstractSampleProvider
    public AbstractDao<Wena3ActivitySample, ?> getSampleDao() {
        return getSession().getWena3ActivitySampleDao();
    }

    @Override // id.icapps.savera.devices.AbstractSampleProvider
    protected Property getRawKindSampleProperty() {
        return null;
    }

    @Override // id.icapps.savera.devices.AbstractSampleProvider
    protected Property getTimestampSampleProperty() {
        return Wena3ActivitySampleDao.Properties.Timestamp;
    }

    @Override // id.icapps.savera.devices.AbstractSampleProvider
    protected Property getDeviceIdentifierSampleProperty() {
        return Wena3ActivitySampleDao.Properties.DeviceId;
    }

    @Override // id.icapps.savera.devices.SampleProvider
    public ActivityKind normalizeType(int rawType) {
        if (rawType < 0 || rawType >= BehaviorSample.Type.LUT.length) {
            return ActivityKind.UNKNOWN;
        }
        BehaviorSample.Type internalType = BehaviorSample.Type.LUT[rawType];
        switch (internalType) {
            case NOT_WEARING:
                return ActivityKind.NOT_WORN;
            case WALK:
                return ActivityKind.WALKING;
            case RUN:
                return ActivityKind.RUNNING;
            case EXERCISE:
                return ActivityKind.EXERCISE;
            case SLEEP_LIGHT:
                return ActivityKind.LIGHT_SLEEP;
            case SLEEP_REM:
                return ActivityKind.REM_SLEEP;
            case SLEEP_DEEP:
                return ActivityKind.DEEP_SLEEP;
            default:
                return ActivityKind.UNKNOWN;
        }
    }

    @Override // id.icapps.savera.devices.SampleProvider
    public int toRawActivityKind(ActivityKind activityKind) {
        switch (activityKind) {
            case NOT_MEASURED:
            case NOT_WORN:
                return BehaviorSample.Type.NOT_WEARING.ordinal();
            case WALKING:
                return BehaviorSample.Type.WALK.ordinal();
            case RUNNING:
                return BehaviorSample.Type.RUN.ordinal();
            case LIGHT_SLEEP:
                return BehaviorSample.Type.SLEEP_LIGHT.ordinal();
            case REM_SLEEP:
                return BehaviorSample.Type.SLEEP_REM.ordinal();
            case DEEP_SLEEP:
                return BehaviorSample.Type.SLEEP_DEEP.ordinal();
            case EXERCISE:
                return BehaviorSample.Type.EXERCISE.ordinal();
            default:
                return BehaviorSample.Type.UNKNOWN.ordinal();
        }
    }

    @Override // id.icapps.savera.devices.SampleProvider
    public float normalizeIntensity(int rawIntensity) {
        return 0.0f;
    }

    @Override // id.icapps.savera.devices.SampleProvider
    public Wena3ActivitySample createActivitySample() {
        return new Wena3ActivitySample();
    }
}
