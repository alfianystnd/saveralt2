package org.apache.commons.lang3.function;

import java.lang.Throwable;
import org.apache.commons.lang3.function.FailablePredicate;
import p010j$.util.Objects;

@FunctionalInterface
/* loaded from: classes19.dex */
public interface FailablePredicate<T, E extends Throwable> {
    public static final FailablePredicate FALSE = new FailablePredicate() { // from class: org.apache.commons.lang3.function.FailablePredicate$$ExternalSyntheticLambda2
        @Override // org.apache.commons.lang3.function.FailablePredicate
        public /* synthetic */ FailablePredicate and(FailablePredicate failablePredicate) {
            return FailablePredicate.CC.$default$and(this, failablePredicate);
        }

        @Override // org.apache.commons.lang3.function.FailablePredicate
        public /* synthetic */ FailablePredicate negate() {
            return FailablePredicate.CC.$default$negate(this);
        }

        @Override // org.apache.commons.lang3.function.FailablePredicate
        /* renamed from: or */
        public /* synthetic */ FailablePredicate mo924or(FailablePredicate failablePredicate) {
            return FailablePredicate.CC.$default$or(this, failablePredicate);
        }

        @Override // org.apache.commons.lang3.function.FailablePredicate
        public final boolean test(Object obj) {
            return FailablePredicate.CC.lambda$static$0(obj);
        }
    };
    public static final FailablePredicate TRUE = new FailablePredicate() { // from class: org.apache.commons.lang3.function.FailablePredicate$$ExternalSyntheticLambda3
        @Override // org.apache.commons.lang3.function.FailablePredicate
        public /* synthetic */ FailablePredicate and(FailablePredicate failablePredicate) {
            return FailablePredicate.CC.$default$and(this, failablePredicate);
        }

        @Override // org.apache.commons.lang3.function.FailablePredicate
        public /* synthetic */ FailablePredicate negate() {
            return FailablePredicate.CC.$default$negate(this);
        }

        @Override // org.apache.commons.lang3.function.FailablePredicate
        /* renamed from: or */
        public /* synthetic */ FailablePredicate mo924or(FailablePredicate failablePredicate) {
            return FailablePredicate.CC.$default$or(this, failablePredicate);
        }

        @Override // org.apache.commons.lang3.function.FailablePredicate
        public final boolean test(Object obj) {
            return FailablePredicate.CC.lambda$static$1(obj);
        }
    };

    FailablePredicate<T, E> and(FailablePredicate<? super T, E> failablePredicate);

    FailablePredicate<T, E> negate();

    /* renamed from: or */
    FailablePredicate<T, E> mo924or(FailablePredicate<? super T, E> failablePredicate);

    boolean test(T t) throws Throwable;

    /* renamed from: org.apache.commons.lang3.function.FailablePredicate$-CC, reason: invalid class name */
    /* loaded from: classes19.dex */
    public final /* synthetic */ class CC {
        static {
            FailablePredicate failablePredicate = FailablePredicate.FALSE;
        }

        public static /* synthetic */ boolean lambda$static$0(Object t) throws Throwable {
            return false;
        }

        public static /* synthetic */ boolean lambda$static$1(Object t) throws Throwable {
            return true;
        }

        public static <T, E extends Throwable> FailablePredicate<T, E> falsePredicate() {
            return FailablePredicate.FALSE;
        }

        public static <T, E extends Throwable> FailablePredicate<T, E> truePredicate() {
            return FailablePredicate.TRUE;
        }

        public static FailablePredicate $default$and(final FailablePredicate _this, final FailablePredicate failablePredicate) {
            Objects.requireNonNull(failablePredicate);
            return new FailablePredicate() { // from class: org.apache.commons.lang3.function.FailablePredicate$$ExternalSyntheticLambda1
                @Override // org.apache.commons.lang3.function.FailablePredicate
                public /* synthetic */ FailablePredicate and(FailablePredicate failablePredicate2) {
                    return FailablePredicate.CC.$default$and(this, failablePredicate2);
                }

                @Override // org.apache.commons.lang3.function.FailablePredicate
                public /* synthetic */ FailablePredicate negate() {
                    return FailablePredicate.CC.$default$negate(this);
                }

                @Override // org.apache.commons.lang3.function.FailablePredicate
                /* renamed from: or */
                public /* synthetic */ FailablePredicate mo924or(FailablePredicate failablePredicate2) {
                    return FailablePredicate.CC.$default$or(this, failablePredicate2);
                }

                @Override // org.apache.commons.lang3.function.FailablePredicate
                public final boolean test(Object obj) {
                    return FailablePredicate.CC.$private$lambda$and$2(FailablePredicate.this, failablePredicate, obj);
                }
            };
        }

        public static /* synthetic */ boolean $private$lambda$and$2(FailablePredicate _this, FailablePredicate other, Object t) throws Throwable {
            return _this.test(t) && other.test(t);
        }

        public static FailablePredicate $default$negate(final FailablePredicate _this) {
            return new FailablePredicate() { // from class: org.apache.commons.lang3.function.FailablePredicate$$ExternalSyntheticLambda4
                @Override // org.apache.commons.lang3.function.FailablePredicate
                public /* synthetic */ FailablePredicate and(FailablePredicate failablePredicate) {
                    return FailablePredicate.CC.$default$and(this, failablePredicate);
                }

                @Override // org.apache.commons.lang3.function.FailablePredicate
                public /* synthetic */ FailablePredicate negate() {
                    return FailablePredicate.CC.$default$negate(this);
                }

                @Override // org.apache.commons.lang3.function.FailablePredicate
                /* renamed from: or */
                public /* synthetic */ FailablePredicate mo924or(FailablePredicate failablePredicate) {
                    return FailablePredicate.CC.$default$or(this, failablePredicate);
                }

                @Override // org.apache.commons.lang3.function.FailablePredicate
                public final boolean test(Object obj) {
                    return FailablePredicate.CC.$private$lambda$negate$3(FailablePredicate.this, obj);
                }
            };
        }

        public static /* synthetic */ boolean $private$lambda$negate$3(FailablePredicate _this, Object t) throws Throwable {
            return !_this.test(t);
        }

        public static FailablePredicate $default$or(final FailablePredicate _this, final FailablePredicate failablePredicate) {
            Objects.requireNonNull(failablePredicate);
            return new FailablePredicate() { // from class: org.apache.commons.lang3.function.FailablePredicate$$ExternalSyntheticLambda0
                @Override // org.apache.commons.lang3.function.FailablePredicate
                public /* synthetic */ FailablePredicate and(FailablePredicate failablePredicate2) {
                    return FailablePredicate.CC.$default$and(this, failablePredicate2);
                }

                @Override // org.apache.commons.lang3.function.FailablePredicate
                public /* synthetic */ FailablePredicate negate() {
                    return FailablePredicate.CC.$default$negate(this);
                }

                @Override // org.apache.commons.lang3.function.FailablePredicate
                /* renamed from: or */
                public /* synthetic */ FailablePredicate mo924or(FailablePredicate failablePredicate2) {
                    return FailablePredicate.CC.$default$or(this, failablePredicate2);
                }

                @Override // org.apache.commons.lang3.function.FailablePredicate
                public final boolean test(Object obj) {
                    return FailablePredicate.CC.$private$lambda$or$4(FailablePredicate.this, failablePredicate, obj);
                }
            };
        }

        public static /* synthetic */ boolean $private$lambda$or$4(FailablePredicate _this, FailablePredicate other, Object t) throws Throwable {
            return _this.test(t) || other.test(t);
        }
    }
}
