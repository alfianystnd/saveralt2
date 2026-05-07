package id.icapps.savera.devices.colmi.samples;

import de.greenrobot.dao.AbstractDao;
import de.greenrobot.dao.Property;
import id.icapps.savera.devices.AbstractTimeSampleProvider;
import id.icapps.savera.entities.ColmiSleepSessionSample;
import id.icapps.savera.entities.ColmiSleepSessionSampleDao;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.impl.GBDevice;

/* loaded from: classes12.dex */
public class ColmiSleepSessionSampleProvider extends AbstractTimeSampleProvider<ColmiSleepSessionSample> {
    public ColmiSleepSessionSampleProvider(GBDevice device, DaoSession session) {
        super(device, session);
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider
    public AbstractDao<ColmiSleepSessionSample, ?> getSampleDao() {
        return getSession().getColmiSleepSessionSampleDao();
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider
    protected Property getTimestampSampleProperty() {
        return ColmiSleepSessionSampleDao.Properties.Timestamp;
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider
    protected Property getDeviceIdentifierSampleProperty() {
        return ColmiSleepSessionSampleDao.Properties.DeviceId;
    }

    @Override // id.icapps.savera.devices.TimeSampleProvider
    public ColmiSleepSessionSample createSample() {
        return new ColmiSleepSessionSample();
    }
}
