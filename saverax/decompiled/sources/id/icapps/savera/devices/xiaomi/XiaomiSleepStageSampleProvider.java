package id.icapps.savera.devices.xiaomi;

import de.greenrobot.dao.AbstractDao;
import de.greenrobot.dao.Property;
import id.icapps.savera.devices.AbstractTimeSampleProvider;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.XiaomiSleepStageSample;
import id.icapps.savera.entities.XiaomiSleepStageSampleDao;
import id.icapps.savera.impl.GBDevice;

/* loaded from: classes11.dex */
public class XiaomiSleepStageSampleProvider extends AbstractTimeSampleProvider<XiaomiSleepStageSample> {
    public XiaomiSleepStageSampleProvider(GBDevice device, DaoSession session) {
        super(device, session);
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider
    public AbstractDao<XiaomiSleepStageSample, ?> getSampleDao() {
        return getSession().getXiaomiSleepStageSampleDao();
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider
    protected Property getTimestampSampleProperty() {
        return XiaomiSleepStageSampleDao.Properties.Timestamp;
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider
    protected Property getDeviceIdentifierSampleProperty() {
        return XiaomiSleepStageSampleDao.Properties.DeviceId;
    }

    @Override // id.icapps.savera.devices.TimeSampleProvider
    public XiaomiSleepStageSample createSample() {
        return new XiaomiSleepStageSample();
    }
}
