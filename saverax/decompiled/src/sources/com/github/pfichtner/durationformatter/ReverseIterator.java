package com.github.pfichtner.durationformatter;

import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;

/* loaded from: classes.dex */
public final class ReverseIterator<T> implements Iterator<T> {
    private final ListIterator<T> delegate;

    public ReverseIterator(List<T> list) {
        this(list.listIterator(list.size()));
    }

    private ReverseIterator(ListIterator<T> delegate) {
        this.delegate = delegate;
    }

    @Override // java.util.Iterator
    public final boolean hasNext() {
        return this.delegate.hasPrevious();
    }

    @Override // java.util.Iterator
    public final T next() {
        return this.delegate.previous();
    }

    @Override // java.util.Iterator
    public final void remove() {
        this.delegate.remove();
    }
}
