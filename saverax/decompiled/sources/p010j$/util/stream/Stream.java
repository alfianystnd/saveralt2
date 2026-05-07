package p010j$.util.stream;

import java.util.Comparator;
import java.util.Iterator;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.BinaryOperator;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.function.ToDoubleFunction;
import java.util.function.ToIntFunction;
import java.util.function.ToLongFunction;
import java.util.function.UnaryOperator;
import p010j$.util.DesugarArrays;
import p010j$.util.Objects;
import p010j$.util.Optional;
import p010j$.util.OptionalConversions;
import p010j$.util.Spliterator;
import p010j$.util.Spliterators;
import p010j$.util.stream.BaseStream;
import p010j$.util.stream.Collector;
import p010j$.util.stream.DoubleStream;
import p010j$.util.stream.IntStream;
import p010j$.util.stream.LongStream;
import p010j$.util.stream.StreamSpliterators;
import p010j$.util.stream.Streams;
import p010j$.util.stream.WhileOps;

/* loaded from: classes18.dex */
public interface Stream<T> extends BaseStream<T, Stream<T>> {

    /* compiled from: D8$$SyntheticClass */
    /* loaded from: classes18.dex */
    public final /* synthetic */ class VivifiedWrapper implements Stream {
        public final /* synthetic */ java.util.stream.Stream wrappedValue;

        private /* synthetic */ VivifiedWrapper(java.util.stream.Stream stream) {
            this.wrappedValue = stream;
        }

        public static /* synthetic */ Stream convert(java.util.stream.Stream stream) {
            if (stream == null) {
                return null;
            }
            return stream instanceof Wrapper ? Stream.this : new VivifiedWrapper(stream);
        }

        @Override // p010j$.util.stream.Stream
        public /* synthetic */ boolean allMatch(Predicate predicate) {
            return this.wrappedValue.allMatch(predicate);
        }

        @Override // p010j$.util.stream.Stream
        public /* synthetic */ boolean anyMatch(Predicate predicate) {
            return this.wrappedValue.anyMatch(predicate);
        }

        @Override // p010j$.util.stream.BaseStream, java.lang.AutoCloseable
        public /* synthetic */ void close() {
            this.wrappedValue.close();
        }

        @Override // p010j$.util.stream.Stream
        public /* synthetic */ Object collect(Collector collector) {
            return this.wrappedValue.collect(Collector.Wrapper.convert(collector));
        }

        @Override // p010j$.util.stream.Stream
        public /* synthetic */ Object collect(Supplier supplier, BiConsumer biConsumer, BiConsumer biConsumer2) {
            return this.wrappedValue.collect(supplier, biConsumer, biConsumer2);
        }

        @Override // p010j$.util.stream.Stream
        public /* synthetic */ long count() {
            return this.wrappedValue.count();
        }

        @Override // p010j$.util.stream.Stream
        public /* synthetic */ Stream distinct() {
            return convert(this.wrappedValue.distinct());
        }

        @Override // p010j$.util.stream.Stream
        public /* synthetic */ Stream dropWhile(Predicate predicate) {
            return convert(this.wrappedValue.dropWhile(predicate));
        }

        public /* synthetic */ boolean equals(Object obj) {
            java.util.stream.Stream stream = this.wrappedValue;
            if (obj instanceof VivifiedWrapper) {
                obj = ((VivifiedWrapper) obj).wrappedValue;
            }
            return stream.equals(obj);
        }

        @Override // p010j$.util.stream.Stream
        public /* synthetic */ Stream filter(Predicate predicate) {
            return convert(this.wrappedValue.filter(predicate));
        }

        @Override // p010j$.util.stream.Stream
        public /* synthetic */ Optional findAny() {
            return OptionalConversions.convert(this.wrappedValue.findAny());
        }

        @Override // p010j$.util.stream.Stream
        public /* synthetic */ Optional findFirst() {
            return OptionalConversions.convert(this.wrappedValue.findFirst());
        }

        @Override // p010j$.util.stream.Stream
        public /* synthetic */ Stream flatMap(Function function) {
            return convert(this.wrappedValue.flatMap(FlatMapApiFlips.flipFunctionReturningStream((Function<?, ?>) function)));
        }

        /* JADX WARN: Multi-variable type inference failed */
        @Override // p010j$.util.stream.Stream
        public /* synthetic */ DoubleStream flatMapToDouble(Function function) {
            return DoubleStream.VivifiedWrapper.convert(this.wrappedValue.flatMapToDouble(FlatMapApiFlips.flipFunctionReturningStream((Function<?, ?>) function)));
        }

        /* JADX WARN: Multi-variable type inference failed */
        @Override // p010j$.util.stream.Stream
        public /* synthetic */ IntStream flatMapToInt(Function function) {
            return IntStream.VivifiedWrapper.convert(this.wrappedValue.flatMapToInt(FlatMapApiFlips.flipFunctionReturningStream((Function<?, ?>) function)));
        }

        /* JADX WARN: Multi-variable type inference failed */
        @Override // p010j$.util.stream.Stream
        public /* synthetic */ LongStream flatMapToLong(Function function) {
            return LongStream.VivifiedWrapper.convert(this.wrappedValue.flatMapToLong(FlatMapApiFlips.flipFunctionReturningStream((Function<?, ?>) function)));
        }

        @Override // p010j$.util.stream.Stream
        public /* synthetic */ void forEach(Consumer consumer) {
            this.wrappedValue.forEach(consumer);
        }

        @Override // p010j$.util.stream.Stream
        public /* synthetic */ void forEachOrdered(Consumer consumer) {
            this.wrappedValue.forEachOrdered(consumer);
        }

        public /* synthetic */ int hashCode() {
            return this.wrappedValue.hashCode();
        }

        @Override // p010j$.util.stream.BaseStream
        public /* synthetic */ boolean isParallel() {
            return this.wrappedValue.isParallel();
        }

        @Override // p010j$.util.stream.BaseStream
        public /* synthetic */ Iterator iterator() {
            return this.wrappedValue.iterator();
        }

        @Override // p010j$.util.stream.Stream
        public /* synthetic */ Stream limit(long j) {
            return convert(this.wrappedValue.limit(j));
        }

        @Override // p010j$.util.stream.Stream
        public /* synthetic */ Stream map(Function function) {
            return convert(this.wrappedValue.map(function));
        }

        @Override // p010j$.util.stream.Stream
        public /* synthetic */ DoubleStream mapToDouble(ToDoubleFunction toDoubleFunction) {
            return DoubleStream.VivifiedWrapper.convert(this.wrappedValue.mapToDouble(toDoubleFunction));
        }

        @Override // p010j$.util.stream.Stream
        public /* synthetic */ IntStream mapToInt(ToIntFunction toIntFunction) {
            return IntStream.VivifiedWrapper.convert(this.wrappedValue.mapToInt(toIntFunction));
        }

        @Override // p010j$.util.stream.Stream
        public /* synthetic */ LongStream mapToLong(ToLongFunction toLongFunction) {
            return LongStream.VivifiedWrapper.convert(this.wrappedValue.mapToLong(toLongFunction));
        }

        @Override // p010j$.util.stream.Stream
        public /* synthetic */ Optional max(Comparator comparator) {
            return OptionalConversions.convert(this.wrappedValue.max(comparator));
        }

        @Override // p010j$.util.stream.Stream
        public /* synthetic */ Optional min(Comparator comparator) {
            return OptionalConversions.convert(this.wrappedValue.min(comparator));
        }

        @Override // p010j$.util.stream.Stream
        public /* synthetic */ boolean noneMatch(Predicate predicate) {
            return this.wrappedValue.noneMatch(predicate);
        }

        @Override // p010j$.util.stream.BaseStream
        public /* synthetic */ BaseStream onClose(Runnable runnable) {
            return BaseStream.VivifiedWrapper.convert(this.wrappedValue.onClose(runnable));
        }

        @Override // p010j$.util.stream.BaseStream
        public /* synthetic */ BaseStream parallel() {
            return BaseStream.VivifiedWrapper.convert(this.wrappedValue.parallel());
        }

        @Override // p010j$.util.stream.Stream
        public /* synthetic */ Stream peek(Consumer consumer) {
            return convert(this.wrappedValue.peek(consumer));
        }

        @Override // p010j$.util.stream.Stream
        public /* synthetic */ Optional reduce(BinaryOperator binaryOperator) {
            return OptionalConversions.convert(this.wrappedValue.reduce(binaryOperator));
        }

        @Override // p010j$.util.stream.Stream
        public /* synthetic */ Object reduce(Object obj, BiFunction biFunction, BinaryOperator binaryOperator) {
            return this.wrappedValue.reduce(obj, biFunction, binaryOperator);
        }

        @Override // p010j$.util.stream.Stream
        public /* synthetic */ Object reduce(Object obj, BinaryOperator binaryOperator) {
            return this.wrappedValue.reduce(obj, binaryOperator);
        }

        @Override // p010j$.util.stream.BaseStream
        public /* synthetic */ BaseStream sequential() {
            return BaseStream.VivifiedWrapper.convert(this.wrappedValue.sequential());
        }

        @Override // p010j$.util.stream.Stream
        public /* synthetic */ Stream skip(long j) {
            return convert(this.wrappedValue.skip(j));
        }

        @Override // p010j$.util.stream.Stream
        public /* synthetic */ Stream sorted() {
            return convert(this.wrappedValue.sorted());
        }

        @Override // p010j$.util.stream.Stream
        public /* synthetic */ Stream sorted(Comparator comparator) {
            return convert(this.wrappedValue.sorted(comparator));
        }

        @Override // p010j$.util.stream.BaseStream
        public /* synthetic */ Spliterator spliterator() {
            return Spliterator.VivifiedWrapper.convert(this.wrappedValue.spliterator());
        }

        @Override // p010j$.util.stream.Stream
        public /* synthetic */ Stream takeWhile(Predicate predicate) {
            return convert(this.wrappedValue.takeWhile(predicate));
        }

        @Override // p010j$.util.stream.Stream
        public /* synthetic */ Object[] toArray() {
            return this.wrappedValue.toArray();
        }

        @Override // p010j$.util.stream.Stream
        public /* synthetic */ Object[] toArray(IntFunction intFunction) {
            return this.wrappedValue.toArray(intFunction);
        }

        @Override // p010j$.util.stream.BaseStream
        public /* synthetic */ BaseStream unordered() {
            return BaseStream.VivifiedWrapper.convert(this.wrappedValue.unordered());
        }
    }

