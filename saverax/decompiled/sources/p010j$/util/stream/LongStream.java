package p010j$.util.stream;

import java.util.Iterator;
import java.util.function.BiConsumer;
import java.util.function.LongBinaryOperator;
import java.util.function.LongConsumer;
import java.util.function.LongFunction;
import java.util.function.LongPredicate;
import java.util.function.LongSupplier;
import java.util.function.LongToDoubleFunction;
import java.util.function.LongToIntFunction;
import java.util.function.LongUnaryOperator;
import java.util.function.ObjLongConsumer;
import java.util.function.Supplier;
import p010j$.util.DesugarArrays;
import p010j$.util.LongSummaryStatistics;
import p010j$.util.LongSummaryStatisticsConversions;
import p010j$.util.Objects;
import p010j$.util.OptionalConversions;
import p010j$.util.OptionalDouble;
import p010j$.util.OptionalLong;
import p010j$.util.PrimitiveIterator;
import p010j$.util.Spliterator;
import p010j$.util.Spliterators;
import p010j$.util.stream.BaseStream;
import p010j$.util.stream.DoubleStream;
import p010j$.util.stream.IntStream;
import p010j$.util.stream.Stream;
import p010j$.util.stream.StreamSpliterators;
import p010j$.util.stream.Streams;
import p010j$.util.stream.WhileOps;

/* loaded from: classes18.dex */
public interface LongStream extends BaseStream<Long, LongStream> {

