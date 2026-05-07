package id.icapps.savera.devices.banglejs;

import de.greenrobot.dao.AbstractDao;
import de.greenrobot.dao.Property;
import id.icapps.savera.devices.AbstractSampleProvider;
import id.icapps.savera.entities.BangleJSActivitySample;
import id.icapps.savera.entities.BangleJSActivitySampleDao;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivityKind;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes6.dex */
public class BangleJSSampleProvider extends AbstractSampleProvider<BangleJSActivitySample> {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) BangleJSSampleProvider.class);
    public static final int TYPE_ACTIVITY = 0;

    public BangleJSSampleProvider(GBDevice device, DaoSession session) {
        super(device, session);
    }

    @Override // id.icapps.savera.devices.AbstractSampleProvider
    public AbstractDao<BangleJSActivitySample, ?> getSampleDao() {
        return getSession().getBangleJSActivitySampleDao();
    }

    @Override // id.icapps.savera.devices.AbstractSampleProvider
    protected Property getRawKindSampleProperty() {
        return BangleJSActivitySampleDao.Properties.RawKind;
    }

    @Override // id.icapps.savera.devices.AbstractSampleProvider
    protected Property getTimestampSampleProperty() {
        return BangleJSActivitySampleDao.Properties.Timestamp;
    }

    @Override // id.icapps.savera.devices.AbstractSampleProvider
    protected Property getDeviceIdentifierSampleProperty() {
        return BangleJSActivitySampleDao.Properties.DeviceId;
    }

    @Override // id.icapps.savera.devices.SampleProvider
    public ActivityKind normalizeType(int rawType) {
        switch (rawType) {
            case 0:
                return ActivityKind.ACTIVITY;
            default:
                return ActivityKind.UNKNOWN;
        }
    }

    @Override // id.icapps.savera.devices.SampleProvider
    public int toRawActivityKind(ActivityKind activityKind) {
        return 0;
    }

    @Override // id.icapps.savera.devices.SampleProvider
    public float normalizeIntensity(int rawIntensity) {
        return rawIntensity / 2048.0f;
    }

    @Override // id.icapps.savera.devices.SampleProvider
    public BangleJSActivitySample createActivitySample() {
        return new BangleJSActivitySample();
    }

    public void upsertSample(BangleJSActivitySample sample) {
        List<BangleJSActivitySample> nearSamples = getGBActivitySamples(sample.getTimestamp() - 120, sample.getTimestamp() + 120);
        if (nearSamples.isEmpty()) {
            LOG.debug("No duplicate found at {}, inserting", Integer.valueOf(sample.getTimestamp()));
            addGBActivitySample(sample);
            return;
        }
        BangleJSActivitySample nearestSample = nearSamples.get(0);
        for (BangleJSActivitySample s : nearSamples) {
            int curDist = Math.abs(nearestSample.getTimestamp() - s.getTimestamp());
            int newDist = Math.abs(sample.getTimestamp() - s.getTimestamp());
            if (newDist < curDist) {
                nearestSample = s;
            }
        }
        LOG.debug("Found {} duplicates for {}, updating nearest sample at {}", Integer.valueOf(nearSamples.size()), Integer.valueOf(sample.getTimestamp()), Integer.valueOf(nearestSample.getTimestamp()));
        if (sample.getHeartRate() != 0) {
            nearestSample.setHeartRate(sample.getHeartRate());
        }
        if (sample.getSteps() != 0) {
            nearestSample.setSteps(sample.getSteps());
        }
        if (sample.getRawIntensity() != 0) {
            nearestSample.setRawIntensity(sample.getRawIntensity());
        }
        addGBActivitySample(nearestSample);
    }
}
