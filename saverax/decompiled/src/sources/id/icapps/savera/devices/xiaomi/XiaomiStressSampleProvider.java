package id.icapps.savera.devices.xiaomi;

import id.icapps.savera.devices.AbstractSampleToTimeSampleProvider;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.XiaomiActivitySample;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.StressSample;

/* loaded from: classes11.dex */
public class XiaomiStressSampleProvider extends AbstractSampleToTimeSampleProvider<StressSample, XiaomiActivitySample> {
    public XiaomiStressSampleProvider(GBDevice device, DaoSession session) {
        super(new XiaomiSampleProvider(device, session), device, session);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.devices.AbstractSampleToTimeSampleProvider
    public StressSample convertSample(XiaomiActivitySample sample) {
        if (sample.getStress() == null || sample.getStress().intValue() == 0) {
            return null;
        }
        return new XiaomiStressSample(sample.getTimestamp() * 1000, sample.getStress().intValue());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: classes11.dex */
    public static class XiaomiStressSample implements StressSample {
        private final int stress;
        private final long timestamp;

        public XiaomiStressSample(long timestamp, int stress) {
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
