package id.icapps.savera.entities;

/* loaded from: classes9.dex */
public abstract class AbstractColmiActivitySample extends AbstractActivitySample {
    private int rawIntensity = 0;

    public abstract int getCalories();

    @Override // id.icapps.savera.entities.AbstractActivitySample
    public void setRawIntensity(int rawIntensity) {
        this.rawIntensity = rawIntensity;
    }

    @Override // id.icapps.savera.entities.AbstractActivitySample, id.icapps.savera.model.ActivitySample
    public int getRawIntensity() {
        if (this.rawIntensity != 0) {
            return this.rawIntensity;
        }
        return getCalories();
    }
}
