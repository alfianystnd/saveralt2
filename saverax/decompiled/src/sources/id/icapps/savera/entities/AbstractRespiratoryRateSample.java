package id.icapps.savera.entities;

import id.icapps.savera.model.RespiratoryRateSample;
import id.icapps.savera.util.DateTimeUtils;

/* loaded from: classes9.dex */
public abstract class AbstractRespiratoryRateSample extends AbstractTimeSample implements RespiratoryRateSample {
    @Override // id.icapps.savera.entities.AbstractTimeSample
    public String toString() {
        return getClass().getSimpleName() + "{timestamp=" + DateTimeUtils.formatDateTime(DateTimeUtils.parseTimestampMillis(getTimestamp())) + ", respiratoryRate=" + getRespiratoryRate() + ", userId=" + getUserId() + ", deviceId=" + getDeviceId() + "}";
    }
}
