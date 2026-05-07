package org.apache.commons.lang3.concurrent;

import java.util.Collection;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import org.apache.commons.lang3.concurrent.UncheckedFuture;
import p010j$.util.Collection;
import p010j$.util.function.Function$CC;
import p010j$.util.stream.Collectors;
import p010j$.util.stream.Stream;

/* loaded from: classes19.dex */
public interface UncheckedFuture<V> extends Future<V> {
    @Override // java.util.concurrent.Future
    V get();

    @Override // java.util.concurrent.Future
    V get(long j, TimeUnit timeUnit);

    /* renamed from: org.apache.commons.lang3.concurrent.UncheckedFuture$-CC, reason: invalid class name */
    /* loaded from: classes19.dex */
    public final /* synthetic */ class CC {
        public static <T> Stream<UncheckedFuture<T>> map(Collection<Future<T>> futures) {
            return Collection.EL.stream(futures).map(new Function() { // from class: org.apache.commons.lang3.concurrent.UncheckedFuture$$ExternalSyntheticLambda0
                @Override // java.util.function.Function
                public /* synthetic */ Function andThen(Function function) {
                    return Function$CC.$default$andThen(this, function);
                }

                @Override // java.util.function.Function
                public final Object apply(Object obj) {
                    return UncheckedFuture.CC.m919on((Future) obj);
                }

                @Override // java.util.function.Function
                public /* synthetic */ Function compose(Function function) {
                    return Function$CC.$default$compose(this, function);
                }
            });
        }

        /* renamed from: on */
        public static <T> java.util.Collection<UncheckedFuture<T>> m918on(java.util.Collection<Future<T>> futures) {
            return (java.util.Collection) map(futures).collect(Collectors.toList());
        }

        /* renamed from: on */
        public static <T> UncheckedFuture<T> m919on(Future<T> future) {
            return new UncheckedFutureImpl(future);
        }
    }
}
