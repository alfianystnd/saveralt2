package co.nstant.in.cbor.model;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;

/* loaded from: classes.dex */
public class Map extends ChunkableDataItem {
    private final List<DataItem> keys;
    private final LinkedHashMap<DataItem, DataItem> map;

    @Override // co.nstant.in.cbor.model.ChunkableDataItem
    public /* bridge */ /* synthetic */ boolean isChunked() {
        return super.isChunked();
    }

    @Override // co.nstant.in.cbor.model.ChunkableDataItem
    public /* bridge */ /* synthetic */ ChunkableDataItem setChunked(boolean z) {
        return super.setChunked(z);
    }

    public Map() {
        super(MajorType.MAP);
        this.keys = new LinkedList();
        this.map = new LinkedHashMap<>();
    }

    public Map(int initialCapacity) {
        super(MajorType.MAP);
        this.keys = new LinkedList();
        this.map = new LinkedHashMap<>(initialCapacity);
    }

    public Map put(DataItem key, DataItem value) {
        if (this.map.put(key, value) == null) {
            this.keys.add(key);
        }
        return this;
    }

    public DataItem get(DataItem key) {
        return this.map.get(key);
    }

    public DataItem remove(DataItem key) {
        this.keys.remove(key);
        return this.map.remove(key);
    }

    public Collection<DataItem> getKeys() {
        return this.keys;
    }

    public Collection<DataItem> getValues() {
        return this.map.values();
    }

    @Override // co.nstant.in.cbor.model.ChunkableDataItem, co.nstant.in.cbor.model.DataItem
    public boolean equals(Object object) {
        if (!(object instanceof Map)) {
            return false;
        }
        Map other = (Map) object;
        return super.equals(object) && this.map.equals(other.map);
    }

    @Override // co.nstant.in.cbor.model.ChunkableDataItem, co.nstant.in.cbor.model.DataItem
    public int hashCode() {
        return super.hashCode() ^ this.map.hashCode();
    }

    public String toString() {
        StringBuilder stringBuilder = new StringBuilder();
        if (isChunked()) {
            stringBuilder.append("{_ ");
        } else {
            stringBuilder.append("{ ");
        }
        for (DataItem key : this.keys) {
            stringBuilder.append(key).append(": ").append(this.map.get(key)).append(", ");
        }
        if (stringBuilder.toString().endsWith(", ")) {
            stringBuilder.setLength(stringBuilder.length() - 2);
        }
        stringBuilder.append(" }");
        return stringBuilder.toString();
    }
}
