package org.apache.commons.lang3.function;

import java.lang.Throwable;
import org.apache.commons.lang3.function.FailableBiConsumer;
import p010j$.util.Objects;

@FunctionalInterface
/* loaded from: classes19.dex */
public interface FailableBiConsumer<T, U, E extends Throwable> {
    public static final FailableBiConsumer NOP = new FailableBiConsumer() { // from class: org.apache.commons.lang3.function.FailableBiConsumer$$ExternalSyntheticLambda0
        @Override // org.apache.commons.lang3.function.FailableBiConsumer
        public final void accept(Object obj, Object obj2) {
            FailableBiConsumer.CC.lambda$static$0(obj, obj2);
        }

        @Override // org.apache.commons.lang3.function.FailableBiConsumer
        public /* synthetic */ FailableBiConsumer andThen(FailableBiConsumer failableBiConsumer) {
            return FailableBiConsumer.CC.$default$andThen(this, failableBiConsumer);
        }
    };

    void accept(T t, U u) throws Throwable;

    FailableBiConsumer<T, U, E> andThen(FailableBiConsumer<? super T, ? super U, E> failableBiConsumer);

    /* renamed from: org.apache.commons.lang3.function.FailableBiConsumer$-CC, reason: invalid class name */
    /* loaded from: classes19.dex */
    public final /* synthetic */ class CC {
        static {
            FailableBiConsumer failableBiConsumer = FailableBiConsumer.NOP;
        }

        public static /* synthetic */ void lambda$static$0(Object t, Object u) throws Throwable {
        }

        public static <T, U, E extends Throwable> FailableBiConsumer<T, U, E> nop() {
            return FailableBiConsumer.NOP;
        }

        public static FailableBiConsumer $default$andThen(final FailableBiConsumer _this, final FailableBiConsumer failableBiConsumer) {
            Objects.requireNonNull(failableBiConsumer);
            return new FailableBiConsumer() { // from class: org.apache.commons.lang3.function.FailableBiConsumer$$ExternalSyntheticLambda1
                @Override // org.apache.commons.lang3.function.FailableBiConsumer
                public final void accept(Object obj, Object obj2) {
                    FailableBiConsumer.CC.$private$lambda$andThen$1(FailableBiConsumer.this, failableBiConsumer, obj, obj2);
                }

                @Override // org.apache.commons.lang3.function.FailableBiConsumer
                public /* synthetic */ FailableBiConsumer andThen(FailableBiConsumer failableBiConsumer2) {
                    return FailableBiConsumer.CC.$default$andThen(this, failableBiConsumer2);
                }
            };
        }

        public static /* synthetic */ void $private$lambda$andThen$1(FailableBiConsumer _this, FailableBiConsumer after, Object t, Object u) throws Throwable {
            _this.accept(t, u);
            after.accept(t, u);
        }
    }
}
