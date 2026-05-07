package co.nstant.in.cbor.model;

import p010j$.util.Objects;

/* loaded from: classes.dex */
public class Special extends DataItem {
    public static final Special BREAK = new Special(SpecialType.BREAK);
    private final SpecialType specialType;

    /* JADX INFO: Access modifiers changed from: protected */
    public Special(SpecialType specialType) {
        super(MajorType.SPECIAL);
        this.specialType = (SpecialType) Objects.requireNonNull(specialType);
    }

    public SpecialType getSpecialType() {
        return this.specialType;
    }

    @Override // co.nstant.in.cbor.model.DataItem
    public boolean equals(Object object) {
        if (!(object instanceof Special)) {
            return false;
        }
        Special other = (Special) object;
        return super.equals(object) && this.specialType == other.specialType;
    }

    @Override // co.nstant.in.cbor.model.DataItem
    public int hashCode() {
        return super.hashCode() ^ Objects.hashCode(this.specialType);
    }

    public String toString() {
        return this.specialType.name();
    }
}
