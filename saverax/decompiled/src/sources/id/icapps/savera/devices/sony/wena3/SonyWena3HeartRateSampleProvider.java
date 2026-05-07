package id.icapps.savera.devices.sony.wena3;

import de.greenrobot.dao.AbstractDao;
import de.greenrobot.dao.Property;
import id.icapps.savera.devices.AbstractTimeSampleProvider;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.Wena3HeartRateSample;
import id.icapps.savera.entities.Wena3HeartRateSampleDao;
import id.icapps.savera.impl.GBDevice;

/* loaded from: classes6.dex */
public class SonyWena3HeartRateSampleProvider extends AbstractTimeSampleProvider<Wena3HeartRateSample> {
    public SonyWena3HeartRateSampleProvider(GBDevice device, DaoSession session) {
        super(device, session);
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider
    public AbstractDao<Wena3HeartRateSample, ?> getSampleDao() {
        return getSession().getWena3HeartRateSampleDao();
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider
    protected Property getTimestampSampleProperty() {
        return Wena3HeartRateSampleDao.Properties.Timestamp;
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider
    protected Property getDeviceIdentifierSampleProperty() {
        return Wena3HeartRateSampleDao.Properties.DeviceId;
    }

    @Override // id.icapps.savera.devices.TimeSampleProvider
    public Wena3HeartRateSample createSample() {
        return new Wena3HeartRateSample();
    }
}
