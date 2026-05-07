package co.nstant.in.cbor.model;

import java.util.Arrays;

/* loaded from: classes.dex */
public class ByteString extends ChunkableDataItem {
    private final byte[] bytes;

    @Override // co.nstant.in.cbor.model.ChunkableDataItem
    public /* bridge */ /* synthetic */ boolean isChunked() {
        return super.isChunked();
    }

    @Override // co.nstant.in.cbor.model.ChunkableDataItem
    public /* bridge */ /* synthetic */ ChunkableDataItem setChunked(boolean z) {
        return super.setChunked(z);
    }

    public ByteString(byte[] bytes) {
        super(MajorType.BYTE_STRING);
        if (bytes == null) {
            this.bytes = null;
        } else {
            this.bytes = bytes;
        }
    }

    public byte[] getBytes() {
        if (this.bytes == null) {
            return null;
        }
        return this.bytes;
    }

    @Override // co.nstant.in.cbor.model.ChunkableDataItem, co.nstant.in.cbor.model.DataItem
    public boolean equals(Object object) {
        if (!(object instanceof ByteString)) {
            return false;
        }
        ByteString other = (ByteString) object;
        return super.equals(object) && Arrays.equals(this.bytes, other.bytes);
    }

    @Override // co.nstant.in.cbor.model.ChunkableDataItem, co.nstant.in.cbor.model.DataItem
    public int hashCode() {
        return super.hashCode() ^ Arrays.hashCode(this.bytes);
    }
}
