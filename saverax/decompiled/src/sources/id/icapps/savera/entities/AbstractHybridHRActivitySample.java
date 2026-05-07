package id.icapps.savera.entities;

/* loaded from: classes9.dex */
public abstract class AbstractHybridHRActivitySample extends AbstractActivitySample {
    public abstract int getCalories();

    public abstract byte getWear_type();

    @Override // id.icapps.savera.entities.AbstractActivitySample, id.icapps.savera.model.ActivitySample
    public int getRawKind() {
        return getWear_type();
    }

    @Override // id.icapps.savera.entities.AbstractActivitySample, id.icapps.savera.model.ActivitySample
    public int getRawIntensity() {
        return getSteps();
    }

    @Override // id.icapps.savera.entities.AbstractActivitySample
    public void setUserId(long userId) {
    }

    @Override // id.icapps.savera.entities.AbstractActivitySample
    public long getUserId() {
        return 0L;
    }
}
