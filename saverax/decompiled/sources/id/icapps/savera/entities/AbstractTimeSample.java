package id.icapps.savera.entities;

import id.icapps.savera.model.TimeSample;
import id.icapps.savera.util.DateTimeUtils;

/* loaded from: classes9.dex */
public abstract class AbstractTimeSample implements TimeSample {
    public abstract long getDeviceId();

    public abstract long getUserId();

    public abstract void setDeviceId(long j);

    public abstract void setTimestamp(long j);

    public abstract void setUserId(long j);

    public String toString() {
        return getClass().getSimpleName() + "{timestamp=" + DateTimeUtils.formatDateTime(DateTimeUtils.parseTimestampMillis(getTimestamp())) + ", userId=" + getUserId() + ", deviceId=" + getDeviceId() + "}";
    }
}
