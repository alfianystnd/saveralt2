package id.icapps.savera.devices;

import id.icapps.savera.entities.AbstractActivitySample;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.TimeSample;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes3.dex */
public abstract class AbstractSampleToTimeSampleProvider<T extends TimeSample, S extends AbstractActivitySample> implements TimeSampleProvider<T> {
    private final GBDevice mDevice;
    private final SampleProvider<S> mSampleProvider;
    private final DaoSession mSession;

    protected abstract T convertSample(S s);

    /* JADX INFO: Access modifiers changed from: protected */
    public AbstractSampleToTimeSampleProvider(SampleProvider<S> sampleProvider, GBDevice device, DaoSession session) {
        this.mSampleProvider = sampleProvider;
        this.mDevice = device;
        this.mSession = session;
    }

    public GBDevice getDevice() {
        return this.mDevice;
    }

    public DaoSession getSession() {
        return this.mSession;
    }

    @Override // id.icapps.savera.devices.TimeSampleProvider
    public List<T> getAllSamples(long timestampFrom, long timestampTo) {
        List<S> upstreamSamples = this.mSampleProvider.getAllActivitySamples((int) (timestampFrom / 1000), (int) (timestampTo / 1000));
        List<T> ret = new ArrayList<>();
        for (S sample : upstreamSamples) {
            T converted = convertSample(sample);
            if (converted != null) {
                ret.add(converted);
            }
        }
        return ret;
    }

    @Override // id.icapps.savera.devices.TimeSampleProvider
    public void addSample(T timeSample) {
        throw new UnsupportedOperationException("This sample provider is read-only!");
    }

    @Override // id.icapps.savera.devices.TimeSampleProvider
    public void addSamples(List<T> timeSamples) {
        throw new UnsupportedOperationException("This sample provider is read-only!");
    }

    @Override // id.icapps.savera.devices.TimeSampleProvider
    public T createSample() {
        throw new UnsupportedOperationException("This sample provider is read-only!");
    }

    @Override // id.icapps.savera.devices.TimeSampleProvider
    public T getLatestSample() {
        S latestSample = this.mSampleProvider.getLatestActivitySample();
        return convertSample(latestSample);
    }

    @Override // id.icapps.savera.devices.TimeSampleProvider
    public T getFirstSample() {
        S firstSample = this.mSampleProvider.getFirstActivitySample();
        return convertSample(firstSample);
    }
}
