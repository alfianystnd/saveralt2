package co.nstant.in.cbor.builder;

import co.nstant.in.cbor.builder.MapBuilder;
import co.nstant.in.cbor.model.DataItem;

/* loaded from: classes.dex */
public class MapEntryBuilder<T extends MapBuilder<?>> extends AbstractBuilder<T> {
    private final DataItem key;

    public MapEntryBuilder(T parent, DataItem key) {
        super(parent);
        this.key = key;
    }

    public T value(boolean value) {
        return put(this.key, convert(value));
    }

    public T value(byte[] value) {
        return put(this.key, convert(value));
    }

    public T value(double value) {
        return put(this.key, convert(value));
    }

    public T value(String value) {
        return put(this.key, convert(value));
    }

    /* JADX WARN: Multi-variable type inference failed */
    private T put(DataItem key, DataItem value) {
        ((MapBuilder) getParent()).put(key, value);
        return (T) getParent();
    }

    public MapEntryBuilder<T> tagged(long tag) {
        DataItem item = this.key.getOuterTaggable();
        item.setTag(tag);
        return this;
    }
}
