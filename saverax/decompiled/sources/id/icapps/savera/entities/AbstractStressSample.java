package id.icapps.savera.entities;

import id.icapps.savera.model.StressSample;
import id.icapps.savera.util.DateTimeUtils;

/* loaded from: classes9.dex */
public abstract class AbstractStressSample extends AbstractTimeSample implements StressSample {
    public int getTypeNum() {
        return StressSample.Type.UNKNOWN.getNum();
    }

    @Override // id.icapps.savera.model.StressSample
    public StressSample.Type getType() {
        return StressSample.Type.fromNum(getTypeNum());
    }

    @Override // id.icapps.savera.entities.AbstractTimeSample
    public String toString() {
        return getClass().getSimpleName() + "{timestamp=" + DateTimeUtils.formatDateTime(DateTimeUtils.parseTimestampMillis(getTimestamp())) + ", stress=" + getStress() + ", type=" + getType() + ", userId=" + getUserId() + ", deviceId=" + getDeviceId() + "}";
    }
}
