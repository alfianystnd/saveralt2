package p010j$.lang;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.SortedSet;
import java.util.function.Consumer;
import p010j$.util.Collection;
import p010j$.util.DesugarLinkedHashSet;
import p010j$.util.List;
import p010j$.util.Objects;
import p010j$.util.SortedSet;
import p010j$.util.Spliterator;
import p010j$.util.Spliterators;

/* loaded from: classes18.dex */
public interface Iterable<T> {

    /* compiled from: D8$$SyntheticClass */
    /* renamed from: j$.lang.Iterable$-EL */
    /* loaded from: classes18.dex */
    public final /* synthetic */ class EL {
        public static /* synthetic */ void forEach(java.lang.Iterable iterable, Consumer consumer) {
            if (iterable instanceof Iterable) {
                ((Iterable) iterable).forEach(consumer);
            } else if (iterable instanceof Collection) {
                Collection.CC.$default$forEach((java.util.Collection) iterable, consumer);
            } else {
                CC.$default$forEach(iterable, consumer);
            }
        }

        public static /* synthetic */ Spliterator spliterator(java.lang.Iterable iterable) {
            return iterable instanceof Iterable ? ((Iterable) iterable).spliterator() : iterable instanceof LinkedHashSet ? DesugarLinkedHashSet.spliterator((LinkedHashSet) iterable) : iterable instanceof SortedSet ? SortedSet.CC.$default$spliterator((java.util.SortedSet) iterable) : iterable instanceof Set ? Spliterators.spliterator((Set) iterable, 1) : iterable instanceof List ? List.CC.$default$spliterator((java.util.List) iterable) : iterable instanceof java.util.Collection ? Spliterators.spliterator((java.util.Collection) iterable, 0) : CC.$default$spliterator(iterable);
        }
    }

    void forEach(Consumer<? super T> consumer);

    Spliterator<T> spliterator();

    /* renamed from: j$.lang.Iterable$-CC */
    /* loaded from: classes18.dex */
    public final /* synthetic */ class CC {
        public static void $default$forEach(java.lang.Iterable _this, Consumer consumer) {
            Objects.requireNonNull(consumer);
            for (T t : _this) {
                consumer.accept(t);
            }
        }

        public static Spliterator $default$spliterator(java.lang.Iterable _this) {
            return Spliterators.spliteratorUnknownSize(_this.iterator(), 0);
        }
    }
}
