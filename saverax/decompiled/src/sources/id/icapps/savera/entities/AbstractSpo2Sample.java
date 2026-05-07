package id.icapps.savera.entities;

import id.icapps.savera.model.Spo2Sample;
import id.icapps.savera.util.DateTimeUtils;

/* loaded from: classes9.dex */
public abstract class AbstractSpo2Sample extends AbstractTimeSample implements Spo2Sample {
    public int getTypeNum() {
        return Spo2Sample.Type.UNKNOWN.getNum();
    }

    @Override // id.icapps.savera.model.Spo2Sample
    public Spo2Sample.Type getType() {
        return Spo2Sample.Type.fromNum(getTypeNum());
    }

    @Override // id.icapps.savera.entities.AbstractTimeSample
    public String toString() {
        return getClass().getSimpleName() + "{timestamp=" + DateTimeUtils.formatDateTime(DateTimeUtils.parseTimestampMillis(getTimestamp())) + ", spo2=" + getSpo2() + ", type=" + getType() + ", userId=" + getUserId() + ", deviceId=" + getDeviceId() + "}";
    }
}
