package id.icapps.savera.devices.xiaomi;

import de.greenrobot.dao.AbstractDao;
import de.greenrobot.dao.Property;
import id.icapps.savera.devices.AbstractTimeSampleProvider;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.XiaomiDailySummarySample;
import id.icapps.savera.entities.XiaomiDailySummarySampleDao;
import id.icapps.savera.impl.GBDevice;

/* loaded from: classes11.dex */
public class XiaomiDailySummarySampleProvider extends AbstractTimeSampleProvider<XiaomiDailySummarySample> {
    public XiaomiDailySummarySampleProvider(GBDevice device, DaoSession session) {
        super(device, session);
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider
    public AbstractDao<XiaomiDailySummarySample, ?> getSampleDao() {
        return getSession().getXiaomiDailySummarySampleDao();
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider
    protected Property getTimestampSampleProperty() {
        return XiaomiDailySummarySampleDao.Properties.Timestamp;
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider
    protected Property getDeviceIdentifierSampleProperty() {
        return XiaomiDailySummarySampleDao.Properties.DeviceId;
    }

    @Override // id.icapps.savera.devices.TimeSampleProvider
    public XiaomiDailySummarySample createSample() {
        return new XiaomiDailySummarySample();
    }
}
