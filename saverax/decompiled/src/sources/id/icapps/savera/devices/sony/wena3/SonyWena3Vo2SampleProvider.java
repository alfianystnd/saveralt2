package id.icapps.savera.devices.sony.wena3;

import de.greenrobot.dao.AbstractDao;
import de.greenrobot.dao.Property;
import id.icapps.savera.devices.AbstractTimeSampleProvider;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.Wena3Vo2Sample;
import id.icapps.savera.entities.Wena3Vo2SampleDao;
import id.icapps.savera.impl.GBDevice;

/* loaded from: classes6.dex */
public class SonyWena3Vo2SampleProvider extends AbstractTimeSampleProvider<Wena3Vo2Sample> {
    public SonyWena3Vo2SampleProvider(GBDevice device, DaoSession session) {
        super(device, session);
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider
    public AbstractDao<Wena3Vo2Sample, ?> getSampleDao() {
        return getSession().getWena3Vo2SampleDao();
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider
    protected Property getTimestampSampleProperty() {
        return Wena3Vo2SampleDao.Properties.Timestamp;
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider
    protected Property getDeviceIdentifierSampleProperty() {
        return Wena3Vo2SampleDao.Properties.DeviceId;
    }

    @Override // id.icapps.savera.devices.TimeSampleProvider
    public Wena3Vo2Sample createSample() {
        return new Wena3Vo2Sample();
    }
}
