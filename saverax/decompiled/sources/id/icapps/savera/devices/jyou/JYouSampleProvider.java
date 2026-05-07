package id.icapps.savera.devices.jyou;

import de.greenrobot.dao.AbstractDao;
import de.greenrobot.dao.Property;
import id.icapps.savera.devices.AbstractSampleProvider;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.JYouActivitySample;
import id.icapps.savera.entities.JYouActivitySampleDao;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivityKind;

/* loaded from: classes7.dex */
public class JYouSampleProvider extends AbstractSampleProvider<JYouActivitySample> {
    public static final int TYPE_ACTIVITY = -1;
    private GBDevice mDevice;
    private DaoSession mSession;
    private final float movementDivisor;

    public JYouSampleProvider(GBDevice device, DaoSession session) {
        super(device, session);
        this.movementDivisor = 6000.0f;
        this.mSession = session;
        this.mDevice = device;
    }

    @Override // id.icapps.savera.devices.SampleProvider
    public ActivityKind normalizeType(int rawType) {
        return ActivityKind.fromCode(rawType);
    }

    @Override // id.icapps.savera.devices.SampleProvider
    public int toRawActivityKind(ActivityKind activityKind) {
        return activityKind.getCode();
    }

    @Override // id.icapps.savera.devices.SampleProvider
    public float normalizeIntensity(int rawIntensity) {
        return rawIntensity / 6000.0f;
    }

    @Override // id.icapps.savera.devices.SampleProvider
    public JYouActivitySample createActivitySample() {
        return new JYouActivitySample();
    }

    @Override // id.icapps.savera.devices.AbstractSampleProvider
    public AbstractDao<JYouActivitySample, ?> getSampleDao() {
        return getSession().getJYouActivitySampleDao();
    }

    @Override // id.icapps.savera.devices.AbstractSampleProvider
    protected Property getRawKindSampleProperty() {
        return JYouActivitySampleDao.Properties.RawKind;
    }

    @Override // id.icapps.savera.devices.AbstractSampleProvider
    protected Property getTimestampSampleProperty() {
        return JYouActivitySampleDao.Properties.Timestamp;
    }

    @Override // id.icapps.savera.devices.AbstractSampleProvider
    protected Property getDeviceIdentifierSampleProperty() {
        return JYouActivitySampleDao.Properties.DeviceId;
    }
}
