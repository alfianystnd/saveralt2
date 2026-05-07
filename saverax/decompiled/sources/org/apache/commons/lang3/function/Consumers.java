package org.apache.commons.lang3.function;

import java.util.function.Consumer;
import java.util.function.Function;
import p010j$.util.Objects;
import p010j$.util.function.Consumer$CC;
import p010j$.util.function.Function$CC;

/* loaded from: classes19.dex */
public class Consumers {
    private static final Consumer NOP;

    static {
        final Function identity = Function$CC.identity();
        Objects.requireNonNull(identity);
        NOP = new Consumer() { // from class: org.apache.commons.lang3.function.Consumers$$ExternalSyntheticLambda0
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                Function.this.apply(obj);
            }

            @Override // java.util.function.Consumer
            public /* synthetic */ Consumer andThen(Consumer consumer) {
                return Consumer$CC.$default$andThen(this, consumer);
            }
        };
    }

    public static <T> void accept(Consumer<T> consumer, T object) {
        if (consumer != null) {
            consumer.accept(object);
        }
    }

    public static <T> Consumer<T> nop() {
        return NOP;
    }

    private Consumers() {
    }
}
