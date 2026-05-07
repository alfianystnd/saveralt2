package co.nstant.in.cbor.model;

import java.math.BigInteger;
import p010j$.util.Objects;

/* loaded from: classes.dex */
public abstract class Number extends DataItem {
    private final BigInteger value;

    /* JADX INFO: Access modifiers changed from: protected */
    public Number(MajorType majorType, BigInteger value) {
        super(majorType);
        this.value = (BigInteger) Objects.requireNonNull(value);
    }

    public BigInteger getValue() {
        return this.value;
    }

    @Override // co.nstant.in.cbor.model.DataItem
    public boolean equals(Object object) {
        if (!(object instanceof Number)) {
            return false;
        }
        Number other = (Number) object;
        return super.equals(object) && this.value.equals(other.value);
    }

    @Override // co.nstant.in.cbor.model.DataItem
    public int hashCode() {
        return super.hashCode() ^ this.value.hashCode();
    }

    public String toString() {
        return this.value.toString();
    }
}
