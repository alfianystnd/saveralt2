package org.apache.commons.lang3.function;

import java.lang.Throwable;
import org.apache.commons.lang3.function.FailableIntPredicate;
import p010j$.util.Objects;

@FunctionalInterface
/* loaded from: classes19.dex */
public interface FailableIntPredicate<E extends Throwable> {
    public static final FailableIntPredicate FALSE = new FailableIntPredicate() { // from class: org.apache.commons.lang3.function.FailableIntPredicate$$ExternalSyntheticLambda1
        @Override // org.apache.commons.lang3.function.FailableIntPredicate
        public /* synthetic */ FailableIntPredicate and(FailableIntPredicate failableIntPredicate) {
            return FailableIntPredicate.CC.$default$and(this, failableIntPredicate);
        }

        @Override // org.apache.commons.lang3.function.FailableIntPredicate
        public /* synthetic */ FailableIntPredicate negate() {
            return FailableIntPredicate.CC.$default$negate(this);
        }

        @Override // org.apache.commons.lang3.function.FailableIntPredicate
        /* renamed from: or */
        public /* synthetic */ FailableIntPredicate mo922or(FailableIntPredicate failableIntPredicate) {
            return FailableIntPredicate.CC.$default$or(this, failableIntPredicate);
        }

        @Override // org.apache.commons.lang3.function.FailableIntPredicate
        public final boolean test(int i) {
            return FailableIntPredicate.CC.lambda$static$0(i);
        }
    };
    public static final FailableIntPredicate TRUE = new FailableIntPredicate() { // from class: org.apache.commons.lang3.function.FailableIntPredicate$$ExternalSyntheticLambda2
        @Override // org.apache.commons.lang3.function.FailableIntPredicate
        public /* synthetic */ FailableIntPredicate and(FailableIntPredicate failableIntPredicate) {
            return FailableIntPredicate.CC.$default$and(this, failableIntPredicate);
        }

        @Override // org.apache.commons.lang3.function.FailableIntPredicate
        public /* synthetic */ FailableIntPredicate negate() {
            return FailableIntPredicate.CC.$default$negate(this);
        }

        @Override // org.apache.commons.lang3.function.FailableIntPredicate
        /* renamed from: or */
        public /* synthetic */ FailableIntPredicate mo922or(FailableIntPredicate failableIntPredicate) {
            return FailableIntPredicate.CC.$default$or(this, failableIntPredicate);
        }

        @Override // org.apache.commons.lang3.function.FailableIntPredicate
        public final boolean test(int i) {
            return FailableIntPredicate.CC.lambda$static$1(i);
        }
    };

    FailableIntPredicate<E> and(FailableIntPredicate<E> failableIntPredicate);

    FailableIntPredicate<E> negate();

    /* renamed from: or */
    FailableIntPredicate<E> mo922or(FailableIntPredicate<E> failableIntPredicate);

    boolean test(int i) throws Throwable;

