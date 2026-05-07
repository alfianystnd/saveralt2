package id.icapps.savera.entities;

import id.icapps.savera.model.HrvValueSample;
import id.icapps.savera.util.DateTimeUtils;

/* loaded from: classes9.dex */
public abstract class AbstractHrvValueSample extends AbstractTimeSample implements HrvValueSample {
    @Override // id.icapps.savera.entities.AbstractTimeSample
    public String toString() {
        return getClass().getSimpleName() + "{timestamp=" + DateTimeUtils.formatDateTime(DateTimeUtils.parseTimestampMillis(getTimestamp())) + ", value=" + getValue() + ", userId=" + getUserId() + ", deviceId=" + getDeviceId() + "}";
    }
}
