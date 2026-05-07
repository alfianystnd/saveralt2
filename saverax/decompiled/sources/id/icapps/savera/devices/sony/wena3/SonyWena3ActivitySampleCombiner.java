package id.icapps.savera.devices.sony.wena3;

import id.icapps.savera.entities.Wena3ActivitySample;
import id.icapps.savera.entities.Wena3BehaviorSample;
import id.icapps.savera.entities.Wena3HeartRateSample;
import id.icapps.savera.model.HeartRateSample;
import id.icapps.savera.service.devices.sony.wena3.protocol.packets.activity.BehaviorSample;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes6.dex */
public class SonyWena3ActivitySampleCombiner {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) SonyWena3ActivitySampleCombiner.class);
    final SonyWena3ActivitySampleProvider activitySampleProvider;

    public SonyWena3ActivitySampleCombiner(SonyWena3ActivitySampleProvider activitySampleProvider) {
        this.activitySampleProvider = activitySampleProvider;
    }

    public void overlayBehaviorStartingAt(Date startDate, SonyWena3BehaviorSampleProvider behaviorSampleProvider) {
        List<Wena3BehaviorSample> behaviorSamples = behaviorSampleProvider.getAllSamples(startDate.getTime(), Long.MAX_VALUE);
        List<Wena3ActivitySample> alteredSamples = new ArrayList<>();
        for (Wena3BehaviorSample behaviorSample : behaviorSamples) {
            List<Wena3ActivitySample> activitySamplesForThisRange = this.activitySampleProvider.getAllActivitySamples((int) (behaviorSample.getTimestampFrom() / 1000), (int) (behaviorSample.getTimestampTo() / 1000));
            LOG.debug("Changing " + activitySamplesForThisRange.size() + " samples to behavior type: " + BehaviorSample.Type.LUT[behaviorSample.getRawKind()].name());
            for (Wena3ActivitySample activitySample : activitySamplesForThisRange) {
                activitySample.setRawKind(behaviorSample.getRawKind());
                alteredSamples.add(activitySample);
            }
        }
        this.activitySampleProvider.addGBActivitySamples((Wena3ActivitySample[]) alteredSamples.toArray(new Wena3ActivitySample[alteredSamples.size()]));
    }

    public void overlayHeartRateStartingAt(Date startDate, SonyWena3HeartRateSampleProvider heartRateSampleProvider) {
        List<Wena3HeartRateSample> heartRateSamples = heartRateSampleProvider.getAllSamples(startDate.getTime(), Long.MAX_VALUE);
        List<Wena3ActivitySample> alteredSamples = new ArrayList<>();
        int i = 0;
        while (i < heartRateSamples.size()) {
            HeartRateSample currentSample = heartRateSamples.get(i);
            HeartRateSample nextSample = i == heartRateSamples.size() + (-1) ? null : heartRateSamples.get(i + 1);
            List<Wena3ActivitySample> activitySamplesInRange = this.activitySampleProvider.getAllActivitySamples((int) (currentSample.getTimestamp() / 1000), nextSample == null ? Integer.MAX_VALUE : (int) (nextSample.getTimestamp() / 1000));
            LOG.debug("Changing " + activitySamplesInRange.size() + " samples to heart rate: " + currentSample.getHeartRate());
            for (Wena3ActivitySample activitySample : activitySamplesInRange) {
                activitySample.setHeartRate(currentSample.getHeartRate());
                alteredSamples.add(activitySample);
            }
            i++;
        }
        this.activitySampleProvider.addGBActivitySamples((Wena3ActivitySample[]) alteredSamples.toArray(new Wena3ActivitySample[alteredSamples.size()]));
    }
}
