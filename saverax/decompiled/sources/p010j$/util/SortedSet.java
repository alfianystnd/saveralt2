package p010j$.util;

import java.util.Collection;
import java.util.Comparator;
import p010j$.util.Spliterators;

/* loaded from: classes18.dex */
public interface SortedSet<E> extends Set<E> {

    /* compiled from: D8$$SyntheticClass */
    /* renamed from: j$.util.SortedSet$-EL */
    /* loaded from: classes18.dex */
    public final /* synthetic */ class EL {
        public static /* synthetic */ Spliterator spliterator(java.util.SortedSet sortedSet) {
            return sortedSet instanceof SortedSet ? ((SortedSet) sortedSet).spliterator() : CC.$default$spliterator(sortedSet);
        }
    }

    @Override // p010j$.util.Set, p010j$.util.Collection, p010j$.lang.Iterable
    Spliterator<E> spliterator();

    /* renamed from: j$.util.SortedSet$-CC */
    /* loaded from: classes18.dex */
    public final /* synthetic */ class CC {
        public static Spliterator $default$spliterator(java.util.SortedSet _this) {
            return new Spliterators.IteratorSpliterator<E>(_this, 21) { // from class: j$.util.SortedSet.1
                final /* synthetic */ java.util.SortedSet this$0;

                /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
                C26261(Collection _this2, Collection _this22, int characteristics) {
                    super(_this22, characteristics);
                    this$0 = _this22;
                }

                @Override // j$.util.Spliterators.IteratorSpliterator, p010j$.util.Spliterator
                public Comparator<? super E> getComparator() {
                    return this$0.comparator();
                }
            };
        }
    }

    /* renamed from: j$.util.SortedSet$1 */
    /* loaded from: classes18.dex */
    public class C26261 extends Spliterators.IteratorSpliterator<E> {
        final /* synthetic */ java.util.SortedSet this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        C26261(Collection _this22, Collection _this222, int characteristics) {
            super(_this222, characteristics);
            this$0 = _this222;
        }

        @Override // j$.util.Spliterators.IteratorSpliterator, p010j$.util.Spliterator
        public Comparator<? super E> getComparator() {
            return this$0.comparator();
        }
    }
}
