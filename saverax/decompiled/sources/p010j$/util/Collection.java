package p010j$.util;

import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.SortedSet;
import java.util.function.Consumer;
import java.util.function.IntFunction;
import java.util.function.Predicate;
import p010j$.lang.Iterable;
import p010j$.util.List;
import p010j$.util.SortedSet;
import p010j$.util.stream.Stream;
import p010j$.util.stream.StreamSupport;

/* loaded from: classes18.dex */
public interface Collection<E> extends Iterable<E> {

    /* compiled from: D8$$SyntheticClass */
    /* renamed from: j$.util.Collection$-EL */
    /* loaded from: classes18.dex */
    public final /* synthetic */ class EL {
        public static /* synthetic */ void forEach(java.util.Collection collection, Consumer consumer) {
            if (collection instanceof Collection) {
                ((Collection) collection).forEach(consumer);
            } else {
                CC.$default$forEach(collection, consumer);
            }
        }

        public static /* synthetic */ Stream parallelStream(java.util.Collection collection) {
            return collection instanceof Collection ? ((Collection) collection).parallelStream() : CC.$default$parallelStream(collection);
        }

        public static /* synthetic */ boolean removeIf(java.util.Collection collection, Predicate predicate) {
            return collection instanceof Collection ? ((Collection) collection).removeIf(predicate) : CC.$default$removeIf(collection, predicate);
        }

        public static /* synthetic */ Spliterator spliterator(java.util.Collection collection) {
            return collection instanceof Collection ? ((Collection) collection).spliterator() : collection instanceof LinkedHashSet ? DesugarLinkedHashSet.spliterator((LinkedHashSet) collection) : collection instanceof SortedSet ? SortedSet.CC.$default$spliterator((java.util.SortedSet) collection) : collection instanceof Set ? Spliterators.spliterator((Set) collection, 1) : collection instanceof List ? List.CC.$default$spliterator((java.util.List) collection) : Spliterators.spliterator(collection, 0);
        }

        public static /* synthetic */ Stream stream(java.util.Collection collection) {
            return collection instanceof Collection ? ((Collection) collection).stream() : CC.$default$stream(collection);
        }

        public static /* synthetic */ Object[] toArray(java.util.Collection collection, IntFunction intFunction) {
            return collection instanceof Collection ? ((Collection) collection).toArray(intFunction) : CC.$default$toArray(collection, intFunction);
        }
    }

    @Override // p010j$.lang.Iterable
    void forEach(Consumer<? super E> consumer);

    Stream<E> parallelStream();

    boolean removeIf(Predicate<? super E> predicate);

    @Override // p010j$.lang.Iterable
    Spliterator<E> spliterator();

    Stream<E> stream();

    <T> T[] toArray(IntFunction<T[]> intFunction);

    /* renamed from: j$.util.Collection$-CC */
    /* loaded from: classes18.dex */
    public final /* synthetic */ class CC {
        public static Object[] $default$toArray(java.util.Collection _this, IntFunction intFunction) {
            return _this.toArray((Object[]) intFunction.apply(0));
        }

        public static boolean $default$removeIf(java.util.Collection _this, Predicate predicate) {
            Objects.requireNonNull(predicate);
            boolean removed = false;
            Iterator<E> each = _this.iterator();
            while (each.hasNext()) {
                if (predicate.test(each.next())) {
                    each.remove();
                    removed = true;
                }
            }
            return removed;
        }

        public static void $default$forEach(java.util.Collection _this, Consumer consumer) {
            Objects.requireNonNull(consumer);
            for (E t : _this) {
                consumer.accept(t);
            }
        }

        public static Spliterator $default$spliterator(java.util.Collection _this) {
            return Spliterators.spliterator(_this, 0);
        }

        public static Stream $default$stream(java.util.Collection _this) {
            return StreamSupport.stream(EL.spliterator(_this), false);
        }

        public static Stream $default$parallelStream(java.util.Collection _this) {
            return StreamSupport.stream(EL.spliterator(_this), true);
        }
    }
}
