package id.icapps.savera.devices.xiaomi;

import id.icapps.savera.devices.TimeSampleProvider;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.XiaomiManualSample;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.TemperatureSample;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes11.dex */
public class XiaomiTemperatureSampleProvider implements TimeSampleProvider<TemperatureSample> {
    private final XiaomiManualSampleProvider manualSampleProvider;

    public XiaomiTemperatureSampleProvider(GBDevice device, DaoSession session) {
        this.manualSampleProvider = new XiaomiManualSampleProvider(device, session);
    }

    @Override // id.icapps.savera.devices.TimeSampleProvider
    public List<TemperatureSample> getAllSamples(long timestampFrom, long timestampTo) {
        List<XiaomiManualSample> manualSamples = this.manualSampleProvider.getAllSamples(timestampFrom, timestampTo);
        List<TemperatureSample> temperatureSamples = new ArrayList<>();
        for (XiaomiManualSample manualSample : manualSamples) {
            if (68 == manualSample.getType().intValue()) {
                temperatureSamples.add(new XiaomiTemperatureSample(manualSample));
            }
        }
        return temperatureSamples;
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
        XiaomiManualSample sample = this.manualSampleProvider.getLatestSample(68);
        if (sample != null) {
            return new XiaomiTemperatureSample(sample);
        }
        return null;
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // id.icapps.savera.devices.TimeSampleProvider
    public TemperatureSample getFirstSample() {
        XiaomiManualSample sample = this.manualSampleProvider.getFirstSample(68);
        if (sample != null) {
            return new XiaomiTemperatureSample(sample);
        }
        return null;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: classes11.dex */
    public static class XiaomiTemperatureSample implements TemperatureSample {
        private final float temperature;
        private final long timestamp;

        public XiaomiTemperatureSample(XiaomiManualSample sample) {
            this.timestamp = sample.getTimestamp();
            this.temperature = (sample.getValue().intValue() & 65535) / 100.0f;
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
