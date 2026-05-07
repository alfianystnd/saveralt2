package org.apache.commons.lang3.stream;

import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Enumeration;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.BinaryOperator;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.ObjectUtils$$ExternalSyntheticLambda0;
import org.apache.commons.lang3.Streams$ArrayCollector$$ExternalSyntheticLambda2;
import org.apache.commons.lang3.Streams$ArrayCollector$$ExternalSyntheticLambda3;
import org.apache.commons.lang3.function.Failable;
import org.apache.commons.lang3.function.FailableConsumer;
import org.apache.commons.lang3.function.FailableFunction;
import org.apache.commons.lang3.function.FailablePredicate;
import org.apache.commons.lang3.stream.Streams;
import p010j$.lang.Iterable;
import p010j$.util.Collection;
import p010j$.util.Objects;
import p010j$.util.Spliterator;
import p010j$.util.Spliterators;
import p010j$.util.function.BiFunction$CC;
import p010j$.util.function.Function$CC;
import p010j$.util.function.Predicate$CC;
import p010j$.util.stream.Collector;
import p010j$.util.stream.Stream;
import p010j$.util.stream.StreamSupport;

/* loaded from: classes19.dex */
public class Streams {

    /* loaded from: classes19.dex */
    public static class ArrayCollector<E> implements Collector<E, List<E>, E[]> {
        private static final Set<Collector.Characteristics> characteristics = Collections.emptySet();
        private final Class<E> elementType;

        public ArrayCollector(Class<E> elementType) {
            this.elementType = (Class) Objects.requireNonNull(elementType, "elementType");
        }

        @Override // p010j$.util.stream.Collector
        public BiConsumer<List<E>, E> accumulator() {
            return new Streams$ArrayCollector$$ExternalSyntheticLambda2();
        }

        @Override // p010j$.util.stream.Collector
        public Set<Collector.Characteristics> characteristics() {
            return characteristics;
        }

