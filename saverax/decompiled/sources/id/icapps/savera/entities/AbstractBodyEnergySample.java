package id.icapps.savera.entities;

import id.icapps.savera.model.BodyEnergySample;
import id.icapps.savera.util.DateTimeUtils;

/* loaded from: classes9.dex */
public abstract class AbstractBodyEnergySample extends AbstractTimeSample implements BodyEnergySample {
    @Override // id.icapps.savera.entities.AbstractTimeSample
    public String toString() {
        return getClass().getSimpleName() + "{timestamp=" + DateTimeUtils.formatDateTime(DateTimeUtils.parseTimestampMillis(getTimestamp())) + ", energy=" + getEnergy() + ", userId=" + getUserId() + ", deviceId=" + getDeviceId() + "}";
    }
}
