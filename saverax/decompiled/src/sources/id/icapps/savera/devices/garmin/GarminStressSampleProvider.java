package id.icapps.savera.devices.garmin;

import de.greenrobot.dao.AbstractDao;
import de.greenrobot.dao.Property;
import id.icapps.savera.devices.AbstractTimeSampleProvider;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.GarminStressSample;
import id.icapps.savera.entities.GarminStressSampleDao;
import id.icapps.savera.impl.GBDevice;

/* loaded from: classes5.dex */
public class GarminStressSampleProvider extends AbstractTimeSampleProvider<GarminStressSample> {
    public GarminStressSampleProvider(GBDevice device, DaoSession session) {
        super(device, session);
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider
    public AbstractDao<GarminStressSample, ?> getSampleDao() {
        return getSession().getGarminStressSampleDao();
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider
    protected Property getTimestampSampleProperty() {
        return GarminStressSampleDao.Properties.Timestamp;
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider
    protected Property getDeviceIdentifierSampleProperty() {
        return GarminStressSampleDao.Properties.DeviceId;
    }

    @Override // id.icapps.savera.devices.TimeSampleProvider
    public GarminStressSample createSample() {
        return new GarminStressSample();
    }
}
