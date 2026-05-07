package id.icapps.savera.devices.test.samples;

import ch.qos.logback.core.spi.AbstractComponentTracker;
import id.icapps.savera.devices.TimeSampleProvider;
import id.icapps.savera.devices.pebble.PebbleIconID;
import id.icapps.savera.devices.test.TestDeviceRand;
import id.icapps.savera.model.HrvSummarySample;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes5.dex */
public class TestHrvSummarySampleProvider implements TimeSampleProvider<HrvSummarySample> {
    @Override // id.icapps.savera.devices.TimeSampleProvider
    public List<HrvSummarySample> getAllSamples(long timestampFrom, long timestampTo) {
        List<HrvSummarySample> samples = new ArrayList<>();
        for (long ts = timestampFrom; ts < timestampTo; ts += 86400000) {
            samples.add(new TestHrvSummarySample(ts));
        }
        return samples;
    }

    @Override // id.icapps.savera.devices.TimeSampleProvider
    public void addSample(HrvSummarySample timeSample) {
        throw new UnsupportedOperationException("read-only sample provider");
    }

    @Override // id.icapps.savera.devices.TimeSampleProvider
    public void addSamples(List<HrvSummarySample> timeSamples) {
        throw new UnsupportedOperationException("read-only sample provider");
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // id.icapps.savera.devices.TimeSampleProvider
    public HrvSummarySample createSample() {
        throw new UnsupportedOperationException("read-only sample provider");
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // id.icapps.savera.devices.TimeSampleProvider
    public HrvSummarySample getLatestSample() {
        long ts = System.currentTimeMillis();
        return new TestHrvSummarySample(ts - TestDeviceRand.randLong(ts, AbstractComponentTracker.LINGERING_TIMEOUT, 7200000L));
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // id.icapps.savera.devices.TimeSampleProvider
    public HrvSummarySample getFirstSample() {
        return new TestHrvSummarySample(TestDeviceRand.BASE_TIMESTAMP);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: classes5.dex */
    public static class TestHrvSummarySample implements HrvSummarySample {
        private final long timestamp;
        private final int weeklyAverage;

        public TestHrvSummarySample(long timestamp) {
            this(timestamp, TestDeviceRand.randInt(timestamp, 30, 95));
        }

        public TestHrvSummarySample(long timestamp, int weeklyAverage) {
            this.timestamp = timestamp;
            this.weeklyAverage = weeklyAverage;
        }

        @Override // id.icapps.savera.model.TimeSample
        public long getTimestamp() {
            return this.timestamp;
        }

        @Override // id.icapps.savera.model.HrvSummarySample
        public Integer getWeeklyAverage() {
            return Integer.valueOf(this.weeklyAverage);
        }

        @Override // id.icapps.savera.model.HrvSummarySample
        public Integer getLastNightAverage() {
            return Integer.valueOf(TestDeviceRand.randInt(this.timestamp, 55, 90));
        }

        @Override // id.icapps.savera.model.HrvSummarySample
        public Integer getLastNight5MinHigh() {
            return Integer.valueOf(TestDeviceRand.randInt(this.timestamp, 90, PebbleIconID.NOTIFICATION_FACETIME));
        }

        @Override // id.icapps.savera.model.HrvSummarySample
        public Integer getBaselineLowUpper() {
            return 50;
        }

        @Override // id.icapps.savera.model.HrvSummarySample
        public Integer getBaselineBalancedLower() {
            return 65;
        }

        @Override // id.icapps.savera.model.HrvSummarySample
        public Integer getBaselineBalancedUpper() {
            return 80;
        }

        @Override // id.icapps.savera.model.HrvSummarySample
        public HrvSummarySample.Status getStatus() {
            if (getWeeklyAverage().intValue() > getBaselineBalancedUpper().intValue()) {
                return HrvSummarySample.Status.UNBALANCED;
            }
            if (getWeeklyAverage().intValue() < getBaselineLowUpper().intValue()) {
                return HrvSummarySample.Status.POOR;
            }
            if (getWeeklyAverage().intValue() < getBaselineBalancedLower().intValue()) {
                return HrvSummarySample.Status.LOW;
            }
            return HrvSummarySample.Status.BALANCED;
        }
    }
}
