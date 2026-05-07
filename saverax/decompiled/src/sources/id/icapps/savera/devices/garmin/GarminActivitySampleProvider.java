package id.icapps.savera.devices.garmin;

import de.greenrobot.dao.AbstractDao;
import de.greenrobot.dao.Property;
import id.icapps.savera.devices.AbstractSampleProvider;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.GarminActivitySample;
import id.icapps.savera.entities.GarminActivitySampleDao;
import id.icapps.savera.entities.GarminEventSample;
import id.icapps.savera.entities.GarminSleepStageSample;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivityKind;
import id.icapps.savera.service.devices.garmin.fit.fieldDefinitions.FieldDefinitionSleepStage;
import id.icapps.savera.util.RangeMap;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes5.dex */
public class GarminActivitySampleProvider extends AbstractSampleProvider<GarminActivitySample> {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) GarminActivitySampleProvider.class);

    public GarminActivitySampleProvider(GBDevice device, DaoSession session) {
        super(device, session);
    }

    @Override // id.icapps.savera.devices.AbstractSampleProvider
    public AbstractDao<GarminActivitySample, ?> getSampleDao() {
        return getSession().getGarminActivitySampleDao();
    }

    @Override // id.icapps.savera.devices.AbstractSampleProvider
    protected Property getRawKindSampleProperty() {
        return GarminActivitySampleDao.Properties.RawKind;
    }

    @Override // id.icapps.savera.devices.AbstractSampleProvider
    protected Property getTimestampSampleProperty() {
        return GarminActivitySampleDao.Properties.Timestamp;
    }

    @Override // id.icapps.savera.devices.AbstractSampleProvider
    protected Property getDeviceIdentifierSampleProperty() {
        return GarminActivitySampleDao.Properties.DeviceId;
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
    public GarminActivitySample createActivitySample() {
        return new GarminActivitySample();
    }

    @Override // id.icapps.savera.devices.AbstractSampleProvider
    protected List<GarminActivitySample> getGBActivitySamples(int timestamp_from, int timestamp_to) {
        LOG.trace("Getting garmin activity samples between {} and {}", Integer.valueOf(timestamp_from), Integer.valueOf(timestamp_to));
        long nanoStart = System.nanoTime();
        List<GarminActivitySample> samples = fillGaps(super.getGBActivitySamples(timestamp_from, timestamp_to), timestamp_from, timestamp_to);
        if (!samples.isEmpty()) {
            convertCumulativeSteps(samples, GarminActivitySampleDao.Properties.Steps);
        }
        overlaySleep(samples, timestamp_from, timestamp_to);
        long nanoEnd = System.nanoTime();
        long executionTime = (nanoEnd - nanoStart) / 1000000;
        LOG.trace("Getting Garmin samples took {}ms", Long.valueOf(executionTime));
        return samples;
    }

    public void overlaySleep(List<GarminActivitySample> samples, int timestamp_from, int timestamp_to) {
        GarminSleepStageSample nextStage;
        RangeMap<Long, ActivityKind> stagesMap = new RangeMap<>(RangeMap.Mode.UPPER_BOUND);
        GarminEventSampleProvider eventSampleProvider = new GarminEventSampleProvider(getDevice(), getSession());
        List<GarminEventSample> sleepEventSamples = eventSampleProvider.getSleepEvents(timestamp_from * 1000, timestamp_to * 1000);
        if (!sleepEventSamples.isEmpty()) {
            LOG.debug("Found {} sleep event samples between {} and {}", Integer.valueOf(sleepEventSamples.size()), Integer.valueOf(timestamp_from), Integer.valueOf(timestamp_to));
            for (GarminEventSample event : sleepEventSamples) {
                switch (event.getEventType().intValue()) {
                    case 0:
                        stagesMap.put(Long.valueOf(event.getTimestamp()), ActivityKind.UNKNOWN);
                        break;
                    case 1:
                        if (event.getData() != null && event.getData().longValue() == -1) {
                            stagesMap.put(Long.valueOf(event.getTimestamp()), ActivityKind.LIGHT_SLEEP);
                            break;
                        }
                        break;
                }
            }
        }
        GarminSleepStageSampleProvider sleepStagesSampleProvider = new GarminSleepStageSampleProvider(getDevice(), getSession());
        GarminEventSample nextSleepStageAfterRange = eventSampleProvider.getNextSleepEventAfter(timestamp_to * 1000);
        if (nextSleepStageAfterRange != null && nextSleepStageAfterRange.getEventType().intValue() == 1 && (nextStage = sleepStagesSampleProvider.getNextSampleAfter(timestamp_to * 1000)) != null) {
            stagesMap.put(Long.valueOf(nextStage.getTimestamp()), toActivityKind(nextStage));
        }
        List<GarminSleepStageSample> stageSamples = sleepStagesSampleProvider.getAllSamples(timestamp_from * 1000, timestamp_to * 1000);
        if (!stageSamples.isEmpty()) {
            LOG.debug("Found {} sleep stage samples between {} and {}", Integer.valueOf(stageSamples.size()), Integer.valueOf(timestamp_from), Integer.valueOf(timestamp_to));
            for (GarminSleepStageSample stageSample : stageSamples) {
                stagesMap.put(Long.valueOf(stageSample.getTimestamp()), toActivityKind(stageSample));
            }
        }
        if (!stagesMap.isEmpty()) {
            for (GarminActivitySample sample : samples) {
                long ts = sample.getTimestamp() * 1000;
                ActivityKind sleepType = stagesMap.get(Long.valueOf(ts));
                if (sleepType != null && !sleepType.equals(ActivityKind.UNKNOWN)) {
                    sample.setRawKind(sleepType.getCode());
                    sample.setRawIntensity(-1);
                }
            }
        }
    }

    private ActivityKind toActivityKind(GarminSleepStageSample stageSample) {
        FieldDefinitionSleepStage.SleepStage sleepStage = FieldDefinitionSleepStage.SleepStage.fromId(stageSample.getStage());
        if (sleepStage == null) {
            LOG.error("Unknown sleep stage for {}", Integer.valueOf(stageSample.getStage()));
            return ActivityKind.UNKNOWN;
        }
        switch (sleepStage) {
            case AWAKE:
                return ActivityKind.AWAKE_SLEEP;
            case LIGHT:
                return ActivityKind.LIGHT_SLEEP;
            case DEEP:
                return ActivityKind.DEEP_SLEEP;
            case REM:
                return ActivityKind.REM_SLEEP;
            default:
                return ActivityKind.UNKNOWN;
        }
    }
}
