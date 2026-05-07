package id.icapps.savera.entities;

import ch.qos.logback.core.CoreConstants;
import id.icapps.savera.devices.SampleProvider;
import id.icapps.savera.model.ActivityKind;
import id.icapps.savera.model.ActivitySample;
import id.icapps.savera.util.DateTimeUtils;

/* loaded from: classes9.dex */
public abstract class AbstractActivitySample implements ActivitySample {
    private SampleProvider<?> mProvider;

    public abstract long getDeviceId();

    public abstract long getUserId();

    public abstract void setDeviceId(long j);

    public abstract void setTimestamp(int i);

    public abstract void setUserId(long j);

    @Override // id.icapps.savera.model.ActivitySample
    public SampleProvider<?> getProvider() {
        return this.mProvider;
    }

    public void setProvider(SampleProvider<?> provider) {
        this.mProvider = provider;
    }

    @Override // id.icapps.savera.model.ActivitySample
    public ActivityKind getKind() {
        return getProvider().normalizeType(getRawKind());
    }

    @Override // id.icapps.savera.model.ActivitySample
    public int getRawKind() {
        return -1;
    }

    @Override // id.icapps.savera.model.ActivitySample
    public float getIntensity() {
        return getProvider().normalizeIntensity(getRawIntensity());
    }

    public void setRawKind(int kind) {
    }

    public void setRawIntensity(int intensity) {
    }

    public void setSteps(int steps) {
    }

    public void setDistanceCm(int distance) {
    }

    public void setActiveCalories(int activeCalories) {
    }

    @Override // id.icapps.savera.model.ActivitySample
    public void setHeartRate(int heartRate) {
    }

    @Override // id.icapps.savera.model.ActivitySample
    public int getHeartRate() {
        return -1;
    }

    @Override // id.icapps.savera.model.ActivitySample
    public int getRawIntensity() {
        return -1;
    }

    @Override // id.icapps.savera.model.ActivitySample
    public int getSteps() {
        return -1;
    }

    @Override // id.icapps.savera.model.ActivitySample
    public int getDistanceCm() {
        return -1;
    }

    @Override // id.icapps.savera.model.ActivitySample
    public int getActiveCalories() {
        return -1;
    }

    public String toString() {
        ActivityKind kind = getProvider() != null ? getKind() : ActivityKind.NOT_MEASURED;
        float intensity = getProvider() != null ? getIntensity() : -1.0f;
        return getClass().getSimpleName() + "{timestamp=" + DateTimeUtils.formatDateTime(DateTimeUtils.parseTimeStamp(getTimestamp())) + ", intensity=" + intensity + ", steps=" + getSteps() + ", distanceCm=" + getDistanceCm() + ", activeCalories=" + getActiveCalories() + ", heartRate=" + getHeartRate() + ", type=" + kind + ", userId=" + getUserId() + ", deviceId=" + getDeviceId() + CoreConstants.CURLY_RIGHT;
    }
}
