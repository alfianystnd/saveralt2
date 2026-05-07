package id.icapps.savera.entities;

import id.icapps.savera.model.HeartRateSample;
import id.icapps.savera.util.DateTimeUtils;

/* loaded from: classes9.dex */
public abstract class AbstractHeartRateSample extends AbstractTimeSample implements HeartRateSample {
    @Override // id.icapps.savera.entities.AbstractTimeSample
    public String toString() {
        return getClass().getSimpleName() + "{timestamp=" + DateTimeUtils.formatDateTime(DateTimeUtils.parseTimestampMillis(getTimestamp())) + ", hr=" + getHeartRate() + ", userId=" + getUserId() + ", deviceId=" + getDeviceId() + "}";
    }
}
