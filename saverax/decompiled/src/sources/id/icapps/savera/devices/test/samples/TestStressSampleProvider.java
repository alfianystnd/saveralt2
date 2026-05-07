package id.icapps.savera.devices.test.samples;

import ch.qos.logback.core.spi.AbstractComponentTracker;
import id.icapps.savera.devices.TimeSampleProvider;
import id.icapps.savera.devices.test.TestDeviceRand;
import id.icapps.savera.model.StressSample;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes5.dex */
public class TestStressSampleProvider implements TimeSampleProvider<StressSample> {
    @Override // id.icapps.savera.devices.TimeSampleProvider
    public List<StressSample> getAllSamples(long timestampFrom, long timestampTo) {
        List<StressSample> samples = new ArrayList<>();
        int stress = TestDeviceRand.randInt(timestampFrom, 10, 90);
        for (long ts = timestampFrom; ts < timestampTo; ts += 900000) {
            if (TestDeviceRand.randBool(ts, 0.3f)) {
                samples.add(new TestStressSample(ts, stress));
            }
            stress += TestDeviceRand.randInt(ts, (10 - stress) / 10, (90 - stress) / 10);
        }
        return samples;
    }

    @Override // id.icapps.savera.devices.TimeSampleProvider
    public void addSample(StressSample timeSample) {
        throw new UnsupportedOperationException("read-only sample provider");
    }

    @Override // id.icapps.savera.devices.TimeSampleProvider
    public void addSamples(List<StressSample> timeSamples) {
        throw new UnsupportedOperationException("read-only sample provider");
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // id.icapps.savera.devices.TimeSampleProvider
    public StressSample createSample() {
        throw new UnsupportedOperationException("read-only sample provider");
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // id.icapps.savera.devices.TimeSampleProvider
    public StressSample getLatestSample() {
        long ts = System.currentTimeMillis();
        return new TestStressSample(ts - TestDeviceRand.randLong(ts, AbstractComponentTracker.LINGERING_TIMEOUT, 7200000L), TestDeviceRand.randInt(ts, 10, 90));
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // id.icapps.savera.devices.TimeSampleProvider
    public StressSample getFirstSample() {
        return new TestStressSample(TestDeviceRand.BASE_TIMESTAMP, TestDeviceRand.randInt(TestDeviceRand.BASE_TIMESTAMP, 10, 90));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: classes5.dex */
    public static class TestStressSample implements StressSample {
        private final int stress;
        private final long timestamp;

        public TestStressSample(long timestamp, int stress) {
            this.timestamp = timestamp;
            this.stress = stress;
        }

        @Override // id.icapps.savera.model.TimeSample
        public long getTimestamp() {
            return this.timestamp;
        }

        @Override // id.icapps.savera.model.StressSample
        public StressSample.Type getType() {
            return StressSample.Type.UNKNOWN;
        }

        @Override // id.icapps.savera.model.StressSample
        public int getStress() {
            return this.stress;
        }
    }
}
