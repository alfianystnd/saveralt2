package id.icapps.savera.devices.test.samples;

import ch.qos.logback.core.spi.AbstractComponentTracker;
import id.icapps.savera.devices.TimeSampleProvider;
import id.icapps.savera.devices.test.TestDeviceRand;
import id.icapps.savera.model.PaiSample;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes5.dex */
public class TestPaiSampleProvider implements TimeSampleProvider<PaiSample> {
    @Override // id.icapps.savera.devices.TimeSampleProvider
    public List<PaiSample> getAllSamples(long timestampFrom, long timestampTo) {
        List<PaiSample> samples = new ArrayList<>();
        int paiLow = TestDeviceRand.randInt(timestampFrom, 0, 15);
        int paiMod = TestDeviceRand.randInt(timestampFrom, 0, 15);
        int paiHigh = TestDeviceRand.randInt(timestampFrom, 0, 15);
        int paiTotal = paiLow + paiMod + paiHigh;
        for (long ts = timestampFrom; ts < timestampTo; ts += 43200000) {
            if (TestDeviceRand.randBool(ts, 0.75f)) {
                samples.add(new TestPaiSample(ts, paiLow, paiMod, paiHigh, paiTotal));
            }
            paiTotal += paiLow + paiMod + paiHigh;
            paiLow += TestDeviceRand.randInt(ts, -paiLow, 15 - paiLow);
            paiMod += TestDeviceRand.randInt(ts, -paiMod, 15 - paiMod);
            paiHigh += TestDeviceRand.randInt(ts, -paiHigh, 15 - paiHigh);
        }
        return samples;
    }

    @Override // id.icapps.savera.devices.TimeSampleProvider
    public void addSample(PaiSample timeSample) {
        throw new UnsupportedOperationException("read-only sample provider");
    }

    @Override // id.icapps.savera.devices.TimeSampleProvider
    public void addSamples(List<PaiSample> timeSamples) {
        throw new UnsupportedOperationException("read-only sample provider");
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // id.icapps.savera.devices.TimeSampleProvider
    public PaiSample createSample() {
        throw new UnsupportedOperationException("read-only sample provider");
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // id.icapps.savera.devices.TimeSampleProvider
    public PaiSample getLatestSample() {
        long ts = System.currentTimeMillis();
        return new TestPaiSample(ts - TestDeviceRand.randLong(ts, AbstractComponentTracker.LINGERING_TIMEOUT, 7200000L), TestDeviceRand.randInt(ts, 85, 99), TestDeviceRand.randInt(ts, 85, 99), TestDeviceRand.randInt(ts, 85, 99), TestDeviceRand.randInt(ts, 85, 99));
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // id.icapps.savera.devices.TimeSampleProvider
    public PaiSample getFirstSample() {
        return new TestPaiSample(TestDeviceRand.BASE_TIMESTAMP, TestDeviceRand.randInt(TestDeviceRand.BASE_TIMESTAMP, 0, 15), TestDeviceRand.randInt(TestDeviceRand.BASE_TIMESTAMP, 0, 15), TestDeviceRand.randInt(TestDeviceRand.BASE_TIMESTAMP, 0, 15), TestDeviceRand.randInt(TestDeviceRand.BASE_TIMESTAMP, 70, 90));
    }

    /* loaded from: classes5.dex */
    public static class TestPaiSample implements PaiSample {
        private final int paiHigh;
        private final int paiLow;
        private final int paiModerate;
        private final int paiTotal;
        private final long timestamp;

        public TestPaiSample(long timestamp, int low, int moderate, int high, int total) {
            this.timestamp = timestamp;
            this.paiLow = low;
            this.paiModerate = moderate;
            this.paiHigh = high;
            this.paiTotal = total;
        }

        @Override // id.icapps.savera.model.TimeSample
        public long getTimestamp() {
            return this.timestamp;
        }

        @Override // id.icapps.savera.model.PaiSample
        public float getPaiLow() {
            return this.paiLow;
        }

        @Override // id.icapps.savera.model.PaiSample
        public float getPaiModerate() {
            return this.paiModerate;
        }

        @Override // id.icapps.savera.model.PaiSample
        public float getPaiHigh() {
            return this.paiHigh;
        }

        @Override // id.icapps.savera.model.PaiSample
        public int getTimeLow() {
            return this.paiLow;
        }

        @Override // id.icapps.savera.model.PaiSample
        public int getTimeModerate() {
            return this.paiModerate;
        }

        @Override // id.icapps.savera.model.PaiSample
        public int getTimeHigh() {
            return this.paiHigh;
        }

        @Override // id.icapps.savera.model.PaiSample
        public float getPaiToday() {
            return this.paiLow + this.paiModerate + this.paiHigh;
        }

        @Override // id.icapps.savera.model.PaiSample
        public float getPaiTotal() {
            return this.paiTotal;
        }
    }
}
