package id.icapps.savera.devices.garmin;

import de.greenrobot.dao.AbstractDao;
import de.greenrobot.dao.Property;
import id.icapps.savera.devices.AbstractTimeSampleProvider;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.GarminSleepStageSample;
import id.icapps.savera.entities.GarminSleepStageSampleDao;
import id.icapps.savera.impl.GBDevice;

/* loaded from: classes5.dex */
public class GarminSleepStageSampleProvider extends AbstractTimeSampleProvider<GarminSleepStageSample> {
    public GarminSleepStageSampleProvider(GBDevice device, DaoSession session) {
        super(device, session);
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider
    public AbstractDao<GarminSleepStageSample, ?> getSampleDao() {
        return getSession().getGarminSleepStageSampleDao();
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider
    protected Property getTimestampSampleProperty() {
        return GarminSleepStageSampleDao.Properties.Timestamp;
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider
    protected Property getDeviceIdentifierSampleProperty() {
        return GarminSleepStageSampleDao.Properties.DeviceId;
    }

    @Override // id.icapps.savera.devices.TimeSampleProvider
    public GarminSleepStageSample createSample() {
        return new GarminSleepStageSample();
    }
}