    /* compiled from: D8$$SyntheticClass */
    /* loaded from: classes18.dex */
    public final /* synthetic */ class VivifiedWrapper implements LongStream {
        public final /* synthetic */ java.util.stream.LongStream wrappedValue;

        private /* synthetic */ VivifiedWrapper(java.util.stream.LongStream longStream) {
            this.wrappedValue = longStream;
        }

        public static /* synthetic */ LongStream convert(java.util.stream.LongStream longStream) {
            if (longStream == null) {
                return null;
            }
            return longStream instanceof Wrapper ? LongStream.this : new VivifiedWrapper(longStream);
        }

        @Override // p010j$.util.stream.LongStream
        public /* synthetic */ boolean allMatch(LongPredicate longPredicate) {
            return this.wrappedValue.allMatch(longPredicate);
        }

        @Override // p010j$.util.stream.LongStream
        public /* synthetic */ boolean anyMatch(LongPredicate longPredicate) {
            return this.wrappedValue.anyMatch(longPredicate);
        }

        @Override // p010j$.util.stream.LongStream
        public /* synthetic */ DoubleStream asDoubleStream() {
            return DoubleStream.VivifiedWrapper.convert(this.wrappedValue.asDoubleStream());
        }

        @Override // p010j$.util.stream.LongStream
        public /* synthetic */ OptionalDouble average() {
            return OptionalConversions.convert(this.wrappedValue.average());
        }

        @Override // p010j$.util.stream.LongStream
        public /* synthetic */ Stream boxed() {
            return Stream.VivifiedWrapper.convert(this.wrappedValue.boxed());
        }

        @Override // p010j$.util.stream.BaseStream, java.lang.AutoCloseable
        public /* synthetic */ void close() {
            this.wrappedValue.close();
        }

        @Override // p010j$.util.stream.LongStream
        public /* synthetic */ Object collect(Supplier supplier, ObjLongConsumer objLongConsumer, BiConsumer biConsumer) {
            return this.wrappedValue.collect(supplier, objLongConsumer, biConsumer);
        }

        @Override // p010j$.util.stream.LongStream
        public /* synthetic */ long count() {
            return this.wrappedValue.count();
        }

        @Override // p010j$.util.stream.LongStream
        public /* synthetic */ LongStream distinct() {
            return convert(this.wrappedValue.distinct());
        }

        @Override // p010j$.util.stream.LongStream
        public /* synthetic */ LongStream dropWhile(LongPredicate longPredicate) {
            return convert(this.wrappedValue.dropWhile(longPredicate));
        }

        public /* synthetic */ boolean equals(Object obj) {
            java.util.stream.LongStream longStream = this.wrappedValue;
            if (obj instanceof VivifiedWrapper) {
                obj = ((VivifiedWrapper) obj).wrappedValue;
            }
            return longStream.equals(obj);
        }

        @Override // p010j$.util.stream.LongStream
        public /* synthetic */ LongStream filter(LongPredicate longPredicate) {
            return convert(this.wrappedValue.filter(longPredicate));
        }

        @Override // p010j$.util.stream.LongStream
        public /* synthetic */ OptionalLong findAny() {
            return OptionalConversions.convert(this.wrappedValue.findAny());
        }

        @Override // p010j$.util.stream.LongStream
        public /* synthetic */ OptionalLong findFirst() {
            return OptionalConversions.convert(this.wrappedValue.findFirst());
        }

        /* JADX WARN: Multi-variable type inference failed */
        @Override // p010j$.util.stream.LongStream
        public /* synthetic */ LongStream flatMap(LongFunction longFunction) {
            return convert(this.wrappedValue.flatMap(FlatMapApiFlips.flipFunctionReturningStream((LongFunction<?>) longFunction)));
        }

        @Override // p010j$.util.stream.LongStream
        public /* synthetic */ void forEach(LongConsumer longConsumer) {
            this.wrappedValue.forEach(longConsumer);
        }

        @Override // p010j$.util.stream.LongStream
        public /* synthetic */ void forEachOrdered(LongConsumer longConsumer) {
            this.wrappedValue.forEachOrdered(longConsumer);
        }

        public /* synthetic */ int hashCode() {
            return this.wrappedValue.hashCode();
        }

        @Override // p010j$.util.stream.BaseStream
        public /* synthetic */ boolean isParallel() {
            return this.wrappedValue.isParallel();
        }

        /* JADX WARN: Type inference failed for: r0v1, types: [java.util.PrimitiveIterator$OfLong] */
        @Override // p010j$.util.stream.LongStream, p010j$.util.stream.BaseStream
        /* renamed from: iterator */
        public /* synthetic */ Iterator<Long> iterator2() {
            return PrimitiveIterator.OfLong.VivifiedWrapper.convert(this.wrappedValue.iterator());
        }

        @Override // p010j$.util.stream.BaseStream
        /* renamed from: iterator */
        public /* synthetic */ Iterator<Long> iterator2() {
            return this.wrappedValue.iterator();
        }

        @Override // p010j$.util.stream.LongStream
        public /* synthetic */ LongStream limit(long j) {
            return convert(this.wrappedValue.limit(j));
        }

        @Override // p010j$.util.stream.LongStream
        public /* synthetic */ LongStream map(LongUnaryOperator longUnaryOperator) {
            return convert(this.wrappedValue.map(longUnaryOperator));
        }

        @Override // p010j$.util.stream.LongStream
        public /* synthetic */ DoubleStream mapToDouble(LongToDoubleFunction longToDoubleFunction) {
            return DoubleStream.VivifiedWrapper.convert(this.wrappedValue.mapToDouble(longToDoubleFunction));
        }

        @Override // p010j$.util.stream.LongStream
        public /* synthetic */ IntStream mapToInt(LongToIntFunction longToIntFunction) {
            return IntStream.VivifiedWrapper.convert(this.wrappedValue.mapToInt(longToIntFunction));
        }

        @Override // p010j$.util.stream.LongStream
        public /* synthetic */ Stream mapToObj(LongFunction longFunction) {
            return Stream.VivifiedWrapper.convert(this.wrappedValue.mapToObj(longFunction));
        }

        @Override // p010j$.util.stream.LongStream
        public /* synthetic */ OptionalLong max() {
            return OptionalConversions.convert(this.wrappedValue.max());
        }

        @Override // p010j$.util.stream.LongStream
        public /* synthetic */ OptionalLong min() {
            return OptionalConversions.convert(this.wrappedValue.min());
        }

        @Override // p010j$.util.stream.LongStream
        public /* synthetic */ boolean noneMatch(LongPredicate longPredicate) {
            return this.wrappedValue.noneMatch(longPredicate);
        }

        /* JADX WARN: Type inference failed for: r2v2, types: [j$.util.stream.BaseStream, j$.util.stream.LongStream] */
        @Override // p010j$.util.stream.BaseStream
        public /* synthetic */ LongStream onClose(Runnable runnable) {
            return BaseStream.VivifiedWrapper.convert(this.wrappedValue.onClose(runnable));
        }

        /* JADX WARN: Type inference failed for: r0v2, types: [j$.util.stream.BaseStream, j$.util.stream.LongStream] */
        @Override // p010j$.util.stream.BaseStream
        public /* synthetic */ LongStream parallel() {
            return BaseStream.VivifiedWrapper.convert(this.wrappedValue.parallel());
        }

        @Override // p010j$.util.stream.LongStream, p010j$.util.stream.BaseStream
        /* renamed from: parallel */
        public /* synthetic */ LongStream parallel2() {
            return convert(this.wrappedValue.parallel());
        }

        @Override // p010j$.util.stream.LongStream
        public /* synthetic */ LongStream peek(LongConsumer longConsumer) {
            return convert(this.wrappedValue.peek(longConsumer));
        }

        @Override // p010j$.util.stream.LongStream
        public /* synthetic */ long reduce(long j, LongBinaryOperator longBinaryOperator) {
            return this.wrappedValue.reduce(j, longBinaryOperator);
        }

        @Override // p010j$.util.stream.LongStream
        public /* synthetic */ OptionalLong reduce(LongBinaryOperator longBinaryOperator) {
            return OptionalConversions.convert(this.wrappedValue.reduce(longBinaryOperator));
        }

        /* JADX WARN: Type inference failed for: r0v2, types: [j$.util.stream.BaseStream, j$.util.stream.LongStream] */
        @Override // p010j$.util.stream.BaseStream
        public /* synthetic */ LongStream sequential() {
            return BaseStream.VivifiedWrapper.convert(this.wrappedValue.sequential());
        }

        @Override // p010j$.util.stream.LongStream, p010j$.util.stream.BaseStream
        /* renamed from: sequential */
        public /* synthetic */ LongStream sequential2() {
            return convert(this.wrappedValue.sequential());
        }

        @Override // p010j$.util.stream.LongStream
        public /* synthetic */ LongStream skip(long j) {
            return convert(this.wrappedValue.skip(j));
        }

        @Override // p010j$.util.stream.LongStream
        public /* synthetic */ LongStream sorted() {
            return convert(this.wrappedValue.sorted());
        }

        /* JADX WARN: Type inference failed for: r0v1, types: [java.util.Spliterator$OfLong] */
        @Override // p010j$.util.stream.LongStream, p010j$.util.stream.BaseStream
        /* renamed from: spliterator */
        public /* synthetic */ Spliterator<Long> spliterator2() {
            return Spliterator.OfLong.VivifiedWrapper.convert(this.wrappedValue.spliterator());
        }

        @Override // p010j$.util.stream.BaseStream
        /* renamed from: spliterator */
        public /* synthetic */ Spliterator<Long> spliterator2() {
            return Spliterator.VivifiedWrapper.convert(this.wrappedValue.spliterator());
        }

        @Override // p010j$.util.stream.LongStream
        public /* synthetic */ long sum() {
            return this.wrappedValue.sum();
        }

        @Override // p010j$.util.stream.LongStream
        public /* synthetic */ LongSummaryStatistics summaryStatistics() {
            return LongSummaryStatisticsConversions.convert(this.wrappedValue.summaryStatistics());
        }

        @Override // p010j$.util.stream.LongStream
        public /* synthetic */ LongStream takeWhile(LongPredicate longPredicate) {
            return convert(this.wrappedValue.takeWhile(longPredicate));
        }

        @Override // p010j$.util.stream.LongStream
        public /* synthetic */ long[] toArray() {
            return this.wrappedValue.toArray();
        }

        /* JADX WARN: Type inference failed for: r0v2, types: [j$.util.stream.BaseStream, j$.util.stream.LongStream] */
        @Override // p010j$.util.stream.BaseStream
        public /* synthetic */ LongStream unordered() {
            return BaseStream.VivifiedWrapper.convert(this.wrappedValue.unordered());
        }
    }

