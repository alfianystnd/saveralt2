package p010j$.sun.util;

import java.util.AbstractMap;
import java.util.AbstractSet;
import java.util.Iterator;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;

/* loaded from: classes18.dex */
public abstract class PreHashedMap<V> extends AbstractMap<String, V> {

    /* renamed from: ht */
    private final Object[] f764ht;
    private final int mask;
    private final int rows;
    private final int shift;
    private final int size;

    protected abstract void init(Object[] objArr);

    /* JADX WARN: Generic types in debug info not equals: j$.sun.util.PreHashedMap != sun.util.PreHashedMap<V> */
    /* JADX WARN: Multi-variable type inference failed */
    @Override // java.util.AbstractMap, java.util.Map
    public /* bridge */ /* synthetic */ Object put(Object obj, Object obj2) {
        return put((String) obj, (String) obj2);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Generic types in debug info not equals: j$.sun.util.PreHashedMap != sun.util.PreHashedMap<V> */
    public PreHashedMap(int rows, int size, int shift, int mask) {
        this.rows = rows;
        this.size = size;
        this.shift = shift;
        this.mask = mask;
        this.f764ht = new Object[rows];
        init(this.f764ht);
    }

    /* JADX WARN: Generic types in debug info not equals: j$.sun.util.PreHashedMap != sun.util.PreHashedMap<V> */
    /* JADX WARN: Multi-variable type inference failed */
    private V toV(Object obj) {
        return obj;
    }

    /* JADX WARN: Generic types in debug info not equals: j$.sun.util.PreHashedMap != sun.util.PreHashedMap<V> */
    @Override // java.util.AbstractMap, java.util.Map
    public V get(Object k) {
        int h = (k.hashCode() >> this.shift) & this.mask;
        Object[] a = (Object[]) this.f764ht[h];
        if (a == null) {
            return null;
        }
        while (!a[0].equals(k)) {
            if (a.length < 3) {
                return null;
            }
            a = (Object[]) a[2];
        }
        return toV(a[1]);
    }

    /* JADX WARN: Generic types in debug info not equals: j$.sun.util.PreHashedMap != sun.util.PreHashedMap<V> */
    public V put(String k, V v) {
        int h = (k.hashCode() >> this.shift) & this.mask;
        Object[] a = (Object[]) this.f764ht[h];
        if (a == null) {
            throw new UnsupportedOperationException(k);
        }
        while (!a[0].equals(k)) {
            if (a.length < 3) {
                throw new UnsupportedOperationException(k);
            }
            a = (Object[]) a[2];
        }
        V ov = toV(a[1]);
        a[1] = v;
        return ov;
    }

    /* JADX WARN: Generic types in debug info not equals: j$.sun.util.PreHashedMap != sun.util.PreHashedMap<V> */
    @Override // java.util.AbstractMap, java.util.Map
    public Set<String> keySet() {
        return new AbstractSet<String>() { // from class: j$.sun.util.PreHashedMap.1
            @Override // java.util.AbstractCollection, java.util.Collection, java.util.Set
            public int size() {
                return PreHashedMap.this.size;
            }

            @Override // java.util.AbstractCollection, java.util.Collection, java.lang.Iterable, java.util.Set
            public Iterator<String> iterator() {
                return new Iterator<String>() { // from class: j$.sun.util.PreHashedMap.1.1

                    /* renamed from: i */
                    private int f766i = -1;

                    /* renamed from: a */
                    Object[] f765a = null;
                    String cur = null;

                    private boolean findNext() {
                        if (this.f765a != null) {
                            if (this.f765a.length == 3) {
                                this.f765a = (Object[]) this.f765a[2];
                                this.cur = (String) this.f765a[0];
                                return true;
                            }
                            this.f766i++;
                            this.f765a = null;
                        }
                        this.cur = null;
                        if (this.f766i >= PreHashedMap.this.rows) {
                            return false;
                        }
                        if (this.f766i < 0 || PreHashedMap.this.f764ht[this.f766i] == null) {
                            do {
                                int i = this.f766i + 1;
                                this.f766i = i;
                                if (i >= PreHashedMap.this.rows) {
                                    return false;
                                }
                            } while (PreHashedMap.this.f764ht[this.f766i] == null);
                        }
                        this.f765a = (Object[]) PreHashedMap.this.f764ht[this.f766i];
                        this.cur = (String) this.f765a[0];
                        return true;
                    }

                    @Override // java.util.Iterator
                    public boolean hasNext() {
                        if (this.cur != null) {
                            return true;
                        }
                        return findNext();
                    }

                    @Override // java.util.Iterator
                    public String next() {
                        if (this.cur == null && !findNext()) {
                            throw new NoSuchElementException();
                        }
                        String s = this.cur;
                        this.cur = null;
                        return s;
                    }

                    @Override // java.util.Iterator
                    public void remove() {
                        throw new UnsupportedOperationException();
                    }
                };
            }
        };
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: j$.sun.util.PreHashedMap$2 */
    /* loaded from: classes18.dex */
    public class C25662 extends AbstractSet<Map.Entry<String, V>> {
        C25662() {
        }

        @Override // java.util.AbstractCollection, java.util.Collection, java.util.Set
        public int size() {
            return PreHashedMap.this.size;
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* renamed from: j$.sun.util.PreHashedMap$2$1, reason: invalid class name */
        /* loaded from: classes18.dex */
        public class AnonymousClass1 implements Iterator<Map.Entry<String, V>> {

            /* renamed from: i */
            final Iterator<String> f767i;

            AnonymousClass1() {
                this.f767i = PreHashedMap.this.keySet().iterator();
            }

            @Override // java.util.Iterator
            public boolean hasNext() {
                return this.f767i.hasNext();
            }

            @Override // java.util.Iterator
            public Map.Entry<String, V> next() {
                return new Map.Entry<String, V>() { // from class: j$.sun.util.PreHashedMap.2.1.1

                    /* renamed from: k */
                    String f768k;

                    {
                        this.f768k = AnonymousClass1.this.f767i.next();
                    }

                    @Override // java.util.Map.Entry
                    public String getKey() {
                        return this.f768k;
                    }

                    @Override // java.util.Map.Entry
                    public V getValue() {
                        return (V) PreHashedMap.this.get(this.f768k);
                    }

                    @Override // java.util.Map.Entry
                    public int hashCode() {
                        int hashCode;
                        Object obj = PreHashedMap.this.get(this.f768k);
                        int hashCode2 = this.f768k.hashCode();
                        if (obj == null) {
                            hashCode = 0;
                        } else {
                            hashCode = obj.hashCode();
                        }
                        return hashCode2 + hashCode;
                    }

                    @Override // java.util.Map.Entry
                    public boolean equals(Object ob) {
                        if (ob == this) {
                            return true;
                        }
                        if (!(ob instanceof Map.Entry)) {
                            return false;
                        }
                        Map.Entry<?, ?> that = (Map.Entry) ob;
                        if (getKey() != null ? getKey().equals(that.getKey()) : that.getKey() == null) {
                            if (getValue() == null) {
                                if (that.getValue() == null) {
                                    return true;
                                }
                            } else if (getValue().equals(that.getValue())) {
                                return true;
                            }
                        }
                        return false;
                    }

                    @Override // java.util.Map.Entry
                    public V setValue(V v) {
                        throw new UnsupportedOperationException();
                    }
                };
            }

            @Override // java.util.Iterator
            public void remove() {
                throw new UnsupportedOperationException();
            }
        }

        @Override // java.util.AbstractCollection, java.util.Collection, java.lang.Iterable, java.util.Set
        public Iterator<Map.Entry<String, V>> iterator() {
            return new AnonymousClass1();
        }
    }

    /* JADX WARN: Generic types in debug info not equals: j$.sun.util.PreHashedMap != sun.util.PreHashedMap<V> */
    @Override // java.util.AbstractMap, java.util.Map
    public Set<Map.Entry<String, V>> entrySet() {
        return new C25662();
    }
}
