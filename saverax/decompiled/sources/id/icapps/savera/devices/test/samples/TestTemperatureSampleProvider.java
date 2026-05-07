package id.icapps.savera.devices.test.samples;

import id.icapps.savera.devices.TimeSampleProvider;
import id.icapps.savera.devices.test.TestDeviceRand;
import id.icapps.savera.model.TemperatureSample;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes5.dex */
public class TestTemperatureSampleProvider implements TimeSampleProvider<TemperatureSample> {
    @Override // id.icapps.savera.devices.TimeSampleProvider
    public List<TemperatureSample> getAllSamples(long timestampFrom, long timestampTo) {
        List<TemperatureSample> samples = new ArrayList<>();
        int temp = TestDeviceRand.randInt(timestampFrom, 33, 40);
        if (timestampFrom < timestampTo) {
            if (TestDeviceRand.randBool(timestampFrom, 0.3f)) {
                samples.add(new TestTemperatureSample(timestampFrom, temp));
            }
            int randInt = temp + TestDeviceRand.randInt(timestampFrom, 33 - temp, 40 - temp);
        }
        return samples;
    }

    @Override // id.icapps.savera.devices.TimeSampleProvider
    public void addSample(TemperatureSample timeSample) {
        throw new UnsupportedOperationException("read-only sample provider");
    }

    @Override // id.icapps.savera.devices.TimeSampleProvider
    public void addSamples(List<TemperatureSample> timeSamples) {
        throw new UnsupportedOperationException("read-only sample provider");
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // id.icapps.savera.devices.TimeSampleProvider
    public TemperatureSample createSample() {
        throw new UnsupportedOperationException("read-only sample provider");
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // id.icapps.savera.devices.TimeSampleProvider
    public TemperatureSample getLatestSample() {
        return null;
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // id.icapps.savera.devices.TimeSampleProvider
    public TemperatureSample getFirstSample() {
        return new TestTemperatureSample(TestDeviceRand.BASE_TIMESTAMP, TestDeviceRand.randFloat(TestDeviceRand.BASE_TIMESTAMP, 36.0f, 38.0f));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: classes5.dex */
    public static class TestTemperatureSample implements TemperatureSample {
        private final float temperature;
        private final long timestamp;

        public TestTemperatureSample(long timestamp, float temperature) {
            this.timestamp = timestamp;
            this.temperature = temperature;
        }

        @Override // id.icapps.savera.model.TimeSample
        public long getTimestamp() {
            return this.timestamp;
        }

        @Override // id.icapps.savera.model.TemperatureSample
        public float getTemperature() {
            return this.temperature;
        }

        @Override // id.icapps.savera.model.TemperatureSample
        public int getTemperatureType() {
            return 0;
        }
    }
}
