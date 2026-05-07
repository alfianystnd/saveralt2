package org.apache.commons.lang3.function;

import org.apache.commons.lang3.function.TriConsumer;
import p010j$.util.Objects;

@FunctionalInterface
/* loaded from: classes19.dex */
public interface TriConsumer<T, U, V> {
    void accept(T t, U u, V v);

    TriConsumer<T, U, V> andThen(TriConsumer<? super T, ? super U, ? super V> triConsumer);

    /* renamed from: org.apache.commons.lang3.function.TriConsumer$-CC, reason: invalid class name */
    /* loaded from: classes19.dex */
    public final /* synthetic */ class CC {
        public static TriConsumer $default$andThen(final TriConsumer _this, final TriConsumer triConsumer) {
            Objects.requireNonNull(triConsumer);
            return new TriConsumer() { // from class: org.apache.commons.lang3.function.TriConsumer$$ExternalSyntheticLambda0
                @Override // org.apache.commons.lang3.function.TriConsumer
                public final void accept(Object obj, Object obj2, Object obj3) {
                    TriConsumer.CC.$private$lambda$andThen$0(TriConsumer.this, triConsumer, obj, obj2, obj3);
                }

                @Override // org.apache.commons.lang3.function.TriConsumer
                public /* synthetic */ TriConsumer andThen(TriConsumer triConsumer2) {
                    return TriConsumer.CC.$default$andThen(this, triConsumer2);
                }
            };
        }

        public static /* synthetic */ void $private$lambda$andThen$0(TriConsumer _this, TriConsumer after, Object t, Object u, Object v) {
            _this.accept(t, u, v);
            after.accept(t, u, v);
        }
    }
}
