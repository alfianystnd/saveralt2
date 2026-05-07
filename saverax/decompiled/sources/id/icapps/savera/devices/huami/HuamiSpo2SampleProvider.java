package id.icapps.savera.devices.huami;

import de.greenrobot.dao.AbstractDao;
import de.greenrobot.dao.Property;
import id.icapps.savera.devices.AbstractTimeSampleProvider;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.HuamiSpo2Sample;
import id.icapps.savera.entities.HuamiSpo2SampleDao;
import id.icapps.savera.impl.GBDevice;

/* loaded from: classes4.dex */
public class HuamiSpo2SampleProvider extends AbstractTimeSampleProvider<HuamiSpo2Sample> {
    public HuamiSpo2SampleProvider(GBDevice device, DaoSession session) {
        super(device, session);
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider
    public AbstractDao<HuamiSpo2Sample, ?> getSampleDao() {
        return getSession().getHuamiSpo2SampleDao();
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider
    protected Property getTimestampSampleProperty() {
        return HuamiSpo2SampleDao.Properties.Timestamp;
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider
    protected Property getDeviceIdentifierSampleProperty() {
        return HuamiSpo2SampleDao.Properties.DeviceId;
    }

    @Override // id.icapps.savera.devices.TimeSampleProvider
    public HuamiSpo2Sample createSample() {
        return new HuamiSpo2Sample();
    }
}
