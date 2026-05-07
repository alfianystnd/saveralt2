package org.apache.commons.lang3.function;

import java.lang.Throwable;
import org.apache.commons.lang3.function.FailableLongPredicate;
import p010j$.util.Objects;

@FunctionalInterface
/* loaded from: classes19.dex */
public interface FailableLongPredicate<E extends Throwable> {
    public static final FailableLongPredicate FALSE = new FailableLongPredicate() { // from class: org.apache.commons.lang3.function.FailableLongPredicate$$ExternalSyntheticLambda3
        @Override // org.apache.commons.lang3.function.FailableLongPredicate
        public /* synthetic */ FailableLongPredicate and(FailableLongPredicate failableLongPredicate) {
            return FailableLongPredicate.CC.$default$and(this, failableLongPredicate);
        }

        @Override // org.apache.commons.lang3.function.FailableLongPredicate
        public /* synthetic */ FailableLongPredicate negate() {
            return FailableLongPredicate.CC.$default$negate(this);
        }

        @Override // org.apache.commons.lang3.function.FailableLongPredicate
        /* renamed from: or */
        public /* synthetic */ FailableLongPredicate mo923or(FailableLongPredicate failableLongPredicate) {
            return FailableLongPredicate.CC.$default$or(this, failableLongPredicate);
        }

        @Override // org.apache.commons.lang3.function.FailableLongPredicate
        public final boolean test(long j) {
            return FailableLongPredicate.CC.lambda$static$0(j);
        }
    };
    public static final FailableLongPredicate TRUE = new FailableLongPredicate() { // from class: org.apache.commons.lang3.function.FailableLongPredicate$$ExternalSyntheticLambda4
        @Override // org.apache.commons.lang3.function.FailableLongPredicate
        public /* synthetic */ FailableLongPredicate and(FailableLongPredicate failableLongPredicate) {
            return FailableLongPredicate.CC.$default$and(this, failableLongPredicate);
        }

        @Override // org.apache.commons.lang3.function.FailableLongPredicate
        public /* synthetic */ FailableLongPredicate negate() {
            return FailableLongPredicate.CC.$default$negate(this);
        }

        @Override // org.apache.commons.lang3.function.FailableLongPredicate
        /* renamed from: or */
        public /* synthetic */ FailableLongPredicate mo923or(FailableLongPredicate failableLongPredicate) {
            return FailableLongPredicate.CC.$default$or(this, failableLongPredicate);
        }

        @Override // org.apache.commons.lang3.function.FailableLongPredicate
        public final boolean test(long j) {
            return FailableLongPredicate.CC.lambda$static$1(j);
        }
    };

    FailableLongPredicate<E> and(FailableLongPredicate<E> failableLongPredicate);

    FailableLongPredicate<E> negate();

    /* renamed from: or */
    FailableLongPredicate<E> mo923or(FailableLongPredicate<E> failableLongPredicate);

    boolean test(long j) throws Throwable;

