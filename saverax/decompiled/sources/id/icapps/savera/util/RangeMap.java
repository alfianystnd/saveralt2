package id.icapps.savera.util;

import android.util.Pair;
import java.lang.Comparable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/* loaded from: classes3.dex */
public class RangeMap<K extends Comparable<K>, V> {
    private final Comparator<K> comparator;
    private boolean isSorted;
    private final List<Pair<K, V>> list;

    /* loaded from: classes3.dex */
    public enum Mode {
        LOWER_BOUND,
        UPPER_BOUND
    }

    public RangeMap() {
        this(Mode.LOWER_BOUND);
    }

    public RangeMap(Mode mode) {
        this.list = new ArrayList();
        this.isSorted = false;
        switch (mode) {
            case LOWER_BOUND:
                this.comparator = new Comparator() { // from class: id.icapps.savera.util.RangeMap$$ExternalSyntheticLambda0
                    @Override // java.util.Comparator
                    public final int compare(Object obj, Object obj2) {
                        int compareTo;
                        compareTo = ((Comparable) obj).compareTo((Comparable) obj2);
                        return compareTo;
                    }
                };
                return;
            case UPPER_BOUND:
                this.comparator = new Comparator() { // from class: id.icapps.savera.util.RangeMap$$ExternalSyntheticLambda1
                    @Override // java.util.Comparator
                    public final int compare(Object obj, Object obj2) {
                        int compareTo;
                        compareTo = ((Comparable) obj2).compareTo((Comparable) obj);
                        return compareTo;
                    }
                };
                return;
            default:
                throw new IllegalArgumentException("Unknown mode " + mode);
        }
    }

    public void put(K key, V value) {
        this.list.add(Pair.create(key, value));
        this.isSorted = false;
    }

    public V get(K k) {
        if (!this.isSorted) {
            Collections.sort(this.list, new Comparator() { // from class: id.icapps.savera.util.RangeMap$$ExternalSyntheticLambda2
                @Override // java.util.Comparator
                public final int compare(Object obj, Object obj2) {
                    return RangeMap.this.m1177lambda$get$2$idicappssaverautilRangeMap((Pair) obj, (Pair) obj2);
                }
            });
            this.isSorted = true;
        }
        for (int size = this.list.size() - 1; size >= 0; size--) {
            if (this.comparator.compare(k, (Comparable) this.list.get(size).first) >= 0) {
                return (V) this.list.get(size).second;
            }
        }
        return null;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$get$2$id-icapps-savera-util-RangeMap, reason: not valid java name */
    public /* synthetic */ int m1177lambda$get$2$idicappssaverautilRangeMap(Pair pair, Pair pair2) {
        return this.comparator.compare((Comparable) pair.first, (Comparable) pair2.first);
    }

    public boolean isEmpty() {
        return this.list.isEmpty();
    }

    public int size() {
        return this.list.size();
    }
}
