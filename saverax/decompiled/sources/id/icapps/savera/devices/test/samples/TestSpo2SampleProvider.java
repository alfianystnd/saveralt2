package id.icapps.savera.devices.test.samples;

import ch.qos.logback.core.spi.AbstractComponentTracker;
import id.icapps.savera.devices.TimeSampleProvider;
import id.icapps.savera.devices.test.TestDeviceRand;
import id.icapps.savera.model.Spo2Sample;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes5.dex */
public class TestSpo2SampleProvider implements TimeSampleProvider<Spo2Sample> {
    @Override // id.icapps.savera.devices.TimeSampleProvider
    public List<Spo2Sample> getAllSamples(long timestampFrom, long timestampTo) {
        List<Spo2Sample> samples = new ArrayList<>();
        int spo2 = TestDeviceRand.randInt(timestampFrom, 85, 99);
        for (long ts = timestampFrom; ts < timestampTo; ts += 900000) {
            if (TestDeviceRand.randBool(ts, 0.3f)) {
                samples.add(new TestSpo2Sample(ts, spo2));
            }
            spo2 += TestDeviceRand.randInt(ts, 85 - spo2, 99 - spo2);
        }
        return samples;
    }

    @Override // id.icapps.savera.devices.TimeSampleProvider
    public void addSample(Spo2Sample timeSample) {
        throw new UnsupportedOperationException("read-only sample provider");
    }

    @Override // id.icapps.savera.devices.TimeSampleProvider
    public void addSamples(List<Spo2Sample> timeSamples) {
        throw new UnsupportedOperationException("read-only sample provider");
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // id.icapps.savera.devices.TimeSampleProvider
    public Spo2Sample createSample() {
        throw new UnsupportedOperationException("read-only sample provider");
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // id.icapps.savera.devices.TimeSampleProvider
    public Spo2Sample getLatestSample() {
        long ts = System.currentTimeMillis();
        return new TestSpo2Sample(ts - TestDeviceRand.randLong(ts, AbstractComponentTracker.LINGERING_TIMEOUT, 7200000L), TestDeviceRand.randInt(ts, 85, 99));
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // id.icapps.savera.devices.TimeSampleProvider
    public Spo2Sample getFirstSample() {
        return new TestSpo2Sample(TestDeviceRand.BASE_TIMESTAMP, TestDeviceRand.randInt(TestDeviceRand.BASE_TIMESTAMP, 85, 99));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: classes5.dex */
    public static class TestSpo2Sample implements Spo2Sample {
        private final int spo2;
        private final long timestamp;

        public TestSpo2Sample(long timestamp, int spo2) {
            this.timestamp = timestamp;
            this.spo2 = spo2;
        }

        @Override // id.icapps.savera.model.TimeSample
        public long getTimestamp() {
            return this.timestamp;
        }

        @Override // id.icapps.savera.model.Spo2Sample
        public Spo2Sample.Type getType() {
            return Spo2Sample.Type.UNKNOWN;
        }

        @Override // id.icapps.savera.model.Spo2Sample
        public int getSpo2() {
            return this.spo2;
        }
    }
}
