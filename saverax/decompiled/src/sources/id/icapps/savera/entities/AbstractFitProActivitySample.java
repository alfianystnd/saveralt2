package id.icapps.savera.entities;

/* loaded from: classes9.dex */
public abstract class AbstractFitProActivitySample extends AbstractActivitySample {
    @Override // id.icapps.savera.entities.AbstractActivitySample, id.icapps.savera.model.ActivitySample
    public abstract int getSteps();

    @Override // id.icapps.savera.entities.AbstractActivitySample, id.icapps.savera.model.ActivitySample
    public int getRawIntensity() {
        return getSteps();
    }

    @Override // id.icapps.savera.entities.AbstractActivitySample
    public void setTimestamp(int timestamp) {
    }

    @Override // id.icapps.savera.entities.AbstractActivitySample
    public void setUserId(long userId) {
    }

    @Override // id.icapps.savera.entities.AbstractActivitySample
    public void setDeviceId(long deviceId) {
    }

    @Override // id.icapps.savera.entities.AbstractActivitySample
    public long getDeviceId() {
        return 0L;
    }

    @Override // id.icapps.savera.entities.AbstractActivitySample
    public long getUserId() {
        return 0L;
    }

    @Override // id.icapps.savera.model.TimeStamped
    public int getTimestamp() {
        return 0;
    }
}