    /* compiled from: D8$$SyntheticClass */
    /* loaded from: classes18.dex */
    public final /* synthetic */ class Wrapper implements java.util.stream.Stream {
        private /* synthetic */ Wrapper() {
        }

        public static /* synthetic */ java.util.stream.Stream convert(Stream stream) {
            if (stream == null) {
                return null;
            }
            return stream instanceof VivifiedWrapper ? ((VivifiedWrapper) stream).wrappedValue : new Wrapper();
        }

        @Override // java.util.stream.Stream
        public /* synthetic */ boolean allMatch(Predicate predicate) {
            return Stream.this.allMatch(predicate);
        }

        @Override // java.util.stream.Stream
        public /* synthetic */ boolean anyMatch(Predicate predicate) {
            return Stream.this.anyMatch(predicate);
        }

        @Override // java.util.stream.BaseStream, java.lang.AutoCloseable
        public /* synthetic */ void close() {
            Stream.this.close();
        }

        @Override // java.util.stream.Stream
        public /* synthetic */ Object collect(Supplier supplier, BiConsumer biConsumer, BiConsumer biConsumer2) {
            return Stream.this.collect(supplier, biConsumer, biConsumer2);
        }

        @Override // java.util.stream.Stream
        public /* synthetic */ Object collect(java.util.stream.Collector collector) {
            return Stream.this.collect(Collector.VivifiedWrapper.convert(collector));
        }

        @Override // java.util.stream.Stream
        public /* synthetic */ long count() {
            return Stream.this.count();
        }

        @Override // java.util.stream.Stream
        public /* synthetic */ java.util.stream.Stream distinct() {
            return convert(Stream.this.distinct());
        }

        @Override // java.util.stream.Stream
        public /* synthetic */ java.util.stream.Stream dropWhile(Predicate predicate) {
            return convert(Stream.this.dropWhile(predicate));
        }

        public /* synthetic */ boolean equals(Object obj) {
            Stream stream = Stream.this;
            if (obj instanceof Wrapper) {
                obj = Stream.this;
            }
            return stream.equals(obj);
        }

        @Override // java.util.stream.Stream
        public /* synthetic */ java.util.stream.Stream filter(Predicate predicate) {
            return convert(Stream.this.filter(predicate));
        }

        @Override // java.util.stream.Stream
        public /* synthetic */ java.util.Optional findAny() {
            return OptionalConversions.convert(Stream.this.findAny());
        }

        @Override // java.util.stream.Stream
        public /* synthetic */ java.util.Optional findFirst() {
            return OptionalConversions.convert(Stream.this.findFirst());
        }

        @Override // java.util.stream.Stream
        public /* synthetic */ java.util.stream.Stream flatMap(Function function) {
            return convert(Stream.this.flatMap(FlatMapApiFlips.flipFunctionReturningStream((Function<?, ?>) function)));
        }

        /* JADX WARN: Multi-variable type inference failed */
        @Override // java.util.stream.Stream
        public /* synthetic */ java.util.stream.DoubleStream flatMapToDouble(Function function) {
            return DoubleStream.Wrapper.convert(Stream.this.flatMapToDouble(FlatMapApiFlips.flipFunctionReturningStream((Function<?, ?>) function)));
        }

        /* JADX WARN: Multi-variable type inference failed */
        @Override // java.util.stream.Stream
        public /* synthetic */ java.util.stream.IntStream flatMapToInt(Function function) {
            return IntStream.Wrapper.convert(Stream.this.flatMapToInt(FlatMapApiFlips.flipFunctionReturningStream((Function<?, ?>) function)));
        }

        /* JADX WARN: Multi-variable type inference failed */
        @Override // java.util.stream.Stream
        public /* synthetic */ java.util.stream.LongStream flatMapToLong(Function function) {
            return LongStream.Wrapper.convert(Stream.this.flatMapToLong(FlatMapApiFlips.flipFunctionReturningStream((Function<?, ?>) function)));
        }

        @Override // java.util.stream.Stream
        public /* synthetic */ void forEach(Consumer consumer) {
            Stream.this.forEach(consumer);
        }

        @Override // java.util.stream.Stream
        public /* synthetic */ void forEachOrdered(Consumer consumer) {
            Stream.this.forEachOrdered(consumer);
        }

        public /* synthetic */ int hashCode() {
            return Stream.this.hashCode();
        }

        @Override // java.util.stream.BaseStream
        public /* synthetic */ boolean isParallel() {
            return Stream.this.isParallel();
        }

        @Override // java.util.stream.BaseStream
        public /* synthetic */ Iterator iterator() {
            return Stream.this.iterator();
        }

        @Override // java.util.stream.Stream
        public /* synthetic */ java.util.stream.Stream limit(long j) {
            return convert(Stream.this.limit(j));
        }

        @Override // java.util.stream.Stream
        public /* synthetic */ java.util.stream.Stream map(Function function) {
            return convert(Stream.this.map(function));
        }

        @Override // java.util.stream.Stream
        public /* synthetic */ java.util.stream.DoubleStream mapToDouble(ToDoubleFunction toDoubleFunction) {
            return DoubleStream.Wrapper.convert(Stream.this.mapToDouble(toDoubleFunction));
        }

        @Override // java.util.stream.Stream
        public /* synthetic */ java.util.stream.IntStream mapToInt(ToIntFunction toIntFunction) {
            return IntStream.Wrapper.convert(Stream.this.mapToInt(toIntFunction));
        }

        @Override // java.util.stream.Stream
        public /* synthetic */ java.util.stream.LongStream mapToLong(ToLongFunction toLongFunction) {
            return LongStream.Wrapper.convert(Stream.this.mapToLong(toLongFunction));
        }

        @Override // java.util.stream.Stream
        public /* synthetic */ java.util.Optional max(Comparator comparator) {
            return OptionalConversions.convert(Stream.this.max(comparator));
        }

        @Override // java.util.stream.Stream
        public /* synthetic */ java.util.Optional min(Comparator comparator) {
            return OptionalConversions.convert(Stream.this.min(comparator));
        }

        @Override // java.util.stream.Stream
        public /* synthetic */ boolean noneMatch(Predicate predicate) {
            return Stream.this.noneMatch(predicate);
        }

        @Override // java.util.stream.BaseStream
        public /* synthetic */ java.util.stream.BaseStream onClose(Runnable runnable) {
            return BaseStream.Wrapper.convert(Stream.this.onClose(runnable));
        }

        @Override // java.util.stream.BaseStream
        public /* synthetic */ java.util.stream.BaseStream parallel() {
            return BaseStream.Wrapper.convert(Stream.this.parallel());
        }

        @Override // java.util.stream.Stream
        public /* synthetic */ java.util.stream.Stream peek(Consumer consumer) {
            return convert(Stream.this.peek(consumer));
        }

        @Override // java.util.stream.Stream
        public /* synthetic */ Object reduce(Object obj, BiFunction biFunction, BinaryOperator binaryOperator) {
            return Stream.this.reduce(obj, biFunction, binaryOperator);
        }

        @Override // java.util.stream.Stream
        public /* synthetic */ Object reduce(Object obj, BinaryOperator binaryOperator) {
            return Stream.this.reduce(obj, binaryOperator);
        }

        @Override // java.util.stream.Stream
        public /* synthetic */ java.util.Optional reduce(BinaryOperator binaryOperator) {
            return OptionalConversions.convert(Stream.this.reduce(binaryOperator));
        }

        @Override // java.util.stream.BaseStream
        public /* synthetic */ java.util.stream.BaseStream sequential() {
            return BaseStream.Wrapper.convert(Stream.this.sequential());
        }

        @Override // java.util.stream.Stream
        public /* synthetic */ java.util.stream.Stream skip(long j) {
            return convert(Stream.this.skip(j));
        }

        @Override // java.util.stream.Stream
        public /* synthetic */ java.util.stream.Stream sorted() {
            return convert(Stream.this.sorted());
        }

        @Override // java.util.stream.Stream
        public /* synthetic */ java.util.stream.Stream sorted(Comparator comparator) {
            return convert(Stream.this.sorted(comparator));
        }

        @Override // java.util.stream.BaseStream
        public /* synthetic */ java.util.Spliterator spliterator() {
            return Spliterator.Wrapper.convert(Stream.this.spliterator());
        }

        @Override // java.util.stream.Stream
        public /* synthetic */ java.util.stream.Stream takeWhile(Predicate predicate) {
            return convert(Stream.this.takeWhile(predicate));
        }

        @Override // java.util.stream.Stream
        public /* synthetic */ Object[] toArray() {
            return Stream.this.toArray();
        }

        @Override // java.util.stream.Stream
        public /* synthetic */ Object[] toArray(IntFunction intFunction) {
            return Stream.this.toArray(intFunction);
        }

        @Override // java.util.stream.BaseStream
        public /* synthetic */ java.util.stream.BaseStream unordered() {
            return BaseStream.Wrapper.convert(Stream.this.unordered());
        }
    }

