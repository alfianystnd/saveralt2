package co.nstant.in.cbor.builder;

import co.nstant.in.cbor.builder.AbstractBuilder;
import co.nstant.in.cbor.model.SimpleValue;

/* loaded from: classes.dex */
public class UnicodeStringBuilder<T extends AbstractBuilder<?>> extends AbstractBuilder<T> {
    public UnicodeStringBuilder(T parent) {
        super(parent);
    }

    /* JADX WARN: Multi-variable type inference failed */
    public UnicodeStringBuilder<T> add(String string) {
        ((AbstractBuilder) getParent()).addChunk(convert(string));
        return this;
    }

    /* JADX WARN: Multi-variable type inference failed */
    public T end() {
        ((AbstractBuilder) getParent()).addChunk(SimpleValue.BREAK);
        return (T) getParent();
    }
}
