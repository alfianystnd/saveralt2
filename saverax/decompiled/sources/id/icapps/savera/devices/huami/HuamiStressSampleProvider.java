package id.icapps.savera.devices.huami;

import de.greenrobot.dao.AbstractDao;
import de.greenrobot.dao.Property;
import id.icapps.savera.devices.AbstractTimeSampleProvider;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.HuamiStressSample;
import id.icapps.savera.entities.HuamiStressSampleDao;
import id.icapps.savera.impl.GBDevice;

/* loaded from: classes4.dex */
public class HuamiStressSampleProvider extends AbstractTimeSampleProvider<HuamiStressSample> {
    public HuamiStressSampleProvider(GBDevice device, DaoSession session) {
        super(device, session);
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider
    public AbstractDao<HuamiStressSample, ?> getSampleDao() {
        return getSession().getHuamiStressSampleDao();
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider
    protected Property getTimestampSampleProperty() {
        return HuamiStressSampleDao.Properties.Timestamp;
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider
    protected Property getDeviceIdentifierSampleProperty() {
        return HuamiStressSampleDao.Properties.DeviceId;
    }

    @Override // id.icapps.savera.devices.TimeSampleProvider
    public HuamiStressSample createSample() {
        return new HuamiStressSample();
    }
}
