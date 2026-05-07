package id.icapps.savera.devices.xwatch;

import de.greenrobot.dao.AbstractDao;
import de.greenrobot.dao.Property;
import id.icapps.savera.devices.AbstractSampleProvider;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.XWatchActivitySample;
import id.icapps.savera.entities.XWatchActivitySampleDao;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivityKind;

/* loaded from: classes3.dex */
public class XWatchSampleProvider extends AbstractSampleProvider<XWatchActivitySample> {
    public static final int TYPE_ACTIVITY = -1;

    public XWatchSampleProvider(GBDevice device, DaoSession session) {
        super(device, session);
    }

    @Override // id.icapps.savera.devices.SampleProvider
    public ActivityKind normalizeType(int rawType) {
        return ActivityKind.ACTIVITY;
    }

    @Override // id.icapps.savera.devices.SampleProvider
    public int toRawActivityKind(ActivityKind activityKind) {
        return -1;
    }

    @Override // id.icapps.savera.devices.SampleProvider
    public float normalizeIntensity(int rawIntensity) {
        return rawIntensity / 180.0f;
    }

    @Override // id.icapps.savera.devices.SampleProvider
    public XWatchActivitySample createActivitySample() {
        return new XWatchActivitySample();
    }

    @Override // id.icapps.savera.devices.AbstractSampleProvider
    public AbstractDao<XWatchActivitySample, ?> getSampleDao() {
        return getSession().getXWatchActivitySampleDao();
    }

    @Override // id.icapps.savera.devices.AbstractSampleProvider
    protected Property getRawKindSampleProperty() {
        return XWatchActivitySampleDao.Properties.RawKind;
    }

    @Override // id.icapps.savera.devices.AbstractSampleProvider
    protected Property getTimestampSampleProperty() {
        return XWatchActivitySampleDao.Properties.Timestamp;
    }

    @Override // id.icapps.savera.devices.AbstractSampleProvider
    protected Property getDeviceIdentifierSampleProperty() {
        return XWatchActivitySampleDao.Properties.DeviceId;
    }
}
