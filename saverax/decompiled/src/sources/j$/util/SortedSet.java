package j$.util;

import j$.util.Spliterators;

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

    @Override // j$.util.Set, j$.util.Collection, j$.lang.Iterable
    Spliterator<E> spliterator();

    /* renamed from: j$.util.SortedSet$-CC */
    /* loaded from: classes18.dex */
    public final /* synthetic */ class CC {
        public static Spliterator $default$spliterator(java.util.SortedSet _this) {
            return new Spliterators.IteratorSpliterator<E>(_this, 21) { // from class: j$.util.SortedSet.1
                final /* synthetic */ java.util.SortedSet this$0;

                /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
                AnonymousClass1(java.util.Collection _this2, java.util.Collection _this22, int characteristics) {
                    super(_this22, characteristics);
                    this$0 = _this22;
                }

                @Override // j$.util.Spliterators.IteratorSpliterator, j$.util.Spliterator
                public java.util.Comparator<? super E> getComparator() {
                    return this$0.comparator();
                }
            };
        }
    }

    /* renamed from: j$.util.SortedSet$1 */
    /* loaded from: classes18.dex */
    public class AnonymousClass1 extends Spliterators.IteratorSpliterator<E> {
        final /* synthetic */ java.util.SortedSet this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        AnonymousClass1(java.util.Collection _this22, java.util.Collection _this222, int characteristics) {
            super(_this222, characteristics);
            this$0 = _this222;
        }

        @Override // j$.util.Spliterators.IteratorSpliterator, j$.util.Spliterator
        public java.util.Comparator<? super E> getComparator() {
            return this$0.comparator();
        }
    }
}
