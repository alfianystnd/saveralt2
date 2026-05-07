package org.apache.commons.lang3.function;

import java.lang.Throwable;
import org.apache.commons.lang3.function.FailableDoubleConsumer;
import p010j$.util.Objects;

@FunctionalInterface
/* loaded from: classes19.dex */
public interface FailableDoubleConsumer<E extends Throwable> {
    public static final FailableDoubleConsumer NOP = new FailableDoubleConsumer() { // from class: org.apache.commons.lang3.function.FailableDoubleConsumer$$ExternalSyntheticLambda0
        @Override // org.apache.commons.lang3.function.FailableDoubleConsumer
        public final void accept(double d) {
            FailableDoubleConsumer.CC.lambda$static$0(d);
        }

        @Override // org.apache.commons.lang3.function.FailableDoubleConsumer
        public /* synthetic */ FailableDoubleConsumer andThen(FailableDoubleConsumer failableDoubleConsumer) {
            return FailableDoubleConsumer.CC.$default$andThen(this, failableDoubleConsumer);
        }
    };

    void accept(double d) throws Throwable;

    FailableDoubleConsumer<E> andThen(FailableDoubleConsumer<E> failableDoubleConsumer);

    /* renamed from: org.apache.commons.lang3.function.FailableDoubleConsumer$-CC, reason: invalid class name */
    /* loaded from: classes19.dex */
    public final /* synthetic */ class CC {
        static {
            FailableDoubleConsumer failableDoubleConsumer = FailableDoubleConsumer.NOP;
        }

        public static /* synthetic */ void lambda$static$0(double t) throws Throwable {
        }

        public static <E extends Throwable> FailableDoubleConsumer<E> nop() {
            return FailableDoubleConsumer.NOP;
        }

        public static FailableDoubleConsumer $default$andThen(final FailableDoubleConsumer _this, final FailableDoubleConsumer failableDoubleConsumer) {
            Objects.requireNonNull(failableDoubleConsumer);
            return new FailableDoubleConsumer() { // from class: org.apache.commons.lang3.function.FailableDoubleConsumer$$ExternalSyntheticLambda1
                @Override // org.apache.commons.lang3.function.FailableDoubleConsumer
                public final void accept(double d) {
                    FailableDoubleConsumer.CC.$private$lambda$andThen$1(FailableDoubleConsumer.this, failableDoubleConsumer, d);
                }

                @Override // org.apache.commons.lang3.function.FailableDoubleConsumer
                public /* synthetic */ FailableDoubleConsumer andThen(FailableDoubleConsumer failableDoubleConsumer2) {
                    return FailableDoubleConsumer.CC.$default$andThen(this, failableDoubleConsumer2);
                }
            };
        }

        public static /* synthetic */ void $private$lambda$andThen$1(FailableDoubleConsumer _this, FailableDoubleConsumer after, double t) throws Throwable {
            _this.accept(t);
            after.accept(t);
        }
    }
}
