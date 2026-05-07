package id.icapps.savera.devices.colmi.samples;

import de.greenrobot.dao.AbstractDao;
import de.greenrobot.dao.Property;
import id.icapps.savera.devices.AbstractSampleProvider;
import id.icapps.savera.entities.ColmiActivitySample;
import id.icapps.savera.entities.ColmiActivitySampleDao;
import id.icapps.savera.entities.ColmiHeartRateSample;
import id.icapps.savera.entities.ColmiSleepStageSample;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivityKind;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes12.dex */
public class ColmiActivitySampleProvider extends AbstractSampleProvider<ColmiActivitySample> {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) ColmiActivitySampleProvider.class);

    public ColmiActivitySampleProvider(GBDevice device, DaoSession session) {
        super(device, session);
    }

    @Override // id.icapps.savera.devices.AbstractSampleProvider
    public AbstractDao<ColmiActivitySample, ?> getSampleDao() {
        return getSession().getColmiActivitySampleDao();
    }

    @Override // id.icapps.savera.devices.AbstractSampleProvider
    protected Property getRawKindSampleProperty() {
        return null;
    }

    @Override // id.icapps.savera.devices.AbstractSampleProvider
    protected Property getTimestampSampleProperty() {
        return ColmiActivitySampleDao.Properties.Timestamp;
    }

    @Override // id.icapps.savera.devices.AbstractSampleProvider
    protected Property getDeviceIdentifierSampleProperty() {
        return ColmiActivitySampleDao.Properties.DeviceId;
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
        return Math.min(rawIntensity / 7000.0f, 1.0f);
    }

    @Override // id.icapps.savera.devices.SampleProvider
    public ColmiActivitySample createActivitySample() {
        return new ColmiActivitySample();
    }

    @Override // id.icapps.savera.devices.AbstractSampleProvider
    protected List<ColmiActivitySample> getGBActivitySamples(int timestamp_from, int timestamp_to) {
        LOG.trace("Getting Colmi activity samples between {} and {}", Integer.valueOf(timestamp_from), Integer.valueOf(timestamp_to));
        long nanoStart = System.nanoTime();
        List<ColmiActivitySample> samples = fillGaps(super.getGBActivitySamples(timestamp_from, timestamp_to), timestamp_from, timestamp_to);
        Map<Integer, ColmiActivitySample> sampleByTs = new HashMap<>();
        for (ColmiActivitySample sample : samples) {
            sampleByTs.put(Integer.valueOf(sample.getTimestamp()), sample);
        }
        overlayHeartRate(sampleByTs, timestamp_from, timestamp_to);
        overlaySleep(sampleByTs, timestamp_from, timestamp_to);
        List<ColmiActivitySample> finalSamples = new ArrayList<>(sampleByTs.values());
        Collections.sort(finalSamples, new Comparator() { // from class: id.icapps.savera.devices.colmi.samples.ColmiActivitySampleProvider$$ExternalSyntheticLambda0
            @Override // java.util.Comparator
            public final int compare(Object obj, Object obj2) {
                int compare;
                compare = Integer.compare(((ColmiActivitySample) obj).getTimestamp(), ((ColmiActivitySample) obj2).getTimestamp());
                return compare;
            }
        });
        long nanoEnd = System.nanoTime();
        long executionTime = (nanoEnd - nanoStart) / 1000000;
        LOG.trace("Getting Colmi samples took {}ms", Long.valueOf(executionTime));
        return finalSamples;
    }

    private void overlayHeartRate(Map<Integer, ColmiActivitySample> sampleByTs, int timestamp_from, int timestamp_to) {
        ColmiHeartRateSampleProvider heartRateSampleProvider = new ColmiHeartRateSampleProvider(getDevice(), getSession());
        List<ColmiHeartRateSample> hrSamples = heartRateSampleProvider.getAllSamples(timestamp_from * 1000, timestamp_to * 1000);
        for (ColmiHeartRateSample hrSample : hrSamples) {
            int tsSeconds = ((int) ((hrSample.getTimestamp() / 1000) / 60)) * 60;
            ColmiActivitySample sample = sampleByTs.get(Integer.valueOf(tsSeconds));
            if (sample == null) {
                sample = new ColmiActivitySample();
                sample.setTimestamp(tsSeconds);
                sample.setProvider(this);
                sampleByTs.put(Integer.valueOf(tsSeconds), sample);
            }
            sample.setHeartRate(hrSample.getHeartRate());
        }
    }

    private void overlaySleep(Map<Integer, ColmiActivitySample> sampleByTs, int timestamp_from, int timestamp_to) {
        ColmiSleepStageSampleProvider sleepStageSampleProvider = new ColmiSleepStageSampleProvider(getDevice(), getSession());
        List<ColmiSleepStageSample> sleepStageSamples = sleepStageSampleProvider.getAllSamples(timestamp_from * 1000, timestamp_to * 1000);
        ColmiSleepStageSample lastSleepStageBeforeRange = sleepStageSampleProvider.getLastSampleBefore(timestamp_from * 1000);
        if (lastSleepStageBeforeRange != null && lastSleepStageBeforeRange.getTimestamp() + (lastSleepStageBeforeRange.getDuration() * 1000) > timestamp_from) {
            LOG.debug("Last sleep stage before range: ts={}, stage={}", Long.valueOf(lastSleepStageBeforeRange.getTimestamp()), Integer.valueOf(lastSleepStageBeforeRange.getStage()));
            sleepStageSamples.add(0, lastSleepStageBeforeRange);
        }
        for (ColmiSleepStageSample sleepStageSample : sleepStageSamples) {
            ActivityKind sleepRawKind = sleepStageToActivityKind(sleepStageSample.getStage());
            int tsSeconds = ((int) ((sleepStageSample.getTimestamp() / 1000) / 60)) * 60;
            for (int i = tsSeconds; i < (sleepStageSample.getDuration() * 60) + tsSeconds; i += 60) {
                if (i >= timestamp_from) {
                    ColmiActivitySample sample = sampleByTs.get(Integer.valueOf(i));
                    if (sample == null) {
                        sample = new ColmiActivitySample();
                        sample.setTimestamp(i);
                        sample.setProvider(this);
                        sampleByTs.put(Integer.valueOf(i), sample);
                    }
                    sample.setRawKind(sleepRawKind.getCode());
                    sample.setRawIntensity(-1);
                }
            }
        }
    }

    final ActivityKind sleepStageToActivityKind(int sleepStage) {
        switch (sleepStage) {
            case 2:
                return ActivityKind.LIGHT_SLEEP;
            case 3:
                return ActivityKind.DEEP_SLEEP;
            case 4:
                return ActivityKind.REM_SLEEP;
            case 5:
                return ActivityKind.AWAKE_SLEEP;
            default:
                return ActivityKind.UNKNOWN;
        }
    }
}
