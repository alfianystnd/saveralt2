package id.icapps.savera.devices.cmfwatchpro.samples;

import de.greenrobot.dao.AbstractDao;
import de.greenrobot.dao.Property;
import id.icapps.savera.devices.AbstractTimeSampleProvider;
import id.icapps.savera.entities.CmfStressSample;
import id.icapps.savera.entities.CmfStressSampleDao;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.impl.GBDevice;

/* loaded from: classes5.dex */
public class CmfStressSampleProvider extends AbstractTimeSampleProvider<CmfStressSample> {
    public CmfStressSampleProvider(GBDevice device, DaoSession session) {
        super(device, session);
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider
    public AbstractDao<CmfStressSample, ?> getSampleDao() {
        return getSession().getCmfStressSampleDao();
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider
    protected Property getTimestampSampleProperty() {
        return CmfStressSampleDao.Properties.Timestamp;
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider
    protected Property getDeviceIdentifierSampleProperty() {
        return CmfStressSampleDao.Properties.DeviceId;
    }

    @Override // id.icapps.savera.devices.TimeSampleProvider
    public CmfStressSample createSample() {
        return new CmfStressSample();
    }
}
