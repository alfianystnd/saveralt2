package id.icapps.savera.devices.sony.wena3;

import de.greenrobot.dao.AbstractDao;
import de.greenrobot.dao.Property;
import id.icapps.savera.devices.AbstractTimeSampleProvider;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.Wena3StressSample;
import id.icapps.savera.entities.Wena3StressSampleDao;
import id.icapps.savera.impl.GBDevice;
import java.util.List;

/* loaded from: classes6.dex */
public class SonyWena3StressSampleProvider extends AbstractTimeSampleProvider<Wena3StressSample> {
    public SonyWena3StressSampleProvider(GBDevice device, DaoSession session) {
        super(device, session);
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider
    public AbstractDao<Wena3StressSample, ?> getSampleDao() {
        return getSession().getWena3StressSampleDao();
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider
    protected Property getTimestampSampleProperty() {
        return Wena3StressSampleDao.Properties.Timestamp;
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider
    protected Property getDeviceIdentifierSampleProperty() {
        return Wena3StressSampleDao.Properties.DeviceId;
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider, id.icapps.savera.devices.TimeSampleProvider
    public List<Wena3StressSample> getAllSamples(long timestampFrom, long timestampTo) {
        List<Wena3StressSample> samples = super.getAllSamples(timestampFrom, timestampTo);
        for (Wena3StressSample sample : samples) {
            if (sample.getStress() < -100 || sample.getStress() > 100) {
                sample.setStress(-1);
            } else {
                sample.setStress(Math.round((sample.getStress() + 100.0f) / 2.0f));
            }
        }
        return samples;
    }

    @Override // id.icapps.savera.devices.TimeSampleProvider
    public Wena3StressSample createSample() {
        return new Wena3StressSample();
    }
}
