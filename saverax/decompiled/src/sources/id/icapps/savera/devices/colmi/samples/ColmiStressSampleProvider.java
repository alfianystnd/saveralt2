package id.icapps.savera.devices.colmi.samples;

import de.greenrobot.dao.AbstractDao;
import de.greenrobot.dao.Property;
import id.icapps.savera.devices.AbstractTimeSampleProvider;
import id.icapps.savera.entities.ColmiStressSample;
import id.icapps.savera.entities.ColmiStressSampleDao;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.impl.GBDevice;

/* loaded from: classes12.dex */
public class ColmiStressSampleProvider extends AbstractTimeSampleProvider<ColmiStressSample> {
    public ColmiStressSampleProvider(GBDevice device, DaoSession session) {
        super(device, session);
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider
    public AbstractDao<ColmiStressSample, ?> getSampleDao() {
        return getSession().getColmiStressSampleDao();
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider
    protected Property getTimestampSampleProperty() {
        return ColmiStressSampleDao.Properties.Timestamp;
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider
    protected Property getDeviceIdentifierSampleProperty() {
        return ColmiStressSampleDao.Properties.DeviceId;
    }

    @Override // id.icapps.savera.devices.TimeSampleProvider
    public ColmiStressSample createSample() {
        return new ColmiStressSample();
    }
}