        @Override // p010j$.util.stream.Collector
        public BinaryOperator<List<E>> combiner() {
            return new BinaryOperator() { // from class: org.apache.commons.lang3.stream.Streams$ArrayCollector$$ExternalSyntheticLambda1
                @Override // java.util.function.BiFunction
                public /* synthetic */ BiFunction andThen(Function function) {
                    return BiFunction$CC.$default$andThen(this, function);
                }

                @Override // java.util.function.BiFunction
                public final Object apply(Object obj, Object obj2) {
                    return Streams.ArrayCollector.lambda$combiner$0((List) obj, (List) obj2);
                }
            };
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        public static /* synthetic */ List lambda$combiner$0(List left, List right) {
            left.addAll(right);
            return left;
        }

        @Override // p010j$.util.stream.Collector
        public Function<List<E>, E[]> finisher() {
            return new Function() { // from class: org.apache.commons.lang3.stream.Streams$ArrayCollector$$ExternalSyntheticLambda0
                @Override // java.util.function.Function
                public /* synthetic */ Function andThen(Function function) {
                    return Function$CC.$default$andThen(this, function);
                }

                @Override // java.util.function.Function
                public final Object apply(Object obj) {
                    return Streams.ArrayCollector.this.m933x3e66eb69((List) obj);
                }

                @Override // java.util.function.Function
                public /* synthetic */ Function compose(Function function) {
                    return Function$CC.$default$compose(this, function);
                }
            };
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* renamed from: lambda$finisher$1$org-apache-commons-lang3-stream-Streams$ArrayCollector */
        public /* synthetic */ Object[] m933x3e66eb69(List list) {
            return list.toArray(ArrayUtils.newInstance(this.elementType, list.size()));
        }

        @Override // p010j$.util.stream.Collector
        public Supplier<List<E>> supplier() {
            return new Streams$ArrayCollector$$ExternalSyntheticLambda3();
        }
    }

    /* loaded from: classes19.dex */
    private static final class EnumerationSpliterator<T> extends Spliterators.AbstractSpliterator<T> {
        private final Enumeration<T> enumeration;

        @Override // j$.util.Spliterators.AbstractSpliterator, p010j$.util.Spliterator
        public /* synthetic */ Comparator getComparator() {
            return Spliterator.CC.$default$getComparator(this);
        }

        @Override // j$.util.Spliterators.AbstractSpliterator, p010j$.util.Spliterator
        public /* synthetic */ long getExactSizeIfKnown() {
            return Spliterator.CC.$default$getExactSizeIfKnown(this);
        }

        @Override // j$.util.Spliterators.AbstractSpliterator, p010j$.util.Spliterator
        public /* synthetic */ boolean hasCharacteristics(int i) {
            return Spliterator.CC.$default$hasCharacteristics(this, i);
        }

        protected EnumerationSpliterator(long estimatedSize, int additionalCharacteristics, Enumeration<T> enumeration) {
            super(estimatedSize, additionalCharacteristics);
            this.enumeration = (Enumeration) Objects.requireNonNull(enumeration, "enumeration");
        }

        @Override // j$.util.Spliterators.AbstractSpliterator, p010j$.util.Spliterator
        public void forEachRemaining(Consumer<? super T> action) {
            while (this.enumeration.hasMoreElements()) {
                next(action);
            }
        }

        private boolean next(Consumer<? super T> consumer) {
            consumer.accept(this.enumeration.nextElement());
            return true;
        }

        @Override // p010j$.util.Spliterator
        public boolean tryAdvance(Consumer<? super T> action) {
            return this.enumeration.hasMoreElements() && next(action);
        }
    }

    /* loaded from: classes19.dex */
    public static class FailableStream<T> {
        private Stream<T> stream;
        private boolean terminated;

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.Stream != java.util.stream.Stream<T> */
        public FailableStream(Stream<T> stream) {
            this.stream = stream;
        }

        public boolean allMatch(FailablePredicate<T, ?> predicate) {
            assertNotTerminated();
            return stream().allMatch(Failable.asPredicate(predicate));
        }

        public boolean anyMatch(FailablePredicate<T, ?> predicate) {
            assertNotTerminated();
            return stream().anyMatch(Failable.asPredicate(predicate));
        }

        protected void assertNotTerminated() {
            if (this.terminated) {
                throw new IllegalStateException("This stream is already terminated.");
            }
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.Collector != java.util.stream.Collector<? super T, A, R> */
        public <A, R> R collect(Collector<? super T, A, R> collector) {
            makeTerminated();
            return (R) stream().collect(collector);
        }

        public <A, R> R collect(Supplier<R> supplier, BiConsumer<R, ? super T> biConsumer, BiConsumer<R, R> biConsumer2) {
            makeTerminated();
            return (R) stream().collect(supplier, biConsumer, biConsumer2);
        }

        public FailableStream<T> filter(FailablePredicate<T, ?> predicate) {
            assertNotTerminated();
            this.stream = this.stream.filter(Failable.asPredicate(predicate));
            return this;
        }

        public void forEach(FailableConsumer<T, ?> action) {
            makeTerminated();
            stream().forEach(Failable.asConsumer(action));
        }

        protected void makeTerminated() {
            assertNotTerminated();
            this.terminated = true;
        }

        public <R> FailableStream<R> map(FailableFunction<T, R, ?> mapper) {
            assertNotTerminated();
            return new FailableStream<>(this.stream.map(Failable.asFunction(mapper)));
        }

        public T reduce(T identity, BinaryOperator<T> accumulator) {
            makeTerminated();
            return stream().reduce(identity, accumulator);
        }

        public Stream<T> stream() {
            return this.stream;
        }
    }

    public static <T> FailableStream<T> failableStream(Collection<T> stream) {
        return failableStream(m929of((Collection) stream));
    }

    /* JADX WARN: Generic types in debug info not equals: j$.util.stream.Stream != java.util.stream.Stream<T> */
    public static <T> FailableStream<T> failableStream(Stream<T> stream) {
        return new FailableStream<>(stream);
    }

    public static <T> FailableStream<T> failableStream(T value) {
        return failableStream(streamOf(value));
    }

    @SafeVarargs
    public static <T> FailableStream<T> failableStream(T... values) {
        return failableStream(m932of(values));
    }

    public static <E> Stream<E> instancesOf(Class<? super E> clazz, Collection<? super E> collection) {
        return instancesOf(clazz, (Stream<?>) m929of((Collection) collection));
    }

    /* JADX WARN: Generic types in debug info not equals: j$.util.stream.Stream != java.util.stream.Stream<?> */
    private static <E> Stream<E> instancesOf(final Class<? super E> clazz, Stream<?> stream) {
        Stream m927of = m927of(stream);
        Objects.requireNonNull(clazz);
        return m927of.filter(new Predicate() { // from class: org.apache.commons.lang3.stream.Streams$$ExternalSyntheticLambda0
            @Override // java.util.function.Predicate
            public /* synthetic */ Predicate and(Predicate predicate) {
                return Predicate$CC.$default$and(this, predicate);
            }

            @Override // java.util.function.Predicate
            public /* synthetic */ Predicate negate() {
                return Predicate$CC.$default$negate(this);
            }

            @Override // java.util.function.Predicate
            /* renamed from: or */
            public /* synthetic */ Predicate mo298or(Predicate predicate) {
                return Predicate$CC.$default$or(this, predicate);
            }

            @Override // java.util.function.Predicate
            public final boolean test(Object obj) {
                return clazz.isInstance(obj);
            }
        });
    }

    public static <E> Stream<E> nonNull(Collection<E> collection) {
        return m929of((Collection) collection).filter(new ObjectUtils$$ExternalSyntheticLambda0());
    }

    public static <E> Stream<E> nonNull(E array) {
        return nonNull(streamOf(array));
    }

    @SafeVarargs
    public static <E> Stream<E> nonNull(E... array) {
        return nonNull(m932of(array));
    }

    /* JADX WARN: Generic types in debug info not equals: j$.util.stream.Stream != java.util.stream.Stream<E> */
    public static <E> Stream<E> nonNull(Stream<E> stream) {
        return m927of(stream).filter(new ObjectUtils$$ExternalSyntheticLambda0());
    }

    /* renamed from: of */
    public static <E> Stream<E> m929of(Collection<E> collection) {
        return collection == null ? Stream.CC.empty() : Collection.EL.stream(collection);
    }

    /* renamed from: of */
    public static <E> Stream<E> m930of(Enumeration<E> enumeration) {
        return StreamSupport.stream(new EnumerationSpliterator(Long.MAX_VALUE, 16, enumeration), false);
    }

    /* renamed from: of */
    public static <E> Stream<E> m928of(Iterable<E> iterable) {
        return iterable == null ? Stream.CC.empty() : StreamSupport.stream(Iterable.EL.spliterator(iterable), false);
    }

    /* renamed from: of */
    public static <E> Stream<E> m931of(Iterator<E> iterator) {
        return iterator == null ? Stream.CC.empty() : StreamSupport.stream(Spliterators.spliteratorUnknownSize(iterator, 16), false);
    }

    /* JADX WARN: Generic types in debug info not equals: j$.util.stream.Stream != java.util.stream.Stream<E> */
    /* renamed from: of */
    private static <E> Stream<E> m927of(Stream<E> stream) {
        return stream == null ? Stream.CC.empty() : stream;
    }

    @SafeVarargs
    /* renamed from: of */
    public static <T> Stream<T> m932of(T... values) {
        return values == null ? Stream.CC.empty() : Stream.CC.m851of((Object[]) values);
    }

    @Deprecated
    public static <E> FailableStream<E> stream(java.util.Collection<E> collection) {
        return failableStream((java.util.Collection) collection);
    }

    /* JADX WARN: Generic types in debug info not equals: j$.util.stream.Stream != java.util.stream.Stream<T> */
    @Deprecated
    public static <T> FailableStream<T> stream(Stream<T> stream) {
        return failableStream((Stream) stream);
    }

    private static <T> Stream<T> streamOf(T value) {
        return value == null ? Stream.CC.empty() : Stream.CC.m850of(value);
    }

    public static <T> Collector<T, ?, T[]> toArray(Class<T> elementType) {
        return new ArrayCollector(elementType);
    }

    @Deprecated
    public Streams() {
    }
}
