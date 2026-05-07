package id.icapps.savera.devices.xiaomi;

import de.greenrobot.dao.AbstractDao;
import de.greenrobot.dao.Property;
import id.icapps.savera.devices.AbstractTimeSampleProvider;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.XiaomiSleepTimeSample;
import id.icapps.savera.entities.XiaomiSleepTimeSampleDao;
import id.icapps.savera.impl.GBDevice;

/* loaded from: classes11.dex */
public class XiaomiSleepTimeSampleProvider extends AbstractTimeSampleProvider<XiaomiSleepTimeSample> {
    public XiaomiSleepTimeSampleProvider(GBDevice device, DaoSession session) {
        super(device, session);
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider
    public AbstractDao<XiaomiSleepTimeSample, ?> getSampleDao() {
        return getSession().getXiaomiSleepTimeSampleDao();
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider
    protected Property getTimestampSampleProperty() {
        return XiaomiSleepTimeSampleDao.Properties.Timestamp;
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider
    protected Property getDeviceIdentifierSampleProperty() {
        return XiaomiSleepTimeSampleDao.Properties.DeviceId;
    }

    @Override // id.icapps.savera.devices.TimeSampleProvider
    public XiaomiSleepTimeSample createSample() {
        return new XiaomiSleepTimeSample();
    }
}
