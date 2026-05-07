package id.icapps.savera.entities;

import id.icapps.savera.model.WeightSample;
import id.icapps.savera.util.DateTimeUtils;

/* loaded from: classes9.dex */
public abstract class AbstractWeightSample extends AbstractTimeSample implements WeightSample {
    @Override // id.icapps.savera.entities.AbstractTimeSample
    public String toString() {
        return getClass().getSimpleName() + "{timestamp=" + DateTimeUtils.formatDateTime(DateTimeUtils.parseTimestampMillis(getTimestamp())) + ", weightKg=" + getWeightKg() + ", userId=" + getUserId() + ", deviceId=" + getDeviceId() + "}";
    }
}
