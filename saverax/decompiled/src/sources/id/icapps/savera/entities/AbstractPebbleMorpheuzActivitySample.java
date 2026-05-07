package id.icapps.savera.entities;

import id.icapps.savera.model.ActivityKind;

/* loaded from: classes9.dex */
public abstract class AbstractPebbleMorpheuzActivitySample extends AbstractActivitySample {
    @Override // id.icapps.savera.entities.AbstractActivitySample, id.icapps.savera.model.ActivitySample
    public ActivityKind getKind() {
        int rawIntensity = getRawIntensity();
        if (rawIntensity <= 120) {
            return ActivityKind.DEEP_SLEEP;
        }
        if (rawIntensity <= 1000) {
            return ActivityKind.LIGHT_SLEEP;
        }
        return ActivityKind.ACTIVITY;
    }
}
