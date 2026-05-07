package id.icapps.savera.devices.cmfwatchpro.samples;

import de.greenrobot.dao.AbstractDao;
import de.greenrobot.dao.Property;
import id.icapps.savera.devices.AbstractSampleProvider;
import id.icapps.savera.entities.CmfActivitySample;
import id.icapps.savera.entities.CmfActivitySampleDao;
import id.icapps.savera.entities.CmfHeartRateSample;
import id.icapps.savera.entities.CmfSleepStageSample;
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

/* loaded from: classes5.dex */
public class CmfActivitySampleProvider extends AbstractSampleProvider<CmfActivitySample> {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) CmfActivitySampleProvider.class);

    public CmfActivitySampleProvider(GBDevice device, DaoSession session) {
        super(device, session);
    }

    @Override // id.icapps.savera.devices.AbstractSampleProvider
    public AbstractDao<CmfActivitySample, ?> getSampleDao() {
        return getSession().getCmfActivitySampleDao();
    }

    @Override // id.icapps.savera.devices.AbstractSampleProvider
    protected Property getRawKindSampleProperty() {
        return CmfActivitySampleDao.Properties.RawKind;
    }

    @Override // id.icapps.savera.devices.AbstractSampleProvider
    protected Property getTimestampSampleProperty() {
        return CmfActivitySampleDao.Properties.Timestamp;
    }

    @Override // id.icapps.savera.devices.AbstractSampleProvider
    protected Property getDeviceIdentifierSampleProperty() {
        return CmfActivitySampleDao.Properties.DeviceId;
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
    public CmfActivitySample createActivitySample() {
        return new CmfActivitySample();
    }

    @Override // id.icapps.savera.devices.AbstractSampleProvider
    protected List<CmfActivitySample> getGBActivitySamples(int timestamp_from, int timestamp_to) {
        LOG.trace("Getting cmf activity samples between {} and {}", Integer.valueOf(timestamp_from), Integer.valueOf(timestamp_to));
        long nanoStart = System.nanoTime();
        List<CmfActivitySample> samples = super.getGBActivitySamples(timestamp_from, timestamp_to);
        if (!samples.isEmpty()) {
            convertCumulativeSteps(samples, CmfActivitySampleDao.Properties.Steps);
        }
        Map<Integer, CmfActivitySample> sampleByTs = new HashMap<>();
        for (CmfActivitySample sample : samples) {
            sampleByTs.put(Integer.valueOf(sample.getTimestamp()), sample);
        }
        overlayHeartRate(sampleByTs, timestamp_from, timestamp_to);
        overlaySleep(sampleByTs, timestamp_from, timestamp_to);
        List<CmfActivitySample> finalSamples = new ArrayList<>(sampleByTs.values());
        Collections.sort(finalSamples, new Comparator() { // from class: id.icapps.savera.devices.cmfwatchpro.samples.CmfActivitySampleProvider$$ExternalSyntheticLambda0
            @Override // java.util.Comparator
            public final int compare(Object obj, Object obj2) {
                int compare;
                compare = Integer.compare(((CmfActivitySample) obj).getTimestamp(), ((CmfActivitySample) obj2).getTimestamp());
                return compare;
            }
        });
        long nanoEnd = System.nanoTime();
        long executionTime = (nanoEnd - nanoStart) / 1000000;
        LOG.trace("Getting cmf samples took {}ms", Long.valueOf(executionTime));
        return finalSamples;
    }

    private void overlayHeartRate(Map<Integer, CmfActivitySample> sampleByTs, int timestamp_from, int timestamp_to) {
        CmfHeartRateSampleProvider heartRateSampleProvider = new CmfHeartRateSampleProvider(getDevice(), getSession());
        List<CmfHeartRateSample> hrSamples = heartRateSampleProvider.getAllSamples(timestamp_from * 1000, timestamp_to * 1000);
        for (CmfHeartRateSample hrSample : hrSamples) {
            int tsSeconds = ((int) ((hrSample.getTimestamp() / 1000) / 60)) * 60;
            CmfActivitySample sample = sampleByTs.get(Integer.valueOf(tsSeconds));
            if (sample == null) {
                sample = new CmfActivitySample();
                sample.setTimestamp(tsSeconds);
                sample.setProvider(this);
                sampleByTs.put(Integer.valueOf(tsSeconds), sample);
            }
            sample.setHeartRate(hrSample.getHeartRate());
        }
    }

    private void overlaySleep(Map<Integer, CmfActivitySample> sampleByTs, int timestamp_from, int timestamp_to) {
        CmfSleepStageSampleProvider sleepStageSampleProvider = new CmfSleepStageSampleProvider(getDevice(), getSession());
        List<CmfSleepStageSample> sleepStageSamples = sleepStageSampleProvider.getAllSamples(timestamp_from * 1000, timestamp_to * 1000);
        for (CmfSleepStageSample sleepStageSample : sleepStageSamples) {
            int tsSeconds = ((int) ((sleepStageSample.getTimestamp() / 1000) / 60)) * 60;
            for (int i = tsSeconds; i < sleepStageSample.getDuration() + tsSeconds; i += 60) {
                CmfActivitySample sample = sampleByTs.get(Integer.valueOf(i));
                if (sample == null) {
                    sample = new CmfActivitySample();
                    sample.setTimestamp(i);
                    sample.setProvider(this);
                    sampleByTs.put(Integer.valueOf(i), sample);
                }
                ActivityKind sleepRawKind = sleepStageToActivityKind(sleepStageSample.getStage());
                sample.setRawKind(sleepRawKind.getCode());
                sample.setRawIntensity(-1);
            }
        }
    }

    final ActivityKind sleepStageToActivityKind(int sleepStage) {
        switch (sleepStage) {
            case 1:
                return ActivityKind.DEEP_SLEEP;
            case 2:
                return ActivityKind.LIGHT_SLEEP;
            case 3:
                return ActivityKind.REM_SLEEP;
            default:
                return ActivityKind.UNKNOWN;
        }
    }
}
