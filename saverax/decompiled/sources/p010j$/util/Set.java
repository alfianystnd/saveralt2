package p010j$.util;

import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.SortedSet;
import p010j$.util.ImmutableCollections;
import p010j$.util.SortedSet;

/* loaded from: classes18.dex */
public interface Set<E> extends Collection<E> {

    /* compiled from: D8$$SyntheticClass */
    /* renamed from: j$.util.Set$-EL */
    /* loaded from: classes18.dex */
    public final /* synthetic */ class EL {
        public static /* synthetic */ Spliterator spliterator(java.util.Set set) {
            return set instanceof Set ? ((Set) set).spliterator() : set instanceof LinkedHashSet ? DesugarLinkedHashSet.spliterator((LinkedHashSet) set) : set instanceof SortedSet ? SortedSet.CC.$default$spliterator((java.util.SortedSet) set) : Spliterators.spliterator(set, 1);
        }
    }

    @Override // p010j$.util.Collection, p010j$.lang.Iterable
    Spliterator<E> spliterator();

    /* renamed from: j$.util.Set$-CC */
    /* loaded from: classes18.dex */
    public final /* synthetic */ class CC {
        public static Spliterator $default$spliterator(java.util.Set _this) {
            return Spliterators.spliterator(_this, 1);
        }

        /* renamed from: of */
        public static <E> java.util.Set<E> m823of() {
            return ImmutableCollections.emptySet();
        }

        /* renamed from: of */
        public static <E> java.util.Set<E> m824of(E e1) {
            return new ImmutableCollections.Set12(e1);
        }

        /* renamed from: of */
        public static <E> java.util.Set<E> m825of(E e1, E e2) {
            return new ImmutableCollections.Set12(e1, e2);
        }

        /* renamed from: of */
        public static <E> java.util.Set<E> m826of(E e1, E e2, E e3) {
            return new ImmutableCollections.SetN(e1, e2, e3);
        }

        /* renamed from: of */
        public static <E> java.util.Set<E> m827of(E e1, E e2, E e3, E e4) {
            return new ImmutableCollections.SetN(e1, e2, e3, e4);
        }

        /* renamed from: of */
        public static <E> java.util.Set<E> m828of(E e1, E e2, E e3, E e4, E e5) {
            return new ImmutableCollections.SetN(e1, e2, e3, e4, e5);
        }

        /* renamed from: of */
        public static <E> java.util.Set<E> m829of(E e1, E e2, E e3, E e4, E e5, E e6) {
            return new ImmutableCollections.SetN(e1, e2, e3, e4, e5, e6);
        }

        /* renamed from: of */
        public static <E> java.util.Set<E> m830of(E e1, E e2, E e3, E e4, E e5, E e6, E e7) {
            return new ImmutableCollections.SetN(e1, e2, e3, e4, e5, e6, e7);
        }

        /* renamed from: of */
        public static <E> java.util.Set<E> m831of(E e1, E e2, E e3, E e4, E e5, E e6, E e7, E e8) {
            return new ImmutableCollections.SetN(e1, e2, e3, e4, e5, e6, e7, e8);
        }

        /* renamed from: of */
        public static <E> java.util.Set<E> m832of(E e1, E e2, E e3, E e4, E e5, E e6, E e7, E e8, E e9) {
            return new ImmutableCollections.SetN(e1, e2, e3, e4, e5, e6, e7, e8, e9);
        }

        /* renamed from: of */
        public static <E> java.util.Set<E> m833of(E e1, E e2, E e3, E e4, E e5, E e6, E e7, E e8, E e9, E e10) {
            return new ImmutableCollections.SetN(e1, e2, e3, e4, e5, e6, e7, e8, e9, e10);
        }

        /* renamed from: of */
        public static <E> java.util.Set<E> m834of(E... elements) {
            switch (elements.length) {
                case 0:
                    return ImmutableCollections.emptySet();
                case 1:
                    return new ImmutableCollections.Set12(elements[0]);
                case 2:
                    return new ImmutableCollections.Set12(elements[0], elements[1]);
                default:
                    return new ImmutableCollections.SetN(elements);
            }
        }

        public static <E> java.util.Set<E> copyOf(Collection<? extends E> coll) {
            if (coll instanceof ImmutableCollections.AbstractImmutableSet) {
                return (java.util.Set) coll;
            }
            return CollSer$$ExternalSyntheticBackport0.m787m(new HashSet(coll).toArray());
        }
    }
}
