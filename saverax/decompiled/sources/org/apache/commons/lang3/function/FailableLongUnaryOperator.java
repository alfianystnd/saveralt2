package org.apache.commons.lang3.function;

import java.lang.Throwable;
import org.apache.commons.lang3.function.FailableLongUnaryOperator;
import p010j$.util.Objects;

/* loaded from: classes19.dex */
public interface FailableLongUnaryOperator<E extends Throwable> {
    public static final FailableLongUnaryOperator NOP = new FailableLongUnaryOperator() { // from class: org.apache.commons.lang3.function.FailableLongUnaryOperator$$ExternalSyntheticLambda2
        @Override // org.apache.commons.lang3.function.FailableLongUnaryOperator
        public /* synthetic */ FailableLongUnaryOperator andThen(FailableLongUnaryOperator failableLongUnaryOperator) {
            return FailableLongUnaryOperator.CC.$default$andThen(this, failableLongUnaryOperator);
        }

        @Override // org.apache.commons.lang3.function.FailableLongUnaryOperator
        public final long applyAsLong(long j) {
            return FailableLongUnaryOperator.CC.lambda$static$0(j);
        }

        @Override // org.apache.commons.lang3.function.FailableLongUnaryOperator
        public /* synthetic */ FailableLongUnaryOperator compose(FailableLongUnaryOperator failableLongUnaryOperator) {
            return FailableLongUnaryOperator.CC.$default$compose(this, failableLongUnaryOperator);
        }
    };

    FailableLongUnaryOperator<E> andThen(FailableLongUnaryOperator<E> failableLongUnaryOperator);

    long applyAsLong(long j) throws Throwable;

    FailableLongUnaryOperator<E> compose(FailableLongUnaryOperator<E> failableLongUnaryOperator);

    /* renamed from: org.apache.commons.lang3.function.FailableLongUnaryOperator$-CC, reason: invalid class name */
    /* loaded from: classes19.dex */
    public final /* synthetic */ class CC {
        static {
            FailableLongUnaryOperator failableLongUnaryOperator = FailableLongUnaryOperator.NOP;
        }

        public static /* synthetic */ long lambda$static$0(long t) throws Throwable {
            return 0L;
        }

        public static <E extends Throwable> FailableLongUnaryOperator<E> identity() {
            return new FailableLongUnaryOperator() { // from class: org.apache.commons.lang3.function.FailableLongUnaryOperator$$ExternalSyntheticLambda0
                @Override // org.apache.commons.lang3.function.FailableLongUnaryOperator
                public /* synthetic */ FailableLongUnaryOperator andThen(FailableLongUnaryOperator failableLongUnaryOperator) {
                    return FailableLongUnaryOperator.CC.$default$andThen(this, failableLongUnaryOperator);
                }

                @Override // org.apache.commons.lang3.function.FailableLongUnaryOperator
                public final long applyAsLong(long j) {
                    return FailableLongUnaryOperator.CC.lambda$identity$1(j);
                }

                @Override // org.apache.commons.lang3.function.FailableLongUnaryOperator
                public /* synthetic */ FailableLongUnaryOperator compose(FailableLongUnaryOperator failableLongUnaryOperator) {
                    return FailableLongUnaryOperator.CC.$default$compose(this, failableLongUnaryOperator);
                }
            };
        }

        public static /* synthetic */ long lambda$identity$1(long t) throws Throwable {
            return t;
        }

        public static <E extends Throwable> FailableLongUnaryOperator<E> nop() {
            return FailableLongUnaryOperator.NOP;
        }

        public static FailableLongUnaryOperator $default$andThen(final FailableLongUnaryOperator _this, final FailableLongUnaryOperator failableLongUnaryOperator) {
            Objects.requireNonNull(failableLongUnaryOperator);
            return new FailableLongUnaryOperator() { // from class: org.apache.commons.lang3.function.FailableLongUnaryOperator$$ExternalSyntheticLambda1
                @Override // org.apache.commons.lang3.function.FailableLongUnaryOperator
                public /* synthetic */ FailableLongUnaryOperator andThen(FailableLongUnaryOperator failableLongUnaryOperator2) {
                    return FailableLongUnaryOperator.CC.$default$andThen(this, failableLongUnaryOperator2);
                }

                @Override // org.apache.commons.lang3.function.FailableLongUnaryOperator
                public final long applyAsLong(long j) {
                    long applyAsLong;
                    applyAsLong = failableLongUnaryOperator.applyAsLong(FailableLongUnaryOperator.this.applyAsLong(j));
                    return applyAsLong;
                }

                @Override // org.apache.commons.lang3.function.FailableLongUnaryOperator
                public /* synthetic */ FailableLongUnaryOperator compose(FailableLongUnaryOperator failableLongUnaryOperator2) {
                    return FailableLongUnaryOperator.CC.$default$compose(this, failableLongUnaryOperator2);
                }
            };
        }

        public static FailableLongUnaryOperator $default$compose(final FailableLongUnaryOperator _this, final FailableLongUnaryOperator failableLongUnaryOperator) {
            Objects.requireNonNull(failableLongUnaryOperator);
            return new FailableLongUnaryOperator() { // from class: org.apache.commons.lang3.function.FailableLongUnaryOperator$$ExternalSyntheticLambda3
                @Override // org.apache.commons.lang3.function.FailableLongUnaryOperator
                public /* synthetic */ FailableLongUnaryOperator andThen(FailableLongUnaryOperator failableLongUnaryOperator2) {
                    return FailableLongUnaryOperator.CC.$default$andThen(this, failableLongUnaryOperator2);
                }

                @Override // org.apache.commons.lang3.function.FailableLongUnaryOperator
                public final long applyAsLong(long j) {
                    long applyAsLong;
                    applyAsLong = FailableLongUnaryOperator.this.applyAsLong(failableLongUnaryOperator.applyAsLong(j));
                    return applyAsLong;
                }

                @Override // org.apache.commons.lang3.function.FailableLongUnaryOperator
                public /* synthetic */ FailableLongUnaryOperator compose(FailableLongUnaryOperator failableLongUnaryOperator2) {
                    return FailableLongUnaryOperator.CC.$default$compose(this, failableLongUnaryOperator2);
                }
            };
        }
    }
}
