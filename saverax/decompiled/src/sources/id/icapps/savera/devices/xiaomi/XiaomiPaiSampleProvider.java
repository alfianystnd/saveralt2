package id.icapps.savera.devices.xiaomi;

import id.icapps.savera.devices.TimeSampleProvider;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.XiaomiDailySummarySample;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.PaiSample;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes11.dex */
public class XiaomiPaiSampleProvider implements TimeSampleProvider<PaiSample> {
    private final XiaomiDailySummarySampleProvider dailySummarySampleProvider;

    public XiaomiPaiSampleProvider(GBDevice device, DaoSession session) {
        this.dailySummarySampleProvider = new XiaomiDailySummarySampleProvider(device, session);
    }

    @Override // id.icapps.savera.devices.TimeSampleProvider
    public List<PaiSample> getAllSamples(long timestampFrom, long timestampTo) {
        List<XiaomiDailySummarySample> allSamples = this.dailySummarySampleProvider.getAllSamples(timestampFrom, timestampTo);
        List<PaiSample> ret = new ArrayList<>(allSamples.size());
        for (XiaomiDailySummarySample sample : allSamples) {
            ret.add(new XiaomiPaiSample(sample));
        }
        return ret;
    }

    @Override // id.icapps.savera.devices.TimeSampleProvider
    public void addSample(PaiSample timeSample) {
        throw new UnsupportedOperationException("This sample provider is read-only!");
    }

    @Override // id.icapps.savera.devices.TimeSampleProvider
    public void addSamples(List<PaiSample> timeSamples) {
        throw new UnsupportedOperationException("This sample provider is read-only!");
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // id.icapps.savera.devices.TimeSampleProvider
    public PaiSample createSample() {
        throw new UnsupportedOperationException("This sample provider is read-only!");
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // id.icapps.savera.devices.TimeSampleProvider
    public PaiSample getLatestSample() {
        XiaomiDailySummarySample sample = this.dailySummarySampleProvider.getLatestSample();
        if (sample != null) {
            return new XiaomiPaiSample(sample);
        }
        return null;
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // id.icapps.savera.devices.TimeSampleProvider
    public PaiSample getFirstSample() {
        XiaomiDailySummarySample sample = this.dailySummarySampleProvider.getFirstSample();
        if (sample != null) {
            return new XiaomiPaiSample(sample);
        }
        return null;
    }

    /* loaded from: classes11.dex */
    public static class XiaomiPaiSample implements PaiSample {
        private final int paiHigh;
        private final int paiLow;
        private final int paiModerate;
        private final int paiTotal;
        private final long timestamp;

        public XiaomiPaiSample(XiaomiDailySummarySample sample) {
            this.timestamp = sample.getTimestamp();
            this.paiLow = sample.getVitalityIncreaseLight().intValue();
            this.paiModerate = sample.getVitalityIncreaseModerate().intValue();
            this.paiHigh = sample.getVitalityIncreaseHigh().intValue();
            this.paiTotal = sample.getVitalityCurrent().intValue();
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
            return 0;
        }

        @Override // id.icapps.savera.model.PaiSample
        public int getTimeModerate() {
            return 0;
        }

        @Override // id.icapps.savera.model.PaiSample
        public int getTimeHigh() {
            return 0;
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
