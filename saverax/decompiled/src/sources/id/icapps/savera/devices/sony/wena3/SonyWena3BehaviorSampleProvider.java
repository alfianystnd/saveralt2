package id.icapps.savera.devices.sony.wena3;

import de.greenrobot.dao.AbstractDao;
import de.greenrobot.dao.Property;
import id.icapps.savera.devices.AbstractTimeSampleProvider;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.Wena3BehaviorSample;
import id.icapps.savera.entities.Wena3BehaviorSampleDao;
import id.icapps.savera.impl.GBDevice;

/* loaded from: classes6.dex */
public class SonyWena3BehaviorSampleProvider extends AbstractTimeSampleProvider<Wena3BehaviorSample> {
    public SonyWena3BehaviorSampleProvider(GBDevice device, DaoSession session) {
        super(device, session);
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider
    public AbstractDao<Wena3BehaviorSample, ?> getSampleDao() {
        return getSession().getWena3BehaviorSampleDao();
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider
    protected Property getTimestampSampleProperty() {
        return Wena3BehaviorSampleDao.Properties.Timestamp;
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider
    protected Property getDeviceIdentifierSampleProperty() {
        return Wena3BehaviorSampleDao.Properties.DeviceId;
    }

    @Override // id.icapps.savera.devices.TimeSampleProvider
    public Wena3BehaviorSample createSample() {
        return new Wena3BehaviorSample();
    }
}
