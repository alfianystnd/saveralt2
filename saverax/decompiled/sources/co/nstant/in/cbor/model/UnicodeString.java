package co.nstant.in.cbor.model;

import id.icapps.savera.BuildConfig;

/* loaded from: classes.dex */
public class UnicodeString extends ChunkableDataItem {
    private final String string;

    @Override // co.nstant.in.cbor.model.ChunkableDataItem
    public /* bridge */ /* synthetic */ boolean isChunked() {
        return super.isChunked();
    }

    @Override // co.nstant.in.cbor.model.ChunkableDataItem
    public /* bridge */ /* synthetic */ ChunkableDataItem setChunked(boolean z) {
        return super.setChunked(z);
    }

    public UnicodeString(String string) {
        super(MajorType.UNICODE_STRING);
        this.string = string;
    }

    public String toString() {
        if (this.string == null) {
            return BuildConfig.GIT_HASH_SHORT;
        }
        return this.string;
    }

    public String getString() {
        return this.string;
    }

    @Override // co.nstant.in.cbor.model.ChunkableDataItem, co.nstant.in.cbor.model.DataItem
    public boolean equals(Object object) {
        if (!(object instanceof UnicodeString) || !super.equals(object)) {
            return false;
        }
        UnicodeString other = (UnicodeString) object;
        if (this.string == null) {
            return other.string == null;
        }
        return this.string.equals(other.string);
    }

    @Override // co.nstant.in.cbor.model.ChunkableDataItem, co.nstant.in.cbor.model.DataItem
    public int hashCode() {
        if (this.string == null) {
            return 0;
        }
        int hash = super.hashCode();
        return hash + this.string.hashCode();
    }
}
