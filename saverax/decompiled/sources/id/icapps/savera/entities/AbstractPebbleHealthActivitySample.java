package id.icapps.savera.entities;

import id.icapps.savera.model.ActivityKind;

/* loaded from: classes9.dex */
public abstract class AbstractPebbleHealthActivitySample extends AbstractActivitySample {
    private transient int rawActivityKind = ActivityKind.UNKNOWN.getCode();

    public abstract byte[] getRawPebbleHealthData();

    @Override // id.icapps.savera.entities.AbstractActivitySample, id.icapps.savera.model.ActivitySample
    public int getRawKind() {
        return this.rawActivityKind;
    }

    @Override // id.icapps.savera.entities.AbstractActivitySample
    public void setRawKind(int kind) {
        this.rawActivityKind = kind;
    }
}
