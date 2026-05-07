package co.nstant.in.cbor.model;

import p010j$.util.Objects;

/* loaded from: classes.dex */
public class AbstractFloat extends Special {
    private final float value;

    public AbstractFloat(SpecialType specialType, float value) {
        super(specialType);
        this.value = value;
    }

    public float getValue() {
        return this.value;
    }

    @Override // co.nstant.in.cbor.model.Special, co.nstant.in.cbor.model.DataItem
    public boolean equals(Object object) {
        if (!(object instanceof AbstractFloat)) {
            return false;
        }
        AbstractFloat other = (AbstractFloat) object;
        return super.equals(object) && this.value == other.value;
    }

    @Override // co.nstant.in.cbor.model.Special, co.nstant.in.cbor.model.DataItem
    public int hashCode() {
        return super.hashCode() ^ Objects.hashCode(Float.valueOf(this.value));
    }
}
