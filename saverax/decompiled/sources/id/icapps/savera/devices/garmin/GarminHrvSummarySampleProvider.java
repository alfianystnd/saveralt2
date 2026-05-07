package id.icapps.savera.devices.garmin;

import de.greenrobot.dao.AbstractDao;
import de.greenrobot.dao.Property;
import id.icapps.savera.devices.AbstractTimeSampleProvider;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.GarminHrvSummarySample;
import id.icapps.savera.entities.GarminHrvSummarySampleDao;
import id.icapps.savera.impl.GBDevice;

/* loaded from: classes5.dex */
public class GarminHrvSummarySampleProvider extends AbstractTimeSampleProvider<GarminHrvSummarySample> {
    public GarminHrvSummarySampleProvider(GBDevice device, DaoSession session) {
        super(device, session);
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider
    public AbstractDao<GarminHrvSummarySample, ?> getSampleDao() {
        return getSession().getGarminHrvSummarySampleDao();
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider
    protected Property getTimestampSampleProperty() {
        return GarminHrvSummarySampleDao.Properties.Timestamp;
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider
    protected Property getDeviceIdentifierSampleProperty() {
        return GarminHrvSummarySampleDao.Properties.DeviceId;
    }

    @Override // id.icapps.savera.devices.TimeSampleProvider
    public GarminHrvSummarySample createSample() {
        return new GarminHrvSummarySample();
    }
}
