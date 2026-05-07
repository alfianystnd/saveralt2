package org.apache.commons.lang3.builder;

@FunctionalInterface
/* loaded from: classes19.dex */
public interface Diffable<T> {
    DiffResult<T> diff(T t);
}
