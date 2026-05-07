package id.icapps.savera.devices.garmin;

import de.greenrobot.dao.AbstractDao;
import de.greenrobot.dao.Property;
import id.icapps.savera.devices.AbstractTimeSampleProvider;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.GarminRespiratoryRateSample;
import id.icapps.savera.entities.GarminRespiratoryRateSampleDao;
import id.icapps.savera.impl.GBDevice;

/* loaded from: classes5.dex */
public class GarminRespiratoryRateSampleProvider extends AbstractTimeSampleProvider<GarminRespiratoryRateSample> {
    public GarminRespiratoryRateSampleProvider(GBDevice device, DaoSession session) {
        super(device, session);
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider
    public AbstractDao<GarminRespiratoryRateSample, ?> getSampleDao() {
        return getSession().getGarminRespiratoryRateSampleDao();
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider
    protected Property getTimestampSampleProperty() {
        return GarminRespiratoryRateSampleDao.Properties.Timestamp;
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider
    protected Property getDeviceIdentifierSampleProperty() {
        return GarminRespiratoryRateSampleDao.Properties.DeviceId;
    }

    @Override // id.icapps.savera.devices.TimeSampleProvider
    public GarminRespiratoryRateSample createSample() {
        return new GarminRespiratoryRateSample();
    }
}
