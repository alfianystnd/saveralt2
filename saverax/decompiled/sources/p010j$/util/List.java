package p010j$.util;

import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.ListIterator;
import java.util.RandomAccess;
import java.util.function.UnaryOperator;
import p010j$.util.AbstractList;
import p010j$.util.ImmutableCollections;

/* loaded from: classes18.dex */
public interface List<E> extends Collection<E> {

    /* compiled from: D8$$SyntheticClass */
    /* renamed from: j$.util.List$-EL */
    /* loaded from: classes18.dex */
    public final /* synthetic */ class EL {
        public static /* synthetic */ void replaceAll(java.util.List list, UnaryOperator unaryOperator) {
            if (list instanceof List) {
                ((List) list).replaceAll(unaryOperator);
            } else {
                CC.$default$replaceAll(list, unaryOperator);
            }
        }

        public static /* synthetic */ void sort(java.util.List list, Comparator comparator) {
            if (list instanceof List) {
                ((List) list).sort(comparator);
            } else {
                CC.$default$sort(list, comparator);
            }
        }

        public static /* synthetic */ Spliterator spliterator(java.util.List list) {
            return list instanceof List ? ((List) list).spliterator() : CC.$default$spliterator(list);
        }
    }

    void replaceAll(UnaryOperator<E> unaryOperator);

    void sort(Comparator<? super E> comparator);

    @Override // p010j$.util.Collection, p010j$.lang.Iterable
    Spliterator<E> spliterator();

    /* renamed from: j$.util.List$-CC */
    /* loaded from: classes18.dex */
    public final /* synthetic */ class CC {
        public static void $default$replaceAll(java.util.List _this, UnaryOperator unaryOperator) {
            Objects.requireNonNull(unaryOperator);
            ListIterator listIterator = _this.listIterator();
            while (listIterator.hasNext()) {
                listIterator.set(unaryOperator.apply(listIterator.next()));
            }
        }

        public static void $default$sort(java.util.List _this, Comparator comparator) {
            Object[] a = _this.toArray();
            Arrays.sort(a, comparator);
            ListIterator<E> i = _this.listIterator();
            for (Object e : a) {
                i.next();
                i.set(e);
            }
        }

        public static Spliterator $default$spliterator(java.util.List _this) {
            if (_this instanceof RandomAccess) {
                return new AbstractList.RandomAccessSpliterator(_this);
            }
            return Spliterators.spliterator(_this, 16);
        }

        /* renamed from: of */
        public static <E> java.util.List<E> m793of() {
            return ImmutableCollections.emptyList();
        }

        /* renamed from: of */
        public static <E> java.util.List<E> m794of(E e1) {
            return new ImmutableCollections.List12(e1);
        }

        /* renamed from: of */
        public static <E> java.util.List<E> m795of(E e1, E e2) {
            return new ImmutableCollections.List12(e1, e2);
        }

        /* renamed from: of */
        public static <E> java.util.List<E> m796of(E e1, E e2, E e3) {
            return new ImmutableCollections.ListN(e1, e2, e3);
        }

        /* renamed from: of */
        public static <E> java.util.List<E> m797of(E e1, E e2, E e3, E e4) {
            return new ImmutableCollections.ListN(e1, e2, e3, e4);
        }

        /* renamed from: of */
        public static <E> java.util.List<E> m798of(E e1, E e2, E e3, E e4, E e5) {
            return new ImmutableCollections.ListN(e1, e2, e3, e4, e5);
        }

        /* renamed from: of */
        public static <E> java.util.List<E> m799of(E e1, E e2, E e3, E e4, E e5, E e6) {
            return new ImmutableCollections.ListN(e1, e2, e3, e4, e5, e6);
        }

        /* renamed from: of */
        public static <E> java.util.List<E> m800of(E e1, E e2, E e3, E e4, E e5, E e6, E e7) {
            return new ImmutableCollections.ListN(e1, e2, e3, e4, e5, e6, e7);
        }

        /* renamed from: of */
        public static <E> java.util.List<E> m801of(E e1, E e2, E e3, E e4, E e5, E e6, E e7, E e8) {
            return new ImmutableCollections.ListN(e1, e2, e3, e4, e5, e6, e7, e8);
        }

        /* renamed from: of */
        public static <E> java.util.List<E> m802of(E e1, E e2, E e3, E e4, E e5, E e6, E e7, E e8, E e9) {
            return new ImmutableCollections.ListN(e1, e2, e3, e4, e5, e6, e7, e8, e9);
        }

        /* renamed from: of */
        public static <E> java.util.List<E> m803of(E e1, E e2, E e3, E e4, E e5, E e6, E e7, E e8, E e9, E e10) {
            return new ImmutableCollections.ListN(e1, e2, e3, e4, e5, e6, e7, e8, e9, e10);
        }

        /* renamed from: of */
        public static <E> java.util.List<E> m804of(E... elements) {
            switch (elements.length) {
                case 0:
                    return ImmutableCollections.emptyList();
                case 1:
                    return new ImmutableCollections.List12(elements[0]);
                case 2:
                    return new ImmutableCollections.List12(elements[0], elements[1]);
                default:
                    return new ImmutableCollections.ListN(elements);
            }
        }

        public static <E> java.util.List<E> copyOf(Collection<? extends E> coll) {
            return ImmutableCollections.listCopy(coll);
        }
    }
}
