package id.icapps.savera.devices.huami;

import de.greenrobot.dao.AbstractDao;
import de.greenrobot.dao.Property;
import id.icapps.savera.devices.AbstractTimeSampleProvider;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.HuamiHeartRateMaxSample;
import id.icapps.savera.entities.HuamiHeartRateMaxSampleDao;
import id.icapps.savera.impl.GBDevice;

/* loaded from: classes4.dex */
public class HuamiHeartRateMaxSampleProvider extends AbstractTimeSampleProvider<HuamiHeartRateMaxSample> {
    public HuamiHeartRateMaxSampleProvider(GBDevice device, DaoSession session) {
        super(device, session);
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider
    public AbstractDao<HuamiHeartRateMaxSample, ?> getSampleDao() {
        return getSession().getHuamiHeartRateMaxSampleDao();
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider
    protected Property getTimestampSampleProperty() {
        return HuamiHeartRateMaxSampleDao.Properties.Timestamp;
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider
    protected Property getDeviceIdentifierSampleProperty() {
        return HuamiHeartRateMaxSampleDao.Properties.DeviceId;
    }

    @Override // id.icapps.savera.devices.TimeSampleProvider
    public HuamiHeartRateMaxSample createSample() {
        return new HuamiHeartRateMaxSample();
    }
}
