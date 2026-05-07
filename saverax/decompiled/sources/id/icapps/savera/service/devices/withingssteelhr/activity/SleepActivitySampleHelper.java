package id.icapps.savera.service.devices.withingssteelhr.activity;

import id.icapps.savera.devices.withingssteelhr.WithingsSteelHRSampleProvider;
import id.icapps.savera.entities.WithingsSteelHRActivitySample;
import id.icapps.savera.model.ActivityKind;
import java.util.List;

/* loaded from: classes15.dex */
public class SleepActivitySampleHelper {
    public static WithingsSteelHRActivitySample mergeIfNecessary(WithingsSteelHRSampleProvider provider, WithingsSteelHRActivitySample sample) {
        if (!shouldMerge(sample)) {
            return sample;
        }
        WithingsSteelHRActivitySample overlappingSample = getOverlappingSample(provider, sample.getTimestamp());
        if (overlappingSample != null) {
            return doMerge(overlappingSample, sample);
        }
        return sample;
    }

    private static WithingsSteelHRActivitySample getOverlappingSample(WithingsSteelHRSampleProvider provider, long timestamp) {
        List<WithingsSteelHRActivitySample> samples = provider.getActivitySamples(((int) timestamp) - 500, (int) timestamp);
        if (samples.isEmpty()) {
            return null;
        }
        for (int i = samples.size() - 1; i >= 0; i--) {
            WithingsSteelHRActivitySample lastSample = samples.get(i);
            if (isNotHeartRateOnly(lastSample)) {
                return lastSample;
            }
        }
        return null;
    }

    private static boolean isNotHeartRateOnly(WithingsSteelHRActivitySample lastSample) {
        return lastSample.getRawKind() != ActivityKind.NOT_MEASURED.getCode();
    }

    private static boolean shouldMerge(WithingsSteelHRActivitySample sample) {
        return sample.getSteps() == 0 && sample.getDistance() == 0 && sample.getRawKind() == -1 && sample.getCalories() == 0 && sample.getHeartRate() > 1 && sample.getRawIntensity() == 0;
    }

    private static WithingsSteelHRActivitySample doMerge(WithingsSteelHRActivitySample origin, WithingsSteelHRActivitySample update) {
        WithingsSteelHRActivitySample mergeResult = new WithingsSteelHRActivitySample();
        mergeResult.setTimestamp(update.getTimestamp());
        mergeResult.setRawKind(origin.getRawKind());
        mergeResult.setRawIntensity(origin.getRawIntensity());
        mergeResult.setDuration(origin.getDuration() - (update.getTimestamp() - origin.getTimestamp()));
        mergeResult.setDevice(origin.getDevice());
        mergeResult.setDeviceId(origin.getDeviceId());
        mergeResult.setUser(origin.getUser());
        mergeResult.setUserId(origin.getUserId());
        mergeResult.setProvider(origin.getProvider());
        mergeResult.setHeartRate(update.getHeartRate());
        return mergeResult;
    }
}