    boolean allMatch(Predicate<? super T> predicate);

    boolean anyMatch(Predicate<? super T> predicate);

    <R, A> R collect(Collector<? super T, A, R> collector);

    <R> R collect(Supplier<R> supplier, BiConsumer<R, ? super T> biConsumer, BiConsumer<R, R> biConsumer2);

    long count();

    Stream<T> distinct();

    Stream<T> dropWhile(Predicate<? super T> predicate);

    Stream<T> filter(Predicate<? super T> predicate);

    Optional<T> findAny();

    Optional<T> findFirst();

    <R> Stream<R> flatMap(Function<? super T, ? extends Stream<? extends R>> function);

    DoubleStream flatMapToDouble(Function<? super T, ? extends DoubleStream> function);

    IntStream flatMapToInt(Function<? super T, ? extends IntStream> function);

    LongStream flatMapToLong(Function<? super T, ? extends LongStream> function);

    void forEach(Consumer<? super T> consumer);

    void forEachOrdered(Consumer<? super T> consumer);

    Stream<T> limit(long j);

    <R> Stream<R> map(Function<? super T, ? extends R> function);

    DoubleStream mapToDouble(ToDoubleFunction<? super T> toDoubleFunction);

    IntStream mapToInt(ToIntFunction<? super T> toIntFunction);

