package id.icapps.savera.devices.sonyswr12;

import de.greenrobot.dao.AbstractDao;
import de.greenrobot.dao.Property;
import id.icapps.savera.devices.AbstractSampleProvider;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.SonySWR12Sample;
import id.icapps.savera.entities.SonySWR12SampleDao;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivityKind;

/* loaded from: classes9.dex */
public class SonySWR12SampleProvider extends AbstractSampleProvider<SonySWR12Sample> {
    public SonySWR12SampleProvider(GBDevice device, DaoSession session) {
        super(device, session);
    }

    @Override // id.icapps.savera.devices.AbstractSampleProvider
    public AbstractDao<SonySWR12Sample, ?> getSampleDao() {
        return getSession().getSonySWR12SampleDao();
    }

    @Override // id.icapps.savera.devices.AbstractSampleProvider
    protected Property getRawKindSampleProperty() {
        return SonySWR12SampleDao.Properties.RawKind;
    }

    @Override // id.icapps.savera.devices.AbstractSampleProvider
    protected Property getTimestampSampleProperty() {
        return SonySWR12SampleDao.Properties.Timestamp;
    }

    @Override // id.icapps.savera.devices.AbstractSampleProvider
    protected Property getDeviceIdentifierSampleProperty() {
        return SonySWR12SampleDao.Properties.DeviceId;
    }

    @Override // id.icapps.savera.devices.SampleProvider
    public ActivityKind normalizeType(int rawType) {
        switch (rawType) {
            case 0:
                return ActivityKind.ACTIVITY;
            case 1:
                return ActivityKind.LIGHT_SLEEP;
            case 2:
                return ActivityKind.DEEP_SLEEP;
            case 3:
                return ActivityKind.NOT_WORN;
            default:
                return ActivityKind.UNKNOWN;
        }
    }

    @Override // id.icapps.savera.devices.SampleProvider
    public int toRawActivityKind(ActivityKind activityKind) {
        switch (activityKind) {
            case ACTIVITY:
                return 0;
            case LIGHT_SLEEP:
                return 1;
            case DEEP_SLEEP:
                return 2;
            case NOT_WORN:
                return 3;
            default:
                return 0;
        }
    }

    @Override // id.icapps.savera.devices.SampleProvider
    public float normalizeIntensity(int rawIntensity) {
        return rawIntensity;
    }

    @Override // id.icapps.savera.devices.SampleProvider
    public SonySWR12Sample createActivitySample() {
        return new SonySWR12Sample();
    }
}
