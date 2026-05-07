package id.icapps.savera.devices.xiaomi;

import de.greenrobot.dao.AbstractDao;
import de.greenrobot.dao.Property;
import id.icapps.savera.devices.AbstractSampleProvider;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.XiaomiActivitySample;
import id.icapps.savera.entities.XiaomiActivitySampleDao;
import id.icapps.savera.entities.XiaomiSleepStageSample;
import id.icapps.savera.entities.XiaomiSleepTimeSample;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivityKind;
import id.icapps.savera.util.RangeMap;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes11.dex */
public class XiaomiSampleProvider extends AbstractSampleProvider<XiaomiActivitySample> {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) XiaomiSampleProvider.class);

    public XiaomiSampleProvider(GBDevice device, DaoSession session) {
        super(device, session);
    }

    @Override // id.icapps.savera.devices.AbstractSampleProvider
    public AbstractDao<XiaomiActivitySample, ?> getSampleDao() {
        return getSession().getXiaomiActivitySampleDao();
    }

    @Override // id.icapps.savera.devices.AbstractSampleProvider
    protected Property getRawKindSampleProperty() {
        return XiaomiActivitySampleDao.Properties.RawKind;
    }

    @Override // id.icapps.savera.devices.AbstractSampleProvider
    protected Property getTimestampSampleProperty() {
        return XiaomiActivitySampleDao.Properties.Timestamp;
    }

    @Override // id.icapps.savera.devices.AbstractSampleProvider
    protected Property getDeviceIdentifierSampleProperty() {
        return XiaomiActivitySampleDao.Properties.DeviceId;
    }

    @Override // id.icapps.savera.devices.SampleProvider
    public ActivityKind normalizeType(int rawType) {
        return ActivityKind.fromCode(rawType);
    }

    @Override // id.icapps.savera.devices.SampleProvider
    public int toRawActivityKind(ActivityKind activityKind) {
        return activityKind.getCode();
    }

    @Override // id.icapps.savera.devices.SampleProvider
    public float normalizeIntensity(int rawIntensity) {
        return rawIntensity / 100.0f;
    }

    @Override // id.icapps.savera.devices.SampleProvider
    public XiaomiActivitySample createActivitySample() {
        return new XiaomiActivitySample();
    }

    @Override // id.icapps.savera.devices.AbstractSampleProvider
    protected List<XiaomiActivitySample> getGBActivitySamples(int timestamp_from, int timestamp_to) {
        List<XiaomiActivitySample> samples = super.getGBActivitySamples(timestamp_from, timestamp_to);
        overlaySleep(samples, timestamp_from, timestamp_to);
        return samples;
    }

    private static ActivityKind getActivityKindForSample(XiaomiSleepStageSample sample) {
        switch (sample.getStage().intValue()) {
            case 2:
                return ActivityKind.DEEP_SLEEP;
            case 3:
                return ActivityKind.LIGHT_SLEEP;
            case 4:
                return ActivityKind.REM_SLEEP;
            default:
                return ActivityKind.UNKNOWN;
        }
    }

    public void overlaySleep(List<XiaomiActivitySample> samples, int timestamp_from, int timestamp_to) {
        RangeMap<Long, ActivityKind> stagesMap = new RangeMap<>(RangeMap.Mode.LOWER_BOUND);
        XiaomiSleepTimeSampleProvider sleepTimeSampleProvider = new XiaomiSleepTimeSampleProvider(getDevice(), getSession());
        XiaomiSleepStageSampleProvider sleepStagesSampleProvider = new XiaomiSleepStageSampleProvider(getDevice(), getSession());
        List<XiaomiSleepTimeSample> sleepTimesWithinRange = sleepTimeSampleProvider.getAllSamples(timestamp_from * 1000, timestamp_to * 1000);
        LOG.trace("Found {} sleep samples between {} and {}", Integer.valueOf(sleepTimesWithinRange.size()), Integer.valueOf(timestamp_from), Integer.valueOf(timestamp_to));
        for (XiaomiSleepTimeSample sleepTimeSample : sleepTimesWithinRange) {
            stagesMap.put(sleepTimeSample.getWakeupTime(), ActivityKind.UNKNOWN);
            stagesMap.put(Long.valueOf(sleepTimeSample.getTimestamp()), ActivityKind.LIGHT_SLEEP);
        }
        XiaomiSleepStageSample lastSleepStageBeforeRange = sleepStagesSampleProvider.getLastSampleBefore(timestamp_from * 1000);
        if (lastSleepStageBeforeRange != null) {
            LOG.debug("Last sleep stage before range: ts={}, stage={}", Long.valueOf(lastSleepStageBeforeRange.getTimestamp()), lastSleepStageBeforeRange.getStage());
            stagesMap.put(Long.valueOf(lastSleepStageBeforeRange.getTimestamp()), getActivityKindForSample(lastSleepStageBeforeRange));
        }
        List<XiaomiSleepStageSample> sleepStagesInRange = sleepStagesSampleProvider.getAllSamples(timestamp_from * 1000, timestamp_to * 1000);
        if (!sleepStagesInRange.isEmpty()) {
            LOG.debug("Found {} sleep stage samples between {} and {}", Integer.valueOf(sleepStagesInRange.size()), Integer.valueOf(timestamp_from), Integer.valueOf(timestamp_to));
            for (XiaomiSleepStageSample stageSample : sleepStagesInRange) {
                stagesMap.put(Long.valueOf(stageSample.getTimestamp()), getActivityKindForSample(stageSample));
            }
        }
        XiaomiSleepTimeSample lastSleepTimesBeforeRange = sleepTimeSampleProvider.getLastSampleBefore(timestamp_from * 1000);
        if (lastSleepTimesBeforeRange != null) {
            LOG.debug("Last sleep time before range: ts={}, stage={}", Long.valueOf(lastSleepTimesBeforeRange.getTimestamp()), lastSleepTimesBeforeRange);
            stagesMap.put(lastSleepTimesBeforeRange.getWakeupTime(), ActivityKind.UNKNOWN);
            stagesMap.put(Long.valueOf(lastSleepTimesBeforeRange.getTimestamp()), ActivityKind.LIGHT_SLEEP);
        }
        List<XiaomiSleepTimeSample> sleepTimesInRange = sleepTimeSampleProvider.getAllSamples(timestamp_from * 1000, timestamp_to * 1000);
        if (!sleepTimesInRange.isEmpty()) {
            LOG.debug("Found {} sleep samples between {} and {}", Integer.valueOf(sleepTimesInRange.size()), Integer.valueOf(timestamp_from), Integer.valueOf(timestamp_to));
            for (XiaomiSleepTimeSample stageSample2 : sleepTimesInRange) {
                if (sleepStagesInRange.isEmpty()) {
                    stagesMap.put(Long.valueOf(stageSample2.getTimestamp()), ActivityKind.LIGHT_SLEEP);
                }
                stagesMap.put(stageSample2.getWakeupTime(), ActivityKind.UNKNOWN);
            }
        }
        if (!stagesMap.isEmpty()) {
            LOG.debug("Found {} sleep stage samples between {} and {}", Integer.valueOf(stagesMap.size()), Integer.valueOf(timestamp_from), Integer.valueOf(timestamp_to));
            for (XiaomiActivitySample sample : samples) {
                long ts = sample.getTimestamp() * 1000;
                ActivityKind sleepType = stagesMap.get(Long.valueOf(ts));
                if (sleepType != null && !sleepType.equals(ActivityKind.UNKNOWN)) {
                    sample.setRawKind(sleepType.getCode());
                    sample.setRawIntensity(-1);
                }
            }
        }
    }
}
