package id.icapps.savera.devices.huami;

import de.greenrobot.dao.AbstractDao;
import de.greenrobot.dao.Property;
import id.icapps.savera.devices.AbstractTimeSampleProvider;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.HuamiHeartRateManualSample;
import id.icapps.savera.entities.HuamiHeartRateManualSampleDao;
import id.icapps.savera.impl.GBDevice;

/* loaded from: classes4.dex */
public class HuamiHeartRateManualSampleProvider extends AbstractTimeSampleProvider<HuamiHeartRateManualSample> {
    public HuamiHeartRateManualSampleProvider(GBDevice device, DaoSession session) {
        super(device, session);
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider
    public AbstractDao<HuamiHeartRateManualSample, ?> getSampleDao() {
        return getSession().getHuamiHeartRateManualSampleDao();
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider
    protected Property getTimestampSampleProperty() {
        return HuamiHeartRateManualSampleDao.Properties.Timestamp;
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider
    protected Property getDeviceIdentifierSampleProperty() {
        return HuamiHeartRateManualSampleDao.Properties.DeviceId;
    }

    @Override // id.icapps.savera.devices.TimeSampleProvider
    public HuamiHeartRateManualSample createSample() {
        return new HuamiHeartRateManualSample();
    }
}
