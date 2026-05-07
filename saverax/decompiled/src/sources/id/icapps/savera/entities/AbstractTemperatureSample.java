package id.icapps.savera.entities;

import id.icapps.savera.model.TemperatureSample;
import id.icapps.savera.util.DateTimeUtils;

/* loaded from: classes9.dex */
public abstract class AbstractTemperatureSample extends AbstractTimeSample implements TemperatureSample {
    @Override // id.icapps.savera.entities.AbstractTimeSample
    public String toString() {
        return getClass().getSimpleName() + "{timestamp=" + DateTimeUtils.formatDateTime(DateTimeUtils.parseTimestampMillis(getTimestamp())) + ", temperature=" + getTemperature() + ", temperatureType=" + getTemperatureType() + ", userId=" + getUserId() + ", deviceId=" + getDeviceId() + "}";
    }
}