    /* renamed from: org.apache.commons.lang3.function.FailableLongPredicate$-CC, reason: invalid class name */
    /* loaded from: classes19.dex */
    public final /* synthetic */ class CC {
        static {
            FailableLongPredicate failableLongPredicate = FailableLongPredicate.FALSE;
        }

        public static /* synthetic */ boolean lambda$static$0(long t) throws Throwable {
            return false;
        }

        public static /* synthetic */ boolean lambda$static$1(long t) throws Throwable {
            return true;
        }

        public static <E extends Throwable> FailableLongPredicate<E> falsePredicate() {
            return FailableLongPredicate.FALSE;
        }

        public static <E extends Throwable> FailableLongPredicate<E> truePredicate() {
            return FailableLongPredicate.TRUE;
        }

        public static FailableLongPredicate $default$and(final FailableLongPredicate _this, final FailableLongPredicate failableLongPredicate) {
            Objects.requireNonNull(failableLongPredicate);
            return new FailableLongPredicate() { // from class: org.apache.commons.lang3.function.FailableLongPredicate$$ExternalSyntheticLambda0
                @Override // org.apache.commons.lang3.function.FailableLongPredicate
                public /* synthetic */ FailableLongPredicate and(FailableLongPredicate failableLongPredicate2) {
                    return FailableLongPredicate.CC.$default$and(this, failableLongPredicate2);
                }

                @Override // org.apache.commons.lang3.function.FailableLongPredicate
                public /* synthetic */ FailableLongPredicate negate() {
                    return FailableLongPredicate.CC.$default$negate(this);
                }

                @Override // org.apache.commons.lang3.function.FailableLongPredicate
                /* renamed from: or */
                public /* synthetic */ FailableLongPredicate mo923or(FailableLongPredicate failableLongPredicate2) {
                    return FailableLongPredicate.CC.$default$or(this, failableLongPredicate2);
                }

                @Override // org.apache.commons.lang3.function.FailableLongPredicate
                public final boolean test(long j) {
                    return FailableLongPredicate.CC.$private$lambda$and$2(FailableLongPredicate.this, failableLongPredicate, j);
                }
            };
        }

        public static /* synthetic */ boolean $private$lambda$and$2(FailableLongPredicate _this, FailableLongPredicate other, long t) throws Throwable {
            return _this.test(t) && other.test(t);
        }

        public static FailableLongPredicate $default$negate(final FailableLongPredicate _this) {
            return new FailableLongPredicate() { // from class: org.apache.commons.lang3.function.FailableLongPredicate$$ExternalSyntheticLambda1
                @Override // org.apache.commons.lang3.function.FailableLongPredicate
                public /* synthetic */ FailableLongPredicate and(FailableLongPredicate failableLongPredicate) {
                    return FailableLongPredicate.CC.$default$and(this, failableLongPredicate);
                }

                @Override // org.apache.commons.lang3.function.FailableLongPredicate
                public /* synthetic */ FailableLongPredicate negate() {
                    return FailableLongPredicate.CC.$default$negate(this);
                }

                @Override // org.apache.commons.lang3.function.FailableLongPredicate
                /* renamed from: or */
                public /* synthetic */ FailableLongPredicate mo923or(FailableLongPredicate failableLongPredicate) {
                    return FailableLongPredicate.CC.$default$or(this, failableLongPredicate);
                }

                @Override // org.apache.commons.lang3.function.FailableLongPredicate
                public final boolean test(long j) {
                    return FailableLongPredicate.CC.$private$lambda$negate$3(FailableLongPredicate.this, j);
                }
            };
        }

        public static /* synthetic */ boolean $private$lambda$negate$3(FailableLongPredicate _this, long t) throws Throwable {
            return !_this.test(t);
        }

        public static FailableLongPredicate $default$or(final FailableLongPredicate _this, final FailableLongPredicate failableLongPredicate) {
            Objects.requireNonNull(failableLongPredicate);
            return new FailableLongPredicate() { // from class: org.apache.commons.lang3.function.FailableLongPredicate$$ExternalSyntheticLambda2
                @Override // org.apache.commons.lang3.function.FailableLongPredicate
                public /* synthetic */ FailableLongPredicate and(FailableLongPredicate failableLongPredicate2) {
                    return FailableLongPredicate.CC.$default$and(this, failableLongPredicate2);
                }

                @Override // org.apache.commons.lang3.function.FailableLongPredicate
                public /* synthetic */ FailableLongPredicate negate() {
                    return FailableLongPredicate.CC.$default$negate(this);
                }

                @Override // org.apache.commons.lang3.function.FailableLongPredicate
                /* renamed from: or */
                public /* synthetic */ FailableLongPredicate mo923or(FailableLongPredicate failableLongPredicate2) {
                    return FailableLongPredicate.CC.$default$or(this, failableLongPredicate2);
                }

                @Override // org.apache.commons.lang3.function.FailableLongPredicate
                public final boolean test(long j) {
                    return FailableLongPredicate.CC.$private$lambda$or$4(FailableLongPredicate.this, failableLongPredicate, j);
                }
            };
        }

        public static /* synthetic */ boolean $private$lambda$or$4(FailableLongPredicate _this, FailableLongPredicate other, long t) throws Throwable {
            return _this.test(t) || other.test(t);
        }
    }
}