    /* compiled from: D8$$SyntheticClass */
    /* loaded from: classes18.dex */
    public final /* synthetic */ class Wrapper implements java.util.stream.LongStream {
        private /* synthetic */ Wrapper() {
        }

        public static /* synthetic */ java.util.stream.LongStream convert(LongStream longStream) {
            if (longStream == null) {
                return null;
            }
            return longStream instanceof VivifiedWrapper ? ((VivifiedWrapper) longStream).wrappedValue : new Wrapper();
        }

        @Override // java.util.stream.LongStream
        public /* synthetic */ boolean allMatch(LongPredicate longPredicate) {
            return LongStream.this.allMatch(longPredicate);
        }

        @Override // java.util.stream.LongStream
        public /* synthetic */ boolean anyMatch(LongPredicate longPredicate) {
            return LongStream.this.anyMatch(longPredicate);
        }

        @Override // java.util.stream.LongStream
        public /* synthetic */ java.util.stream.DoubleStream asDoubleStream() {
            return DoubleStream.Wrapper.convert(LongStream.this.asDoubleStream());
        }

        @Override // java.util.stream.LongStream
        public /* synthetic */ java.util.OptionalDouble average() {
            return OptionalConversions.convert(LongStream.this.average());
        }

        @Override // java.util.stream.LongStream
        public /* synthetic */ java.util.stream.Stream boxed() {
            return Stream.Wrapper.convert(LongStream.this.boxed());
        }

        @Override // java.util.stream.BaseStream, java.lang.AutoCloseable
        public /* synthetic */ void close() {
            LongStream.this.close();
        }

        @Override // java.util.stream.LongStream
        public /* synthetic */ Object collect(Supplier supplier, ObjLongConsumer objLongConsumer, BiConsumer biConsumer) {
            return LongStream.this.collect(supplier, objLongConsumer, biConsumer);
        }

        @Override // java.util.stream.LongStream
        public /* synthetic */ long count() {
            return LongStream.this.count();
        }

        @Override // java.util.stream.LongStream
        public /* synthetic */ java.util.stream.LongStream distinct() {
            return convert(LongStream.this.distinct());
        }

        public /* synthetic */ java.util.stream.LongStream dropWhile(LongPredicate longPredicate) {
            return convert(LongStream.this.dropWhile(longPredicate));
        }

        public /* synthetic */ boolean equals(Object obj) {
            LongStream longStream = LongStream.this;
            if (obj instanceof Wrapper) {
                obj = LongStream.this;
            }
            return longStream.equals(obj);
        }

        @Override // java.util.stream.LongStream
        public /* synthetic */ java.util.stream.LongStream filter(LongPredicate longPredicate) {
            return convert(LongStream.this.filter(longPredicate));
        }

        @Override // java.util.stream.LongStream
        public /* synthetic */ java.util.OptionalLong findAny() {
            return OptionalConversions.convert(LongStream.this.findAny());
        }

        @Override // java.util.stream.LongStream
        public /* synthetic */ java.util.OptionalLong findFirst() {
            return OptionalConversions.convert(LongStream.this.findFirst());
        }

        /* JADX WARN: Multi-variable type inference failed */
        @Override // java.util.stream.LongStream
        public /* synthetic */ java.util.stream.LongStream flatMap(LongFunction longFunction) {
            return convert(LongStream.this.flatMap(FlatMapApiFlips.flipFunctionReturningStream((LongFunction<?>) longFunction)));
        }

        @Override // java.util.stream.LongStream
        public /* synthetic */ void forEach(LongConsumer longConsumer) {
            LongStream.this.forEach(longConsumer);
        }

        @Override // java.util.stream.LongStream
        public /* synthetic */ void forEachOrdered(LongConsumer longConsumer) {
            LongStream.this.forEachOrdered(longConsumer);
        }

        public /* synthetic */ int hashCode() {
            return LongStream.this.hashCode();
        }

        @Override // java.util.stream.BaseStream
        public /* synthetic */ boolean isParallel() {
            return LongStream.this.isParallel();
        }

        @Override // java.util.stream.LongStream, java.util.stream.BaseStream
        public /* synthetic */ Iterator<Long> iterator() {
            return LongStream.this.iterator2();
        }

        /* JADX WARN: Type inference failed for: r0v1, types: [j$.util.PrimitiveIterator$OfLong] */
        @Override // java.util.stream.LongStream, java.util.stream.BaseStream
        /* renamed from: iterator */
        public /* synthetic */ Iterator<Long> iterator2() {
            return PrimitiveIterator.OfLong.Wrapper.convert(LongStream.this.iterator2());
        }

        @Override // java.util.stream.LongStream
        public /* synthetic */ java.util.stream.LongStream limit(long j) {
            return convert(LongStream.this.limit(j));
        }

        @Override // java.util.stream.LongStream
        public /* synthetic */ java.util.stream.LongStream map(LongUnaryOperator longUnaryOperator) {
            return convert(LongStream.this.map(longUnaryOperator));
        }

        @Override // java.util.stream.LongStream
        public /* synthetic */ java.util.stream.DoubleStream mapToDouble(LongToDoubleFunction longToDoubleFunction) {
            return DoubleStream.Wrapper.convert(LongStream.this.mapToDouble(longToDoubleFunction));
        }

        @Override // java.util.stream.LongStream
        public /* synthetic */ java.util.stream.IntStream mapToInt(LongToIntFunction longToIntFunction) {
            return IntStream.Wrapper.convert(LongStream.this.mapToInt(longToIntFunction));
        }

        @Override // java.util.stream.LongStream
        public /* synthetic */ java.util.stream.Stream mapToObj(LongFunction longFunction) {
            return Stream.Wrapper.convert(LongStream.this.mapToObj(longFunction));
        }

        @Override // java.util.stream.LongStream
        public /* synthetic */ java.util.OptionalLong max() {
            return OptionalConversions.convert(LongStream.this.max());
        }

        @Override // java.util.stream.LongStream
        public /* synthetic */ java.util.OptionalLong min() {
            return OptionalConversions.convert(LongStream.this.min());
        }

        @Override // java.util.stream.LongStream
        public /* synthetic */ boolean noneMatch(LongPredicate longPredicate) {
            return LongStream.this.noneMatch(longPredicate);
        }

        /* JADX WARN: Type inference failed for: r2v2, types: [java.util.stream.LongStream, java.util.stream.BaseStream] */
        @Override // java.util.stream.BaseStream
        public /* synthetic */ java.util.stream.LongStream onClose(Runnable runnable) {
            return BaseStream.Wrapper.convert(LongStream.this.onClose(runnable));
        }

        /* JADX WARN: Type inference failed for: r0v2, types: [java.util.stream.LongStream, java.util.stream.BaseStream] */
        @Override // java.util.stream.LongStream, java.util.stream.BaseStream
        public /* synthetic */ java.util.stream.LongStream parallel() {
            return BaseStream.Wrapper.convert(LongStream.this.parallel());
        }

        @Override // java.util.stream.LongStream, java.util.stream.BaseStream
        /* renamed from: parallel */
        public /* synthetic */ java.util.stream.LongStream parallel2() {
            return convert(LongStream.this.parallel());
        }

        @Override // java.util.stream.LongStream
        public /* synthetic */ java.util.stream.LongStream peek(LongConsumer longConsumer) {
            return convert(LongStream.this.peek(longConsumer));
        }

        @Override // java.util.stream.LongStream
        public /* synthetic */ long reduce(long j, LongBinaryOperator longBinaryOperator) {
            return LongStream.this.reduce(j, longBinaryOperator);
        }

        @Override // java.util.stream.LongStream
        public /* synthetic */ java.util.OptionalLong reduce(LongBinaryOperator longBinaryOperator) {
            return OptionalConversions.convert(LongStream.this.reduce(longBinaryOperator));
        }

        /* JADX WARN: Type inference failed for: r0v2, types: [java.util.stream.LongStream, java.util.stream.BaseStream] */
        @Override // java.util.stream.LongStream, java.util.stream.BaseStream
        public /* synthetic */ java.util.stream.LongStream sequential() {
            return BaseStream.Wrapper.convert(LongStream.this.sequential());
        }

        @Override // java.util.stream.LongStream, java.util.stream.BaseStream
        /* renamed from: sequential */
        public /* synthetic */ java.util.stream.LongStream sequential2() {
            return convert(LongStream.this.sequential());
        }

        @Override // java.util.stream.LongStream
        public /* synthetic */ java.util.stream.LongStream skip(long j) {
            return convert(LongStream.this.skip(j));
        }

        @Override // java.util.stream.LongStream
        public /* synthetic */ java.util.stream.LongStream sorted() {
            return convert(LongStream.this.sorted());
        }

        /* JADX WARN: Type inference failed for: r0v1, types: [j$.util.Spliterator$OfLong] */
        @Override // java.util.stream.LongStream, java.util.stream.BaseStream
        public /* synthetic */ java.util.Spliterator<Long> spliterator() {
            return Spliterator.OfLong.Wrapper.convert(LongStream.this.spliterator2());
        }

        @Override // java.util.stream.LongStream, java.util.stream.BaseStream
        /* renamed from: spliterator */
        public /* synthetic */ java.util.Spliterator<Long> spliterator2() {
            return Spliterator.Wrapper.convert(LongStream.this.spliterator2());
        }

        @Override // java.util.stream.LongStream
        public /* synthetic */ long sum() {
            return LongStream.this.sum();
        }

        @Override // java.util.stream.LongStream
        public /* synthetic */ java.util.LongSummaryStatistics summaryStatistics() {
            return LongSummaryStatisticsConversions.convert(LongStream.this.summaryStatistics());
        }

        public /* synthetic */ java.util.stream.LongStream takeWhile(LongPredicate longPredicate) {
            return convert(LongStream.this.takeWhile(longPredicate));
        }

        @Override // java.util.stream.LongStream
        public /* synthetic */ long[] toArray() {
            return LongStream.this.toArray();
        }

        /* JADX WARN: Type inference failed for: r0v2, types: [java.util.stream.LongStream, java.util.stream.BaseStream] */
        @Override // java.util.stream.BaseStream
        public /* synthetic */ java.util.stream.LongStream unordered() {
            return BaseStream.Wrapper.convert(LongStream.this.unordered());
        }
    }

