package id.icapps.savera.devices;

import id.icapps.savera.model.Vo2MaxSample;

/* loaded from: classes3.dex */
public interface Vo2MaxSampleProvider<T extends Vo2MaxSample> extends TimeSampleProvider<T> {
    T getLatestSample(Vo2MaxSample.Type type, long j);
}
