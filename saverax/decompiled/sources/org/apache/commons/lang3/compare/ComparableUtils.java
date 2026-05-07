package org.apache.commons.lang3.compare;

import java.util.function.Predicate;
import org.apache.commons.lang3.ObjectUtils;
import p010j$.util.function.Predicate$CC;

/* loaded from: classes19.dex */
public class ComparableUtils {

    /* loaded from: classes19.dex */
    public static class ComparableCheckBuilder<A extends Comparable<A>> {

        /* renamed from: a */
        private final A f884a;

        private ComparableCheckBuilder(A a) {
            this.f884a = a;
        }

        public boolean between(A b, A c) {
            return betweenOrdered(b, c) || betweenOrdered(c, b);
        }

        public boolean betweenExclusive(A b, A c) {
            return betweenOrderedExclusive(b, c) || betweenOrderedExclusive(c, b);
        }

        private boolean betweenOrdered(A b, A c) {
            return greaterThanOrEqualTo(b) && lessThanOrEqualTo(c);
        }

        private boolean betweenOrderedExclusive(A b, A c) {
            return greaterThan(b) && lessThan(c);
        }

        public boolean equalTo(A b) {
            return this.f884a.compareTo(b) == 0;
        }

        public boolean greaterThan(A b) {
            return this.f884a.compareTo(b) > 0;
        }

        public boolean greaterThanOrEqualTo(A b) {
            return this.f884a.compareTo(b) >= 0;
        }

        public boolean lessThan(A b) {
            return this.f884a.compareTo(b) < 0;
        }

        public boolean lessThanOrEqualTo(A b) {
            return this.f884a.compareTo(b) <= 0;
        }
    }

    public static <A extends Comparable<A>> Predicate<A> between(final A b, final A c) {
        return new Predicate() { // from class: org.apache.commons.lang3.compare.ComparableUtils$$ExternalSyntheticLambda2
            @Override // java.util.function.Predicate
            public /* synthetic */ Predicate and(Predicate predicate) {
                return Predicate$CC.$default$and(this, predicate);
            }

            @Override // java.util.function.Predicate
            public /* synthetic */ Predicate negate() {
                return Predicate$CC.$default$negate(this);
            }

            @Override // java.util.function.Predicate
            /* renamed from: or */
            public /* synthetic */ Predicate mo298or(Predicate predicate) {
                return Predicate$CC.$default$or(this, predicate);
            }

            @Override // java.util.function.Predicate
            public final boolean test(Object obj) {
                boolean between;
                between = ComparableUtils.m915is((Comparable) obj).between(b, c);
                return between;
            }
        };
    }

    public static <A extends Comparable<A>> Predicate<A> betweenExclusive(final A b, final A c) {
        return new Predicate() { // from class: org.apache.commons.lang3.compare.ComparableUtils$$ExternalSyntheticLambda3
            @Override // java.util.function.Predicate
            public /* synthetic */ Predicate and(Predicate predicate) {
                return Predicate$CC.$default$and(this, predicate);
            }

            @Override // java.util.function.Predicate
            public /* synthetic */ Predicate negate() {
                return Predicate$CC.$default$negate(this);
            }

            @Override // java.util.function.Predicate
            /* renamed from: or */
            public /* synthetic */ Predicate mo298or(Predicate predicate) {
                return Predicate$CC.$default$or(this, predicate);
            }

            @Override // java.util.function.Predicate
            public final boolean test(Object obj) {
                boolean betweenExclusive;
                betweenExclusive = ComparableUtils.m915is((Comparable) obj).betweenExclusive(b, c);
                return betweenExclusive;
            }
        };
    }

    /* renamed from: ge */
    public static <A extends Comparable<A>> Predicate<A> m913ge(final A b) {
        return new Predicate() { // from class: org.apache.commons.lang3.compare.ComparableUtils$$ExternalSyntheticLambda0
            @Override // java.util.function.Predicate
            public /* synthetic */ Predicate and(Predicate predicate) {
                return Predicate$CC.$default$and(this, predicate);
            }

            @Override // java.util.function.Predicate
            public /* synthetic */ Predicate negate() {
                return Predicate$CC.$default$negate(this);
            }

            @Override // java.util.function.Predicate
            /* renamed from: or */
            public /* synthetic */ Predicate mo298or(Predicate predicate) {
                return Predicate$CC.$default$or(this, predicate);
            }

            @Override // java.util.function.Predicate
            public final boolean test(Object obj) {
                boolean greaterThanOrEqualTo;
                greaterThanOrEqualTo = ComparableUtils.m915is((Comparable) obj).greaterThanOrEqualTo(b);
                return greaterThanOrEqualTo;
            }
        };
    }