    boolean allMatch(LongPredicate longPredicate);

    boolean anyMatch(LongPredicate longPredicate);

    DoubleStream asDoubleStream();

    OptionalDouble average();

    Stream<Long> boxed();

    <R> R collect(Supplier<R> supplier, ObjLongConsumer<R> objLongConsumer, BiConsumer<R, R> biConsumer);

    long count();

    LongStream distinct();

    LongStream dropWhile(LongPredicate longPredicate);

    LongStream filter(LongPredicate longPredicate);

    OptionalLong findAny();

    OptionalLong findFirst();

    LongStream flatMap(LongFunction<? extends LongStream> longFunction);

    void forEach(LongConsumer longConsumer);

    void forEachOrdered(LongConsumer longConsumer);

    @Override // p010j$.util.stream.BaseStream
    /* renamed from: iterator */
    Iterator<Long> iterator2();

    LongStream limit(long j);

    LongStream map(LongUnaryOperator longUnaryOperator);

    DoubleStream mapToDouble(LongToDoubleFunction longToDoubleFunction);

    IntStream mapToInt(LongToIntFunction longToIntFunction);

    <U> Stream<U> mapToObj(LongFunction<? extends U> longFunction);

    OptionalLong max();

    OptionalLong min();

    boolean noneMatch(LongPredicate longPredicate);

