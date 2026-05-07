package id.icapps.savera.devices.huami;

import de.greenrobot.dao.AbstractDao;
import de.greenrobot.dao.Property;
import id.icapps.savera.devices.AbstractTimeSampleProvider;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.HuamiSleepRespiratoryRateSample;
import id.icapps.savera.entities.HuamiSleepRespiratoryRateSampleDao;
import id.icapps.savera.impl.GBDevice;

/* loaded from: classes4.dex */
public class HuamiSleepRespiratoryRateSampleProvider extends AbstractTimeSampleProvider<HuamiSleepRespiratoryRateSample> {
    public HuamiSleepRespiratoryRateSampleProvider(GBDevice device, DaoSession session) {
        super(device, session);
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider
    public AbstractDao<HuamiSleepRespiratoryRateSample, ?> getSampleDao() {
        return getSession().getHuamiSleepRespiratoryRateSampleDao();
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider
    protected Property getTimestampSampleProperty() {
        return HuamiSleepRespiratoryRateSampleDao.Properties.Timestamp;
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider
    protected Property getDeviceIdentifierSampleProperty() {
        return HuamiSleepRespiratoryRateSampleDao.Properties.DeviceId;
    }

    @Override // id.icapps.savera.devices.TimeSampleProvider
    public HuamiSleepRespiratoryRateSample createSample() {
        return new HuamiSleepRespiratoryRateSample();
    }
}
