package p010j$.util;

import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.lang.reflect.Array;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;
import java.util.RandomAccess;
import java.util.Set;
import java.util.SortedMap;
import java.util.SortedSet;
import java.util.Spliterator;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;
import p010j$.util.Collection;
import p010j$.util.DesugarCollections;
import p010j$.util.Iterator;
import p010j$.util.List;
import p010j$.util.Map;
import p010j$.util.Spliterator;
import p010j$.util.function.BiFunction$CC;
import p010j$.util.function.Consumer$CC;
import p010j$.util.function.Function$CC;
import p010j$.util.stream.Stream;
import p010j$.util.stream.StreamSupport;

/* loaded from: classes18.dex */
public class DesugarCollections {
    private DesugarCollections() {
    }

    public static <T> Collection<T> unmodifiableCollection(Collection<? extends T> c) {
        return new UnmodifiableCollection(c);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes18.dex */
    public static class UnmodifiableCollection<E> implements Collection<E>, Serializable, Collection<E> {
        private static final long serialVersionUID = 1820017752578914078L;

        /* renamed from: c */
        final Collection<? extends E> f791c;

        @Override // java.util.Collection
        public /* synthetic */ Stream parallelStream() {
            return Stream.Wrapper.convert(parallelStream());
        }

        @Override // java.util.Collection, java.lang.Iterable
        public /* synthetic */ Spliterator spliterator() {
            return Spliterator.Wrapper.convert(spliterator());
        }

        @Override // java.util.Collection
        public /* synthetic */ java.util.stream.Stream stream() {
            return Stream.Wrapper.convert(stream());
        }

        @Override // java.util.Collection, p010j$.util.Collection
        public /* synthetic */ Object[] toArray(IntFunction intFunction) {
            return Collection.CC.$default$toArray(this, intFunction);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableCollection != java.util.DesugarCollections$UnmodifiableCollection<E> */
        UnmodifiableCollection(java.util.Collection<? extends E> c) {
            if (c == null) {
                throw new NullPointerException();
            }
            this.f791c = c;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableCollection != java.util.DesugarCollections$UnmodifiableCollection<E> */
        @Override // java.util.Collection
        public int size() {
            return this.f791c.size();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableCollection != java.util.DesugarCollections$UnmodifiableCollection<E> */
        @Override // java.util.Collection
        public boolean isEmpty() {
            return this.f791c.isEmpty();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableCollection != java.util.DesugarCollections$UnmodifiableCollection<E> */
        @Override // java.util.Collection
        public boolean contains(Object o) {
            return this.f791c.contains(o);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableCollection != java.util.DesugarCollections$UnmodifiableCollection<E> */
        @Override // java.util.Collection
        public Object[] toArray() {
            return this.f791c.toArray();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableCollection != java.util.DesugarCollections$UnmodifiableCollection<E> */
        @Override // java.util.Collection
        public <T> T[] toArray(T[] tArr) {
            return (T[]) this.f791c.toArray(tArr);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableCollection != java.util.DesugarCollections$UnmodifiableCollection<E> */
        public String toString() {
            return this.f791c.toString();
        }

        /* renamed from: j$.util.DesugarCollections$UnmodifiableCollection$1 */
        /* loaded from: classes18.dex */
        class C26211 implements Iterator<E>, Iterator<E> {

            /* renamed from: i */
            private final Iterator<? extends E> f792i;

            C26211() {
                this.f792i = UnmodifiableCollection.this.f791c.iterator();
            }

            @Override // java.util.Iterator
            public boolean hasNext() {
                return this.f792i.hasNext();
            }

            @Override // java.util.Iterator
            public E next() {
                return this.f792i.next();
            }

            @Override // java.util.Iterator
            public void remove() {
                throw new UnsupportedOperationException();
            }

            @Override // java.util.Iterator, p010j$.util.Iterator
            public void forEachRemaining(Consumer<? super E> action) {
                Iterator.EL.forEachRemaining(this.f792i, action);
            }
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableCollection != java.util.DesugarCollections$UnmodifiableCollection<E> */
        @Override // java.util.Collection, java.lang.Iterable
        public java.util.Iterator<E> iterator() {
            return new C26211();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableCollection != java.util.DesugarCollections$UnmodifiableCollection<E> */
        @Override // java.util.Collection
        public boolean add(E e) {
            throw new UnsupportedOperationException();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableCollection != java.util.DesugarCollections$UnmodifiableCollection<E> */
        @Override // java.util.Collection
        public boolean remove(Object o) {
            throw new UnsupportedOperationException();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableCollection != java.util.DesugarCollections$UnmodifiableCollection<E> */
        @Override // java.util.Collection
        public boolean containsAll(java.util.Collection<?> coll) {
            return this.f791c.containsAll(coll);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableCollection != java.util.DesugarCollections$UnmodifiableCollection<E> */
        @Override // java.util.Collection
        public boolean addAll(java.util.Collection<? extends E> coll) {
            throw new UnsupportedOperationException();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableCollection != java.util.DesugarCollections$UnmodifiableCollection<E> */
        @Override // java.util.Collection
        public boolean removeAll(java.util.Collection<?> coll) {
            throw new UnsupportedOperationException();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableCollection != java.util.DesugarCollections$UnmodifiableCollection<E> */
        @Override // java.util.Collection
        public boolean retainAll(java.util.Collection<?> coll) {
            throw new UnsupportedOperationException();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableCollection != java.util.DesugarCollections$UnmodifiableCollection<E> */
        @Override // java.util.Collection
        public void clear() {
            throw new UnsupportedOperationException();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableCollection != java.util.DesugarCollections$UnmodifiableCollection<E> */
        @Override // java.lang.Iterable, p010j$.util.Collection, p010j$.lang.Iterable
        public void forEach(Consumer<? super E> action) {
            Collection.EL.forEach(this.f791c, action);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableCollection != java.util.DesugarCollections$UnmodifiableCollection<E> */
        @Override // java.util.Collection, p010j$.util.Collection
        public boolean removeIf(Predicate<? super E> filter) {
            throw new UnsupportedOperationException();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableCollection != java.util.DesugarCollections$UnmodifiableCollection<E> */
        @Override // java.util.Collection, java.lang.Iterable, p010j$.util.Collection, p010j$.lang.Iterable
        public Spliterator<E> spliterator() {
            return Collection.EL.spliterator(this.f791c);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableCollection != java.util.DesugarCollections$UnmodifiableCollection<E> */
        @Override // java.util.Collection, p010j$.util.Collection
        public p010j$.util.stream.Stream<E> stream() {
            return Collection.EL.stream(this.f791c);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableCollection != java.util.DesugarCollections$UnmodifiableCollection<E> */
        @Override // java.util.Collection, p010j$.util.Collection
        public p010j$.util.stream.Stream<E> parallelStream() {
            return Collection.EL.parallelStream(this.f791c);
        }
    }

    public static <T> Set<T> unmodifiableSet(Set<? extends T> s) {
        return new UnmodifiableSet(s);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes18.dex */
    public static class UnmodifiableSet<E> extends UnmodifiableCollection<E> implements Set<E>, Serializable, Set<E> {
        private static final long serialVersionUID = -9215047833775013803L;

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableSet != java.util.DesugarCollections$UnmodifiableSet<E> */
        UnmodifiableSet(Set<? extends E> s) {
            super(s);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableSet != java.util.DesugarCollections$UnmodifiableSet<E> */
        @Override // java.util.Collection, java.util.Set
        public boolean equals(Object o) {
            return o == this || this.f791c.equals(o);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableSet != java.util.DesugarCollections$UnmodifiableSet<E> */
        @Override // java.util.Collection, java.util.Set
        public int hashCode() {
            return this.f791c.hashCode();
        }
    }

    public static <T> SortedSet<T> unmodifiableSortedSet(SortedSet<T> s) {
        return new UnmodifiableSortedSet(s);
    }

    /* loaded from: classes18.dex */
    static class UnmodifiableSortedSet<E> extends UnmodifiableSet<E> implements SortedSet<E>, Serializable, SortedSet<E> {
        private static final long serialVersionUID = -4929149591599911165L;

        /* renamed from: ss */
        private final SortedSet<E> f799ss;

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableSortedSet != java.util.DesugarCollections$UnmodifiableSortedSet<E> */
        UnmodifiableSortedSet(SortedSet<E> s) {
            super(s);
            this.f799ss = s;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableSortedSet != java.util.DesugarCollections$UnmodifiableSortedSet<E> */
        @Override // java.util.SortedSet
        public Comparator<? super E> comparator() {
            return this.f799ss.comparator();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableSortedSet != java.util.DesugarCollections$UnmodifiableSortedSet<E> */
        @Override // java.util.SortedSet
        public SortedSet<E> subSet(E fromElement, E toElement) {
            return new UnmodifiableSortedSet(this.f799ss.subSet(fromElement, toElement));
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableSortedSet != java.util.DesugarCollections$UnmodifiableSortedSet<E> */
        @Override // java.util.SortedSet
        public SortedSet<E> headSet(E toElement) {
            return new UnmodifiableSortedSet(this.f799ss.headSet(toElement));
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableSortedSet != java.util.DesugarCollections$UnmodifiableSortedSet<E> */
        @Override // java.util.SortedSet
        public SortedSet<E> tailSet(E fromElement) {
            return new UnmodifiableSortedSet(this.f799ss.tailSet(fromElement));
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableSortedSet != java.util.DesugarCollections$UnmodifiableSortedSet<E> */
        @Override // java.util.SortedSet
        public E first() {
            return this.f799ss.first();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableSortedSet != java.util.DesugarCollections$UnmodifiableSortedSet<E> */
        @Override // java.util.SortedSet
        public E last() {
            return this.f799ss.last();
        }
    }

    public static <T> List<T> unmodifiableList(List<? extends T> list) {
        if (list instanceof RandomAccess) {
            return new UnmodifiableRandomAccessList(list);
        }
        return new UnmodifiableList(list);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes18.dex */
    public static class UnmodifiableList<E> extends UnmodifiableCollection<E> implements List<E>, List<E> {
        private static final long serialVersionUID = -283967356065247728L;
        final List<? extends E> list;

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableList != java.util.DesugarCollections$UnmodifiableList<E> */
        UnmodifiableList(List<? extends E> list) {
            super(list);
            this.list = list;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableList != java.util.DesugarCollections$UnmodifiableList<E> */
        @Override // java.util.Collection, java.util.List
        public boolean equals(Object o) {
            return o == this || this.list.equals(o);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableList != java.util.DesugarCollections$UnmodifiableList<E> */
        @Override // java.util.Collection, java.util.List
        public int hashCode() {
            return this.list.hashCode();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableList != java.util.DesugarCollections$UnmodifiableList<E> */
        @Override // java.util.List
        public E get(int index) {
            return this.list.get(index);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableList != java.util.DesugarCollections$UnmodifiableList<E> */
        @Override // java.util.List
        public E set(int index, E element) {
            throw new UnsupportedOperationException();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableList != java.util.DesugarCollections$UnmodifiableList<E> */
        @Override // java.util.List
        public void add(int index, E element) {
            throw new UnsupportedOperationException();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableList != java.util.DesugarCollections$UnmodifiableList<E> */
        @Override // java.util.List
        public E remove(int index) {
            throw new UnsupportedOperationException();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableList != java.util.DesugarCollections$UnmodifiableList<E> */
        @Override // java.util.List
        public int indexOf(Object o) {
            return this.list.indexOf(o);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableList != java.util.DesugarCollections$UnmodifiableList<E> */
        @Override // java.util.List
        public int lastIndexOf(Object o) {
            return this.list.lastIndexOf(o);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableList != java.util.DesugarCollections$UnmodifiableList<E> */
        @Override // java.util.List
        public boolean addAll(int index, java.util.Collection<? extends E> c) {
            throw new UnsupportedOperationException();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableList != java.util.DesugarCollections$UnmodifiableList<E> */
        @Override // java.util.List, p010j$.util.List
        public void replaceAll(UnaryOperator<E> operator) {
            throw new UnsupportedOperationException();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableList != java.util.DesugarCollections$UnmodifiableList<E> */
        @Override // java.util.List, p010j$.util.List
        public void sort(Comparator<? super E> c) {
            throw new UnsupportedOperationException();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableList != java.util.DesugarCollections$UnmodifiableList<E> */
        @Override // java.util.List
        public ListIterator<E> listIterator() {
            return listIterator(0);
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* renamed from: j$.util.DesugarCollections$UnmodifiableList$1 */
        /* loaded from: classes18.dex */
        public class C26221 implements ListIterator<E>, Iterator<E> {

            /* renamed from: i */
            private final ListIterator<? extends E> f793i;
            final /* synthetic */ int val$index;

            C26221(int i) {
                this.val$index = i;
                this.f793i = UnmodifiableList.this.list.listIterator(this.val$index);
            }

            @Override // java.util.ListIterator, java.util.Iterator
            public boolean hasNext() {
                return this.f793i.hasNext();
            }

            @Override // java.util.ListIterator, java.util.Iterator
            public E next() {
                return this.f793i.next();
            }

            @Override // java.util.ListIterator
            public boolean hasPrevious() {
                return this.f793i.hasPrevious();
            }

            @Override // java.util.ListIterator
            public E previous() {
                return this.f793i.previous();
            }

            @Override // java.util.ListIterator
            public int nextIndex() {
                return this.f793i.nextIndex();
            }

            @Override // java.util.ListIterator
            public int previousIndex() {
                return this.f793i.previousIndex();
            }

            @Override // java.util.ListIterator, java.util.Iterator
            public void remove() {
                throw new UnsupportedOperationException();
            }

            @Override // java.util.ListIterator
            public void set(E e) {
                throw new UnsupportedOperationException();
            }

            @Override // java.util.ListIterator
            public void add(E e) {
                throw new UnsupportedOperationException();
            }

            @Override // java.util.Iterator, p010j$.util.Iterator
            public void forEachRemaining(Consumer<? super E> action) {
                Iterator.EL.forEachRemaining(this.f793i, action);
            }
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableList != java.util.DesugarCollections$UnmodifiableList<E> */
        @Override // java.util.List
        public ListIterator<E> listIterator(int index) {
            return new C26221(index);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableList != java.util.DesugarCollections$UnmodifiableList<E> */
        @Override // java.util.List
        public List<E> subList(int fromIndex, int toIndex) {
            return new UnmodifiableList(this.list.subList(fromIndex, toIndex));
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableList != java.util.DesugarCollections$UnmodifiableList<E> */
        private Object readResolve() {
            return this.list instanceof RandomAccess ? new UnmodifiableRandomAccessList(this.list) : this;
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes18.dex */
    public static class UnmodifiableRandomAccessList<E> extends UnmodifiableList<E> implements RandomAccess {
        private static final long serialVersionUID = -2542308836966382001L;

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableRandomAccessList != java.util.DesugarCollections$UnmodifiableRandomAccessList<E> */
        UnmodifiableRandomAccessList(List<? extends E> list) {
            super(list);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableRandomAccessList != java.util.DesugarCollections$UnmodifiableRandomAccessList<E> */
        @Override // j$.util.DesugarCollections.UnmodifiableList, java.util.List
        public List<E> subList(int fromIndex, int toIndex) {
            return new UnmodifiableRandomAccessList(this.list.subList(fromIndex, toIndex));
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableRandomAccessList != java.util.DesugarCollections$UnmodifiableRandomAccessList<E> */
        private Object writeReplace() {
            return new UnmodifiableList(this.list);
        }
    }

    public static <K, V> Map<K, V> unmodifiableMap(Map<? extends K, ? extends V> m) {
        return new UnmodifiableMap(m);
    }

    /* loaded from: classes18.dex */
    private static class UnmodifiableMap<K, V> implements Map<K, V>, Serializable, Map<K, V> {
        private static final long serialVersionUID = -1034234728574286014L;
        private transient Set<Map.Entry<K, V>> entrySet;
        private transient Set<K> keySet;

        /* renamed from: m */
        private final Map<? extends K, ? extends V> f794m;
        private transient java.util.Collection<V> values;

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableMap != java.util.DesugarCollections$UnmodifiableMap<K, V> */
        UnmodifiableMap(Map<? extends K, ? extends V> m) {
            if (m == null) {
                throw new NullPointerException();
            }
            this.f794m = m;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableMap != java.util.DesugarCollections$UnmodifiableMap<K, V> */
        @Override // java.util.Map
        public int size() {
            return this.f794m.size();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableMap != java.util.DesugarCollections$UnmodifiableMap<K, V> */
        @Override // java.util.Map
        public boolean isEmpty() {
            return this.f794m.isEmpty();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableMap != java.util.DesugarCollections$UnmodifiableMap<K, V> */
        @Override // java.util.Map
        public boolean containsKey(Object key) {
            return this.f794m.containsKey(key);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableMap != java.util.DesugarCollections$UnmodifiableMap<K, V> */
        @Override // java.util.Map
        public boolean containsValue(Object val) {
            return this.f794m.containsValue(val);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableMap != java.util.DesugarCollections$UnmodifiableMap<K, V> */
        @Override // java.util.Map
        public V get(Object key) {
            return this.f794m.get(key);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableMap != java.util.DesugarCollections$UnmodifiableMap<K, V> */
        @Override // java.util.Map
        public V put(K key, V value) {
            throw new UnsupportedOperationException();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableMap != java.util.DesugarCollections$UnmodifiableMap<K, V> */
        @Override // java.util.Map
        public V remove(Object key) {
            throw new UnsupportedOperationException();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableMap != java.util.DesugarCollections$UnmodifiableMap<K, V> */
        @Override // java.util.Map
        public void putAll(Map<? extends K, ? extends V> m) {
            throw new UnsupportedOperationException();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableMap != java.util.DesugarCollections$UnmodifiableMap<K, V> */
        @Override // java.util.Map
        public void clear() {
            throw new UnsupportedOperationException();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableMap != java.util.DesugarCollections$UnmodifiableMap<K, V> */
        @Override // java.util.Map
        public Set<K> keySet() {
            if (this.keySet == null) {
                this.keySet = DesugarCollections.unmodifiableSet(this.f794m.keySet());
            }
            return this.keySet;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableMap != java.util.DesugarCollections$UnmodifiableMap<K, V> */
        @Override // java.util.Map
        public Set<Map.Entry<K, V>> entrySet() {
            if (this.entrySet == null) {
                this.entrySet = new UnmodifiableEntrySet(this.f794m.entrySet());
            }
            return this.entrySet;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableMap != java.util.DesugarCollections$UnmodifiableMap<K, V> */
        @Override // java.util.Map
        public java.util.Collection<V> values() {
            if (this.values == null) {
                this.values = DesugarCollections.unmodifiableCollection(this.f794m.values());
            }
            return this.values;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableMap != java.util.DesugarCollections$UnmodifiableMap<K, V> */
        @Override // java.util.Map
        public boolean equals(Object o) {
            return o == this || this.f794m.equals(o);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableMap != java.util.DesugarCollections$UnmodifiableMap<K, V> */
        @Override // java.util.Map
        public int hashCode() {
            return this.f794m.hashCode();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableMap != java.util.DesugarCollections$UnmodifiableMap<K, V> */
        public String toString() {
            return this.f794m.toString();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableMap != java.util.DesugarCollections$UnmodifiableMap<K, V> */
        @Override // java.util.Map, p010j$.util.Map
        public V getOrDefault(Object obj, V v) {
            return (V) Map.EL.getOrDefault(this.f794m, obj, v);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableMap != java.util.DesugarCollections$UnmodifiableMap<K, V> */
        @Override // java.util.Map, p010j$.util.Map
        public void forEach(BiConsumer<? super K, ? super V> action) {
            Map.EL.forEach(this.f794m, action);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableMap != java.util.DesugarCollections$UnmodifiableMap<K, V> */
        @Override // java.util.Map, p010j$.util.Map
        public void replaceAll(BiFunction<? super K, ? super V, ? extends V> function) {
            throw new UnsupportedOperationException();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableMap != java.util.DesugarCollections$UnmodifiableMap<K, V> */
        @Override // java.util.Map, p010j$.util.Map
        public V putIfAbsent(K key, V value) {
            throw new UnsupportedOperationException();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableMap != java.util.DesugarCollections$UnmodifiableMap<K, V> */
        @Override // java.util.Map, p010j$.util.Map
        public boolean remove(Object key, Object value) {
            throw new UnsupportedOperationException();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableMap != java.util.DesugarCollections$UnmodifiableMap<K, V> */
        @Override // java.util.Map, p010j$.util.Map
        public boolean replace(K key, V oldValue, V newValue) {
            throw new UnsupportedOperationException();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableMap != java.util.DesugarCollections$UnmodifiableMap<K, V> */
        @Override // java.util.Map, p010j$.util.Map
        public V replace(K key, V value) {
            throw new UnsupportedOperationException();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableMap != java.util.DesugarCollections$UnmodifiableMap<K, V> */
        @Override // java.util.Map, p010j$.util.Map
        public V computeIfAbsent(K key, Function<? super K, ? extends V> mappingFunction) {
            throw new UnsupportedOperationException();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableMap != java.util.DesugarCollections$UnmodifiableMap<K, V> */
        @Override // java.util.Map, p010j$.util.Map
        public V computeIfPresent(K key, BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
            throw new UnsupportedOperationException();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableMap != java.util.DesugarCollections$UnmodifiableMap<K, V> */
        @Override // java.util.Map, p010j$.util.Map
        public V compute(K key, BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
            throw new UnsupportedOperationException();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableMap != java.util.DesugarCollections$UnmodifiableMap<K, V> */
        @Override // java.util.Map, p010j$.util.Map
        public V merge(K key, V value, BiFunction<? super V, ? super V, ? extends V> remappingFunction) {
            throw new UnsupportedOperationException();
        }

        /* loaded from: classes18.dex */
        static class UnmodifiableEntrySet<K, V> extends UnmodifiableSet<Map.Entry<K, V>> {
            private static final long serialVersionUID = 7854390611657943733L;

            /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableMap$UnmodifiableEntrySet != java.util.DesugarCollections$UnmodifiableMap$UnmodifiableEntrySet<K, V> */
            UnmodifiableEntrySet(Set<? extends Map.Entry<? extends K, ? extends V>> s) {
                super(s);
            }

            static <K, V> Consumer<Map.Entry<? extends K, ? extends V>> entryConsumer(final Consumer<? super Map.Entry<K, V>> action) {
                return new Consumer() { // from class: j$.util.DesugarCollections$UnmodifiableMap$UnmodifiableEntrySet$$ExternalSyntheticLambda0
                    @Override // java.util.function.Consumer
                    public final void accept(Object obj) {
                        Consumer.this.accept(new DesugarCollections.UnmodifiableMap.UnmodifiableEntrySet.UnmodifiableEntry((Map.Entry) obj));
                    }

                    @Override // java.util.function.Consumer
                    public /* synthetic */ Consumer andThen(Consumer consumer) {
                        return Consumer$CC.$default$andThen(this, consumer);
                    }
                };
            }

            /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableMap$UnmodifiableEntrySet != java.util.DesugarCollections$UnmodifiableMap$UnmodifiableEntrySet<K, V> */
            @Override // j$.util.DesugarCollections.UnmodifiableCollection, java.lang.Iterable, p010j$.util.Collection, p010j$.lang.Iterable
            public void forEach(Consumer<? super Map.Entry<K, V>> action) {
                Objects.requireNonNull(action);
                Collection.EL.forEach(this.f791c, entryConsumer(action));
            }

            /* JADX INFO: Access modifiers changed from: package-private */
            /* loaded from: classes18.dex */
            public static final class UnmodifiableEntrySetSpliterator<K, V> implements Spliterator<Map.Entry<K, V>> {

                /* renamed from: s */
                final Spliterator<Map.Entry<K, V>> f797s;

                /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableMap$UnmodifiableEntrySet$UnmodifiableEntrySetSpliterator != java.util.DesugarCollections$UnmodifiableMap$UnmodifiableEntrySet$UnmodifiableEntrySetSpliterator<K, V> */
                /* JADX WARN: Generic types in debug info not equals: j$.util.Spliterator != java.util.Spliterator<java.util.Map$Entry<K, V>> */
                UnmodifiableEntrySetSpliterator(Spliterator<Map.Entry<K, V>> spliterator) {
                    this.f797s = spliterator;
                }

                /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableMap$UnmodifiableEntrySet$UnmodifiableEntrySetSpliterator != java.util.DesugarCollections$UnmodifiableMap$UnmodifiableEntrySet$UnmodifiableEntrySetSpliterator<K, V> */
                @Override // p010j$.util.Spliterator
                public boolean tryAdvance(Consumer<? super Map.Entry<K, V>> action) {
                    Objects.requireNonNull(action);
                    return this.f797s.tryAdvance(UnmodifiableEntrySet.entryConsumer(action));
                }

                /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableMap$UnmodifiableEntrySet$UnmodifiableEntrySetSpliterator != java.util.DesugarCollections$UnmodifiableMap$UnmodifiableEntrySet$UnmodifiableEntrySetSpliterator<K, V> */
                @Override // p010j$.util.Spliterator
                public void forEachRemaining(Consumer<? super Map.Entry<K, V>> action) {
                    Objects.requireNonNull(action);
                    this.f797s.forEachRemaining(UnmodifiableEntrySet.entryConsumer(action));
                }

                /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableMap$UnmodifiableEntrySet$UnmodifiableEntrySetSpliterator != java.util.DesugarCollections$UnmodifiableMap$UnmodifiableEntrySet$UnmodifiableEntrySetSpliterator<K, V> */
                /* JADX WARN: Generic types in debug info not equals: j$.util.Spliterator != java.util.Spliterator<java.util.Map$Entry<K, V>> */
                @Override // p010j$.util.Spliterator
                public Spliterator<Map.Entry<K, V>> trySplit() {
                    Spliterator<Map.Entry<K, V>> trySplit = this.f797s.trySplit();
                    if (trySplit == null) {
                        return null;
                    }
                    return new UnmodifiableEntrySetSpliterator(trySplit);
                }

                /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableMap$UnmodifiableEntrySet$UnmodifiableEntrySetSpliterator != java.util.DesugarCollections$UnmodifiableMap$UnmodifiableEntrySet$UnmodifiableEntrySetSpliterator<K, V> */
                @Override // p010j$.util.Spliterator
                public long estimateSize() {
                    return this.f797s.estimateSize();
                }

                /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableMap$UnmodifiableEntrySet$UnmodifiableEntrySetSpliterator != java.util.DesugarCollections$UnmodifiableMap$UnmodifiableEntrySet$UnmodifiableEntrySetSpliterator<K, V> */
                @Override // p010j$.util.Spliterator
                public long getExactSizeIfKnown() {
                    return this.f797s.getExactSizeIfKnown();
                }

                /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableMap$UnmodifiableEntrySet$UnmodifiableEntrySetSpliterator != java.util.DesugarCollections$UnmodifiableMap$UnmodifiableEntrySet$UnmodifiableEntrySetSpliterator<K, V> */
                @Override // p010j$.util.Spliterator
                public int characteristics() {
                    return this.f797s.characteristics();
                }

                /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableMap$UnmodifiableEntrySet$UnmodifiableEntrySetSpliterator != java.util.DesugarCollections$UnmodifiableMap$UnmodifiableEntrySet$UnmodifiableEntrySetSpliterator<K, V> */
                @Override // p010j$.util.Spliterator
                public boolean hasCharacteristics(int characteristics) {
                    return this.f797s.hasCharacteristics(characteristics);
                }

                /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableMap$UnmodifiableEntrySet$UnmodifiableEntrySetSpliterator != java.util.DesugarCollections$UnmodifiableMap$UnmodifiableEntrySet$UnmodifiableEntrySetSpliterator<K, V> */
                @Override // p010j$.util.Spliterator
                public Comparator<? super Map.Entry<K, V>> getComparator() {
                    return this.f797s.getComparator();
                }
            }

            /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableMap$UnmodifiableEntrySet != java.util.DesugarCollections$UnmodifiableMap$UnmodifiableEntrySet<K, V> */
            @Override // j$.util.DesugarCollections.UnmodifiableCollection, java.util.Collection, java.lang.Iterable, p010j$.util.Collection, p010j$.lang.Iterable
            public Spliterator<Map.Entry<K, V>> spliterator() {
                return new UnmodifiableEntrySetSpliterator(Collection.EL.spliterator(this.f791c));
            }

            /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableMap$UnmodifiableEntrySet != java.util.DesugarCollections$UnmodifiableMap$UnmodifiableEntrySet<K, V> */
            @Override // j$.util.DesugarCollections.UnmodifiableCollection, java.util.Collection, p010j$.util.Collection
            public p010j$.util.stream.Stream<Map.Entry<K, V>> stream() {
                return StreamSupport.stream(spliterator(), false);
            }

            /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableMap$UnmodifiableEntrySet != java.util.DesugarCollections$UnmodifiableMap$UnmodifiableEntrySet<K, V> */
            @Override // j$.util.DesugarCollections.UnmodifiableCollection, java.util.Collection, p010j$.util.Collection
            public p010j$.util.stream.Stream<Map.Entry<K, V>> parallelStream() {
                return StreamSupport.stream(spliterator(), true);
            }

            /* renamed from: j$.util.DesugarCollections$UnmodifiableMap$UnmodifiableEntrySet$1 */
            /* loaded from: classes18.dex */
            class C26231 implements java.util.Iterator<Map.Entry<K, V>>, Iterator<Map.Entry<K, V>> {

                /* renamed from: i */
                private final java.util.Iterator<? extends Map.Entry<? extends K, ? extends V>> f795i;

                C26231() {
                    this.f795i = UnmodifiableEntrySet.this.f791c.iterator();
                }

                @Override // java.util.Iterator
                public boolean hasNext() {
                    return this.f795i.hasNext();
                }

                @Override // java.util.Iterator
                public Map.Entry<K, V> next() {
                    return new UnmodifiableEntry(this.f795i.next());
                }

                @Override // java.util.Iterator
                public void remove() {
                    throw new UnsupportedOperationException();
                }

                @Override // java.util.Iterator, p010j$.util.Iterator
                public void forEachRemaining(Consumer<? super Map.Entry<K, V>> action) {
                    Iterator.EL.forEachRemaining(this.f795i, UnmodifiableEntrySet.entryConsumer(action));
                }
            }

            /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableMap$UnmodifiableEntrySet != java.util.DesugarCollections$UnmodifiableMap$UnmodifiableEntrySet<K, V> */
            @Override // j$.util.DesugarCollections.UnmodifiableCollection, java.util.Collection, java.lang.Iterable
            public java.util.Iterator<Map.Entry<K, V>> iterator() {
                return new C26231();
            }

            /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableMap$UnmodifiableEntrySet != java.util.DesugarCollections$UnmodifiableMap$UnmodifiableEntrySet<K, V> */
            @Override // j$.util.DesugarCollections.UnmodifiableCollection, java.util.Collection
            public Object[] toArray() {
                Object[] a = this.f791c.toArray();
                for (int i = 0; i < a.length; i++) {
                    a[i] = new UnmodifiableEntry((Map.Entry) a[i]);
                }
                return a;
            }

            /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableMap$UnmodifiableEntrySet != java.util.DesugarCollections$UnmodifiableMap$UnmodifiableEntrySet<K, V> */
            /* JADX WARN: Multi-variable type inference failed */
            @Override // j$.util.DesugarCollections.UnmodifiableCollection, java.util.Collection
            public <T> T[] toArray(T[] tArr) {
                T[] tArr2 = (T[]) this.f791c.toArray(tArr.length == 0 ? tArr : Arrays.copyOf(tArr, 0));
                for (int i = 0; i < tArr2.length; i++) {
                    tArr2[i] = new UnmodifiableEntry((Map.Entry) tArr2[i]);
                }
                if (tArr2.length > tArr.length) {
                    return tArr2;
                }
                System.arraycopy(tArr2, 0, tArr, 0, tArr2.length);
                if (tArr.length > tArr2.length) {
                    tArr[tArr2.length] = null;
                }
                return tArr;
            }

            /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableMap$UnmodifiableEntrySet != java.util.DesugarCollections$UnmodifiableMap$UnmodifiableEntrySet<K, V> */
            @Override // j$.util.DesugarCollections.UnmodifiableCollection, java.util.Collection
            public boolean contains(Object o) {
                if (!(o instanceof Map.Entry)) {
                    return false;
                }
                return this.f791c.contains(new UnmodifiableEntry((Map.Entry) o));
            }

            /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableMap$UnmodifiableEntrySet != java.util.DesugarCollections$UnmodifiableMap$UnmodifiableEntrySet<K, V> */
            @Override // j$.util.DesugarCollections.UnmodifiableCollection, java.util.Collection
            public boolean containsAll(java.util.Collection<?> coll) {
                for (Object e : coll) {
                    if (!contains(e)) {
                        return false;
                    }
                }
                return true;
            }

            /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableMap$UnmodifiableEntrySet != java.util.DesugarCollections$UnmodifiableMap$UnmodifiableEntrySet<K, V> */
            @Override // j$.util.DesugarCollections.UnmodifiableSet, java.util.Collection, java.util.Set
            public boolean equals(Object o) {
                if (o == this) {
                    return true;
                }
                if (!(o instanceof Set)) {
                    return false;
                }
                Set<?> s = (Set) o;
                if (s.size() != this.f791c.size()) {
                    return false;
                }
                return containsAll(s);
            }

            /* JADX INFO: Access modifiers changed from: private */
            /* loaded from: classes18.dex */
            public static class UnmodifiableEntry<K, V> implements Map.Entry<K, V> {

                /* renamed from: e */
                private Map.Entry<? extends K, ? extends V> f796e;

                /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableMap$UnmodifiableEntrySet$UnmodifiableEntry != java.util.DesugarCollections$UnmodifiableMap$UnmodifiableEntrySet$UnmodifiableEntry<K, V> */
                UnmodifiableEntry(Map.Entry<? extends K, ? extends V> e) {
                    this.f796e = (Map.Entry) Objects.requireNonNull(e);
                }

                /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableMap$UnmodifiableEntrySet$UnmodifiableEntry != java.util.DesugarCollections$UnmodifiableMap$UnmodifiableEntrySet$UnmodifiableEntry<K, V> */
                @Override // java.util.Map.Entry
                public K getKey() {
                    return this.f796e.getKey();
                }

                /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableMap$UnmodifiableEntrySet$UnmodifiableEntry != java.util.DesugarCollections$UnmodifiableMap$UnmodifiableEntrySet$UnmodifiableEntry<K, V> */
                @Override // java.util.Map.Entry
                public V getValue() {
                    return this.f796e.getValue();
                }

                /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableMap$UnmodifiableEntrySet$UnmodifiableEntry != java.util.DesugarCollections$UnmodifiableMap$UnmodifiableEntrySet$UnmodifiableEntry<K, V> */
                @Override // java.util.Map.Entry
                public V setValue(V value) {
                    throw new UnsupportedOperationException();
                }

                /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableMap$UnmodifiableEntrySet$UnmodifiableEntry != java.util.DesugarCollections$UnmodifiableMap$UnmodifiableEntrySet$UnmodifiableEntry<K, V> */
                @Override // java.util.Map.Entry
                public int hashCode() {
                    return this.f796e.hashCode();
                }

                /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableMap$UnmodifiableEntrySet$UnmodifiableEntry != java.util.DesugarCollections$UnmodifiableMap$UnmodifiableEntrySet$UnmodifiableEntry<K, V> */
                @Override // java.util.Map.Entry
                public boolean equals(Object o) {
                    if (this == o) {
                        return true;
                    }
                    if (!(o instanceof Map.Entry)) {
                        return false;
                    }
                    Map.Entry<?, ?> t = (Map.Entry) o;
                    return DesugarCollections.m788eq(this.f796e.getKey(), t.getKey()) && DesugarCollections.m788eq(this.f796e.getValue(), t.getValue());
                }

                /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableMap$UnmodifiableEntrySet$UnmodifiableEntry != java.util.DesugarCollections$UnmodifiableMap$UnmodifiableEntrySet$UnmodifiableEntry<K, V> */
                public String toString() {
                    return this.f796e.toString();
                }
            }
        }
    }

    public static <K, V> SortedMap<K, V> unmodifiableSortedMap(SortedMap<K, ? extends V> m) {
        return new UnmodifiableSortedMap(m);
    }

    /* loaded from: classes18.dex */
    static class UnmodifiableSortedMap<K, V> extends UnmodifiableMap<K, V> implements SortedMap<K, V>, Serializable, Map<K, V> {
        private static final long serialVersionUID = -8806743815996713206L;

        /* renamed from: sm */
        private final SortedMap<K, ? extends V> f798sm;

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableSortedMap != java.util.DesugarCollections$UnmodifiableSortedMap<K, V> */
        UnmodifiableSortedMap(SortedMap<K, ? extends V> m) {
            super(m);
            this.f798sm = m;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableSortedMap != java.util.DesugarCollections$UnmodifiableSortedMap<K, V> */
        @Override // java.util.SortedMap
        public Comparator<? super K> comparator() {
            return this.f798sm.comparator();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableSortedMap != java.util.DesugarCollections$UnmodifiableSortedMap<K, V> */
        @Override // java.util.SortedMap
        public SortedMap<K, V> subMap(K fromKey, K toKey) {
            return new UnmodifiableSortedMap(this.f798sm.subMap(fromKey, toKey));
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableSortedMap != java.util.DesugarCollections$UnmodifiableSortedMap<K, V> */
        @Override // java.util.SortedMap
        public SortedMap<K, V> headMap(K toKey) {
            return new UnmodifiableSortedMap(this.f798sm.headMap(toKey));
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableSortedMap != java.util.DesugarCollections$UnmodifiableSortedMap<K, V> */
        @Override // java.util.SortedMap
        public SortedMap<K, V> tailMap(K fromKey) {
            return new UnmodifiableSortedMap(this.f798sm.tailMap(fromKey));
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableSortedMap != java.util.DesugarCollections$UnmodifiableSortedMap<K, V> */
        @Override // java.util.SortedMap
        public K firstKey() {
            return this.f798sm.firstKey();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$UnmodifiableSortedMap != java.util.DesugarCollections$UnmodifiableSortedMap<K, V> */
        @Override // java.util.SortedMap
        public K lastKey() {
            return this.f798sm.lastKey();
        }
    }

    public static <T> java.util.Collection<T> bridge_synchronizedCollection(java.util.Collection<T> c, Object mutex) {
        return synchronizedCollection(c, mutex);
    }

    public static <T> Set<T> bridge_synchronizedSet(Set<T> s, Object mutex) {
        return synchronizedSet(s, mutex);
    }

    public static <T> List<T> bridge_synchronizedList(List<T> l, Object mutex) {
        return synchronizedList(l, mutex);
    }

    public static <T> java.util.Collection<T> synchronizedCollection(java.util.Collection<T> c) {
        return new SynchronizedCollection(c);
    }

    static <T> java.util.Collection<T> synchronizedCollection(java.util.Collection<T> c, Object mutex) {
        return new SynchronizedCollection(c, mutex);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes18.dex */
    public static class SynchronizedCollection<E> implements java.util.Collection<E>, Serializable, Collection<E> {
        private static final long serialVersionUID = 3053995032091335093L;

        /* renamed from: c */
        final java.util.Collection<E> f787c;
        final Object mutex;

        @Override // java.util.Collection
        public /* synthetic */ java.util.stream.Stream parallelStream() {
            return Stream.Wrapper.convert(parallelStream());
        }

        @Override // java.util.Collection, java.lang.Iterable
        public /* synthetic */ java.util.Spliterator spliterator() {
            return Spliterator.Wrapper.convert(spliterator());
        }

        @Override // java.util.Collection
        public /* synthetic */ java.util.stream.Stream stream() {
            return Stream.Wrapper.convert(stream());
        }

        @Override // java.util.Collection, p010j$.util.Collection
        public /* synthetic */ Object[] toArray(IntFunction intFunction) {
            return Collection.CC.$default$toArray(this, intFunction);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedCollection != java.util.DesugarCollections$SynchronizedCollection<E> */
        SynchronizedCollection(java.util.Collection<E> c) {
            this.f787c = (java.util.Collection) Objects.requireNonNull(c);
            this.mutex = this;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedCollection != java.util.DesugarCollections$SynchronizedCollection<E> */
        SynchronizedCollection(java.util.Collection<E> c, Object mutex) {
            this.f787c = (java.util.Collection) Objects.requireNonNull(c);
            this.mutex = Objects.requireNonNull(mutex);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedCollection != java.util.DesugarCollections$SynchronizedCollection<E> */
        @Override // java.util.Collection
        public int size() {
            int size;
            synchronized (this.mutex) {
                size = this.f787c.size();
            }
            return size;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedCollection != java.util.DesugarCollections$SynchronizedCollection<E> */
        @Override // java.util.Collection
        public boolean isEmpty() {
            boolean isEmpty;
            synchronized (this.mutex) {
                isEmpty = this.f787c.isEmpty();
            }
            return isEmpty;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedCollection != java.util.DesugarCollections$SynchronizedCollection<E> */
        @Override // java.util.Collection
        public boolean contains(Object o) {
            boolean contains;
            synchronized (this.mutex) {
                contains = this.f787c.contains(o);
            }
            return contains;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedCollection != java.util.DesugarCollections$SynchronizedCollection<E> */
        @Override // java.util.Collection
        public Object[] toArray() {
            Object[] array;
            synchronized (this.mutex) {
                array = this.f787c.toArray();
            }
            return array;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedCollection != java.util.DesugarCollections$SynchronizedCollection<E> */
        @Override // java.util.Collection
        public <T> T[] toArray(T[] tArr) {
            T[] tArr2;
            synchronized (this.mutex) {
                tArr2 = (T[]) this.f787c.toArray(tArr);
            }
            return tArr2;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedCollection != java.util.DesugarCollections$SynchronizedCollection<E> */
        @Override // java.util.Collection, java.lang.Iterable
        public java.util.Iterator<E> iterator() {
            return this.f787c.iterator();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedCollection != java.util.DesugarCollections$SynchronizedCollection<E> */
        @Override // java.util.Collection
        public boolean add(E e) {
            boolean add;
            synchronized (this.mutex) {
                add = this.f787c.add(e);
            }
            return add;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedCollection != java.util.DesugarCollections$SynchronizedCollection<E> */
        @Override // java.util.Collection
        public boolean remove(Object o) {
            boolean remove;
            synchronized (this.mutex) {
                remove = this.f787c.remove(o);
            }
            return remove;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedCollection != java.util.DesugarCollections$SynchronizedCollection<E> */
        @Override // java.util.Collection
        public boolean containsAll(java.util.Collection<?> coll) {
            boolean containsAll;
            synchronized (this.mutex) {
                containsAll = this.f787c.containsAll(coll);
            }
            return containsAll;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedCollection != java.util.DesugarCollections$SynchronizedCollection<E> */
        @Override // java.util.Collection
        public boolean addAll(java.util.Collection<? extends E> coll) {
            boolean addAll;
            synchronized (this.mutex) {
                addAll = this.f787c.addAll(coll);
            }
            return addAll;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedCollection != java.util.DesugarCollections$SynchronizedCollection<E> */
        @Override // java.util.Collection
        public boolean removeAll(java.util.Collection<?> coll) {
            boolean removeAll;
            synchronized (this.mutex) {
                removeAll = this.f787c.removeAll(coll);
            }
            return removeAll;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedCollection != java.util.DesugarCollections$SynchronizedCollection<E> */
        @Override // java.util.Collection
        public boolean retainAll(java.util.Collection<?> coll) {
            boolean retainAll;
            synchronized (this.mutex) {
                retainAll = this.f787c.retainAll(coll);
            }
            return retainAll;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedCollection != java.util.DesugarCollections$SynchronizedCollection<E> */
        @Override // java.util.Collection
        public void clear() {
            synchronized (this.mutex) {
                this.f787c.clear();
            }
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedCollection != java.util.DesugarCollections$SynchronizedCollection<E> */
        public String toString() {
            String obj;
            synchronized (this.mutex) {
                obj = this.f787c.toString();
            }
            return obj;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedCollection != java.util.DesugarCollections$SynchronizedCollection<E> */
        @Override // java.lang.Iterable, p010j$.util.Collection, p010j$.lang.Iterable
        public void forEach(Consumer<? super E> consumer) {
            synchronized (this.mutex) {
                Collection.EL.forEach(this.f787c, consumer);
            }
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedCollection != java.util.DesugarCollections$SynchronizedCollection<E> */
        @Override // java.util.Collection, p010j$.util.Collection
        public boolean removeIf(Predicate<? super E> filter) {
            boolean removeIf;
            synchronized (this.mutex) {
                removeIf = Collection.EL.removeIf(this.f787c, filter);
            }
            return removeIf;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedCollection != java.util.DesugarCollections$SynchronizedCollection<E> */
        @Override // java.util.Collection, java.lang.Iterable, p010j$.util.Collection, p010j$.lang.Iterable
        public Spliterator<E> spliterator() {
            return Collection.EL.spliterator(this.f787c);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedCollection != java.util.DesugarCollections$SynchronizedCollection<E> */
        @Override // java.util.Collection, p010j$.util.Collection
        public p010j$.util.stream.Stream<E> stream() {
            return Collection.EL.stream(this.f787c);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedCollection != java.util.DesugarCollections$SynchronizedCollection<E> */
        @Override // java.util.Collection, p010j$.util.Collection
        public p010j$.util.stream.Stream<E> parallelStream() {
            return Collection.EL.parallelStream(this.f787c);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedCollection != java.util.DesugarCollections$SynchronizedCollection<E> */
        private void writeObject(ObjectOutputStream s) {
            synchronized (this.mutex) {
                s.defaultWriteObject();
            }
        }
    }

    public static <T> Set<T> synchronizedSet(Set<T> s) {
        return new SynchronizedSet(s);
    }

    static <T> Set<T> synchronizedSet(Set<T> s, Object mutex) {
        return new SynchronizedSet(s, mutex);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes18.dex */
    public static class SynchronizedSet<E> extends SynchronizedCollection<E> implements Set<E>, Set<E> {
        private static final long serialVersionUID = 487447009682186044L;

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedSet != java.util.DesugarCollections$SynchronizedSet<E> */
        SynchronizedSet(Set<E> s) {
            super(s);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedSet != java.util.DesugarCollections$SynchronizedSet<E> */
        SynchronizedSet(Set<E> s, Object mutex) {
            super(s, mutex);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedSet != java.util.DesugarCollections$SynchronizedSet<E> */
        @Override // java.util.Collection, java.util.Set
        public boolean equals(Object o) {
            boolean equals;
            if (this == o) {
                return true;
            }
            synchronized (this.mutex) {
                equals = this.f787c.equals(o);
            }
            return equals;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedSet != java.util.DesugarCollections$SynchronizedSet<E> */
        @Override // java.util.Collection, java.util.Set
        public int hashCode() {
            int hashCode;
            synchronized (this.mutex) {
                hashCode = this.f787c.hashCode();
            }
            return hashCode;
        }
    }

    public static <T> SortedSet<T> synchronizedSortedSet(SortedSet<T> s) {
        return new SynchronizedSortedSet(s);
    }

    /* loaded from: classes18.dex */
    static class SynchronizedSortedSet<E> extends SynchronizedSet<E> implements SortedSet<E>, SortedSet<E> {
        private static final long serialVersionUID = 8695801310862127406L;

        /* renamed from: ss */
        private final SortedSet<E> f790ss;

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedSortedSet != java.util.DesugarCollections$SynchronizedSortedSet<E> */
        SynchronizedSortedSet(SortedSet<E> s) {
            super(s);
            this.f790ss = s;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedSortedSet != java.util.DesugarCollections$SynchronizedSortedSet<E> */
        SynchronizedSortedSet(SortedSet<E> s, Object mutex) {
            super(s, mutex);
            this.f790ss = s;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedSortedSet != java.util.DesugarCollections$SynchronizedSortedSet<E> */
        @Override // java.util.SortedSet
        public Comparator<? super E> comparator() {
            Comparator<? super E> comparator;
            synchronized (this.mutex) {
                comparator = this.f790ss.comparator();
            }
            return comparator;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedSortedSet != java.util.DesugarCollections$SynchronizedSortedSet<E> */
        @Override // java.util.SortedSet
        public SortedSet<E> subSet(E fromElement, E toElement) {
            SynchronizedSortedSet synchronizedSortedSet;
            synchronized (this.mutex) {
                synchronizedSortedSet = new SynchronizedSortedSet(this.f790ss.subSet(fromElement, toElement), this.mutex);
            }
            return synchronizedSortedSet;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedSortedSet != java.util.DesugarCollections$SynchronizedSortedSet<E> */
        @Override // java.util.SortedSet
        public SortedSet<E> headSet(E toElement) {
            SynchronizedSortedSet synchronizedSortedSet;
            synchronized (this.mutex) {
                synchronizedSortedSet = new SynchronizedSortedSet(this.f790ss.headSet(toElement), this.mutex);
            }
            return synchronizedSortedSet;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedSortedSet != java.util.DesugarCollections$SynchronizedSortedSet<E> */
        @Override // java.util.SortedSet
        public SortedSet<E> tailSet(E fromElement) {
            SynchronizedSortedSet synchronizedSortedSet;
            synchronized (this.mutex) {
                synchronizedSortedSet = new SynchronizedSortedSet(this.f790ss.tailSet(fromElement), this.mutex);
            }
            return synchronizedSortedSet;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedSortedSet != java.util.DesugarCollections$SynchronizedSortedSet<E> */
        @Override // java.util.SortedSet
        public E first() {
            E first;
            synchronized (this.mutex) {
                first = this.f790ss.first();
            }
            return first;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedSortedSet != java.util.DesugarCollections$SynchronizedSortedSet<E> */
        @Override // java.util.SortedSet
        public E last() {
            E last;
            synchronized (this.mutex) {
                last = this.f790ss.last();
            }
            return last;
        }
    }

    public static <T> List<T> synchronizedList(List<T> list) {
        if (list instanceof RandomAccess) {
            return new SynchronizedRandomAccessList(list);
        }
        return new SynchronizedList(list);
    }

    static <T> List<T> synchronizedList(List<T> list, Object mutex) {
        if (list instanceof RandomAccess) {
            return new SynchronizedRandomAccessList(list, mutex);
        }
        return new SynchronizedList(list, mutex);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes18.dex */
    public static class SynchronizedList<E> extends SynchronizedCollection<E> implements List<E>, List<E> {
        private static final long serialVersionUID = -7754090372962971524L;
        final List<E> list;

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedList != java.util.DesugarCollections$SynchronizedList<E> */
        SynchronizedList(List<E> list) {
            super(list);
            this.list = list;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedList != java.util.DesugarCollections$SynchronizedList<E> */
        SynchronizedList(List<E> list, Object mutex) {
            super(list, mutex);
            this.list = list;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedList != java.util.DesugarCollections$SynchronizedList<E> */
        @Override // java.util.Collection, java.util.List
        public boolean equals(Object o) {
            boolean equals;
            if (this == o) {
                return true;
            }
            synchronized (this.mutex) {
                equals = this.list.equals(o);
            }
            return equals;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedList != java.util.DesugarCollections$SynchronizedList<E> */
        @Override // java.util.Collection, java.util.List
        public int hashCode() {
            int hashCode;
            synchronized (this.mutex) {
                hashCode = this.list.hashCode();
            }
            return hashCode;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedList != java.util.DesugarCollections$SynchronizedList<E> */
        @Override // java.util.List
        public E get(int index) {
            E e;
            synchronized (this.mutex) {
                e = this.list.get(index);
            }
            return e;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedList != java.util.DesugarCollections$SynchronizedList<E> */
        @Override // java.util.List
        public E set(int index, E element) {
            E e;
            synchronized (this.mutex) {
                e = this.list.set(index, element);
            }
            return e;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedList != java.util.DesugarCollections$SynchronizedList<E> */
        @Override // java.util.List
        public void add(int index, E element) {
            synchronized (this.mutex) {
                this.list.add(index, element);
            }
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedList != java.util.DesugarCollections$SynchronizedList<E> */
        @Override // java.util.List
        public E remove(int index) {
            E remove;
            synchronized (this.mutex) {
                remove = this.list.remove(index);
            }
            return remove;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedList != java.util.DesugarCollections$SynchronizedList<E> */
        @Override // java.util.List
        public int indexOf(Object o) {
            int indexOf;
            synchronized (this.mutex) {
                indexOf = this.list.indexOf(o);
            }
            return indexOf;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedList != java.util.DesugarCollections$SynchronizedList<E> */
        @Override // java.util.List
        public int lastIndexOf(Object o) {
            int lastIndexOf;
            synchronized (this.mutex) {
                lastIndexOf = this.list.lastIndexOf(o);
            }
            return lastIndexOf;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedList != java.util.DesugarCollections$SynchronizedList<E> */
        @Override // java.util.List
        public boolean addAll(int index, java.util.Collection<? extends E> c) {
            boolean addAll;
            synchronized (this.mutex) {
                addAll = this.list.addAll(index, c);
            }
            return addAll;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedList != java.util.DesugarCollections$SynchronizedList<E> */
        @Override // java.util.List
        public ListIterator<E> listIterator() {
            return this.list.listIterator();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedList != java.util.DesugarCollections$SynchronizedList<E> */
        @Override // java.util.List
        public ListIterator<E> listIterator(int index) {
            return this.list.listIterator(index);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedList != java.util.DesugarCollections$SynchronizedList<E> */
        @Override // java.util.List
        public List<E> subList(int fromIndex, int toIndex) {
            SynchronizedList synchronizedList;
            synchronized (this.mutex) {
                synchronizedList = new SynchronizedList(this.list.subList(fromIndex, toIndex), this.mutex);
            }
            return synchronizedList;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedList != java.util.DesugarCollections$SynchronizedList<E> */
        @Override // java.util.List, p010j$.util.List
        public void replaceAll(UnaryOperator<E> operator) {
            synchronized (this.mutex) {
                List.EL.replaceAll(this.list, operator);
            }
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedList != java.util.DesugarCollections$SynchronizedList<E> */
        @Override // java.util.List, p010j$.util.List
        public void sort(Comparator<? super E> c) {
            synchronized (this.mutex) {
                List.EL.sort(this.list, c);
            }
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedList != java.util.DesugarCollections$SynchronizedList<E> */
        private Object readResolve() {
            return this.list instanceof RandomAccess ? new SynchronizedRandomAccessList(this.list) : this;
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes18.dex */
    public static class SynchronizedRandomAccessList<E> extends SynchronizedList<E> implements RandomAccess {
        private static final long serialVersionUID = 1530674583602358482L;

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedRandomAccessList != java.util.DesugarCollections$SynchronizedRandomAccessList<E> */
        SynchronizedRandomAccessList(java.util.List<E> list) {
            super(list);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedRandomAccessList != java.util.DesugarCollections$SynchronizedRandomAccessList<E> */
        SynchronizedRandomAccessList(java.util.List<E> list, Object mutex) {
            super(list, mutex);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedRandomAccessList != java.util.DesugarCollections$SynchronizedRandomAccessList<E> */
        @Override // j$.util.DesugarCollections.SynchronizedList, java.util.List
        public java.util.List<E> subList(int fromIndex, int toIndex) {
            SynchronizedRandomAccessList synchronizedRandomAccessList;
            synchronized (this.mutex) {
                synchronizedRandomAccessList = new SynchronizedRandomAccessList(this.list.subList(fromIndex, toIndex), this.mutex);
            }
            return synchronizedRandomAccessList;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedRandomAccessList != java.util.DesugarCollections$SynchronizedRandomAccessList<E> */
        private Object writeReplace() {
            return new SynchronizedList(this.list);
        }
    }

    public static <K, V> java.util.Map<K, V> synchronizedMap(java.util.Map<K, V> m) {
        return new SynchronizedMap(m);
    }

    /* loaded from: classes18.dex */
    private static class SynchronizedMap<K, V> implements java.util.Map<K, V>, Serializable, Map<K, V> {
        private static final long serialVersionUID = 1978198479659022715L;
        private transient Set<Map.Entry<K, V>> entrySet;
        private transient Set<K> keySet;

        /* renamed from: m */
        private final java.util.Map<K, V> f788m;
        final Object mutex;
        private transient java.util.Collection<V> values;

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedMap != java.util.DesugarCollections$SynchronizedMap<K, V> */
        SynchronizedMap(java.util.Map<K, V> m) {
            this.f788m = (java.util.Map) Objects.requireNonNull(m);
            this.mutex = this;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedMap != java.util.DesugarCollections$SynchronizedMap<K, V> */
        SynchronizedMap(java.util.Map<K, V> m, Object mutex) {
            this.f788m = m;
            this.mutex = mutex;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedMap != java.util.DesugarCollections$SynchronizedMap<K, V> */
        @Override // java.util.Map
        public int size() {
            int size;
            synchronized (this.mutex) {
                size = this.f788m.size();
            }
            return size;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedMap != java.util.DesugarCollections$SynchronizedMap<K, V> */
        @Override // java.util.Map
        public boolean isEmpty() {
            boolean isEmpty;
            synchronized (this.mutex) {
                isEmpty = this.f788m.isEmpty();
            }
            return isEmpty;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedMap != java.util.DesugarCollections$SynchronizedMap<K, V> */
        @Override // java.util.Map
        public boolean containsKey(Object key) {
            boolean containsKey;
            synchronized (this.mutex) {
                containsKey = this.f788m.containsKey(key);
            }
            return containsKey;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedMap != java.util.DesugarCollections$SynchronizedMap<K, V> */
        @Override // java.util.Map
        public boolean containsValue(Object value) {
            boolean containsValue;
            synchronized (this.mutex) {
                containsValue = this.f788m.containsValue(value);
            }
            return containsValue;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedMap != java.util.DesugarCollections$SynchronizedMap<K, V> */
        @Override // java.util.Map
        public V get(Object key) {
            V v;
            synchronized (this.mutex) {
                v = this.f788m.get(key);
            }
            return v;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedMap != java.util.DesugarCollections$SynchronizedMap<K, V> */
        @Override // java.util.Map
        public V put(K key, V value) {
            V put;
            synchronized (this.mutex) {
                put = this.f788m.put(key, value);
            }
            return put;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedMap != java.util.DesugarCollections$SynchronizedMap<K, V> */
        @Override // java.util.Map
        public V remove(Object key) {
            V remove;
            synchronized (this.mutex) {
                remove = this.f788m.remove(key);
            }
            return remove;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedMap != java.util.DesugarCollections$SynchronizedMap<K, V> */
        @Override // java.util.Map
        public void putAll(java.util.Map<? extends K, ? extends V> map) {
            synchronized (this.mutex) {
                this.f788m.putAll(map);
            }
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedMap != java.util.DesugarCollections$SynchronizedMap<K, V> */
        @Override // java.util.Map
        public void clear() {
            synchronized (this.mutex) {
                this.f788m.clear();
            }
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedMap != java.util.DesugarCollections$SynchronizedMap<K, V> */
        @Override // java.util.Map
        public Set<K> keySet() {
            Set<K> set;
            synchronized (this.mutex) {
                if (this.keySet == null) {
                    this.keySet = new SynchronizedSet(this.f788m.keySet(), this.mutex);
                }
                set = this.keySet;
            }
            return set;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedMap != java.util.DesugarCollections$SynchronizedMap<K, V> */
        @Override // java.util.Map
        public Set<Map.Entry<K, V>> entrySet() {
            Set<Map.Entry<K, V>> set;
            synchronized (this.mutex) {
                if (this.entrySet == null) {
                    this.entrySet = new SynchronizedSet(this.f788m.entrySet(), this.mutex);
                }
                set = this.entrySet;
            }
            return set;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedMap != java.util.DesugarCollections$SynchronizedMap<K, V> */
        @Override // java.util.Map
        public java.util.Collection<V> values() {
            java.util.Collection<V> collection;
            synchronized (this.mutex) {
                if (this.values == null) {
                    this.values = new SynchronizedCollection(this.f788m.values(), this.mutex);
                }
                collection = this.values;
            }
            return collection;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedMap != java.util.DesugarCollections$SynchronizedMap<K, V> */
        @Override // java.util.Map
        public boolean equals(Object o) {
            boolean equals;
            if (this == o) {
                return true;
            }
            synchronized (this.mutex) {
                equals = this.f788m.equals(o);
            }
            return equals;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedMap != java.util.DesugarCollections$SynchronizedMap<K, V> */
        @Override // java.util.Map
        public int hashCode() {
            int hashCode;
            synchronized (this.mutex) {
                hashCode = this.f788m.hashCode();
            }
            return hashCode;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedMap != java.util.DesugarCollections$SynchronizedMap<K, V> */
        public String toString() {
            String obj;
            synchronized (this.mutex) {
                obj = this.f788m.toString();
            }
            return obj;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedMap != java.util.DesugarCollections$SynchronizedMap<K, V> */
        @Override // java.util.Map, p010j$.util.Map
        public V getOrDefault(Object obj, V v) {
            V v2;
            synchronized (this.mutex) {
                v2 = (V) Map.EL.getOrDefault(this.f788m, obj, v);
            }
            return v2;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedMap != java.util.DesugarCollections$SynchronizedMap<K, V> */
        @Override // java.util.Map, p010j$.util.Map
        public void forEach(BiConsumer<? super K, ? super V> action) {
            synchronized (this.mutex) {
                Map.EL.forEach(this.f788m, action);
            }
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedMap != java.util.DesugarCollections$SynchronizedMap<K, V> */
        @Override // java.util.Map, p010j$.util.Map
        public void replaceAll(BiFunction<? super K, ? super V, ? extends V> function) {
            synchronized (this.mutex) {
                Map.EL.replaceAll(this.f788m, function);
            }
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedMap != java.util.DesugarCollections$SynchronizedMap<K, V> */
        @Override // java.util.Map, p010j$.util.Map
        public V putIfAbsent(K k, V v) {
            V v2;
            synchronized (this.mutex) {
                v2 = (V) Map.EL.putIfAbsent(this.f788m, k, v);
            }
            return v2;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedMap != java.util.DesugarCollections$SynchronizedMap<K, V> */
        @Override // java.util.Map, p010j$.util.Map
        public boolean remove(Object key, Object value) {
            boolean remove;
            synchronized (this.mutex) {
                remove = Map.EL.remove(this.f788m, key, value);
            }
            return remove;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedMap != java.util.DesugarCollections$SynchronizedMap<K, V> */
        @Override // java.util.Map, p010j$.util.Map
        public boolean replace(K key, V oldValue, V newValue) {
            boolean replace;
            synchronized (this.mutex) {
                replace = Map.EL.replace(this.f788m, key, oldValue, newValue);
            }
            return replace;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedMap != java.util.DesugarCollections$SynchronizedMap<K, V> */
        @Override // java.util.Map, p010j$.util.Map
        public V replace(K k, V v) {
            V v2;
            synchronized (this.mutex) {
                v2 = (V) Map.EL.replace(this.f788m, k, v);
            }
            return v2;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedMap != java.util.DesugarCollections$SynchronizedMap<K, V> */
        @Override // java.util.Map, p010j$.util.Map
        public V computeIfAbsent(K k, Function<? super K, ? extends V> function) {
            V v;
            synchronized (this.mutex) {
                v = (V) Map.EL.computeIfAbsent(this.f788m, k, function);
            }
            return v;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedMap != java.util.DesugarCollections$SynchronizedMap<K, V> */
        @Override // java.util.Map, p010j$.util.Map
        public V computeIfPresent(K k, BiFunction<? super K, ? super V, ? extends V> biFunction) {
            V v;
            synchronized (this.mutex) {
                v = (V) Map.EL.computeIfPresent(this.f788m, k, biFunction);
            }
            return v;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedMap != java.util.DesugarCollections$SynchronizedMap<K, V> */
        @Override // java.util.Map, p010j$.util.Map
        public V compute(K k, BiFunction<? super K, ? super V, ? extends V> biFunction) {
            V v;
            synchronized (this.mutex) {
                v = (V) Map.EL.compute(this.f788m, k, biFunction);
            }
            return v;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedMap != java.util.DesugarCollections$SynchronizedMap<K, V> */
        @Override // java.util.Map, p010j$.util.Map
        public V merge(K k, V v, BiFunction<? super V, ? super V, ? extends V> biFunction) {
            V v2;
            synchronized (this.mutex) {
                v2 = (V) Map.EL.merge(this.f788m, k, v, biFunction);
            }
            return v2;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedMap != java.util.DesugarCollections$SynchronizedMap<K, V> */
        private void writeObject(ObjectOutputStream s) {
            synchronized (this.mutex) {
                s.defaultWriteObject();
            }
        }
    }

    public static <K, V> SortedMap<K, V> synchronizedSortedMap(SortedMap<K, V> m) {
        return new SynchronizedSortedMap(m);
    }

    /* loaded from: classes18.dex */
    static class SynchronizedSortedMap<K, V> extends SynchronizedMap<K, V> implements SortedMap<K, V>, Map<K, V> {
        private static final long serialVersionUID = -8798146769416483793L;

        /* renamed from: sm */
        private final SortedMap<K, V> f789sm;

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedSortedMap != java.util.DesugarCollections$SynchronizedSortedMap<K, V> */
        SynchronizedSortedMap(SortedMap<K, V> m) {
            super(m);
            this.f789sm = m;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedSortedMap != java.util.DesugarCollections$SynchronizedSortedMap<K, V> */
        SynchronizedSortedMap(SortedMap<K, V> m, Object mutex) {
            super(m, mutex);
            this.f789sm = m;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedSortedMap != java.util.DesugarCollections$SynchronizedSortedMap<K, V> */
        @Override // java.util.SortedMap
        public Comparator<? super K> comparator() {
            Comparator<? super K> comparator;
            synchronized (this.mutex) {
                comparator = this.f789sm.comparator();
            }
            return comparator;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedSortedMap != java.util.DesugarCollections$SynchronizedSortedMap<K, V> */
        @Override // java.util.SortedMap
        public SortedMap<K, V> subMap(K fromKey, K toKey) {
            SynchronizedSortedMap synchronizedSortedMap;
            synchronized (this.mutex) {
                synchronizedSortedMap = new SynchronizedSortedMap(this.f789sm.subMap(fromKey, toKey), this.mutex);
            }
            return synchronizedSortedMap;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedSortedMap != java.util.DesugarCollections$SynchronizedSortedMap<K, V> */
        @Override // java.util.SortedMap
        public SortedMap<K, V> headMap(K toKey) {
            SynchronizedSortedMap synchronizedSortedMap;
            synchronized (this.mutex) {
                synchronizedSortedMap = new SynchronizedSortedMap(this.f789sm.headMap(toKey), this.mutex);
            }
            return synchronizedSortedMap;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedSortedMap != java.util.DesugarCollections$SynchronizedSortedMap<K, V> */
        @Override // java.util.SortedMap
        public SortedMap<K, V> tailMap(K fromKey) {
            SynchronizedSortedMap synchronizedSortedMap;
            synchronized (this.mutex) {
                synchronizedSortedMap = new SynchronizedSortedMap(this.f789sm.tailMap(fromKey), this.mutex);
            }
            return synchronizedSortedMap;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedSortedMap != java.util.DesugarCollections$SynchronizedSortedMap<K, V> */
        @Override // java.util.SortedMap
        public K firstKey() {
            K firstKey;
            synchronized (this.mutex) {
                firstKey = this.f789sm.firstKey();
            }
            return firstKey;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$SynchronizedSortedMap != java.util.DesugarCollections$SynchronizedSortedMap<K, V> */
        @Override // java.util.SortedMap
        public K lastKey() {
            K lastKey;
            synchronized (this.mutex) {
                lastKey = this.f789sm.lastKey();
            }
            return lastKey;
        }
    }

    public static <E> java.util.Collection<E> checkedCollection(java.util.Collection<E> c, Class<E> type) {
        return new CheckedCollection(c, type);
    }

    static <T> T[] zeroLengthArray(Class<T> cls) {
        return (T[]) ((Object[]) Array.newInstance((Class<?>) cls, 0));
    }

    /* loaded from: classes18.dex */
    static class CheckedCollection<E> implements java.util.Collection<E>, Serializable, Collection<E> {
        private static final long serialVersionUID = 1578914078182001775L;

        /* renamed from: c */
        final java.util.Collection<E> f781c;
        final Class<E> type;
        private E[] zeroLengthElementArray;

        @Override // java.util.Collection
        public /* synthetic */ java.util.stream.Stream parallelStream() {
            return Stream.Wrapper.convert(parallelStream());
        }

        @Override // java.util.Collection, java.lang.Iterable
        public /* synthetic */ java.util.Spliterator spliterator() {
            return Spliterator.Wrapper.convert(spliterator());
        }

        @Override // java.util.Collection
        public /* synthetic */ java.util.stream.Stream stream() {
            return Stream.Wrapper.convert(stream());
        }

        @Override // java.util.Collection, p010j$.util.Collection
        public /* synthetic */ Object[] toArray(IntFunction intFunction) {
            return Collection.CC.$default$toArray(this, intFunction);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedCollection != java.util.DesugarCollections$CheckedCollection<E> */
        /* JADX WARN: Multi-variable type inference failed */
        E typeCheck(Object obj) {
            if (obj != 0 && !this.type.isInstance(obj)) {
                throw new ClassCastException(badElementMsg(obj));
            }
            return obj;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedCollection != java.util.DesugarCollections$CheckedCollection<E> */
        private String badElementMsg(Object o) {
            return "Attempt to insert " + o.getClass() + " element into collection with element type " + this.type;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedCollection != java.util.DesugarCollections$CheckedCollection<E> */
        CheckedCollection(java.util.Collection<E> c, Class<E> type) {
            this.f781c = (java.util.Collection) Objects.requireNonNull(c, "c");
            this.type = (Class) Objects.requireNonNull(type, "type");
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedCollection != java.util.DesugarCollections$CheckedCollection<E> */
        @Override // java.util.Collection
        public int size() {
            return this.f781c.size();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedCollection != java.util.DesugarCollections$CheckedCollection<E> */
        @Override // java.util.Collection
        public boolean isEmpty() {
            return this.f781c.isEmpty();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedCollection != java.util.DesugarCollections$CheckedCollection<E> */
        @Override // java.util.Collection
        public boolean contains(Object o) {
            return this.f781c.contains(o);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedCollection != java.util.DesugarCollections$CheckedCollection<E> */
        @Override // java.util.Collection
        public Object[] toArray() {
            return this.f781c.toArray();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedCollection != java.util.DesugarCollections$CheckedCollection<E> */
        @Override // java.util.Collection
        public <T> T[] toArray(T[] tArr) {
            return (T[]) this.f781c.toArray(tArr);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedCollection != java.util.DesugarCollections$CheckedCollection<E> */
        public String toString() {
            return this.f781c.toString();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedCollection != java.util.DesugarCollections$CheckedCollection<E> */
        @Override // java.util.Collection
        public boolean remove(Object o) {
            return this.f781c.remove(o);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedCollection != java.util.DesugarCollections$CheckedCollection<E> */
        @Override // java.util.Collection
        public void clear() {
            this.f781c.clear();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedCollection != java.util.DesugarCollections$CheckedCollection<E> */
        @Override // java.util.Collection
        public boolean containsAll(java.util.Collection<?> coll) {
            return this.f781c.containsAll(coll);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedCollection != java.util.DesugarCollections$CheckedCollection<E> */
        @Override // java.util.Collection
        public boolean removeAll(java.util.Collection<?> coll) {
            return this.f781c.removeAll(coll);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedCollection != java.util.DesugarCollections$CheckedCollection<E> */
        @Override // java.util.Collection
        public boolean retainAll(java.util.Collection<?> coll) {
            return this.f781c.retainAll(coll);
        }

        /* renamed from: j$.util.DesugarCollections$CheckedCollection$1 */
        /* loaded from: classes18.dex */
        class C26181 implements java.util.Iterator<E>, Iterator<E> {
            final /* synthetic */ java.util.Iterator val$it;

            C26181(java.util.Iterator it) {
                this.val$it = it;
            }

            @Override // java.util.Iterator
            public boolean hasNext() {
                return this.val$it.hasNext();
            }

            @Override // java.util.Iterator
            public E next() {
                return (E) this.val$it.next();
            }

            @Override // java.util.Iterator
            public void remove() {
                this.val$it.remove();
            }

            @Override // java.util.Iterator, p010j$.util.Iterator
            public void forEachRemaining(Consumer<? super E> action) {
                Iterator.EL.forEachRemaining(this.val$it, action);
            }
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedCollection != java.util.DesugarCollections$CheckedCollection<E> */
        @Override // java.util.Collection, java.lang.Iterable
        public java.util.Iterator<E> iterator() {
            java.util.Iterator<E> it = this.f781c.iterator();
            return new C26181(it);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedCollection != java.util.DesugarCollections$CheckedCollection<E> */
        @Override // java.util.Collection
        public boolean add(E e) {
            return this.f781c.add(typeCheck(e));
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedCollection != java.util.DesugarCollections$CheckedCollection<E> */
        private E[] zeroLengthElementArray() {
            if (this.zeroLengthElementArray != null) {
                return this.zeroLengthElementArray;
            }
            E[] eArr = (E[]) DesugarCollections.zeroLengthArray(this.type);
            this.zeroLengthElementArray = eArr;
            return eArr;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedCollection != java.util.DesugarCollections$CheckedCollection<E> */
        java.util.Collection<E> checkedCopyOf(java.util.Collection<? extends E> coll) {
            Object[] a;
            try {
                E[] z = zeroLengthElementArray();
                a = coll.toArray(z);
                if (a.getClass() != z.getClass()) {
                    a = Arrays.copyOf(a, a.length, z.getClass());
                }
            } catch (ArrayStoreException e) {
                a = (Object[]) coll.toArray().clone();
                for (Object o : a) {
                    typeCheck(o);
                }
            }
            return Arrays.asList(a);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedCollection != java.util.DesugarCollections$CheckedCollection<E> */
        @Override // java.util.Collection
        public boolean addAll(java.util.Collection<? extends E> coll) {
            return this.f781c.addAll(checkedCopyOf(coll));
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedCollection != java.util.DesugarCollections$CheckedCollection<E> */
        @Override // java.lang.Iterable, p010j$.util.Collection, p010j$.lang.Iterable
        public void forEach(Consumer<? super E> action) {
            Collection.EL.forEach(this.f781c, action);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedCollection != java.util.DesugarCollections$CheckedCollection<E> */
        @Override // java.util.Collection, p010j$.util.Collection
        public boolean removeIf(Predicate<? super E> filter) {
            return Collection.EL.removeIf(this.f781c, filter);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedCollection != java.util.DesugarCollections$CheckedCollection<E> */
        @Override // java.util.Collection, java.lang.Iterable, p010j$.util.Collection, p010j$.lang.Iterable
        public Spliterator<E> spliterator() {
            return Collection.EL.spliterator(this.f781c);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedCollection != java.util.DesugarCollections$CheckedCollection<E> */
        @Override // java.util.Collection, p010j$.util.Collection
        public p010j$.util.stream.Stream<E> stream() {
            return Collection.EL.stream(this.f781c);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedCollection != java.util.DesugarCollections$CheckedCollection<E> */
        @Override // java.util.Collection, p010j$.util.Collection
        public p010j$.util.stream.Stream<E> parallelStream() {
            return Collection.EL.parallelStream(this.f781c);
        }
    }

    public static <E> Set<E> checkedSet(Set<E> s, Class<E> type) {
        return new CheckedSet(s, type);
    }

    /* loaded from: classes18.dex */
    static class CheckedSet<E> extends CheckedCollection<E> implements Set<E>, Serializable, Set<E> {
        private static final long serialVersionUID = 4694047833775013803L;

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedSet != java.util.DesugarCollections$CheckedSet<E> */
        CheckedSet(Set<E> s, Class<E> elementType) {
            super(s, elementType);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedSet != java.util.DesugarCollections$CheckedSet<E> */
        @Override // java.util.Collection, java.util.Set
        public boolean equals(Object o) {
            return o == this || this.f781c.equals(o);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedSet != java.util.DesugarCollections$CheckedSet<E> */
        @Override // java.util.Collection, java.util.Set
        public int hashCode() {
            return this.f781c.hashCode();
        }
    }

    public static <E> SortedSet<E> checkedSortedSet(SortedSet<E> s, Class<E> type) {
        return new CheckedSortedSet(s, type);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes18.dex */
    public static class CheckedSortedSet<E> extends CheckedSet<E> implements SortedSet<E>, Serializable, SortedSet<E> {
        private static final long serialVersionUID = 1599911165492914959L;

        /* renamed from: ss */
        private final SortedSet<E> f786ss;

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedSortedSet != java.util.DesugarCollections$CheckedSortedSet<E> */
        CheckedSortedSet(SortedSet<E> s, Class<E> type) {
            super(s, type);
            this.f786ss = s;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedSortedSet != java.util.DesugarCollections$CheckedSortedSet<E> */
        @Override // java.util.SortedSet
        public Comparator<? super E> comparator() {
            return this.f786ss.comparator();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedSortedSet != java.util.DesugarCollections$CheckedSortedSet<E> */
        @Override // java.util.SortedSet
        public E first() {
            return this.f786ss.first();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedSortedSet != java.util.DesugarCollections$CheckedSortedSet<E> */
        @Override // java.util.SortedSet
        public E last() {
            return this.f786ss.last();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedSortedSet != java.util.DesugarCollections$CheckedSortedSet<E> */
        @Override // java.util.SortedSet
        public SortedSet<E> subSet(E fromElement, E toElement) {
            return DesugarCollections.checkedSortedSet(this.f786ss.subSet(fromElement, toElement), this.type);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedSortedSet != java.util.DesugarCollections$CheckedSortedSet<E> */
        @Override // java.util.SortedSet
        public SortedSet<E> headSet(E toElement) {
            return DesugarCollections.checkedSortedSet(this.f786ss.headSet(toElement), this.type);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedSortedSet != java.util.DesugarCollections$CheckedSortedSet<E> */
        @Override // java.util.SortedSet
        public SortedSet<E> tailSet(E fromElement) {
            return DesugarCollections.checkedSortedSet(this.f786ss.tailSet(fromElement), this.type);
        }
    }

    public static <E> java.util.List<E> checkedList(java.util.List<E> list, Class<E> type) {
        if (list instanceof RandomAccess) {
            return new CheckedRandomAccessList(list, type);
        }
        return new CheckedList(list, type);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes18.dex */
    public static class CheckedList<E> extends CheckedCollection<E> implements java.util.List<E>, List<E> {
        private static final long serialVersionUID = 65247728283967356L;
        final java.util.List<E> list;

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedList != java.util.DesugarCollections$CheckedList<E> */
        CheckedList(java.util.List<E> list, Class<E> type) {
            super(list, type);
            this.list = list;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedList != java.util.DesugarCollections$CheckedList<E> */
        @Override // java.util.Collection, java.util.List
        public boolean equals(Object o) {
            return o == this || this.list.equals(o);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedList != java.util.DesugarCollections$CheckedList<E> */
        @Override // java.util.Collection, java.util.List
        public int hashCode() {
            return this.list.hashCode();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedList != java.util.DesugarCollections$CheckedList<E> */
        @Override // java.util.List
        public E get(int index) {
            return this.list.get(index);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedList != java.util.DesugarCollections$CheckedList<E> */
        @Override // java.util.List
        public E remove(int index) {
            return this.list.remove(index);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedList != java.util.DesugarCollections$CheckedList<E> */
        @Override // java.util.List
        public int indexOf(Object o) {
            return this.list.indexOf(o);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedList != java.util.DesugarCollections$CheckedList<E> */
        @Override // java.util.List
        public int lastIndexOf(Object o) {
            return this.list.lastIndexOf(o);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedList != java.util.DesugarCollections$CheckedList<E> */
        @Override // java.util.List
        public E set(int index, E element) {
            return this.list.set(index, typeCheck(element));
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedList != java.util.DesugarCollections$CheckedList<E> */
        @Override // java.util.List
        public void add(int index, E element) {
            this.list.add(index, typeCheck(element));
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedList != java.util.DesugarCollections$CheckedList<E> */
        @Override // java.util.List
        public boolean addAll(int index, java.util.Collection<? extends E> c) {
            return this.list.addAll(index, checkedCopyOf(c));
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedList != java.util.DesugarCollections$CheckedList<E> */
        @Override // java.util.List
        public ListIterator<E> listIterator() {
            return listIterator(0);
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* renamed from: j$.util.DesugarCollections$CheckedList$1 */
        /* loaded from: classes18.dex */
        public class C26191 implements ListIterator<E>, Iterator<E> {
            final /* synthetic */ ListIterator val$i;

            C26191(ListIterator listIterator) {
                this.val$i = listIterator;
            }

            @Override // java.util.ListIterator, java.util.Iterator
            public boolean hasNext() {
                return this.val$i.hasNext();
            }

            @Override // java.util.ListIterator, java.util.Iterator
            public E next() {
                return (E) this.val$i.next();
            }

            @Override // java.util.ListIterator
            public boolean hasPrevious() {
                return this.val$i.hasPrevious();
            }

            @Override // java.util.ListIterator
            public E previous() {
                return (E) this.val$i.previous();
            }

            @Override // java.util.ListIterator
            public int nextIndex() {
                return this.val$i.nextIndex();
            }

            @Override // java.util.ListIterator
            public int previousIndex() {
                return this.val$i.previousIndex();
            }

            @Override // java.util.ListIterator, java.util.Iterator
            public void remove() {
                this.val$i.remove();
            }

            @Override // java.util.ListIterator
            public void set(E e) {
                this.val$i.set(CheckedList.this.typeCheck(e));
            }

            @Override // java.util.ListIterator
            public void add(E e) {
                this.val$i.add(CheckedList.this.typeCheck(e));
            }

            @Override // java.util.Iterator, p010j$.util.Iterator
            public void forEachRemaining(Consumer<? super E> action) {
                Iterator.EL.forEachRemaining(this.val$i, action);
            }
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedList != java.util.DesugarCollections$CheckedList<E> */
        @Override // java.util.List
        public ListIterator<E> listIterator(int index) {
            ListIterator<E> i = this.list.listIterator(index);
            return new C26191(i);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedList != java.util.DesugarCollections$CheckedList<E> */
        @Override // java.util.List
        public java.util.List<E> subList(int fromIndex, int toIndex) {
            return new CheckedList(this.list.subList(fromIndex, toIndex), this.type);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedList != java.util.DesugarCollections$CheckedList<E> */
        @Override // java.util.List, p010j$.util.List
        public void replaceAll(final UnaryOperator<E> operator) {
            Objects.requireNonNull(operator);
            List.EL.replaceAll(this.list, new UnaryOperator() { // from class: j$.util.DesugarCollections$CheckedList$$ExternalSyntheticLambda0
                @Override // java.util.function.Function
                public /* synthetic */ Function andThen(Function function) {
                    return Function$CC.$default$andThen(this, function);
                }

                @Override // java.util.function.Function
                public final Object apply(Object obj) {
                    return DesugarCollections.CheckedList.this.m1230lambda$replaceAll$0$javautilDesugarCollections$CheckedList(operator, obj);
                }

                @Override // java.util.function.Function
                public /* synthetic */ Function compose(Function function) {
                    return Function$CC.$default$compose(this, function);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedList != java.util.DesugarCollections$CheckedList<E> */
        /* renamed from: lambda$replaceAll$0$java-util-DesugarCollections$CheckedList, reason: not valid java name */
        public /* synthetic */ Object m1230lambda$replaceAll$0$javautilDesugarCollections$CheckedList(UnaryOperator operator, Object e) {
            return typeCheck(operator.apply(e));
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedList != java.util.DesugarCollections$CheckedList<E> */
        @Override // java.util.List, p010j$.util.List
        public void sort(Comparator<? super E> c) {
            List.EL.sort(this.list, c);
        }
    }

    /* loaded from: classes18.dex */
    static class CheckedRandomAccessList<E> extends CheckedList<E> implements RandomAccess {
        private static final long serialVersionUID = 1638200125423088369L;

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedRandomAccessList != java.util.DesugarCollections$CheckedRandomAccessList<E> */
        CheckedRandomAccessList(java.util.List<E> list, Class<E> type) {
            super(list, type);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedRandomAccessList != java.util.DesugarCollections$CheckedRandomAccessList<E> */
        @Override // j$.util.DesugarCollections.CheckedList, java.util.List
        public java.util.List<E> subList(int fromIndex, int toIndex) {
            return new CheckedRandomAccessList(this.list.subList(fromIndex, toIndex), this.type);
        }
    }

    public static <K, V> java.util.Map<K, V> checkedMap(java.util.Map<K, V> m, Class<K> keyType, Class<V> valueType) {
        return new CheckedMap(m, keyType, valueType);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes18.dex */
    public static class CheckedMap<K, V> implements java.util.Map<K, V>, Serializable, Map<K, V> {
        private static final long serialVersionUID = 5742860141034234728L;
        private transient Set<Map.Entry<K, V>> entrySet;
        final Class<K> keyType;

        /* renamed from: m */
        private final java.util.Map<K, V> f782m;
        final Class<V> valueType;

        @Override // java.util.Map, p010j$.util.Map
        public /* synthetic */ Object getOrDefault(Object obj, Object obj2) {
            return Map.CC.$default$getOrDefault(this, obj, obj2);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedMap != java.util.DesugarCollections$CheckedMap<K, V> */
        private void typeCheck(Object key, Object value) {
            if (key != null && !this.keyType.isInstance(key)) {
                throw new ClassCastException(badKeyMsg(key));
            }
            if (value != null && !this.valueType.isInstance(value)) {
                throw new ClassCastException(badValueMsg(value));
            }
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedMap != java.util.DesugarCollections$CheckedMap<K, V> */
        private BiFunction<? super K, ? super V, ? extends V> typeCheck(final BiFunction<? super K, ? super V, ? extends V> func) {
            Objects.requireNonNull(func);
            return new BiFunction() { // from class: j$.util.DesugarCollections$CheckedMap$$ExternalSyntheticLambda0
                @Override // java.util.function.BiFunction
                public /* synthetic */ BiFunction andThen(Function function) {
                    return BiFunction$CC.$default$andThen(this, function);
                }

                @Override // java.util.function.BiFunction
                public final Object apply(Object obj, Object obj2) {
                    return DesugarCollections.CheckedMap.this.m1233lambda$typeCheck$0$javautilDesugarCollections$CheckedMap(func, obj, obj2);
                }
            };
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedMap != java.util.DesugarCollections$CheckedMap<K, V> */
        /* renamed from: lambda$typeCheck$0$java-util-DesugarCollections$CheckedMap, reason: not valid java name */
        public /* synthetic */ Object m1233lambda$typeCheck$0$javautilDesugarCollections$CheckedMap(BiFunction func, Object k, Object v) {
            Object apply = func.apply(k, v);
            typeCheck(k, apply);
            return apply;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedMap != java.util.DesugarCollections$CheckedMap<K, V> */
        private String badKeyMsg(Object key) {
            return "Attempt to insert " + key.getClass() + " key into map with key type " + this.keyType;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedMap != java.util.DesugarCollections$CheckedMap<K, V> */
        private String badValueMsg(Object value) {
            return "Attempt to insert " + value.getClass() + " value into map with value type " + this.valueType;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedMap != java.util.DesugarCollections$CheckedMap<K, V> */
        CheckedMap(java.util.Map<K, V> m, Class<K> keyType, Class<V> valueType) {
            this.f782m = (java.util.Map) Objects.requireNonNull(m);
            this.keyType = (Class) Objects.requireNonNull(keyType);
            this.valueType = (Class) Objects.requireNonNull(valueType);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedMap != java.util.DesugarCollections$CheckedMap<K, V> */
        @Override // java.util.Map
        public int size() {
            return this.f782m.size();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedMap != java.util.DesugarCollections$CheckedMap<K, V> */
        @Override // java.util.Map
        public boolean isEmpty() {
            return this.f782m.isEmpty();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedMap != java.util.DesugarCollections$CheckedMap<K, V> */
        @Override // java.util.Map
        public boolean containsKey(Object key) {
            return this.f782m.containsKey(key);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedMap != java.util.DesugarCollections$CheckedMap<K, V> */
        @Override // java.util.Map
        public boolean containsValue(Object v) {
            return this.f782m.containsValue(v);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedMap != java.util.DesugarCollections$CheckedMap<K, V> */
        @Override // java.util.Map
        public V get(Object key) {
            return this.f782m.get(key);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedMap != java.util.DesugarCollections$CheckedMap<K, V> */
        @Override // java.util.Map
        public V remove(Object key) {
            return this.f782m.remove(key);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedMap != java.util.DesugarCollections$CheckedMap<K, V> */
        @Override // java.util.Map
        public void clear() {
            this.f782m.clear();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedMap != java.util.DesugarCollections$CheckedMap<K, V> */
        @Override // java.util.Map
        public Set<K> keySet() {
            return this.f782m.keySet();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedMap != java.util.DesugarCollections$CheckedMap<K, V> */
        @Override // java.util.Map
        public java.util.Collection<V> values() {
            return this.f782m.values();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedMap != java.util.DesugarCollections$CheckedMap<K, V> */
        @Override // java.util.Map
        public boolean equals(Object o) {
            return o == this || this.f782m.equals(o);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedMap != java.util.DesugarCollections$CheckedMap<K, V> */
        @Override // java.util.Map
        public int hashCode() {
            return this.f782m.hashCode();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedMap != java.util.DesugarCollections$CheckedMap<K, V> */
        public String toString() {
            return this.f782m.toString();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedMap != java.util.DesugarCollections$CheckedMap<K, V> */
        @Override // java.util.Map
        public V put(K key, V value) {
            typeCheck(key, value);
            return this.f782m.put(key, value);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedMap != java.util.DesugarCollections$CheckedMap<K, V> */
        /* JADX WARN: Multi-variable type inference failed */
        @Override // java.util.Map
        public void putAll(java.util.Map<? extends K, ? extends V> map) {
            Object[] array = map.entrySet().toArray();
            ArrayList<Map.Entry> arrayList = new ArrayList(array.length);
            for (Object obj : array) {
                Map.Entry entry = (Map.Entry) obj;
                Object key = entry.getKey();
                Object value = entry.getValue();
                typeCheck(key, value);
                arrayList.add(new AbstractMap.SimpleImmutableEntry(key, value));
            }
            for (Map.Entry entry2 : arrayList) {
                this.f782m.put(entry2.getKey(), entry2.getValue());
            }
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedMap != java.util.DesugarCollections$CheckedMap<K, V> */
        @Override // java.util.Map
        public Set<Map.Entry<K, V>> entrySet() {
            if (this.entrySet == null) {
                this.entrySet = new CheckedEntrySet(this.f782m.entrySet(), this.valueType);
            }
            return this.entrySet;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedMap != java.util.DesugarCollections$CheckedMap<K, V> */
        @Override // java.util.Map, p010j$.util.Map
        public void forEach(BiConsumer<? super K, ? super V> action) {
            Map.EL.forEach(this.f782m, action);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedMap != java.util.DesugarCollections$CheckedMap<K, V> */
        @Override // java.util.Map, p010j$.util.Map
        public void replaceAll(BiFunction<? super K, ? super V, ? extends V> function) {
            Map.EL.replaceAll(this.f782m, typeCheck(function));
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedMap != java.util.DesugarCollections$CheckedMap<K, V> */
        @Override // java.util.Map, p010j$.util.Map
        public V putIfAbsent(K k, V v) {
            typeCheck(k, v);
            return (V) Map.EL.putIfAbsent(this.f782m, k, v);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedMap != java.util.DesugarCollections$CheckedMap<K, V> */
        @Override // java.util.Map, p010j$.util.Map
        public boolean remove(Object key, Object value) {
            return Map.EL.remove(this.f782m, key, value);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedMap != java.util.DesugarCollections$CheckedMap<K, V> */
        @Override // java.util.Map, p010j$.util.Map
        public boolean replace(K key, V oldValue, V newValue) {
            typeCheck(key, newValue);
            return Map.EL.replace(this.f782m, key, oldValue, newValue);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedMap != java.util.DesugarCollections$CheckedMap<K, V> */
        @Override // java.util.Map, p010j$.util.Map
        public V replace(K k, V v) {
            typeCheck(k, v);
            return (V) Map.EL.replace(this.f782m, k, v);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedMap != java.util.DesugarCollections$CheckedMap<K, V> */
        @Override // java.util.Map, p010j$.util.Map
        public V computeIfAbsent(K k, final Function<? super K, ? extends V> function) {
            Objects.requireNonNull(function);
            return (V) Map.EL.computeIfAbsent(this.f782m, k, new Function() { // from class: j$.util.DesugarCollections$CheckedMap$$ExternalSyntheticLambda2
                @Override // java.util.function.Function
                public /* synthetic */ Function andThen(Function function2) {
                    return Function$CC.$default$andThen(this, function2);
                }

                @Override // java.util.function.Function
                public final Object apply(Object obj) {
                    return DesugarCollections.CheckedMap.this.m1231lambda$computeIfAbsent$1$javautilDesugarCollections$CheckedMap(function, obj);
                }

                @Override // java.util.function.Function
                public /* synthetic */ Function compose(Function function2) {
                    return Function$CC.$default$compose(this, function2);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedMap != java.util.DesugarCollections$CheckedMap<K, V> */
        /* renamed from: lambda$computeIfAbsent$1$java-util-DesugarCollections$CheckedMap, reason: not valid java name */
        public /* synthetic */ Object m1231lambda$computeIfAbsent$1$javautilDesugarCollections$CheckedMap(Function mappingFunction, Object k) {
            Object apply = mappingFunction.apply(k);
            typeCheck(k, apply);
            return apply;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedMap != java.util.DesugarCollections$CheckedMap<K, V> */
        @Override // java.util.Map, p010j$.util.Map
        public V computeIfPresent(K k, BiFunction<? super K, ? super V, ? extends V> biFunction) {
            return (V) Map.EL.computeIfPresent(this.f782m, k, typeCheck(biFunction));
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedMap != java.util.DesugarCollections$CheckedMap<K, V> */
        @Override // java.util.Map, p010j$.util.Map
        public V compute(K k, BiFunction<? super K, ? super V, ? extends V> biFunction) {
            return (V) Map.EL.compute(this.f782m, k, typeCheck(biFunction));
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedMap != java.util.DesugarCollections$CheckedMap<K, V> */
        @Override // java.util.Map, p010j$.util.Map
        public V merge(K k, V v, final BiFunction<? super V, ? super V, ? extends V> biFunction) {
            Objects.requireNonNull(biFunction);
            return (V) Map.EL.merge(this.f782m, k, v, new BiFunction() { // from class: j$.util.DesugarCollections$CheckedMap$$ExternalSyntheticLambda1
                @Override // java.util.function.BiFunction
                public /* synthetic */ BiFunction andThen(Function function) {
                    return BiFunction$CC.$default$andThen(this, function);
                }

                @Override // java.util.function.BiFunction
                public final Object apply(Object obj, Object obj2) {
                    return DesugarCollections.CheckedMap.this.m1232lambda$merge$2$javautilDesugarCollections$CheckedMap(biFunction, obj, obj2);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedMap != java.util.DesugarCollections$CheckedMap<K, V> */
        /* renamed from: lambda$merge$2$java-util-DesugarCollections$CheckedMap, reason: not valid java name */
        public /* synthetic */ Object m1232lambda$merge$2$javautilDesugarCollections$CheckedMap(BiFunction remappingFunction, Object v1, Object v2) {
            Object apply = remappingFunction.apply(v1, v2);
            typeCheck(null, apply);
            return apply;
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* loaded from: classes18.dex */
        public static class CheckedEntrySet<K, V> implements Set<Map.Entry<K, V>> {

            /* renamed from: s */
            private final Set<Map.Entry<K, V>> f783s;
            private final Class<V> valueType;

            /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedMap$CheckedEntrySet != java.util.DesugarCollections$CheckedMap$CheckedEntrySet<K, V> */
            CheckedEntrySet(Set<Map.Entry<K, V>> s, Class<V> valueType) {
                this.f783s = s;
                this.valueType = valueType;
            }

            /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedMap$CheckedEntrySet != java.util.DesugarCollections$CheckedMap$CheckedEntrySet<K, V> */
            @Override // java.util.Set, java.util.Collection
            public int size() {
                return this.f783s.size();
            }

            /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedMap$CheckedEntrySet != java.util.DesugarCollections$CheckedMap$CheckedEntrySet<K, V> */
            @Override // java.util.Set, java.util.Collection
            public boolean isEmpty() {
                return this.f783s.isEmpty();
            }

            /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedMap$CheckedEntrySet != java.util.DesugarCollections$CheckedMap$CheckedEntrySet<K, V> */
            public String toString() {
                return this.f783s.toString();
            }

            /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedMap$CheckedEntrySet != java.util.DesugarCollections$CheckedMap$CheckedEntrySet<K, V> */
            @Override // java.util.Set, java.util.Collection
            public int hashCode() {
                return this.f783s.hashCode();
            }

            /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedMap$CheckedEntrySet != java.util.DesugarCollections$CheckedMap$CheckedEntrySet<K, V> */
            @Override // java.util.Set, java.util.Collection
            public void clear() {
                this.f783s.clear();
            }

            /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedMap$CheckedEntrySet != java.util.DesugarCollections$CheckedMap$CheckedEntrySet<K, V> */
            @Override // java.util.Set, java.util.Collection
            public boolean add(Map.Entry<K, V> e) {
                throw new UnsupportedOperationException();
            }

            /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedMap$CheckedEntrySet != java.util.DesugarCollections$CheckedMap$CheckedEntrySet<K, V> */
            @Override // java.util.Set, java.util.Collection
            public boolean addAll(java.util.Collection<? extends Map.Entry<K, V>> coll) {
                throw new UnsupportedOperationException();
            }

            /* JADX INFO: Access modifiers changed from: package-private */
            /* renamed from: j$.util.DesugarCollections$CheckedMap$CheckedEntrySet$1 */
            /* loaded from: classes18.dex */
            public class C26201 implements java.util.Iterator<Map.Entry<K, V>>, Iterator<Map.Entry<K, V>> {
                final /* synthetic */ java.util.Iterator val$i;

                C26201(java.util.Iterator it) {
                    this.val$i = it;
                }

                @Override // java.util.Iterator
                public boolean hasNext() {
                    return this.val$i.hasNext();
                }

                @Override // java.util.Iterator
                public void remove() {
                    this.val$i.remove();
                }

                @Override // java.util.Iterator
                public Map.Entry<K, V> next() {
                    return CheckedEntrySet.checkedEntry((Map.Entry) this.val$i.next(), CheckedEntrySet.this.valueType);
                }

                @Override // java.util.Iterator, p010j$.util.Iterator
                public void forEachRemaining(final Consumer<? super Map.Entry<K, V>> action) {
                    Iterator.EL.forEachRemaining(this.val$i, new Consumer() { // from class: j$.util.DesugarCollections$CheckedMap$CheckedEntrySet$1$$ExternalSyntheticLambda0
                        @Override // java.util.function.Consumer
                        public final void accept(Object obj) {
                            DesugarCollections.CheckedMap.CheckedEntrySet.C26201.this.m789x88a167ca(action, (Map.Entry) obj);
                        }

                        @Override // java.util.function.Consumer
                        public /* synthetic */ Consumer andThen(Consumer consumer) {
                            return Consumer$CC.$default$andThen(this, consumer);
                        }
                    });
                }

                /* JADX INFO: Access modifiers changed from: package-private */
                /* renamed from: lambda$forEachRemaining$0$java-util-DesugarCollections$CheckedMap$CheckedEntrySet$1 */
                public /* synthetic */ void m789x88a167ca(Consumer action, Map.Entry e) {
                    action.accept(CheckedEntrySet.checkedEntry(e, CheckedEntrySet.this.valueType));
                }
            }

            /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedMap$CheckedEntrySet != java.util.DesugarCollections$CheckedMap$CheckedEntrySet<K, V> */
            @Override // java.util.Set, java.util.Collection, java.lang.Iterable
            public java.util.Iterator<Map.Entry<K, V>> iterator() {
                java.util.Iterator<Map.Entry<K, V>> i = this.f783s.iterator();
                return new C26201(i);
            }

            /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedMap$CheckedEntrySet != java.util.DesugarCollections$CheckedMap$CheckedEntrySet<K, V> */
            @Override // java.util.Set, java.util.Collection
            public Object[] toArray() {
                Object[] source = this.f783s.toArray();
                Object[] dest = source.getClass() == Object[].class ? source : new Object[source.length];
                for (int i = 0; i < source.length; i++) {
                    dest[i] = checkedEntry((Map.Entry) source[i], this.valueType);
                }
                return dest;
            }

            /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedMap$CheckedEntrySet != java.util.DesugarCollections$CheckedMap$CheckedEntrySet<K, V> */
            /* JADX WARN: Multi-variable type inference failed */
            @Override // java.util.Set, java.util.Collection
            public <T> T[] toArray(T[] tArr) {
                T[] tArr2 = (T[]) this.f783s.toArray(tArr.length == 0 ? tArr : Arrays.copyOf(tArr, 0));
                for (int i = 0; i < tArr2.length; i++) {
                    tArr2[i] = checkedEntry((Map.Entry) tArr2[i], this.valueType);
                }
                if (tArr2.length > tArr.length) {
                    return tArr2;
                }
                System.arraycopy(tArr2, 0, tArr, 0, tArr2.length);
                if (tArr.length > tArr2.length) {
                    tArr[tArr2.length] = null;
                }
                return tArr;
            }

            /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedMap$CheckedEntrySet != java.util.DesugarCollections$CheckedMap$CheckedEntrySet<K, V> */
            @Override // java.util.Set, java.util.Collection
            public boolean contains(Object o) {
                if (!(o instanceof Map.Entry)) {
                    return false;
                }
                Map.Entry<?, ?> e = (Map.Entry) o;
                return this.f783s.contains(e instanceof CheckedEntry ? e : checkedEntry(e, this.valueType));
            }

            /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedMap$CheckedEntrySet != java.util.DesugarCollections$CheckedMap$CheckedEntrySet<K, V> */
            @Override // java.util.Set, java.util.Collection
            public boolean containsAll(java.util.Collection<?> c) {
                for (Object o : c) {
                    if (!contains(o)) {
                        return false;
                    }
                }
                return true;
            }

            /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedMap$CheckedEntrySet != java.util.DesugarCollections$CheckedMap$CheckedEntrySet<K, V> */
            @Override // java.util.Set, java.util.Collection
            public boolean remove(Object o) {
                if (!(o instanceof Map.Entry)) {
                    return false;
                }
                return this.f783s.remove(new AbstractMap.SimpleImmutableEntry((Map.Entry) o));
            }

            /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedMap$CheckedEntrySet != java.util.DesugarCollections$CheckedMap$CheckedEntrySet<K, V> */
            @Override // java.util.Set, java.util.Collection
            public boolean removeAll(java.util.Collection<?> c) {
                return batchRemove(c, false);
            }

            /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedMap$CheckedEntrySet != java.util.DesugarCollections$CheckedMap$CheckedEntrySet<K, V> */
            @Override // java.util.Set, java.util.Collection
            public boolean retainAll(java.util.Collection<?> c) {
                return batchRemove(c, true);
            }

            /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedMap$CheckedEntrySet != java.util.DesugarCollections$CheckedMap$CheckedEntrySet<K, V> */
            private boolean batchRemove(java.util.Collection<?> c, boolean complement) {
                Objects.requireNonNull(c);
                boolean modified = false;
                java.util.Iterator<Map.Entry<K, V>> it = iterator();
                while (it.hasNext()) {
                    if (c.contains(it.next()) != complement) {
                        it.remove();
                        modified = true;
                    }
                }
                return modified;
            }

            /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedMap$CheckedEntrySet != java.util.DesugarCollections$CheckedMap$CheckedEntrySet<K, V> */
            @Override // java.util.Set, java.util.Collection
            public boolean equals(Object o) {
                if (o == this) {
                    return true;
                }
                if (!(o instanceof Set)) {
                    return false;
                }
                Set<?> that = (Set) o;
                return that.size() == this.f783s.size() && containsAll(that);
            }

            static <K, V, T> CheckedEntry<K, V, T> checkedEntry(Map.Entry<K, V> e, Class<T> valueType) {
                return new CheckedEntry<>(e, valueType);
            }

            /* JADX INFO: Access modifiers changed from: private */
            /* loaded from: classes18.dex */
            public static class CheckedEntry<K, V, T> implements Map.Entry<K, V> {

                /* renamed from: e */
                private final Map.Entry<K, V> f784e;
                private final Class<T> valueType;

                /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedMap$CheckedEntrySet$CheckedEntry != java.util.DesugarCollections$CheckedMap$CheckedEntrySet$CheckedEntry<K, V, T> */
                CheckedEntry(Map.Entry<K, V> e, Class<T> valueType) {
                    this.f784e = (Map.Entry) Objects.requireNonNull(e);
                    this.valueType = (Class) Objects.requireNonNull(valueType);
                }

                /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedMap$CheckedEntrySet$CheckedEntry != java.util.DesugarCollections$CheckedMap$CheckedEntrySet$CheckedEntry<K, V, T> */
                @Override // java.util.Map.Entry
                public K getKey() {
                    return this.f784e.getKey();
                }

                /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedMap$CheckedEntrySet$CheckedEntry != java.util.DesugarCollections$CheckedMap$CheckedEntrySet$CheckedEntry<K, V, T> */
                @Override // java.util.Map.Entry
                public V getValue() {
                    return this.f784e.getValue();
                }

                /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedMap$CheckedEntrySet$CheckedEntry != java.util.DesugarCollections$CheckedMap$CheckedEntrySet$CheckedEntry<K, V, T> */
                @Override // java.util.Map.Entry
                public int hashCode() {
                    return this.f784e.hashCode();
                }

                /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedMap$CheckedEntrySet$CheckedEntry != java.util.DesugarCollections$CheckedMap$CheckedEntrySet$CheckedEntry<K, V, T> */
                public String toString() {
                    return this.f784e.toString();
                }

                /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedMap$CheckedEntrySet$CheckedEntry != java.util.DesugarCollections$CheckedMap$CheckedEntrySet$CheckedEntry<K, V, T> */
                @Override // java.util.Map.Entry
                public V setValue(V value) {
                    if (value != null && !this.valueType.isInstance(value)) {
                        throw new ClassCastException(badValueMsg(value));
                    }
                    return this.f784e.setValue(value);
                }

                /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedMap$CheckedEntrySet$CheckedEntry != java.util.DesugarCollections$CheckedMap$CheckedEntrySet$CheckedEntry<K, V, T> */
                private String badValueMsg(Object value) {
                    return "Attempt to insert " + value.getClass() + " value into map with value type " + this.valueType;
                }

                /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedMap$CheckedEntrySet$CheckedEntry != java.util.DesugarCollections$CheckedMap$CheckedEntrySet$CheckedEntry<K, V, T> */
                @Override // java.util.Map.Entry
                public boolean equals(Object o) {
                    if (o == this) {
                        return true;
                    }
                    if (!(o instanceof Map.Entry)) {
                        return false;
                    }
                    return this.f784e.equals(new AbstractMap.SimpleImmutableEntry((Map.Entry) o));
                }
            }
        }
    }

    public static <K, V> SortedMap<K, V> checkedSortedMap(SortedMap<K, V> m, Class<K> keyType, Class<V> valueType) {
        return new CheckedSortedMap(m, keyType, valueType);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes18.dex */
    public static class CheckedSortedMap<K, V> extends CheckedMap<K, V> implements SortedMap<K, V>, Serializable, Map<K, V> {
        private static final long serialVersionUID = 1599671320688067438L;

        /* renamed from: sm */
        private final SortedMap<K, V> f785sm;

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedSortedMap != java.util.DesugarCollections$CheckedSortedMap<K, V> */
        CheckedSortedMap(SortedMap<K, V> m, Class<K> keyType, Class<V> valueType) {
            super(m, keyType, valueType);
            this.f785sm = m;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedSortedMap != java.util.DesugarCollections$CheckedSortedMap<K, V> */
        @Override // java.util.SortedMap
        public Comparator<? super K> comparator() {
            return this.f785sm.comparator();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedSortedMap != java.util.DesugarCollections$CheckedSortedMap<K, V> */
        @Override // java.util.SortedMap
        public K firstKey() {
            return this.f785sm.firstKey();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedSortedMap != java.util.DesugarCollections$CheckedSortedMap<K, V> */
        @Override // java.util.SortedMap
        public K lastKey() {
            return this.f785sm.lastKey();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedSortedMap != java.util.DesugarCollections$CheckedSortedMap<K, V> */
        @Override // java.util.SortedMap
        public SortedMap<K, V> subMap(K fromKey, K toKey) {
            return DesugarCollections.checkedSortedMap(this.f785sm.subMap(fromKey, toKey), this.keyType, this.valueType);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedSortedMap != java.util.DesugarCollections$CheckedSortedMap<K, V> */
        @Override // java.util.SortedMap
        public SortedMap<K, V> headMap(K toKey) {
            return DesugarCollections.checkedSortedMap(this.f785sm.headMap(toKey), this.keyType, this.valueType);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.DesugarCollections$CheckedSortedMap != java.util.DesugarCollections$CheckedSortedMap<K, V> */
        @Override // java.util.SortedMap
        public SortedMap<K, V> tailMap(K fromKey) {
            return DesugarCollections.checkedSortedMap(this.f785sm.tailMap(fromKey), this.keyType, this.valueType);
        }
    }

    /* renamed from: eq */
    static boolean m788eq(Object o1, Object o2) {
        return o1 == null ? o2 == null : o1.equals(o2);
    }
}
