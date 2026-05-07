package org.apache.commons.lang3.function;

import java.lang.Throwable;
import java.util.function.Function;
import org.apache.commons.lang3.function.FailableConsumer;
import p010j$.util.Objects;
import p010j$.util.function.Function$CC;

@FunctionalInterface
/* loaded from: classes19.dex */
public interface FailableConsumer<T, E extends Throwable> {
    public static final FailableConsumer NOP;

    void accept(T t) throws Throwable;

    FailableConsumer<T, E> andThen(FailableConsumer<? super T, E> failableConsumer);

    static {
        final Function identity = Function$CC.identity();
        Objects.requireNonNull(identity);
        NOP = new FailableConsumer() { // from class: org.apache.commons.lang3.function.FailableConsumer$$ExternalSyntheticLambda0
            @Override // org.apache.commons.lang3.function.FailableConsumer
            public final void accept(Object obj) {
                Function.this.apply(obj);
            }

            @Override // org.apache.commons.lang3.function.FailableConsumer
            public /* synthetic */ FailableConsumer andThen(FailableConsumer failableConsumer) {
                return FailableConsumer.CC.$default$andThen(this, failableConsumer);
            }
        };
    }

    /* renamed from: org.apache.commons.lang3.function.FailableConsumer$-CC, reason: invalid class name */
    /* loaded from: classes19.dex */
    public final /* synthetic */ class CC {
        static {
            FailableConsumer failableConsumer = FailableConsumer.NOP;
        }

        public static <T, E extends Throwable> FailableConsumer<T, E> nop() {
            return FailableConsumer.NOP;
        }

        public static FailableConsumer $default$andThen(final FailableConsumer _this, final FailableConsumer failableConsumer) {
            Objects.requireNonNull(failableConsumer);
            return new FailableConsumer() { // from class: org.apache.commons.lang3.function.FailableConsumer$$ExternalSyntheticLambda1
                @Override // org.apache.commons.lang3.function.FailableConsumer
                public final void accept(Object obj) {
                    FailableConsumer.CC.$private$lambda$andThen$0(FailableConsumer.this, failableConsumer, obj);
                }

                @Override // org.apache.commons.lang3.function.FailableConsumer
                public /* synthetic */ FailableConsumer andThen(FailableConsumer failableConsumer2) {
                    return FailableConsumer.CC.$default$andThen(this, failableConsumer2);
                }
            };
        }

        public static /* synthetic */ void $private$lambda$andThen$0(FailableConsumer _this, FailableConsumer after, Object t) throws Throwable {
            _this.accept(t);
            after.accept(t);
        }
    }
}