    @Override // p010j$.util.stream.BaseStream
    LongStream parallel();

    LongStream peek(LongConsumer longConsumer);

    long reduce(long j, LongBinaryOperator longBinaryOperator);

    OptionalLong reduce(LongBinaryOperator longBinaryOperator);

    @Override // p010j$.util.stream.BaseStream
    LongStream sequential();

    LongStream skip(long j);

    LongStream sorted();

    @Override // p010j$.util.stream.BaseStream
    /* renamed from: spliterator */
    Spliterator<Long> spliterator2();

    long sum();

    LongSummaryStatistics summaryStatistics();

    LongStream takeWhile(LongPredicate longPredicate);

    long[] toArray();

    /* renamed from: j$.util.stream.LongStream$-CC */
    /* loaded from: classes18.dex */
    public final /* synthetic */ class CC {
        /* JADX WARN: Type inference failed for: r1v0, types: [j$.util.Spliterator$OfLong] */
        public static LongStream $default$takeWhile(LongStream _this, LongPredicate predicate) {
            Objects.requireNonNull(predicate);
            return StreamSupport.longStream(new WhileOps.UnorderedWhileSpliterator.OfLong.Taking(_this.spliterator2(), true, predicate), _this.isParallel()).onClose(new LongStream$$ExternalSyntheticLambda1(_this));
        }

        /* JADX WARN: Type inference failed for: r1v0, types: [j$.util.Spliterator$OfLong] */
        public static LongStream $default$dropWhile(LongStream _this, LongPredicate predicate) {
            Objects.requireNonNull(predicate);
            return StreamSupport.longStream(new WhileOps.UnorderedWhileSpliterator.OfLong.Dropping(_this.spliterator2(), true, predicate), _this.isParallel()).onClose(new LongStream$$ExternalSyntheticLambda1(_this));
        }

        public static Builder builder() {
            return new Streams.LongStreamBuilderImpl();
        }

        public static LongStream empty() {
            return StreamSupport.longStream(Spliterators.emptyLongSpliterator(), false);
        }

        /* renamed from: of */
        public static LongStream m848of(long t) {
            return StreamSupport.longStream(new Streams.LongStreamBuilderImpl(t), false);
        }

        /* renamed from: of */
        public static LongStream m849of(long... values) {
            return DesugarArrays.stream(values);
        }

        public static LongStream iterate(long seed, LongUnaryOperator f) {
            Objects.requireNonNull(f);
            Spliterator.OfLong spliterator = new Spliterators.AbstractLongSpliterator(Long.MAX_VALUE, 1296) { // from class: j$.util.stream.LongStream.1
                long prev;
                boolean started;
                final /* synthetic */ LongUnaryOperator val$f;
                final /* synthetic */ long val$seed;

                /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
                C26681(long est, int additionalCharacteristics, LongUnaryOperator f2, long seed2) {
                    super(est, additionalCharacteristics);
                    r4 = f2;
                    r5 = seed2;
                }

                @Override // j$.util.Spliterators.AbstractLongSpliterator, j$.util.Spliterator.OfPrimitive
                public boolean tryAdvance(LongConsumer action) {
                    long t;
                    Objects.requireNonNull(action);
                    if (this.started) {
                        t = r4.applyAsLong(this.prev);
                    } else {
                        t = r5;
                        this.started = true;
                    }
                    this.prev = t;
                    action.accept(t);
                    return true;
                }
            };
            return StreamSupport.longStream(spliterator, false);
        }

        public static LongStream iterate(long seed, LongPredicate hasNext, LongUnaryOperator next) {
            Objects.requireNonNull(next);
            Objects.requireNonNull(hasNext);
            Spliterator.OfLong spliterator = new Spliterators.AbstractLongSpliterator(Long.MAX_VALUE, 1296) { // from class: j$.util.stream.LongStream.2
                boolean finished;
                long prev;
                boolean started;
                final /* synthetic */ LongPredicate val$hasNext;
                final /* synthetic */ LongUnaryOperator val$next;
                final /* synthetic */ long val$seed;

                /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
                C26692(long est, int additionalCharacteristics, LongUnaryOperator next2, long seed2, LongPredicate hasNext2) {
                    super(est, additionalCharacteristics);
                    r4 = next2;
                    r5 = seed2;
                    r7 = hasNext2;
                }

                @Override // j$.util.Spliterators.AbstractLongSpliterator, j$.util.Spliterator.OfPrimitive
                public boolean tryAdvance(LongConsumer action) {
                    long t;
                    Objects.requireNonNull(action);
                    if (this.finished) {
                        return false;
                    }
                    if (this.started) {
                        t = r4.applyAsLong(this.prev);
                    } else {
                        t = r5;
                        this.started = true;
                    }
                    if (!r7.test(t)) {
                        this.finished = true;
                        return false;
                    }
                    this.prev = t;
                    action.accept(t);
                    return true;
                }

                @Override // j$.util.Spliterators.AbstractLongSpliterator, j$.util.Spliterator.OfPrimitive
                public void forEachRemaining(LongConsumer action) {
                    Objects.requireNonNull(action);
                    if (this.finished) {
                        return;
                    }
                    this.finished = true;
                    long t = this.started ? r4.applyAsLong(this.prev) : r5;
                    while (r7.test(t)) {
                        action.accept(t);
                        t = r4.applyAsLong(t);
                    }
                }
            };
            return StreamSupport.longStream(spliterator, false);
        }

        public static LongStream generate(LongSupplier s) {
            Objects.requireNonNull(s);
            return StreamSupport.longStream(new StreamSpliterators.InfiniteSupplyingSpliterator.OfLong(Long.MAX_VALUE, s), false);
        }

        public static LongStream range(long startInclusive, long endExclusive) {
            if (startInclusive >= endExclusive) {
                return empty();
            }
            if (endExclusive - startInclusive < 0) {
                long m = LongStream$$ExternalSyntheticBackport0.m847m(endExclusive - startInclusive, 2L) + startInclusive + 1;
                return concat(range(startInclusive, m), range(m, endExclusive));
            }
            return StreamSupport.longStream(new Streams.RangeLongSpliterator(startInclusive, endExclusive, false), false);
        }

        public static LongStream rangeClosed(long startInclusive, long endInclusive) {
            if (startInclusive > endInclusive) {
                return empty();
            }
            if ((endInclusive - startInclusive) + 1 <= 0) {
                long m = LongStream$$ExternalSyntheticBackport0.m847m(endInclusive - startInclusive, 2L) + startInclusive + 1;
                return concat(range(startInclusive, m), rangeClosed(m, endInclusive));
            }
            return StreamSupport.longStream(new Streams.RangeLongSpliterator(startInclusive, endInclusive, true), false);
        }

        /* JADX WARN: Type inference failed for: r1v0, types: [j$.util.Spliterator$OfLong] */
        /* JADX WARN: Type inference failed for: r2v0, types: [j$.util.Spliterator$OfLong] */
        public static LongStream concat(LongStream a, LongStream b) {
            Objects.requireNonNull(a);
            Objects.requireNonNull(b);
            Spliterator.OfLong split = new Streams.ConcatSpliterator.OfLong(a.spliterator2(), b.spliterator2());
            LongStream stream = StreamSupport.longStream(split, a.isParallel() || b.isParallel());
            return stream.onClose(Streams.composedClose(a, b));
        }
    }

