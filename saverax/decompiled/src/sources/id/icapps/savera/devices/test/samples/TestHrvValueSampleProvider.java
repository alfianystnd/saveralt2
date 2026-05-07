package id.icapps.savera.devices.test.samples;

import ch.qos.logback.core.spi.AbstractComponentTracker;
import id.icapps.savera.devices.TimeSampleProvider;
import id.icapps.savera.devices.test.TestDeviceRand;
import id.icapps.savera.model.HrvValueSample;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes5.dex */
public class TestHrvValueSampleProvider implements TimeSampleProvider<HrvValueSample> {
    @Override // id.icapps.savera.devices.TimeSampleProvider
    public List<HrvValueSample> getAllSamples(long timestampFrom, long timestampTo) {
        List<HrvValueSample> samples = new ArrayList<>();
        int hrv = TestDeviceRand.randInt(timestampFrom, 50, 95);
        for (long ts = timestampFrom; ts < timestampTo; ts += 300000) {
            samples.add(new TestHrvValueSample(ts, hrv));
            hrv += TestDeviceRand.randInt(ts, (10 - hrv) / 10, (90 - hrv) / 10);
        }
        return samples;
    }

    @Override // id.icapps.savera.devices.TimeSampleProvider
    public void addSample(HrvValueSample timeSample) {
        throw new UnsupportedOperationException("read-only sample provider");
    }

    @Override // id.icapps.savera.devices.TimeSampleProvider
    public void addSamples(List<HrvValueSample> timeSamples) {
        throw new UnsupportedOperationException("read-only sample provider");
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // id.icapps.savera.devices.TimeSampleProvider
    public HrvValueSample createSample() {
        throw new UnsupportedOperationException("read-only sample provider");
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // id.icapps.savera.devices.TimeSampleProvider
    public HrvValueSample getLatestSample() {
        long ts = System.currentTimeMillis();
        return new TestHrvValueSample(ts - TestDeviceRand.randLong(ts, AbstractComponentTracker.LINGERING_TIMEOUT, 7200000L), TestDeviceRand.randInt(ts, 50, 95));
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // id.icapps.savera.devices.TimeSampleProvider
    public HrvValueSample getFirstSample() {
        return new TestHrvValueSample(TestDeviceRand.BASE_TIMESTAMP, TestDeviceRand.randInt(TestDeviceRand.BASE_TIMESTAMP, 50, 95));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: classes5.dex */
    public static class TestHrvValueSample implements HrvValueSample {
        private final int hrv;
        private final long timestamp;

        public TestHrvValueSample(long timestamp, int hrv) {
            this.timestamp = timestamp;
            this.hrv = hrv;
        }

        @Override // id.icapps.savera.model.TimeSample
        public long getTimestamp() {
            return this.timestamp;
        }

        @Override // id.icapps.savera.model.HrvValueSample
        public int getValue() {
            return this.hrv;
        }
    }
}
