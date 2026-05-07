package id.icapps.savera.entities;

import id.icapps.savera.model.PaiSample;
import id.icapps.savera.util.DateTimeUtils;

/* loaded from: classes9.dex */
public abstract class AbstractPaiSample extends AbstractTimeSample implements PaiSample {
    @Override // id.icapps.savera.entities.AbstractTimeSample
    public String toString() {
        return getClass().getSimpleName() + "{timestamp=" + DateTimeUtils.formatDateTime(DateTimeUtils.parseTimestampMillis(getTimestamp())) + ", paiLow=" + getPaiLow() + ", paiModerate=" + getPaiModerate() + ", paiHigh=" + getPaiHigh() + ", timeLow=" + getTimeLow() + ", timeModerate=" + getTimeModerate() + ", timeHigh=" + getTimeHigh() + ", paiToday=" + getPaiToday() + ", paiTotal=" + getPaiTotal() + ", userId=" + getUserId() + ", deviceId=" + getDeviceId() + "}";
    }
}