    /* renamed from: j$.util.stream.LongStream$1 */
    /* loaded from: classes18.dex */
    class C26681 extends Spliterators.AbstractLongSpliterator {
        long prev;
        boolean started;
        final /* synthetic */ LongUnaryOperator val$f;
        final /* synthetic */ long val$seed;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        C26681(long est, int additionalCharacteristics, LongUnaryOperator f2, long seed2) {
            super(est, additionalCharacteristics);
            r4 = f2;
            r5 = seed2;
        }

        @Override // j$.util.Spliterators.AbstractLongSpliterator, j$.util.Spliterator.OfPrimitive
        public boolean tryAdvance(LongConsumer action) {
            long t;
            Objects.requireNonNull(action);
            if (this.started) {
                t = r4.applyAsLong(this.prev);
            } else {
                t = r5;
                this.started = true;
            }
            this.prev = t;
            action.accept(t);
            return true;
        }
    }

    /* renamed from: j$.util.stream.LongStream$2 */
    /* loaded from: classes18.dex */
    class C26692 extends Spliterators.AbstractLongSpliterator {
        boolean finished;
        long prev;
        boolean started;
        final /* synthetic */ LongPredicate val$hasNext;
        final /* synthetic */ LongUnaryOperator val$next;
        final /* synthetic */ long val$seed;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        C26692(long est, int additionalCharacteristics, LongUnaryOperator next2, long seed2, LongPredicate hasNext2) {
            super(est, additionalCharacteristics);
            r4 = next2;
            r5 = seed2;
            r7 = hasNext2;
        }