    /* renamed from: org.apache.commons.lang3.function.FailableIntPredicate$-CC, reason: invalid class name */
    /* loaded from: classes19.dex */
    public final /* synthetic */ class CC {
        static {
            FailableIntPredicate failableIntPredicate = FailableIntPredicate.FALSE;
        }

        public static /* synthetic */ boolean lambda$static$0(int t) throws Throwable {
            return false;
        }

        public static /* synthetic */ boolean lambda$static$1(int t) throws Throwable {
            return true;
        }

        public static <E extends Throwable> FailableIntPredicate<E> falsePredicate() {
            return FailableIntPredicate.FALSE;
        }

        public static <E extends Throwable> FailableIntPredicate<E> truePredicate() {
            return FailableIntPredicate.TRUE;
        }

        public static FailableIntPredicate $default$and(final FailableIntPredicate _this, final FailableIntPredicate failableIntPredicate) {
            Objects.requireNonNull(failableIntPredicate);
            return new FailableIntPredicate() { // from class: org.apache.commons.lang3.function.FailableIntPredicate$$ExternalSyntheticLambda0
                @Override // org.apache.commons.lang3.function.FailableIntPredicate
                public /* synthetic */ FailableIntPredicate and(FailableIntPredicate failableIntPredicate2) {
                    return FailableIntPredicate.CC.$default$and(this, failableIntPredicate2);
                }

                @Override // org.apache.commons.lang3.function.FailableIntPredicate
                public /* synthetic */ FailableIntPredicate negate() {
                    return FailableIntPredicate.CC.$default$negate(this);
                }

                @Override // org.apache.commons.lang3.function.FailableIntPredicate
                /* renamed from: or */
                public /* synthetic */ FailableIntPredicate mo922or(FailableIntPredicate failableIntPredicate2) {
                    return FailableIntPredicate.CC.$default$or(this, failableIntPredicate2);
                }

                @Override // org.apache.commons.lang3.function.FailableIntPredicate
                public final boolean test(int i) {
                    return FailableIntPredicate.CC.$private$lambda$and$2(FailableIntPredicate.this, failableIntPredicate, i);
                }
            };
        }

        public static /* synthetic */ boolean $private$lambda$and$2(FailableIntPredicate _this, FailableIntPredicate other, int t) throws Throwable {
            return _this.test(t) && other.test(t);
        }

        public static FailableIntPredicate $default$negate(final FailableIntPredicate _this) {
            return new FailableIntPredicate() { // from class: org.apache.commons.lang3.function.FailableIntPredicate$$ExternalSyntheticLambda4
                @Override // org.apache.commons.lang3.function.FailableIntPredicate
                public /* synthetic */ FailableIntPredicate and(FailableIntPredicate failableIntPredicate) {
                    return FailableIntPredicate.CC.$default$and(this, failableIntPredicate);
                }

                @Override // org.apache.commons.lang3.function.FailableIntPredicate
                public /* synthetic */ FailableIntPredicate negate() {
                    return FailableIntPredicate.CC.$default$negate(this);
                }

                @Override // org.apache.commons.lang3.function.FailableIntPredicate
                /* renamed from: or */
                public /* synthetic */ FailableIntPredicate mo922or(FailableIntPredicate failableIntPredicate) {
                    return FailableIntPredicate.CC.$default$or(this, failableIntPredicate);
                }

                @Override // org.apache.commons.lang3.function.FailableIntPredicate
                public final boolean test(int i) {
                    return FailableIntPredicate.CC.$private$lambda$negate$3(FailableIntPredicate.this, i);
                }
            };
        }

        public static /* synthetic */ boolean $private$lambda$negate$3(FailableIntPredicate _this, int t) throws Throwable {
            return !_this.test(t);
        }

        public static FailableIntPredicate $default$or(final FailableIntPredicate _this, final FailableIntPredicate failableIntPredicate) {
            Objects.requireNonNull(failableIntPredicate);
            return new FailableIntPredicate() { // from class: org.apache.commons.lang3.function.FailableIntPredicate$$ExternalSyntheticLambda3
                @Override // org.apache.commons.lang3.function.FailableIntPredicate
                public /* synthetic */ FailableIntPredicate and(FailableIntPredicate failableIntPredicate2) {
                    return FailableIntPredicate.CC.$default$and(this, failableIntPredicate2);
                }

                @Override // org.apache.commons.lang3.function.FailableIntPredicate
                public /* synthetic */ FailableIntPredicate negate() {
                    return FailableIntPredicate.CC.$default$negate(this);
                }

                @Override // org.apache.commons.lang3.function.FailableIntPredicate
                /* renamed from: or */
                public /* synthetic */ FailableIntPredicate mo922or(FailableIntPredicate failableIntPredicate2) {
                    return FailableIntPredicate.CC.$default$or(this, failableIntPredicate2);
                }

                @Override // org.apache.commons.lang3.function.FailableIntPredicate
                public final boolean test(int i) {
                    return FailableIntPredicate.CC.$private$lambda$or$4(FailableIntPredicate.this, failableIntPredicate, i);
                }
            };
        }

        public static /* synthetic */ boolean $private$lambda$or$4(FailableIntPredicate _this, FailableIntPredicate other, int t) throws Throwable {
            return _this.test(t) || other.test(t);
        }
    }
}
