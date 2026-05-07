package id.icapps.savera.entities;

import id.icapps.savera.model.HrvSummarySample;
import id.icapps.savera.util.DateTimeUtils;

/* loaded from: classes9.dex */
public abstract class AbstractHrvSummarySample extends AbstractTimeSample implements HrvSummarySample {
    public Integer getStatusNum() {
        return Integer.valueOf(HrvSummarySample.Status.NONE.getNum());
    }

    @Override // id.icapps.savera.model.HrvSummarySample
    public HrvSummarySample.Status getStatus() {
        return HrvSummarySample.Status.fromNum(getStatusNum().intValue());
    }

    @Override // id.icapps.savera.entities.AbstractTimeSample
    public String toString() {
        return getClass().getSimpleName() + "{timestamp=" + DateTimeUtils.formatDateTime(DateTimeUtils.parseTimestampMillis(getTimestamp())) + ", weeklyAverage=" + getWeeklyAverage() + ", lastNightAverage=" + getLastNightAverage() + ", lastNight5MinHigh=" + getLastNight5MinHigh() + ", baselineLowUpper=" + getBaselineLowUpper() + ", baselineBalancedLower=" + getBaselineBalancedLower() + ", baselineBalancedUpper=" + getBaselineBalancedUpper() + ", status=" + getStatus() + ", userId=" + getUserId() + ", deviceId=" + getDeviceId() + "}";
    }
}