        @Override // j$.util.Spliterators.AbstractLongSpliterator, j$.util.Spliterator.OfPrimitive
        public boolean tryAdvance(LongConsumer action) {
            long t;
            Objects.requireNonNull(action);
            if (this.finished) {
                return false;
            }
            if (this.started) {
                t = r4.applyAsLong(this.prev);
            } else {
                t = r5;
                this.started = true;
            }
            if (!r7.test(t)) {
                this.finished = true;
                return false;
            }
            this.prev = t;
            action.accept(t);
            return true;
        }

        @Override // j$.util.Spliterators.AbstractLongSpliterator, j$.util.Spliterator.OfPrimitive
        public void forEachRemaining(LongConsumer action) {
            Objects.requireNonNull(action);
            if (this.finished) {
                return;
            }
            this.finished = true;
            long t = this.started ? r4.applyAsLong(this.prev) : r5;
            while (r7.test(t)) {
                action.accept(t);
                t = r4.applyAsLong(t);
            }
        }
    }

    /* loaded from: classes18.dex */
    public interface Builder extends LongConsumer {
        @Override // java.util.function.LongConsumer
        void accept(long j);

        Builder add(long j);

        LongStream build();

        /* renamed from: j$.util.stream.LongStream$Builder$-CC */
        /* loaded from: classes18.dex */
        public final /* synthetic */ class CC {
            public static Builder $default$add(Builder _this, long t) {
                _this.accept(t);
                return _this;
            }
        }
    }
}