    /* renamed from: gt */
    public static <A extends Comparable<A>> Predicate<A> m914gt(final A b) {
        return new Predicate() { // from class: org.apache.commons.lang3.compare.ComparableUtils$$ExternalSyntheticLambda1
            @Override // java.util.function.Predicate
            public /* synthetic */ Predicate and(Predicate predicate) {
                return Predicate$CC.$default$and(this, predicate);
            }

            @Override // java.util.function.Predicate
            public /* synthetic */ Predicate negate() {
                return Predicate$CC.$default$negate(this);
            }

            @Override // java.util.function.Predicate
            /* renamed from: or */
            public /* synthetic */ Predicate mo298or(Predicate predicate) {
                return Predicate$CC.$default$or(this, predicate);
            }

            @Override // java.util.function.Predicate
            public final boolean test(Object obj) {
                boolean greaterThan;
                greaterThan = ComparableUtils.m915is((Comparable) obj).greaterThan(b);
                return greaterThan;
            }
        };
    }

    /* renamed from: is */
    public static <A extends Comparable<A>> ComparableCheckBuilder<A> m915is(A a) {
        return new ComparableCheckBuilder<>(a);
    }

    /* renamed from: le */
    public static <A extends Comparable<A>> Predicate<A> m916le(final A b) {
        return new Predicate() { // from class: org.apache.commons.lang3.compare.ComparableUtils$$ExternalSyntheticLambda5
            @Override // java.util.function.Predicate
            public /* synthetic */ Predicate and(Predicate predicate) {
                return Predicate$CC.$default$and(this, predicate);
            }

            @Override // java.util.function.Predicate
            public /* synthetic */ Predicate negate() {
                return Predicate$CC.$default$negate(this);
            }

            @Override // java.util.function.Predicate
            /* renamed from: or */
            public /* synthetic */ Predicate mo298or(Predicate predicate) {
                return Predicate$CC.$default$or(this, predicate);
            }

            @Override // java.util.function.Predicate
            public final boolean test(Object obj) {
                boolean lessThanOrEqualTo;
                lessThanOrEqualTo = ComparableUtils.m915is((Comparable) obj).lessThanOrEqualTo(b);
                return lessThanOrEqualTo;
            }
        };
    }

    /* renamed from: lt */
    public static <A extends Comparable<A>> Predicate<A> m917lt(final A b) {
        return new Predicate() { // from class: org.apache.commons.lang3.compare.ComparableUtils$$ExternalSyntheticLambda4
            @Override // java.util.function.Predicate
            public /* synthetic */ Predicate and(Predicate predicate) {
                return Predicate$CC.$default$and(this, predicate);
            }

            @Override // java.util.function.Predicate
            public /* synthetic */ Predicate negate() {
                return Predicate$CC.$default$negate(this);
            }

            @Override // java.util.function.Predicate
            /* renamed from: or */
            public /* synthetic */ Predicate mo298or(Predicate predicate) {
                return Predicate$CC.$default$or(this, predicate);
            }

            @Override // java.util.function.Predicate
            public final boolean test(Object obj) {
                boolean lessThan;
                lessThan = ComparableUtils.m915is((Comparable) obj).lessThan(b);
                return lessThan;
            }
        };
    }

    public static <A extends Comparable<A>> A max(A comparable1, A comparable2) {
        return ObjectUtils.compare(comparable1, comparable2, false) > 0 ? comparable1 : comparable2;
    }

    public static <A extends Comparable<A>> A min(A comparable1, A comparable2) {
        return ObjectUtils.compare(comparable1, comparable2, true) < 0 ? comparable1 : comparable2;
    }

    private ComparableUtils() {
    }
}
