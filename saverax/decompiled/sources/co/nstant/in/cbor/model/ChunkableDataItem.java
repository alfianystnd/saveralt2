package co.nstant.in.cbor.model;

import p010j$.util.Objects;

/* JADX INFO: Access modifiers changed from: package-private */
/* loaded from: classes.dex */
public class ChunkableDataItem extends DataItem {
    private boolean chunked;

    /* JADX INFO: Access modifiers changed from: protected */
    public ChunkableDataItem(MajorType majorType) {
        super(majorType);
        this.chunked = false;
    }

    public boolean isChunked() {
        return this.chunked;
    }

    public ChunkableDataItem setChunked(boolean chunked) {
        this.chunked = chunked;
        return this;
    }

    @Override // co.nstant.in.cbor.model.DataItem
    public boolean equals(Object object) {
        if (!(object instanceof ChunkableDataItem)) {
            return false;
        }
        ChunkableDataItem other = (ChunkableDataItem) object;
        return super.equals(object) && this.chunked == other.chunked;
    }

    @Override // co.nstant.in.cbor.model.DataItem
    public int hashCode() {
        return super.hashCode() ^ Objects.hashCode(Boolean.valueOf(this.chunked));
    }
}
