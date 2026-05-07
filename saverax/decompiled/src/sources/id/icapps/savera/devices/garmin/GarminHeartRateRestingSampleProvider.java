package id.icapps.savera.devices.garmin;

import de.greenrobot.dao.AbstractDao;
import de.greenrobot.dao.Property;
import id.icapps.savera.devices.AbstractTimeSampleProvider;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.GarminHeartRateRestingSample;
import id.icapps.savera.entities.GarminHeartRateRestingSampleDao;
import id.icapps.savera.impl.GBDevice;

/* loaded from: classes5.dex */
public class GarminHeartRateRestingSampleProvider extends AbstractTimeSampleProvider<GarminHeartRateRestingSample> {
    public GarminHeartRateRestingSampleProvider(GBDevice device, DaoSession session) {
        super(device, session);
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider
    public AbstractDao<GarminHeartRateRestingSample, ?> getSampleDao() {
        return getSession().getGarminHeartRateRestingSampleDao();
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider
    protected Property getTimestampSampleProperty() {
        return GarminHeartRateRestingSampleDao.Properties.Timestamp;
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider
    protected Property getDeviceIdentifierSampleProperty() {
        return GarminHeartRateRestingSampleDao.Properties.DeviceId;
    }

    @Override // id.icapps.savera.devices.TimeSampleProvider
    public GarminHeartRateRestingSample createSample() {
        return new GarminHeartRateRestingSample();
    }
}
