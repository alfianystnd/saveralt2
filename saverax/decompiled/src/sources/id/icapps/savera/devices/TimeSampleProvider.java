package id.icapps.savera.devices;

import id.icapps.savera.model.TimeSample;
import java.util.List;

/* loaded from: classes3.dex */
public interface TimeSampleProvider<T extends TimeSample> {
    void addSample(T t);

    void addSamples(List<T> list);

    T createSample();

    List<T> getAllSamples(long j, long j2);

    T getFirstSample();

    T getLatestSample();
}
