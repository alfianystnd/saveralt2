package co.nstant.in.cbor.builder;

import co.nstant.in.cbor.builder.AbstractBuilder;
import co.nstant.in.cbor.model.SimpleValue;

/* loaded from: classes.dex */
public class ByteStringBuilder<T extends AbstractBuilder<?>> extends AbstractBuilder<T> {
    public ByteStringBuilder(T parent) {
        super(parent);
    }

    /* JADX WARN: Multi-variable type inference failed */
    public ByteStringBuilder<T> add(byte[] bytes) {
        ((AbstractBuilder) getParent()).addChunk(convert(bytes));
        return this;
    }

    /* JADX WARN: Multi-variable type inference failed */
    public T end() {
        ((AbstractBuilder) getParent()).addChunk(SimpleValue.BREAK);
        return (T) getParent();
    }
}
