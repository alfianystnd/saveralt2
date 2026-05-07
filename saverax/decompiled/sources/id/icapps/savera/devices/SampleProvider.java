package id.icapps.savera.devices;

import id.icapps.savera.entities.AbstractActivitySample;
import id.icapps.savera.model.ActivityKind;
import java.util.List;

/* loaded from: classes3.dex */
public interface SampleProvider<T extends AbstractActivitySample> {
    public static final int PROVIDER_PEBBLE_HEALTH = 4;
    public static final int PROVIDER_PEBBLE_MISFIT = 3;
    public static final int PROVIDER_PEBBLE_MORPHEUZ = 1;

    void addGBActivitySample(T t);

    void addGBActivitySamples(T[] tArr);

    T createActivitySample();

    List<T> getActivitySamples(int i, int i2);

    List<T> getAllActivitySamples(int i, int i2);

    T getFirstActivitySample();

    T getLatestActivitySample();

    float normalizeIntensity(int i);

    ActivityKind normalizeType(int i);

    int toRawActivityKind(ActivityKind activityKind);
}
