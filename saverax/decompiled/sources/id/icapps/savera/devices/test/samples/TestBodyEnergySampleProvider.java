package id.icapps.savera.devices.test.samples;

import ch.qos.logback.core.spi.AbstractComponentTracker;
import id.icapps.savera.devices.TimeSampleProvider;
import id.icapps.savera.devices.test.TestDeviceRand;
import id.icapps.savera.model.BodyEnergySample;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes5.dex */
public class TestBodyEnergySampleProvider implements TimeSampleProvider<BodyEnergySample> {
    @Override // id.icapps.savera.devices.TimeSampleProvider
    public List<BodyEnergySample> getAllSamples(long timestampFrom, long timestampTo) {
        List<BodyEnergySample> samples = new ArrayList<>();
        for (long ts = timestampFrom; ts < timestampTo; ts += 900000) {
            samples.add(new TestBodyEnergySample(ts));
        }
        return samples;
    }

    @Override // id.icapps.savera.devices.TimeSampleProvider
    public void addSample(BodyEnergySample timeSample) {
        throw new UnsupportedOperationException("read-only sample provider");
    }

    @Override // id.icapps.savera.devices.TimeSampleProvider
    public void addSamples(List<BodyEnergySample> timeSamples) {
        throw new UnsupportedOperationException("read-only sample provider");
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // id.icapps.savera.devices.TimeSampleProvider
    public BodyEnergySample createSample() {
        throw new UnsupportedOperationException("read-only sample provider");
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // id.icapps.savera.devices.TimeSampleProvider
    public BodyEnergySample getLatestSample() {
        long ts = System.currentTimeMillis();
        return new TestBodyEnergySample(ts - TestDeviceRand.randLong(ts, AbstractComponentTracker.LINGERING_TIMEOUT, 7200000L));
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // id.icapps.savera.devices.TimeSampleProvider
    public BodyEnergySample getFirstSample() {
        return new TestBodyEnergySample(TestDeviceRand.BASE_TIMESTAMP);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: classes5.dex */
    public static class TestBodyEnergySample implements BodyEnergySample {
        private final long timestamp;

        public TestBodyEnergySample(long timestamp) {
            this.timestamp = timestamp;
        }

        @Override // id.icapps.savera.model.TimeSample
        public long getTimestamp() {
            return this.timestamp;
        }

        @Override // id.icapps.savera.model.BodyEnergySample
        public int getEnergy() {
            return (int) Math.round((Math.sin(this.timestamp / 1.3750987083139757E7d) * 45.0d) + 55.0d);
        }
    }
}
