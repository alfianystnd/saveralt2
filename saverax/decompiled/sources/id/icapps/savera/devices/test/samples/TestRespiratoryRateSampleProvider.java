package id.icapps.savera.devices.test.samples;

import ch.qos.logback.core.spi.AbstractComponentTracker;
import id.icapps.savera.devices.TimeSampleProvider;
import id.icapps.savera.devices.test.TestDeviceRand;
import id.icapps.savera.model.RespiratoryRateSample;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes5.dex */
public class TestRespiratoryRateSampleProvider implements TimeSampleProvider<RespiratoryRateSample> {
    @Override // id.icapps.savera.devices.TimeSampleProvider
    public List<RespiratoryRateSample> getAllSamples(long timestampFrom, long timestampTo) {
        List<RespiratoryRateSample> samples = new ArrayList<>();
        for (long ts = timestampFrom; ts < timestampTo; ts += 900000) {
            samples.add(new TestRespiratoryRateSample(ts));
        }
        return samples;
    }

    @Override // id.icapps.savera.devices.TimeSampleProvider
    public void addSample(RespiratoryRateSample timeSample) {
        throw new UnsupportedOperationException("read-only sample provider");
    }

    @Override // id.icapps.savera.devices.TimeSampleProvider
    public void addSamples(List<RespiratoryRateSample> timeSamples) {
        throw new UnsupportedOperationException("read-only sample provider");
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // id.icapps.savera.devices.TimeSampleProvider
    public RespiratoryRateSample createSample() {
        throw new UnsupportedOperationException("read-only sample provider");
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // id.icapps.savera.devices.TimeSampleProvider
    public RespiratoryRateSample getLatestSample() {
        long ts = System.currentTimeMillis();
        return new TestRespiratoryRateSample(ts - TestDeviceRand.randLong(ts, AbstractComponentTracker.LINGERING_TIMEOUT, 7200000L));
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // id.icapps.savera.devices.TimeSampleProvider
    public RespiratoryRateSample getFirstSample() {
        return new TestRespiratoryRateSample(TestDeviceRand.BASE_TIMESTAMP);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: classes5.dex */
    public static class TestRespiratoryRateSample implements RespiratoryRateSample {
        private final long timestamp;

        public TestRespiratoryRateSample(long timestamp) {
            this.timestamp = timestamp;
        }

        @Override // id.icapps.savera.model.TimeSample
        public long getTimestamp() {
            return this.timestamp;
        }

        @Override // id.icapps.savera.model.RespiratoryRateSample
        public float getRespiratoryRate() {
            return TestDeviceRand.randFloat(this.timestamp, 10.0f, 15.0f);
        }
    }
}
