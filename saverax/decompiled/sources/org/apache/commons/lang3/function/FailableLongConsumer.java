package org.apache.commons.lang3.function;

import java.lang.Throwable;
import org.apache.commons.lang3.function.FailableLongConsumer;
import p010j$.util.Objects;

@FunctionalInterface
/* loaded from: classes19.dex */
public interface FailableLongConsumer<E extends Throwable> {
    public static final FailableLongConsumer NOP = new FailableLongConsumer() { // from class: org.apache.commons.lang3.function.FailableLongConsumer$$ExternalSyntheticLambda0
        @Override // org.apache.commons.lang3.function.FailableLongConsumer
        public final void accept(long j) {
            FailableLongConsumer.CC.lambda$static$0(j);
        }

        @Override // org.apache.commons.lang3.function.FailableLongConsumer
        public /* synthetic */ FailableLongConsumer andThen(FailableLongConsumer failableLongConsumer) {
            return FailableLongConsumer.CC.$default$andThen(this, failableLongConsumer);
        }
    };

    void accept(long j) throws Throwable;

    FailableLongConsumer<E> andThen(FailableLongConsumer<E> failableLongConsumer);

    /* renamed from: org.apache.commons.lang3.function.FailableLongConsumer$-CC, reason: invalid class name */
    /* loaded from: classes19.dex */
    public final /* synthetic */ class CC {
        static {
            FailableLongConsumer failableLongConsumer = FailableLongConsumer.NOP;
        }

        public static /* synthetic */ void lambda$static$0(long t) throws Throwable {
        }

        public static <E extends Throwable> FailableLongConsumer<E> nop() {
            return FailableLongConsumer.NOP;
        }

        public static FailableLongConsumer $default$andThen(final FailableLongConsumer _this, final FailableLongConsumer failableLongConsumer) {
            Objects.requireNonNull(failableLongConsumer);
            return new FailableLongConsumer() { // from class: org.apache.commons.lang3.function.FailableLongConsumer$$ExternalSyntheticLambda1
                @Override // org.apache.commons.lang3.function.FailableLongConsumer
                public final void accept(long j) {
                    FailableLongConsumer.CC.$private$lambda$andThen$1(FailableLongConsumer.this, failableLongConsumer, j);
                }

                @Override // org.apache.commons.lang3.function.FailableLongConsumer
                public /* synthetic */ FailableLongConsumer andThen(FailableLongConsumer failableLongConsumer2) {
                    return FailableLongConsumer.CC.$default$andThen(this, failableLongConsumer2);
                }
            };
        }

        public static /* synthetic */ void $private$lambda$andThen$1(FailableLongConsumer _this, FailableLongConsumer after, long t) throws Throwable {
            _this.accept(t);
            after.accept(t);
        }
    }
}