    LongStream mapToLong(ToLongFunction<? super T> toLongFunction);

    Optional<T> max(Comparator<? super T> comparator);

    Optional<T> min(Comparator<? super T> comparator);

    boolean noneMatch(Predicate<? super T> predicate);

    Stream<T> peek(Consumer<? super T> consumer);

    Optional<T> reduce(BinaryOperator<T> binaryOperator);

    <U> U reduce(U u, BiFunction<U, ? super T, U> biFunction, BinaryOperator<U> binaryOperator);

    T reduce(T t, BinaryOperator<T> binaryOperator);

    Stream<T> skip(long j);

    Stream<T> sorted();

    Stream<T> sorted(Comparator<? super T> comparator);

    Stream<T> takeWhile(Predicate<? super T> predicate);

    Object[] toArray();

    <A> A[] toArray(IntFunction<A[]> intFunction);

    /* renamed from: j$.util.stream.Stream$-CC */
    /* loaded from: classes18.dex */
    public final /* synthetic */ class CC {
        public static Stream $default$takeWhile(Stream _this, Predicate predicate) {
            Objects.requireNonNull(predicate);
            return StreamSupport.stream(new WhileOps.UnorderedWhileSpliterator.OfRef.Taking(_this.spliterator(), true, predicate), _this.isParallel()).onClose(new Stream$$ExternalSyntheticLambda0(_this));
        }

        public static Stream $default$dropWhile(Stream _this, Predicate predicate) {
            Objects.requireNonNull(predicate);
            return StreamSupport.stream(new WhileOps.UnorderedWhileSpliterator.OfRef.Dropping(_this.spliterator(), true, predicate), _this.isParallel()).onClose(new Stream$$ExternalSyntheticLambda0(_this));
        }

        public static <T> Builder<T> builder() {
            return new Streams.StreamBuilderImpl();
        }

        public static <T> Stream<T> empty() {
            return StreamSupport.stream(Spliterators.emptySpliterator(), false);
        }

        /* renamed from: of */
        public static <T> Stream<T> m850of(T t) {
            return StreamSupport.stream(new Streams.StreamBuilderImpl(t), false);
        }

        public static <T> Stream<T> ofNullable(T t) {
            return t == null ? empty() : StreamSupport.stream(new Streams.StreamBuilderImpl(t), false);
        }

        /* renamed from: of */
        public static <T> Stream<T> m851of(T... values) {
            return DesugarArrays.stream(values);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.Spliterator != java.util.Spliterator<T> */
        public static <T> Stream<T> iterate(T seed, UnaryOperator<T> f) {
            Objects.requireNonNull(f);
            return StreamSupport.stream(new Spliterators.AbstractSpliterator<T>(Long.MAX_VALUE, 1040) { // from class: j$.util.stream.Stream.1
                T prev;
                boolean started;
                final /* synthetic */ UnaryOperator val$f;
                final /* synthetic */ Object val$seed;

                /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
                C27041(long est, int additionalCharacteristics, UnaryOperator f2, Object seed2) {
                    super(est, additionalCharacteristics);
                    r4 = f2;
                    r5 = seed2;
                }

                @Override // p010j$.util.Spliterator
                public boolean tryAdvance(Consumer<? super T> consumer) {
                    T t;
                    Objects.requireNonNull(consumer);
                    if (this.started) {
                        t = r4.apply(this.prev);
                    } else {
                        t = (T) r5;
                        this.started = true;
                    }
                    this.prev = t;
                    consumer.accept(t);
                    return true;
                }
            }, false);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.Spliterator != java.util.Spliterator<T> */
        public static <T> Stream<T> iterate(T seed, Predicate<? super T> hasNext, UnaryOperator<T> next) {
            Objects.requireNonNull(next);
            Objects.requireNonNull(hasNext);
            return StreamSupport.stream(new Spliterators.AbstractSpliterator<T>(Long.MAX_VALUE, 1040) { // from class: j$.util.stream.Stream.2
                boolean finished;
                T prev;
                boolean started;
                final /* synthetic */ Predicate val$hasNext;
                final /* synthetic */ UnaryOperator val$next;
                final /* synthetic */ Object val$seed;

                /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
                C27052(long est, int additionalCharacteristics, UnaryOperator next2, Object seed2, Predicate hasNext2) {
                    super(est, additionalCharacteristics);
                    r4 = next2;
                    r5 = seed2;
                    r6 = hasNext2;
                }

                @Override // p010j$.util.Spliterator
                public boolean tryAdvance(Consumer<? super T> consumer) {
                    T t;
                    Objects.requireNonNull(consumer);
                    if (this.finished) {
                        return false;
                    }
                    if (this.started) {
                        t = r4.apply(this.prev);
                    } else {
                        t = (T) r5;
                        this.started = true;
                    }
                    if (!r6.test(t)) {
                        this.prev = null;
                        this.finished = true;
                        return false;
                    }
                    this.prev = t;
                    consumer.accept(t);
                    return true;
                }

                /* JADX WARN: Multi-variable type inference failed */
                @Override // j$.util.Spliterators.AbstractSpliterator, p010j$.util.Spliterator
                public void forEachRemaining(Consumer<? super T> action) {
                    Objects.requireNonNull(action);
                    if (this.finished) {
                        return;
                    }
                    this.finished = true;
                    Object apply = this.started ? r4.apply(this.prev) : r5;
                    this.prev = null;
                    while (r6.test(apply)) {
                        action.accept(apply);
                        apply = r4.apply(apply);
                    }
                }
            }, false);
        }

        public static <T> Stream<T> generate(Supplier<? extends T> s) {
            Objects.requireNonNull(s);
            return StreamSupport.stream(new StreamSpliterators.InfiniteSupplyingSpliterator.OfRef(Long.MAX_VALUE, s), false);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.Spliterator != java.util.Spliterator<T> */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.Stream != java.util.stream.Stream<? extends T> */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.Stream != java.util.stream.Stream<T> */
        public static <T> Stream<T> concat(Stream<? extends T> stream, Stream<? extends T> stream2) {
            Objects.requireNonNull(stream);
            Objects.requireNonNull(stream2);
            return StreamSupport.stream(new Streams.ConcatSpliterator.OfRef(stream.spliterator(), stream2.spliterator()), stream.isParallel() || stream2.isParallel()).onClose(Streams.composedClose(stream, stream2));
        }
    }

    /* renamed from: j$.util.stream.Stream$1 */
    /* loaded from: classes18.dex */
    class C27041 extends Spliterators.AbstractSpliterator<T> {
        T prev;
        boolean started;
        final /* synthetic */ UnaryOperator val$f;
        final /* synthetic */ Object val$seed;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        C27041(long est, int additionalCharacteristics, UnaryOperator f2, Object seed2) {
            super(est, additionalCharacteristics);
            r4 = f2;
            r5 = seed2;
        }

        @Override // p010j$.util.Spliterator
        public boolean tryAdvance(Consumer<? super T> consumer) {
            T t;
            Objects.requireNonNull(consumer);
            if (this.started) {
                t = r4.apply(this.prev);
            } else {
                t = (T) r5;
                this.started = true;
            }
            this.prev = t;
            consumer.accept(t);
            return true;
        }
    }

    /* renamed from: j$.util.stream.Stream$2 */
    /* loaded from: classes18.dex */
    class C27052 extends Spliterators.AbstractSpliterator<T> {
        boolean finished;
        T prev;
        boolean started;
        final /* synthetic */ Predicate val$hasNext;
        final /* synthetic */ UnaryOperator val$next;
        final /* synthetic */ Object val$seed;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        C27052(long est, int additionalCharacteristics, UnaryOperator next2, Object seed2, Predicate hasNext2) {
            super(est, additionalCharacteristics);
            r4 = next2;
            r5 = seed2;
            r6 = hasNext2;
        }

        @Override // p010j$.util.Spliterator
        public boolean tryAdvance(Consumer<? super T> consumer) {
            T t;
            Objects.requireNonNull(consumer);
            if (this.finished) {
                return false;
            }
            if (this.started) {
                t = r4.apply(this.prev);
            } else {
                t = (T) r5;
                this.started = true;
            }
            if (!r6.test(t)) {
                this.prev = null;
                this.finished = true;
                return false;
            }
            this.prev = t;
            consumer.accept(t);
            return true;
        }

        /* JADX WARN: Multi-variable type inference failed */
        @Override // j$.util.Spliterators.AbstractSpliterator, p010j$.util.Spliterator
        public void forEachRemaining(Consumer<? super T> action) {
            Objects.requireNonNull(action);
            if (this.finished) {
                return;
            }
            this.finished = true;
            Object apply = this.started ? r4.apply(this.prev) : r5;
            this.prev = null;
            while (r6.test(apply)) {
                action.accept(apply);
                apply = r4.apply(apply);
            }
        }
    }

    /* loaded from: classes18.dex */
    public interface Builder<T> extends Consumer<T> {
        @Override // java.util.function.Consumer
        void accept(T t);

        Builder<T> add(T t);

        Stream<T> build();

        /* renamed from: j$.util.stream.Stream$Builder$-CC */
        /* loaded from: classes18.dex */
        public final /* synthetic */ class CC {
            public static Builder $default$add(Builder _this, Object obj) {
                _this.accept(obj);
                return _this;
            }
        }
    }
}
