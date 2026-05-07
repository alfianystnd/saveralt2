package id.icapps.savera.devices.xiaomi;

import id.icapps.savera.devices.AbstractSampleToTimeSampleProvider;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.XiaomiActivitySample;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.Spo2Sample;

/* loaded from: classes11.dex */
public class XiaomiSpo2SampleProvider extends AbstractSampleToTimeSampleProvider<Spo2Sample, XiaomiActivitySample> {
    public XiaomiSpo2SampleProvider(GBDevice device, DaoSession session) {
        super(new XiaomiSampleProvider(device, session), device, session);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.devices.AbstractSampleToTimeSampleProvider
    public Spo2Sample convertSample(XiaomiActivitySample sample) {
        if (sample.getSpo2() == null || sample.getSpo2().intValue() == 0) {
            return null;
        }
        return new XiaomiSpo2Sample(sample.getTimestamp() * 1000, sample.getSpo2().intValue());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: classes11.dex */
    public static class XiaomiSpo2Sample implements Spo2Sample {
        private final int spo2;
        private final long timestamp;

        public XiaomiSpo2Sample(long timestamp, int spo2) {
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
