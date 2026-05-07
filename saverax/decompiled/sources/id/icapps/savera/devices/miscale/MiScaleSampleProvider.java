package id.icapps.savera.devices.miscale;

import de.greenrobot.dao.AbstractDao;
import de.greenrobot.dao.Property;
import id.icapps.savera.devices.AbstractTimeSampleProvider;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.MiScaleWeightSample;
import id.icapps.savera.entities.MiScaleWeightSampleDao;
import id.icapps.savera.impl.GBDevice;

/* loaded from: classes8.dex */
public class MiScaleSampleProvider extends AbstractTimeSampleProvider<MiScaleWeightSample> {
    public MiScaleSampleProvider(GBDevice device, DaoSession session) {
        super(device, session);
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider
    public AbstractDao<MiScaleWeightSample, ?> getSampleDao() {
        return getSession().getMiScaleWeightSampleDao();
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider
    protected Property getTimestampSampleProperty() {
        return MiScaleWeightSampleDao.Properties.Timestamp;
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider
    protected Property getDeviceIdentifierSampleProperty() {
        return MiScaleWeightSampleDao.Properties.DeviceId;
    }

    @Override // id.icapps.savera.devices.TimeSampleProvider
    public MiScaleWeightSample createSample() {
        return new MiScaleWeightSample();
    }
}
