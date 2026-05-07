package co.nstant.in.cbor.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/* loaded from: classes.dex */
public class Array extends ChunkableDataItem {
    private final ArrayList<DataItem> objects;

    @Override // co.nstant.in.cbor.model.ChunkableDataItem
    public /* bridge */ /* synthetic */ boolean isChunked() {
        return super.isChunked();
    }

    @Override // co.nstant.in.cbor.model.ChunkableDataItem
    public /* bridge */ /* synthetic */ ChunkableDataItem setChunked(boolean z) {
        return super.setChunked(z);
    }

    public Array() {
        super(MajorType.ARRAY);
        this.objects = new ArrayList<>();
    }

    public Array(int initialCapacity) {
        super(MajorType.ARRAY);
        this.objects = new ArrayList<>(initialCapacity);
    }

    public Array add(DataItem object) {
        this.objects.add(object);
        return this;
    }

    public List<DataItem> getDataItems() {
        return this.objects;
    }

    @Override // co.nstant.in.cbor.model.ChunkableDataItem, co.nstant.in.cbor.model.DataItem
    public boolean equals(Object object) {
        if (!(object instanceof Array)) {
            return false;
        }
        Array other = (Array) object;
        return super.equals(object) && this.objects.equals(other.objects);
    }

    @Override // co.nstant.in.cbor.model.ChunkableDataItem, co.nstant.in.cbor.model.DataItem
    public int hashCode() {
        return super.hashCode() ^ this.objects.hashCode();
    }

    public String toString() {
        StringBuilder stringBuilder = new StringBuilder("[");
        if (isChunked()) {
            stringBuilder.append("_ ");
        }
        stringBuilder.append(Arrays.toString(this.objects.toArray()).substring(1));
        return stringBuilder.toString();
    }

    public DataItem peekLast() {
        if (this.objects.isEmpty()) {
            return null;
        }
        return this.objects.get(this.objects.size() - 1);
    }
}
