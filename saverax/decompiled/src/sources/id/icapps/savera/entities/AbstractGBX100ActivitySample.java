package id.icapps.savera.entities;

/* loaded from: classes9.dex */
public abstract class AbstractGBX100ActivitySample extends AbstractActivitySample {
    public abstract int getCalories();

    @Override // id.icapps.savera.entities.AbstractActivitySample, id.icapps.savera.model.ActivitySample
    public abstract int getSteps();

    @Override // id.icapps.savera.entities.AbstractActivitySample, id.icapps.savera.model.ActivitySample
    public int getRawIntensity() {
        return getCalories();
    }
}
