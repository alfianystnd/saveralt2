package id.icapps.savera.util;

import android.util.Pair;
import java.util.Iterator;
import java.util.LinkedList;

/* loaded from: classes3.dex */
public class LimitedQueue<K, V> {
    private final int limit;
    private final LinkedList<Pair<K, V>> list = new LinkedList<>();

    public LimitedQueue(int limit) {
        this.limit = limit;
    }

    public synchronized void add(K id2, V obj) {
        if (this.list.size() > this.limit - 1) {
            this.list.removeFirst();
        }
        this.list.add(new Pair<>(id2, obj));
    }

    public synchronized void remove(K id2) {
        Iterator<Pair<K, V>> it = this.list.iterator();
        while (it.hasNext()) {
            Pair<K, V> pair = it.next();
            if (id2.equals(pair.first)) {
                it.remove();
            }
        }
    }

    public synchronized V lookup(K k) {
        Iterator<Pair<K, V>> it = this.list.iterator();
        while (it.hasNext()) {
            Pair<K, V> next = it.next();
            if (k.equals(next.first)) {
                return (V) next.second;
            }
        }
        return null;
    }

    public synchronized K lookupByValue(V v) {
        Iterator<Pair<K, V>> it = this.list.iterator();
        while (it.hasNext()) {
            Pair<K, V> next = it.next();
            if (v.equals(next.second)) {
                return (K) next.first;
            }
        }
        return null;
    }
}
