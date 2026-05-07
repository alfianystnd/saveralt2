package p010j$.util.stream;

import java.util.Comparator;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import java.util.function.LongConsumer;
import java.util.function.LongSupplier;
import java.util.function.Supplier;
import p010j$.util.Objects;
import p010j$.util.Spliterator;
import p010j$.util.concurrent.ConcurrentHashMap;
import p010j$.util.function.Consumer$CC;
import p010j$.util.function.DoubleConsumer$CC;
import p010j$.util.function.IntConsumer$CC;
import p010j$.util.function.LongConsumer$CC;
import p010j$.util.stream.Sink;
import p010j$.util.stream.SpinedBuffer;
import p010j$.util.stream.StreamSpliterators;

/* loaded from: classes18.dex */
class StreamSpliterators {
    StreamSpliterators() {
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes18.dex */
    public static abstract class AbstractWrappingSpliterator<P_IN, P_OUT, T_BUFFER extends AbstractSpinedBuffer> implements Spliterator<P_OUT> {
        T_BUFFER buffer;
        Sink<P_IN> bufferSink;
        boolean finished;
        final boolean isParallel;
        long nextToConsume;

        /* renamed from: ph */
        final PipelineHelper<P_OUT> f829ph;
        BooleanSupplier pusher;
        Spliterator<P_IN> spliterator;
        private Supplier<Spliterator<P_IN>> spliteratorSupplier;

        @Override // p010j$.util.Spliterator
        public /* synthetic */ void forEachRemaining(Consumer consumer) {
            Spliterator.CC.$default$forEachRemaining(this, consumer);
        }

        @Override // p010j$.util.Spliterator
        public /* synthetic */ boolean hasCharacteristics(int i) {
            return Spliterator.CC.$default$hasCharacteristics(this, i);
        }

        abstract void initPartialTraversalState();

        abstract AbstractWrappingSpliterator<P_IN, P_OUT, ?> wrap(Spliterator<P_IN> spliterator);

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.PipelineHelper != java.util.stream.PipelineHelper<P_OUT> */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$AbstractWrappingSpliterator != java.util.stream.StreamSpliterators$AbstractWrappingSpliterator<P_IN, P_OUT, T_BUFFER extends j$.util.stream.AbstractSpinedBuffer> */
        AbstractWrappingSpliterator(PipelineHelper<P_OUT> pipelineHelper, Supplier<Spliterator<P_IN>> supplier, boolean parallel) {
            this.f829ph = pipelineHelper;
            this.spliteratorSupplier = supplier;
            this.spliterator = null;
            this.isParallel = parallel;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.Spliterator != java.util.Spliterator<P_IN> */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.PipelineHelper != java.util.stream.PipelineHelper<P_OUT> */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$AbstractWrappingSpliterator != java.util.stream.StreamSpliterators$AbstractWrappingSpliterator<P_IN, P_OUT, T_BUFFER extends j$.util.stream.AbstractSpinedBuffer> */
        AbstractWrappingSpliterator(PipelineHelper<P_OUT> pipelineHelper, Spliterator<P_IN> spliterator, boolean parallel) {
            this.f829ph = pipelineHelper;
            this.spliteratorSupplier = null;
            this.spliterator = spliterator;
            this.isParallel = parallel;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$AbstractWrappingSpliterator != java.util.stream.StreamSpliterators$AbstractWrappingSpliterator<P_IN, P_OUT, T_BUFFER extends j$.util.stream.AbstractSpinedBuffer> */
        final void init() {
            if (this.spliterator == null) {
                this.spliterator = this.spliteratorSupplier.get();
                this.spliteratorSupplier = null;
            }
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$AbstractWrappingSpliterator != java.util.stream.StreamSpliterators$AbstractWrappingSpliterator<P_IN, P_OUT, T_BUFFER extends j$.util.stream.AbstractSpinedBuffer> */
        final boolean doAdvance() {
            if (this.buffer == null) {
                if (this.finished) {
                    return false;
                }
                init();
                initPartialTraversalState();
                this.nextToConsume = 0L;
                this.bufferSink.begin(this.spliterator.getExactSizeIfKnown());
                return fillBuffer();
            }
            this.nextToConsume++;
            boolean hasNext = this.nextToConsume < this.buffer.count();
            if (!hasNext) {
                this.nextToConsume = 0L;
                this.buffer.clear();
                return fillBuffer();
            }
            return hasNext;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.Spliterator != java.util.Spliterator<P_IN> */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$AbstractWrappingSpliterator != java.util.stream.StreamSpliterators$AbstractWrappingSpliterator<P_IN, P_OUT, T_BUFFER extends j$.util.stream.AbstractSpinedBuffer> */
        @Override // p010j$.util.Spliterator
        public Spliterator<P_OUT> trySplit() {
            if (!this.isParallel || this.buffer != null || this.finished) {
                return null;
            }
            init();
            Spliterator<P_IN> trySplit = this.spliterator.trySplit();
            if (trySplit == null) {
                return null;
            }
            return wrap(trySplit);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$AbstractWrappingSpliterator != java.util.stream.StreamSpliterators$AbstractWrappingSpliterator<P_IN, P_OUT, T_BUFFER extends j$.util.stream.AbstractSpinedBuffer> */
        private boolean fillBuffer() {
            while (this.buffer.count() == 0) {
                if (this.bufferSink.cancellationRequested() || !this.pusher.getAsBoolean()) {
                    if (this.finished) {
                        return false;
                    }
                    this.bufferSink.end();
                    this.finished = true;
                }
            }
            return true;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$AbstractWrappingSpliterator != java.util.stream.StreamSpliterators$AbstractWrappingSpliterator<P_IN, P_OUT, T_BUFFER extends j$.util.stream.AbstractSpinedBuffer> */
        @Override // p010j$.util.Spliterator
        public final long estimateSize() {
            init();
            return this.spliterator.estimateSize();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$AbstractWrappingSpliterator != java.util.stream.StreamSpliterators$AbstractWrappingSpliterator<P_IN, P_OUT, T_BUFFER extends j$.util.stream.AbstractSpinedBuffer> */
        @Override // p010j$.util.Spliterator
        public final long getExactSizeIfKnown() {
            init();
            if (StreamOpFlag.SIZED.isKnown(this.f829ph.getStreamAndOpFlags())) {
                return this.spliterator.getExactSizeIfKnown();
            }
            return -1L;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$AbstractWrappingSpliterator != java.util.stream.StreamSpliterators$AbstractWrappingSpliterator<P_IN, P_OUT, T_BUFFER extends j$.util.stream.AbstractSpinedBuffer> */
        @Override // p010j$.util.Spliterator
        public final int characteristics() {
            init();
            int c = StreamOpFlag.toCharacteristics(StreamOpFlag.toStreamFlags(this.f829ph.getStreamAndOpFlags()));
            if ((c & 64) != 0) {
                return (c & (-16449)) | (this.spliterator.characteristics() & 16448);
            }
            return c;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$AbstractWrappingSpliterator != java.util.stream.StreamSpliterators$AbstractWrappingSpliterator<P_IN, P_OUT, T_BUFFER extends j$.util.stream.AbstractSpinedBuffer> */
        @Override // p010j$.util.Spliterator
        public Comparator<? super P_OUT> getComparator() {
            if (!hasCharacteristics(4)) {
                throw new IllegalStateException();
            }
            return null;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$AbstractWrappingSpliterator != java.util.stream.StreamSpliterators$AbstractWrappingSpliterator<P_IN, P_OUT, T_BUFFER extends j$.util.stream.AbstractSpinedBuffer> */
        public final String toString() {
            return String.format("%s[%s]", getClass().getName(), this.spliterator);
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes18.dex */
    public static final class WrappingSpliterator<P_IN, P_OUT> extends AbstractWrappingSpliterator<P_IN, P_OUT, SpinedBuffer<P_OUT>> {
        /* JADX INFO: Access modifiers changed from: package-private */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.PipelineHelper != java.util.stream.PipelineHelper<P_OUT> */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$WrappingSpliterator != java.util.stream.StreamSpliterators$WrappingSpliterator<P_IN, P_OUT> */
        public WrappingSpliterator(PipelineHelper<P_OUT> pipelineHelper, Supplier<Spliterator<P_IN>> supplier, boolean parallel) {
            super(pipelineHelper, supplier, parallel);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.Spliterator != java.util.Spliterator<P_IN> */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.PipelineHelper != java.util.stream.PipelineHelper<P_OUT> */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$WrappingSpliterator != java.util.stream.StreamSpliterators$WrappingSpliterator<P_IN, P_OUT> */
        WrappingSpliterator(PipelineHelper<P_OUT> pipelineHelper, Spliterator<P_IN> spliterator, boolean parallel) {
            super(pipelineHelper, spliterator, parallel);
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* JADX WARN: Generic types in debug info not equals: j$.util.Spliterator != java.util.Spliterator<P_IN> */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$WrappingSpliterator != java.util.stream.StreamSpliterators$WrappingSpliterator<P_IN, P_OUT> */
        @Override // j$.util.stream.StreamSpliterators.AbstractWrappingSpliterator
        public WrappingSpliterator<P_IN, P_OUT> wrap(Spliterator<P_IN> spliterator) {
            return new WrappingSpliterator<>(this.f829ph, spliterator, this.isParallel);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.SpinedBuffer != java.util.stream.SpinedBuffer<P_OUT> */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$WrappingSpliterator != java.util.stream.StreamSpliterators$WrappingSpliterator<P_IN, P_OUT> */
        @Override // j$.util.stream.StreamSpliterators.AbstractWrappingSpliterator
        void initPartialTraversalState() {
            final SpinedBuffer spinedBuffer = new SpinedBuffer();
            this.buffer = spinedBuffer;
            PipelineHelper<P_OUT> pipelineHelper = this.f829ph;
            Objects.requireNonNull(spinedBuffer);
            this.bufferSink = pipelineHelper.wrapSink(new Sink() { // from class: j$.util.stream.StreamSpliterators$WrappingSpliterator$$ExternalSyntheticLambda0
                @Override // p010j$.util.stream.Sink, java.util.function.DoubleConsumer
                public /* synthetic */ void accept(double d) {
                    Sink.CC.$default$accept(this, d);
                }

                @Override // p010j$.util.stream.Sink
                public /* synthetic */ void accept(int i) {
                    Sink.CC.$default$accept((Sink) this, i);
                }

                @Override // p010j$.util.stream.Sink
                public /* synthetic */ void accept(long j) {
                    Sink.CC.$default$accept((Sink) this, j);
                }

                @Override // java.util.function.Consumer
                public final void accept(Object obj) {
                    SpinedBuffer.this.accept(obj);
                }

                @Override // java.util.function.Consumer
                public /* synthetic */ Consumer andThen(Consumer consumer) {
                    return Consumer$CC.$default$andThen(this, consumer);
                }

                @Override // p010j$.util.stream.Sink
                public /* synthetic */ void begin(long j) {
                    Sink.CC.$default$begin(this, j);
                }

                @Override // p010j$.util.stream.Sink
                public /* synthetic */ boolean cancellationRequested() {
                    return Sink.CC.$default$cancellationRequested(this);
                }

                @Override // p010j$.util.stream.Sink
                public /* synthetic */ void end() {
                    Sink.CC.$default$end(this);
                }
            });
            this.pusher = new BooleanSupplier() { // from class: j$.util.stream.StreamSpliterators$WrappingSpliterator$$ExternalSyntheticLambda1
                @Override // java.util.function.BooleanSupplier
                public final boolean getAsBoolean() {
                    return StreamSpliterators.WrappingSpliterator.this.m856xf58cc34f();
                }
            };
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$WrappingSpliterator != java.util.stream.StreamSpliterators$WrappingSpliterator<P_IN, P_OUT> */
        /* renamed from: lambda$initPartialTraversalState$0$java-util-stream-StreamSpliterators$WrappingSpliterator */
        public /* synthetic */ boolean m856xf58cc34f() {
            return this.spliterator.tryAdvance(this.bufferSink);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$WrappingSpliterator != java.util.stream.StreamSpliterators$WrappingSpliterator<P_IN, P_OUT> */
        @Override // p010j$.util.Spliterator
        public boolean tryAdvance(Consumer<? super P_OUT> consumer) {
            Objects.requireNonNull(consumer);
            boolean doAdvance = doAdvance();
            if (doAdvance) {
                consumer.accept((Object) ((SpinedBuffer) this.buffer).get(this.nextToConsume));
            }
            return doAdvance;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$WrappingSpliterator != java.util.stream.StreamSpliterators$WrappingSpliterator<P_IN, P_OUT> */
        @Override // j$.util.stream.StreamSpliterators.AbstractWrappingSpliterator, p010j$.util.Spliterator
        public void forEachRemaining(final Consumer<? super P_OUT> consumer) {
            if (this.buffer == 0 && !this.finished) {
                Objects.requireNonNull(consumer);
                init();
                PipelineHelper<P_OUT> pipelineHelper = this.f829ph;
                Objects.requireNonNull(consumer);
                pipelineHelper.wrapAndCopyInto(new Sink() { // from class: j$.util.stream.StreamSpliterators$WrappingSpliterator$$ExternalSyntheticLambda2
                    @Override // p010j$.util.stream.Sink, java.util.function.DoubleConsumer
                    public /* synthetic */ void accept(double d) {
                        Sink.CC.$default$accept(this, d);
                    }

                    @Override // p010j$.util.stream.Sink
                    public /* synthetic */ void accept(int i) {
                        Sink.CC.$default$accept((Sink) this, i);
                    }

                    @Override // p010j$.util.stream.Sink
                    public /* synthetic */ void accept(long j) {
                        Sink.CC.$default$accept((Sink) this, j);
                    }

                    @Override // java.util.function.Consumer
                    public final void accept(Object obj) {
                        Consumer.this.accept(obj);
                    }

                    @Override // java.util.function.Consumer
                    public /* synthetic */ Consumer andThen(Consumer consumer2) {
                        return Consumer$CC.$default$andThen(this, consumer2);
                    }

                    @Override // p010j$.util.stream.Sink
                    public /* synthetic */ void begin(long j) {
                        Sink.CC.$default$begin(this, j);
                    }

                    @Override // p010j$.util.stream.Sink
                    public /* synthetic */ boolean cancellationRequested() {
                        return Sink.CC.$default$cancellationRequested(this);
                    }

                    @Override // p010j$.util.stream.Sink
                    public /* synthetic */ void end() {
                        Sink.CC.$default$end(this);
                    }
                }, this.spliterator);
                this.finished = true;
                return;
            }
            do {
            } while (tryAdvance(consumer));
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes18.dex */
    public static final class IntWrappingSpliterator<P_IN> extends AbstractWrappingSpliterator<P_IN, Integer, SpinedBuffer.OfInt> implements Spliterator.OfInt {
        @Override // j$.util.stream.StreamSpliterators.AbstractWrappingSpliterator, p010j$.util.Spliterator
        public /* synthetic */ void forEachRemaining(Consumer consumer) {
            Spliterator.OfInt.CC.$default$forEachRemaining((Spliterator.OfInt) this, consumer);
        }

        @Override // p010j$.util.Spliterator
        public /* synthetic */ boolean tryAdvance(Consumer consumer) {
            return Spliterator.OfInt.CC.$default$tryAdvance((Spliterator.OfInt) this, consumer);
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.PipelineHelper != java.util.stream.PipelineHelper<java.lang.Integer> */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$IntWrappingSpliterator != java.util.stream.StreamSpliterators$IntWrappingSpliterator<P_IN> */
        public IntWrappingSpliterator(PipelineHelper<Integer> pipelineHelper, Supplier<Spliterator<P_IN>> supplier, boolean parallel) {
            super(pipelineHelper, supplier, parallel);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.Spliterator != java.util.Spliterator<P_IN> */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.PipelineHelper != java.util.stream.PipelineHelper<java.lang.Integer> */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$IntWrappingSpliterator != java.util.stream.StreamSpliterators$IntWrappingSpliterator<P_IN> */
        IntWrappingSpliterator(PipelineHelper<Integer> pipelineHelper, Spliterator<P_IN> spliterator, boolean parallel) {
            super(pipelineHelper, spliterator, parallel);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.Spliterator != java.util.Spliterator<P_IN> */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$IntWrappingSpliterator != java.util.stream.StreamSpliterators$IntWrappingSpliterator<P_IN> */
        @Override // j$.util.stream.StreamSpliterators.AbstractWrappingSpliterator
        AbstractWrappingSpliterator<P_IN, Integer, ?> wrap(Spliterator<P_IN> spliterator) {
            return new IntWrappingSpliterator((PipelineHelper<Integer>) this.f829ph, (Spliterator) spliterator, this.isParallel);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$IntWrappingSpliterator != java.util.stream.StreamSpliterators$IntWrappingSpliterator<P_IN> */
        @Override // j$.util.stream.StreamSpliterators.AbstractWrappingSpliterator
        void initPartialTraversalState() {
            final SpinedBuffer.OfInt b = new SpinedBuffer.OfInt();
            this.buffer = b;
            PipelineHelper<P_OUT> pipelineHelper = this.f829ph;
            Objects.requireNonNull(b);
            this.bufferSink = pipelineHelper.wrapSink(new Sink.OfInt() { // from class: j$.util.stream.StreamSpliterators$IntWrappingSpliterator$$ExternalSyntheticLambda1
                @Override // p010j$.util.stream.Sink, java.util.function.DoubleConsumer
                public /* synthetic */ void accept(double d) {
                    Sink.CC.$default$accept(this, d);
                }

                @Override // j$.util.stream.Sink.OfInt, p010j$.util.stream.Sink
                public final void accept(int i) {
                    SpinedBuffer.OfInt.this.accept(i);
                }

                @Override // p010j$.util.stream.Sink
                public /* synthetic */ void accept(long j) {
                    Sink.CC.$default$accept((Sink) this, j);
                }

                @Override // j$.util.stream.Sink.OfInt
                public /* synthetic */ void accept(Integer num) {
                    Sink.OfInt.CC.$default$accept((Sink.OfInt) this, num);
                }

                @Override // java.util.function.Consumer
                public /* bridge */ /* synthetic */ void accept(Object obj) {
                    Sink.OfInt.CC.$default$accept(this, obj);
                }

                @Override // java.util.function.Consumer
                public /* synthetic */ Consumer andThen(Consumer consumer) {
                    return Consumer$CC.$default$andThen(this, consumer);
                }

                @Override // java.util.function.IntConsumer
                public /* synthetic */ IntConsumer andThen(IntConsumer intConsumer) {
                    return IntConsumer$CC.$default$andThen(this, intConsumer);
                }

                @Override // p010j$.util.stream.Sink
                public /* synthetic */ void begin(long j) {
                    Sink.CC.$default$begin(this, j);
                }

                @Override // p010j$.util.stream.Sink
                public /* synthetic */ boolean cancellationRequested() {
                    return Sink.CC.$default$cancellationRequested(this);
                }

                @Override // p010j$.util.stream.Sink
                public /* synthetic */ void end() {
                    Sink.CC.$default$end(this);
                }
            });
            this.pusher = new BooleanSupplier() { // from class: j$.util.stream.StreamSpliterators$IntWrappingSpliterator$$ExternalSyntheticLambda2
                @Override // java.util.function.BooleanSupplier
                public final boolean getAsBoolean() {
                    return StreamSpliterators.IntWrappingSpliterator.this.m854x68714704();
                }
            };
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$IntWrappingSpliterator != java.util.stream.StreamSpliterators$IntWrappingSpliterator<P_IN> */
        /* renamed from: lambda$initPartialTraversalState$0$java-util-stream-StreamSpliterators$IntWrappingSpliterator */
        public /* synthetic */ boolean m854x68714704() {
            return this.spliterator.tryAdvance(this.bufferSink);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$IntWrappingSpliterator != java.util.stream.StreamSpliterators$IntWrappingSpliterator<P_IN> */
        @Override // j$.util.stream.StreamSpliterators.AbstractWrappingSpliterator, p010j$.util.Spliterator
        public Spliterator.OfInt trySplit() {
            return (Spliterator.OfInt) super.trySplit();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$IntWrappingSpliterator != java.util.stream.StreamSpliterators$IntWrappingSpliterator<P_IN> */
        @Override // j$.util.Spliterator.OfPrimitive
        public boolean tryAdvance(IntConsumer consumer) {
            Objects.requireNonNull(consumer);
            boolean hasNext = doAdvance();
            if (hasNext) {
                consumer.accept(((SpinedBuffer.OfInt) this.buffer).get(this.nextToConsume));
            }
            return hasNext;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$IntWrappingSpliterator != java.util.stream.StreamSpliterators$IntWrappingSpliterator<P_IN> */
        @Override // j$.util.Spliterator.OfPrimitive
        public void forEachRemaining(final IntConsumer consumer) {
            if (this.buffer == 0 && !this.finished) {
                Objects.requireNonNull(consumer);
                init();
                PipelineHelper<P_OUT> pipelineHelper = this.f829ph;
                Objects.requireNonNull(consumer);
                pipelineHelper.wrapAndCopyInto(new Sink.OfInt() { // from class: j$.util.stream.StreamSpliterators$IntWrappingSpliterator$$ExternalSyntheticLambda0
                    @Override // p010j$.util.stream.Sink, java.util.function.DoubleConsumer
                    public /* synthetic */ void accept(double d) {
                        Sink.CC.$default$accept(this, d);
                    }

                    @Override // j$.util.stream.Sink.OfInt, p010j$.util.stream.Sink
                    public final void accept(int i) {
                        IntConsumer.this.accept(i);
                    }

                    @Override // p010j$.util.stream.Sink
                    public /* synthetic */ void accept(long j) {
                        Sink.CC.$default$accept((Sink) this, j);
                    }

                    @Override // j$.util.stream.Sink.OfInt
                    public /* synthetic */ void accept(Integer num) {
                        Sink.OfInt.CC.$default$accept((Sink.OfInt) this, num);
                    }

                    @Override // java.util.function.Consumer
                    public /* bridge */ /* synthetic */ void accept(Object obj) {
                        Sink.OfInt.CC.$default$accept(this, obj);
                    }

                    @Override // java.util.function.Consumer
                    public /* synthetic */ Consumer andThen(Consumer consumer2) {
                        return Consumer$CC.$default$andThen(this, consumer2);
                    }

                    @Override // java.util.function.IntConsumer
                    public /* synthetic */ IntConsumer andThen(IntConsumer intConsumer) {
                        return IntConsumer$CC.$default$andThen(this, intConsumer);
                    }

                    @Override // p010j$.util.stream.Sink
                    public /* synthetic */ void begin(long j) {
                        Sink.CC.$default$begin(this, j);
                    }

                    @Override // p010j$.util.stream.Sink
                    public /* synthetic */ boolean cancellationRequested() {
                        return Sink.CC.$default$cancellationRequested(this);
                    }

                    @Override // p010j$.util.stream.Sink
                    public /* synthetic */ void end() {
                        Sink.CC.$default$end(this);
                    }
                }, this.spliterator);
                this.finished = true;
                return;
            }
            do {
            } while (tryAdvance(consumer));
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes18.dex */
    public static final class LongWrappingSpliterator<P_IN> extends AbstractWrappingSpliterator<P_IN, Long, SpinedBuffer.OfLong> implements Spliterator.OfLong {
        @Override // j$.util.stream.StreamSpliterators.AbstractWrappingSpliterator, p010j$.util.Spliterator
        public /* synthetic */ void forEachRemaining(Consumer consumer) {
            Spliterator.OfLong.CC.$default$forEachRemaining((Spliterator.OfLong) this, consumer);
        }

        @Override // p010j$.util.Spliterator
        public /* synthetic */ boolean tryAdvance(Consumer consumer) {
            return Spliterator.OfLong.CC.$default$tryAdvance((Spliterator.OfLong) this, consumer);
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.PipelineHelper != java.util.stream.PipelineHelper<java.lang.Long> */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$LongWrappingSpliterator != java.util.stream.StreamSpliterators$LongWrappingSpliterator<P_IN> */
        public LongWrappingSpliterator(PipelineHelper<Long> pipelineHelper, Supplier<Spliterator<P_IN>> supplier, boolean parallel) {
            super(pipelineHelper, supplier, parallel);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.Spliterator != java.util.Spliterator<P_IN> */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.PipelineHelper != java.util.stream.PipelineHelper<java.lang.Long> */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$LongWrappingSpliterator != java.util.stream.StreamSpliterators$LongWrappingSpliterator<P_IN> */
        LongWrappingSpliterator(PipelineHelper<Long> pipelineHelper, Spliterator<P_IN> spliterator, boolean parallel) {
            super(pipelineHelper, spliterator, parallel);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.Spliterator != java.util.Spliterator<P_IN> */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$LongWrappingSpliterator != java.util.stream.StreamSpliterators$LongWrappingSpliterator<P_IN> */
        @Override // j$.util.stream.StreamSpliterators.AbstractWrappingSpliterator
        AbstractWrappingSpliterator<P_IN, Long, ?> wrap(Spliterator<P_IN> spliterator) {
            return new LongWrappingSpliterator((PipelineHelper<Long>) this.f829ph, (Spliterator) spliterator, this.isParallel);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$LongWrappingSpliterator != java.util.stream.StreamSpliterators$LongWrappingSpliterator<P_IN> */
        @Override // j$.util.stream.StreamSpliterators.AbstractWrappingSpliterator
        void initPartialTraversalState() {
            final SpinedBuffer.OfLong b = new SpinedBuffer.OfLong();
            this.buffer = b;
            PipelineHelper<P_OUT> pipelineHelper = this.f829ph;
            Objects.requireNonNull(b);
            this.bufferSink = pipelineHelper.wrapSink(new Sink.OfLong() { // from class: j$.util.stream.StreamSpliterators$LongWrappingSpliterator$$ExternalSyntheticLambda1
                @Override // p010j$.util.stream.Sink, java.util.function.DoubleConsumer
                public /* synthetic */ void accept(double d) {
                    Sink.CC.$default$accept(this, d);
                }

                @Override // p010j$.util.stream.Sink
                public /* synthetic */ void accept(int i) {
                    Sink.CC.$default$accept((Sink) this, i);
                }

                @Override // j$.util.stream.Sink.OfLong, p010j$.util.stream.Sink
                public final void accept(long j) {
                    SpinedBuffer.OfLong.this.accept(j);
                }

                @Override // j$.util.stream.Sink.OfLong
                public /* synthetic */ void accept(Long l) {
                    Sink.OfLong.CC.$default$accept((Sink.OfLong) this, l);
                }

                @Override // java.util.function.Consumer
                public /* bridge */ /* synthetic */ void accept(Object obj) {
                    Sink.OfLong.CC.$default$accept(this, obj);
                }

                @Override // java.util.function.Consumer
                public /* synthetic */ Consumer andThen(Consumer consumer) {
                    return Consumer$CC.$default$andThen(this, consumer);
                }

                @Override // java.util.function.LongConsumer
                public /* synthetic */ LongConsumer andThen(LongConsumer longConsumer) {
                    return LongConsumer$CC.$default$andThen(this, longConsumer);
                }

                @Override // p010j$.util.stream.Sink
                public /* synthetic */ void begin(long j) {
                    Sink.CC.$default$begin(this, j);
                }

                @Override // p010j$.util.stream.Sink
                public /* synthetic */ boolean cancellationRequested() {
                    return Sink.CC.$default$cancellationRequested(this);
                }

                @Override // p010j$.util.stream.Sink
                public /* synthetic */ void end() {
                    Sink.CC.$default$end(this);
                }
            });
            this.pusher = new BooleanSupplier() { // from class: j$.util.stream.StreamSpliterators$LongWrappingSpliterator$$ExternalSyntheticLambda2
                @Override // java.util.function.BooleanSupplier
                public final boolean getAsBoolean() {
                    return StreamSpliterators.LongWrappingSpliterator.this.m855x44d1e433();
                }
            };
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$LongWrappingSpliterator != java.util.stream.StreamSpliterators$LongWrappingSpliterator<P_IN> */
        /* renamed from: lambda$initPartialTraversalState$0$java-util-stream-StreamSpliterators$LongWrappingSpliterator */
        public /* synthetic */ boolean m855x44d1e433() {
            return this.spliterator.tryAdvance(this.bufferSink);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$LongWrappingSpliterator != java.util.stream.StreamSpliterators$LongWrappingSpliterator<P_IN> */
        @Override // j$.util.stream.StreamSpliterators.AbstractWrappingSpliterator, p010j$.util.Spliterator
        public Spliterator.OfLong trySplit() {
            return (Spliterator.OfLong) super.trySplit();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$LongWrappingSpliterator != java.util.stream.StreamSpliterators$LongWrappingSpliterator<P_IN> */
        @Override // j$.util.Spliterator.OfPrimitive
        public boolean tryAdvance(LongConsumer consumer) {
            Objects.requireNonNull(consumer);
            boolean hasNext = doAdvance();
            if (hasNext) {
                consumer.accept(((SpinedBuffer.OfLong) this.buffer).get(this.nextToConsume));
            }
            return hasNext;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$LongWrappingSpliterator != java.util.stream.StreamSpliterators$LongWrappingSpliterator<P_IN> */
        @Override // j$.util.Spliterator.OfPrimitive
        public void forEachRemaining(final LongConsumer consumer) {
            if (this.buffer == 0 && !this.finished) {
                Objects.requireNonNull(consumer);
                init();
                PipelineHelper<P_OUT> pipelineHelper = this.f829ph;
                Objects.requireNonNull(consumer);
                pipelineHelper.wrapAndCopyInto(new Sink.OfLong() { // from class: j$.util.stream.StreamSpliterators$LongWrappingSpliterator$$ExternalSyntheticLambda0
                    @Override // p010j$.util.stream.Sink, java.util.function.DoubleConsumer
                    public /* synthetic */ void accept(double d) {
                        Sink.CC.$default$accept(this, d);
                    }

                    @Override // p010j$.util.stream.Sink
                    public /* synthetic */ void accept(int i) {
                        Sink.CC.$default$accept((Sink) this, i);
                    }

                    @Override // j$.util.stream.Sink.OfLong, p010j$.util.stream.Sink
                    public final void accept(long j) {
                        LongConsumer.this.accept(j);
                    }

                    @Override // j$.util.stream.Sink.OfLong
                    public /* synthetic */ void accept(Long l) {
                        Sink.OfLong.CC.$default$accept((Sink.OfLong) this, l);
                    }

                    @Override // java.util.function.Consumer
                    public /* bridge */ /* synthetic */ void accept(Object obj) {
                        Sink.OfLong.CC.$default$accept(this, obj);
                    }

                    @Override // java.util.function.Consumer
                    public /* synthetic */ Consumer andThen(Consumer consumer2) {
                        return Consumer$CC.$default$andThen(this, consumer2);
                    }

                    @Override // java.util.function.LongConsumer
                    public /* synthetic */ LongConsumer andThen(LongConsumer longConsumer) {
                        return LongConsumer$CC.$default$andThen(this, longConsumer);
                    }

                    @Override // p010j$.util.stream.Sink
                    public /* synthetic */ void begin(long j) {
                        Sink.CC.$default$begin(this, j);
                    }

                    @Override // p010j$.util.stream.Sink
                    public /* synthetic */ boolean cancellationRequested() {
                        return Sink.CC.$default$cancellationRequested(this);
                    }

                    @Override // p010j$.util.stream.Sink
                    public /* synthetic */ void end() {
                        Sink.CC.$default$end(this);
                    }
                }, this.spliterator);
                this.finished = true;
                return;
            }
            do {
            } while (tryAdvance(consumer));
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes18.dex */
    public static final class DoubleWrappingSpliterator<P_IN> extends AbstractWrappingSpliterator<P_IN, Double, SpinedBuffer.OfDouble> implements Spliterator.OfDouble {
        @Override // j$.util.stream.StreamSpliterators.AbstractWrappingSpliterator, p010j$.util.Spliterator
        public /* synthetic */ void forEachRemaining(Consumer consumer) {
            Spliterator.OfDouble.CC.$default$forEachRemaining((Spliterator.OfDouble) this, consumer);
        }

        @Override // p010j$.util.Spliterator
        public /* synthetic */ boolean tryAdvance(Consumer consumer) {
            return Spliterator.OfDouble.CC.$default$tryAdvance((Spliterator.OfDouble) this, consumer);
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.PipelineHelper != java.util.stream.PipelineHelper<java.lang.Double> */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$DoubleWrappingSpliterator != java.util.stream.StreamSpliterators$DoubleWrappingSpliterator<P_IN> */
        public DoubleWrappingSpliterator(PipelineHelper<Double> pipelineHelper, Supplier<Spliterator<P_IN>> supplier, boolean parallel) {
            super(pipelineHelper, supplier, parallel);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.Spliterator != java.util.Spliterator<P_IN> */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.PipelineHelper != java.util.stream.PipelineHelper<java.lang.Double> */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$DoubleWrappingSpliterator != java.util.stream.StreamSpliterators$DoubleWrappingSpliterator<P_IN> */
        DoubleWrappingSpliterator(PipelineHelper<Double> pipelineHelper, Spliterator<P_IN> spliterator, boolean parallel) {
            super(pipelineHelper, spliterator, parallel);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.Spliterator != java.util.Spliterator<P_IN> */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$DoubleWrappingSpliterator != java.util.stream.StreamSpliterators$DoubleWrappingSpliterator<P_IN> */
        @Override // j$.util.stream.StreamSpliterators.AbstractWrappingSpliterator
        AbstractWrappingSpliterator<P_IN, Double, ?> wrap(Spliterator<P_IN> spliterator) {
            return new DoubleWrappingSpliterator((PipelineHelper<Double>) this.f829ph, (Spliterator) spliterator, this.isParallel);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$DoubleWrappingSpliterator != java.util.stream.StreamSpliterators$DoubleWrappingSpliterator<P_IN> */
        @Override // j$.util.stream.StreamSpliterators.AbstractWrappingSpliterator
        void initPartialTraversalState() {
            final SpinedBuffer.OfDouble b = new SpinedBuffer.OfDouble();
            this.buffer = b;
            PipelineHelper<P_OUT> pipelineHelper = this.f829ph;
            Objects.requireNonNull(b);
            this.bufferSink = pipelineHelper.wrapSink(new Sink.OfDouble() { // from class: j$.util.stream.StreamSpliterators$DoubleWrappingSpliterator$$ExternalSyntheticLambda1
                @Override // j$.util.stream.Sink.OfDouble, p010j$.util.stream.Sink, java.util.function.DoubleConsumer
                public final void accept(double d) {
                    SpinedBuffer.OfDouble.this.accept(d);
                }

                @Override // p010j$.util.stream.Sink
                public /* synthetic */ void accept(int i) {
                    Sink.CC.$default$accept((Sink) this, i);
                }

                @Override // p010j$.util.stream.Sink
                public /* synthetic */ void accept(long j) {
                    Sink.CC.$default$accept((Sink) this, j);
                }

                @Override // j$.util.stream.Sink.OfDouble
                public /* synthetic */ void accept(Double d) {
                    Sink.OfDouble.CC.$default$accept((Sink.OfDouble) this, d);
                }

                @Override // java.util.function.Consumer
                public /* bridge */ /* synthetic */ void accept(Object obj) {
                    Sink.OfDouble.CC.$default$accept(this, obj);
                }

                @Override // java.util.function.Consumer
                public /* synthetic */ Consumer andThen(Consumer consumer) {
                    return Consumer$CC.$default$andThen(this, consumer);
                }

                @Override // java.util.function.DoubleConsumer
                public /* synthetic */ DoubleConsumer andThen(DoubleConsumer doubleConsumer) {
                    return DoubleConsumer$CC.$default$andThen(this, doubleConsumer);
                }

                @Override // p010j$.util.stream.Sink
                public /* synthetic */ void begin(long j) {
                    Sink.CC.$default$begin(this, j);
                }

                @Override // p010j$.util.stream.Sink
                public /* synthetic */ boolean cancellationRequested() {
                    return Sink.CC.$default$cancellationRequested(this);
                }

                @Override // p010j$.util.stream.Sink
                public /* synthetic */ void end() {
                    Sink.CC.$default$end(this);
                }
            });
            this.pusher = new BooleanSupplier() { // from class: j$.util.stream.StreamSpliterators$DoubleWrappingSpliterator$$ExternalSyntheticLambda2
                @Override // java.util.function.BooleanSupplier
                public final boolean getAsBoolean() {
                    return StreamSpliterators.DoubleWrappingSpliterator.this.m853xbf8f913e();
                }
            };
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$DoubleWrappingSpliterator != java.util.stream.StreamSpliterators$DoubleWrappingSpliterator<P_IN> */
        /* renamed from: lambda$initPartialTraversalState$0$java-util-stream-StreamSpliterators$DoubleWrappingSpliterator */
        public /* synthetic */ boolean m853xbf8f913e() {
            return this.spliterator.tryAdvance(this.bufferSink);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$DoubleWrappingSpliterator != java.util.stream.StreamSpliterators$DoubleWrappingSpliterator<P_IN> */
        @Override // j$.util.stream.StreamSpliterators.AbstractWrappingSpliterator, p010j$.util.Spliterator
        public Spliterator.OfDouble trySplit() {
            return (Spliterator.OfDouble) super.trySplit();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$DoubleWrappingSpliterator != java.util.stream.StreamSpliterators$DoubleWrappingSpliterator<P_IN> */
        @Override // j$.util.Spliterator.OfPrimitive
        public boolean tryAdvance(DoubleConsumer consumer) {
            Objects.requireNonNull(consumer);
            boolean hasNext = doAdvance();
            if (hasNext) {
                consumer.accept(((SpinedBuffer.OfDouble) this.buffer).get(this.nextToConsume));
            }
            return hasNext;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$DoubleWrappingSpliterator != java.util.stream.StreamSpliterators$DoubleWrappingSpliterator<P_IN> */
        @Override // j$.util.Spliterator.OfPrimitive
        public void forEachRemaining(final DoubleConsumer consumer) {
            if (this.buffer == 0 && !this.finished) {
                Objects.requireNonNull(consumer);
                init();
                PipelineHelper<P_OUT> pipelineHelper = this.f829ph;
                Objects.requireNonNull(consumer);
                pipelineHelper.wrapAndCopyInto(new Sink.OfDouble() { // from class: j$.util.stream.StreamSpliterators$DoubleWrappingSpliterator$$ExternalSyntheticLambda0
                    @Override // j$.util.stream.Sink.OfDouble, p010j$.util.stream.Sink, java.util.function.DoubleConsumer
                    public final void accept(double d) {
                        DoubleConsumer.this.accept(d);
                    }

                    @Override // p010j$.util.stream.Sink
                    public /* synthetic */ void accept(int i) {
                        Sink.CC.$default$accept((Sink) this, i);
                    }

                    @Override // p010j$.util.stream.Sink
                    public /* synthetic */ void accept(long j) {
                        Sink.CC.$default$accept((Sink) this, j);
                    }

                    @Override // j$.util.stream.Sink.OfDouble
                    public /* synthetic */ void accept(Double d) {
                        Sink.OfDouble.CC.$default$accept((Sink.OfDouble) this, d);
                    }

                    @Override // java.util.function.Consumer
                    public /* bridge */ /* synthetic */ void accept(Object obj) {
                        Sink.OfDouble.CC.$default$accept(this, obj);
                    }

                    @Override // java.util.function.Consumer
                    public /* synthetic */ Consumer andThen(Consumer consumer2) {
                        return Consumer$CC.$default$andThen(this, consumer2);
                    }

                    @Override // java.util.function.DoubleConsumer
                    public /* synthetic */ DoubleConsumer andThen(DoubleConsumer doubleConsumer) {
                        return DoubleConsumer$CC.$default$andThen(this, doubleConsumer);
                    }

                    @Override // p010j$.util.stream.Sink
                    public /* synthetic */ void begin(long j) {
                        Sink.CC.$default$begin(this, j);
                    }

                    @Override // p010j$.util.stream.Sink
                    public /* synthetic */ boolean cancellationRequested() {
                        return Sink.CC.$default$cancellationRequested(this);
                    }

                    @Override // p010j$.util.stream.Sink
                    public /* synthetic */ void end() {
                        Sink.CC.$default$end(this);
                    }
                }, this.spliterator);
                this.finished = true;
                return;
            }
            do {
            } while (tryAdvance(consumer));
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes18.dex */
    public static class DelegatingSpliterator<T, T_SPLITR extends Spliterator<T>> implements Spliterator<T> {

        /* renamed from: s */
        private T_SPLITR f830s;
        private final Supplier<? extends T_SPLITR> supplier;

        @Override // p010j$.util.Spliterator
        public /* synthetic */ boolean hasCharacteristics(int i) {
            return Spliterator.CC.$default$hasCharacteristics(this, i);
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$DelegatingSpliterator != java.util.stream.StreamSpliterators$DelegatingSpliterator<T, T_SPLITR extends j$.util.Spliterator<T>> */
        public DelegatingSpliterator(Supplier<? extends T_SPLITR> supplier) {
            this.supplier = supplier;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$DelegatingSpliterator != java.util.stream.StreamSpliterators$DelegatingSpliterator<T, T_SPLITR extends j$.util.Spliterator<T>> */
        T_SPLITR get() {
            if (this.f830s == null) {
                this.f830s = this.supplier.get();
            }
            return this.f830s;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$DelegatingSpliterator != java.util.stream.StreamSpliterators$DelegatingSpliterator<T, T_SPLITR extends j$.util.Spliterator<T>> */
        @Override // p010j$.util.Spliterator
        public T_SPLITR trySplit() {
            return (T_SPLITR) get().trySplit();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$DelegatingSpliterator != java.util.stream.StreamSpliterators$DelegatingSpliterator<T, T_SPLITR extends j$.util.Spliterator<T>> */
        @Override // p010j$.util.Spliterator
        public boolean tryAdvance(Consumer<? super T> consumer) {
            return get().tryAdvance(consumer);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$DelegatingSpliterator != java.util.stream.StreamSpliterators$DelegatingSpliterator<T, T_SPLITR extends j$.util.Spliterator<T>> */
        @Override // p010j$.util.Spliterator
        public void forEachRemaining(Consumer<? super T> consumer) {
            get().forEachRemaining(consumer);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$DelegatingSpliterator != java.util.stream.StreamSpliterators$DelegatingSpliterator<T, T_SPLITR extends j$.util.Spliterator<T>> */
        @Override // p010j$.util.Spliterator
        public long estimateSize() {
            return get().estimateSize();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$DelegatingSpliterator != java.util.stream.StreamSpliterators$DelegatingSpliterator<T, T_SPLITR extends j$.util.Spliterator<T>> */
        @Override // p010j$.util.Spliterator
        public int characteristics() {
            return get().characteristics();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$DelegatingSpliterator != java.util.stream.StreamSpliterators$DelegatingSpliterator<T, T_SPLITR extends j$.util.Spliterator<T>> */
        @Override // p010j$.util.Spliterator
        public Comparator<? super T> getComparator() {
            return get().getComparator();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$DelegatingSpliterator != java.util.stream.StreamSpliterators$DelegatingSpliterator<T, T_SPLITR extends j$.util.Spliterator<T>> */
        @Override // p010j$.util.Spliterator
        public long getExactSizeIfKnown() {
            return get().getExactSizeIfKnown();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$DelegatingSpliterator != java.util.stream.StreamSpliterators$DelegatingSpliterator<T, T_SPLITR extends j$.util.Spliterator<T>> */
        public String toString() {
            return getClass().getName() + "[" + get() + "]";
        }

        /* loaded from: classes18.dex */
        static class OfPrimitive<T, T_CONS, T_SPLITR extends Spliterator.OfPrimitive<T, T_CONS, T_SPLITR>> extends DelegatingSpliterator<T, T_SPLITR> implements Spliterator.OfPrimitive<T, T_CONS, T_SPLITR> {
            /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$DelegatingSpliterator$OfPrimitive != java.util.stream.StreamSpliterators$DelegatingSpliterator$OfPrimitive<T, T_CONS, T_SPLITR extends j$.util.Spliterator$OfPrimitive<T, T_CONS, T_SPLITR>> */
            @Override // j$.util.stream.StreamSpliterators.DelegatingSpliterator, p010j$.util.Spliterator
            public /* bridge */ /* synthetic */ Spliterator.OfPrimitive trySplit() {
                return (Spliterator.OfPrimitive) super.trySplit();
            }

            /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$DelegatingSpliterator$OfPrimitive != java.util.stream.StreamSpliterators$DelegatingSpliterator$OfPrimitive<T, T_CONS, T_SPLITR extends j$.util.Spliterator$OfPrimitive<T, T_CONS, T_SPLITR>> */
            OfPrimitive(Supplier<? extends T_SPLITR> supplier) {
                super(supplier);
            }

            /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$DelegatingSpliterator$OfPrimitive != java.util.stream.StreamSpliterators$DelegatingSpliterator$OfPrimitive<T, T_CONS, T_SPLITR extends j$.util.Spliterator$OfPrimitive<T, T_CONS, T_SPLITR>> */
            @Override // j$.util.Spliterator.OfPrimitive
            public boolean tryAdvance(T_CONS consumer) {
                return ((Spliterator.OfPrimitive) get()).tryAdvance((Spliterator.OfPrimitive) consumer);
            }

            /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$DelegatingSpliterator$OfPrimitive != java.util.stream.StreamSpliterators$DelegatingSpliterator$OfPrimitive<T, T_CONS, T_SPLITR extends j$.util.Spliterator$OfPrimitive<T, T_CONS, T_SPLITR>> */
            @Override // j$.util.Spliterator.OfPrimitive
            public void forEachRemaining(T_CONS consumer) {
                ((Spliterator.OfPrimitive) get()).forEachRemaining((Spliterator.OfPrimitive) consumer);
            }
        }

        /* loaded from: classes18.dex */
        static final class OfInt extends OfPrimitive<Integer, IntConsumer, Spliterator.OfInt> implements Spliterator.OfInt {
            @Override // j$.util.Spliterator.OfInt
            public /* bridge */ /* synthetic */ void forEachRemaining(IntConsumer intConsumer) {
                super.forEachRemaining((OfInt) intConsumer);
            }

            @Override // j$.util.Spliterator.OfInt
            public /* bridge */ /* synthetic */ boolean tryAdvance(IntConsumer intConsumer) {
                return super.tryAdvance((OfInt) intConsumer);
            }

            @Override // j$.util.stream.StreamSpliterators.DelegatingSpliterator.OfPrimitive, j$.util.stream.StreamSpliterators.DelegatingSpliterator, p010j$.util.Spliterator
            public /* bridge */ /* synthetic */ Spliterator.OfInt trySplit() {
                return (Spliterator.OfInt) super.trySplit();
            }

            /* JADX INFO: Access modifiers changed from: package-private */
            public OfInt(Supplier<Spliterator.OfInt> supplier) {
                super(supplier);
            }
        }

        /* loaded from: classes18.dex */
        static final class OfLong extends OfPrimitive<Long, LongConsumer, Spliterator.OfLong> implements Spliterator.OfLong {
            @Override // j$.util.Spliterator.OfLong
            public /* bridge */ /* synthetic */ void forEachRemaining(LongConsumer longConsumer) {
                super.forEachRemaining((OfLong) longConsumer);
            }

            @Override // j$.util.Spliterator.OfLong
            public /* bridge */ /* synthetic */ boolean tryAdvance(LongConsumer longConsumer) {
                return super.tryAdvance((OfLong) longConsumer);
            }

            @Override // j$.util.stream.StreamSpliterators.DelegatingSpliterator.OfPrimitive, j$.util.stream.StreamSpliterators.DelegatingSpliterator, p010j$.util.Spliterator
            public /* bridge */ /* synthetic */ Spliterator.OfLong trySplit() {
                return (Spliterator.OfLong) super.trySplit();
            }

            /* JADX INFO: Access modifiers changed from: package-private */
            public OfLong(Supplier<Spliterator.OfLong> supplier) {
                super(supplier);
            }
        }

        /* loaded from: classes18.dex */
        static final class OfDouble extends OfPrimitive<Double, DoubleConsumer, Spliterator.OfDouble> implements Spliterator.OfDouble {
            @Override // j$.util.Spliterator.OfDouble
            public /* bridge */ /* synthetic */ void forEachRemaining(DoubleConsumer doubleConsumer) {
                super.forEachRemaining((OfDouble) doubleConsumer);
            }

            @Override // j$.util.Spliterator.OfDouble
            public /* bridge */ /* synthetic */ boolean tryAdvance(DoubleConsumer doubleConsumer) {
                return super.tryAdvance((OfDouble) doubleConsumer);
            }

            @Override // j$.util.stream.StreamSpliterators.DelegatingSpliterator.OfPrimitive, j$.util.stream.StreamSpliterators.DelegatingSpliterator, p010j$.util.Spliterator
            public /* bridge */ /* synthetic */ Spliterator.OfDouble trySplit() {
                return (Spliterator.OfDouble) super.trySplit();
            }

            /* JADX INFO: Access modifiers changed from: package-private */
            public OfDouble(Supplier<Spliterator.OfDouble> supplier) {
                super(supplier);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes18.dex */
    public static abstract class SliceSpliterator<T, T_SPLITR extends Spliterator<T>> {
        static final /* synthetic */ boolean $assertionsDisabled = false;
        long fence;
        long index;

        /* renamed from: s */
        T_SPLITR f836s;
        final long sliceFence;
        final long sliceOrigin;

        protected abstract T_SPLITR makeSpliterator(T_SPLITR t_splitr, long j, long j2, long j3, long j4);

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$SliceSpliterator != java.util.stream.StreamSpliterators$SliceSpliterator<T, T_SPLITR extends j$.util.Spliterator<T>> */
        SliceSpliterator(T_SPLITR s, long sliceOrigin, long sliceFence, long origin, long fence) {
            this.f836s = s;
            this.sliceOrigin = sliceOrigin;
            this.sliceFence = sliceFence;
            this.index = origin;
            this.fence = fence;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$SliceSpliterator != java.util.stream.StreamSpliterators$SliceSpliterator<T, T_SPLITR extends j$.util.Spliterator<T>> */
        public T_SPLITR trySplit() {
            if (this.sliceOrigin >= this.fence || this.index >= this.fence) {
                return null;
            }
            while (true) {
                T_SPLITR t_splitr = (T_SPLITR) this.f836s.trySplit();
                if (t_splitr == null) {
                    return null;
                }
                long estimateSize = this.index + t_splitr.estimateSize();
                long min = Math.min(estimateSize, this.sliceFence);
                if (this.sliceOrigin >= min) {
                    this.index = min;
                } else {
                    if (min < this.sliceFence) {
                        if (this.index >= this.sliceOrigin && estimateSize <= this.sliceFence) {
                            this.index = min;
                            return t_splitr;
                        }
                        long j = this.sliceOrigin;
                        long j2 = this.sliceFence;
                        long j3 = this.index;
                        this.index = min;
                        return makeSpliterator(t_splitr, j, j2, j3, min);
                    }
                    this.f836s = t_splitr;
                    this.fence = min;
                }
            }
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$SliceSpliterator != java.util.stream.StreamSpliterators$SliceSpliterator<T, T_SPLITR extends j$.util.Spliterator<T>> */
        public long estimateSize() {
            if (this.sliceOrigin < this.fence) {
                return this.fence - Math.max(this.sliceOrigin, this.index);
            }
            return 0L;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$SliceSpliterator != java.util.stream.StreamSpliterators$SliceSpliterator<T, T_SPLITR extends j$.util.Spliterator<T>> */
        public int characteristics() {
            return this.f836s.characteristics();
        }

        /* loaded from: classes18.dex */
        static final class OfRef<T> extends SliceSpliterator<T, Spliterator<T>> implements Spliterator<T> {
            @Override // p010j$.util.Spliterator
            public /* synthetic */ Comparator getComparator() {
                return Spliterator.CC.$default$getComparator(this);
            }

            @Override // p010j$.util.Spliterator
            public /* synthetic */ long getExactSizeIfKnown() {
                return Spliterator.CC.$default$getExactSizeIfKnown(this);
            }

            @Override // p010j$.util.Spliterator
            public /* synthetic */ boolean hasCharacteristics(int i) {
                return Spliterator.CC.$default$hasCharacteristics(this, i);
            }

            /* JADX INFO: Access modifiers changed from: package-private */
            /* JADX WARN: Generic types in debug info not equals: j$.util.Spliterator != java.util.Spliterator<T> */
            /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$SliceSpliterator$OfRef != java.util.stream.StreamSpliterators$SliceSpliterator$OfRef<T> */
            public OfRef(Spliterator<T> spliterator, long sliceOrigin, long sliceFence) {
                this(spliterator, sliceOrigin, sliceFence, 0L, Math.min(spliterator.estimateSize(), sliceFence));
            }

            /* JADX WARN: Generic types in debug info not equals: j$.util.Spliterator != java.util.Spliterator<T> */
            /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$SliceSpliterator$OfRef != java.util.stream.StreamSpliterators$SliceSpliterator$OfRef<T> */
            private OfRef(Spliterator<T> spliterator, long sliceOrigin, long sliceFence, long origin, long fence) {
                super(spliterator, sliceOrigin, sliceFence, origin, fence);
            }

            /* JADX WARN: Generic types in debug info not equals: j$.util.Spliterator != java.util.Spliterator<T> */
            /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$SliceSpliterator$OfRef != java.util.stream.StreamSpliterators$SliceSpliterator$OfRef<T> */
            @Override // j$.util.stream.StreamSpliterators.SliceSpliterator
            protected Spliterator<T> makeSpliterator(Spliterator<T> spliterator, long sliceOrigin, long sliceFence, long origin, long fence) {
                return new OfRef(spliterator, sliceOrigin, sliceFence, origin, fence);
            }

            /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$SliceSpliterator$OfRef != java.util.stream.StreamSpliterators$SliceSpliterator$OfRef<T> */
            @Override // p010j$.util.Spliterator
            public boolean tryAdvance(Consumer<? super T> action) {
                Objects.requireNonNull(action);
                if (this.sliceOrigin >= this.fence) {
                    return false;
                }
                while (this.sliceOrigin > this.index) {
                    this.f836s.tryAdvance(new Consumer() { // from class: j$.util.stream.StreamSpliterators$SliceSpliterator$OfRef$$ExternalSyntheticLambda0
                        @Override // java.util.function.Consumer
                        public final void accept(Object obj) {
                            StreamSpliterators.SliceSpliterator.OfRef.lambda$tryAdvance$0(obj);
                        }

                        @Override // java.util.function.Consumer
                        public /* synthetic */ Consumer andThen(Consumer consumer) {
                            return Consumer$CC.$default$andThen(this, consumer);
                        }
                    });
                    this.index++;
                }
                if (this.index >= this.fence) {
                    return false;
                }
                this.index++;
                return this.f836s.tryAdvance(action);
            }

            /* JADX INFO: Access modifiers changed from: package-private */
            public static /* synthetic */ void lambda$tryAdvance$0(Object e) {
            }

            /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$SliceSpliterator$OfRef != java.util.stream.StreamSpliterators$SliceSpliterator$OfRef<T> */
            @Override // p010j$.util.Spliterator
            public void forEachRemaining(Consumer<? super T> action) {
                Objects.requireNonNull(action);
                if (this.sliceOrigin < this.fence && this.index < this.fence) {
                    if (this.index >= this.sliceOrigin && this.index + this.f836s.estimateSize() <= this.sliceFence) {
                        this.f836s.forEachRemaining(action);
                        this.index = this.fence;
                        return;
                    }
                    while (this.sliceOrigin > this.index) {
                        this.f836s.tryAdvance(new Consumer() { // from class: j$.util.stream.StreamSpliterators$SliceSpliterator$OfRef$$ExternalSyntheticLambda1
                            @Override // java.util.function.Consumer
                            public final void accept(Object obj) {
                                StreamSpliterators.SliceSpliterator.OfRef.lambda$forEachRemaining$1(obj);
                            }

                            @Override // java.util.function.Consumer
                            public /* synthetic */ Consumer andThen(Consumer consumer) {
                                return Consumer$CC.$default$andThen(this, consumer);
                            }
                        });
                        this.index++;
                    }
                    while (this.index < this.fence) {
                        this.f836s.tryAdvance(action);
                        this.index++;
                    }
                }
            }

            /* JADX INFO: Access modifiers changed from: package-private */
            public static /* synthetic */ void lambda$forEachRemaining$1(Object e) {
            }
        }

        /* loaded from: classes18.dex */
        static abstract class OfPrimitive<T, T_SPLITR extends Spliterator.OfPrimitive<T, T_CONS, T_SPLITR>, T_CONS> extends SliceSpliterator<T, T_SPLITR> implements Spliterator.OfPrimitive<T, T_CONS, T_SPLITR> {
            protected abstract T_CONS emptyConsumer();

            public /* synthetic */ void forEachRemaining(Consumer consumer) {
                Spliterator.CC.$default$forEachRemaining(this, consumer);
            }

            @Override // p010j$.util.Spliterator
            public /* synthetic */ Comparator getComparator() {
                return Spliterator.CC.$default$getComparator(this);
            }

            @Override // p010j$.util.Spliterator
            public /* synthetic */ long getExactSizeIfKnown() {
                return Spliterator.CC.$default$getExactSizeIfKnown(this);
            }

            @Override // p010j$.util.Spliterator
            public /* synthetic */ boolean hasCharacteristics(int i) {
                return Spliterator.CC.$default$hasCharacteristics(this, i);
            }

            /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$SliceSpliterator$OfPrimitive != java.util.stream.StreamSpliterators$SliceSpliterator$OfPrimitive<T, T_SPLITR extends j$.util.Spliterator$OfPrimitive<T, T_CONS, T_SPLITR>, T_CONS> */
            @Override // j$.util.stream.StreamSpliterators.SliceSpliterator, j$.util.Spliterator.OfPrimitive, p010j$.util.Spliterator
            public /* bridge */ /* synthetic */ Spliterator.OfPrimitive trySplit() {
                return (Spliterator.OfPrimitive) super.trySplit();
            }

            /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$SliceSpliterator$OfPrimitive != java.util.stream.StreamSpliterators$SliceSpliterator$OfPrimitive<T, T_SPLITR extends j$.util.Spliterator$OfPrimitive<T, T_CONS, T_SPLITR>, T_CONS> */
            OfPrimitive(T_SPLITR s, long sliceOrigin, long sliceFence) {
                this(s, sliceOrigin, sliceFence, 0L, Math.min(s.estimateSize(), sliceFence));
            }

            /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$SliceSpliterator$OfPrimitive != java.util.stream.StreamSpliterators$SliceSpliterator$OfPrimitive<T, T_SPLITR extends j$.util.Spliterator$OfPrimitive<T, T_CONS, T_SPLITR>, T_CONS> */
            private OfPrimitive(T_SPLITR s, long sliceOrigin, long sliceFence, long origin, long fence) {
                super(s, sliceOrigin, sliceFence, origin, fence);
            }

            /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$SliceSpliterator$OfPrimitive != java.util.stream.StreamSpliterators$SliceSpliterator$OfPrimitive<T, T_SPLITR extends j$.util.Spliterator$OfPrimitive<T, T_CONS, T_SPLITR>, T_CONS> */
            @Override // j$.util.Spliterator.OfPrimitive
            public boolean tryAdvance(T_CONS action) {
                Objects.requireNonNull(action);
                if (this.sliceOrigin >= this.fence) {
                    return false;
                }
                while (this.sliceOrigin > this.index) {
                    ((Spliterator.OfPrimitive) this.f836s).tryAdvance((Spliterator.OfPrimitive) emptyConsumer());
                    this.index++;
                }
                if (this.index >= this.fence) {
                    return false;
                }
                this.index++;
                return ((Spliterator.OfPrimitive) this.f836s).tryAdvance((Spliterator.OfPrimitive) action);
            }

            /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$SliceSpliterator$OfPrimitive != java.util.stream.StreamSpliterators$SliceSpliterator$OfPrimitive<T, T_SPLITR extends j$.util.Spliterator$OfPrimitive<T, T_CONS, T_SPLITR>, T_CONS> */
            @Override // j$.util.Spliterator.OfPrimitive
            public void forEachRemaining(T_CONS action) {
                Objects.requireNonNull(action);
                if (this.sliceOrigin < this.fence && this.index < this.fence) {
                    if (this.index >= this.sliceOrigin && this.index + ((Spliterator.OfPrimitive) this.f836s).estimateSize() <= this.sliceFence) {
                        ((Spliterator.OfPrimitive) this.f836s).forEachRemaining((Spliterator.OfPrimitive) action);
                        this.index = this.fence;
                        return;
                    }
                    while (this.sliceOrigin > this.index) {
                        ((Spliterator.OfPrimitive) this.f836s).tryAdvance((Spliterator.OfPrimitive) emptyConsumer());
                        this.index++;
                    }
                    while (this.index < this.fence) {
                        ((Spliterator.OfPrimitive) this.f836s).tryAdvance((Spliterator.OfPrimitive) action);
                        this.index++;
                    }
                }
            }
        }

        /* loaded from: classes18.dex */
        static final class OfInt extends OfPrimitive<Integer, Spliterator.OfInt, IntConsumer> implements Spliterator.OfInt {
            @Override // j$.util.stream.StreamSpliterators.SliceSpliterator.OfPrimitive, p010j$.util.Spliterator
            public /* synthetic */ void forEachRemaining(Consumer consumer) {
                Spliterator.OfInt.CC.$default$forEachRemaining((Spliterator.OfInt) this, consumer);
            }

            @Override // p010j$.util.Spliterator
            public /* synthetic */ boolean tryAdvance(Consumer consumer) {
                return Spliterator.OfInt.CC.$default$tryAdvance((Spliterator.OfInt) this, consumer);
            }

            @Override // j$.util.Spliterator.OfInt
            public /* bridge */ /* synthetic */ void forEachRemaining(IntConsumer intConsumer) {
                super.forEachRemaining((OfInt) intConsumer);
            }

            @Override // j$.util.Spliterator.OfInt
            public /* bridge */ /* synthetic */ boolean tryAdvance(IntConsumer intConsumer) {
                return super.tryAdvance((OfInt) intConsumer);
            }

            @Override // j$.util.stream.StreamSpliterators.SliceSpliterator.OfPrimitive, j$.util.stream.StreamSpliterators.SliceSpliterator, j$.util.Spliterator.OfPrimitive, p010j$.util.Spliterator
            public /* bridge */ /* synthetic */ Spliterator.OfInt trySplit() {
                return (Spliterator.OfInt) super.trySplit();
            }

            /* JADX INFO: Access modifiers changed from: package-private */
            public OfInt(Spliterator.OfInt s, long sliceOrigin, long sliceFence) {
                super(s, sliceOrigin, sliceFence);
            }

            OfInt(Spliterator.OfInt s, long sliceOrigin, long sliceFence, long origin, long fence) {
                super(s, sliceOrigin, sliceFence, origin, fence);
            }

            /* JADX INFO: Access modifiers changed from: protected */
            @Override // j$.util.stream.StreamSpliterators.SliceSpliterator
            public Spliterator.OfInt makeSpliterator(Spliterator.OfInt s, long sliceOrigin, long sliceFence, long origin, long fence) {
                return new OfInt(s, sliceOrigin, sliceFence, origin, fence);
            }

            /* JADX INFO: Access modifiers changed from: package-private */
            public static /* synthetic */ void lambda$emptyConsumer$0(int e) {
            }

            /* JADX INFO: Access modifiers changed from: protected */
            @Override // j$.util.stream.StreamSpliterators.SliceSpliterator.OfPrimitive
            public IntConsumer emptyConsumer() {
                return new IntConsumer() { // from class: j$.util.stream.StreamSpliterators$SliceSpliterator$OfInt$$ExternalSyntheticLambda0
                    @Override // java.util.function.IntConsumer
                    public final void accept(int i) {
                        StreamSpliterators.SliceSpliterator.OfInt.lambda$emptyConsumer$0(i);
                    }

                    @Override // java.util.function.IntConsumer
                    public /* synthetic */ IntConsumer andThen(IntConsumer intConsumer) {
                        return IntConsumer$CC.$default$andThen(this, intConsumer);
                    }
                };
            }
        }

        /* loaded from: classes18.dex */
        static final class OfLong extends OfPrimitive<Long, Spliterator.OfLong, LongConsumer> implements Spliterator.OfLong {
            @Override // j$.util.stream.StreamSpliterators.SliceSpliterator.OfPrimitive, p010j$.util.Spliterator
            public /* synthetic */ void forEachRemaining(Consumer consumer) {
                Spliterator.OfLong.CC.$default$forEachRemaining((Spliterator.OfLong) this, consumer);
            }

            @Override // p010j$.util.Spliterator
            public /* synthetic */ boolean tryAdvance(Consumer consumer) {
                return Spliterator.OfLong.CC.$default$tryAdvance((Spliterator.OfLong) this, consumer);
            }

            @Override // j$.util.Spliterator.OfLong
            public /* bridge */ /* synthetic */ void forEachRemaining(LongConsumer longConsumer) {
                super.forEachRemaining((OfLong) longConsumer);
            }

            @Override // j$.util.Spliterator.OfLong
            public /* bridge */ /* synthetic */ boolean tryAdvance(LongConsumer longConsumer) {
                return super.tryAdvance((OfLong) longConsumer);
            }

            @Override // j$.util.stream.StreamSpliterators.SliceSpliterator.OfPrimitive, j$.util.stream.StreamSpliterators.SliceSpliterator, j$.util.Spliterator.OfPrimitive, p010j$.util.Spliterator
            public /* bridge */ /* synthetic */ Spliterator.OfLong trySplit() {
                return (Spliterator.OfLong) super.trySplit();
            }

            /* JADX INFO: Access modifiers changed from: package-private */
            public OfLong(Spliterator.OfLong s, long sliceOrigin, long sliceFence) {
                super(s, sliceOrigin, sliceFence);
            }

            OfLong(Spliterator.OfLong s, long sliceOrigin, long sliceFence, long origin, long fence) {
                super(s, sliceOrigin, sliceFence, origin, fence);
            }

            /* JADX INFO: Access modifiers changed from: protected */
            @Override // j$.util.stream.StreamSpliterators.SliceSpliterator
            public Spliterator.OfLong makeSpliterator(Spliterator.OfLong s, long sliceOrigin, long sliceFence, long origin, long fence) {
                return new OfLong(s, sliceOrigin, sliceFence, origin, fence);
            }

            /* JADX INFO: Access modifiers changed from: package-private */
            public static /* synthetic */ void lambda$emptyConsumer$0(long e) {
            }

            /* JADX INFO: Access modifiers changed from: protected */
            @Override // j$.util.stream.StreamSpliterators.SliceSpliterator.OfPrimitive
            public LongConsumer emptyConsumer() {
                return new LongConsumer() { // from class: j$.util.stream.StreamSpliterators$SliceSpliterator$OfLong$$ExternalSyntheticLambda0
                    @Override // java.util.function.LongConsumer
                    public final void accept(long j) {
                        StreamSpliterators.SliceSpliterator.OfLong.lambda$emptyConsumer$0(j);
                    }

                    @Override // java.util.function.LongConsumer
                    public /* synthetic */ LongConsumer andThen(LongConsumer longConsumer) {
                        return LongConsumer$CC.$default$andThen(this, longConsumer);
                    }
                };
            }
        }

        /* loaded from: classes18.dex */
        static final class OfDouble extends OfPrimitive<Double, Spliterator.OfDouble, DoubleConsumer> implements Spliterator.OfDouble {
            @Override // j$.util.stream.StreamSpliterators.SliceSpliterator.OfPrimitive, p010j$.util.Spliterator
            public /* synthetic */ void forEachRemaining(Consumer consumer) {
                Spliterator.OfDouble.CC.$default$forEachRemaining((Spliterator.OfDouble) this, consumer);
            }

            @Override // p010j$.util.Spliterator
            public /* synthetic */ boolean tryAdvance(Consumer consumer) {
                return Spliterator.OfDouble.CC.$default$tryAdvance((Spliterator.OfDouble) this, consumer);
            }

            @Override // j$.util.Spliterator.OfDouble
            public /* bridge */ /* synthetic */ void forEachRemaining(DoubleConsumer doubleConsumer) {
                super.forEachRemaining((OfDouble) doubleConsumer);
            }

            @Override // j$.util.Spliterator.OfDouble
            public /* bridge */ /* synthetic */ boolean tryAdvance(DoubleConsumer doubleConsumer) {
                return super.tryAdvance((OfDouble) doubleConsumer);
            }

            @Override // j$.util.stream.StreamSpliterators.SliceSpliterator.OfPrimitive, j$.util.stream.StreamSpliterators.SliceSpliterator, j$.util.Spliterator.OfPrimitive, p010j$.util.Spliterator
            public /* bridge */ /* synthetic */ Spliterator.OfDouble trySplit() {
                return (Spliterator.OfDouble) super.trySplit();
            }

            /* JADX INFO: Access modifiers changed from: package-private */
            public OfDouble(Spliterator.OfDouble s, long sliceOrigin, long sliceFence) {
                super(s, sliceOrigin, sliceFence);
            }

            OfDouble(Spliterator.OfDouble s, long sliceOrigin, long sliceFence, long origin, long fence) {
                super(s, sliceOrigin, sliceFence, origin, fence);
            }

            /* JADX INFO: Access modifiers changed from: protected */
            @Override // j$.util.stream.StreamSpliterators.SliceSpliterator
            public Spliterator.OfDouble makeSpliterator(Spliterator.OfDouble s, long sliceOrigin, long sliceFence, long origin, long fence) {
                return new OfDouble(s, sliceOrigin, sliceFence, origin, fence);
            }

            /* JADX INFO: Access modifiers changed from: package-private */
            public static /* synthetic */ void lambda$emptyConsumer$0(double e) {
            }

            /* JADX INFO: Access modifiers changed from: protected */
            @Override // j$.util.stream.StreamSpliterators.SliceSpliterator.OfPrimitive
            public DoubleConsumer emptyConsumer() {
                return new DoubleConsumer() { // from class: j$.util.stream.StreamSpliterators$SliceSpliterator$OfDouble$$ExternalSyntheticLambda0
                    @Override // java.util.function.DoubleConsumer
                    public final void accept(double d) {
                        StreamSpliterators.SliceSpliterator.OfDouble.lambda$emptyConsumer$0(d);
                    }

                    @Override // java.util.function.DoubleConsumer
                    public /* synthetic */ DoubleConsumer andThen(DoubleConsumer doubleConsumer) {
                        return DoubleConsumer$CC.$default$andThen(this, doubleConsumer);
                    }
                };
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes18.dex */
    public static abstract class UnorderedSliceSpliterator<T, T_SPLITR extends Spliterator<T>> {
        static final /* synthetic */ boolean $assertionsDisabled = false;
        static final int CHUNK_SIZE = 128;
        protected final int chunkSize;
        private final AtomicLong permits;

        /* renamed from: s */
        protected final T_SPLITR f837s;
        private final long skipThreshold;
        protected final boolean unlimited;

        /* JADX INFO: Access modifiers changed from: package-private */
        /* loaded from: classes18.dex */
        public enum PermitStatus {
            NO_MORE,
            MAYBE_MORE,
            UNLIMITED
        }

        protected abstract T_SPLITR makeSpliterator(T_SPLITR t_splitr);

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$UnorderedSliceSpliterator != java.util.stream.StreamSpliterators$UnorderedSliceSpliterator<T, T_SPLITR extends j$.util.Spliterator<T>> */
        UnorderedSliceSpliterator(T_SPLITR s, long skip, long limit) {
            this.f837s = s;
            this.unlimited = limit < 0;
            this.skipThreshold = limit >= 0 ? limit : 0L;
            this.chunkSize = 128;
            this.permits = new AtomicLong(limit >= 0 ? skip + limit : skip);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$UnorderedSliceSpliterator != java.util.stream.StreamSpliterators$UnorderedSliceSpliterator<T, T_SPLITR extends j$.util.Spliterator<T>> */
        UnorderedSliceSpliterator(T_SPLITR s, UnorderedSliceSpliterator<T, T_SPLITR> unorderedSliceSpliterator) {
            this.f837s = s;
            this.unlimited = unorderedSliceSpliterator.unlimited;
            this.permits = unorderedSliceSpliterator.permits;
            this.skipThreshold = unorderedSliceSpliterator.skipThreshold;
            this.chunkSize = unorderedSliceSpliterator.chunkSize;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$UnorderedSliceSpliterator != java.util.stream.StreamSpliterators$UnorderedSliceSpliterator<T, T_SPLITR extends j$.util.Spliterator<T>> */
        protected final long acquirePermits(long numElements) {
            long remainingPermits;
            long grabbing;
            do {
                remainingPermits = this.permits.get();
                if (remainingPermits == 0) {
                    if (this.unlimited) {
                        return numElements;
                    }
                    return 0L;
                }
                grabbing = Math.min(remainingPermits, numElements);
                if (grabbing <= 0) {
                    break;
                }
            } while (!this.permits.compareAndSet(remainingPermits, remainingPermits - grabbing));
            if (this.unlimited) {
                return Math.max(numElements - grabbing, 0L);
            }
            if (remainingPermits > this.skipThreshold) {
                return Math.max(grabbing - (remainingPermits - this.skipThreshold), 0L);
            }
            return grabbing;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$UnorderedSliceSpliterator != java.util.stream.StreamSpliterators$UnorderedSliceSpliterator<T, T_SPLITR extends j$.util.Spliterator<T>> */
        protected final PermitStatus permitStatus() {
            if (this.permits.get() > 0) {
                return PermitStatus.MAYBE_MORE;
            }
            return this.unlimited ? PermitStatus.UNLIMITED : PermitStatus.NO_MORE;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$UnorderedSliceSpliterator != java.util.stream.StreamSpliterators$UnorderedSliceSpliterator<T, T_SPLITR extends j$.util.Spliterator<T>> */
        /* JADX WARN: Multi-variable type inference failed */
        public final T_SPLITR trySplit() {
            Spliterator<T> trySplit;
            if (this.permits.get() == 0 || (trySplit = this.f837s.trySplit()) == null) {
                return null;
            }
            return (T_SPLITR) makeSpliterator(trySplit);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$UnorderedSliceSpliterator != java.util.stream.StreamSpliterators$UnorderedSliceSpliterator<T, T_SPLITR extends j$.util.Spliterator<T>> */
        public final long estimateSize() {
            return this.f837s.estimateSize();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$UnorderedSliceSpliterator != java.util.stream.StreamSpliterators$UnorderedSliceSpliterator<T, T_SPLITR extends j$.util.Spliterator<T>> */
        public final int characteristics() {
            return this.f837s.characteristics() & (-16465);
        }

        /* loaded from: classes18.dex */
        static final class OfRef<T> extends UnorderedSliceSpliterator<T, Spliterator<T>> implements Spliterator<T>, Consumer<T> {
            T tmpSlot;

            @Override // java.util.function.Consumer
            public /* synthetic */ Consumer andThen(Consumer consumer) {
                return Consumer$CC.$default$andThen(this, consumer);
            }

            @Override // p010j$.util.Spliterator
            public /* synthetic */ Comparator getComparator() {
                return Spliterator.CC.$default$getComparator(this);
            }

            @Override // p010j$.util.Spliterator
            public /* synthetic */ long getExactSizeIfKnown() {
                return Spliterator.CC.$default$getExactSizeIfKnown(this);
            }

            @Override // p010j$.util.Spliterator
            public /* synthetic */ boolean hasCharacteristics(int i) {
                return Spliterator.CC.$default$hasCharacteristics(this, i);
            }

            /* JADX INFO: Access modifiers changed from: package-private */
            /* JADX WARN: Generic types in debug info not equals: j$.util.Spliterator != java.util.Spliterator<T> */
            /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$UnorderedSliceSpliterator$OfRef != java.util.stream.StreamSpliterators$UnorderedSliceSpliterator$OfRef<T> */
            public OfRef(Spliterator<T> spliterator, long skip, long limit) {
                super(spliterator, skip, limit);
            }

            /* JADX WARN: Generic types in debug info not equals: j$.util.Spliterator != java.util.Spliterator<T> */
            /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$UnorderedSliceSpliterator$OfRef != java.util.stream.StreamSpliterators$UnorderedSliceSpliterator$OfRef<T> */
            OfRef(Spliterator<T> spliterator, OfRef<T> ofRef) {
                super(spliterator, ofRef);
            }

            /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$UnorderedSliceSpliterator$OfRef != java.util.stream.StreamSpliterators$UnorderedSliceSpliterator$OfRef<T> */
            @Override // java.util.function.Consumer
            public final void accept(T t) {
                this.tmpSlot = t;
            }

            /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$UnorderedSliceSpliterator$OfRef != java.util.stream.StreamSpliterators$UnorderedSliceSpliterator$OfRef<T> */
            @Override // p010j$.util.Spliterator
            public boolean tryAdvance(Consumer<? super T> consumer) {
                Objects.requireNonNull(consumer);
                while (permitStatus() != PermitStatus.NO_MORE && this.f837s.tryAdvance(this)) {
                    if (acquirePermits(1L) == 1) {
                        consumer.accept(this.tmpSlot);
                        this.tmpSlot = null;
                        return true;
                    }
                }
                return false;
            }

            /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$ArrayBuffer$OfRef != java.util.stream.StreamSpliterators$ArrayBuffer$OfRef<T> */
            /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$UnorderedSliceSpliterator$OfRef != java.util.stream.StreamSpliterators$UnorderedSliceSpliterator$OfRef<T> */
            @Override // p010j$.util.Spliterator
            public void forEachRemaining(Consumer<? super T> action) {
                Objects.requireNonNull(action);
                ArrayBuffer.OfRef ofRef = null;
                while (true) {
                    PermitStatus permitStatus = permitStatus();
                    if (permitStatus != PermitStatus.NO_MORE) {
                        if (permitStatus == PermitStatus.MAYBE_MORE) {
                            if (ofRef == null) {
                                ofRef = new ArrayBuffer.OfRef(this.chunkSize);
                            } else {
                                ofRef.reset();
                            }
                            long permitsRequested = 0;
                            while (this.f837s.tryAdvance(ofRef)) {
                                long j = 1 + permitsRequested;
                                permitsRequested = j;
                                if (j >= this.chunkSize) {
                                    break;
                                }
                            }
                            if (permitsRequested == 0) {
                                return;
                            } else {
                                ofRef.forEach(action, acquirePermits(permitsRequested));
                            }
                        } else {
                            this.f837s.forEachRemaining(action);
                            return;
                        }
                    } else {
                        return;
                    }
                }
            }

            /* JADX WARN: Generic types in debug info not equals: j$.util.Spliterator != java.util.Spliterator<T> */
            /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$UnorderedSliceSpliterator$OfRef != java.util.stream.StreamSpliterators$UnorderedSliceSpliterator$OfRef<T> */
            @Override // j$.util.stream.StreamSpliterators.UnorderedSliceSpliterator
            protected Spliterator<T> makeSpliterator(Spliterator<T> spliterator) {
                return new OfRef(spliterator, this);
            }
        }

        /* loaded from: classes18.dex */
        static abstract class OfPrimitive<T, T_CONS, T_BUFF extends ArrayBuffer.OfPrimitive<T_CONS>, T_SPLITR extends Spliterator.OfPrimitive<T, T_CONS, T_SPLITR>> extends UnorderedSliceSpliterator<T, T_SPLITR> implements Spliterator.OfPrimitive<T, T_CONS, T_SPLITR> {
            protected abstract void acceptConsumed(T_CONS t_cons);

            protected abstract T_BUFF bufferCreate(int i);

            public /* synthetic */ void forEachRemaining(Consumer consumer) {
                Spliterator.CC.$default$forEachRemaining(this, consumer);
            }

            @Override // p010j$.util.Spliterator
            public /* synthetic */ Comparator getComparator() {
                return Spliterator.CC.$default$getComparator(this);
            }

            @Override // p010j$.util.Spliterator
            public /* synthetic */ long getExactSizeIfKnown() {
                return Spliterator.CC.$default$getExactSizeIfKnown(this);
            }

            @Override // p010j$.util.Spliterator
            public /* synthetic */ boolean hasCharacteristics(int i) {
                return Spliterator.CC.$default$hasCharacteristics(this, i);
            }

            /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$UnorderedSliceSpliterator$OfPrimitive != java.util.stream.StreamSpliterators$UnorderedSliceSpliterator$OfPrimitive<T, T_CONS, T_BUFF extends j$.util.stream.StreamSpliterators$ArrayBuffer$OfPrimitive<T_CONS>, T_SPLITR extends j$.util.Spliterator$OfPrimitive<T, T_CONS, T_SPLITR>> */
            @Override // j$.util.stream.StreamSpliterators.UnorderedSliceSpliterator, j$.util.Spliterator.OfPrimitive, p010j$.util.Spliterator
            public /* bridge */ /* synthetic */ Spliterator.OfPrimitive trySplit() {
                return (Spliterator.OfPrimitive) super.trySplit();
            }

            /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$UnorderedSliceSpliterator$OfPrimitive != java.util.stream.StreamSpliterators$UnorderedSliceSpliterator$OfPrimitive<T, T_CONS, T_BUFF extends j$.util.stream.StreamSpliterators$ArrayBuffer$OfPrimitive<T_CONS>, T_SPLITR extends j$.util.Spliterator$OfPrimitive<T, T_CONS, T_SPLITR>> */
            OfPrimitive(T_SPLITR s, long skip, long limit) {
                super(s, skip, limit);
            }

            /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$UnorderedSliceSpliterator$OfPrimitive != java.util.stream.StreamSpliterators$UnorderedSliceSpliterator$OfPrimitive<T, T_CONS, T_BUFF extends j$.util.stream.StreamSpliterators$ArrayBuffer$OfPrimitive<T_CONS>, T_SPLITR extends j$.util.Spliterator$OfPrimitive<T, T_CONS, T_SPLITR>> */
            OfPrimitive(T_SPLITR s, OfPrimitive<T, T_CONS, T_BUFF, T_SPLITR> ofPrimitive) {
                super(s, ofPrimitive);
            }

            /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$UnorderedSliceSpliterator$OfPrimitive != java.util.stream.StreamSpliterators$UnorderedSliceSpliterator$OfPrimitive<T, T_CONS, T_BUFF extends j$.util.stream.StreamSpliterators$ArrayBuffer$OfPrimitive<T_CONS>, T_SPLITR extends j$.util.Spliterator$OfPrimitive<T, T_CONS, T_SPLITR>> */
            @Override // j$.util.Spliterator.OfPrimitive
            public boolean tryAdvance(T_CONS action) {
                Objects.requireNonNull(action);
                while (permitStatus() != PermitStatus.NO_MORE && ((Spliterator.OfPrimitive) this.f837s).tryAdvance(this)) {
                    if (acquirePermits(1L) == 1) {
                        acceptConsumed(action);
                        return true;
                    }
                }
                return false;
            }

            /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$UnorderedSliceSpliterator$OfPrimitive != java.util.stream.StreamSpliterators$UnorderedSliceSpliterator$OfPrimitive<T, T_CONS, T_BUFF extends j$.util.stream.StreamSpliterators$ArrayBuffer$OfPrimitive<T_CONS>, T_SPLITR extends j$.util.Spliterator$OfPrimitive<T, T_CONS, T_SPLITR>> */
            @Override // j$.util.Spliterator.OfPrimitive
            public void forEachRemaining(T_CONS action) {
                Objects.requireNonNull(action);
                T_BUFF sb = null;
                while (true) {
                    PermitStatus permitStatus = permitStatus();
                    if (permitStatus != PermitStatus.NO_MORE) {
                        if (permitStatus == PermitStatus.MAYBE_MORE) {
                            if (sb == null) {
                                sb = bufferCreate(this.chunkSize);
                            } else {
                                sb.reset();
                            }
                            T_BUFF t_buff = sb;
                            long permitsRequested = 0;
                            while (((Spliterator.OfPrimitive) this.f837s).tryAdvance((Spliterator.OfPrimitive) t_buff)) {
                                long j = 1 + permitsRequested;
                                permitsRequested = j;
                                if (j >= this.chunkSize) {
                                    break;
                                }
                            }
                            if (permitsRequested == 0) {
                                return;
                            } else {
                                sb.forEach(action, acquirePermits(permitsRequested));
                            }
                        } else {
                            ((Spliterator.OfPrimitive) this.f837s).forEachRemaining((Spliterator.OfPrimitive) action);
                            return;
                        }
                    } else {
                        return;
                    }
                }
            }
        }

        /* loaded from: classes18.dex */
        static final class OfInt extends OfPrimitive<Integer, IntConsumer, ArrayBuffer.OfInt, Spliterator.OfInt> implements Spliterator.OfInt, IntConsumer {
            int tmpValue;

            @Override // java.util.function.IntConsumer
            public /* synthetic */ IntConsumer andThen(IntConsumer intConsumer) {
                return IntConsumer$CC.$default$andThen(this, intConsumer);
            }

            @Override // j$.util.stream.StreamSpliterators.UnorderedSliceSpliterator.OfPrimitive, p010j$.util.Spliterator
            public /* synthetic */ void forEachRemaining(Consumer consumer) {
                Spliterator.OfInt.CC.$default$forEachRemaining((Spliterator.OfInt) this, consumer);
            }

            @Override // p010j$.util.Spliterator
            public /* synthetic */ boolean tryAdvance(Consumer consumer) {
                return Spliterator.OfInt.CC.$default$tryAdvance((Spliterator.OfInt) this, consumer);
            }

            @Override // j$.util.Spliterator.OfInt
            public /* bridge */ /* synthetic */ void forEachRemaining(IntConsumer intConsumer) {
                super.forEachRemaining((OfInt) intConsumer);
            }

            @Override // j$.util.Spliterator.OfInt
            public /* bridge */ /* synthetic */ boolean tryAdvance(IntConsumer intConsumer) {
                return super.tryAdvance((OfInt) intConsumer);
            }

            @Override // j$.util.stream.StreamSpliterators.UnorderedSliceSpliterator.OfPrimitive, j$.util.stream.StreamSpliterators.UnorderedSliceSpliterator, j$.util.Spliterator.OfPrimitive, p010j$.util.Spliterator
            public /* bridge */ /* synthetic */ Spliterator.OfInt trySplit() {
                return (Spliterator.OfInt) super.trySplit();
            }

            /* JADX INFO: Access modifiers changed from: package-private */
            public OfInt(Spliterator.OfInt s, long skip, long limit) {
                super(s, skip, limit);
            }

            OfInt(Spliterator.OfInt s, OfInt parent) {
                super(s, parent);
            }

            @Override // java.util.function.IntConsumer
            public void accept(int value) {
                this.tmpValue = value;
            }

            /* JADX INFO: Access modifiers changed from: protected */
            @Override // j$.util.stream.StreamSpliterators.UnorderedSliceSpliterator.OfPrimitive
            public void acceptConsumed(IntConsumer action) {
                action.accept(this.tmpValue);
            }

            /* JADX INFO: Access modifiers changed from: protected */
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // j$.util.stream.StreamSpliterators.UnorderedSliceSpliterator.OfPrimitive
            public ArrayBuffer.OfInt bufferCreate(int initialCapacity) {
                return new ArrayBuffer.OfInt(initialCapacity);
            }

            /* JADX INFO: Access modifiers changed from: protected */
            @Override // j$.util.stream.StreamSpliterators.UnorderedSliceSpliterator
            public Spliterator.OfInt makeSpliterator(Spliterator.OfInt s) {
                return new OfInt(s, this);
            }
        }

        /* loaded from: classes18.dex */
        static final class OfLong extends OfPrimitive<Long, LongConsumer, ArrayBuffer.OfLong, Spliterator.OfLong> implements Spliterator.OfLong, LongConsumer {
            long tmpValue;

            @Override // java.util.function.LongConsumer
            public /* synthetic */ LongConsumer andThen(LongConsumer longConsumer) {
                return LongConsumer$CC.$default$andThen(this, longConsumer);
            }

            @Override // j$.util.stream.StreamSpliterators.UnorderedSliceSpliterator.OfPrimitive, p010j$.util.Spliterator
            public /* synthetic */ void forEachRemaining(Consumer consumer) {
                Spliterator.OfLong.CC.$default$forEachRemaining((Spliterator.OfLong) this, consumer);
            }

            @Override // p010j$.util.Spliterator
            public /* synthetic */ boolean tryAdvance(Consumer consumer) {
                return Spliterator.OfLong.CC.$default$tryAdvance((Spliterator.OfLong) this, consumer);
            }

            @Override // j$.util.Spliterator.OfLong
            public /* bridge */ /* synthetic */ void forEachRemaining(LongConsumer longConsumer) {
                super.forEachRemaining((OfLong) longConsumer);
            }

            @Override // j$.util.Spliterator.OfLong
            public /* bridge */ /* synthetic */ boolean tryAdvance(LongConsumer longConsumer) {
                return super.tryAdvance((OfLong) longConsumer);
            }

            @Override // j$.util.stream.StreamSpliterators.UnorderedSliceSpliterator.OfPrimitive, j$.util.stream.StreamSpliterators.UnorderedSliceSpliterator, j$.util.Spliterator.OfPrimitive, p010j$.util.Spliterator
            public /* bridge */ /* synthetic */ Spliterator.OfLong trySplit() {
                return (Spliterator.OfLong) super.trySplit();
            }

            /* JADX INFO: Access modifiers changed from: package-private */
            public OfLong(Spliterator.OfLong s, long skip, long limit) {
                super(s, skip, limit);
            }

            OfLong(Spliterator.OfLong s, OfLong parent) {
                super(s, parent);
            }

            @Override // java.util.function.LongConsumer
            public void accept(long value) {
                this.tmpValue = value;
            }

            /* JADX INFO: Access modifiers changed from: protected */
            @Override // j$.util.stream.StreamSpliterators.UnorderedSliceSpliterator.OfPrimitive
            public void acceptConsumed(LongConsumer action) {
                action.accept(this.tmpValue);
            }

            /* JADX INFO: Access modifiers changed from: protected */
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // j$.util.stream.StreamSpliterators.UnorderedSliceSpliterator.OfPrimitive
            public ArrayBuffer.OfLong bufferCreate(int initialCapacity) {
                return new ArrayBuffer.OfLong(initialCapacity);
            }

            /* JADX INFO: Access modifiers changed from: protected */
            @Override // j$.util.stream.StreamSpliterators.UnorderedSliceSpliterator
            public Spliterator.OfLong makeSpliterator(Spliterator.OfLong s) {
                return new OfLong(s, this);
            }
        }

        /* loaded from: classes18.dex */
        static final class OfDouble extends OfPrimitive<Double, DoubleConsumer, ArrayBuffer.OfDouble, Spliterator.OfDouble> implements Spliterator.OfDouble, DoubleConsumer {
            double tmpValue;

            @Override // java.util.function.DoubleConsumer
            public /* synthetic */ DoubleConsumer andThen(DoubleConsumer doubleConsumer) {
                return DoubleConsumer$CC.$default$andThen(this, doubleConsumer);
            }

            @Override // j$.util.stream.StreamSpliterators.UnorderedSliceSpliterator.OfPrimitive, p010j$.util.Spliterator
            public /* synthetic */ void forEachRemaining(Consumer consumer) {
                Spliterator.OfDouble.CC.$default$forEachRemaining((Spliterator.OfDouble) this, consumer);
            }

            @Override // p010j$.util.Spliterator
            public /* synthetic */ boolean tryAdvance(Consumer consumer) {
                return Spliterator.OfDouble.CC.$default$tryAdvance((Spliterator.OfDouble) this, consumer);
            }

            @Override // j$.util.Spliterator.OfDouble
            public /* bridge */ /* synthetic */ void forEachRemaining(DoubleConsumer doubleConsumer) {
                super.forEachRemaining((OfDouble) doubleConsumer);
            }

            @Override // j$.util.Spliterator.OfDouble
            public /* bridge */ /* synthetic */ boolean tryAdvance(DoubleConsumer doubleConsumer) {
                return super.tryAdvance((OfDouble) doubleConsumer);
            }

            @Override // j$.util.stream.StreamSpliterators.UnorderedSliceSpliterator.OfPrimitive, j$.util.stream.StreamSpliterators.UnorderedSliceSpliterator, j$.util.Spliterator.OfPrimitive, p010j$.util.Spliterator
            public /* bridge */ /* synthetic */ Spliterator.OfDouble trySplit() {
                return (Spliterator.OfDouble) super.trySplit();
            }

            /* JADX INFO: Access modifiers changed from: package-private */
            public OfDouble(Spliterator.OfDouble s, long skip, long limit) {
                super(s, skip, limit);
            }

            OfDouble(Spliterator.OfDouble s, OfDouble parent) {
                super(s, parent);
            }

            @Override // java.util.function.DoubleConsumer
            public void accept(double value) {
                this.tmpValue = value;
            }

            /* JADX INFO: Access modifiers changed from: protected */
            @Override // j$.util.stream.StreamSpliterators.UnorderedSliceSpliterator.OfPrimitive
            public void acceptConsumed(DoubleConsumer action) {
                action.accept(this.tmpValue);
            }

            /* JADX INFO: Access modifiers changed from: protected */
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // j$.util.stream.StreamSpliterators.UnorderedSliceSpliterator.OfPrimitive
            public ArrayBuffer.OfDouble bufferCreate(int initialCapacity) {
                return new ArrayBuffer.OfDouble(initialCapacity);
            }

            /* JADX INFO: Access modifiers changed from: protected */
            @Override // j$.util.stream.StreamSpliterators.UnorderedSliceSpliterator
            public Spliterator.OfDouble makeSpliterator(Spliterator.OfDouble s) {
                return new OfDouble(s, this);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes18.dex */
    public static final class DistinctSpliterator<T> implements Spliterator<T>, Consumer<T> {
        private static final Object NULL_VALUE = new Object();

        /* renamed from: s */
        private final Spliterator<T> f831s;
        private final ConcurrentHashMap<T, Boolean> seen;
        private T tmpSlot;

        @Override // java.util.function.Consumer
        public /* synthetic */ Consumer andThen(Consumer consumer) {
            return Consumer$CC.$default$andThen(this, consumer);
        }

        @Override // p010j$.util.Spliterator
        public /* synthetic */ long getExactSizeIfKnown() {
            return Spliterator.CC.$default$getExactSizeIfKnown(this);
        }

        @Override // p010j$.util.Spliterator
        public /* synthetic */ boolean hasCharacteristics(int i) {
            return Spliterator.CC.$default$hasCharacteristics(this, i);
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* JADX WARN: Generic types in debug info not equals: j$.util.Spliterator != java.util.Spliterator<T> */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$DistinctSpliterator != java.util.stream.StreamSpliterators$DistinctSpliterator<T> */
        public DistinctSpliterator(Spliterator<T> spliterator) {
            this(spliterator, new ConcurrentHashMap());
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.Spliterator != java.util.Spliterator<T> */
        /* JADX WARN: Generic types in debug info not equals: j$.util.concurrent.ConcurrentHashMap != java.util.concurrent.ConcurrentHashMap<T, java.lang.Boolean> */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$DistinctSpliterator != java.util.stream.StreamSpliterators$DistinctSpliterator<T> */
        private DistinctSpliterator(Spliterator<T> spliterator, ConcurrentHashMap<T, Boolean> concurrentHashMap) {
            this.f831s = spliterator;
            this.seen = concurrentHashMap;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$DistinctSpliterator != java.util.stream.StreamSpliterators$DistinctSpliterator<T> */
        @Override // java.util.function.Consumer
        public void accept(T t) {
            this.tmpSlot = t;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$DistinctSpliterator != java.util.stream.StreamSpliterators$DistinctSpliterator<T> */
        private T mapNull(T t) {
            return t != null ? t : (T) NULL_VALUE;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$DistinctSpliterator != java.util.stream.StreamSpliterators$DistinctSpliterator<T> */
        @Override // p010j$.util.Spliterator
        public boolean tryAdvance(Consumer<? super T> consumer) {
            while (this.f831s.tryAdvance(this)) {
                if (this.seen.putIfAbsent(mapNull(this.tmpSlot), Boolean.TRUE) == null) {
                    consumer.accept(this.tmpSlot);
                    this.tmpSlot = null;
                    return true;
                }
            }
            return false;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$DistinctSpliterator != java.util.stream.StreamSpliterators$DistinctSpliterator<T> */
        @Override // p010j$.util.Spliterator
        public void forEachRemaining(final Consumer<? super T> action) {
            this.f831s.forEachRemaining(new Consumer() { // from class: j$.util.stream.StreamSpliterators$DistinctSpliterator$$ExternalSyntheticLambda0
                @Override // java.util.function.Consumer
                public final void accept(Object obj) {
                    StreamSpliterators.DistinctSpliterator.this.m852xb9bff3f1(action, obj);
                }

                @Override // java.util.function.Consumer
                public /* synthetic */ Consumer andThen(Consumer consumer) {
                    return Consumer$CC.$default$andThen(this, consumer);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$DistinctSpliterator != java.util.stream.StreamSpliterators$DistinctSpliterator<T> */
        /* JADX WARN: Multi-variable type inference failed */
        /* renamed from: lambda$forEachRemaining$0$java-util-stream-StreamSpliterators$DistinctSpliterator */
        public /* synthetic */ void m852xb9bff3f1(Consumer action, Object obj) {
            if (this.seen.putIfAbsent(mapNull(obj), Boolean.TRUE) == null) {
                action.accept(obj);
            }
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.Spliterator != java.util.Spliterator<T> */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$DistinctSpliterator != java.util.stream.StreamSpliterators$DistinctSpliterator<T> */
        @Override // p010j$.util.Spliterator
        public Spliterator<T> trySplit() {
            Spliterator<T> trySplit = this.f831s.trySplit();
            if (trySplit != null) {
                return new DistinctSpliterator(trySplit, this.seen);
            }
            return null;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$DistinctSpliterator != java.util.stream.StreamSpliterators$DistinctSpliterator<T> */
        @Override // p010j$.util.Spliterator
        public long estimateSize() {
            return this.f831s.estimateSize();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$DistinctSpliterator != java.util.stream.StreamSpliterators$DistinctSpliterator<T> */
        @Override // p010j$.util.Spliterator
        public int characteristics() {
            return (this.f831s.characteristics() & (-16469)) | 1;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$DistinctSpliterator != java.util.stream.StreamSpliterators$DistinctSpliterator<T> */
        @Override // p010j$.util.Spliterator
        public Comparator<? super T> getComparator() {
            return this.f831s.getComparator();
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes18.dex */
    public static abstract class InfiniteSupplyingSpliterator<T> implements Spliterator<T> {
        long estimate;

        @Override // p010j$.util.Spliterator
        public /* synthetic */ void forEachRemaining(Consumer consumer) {
            Spliterator.CC.$default$forEachRemaining(this, consumer);
        }

        @Override // p010j$.util.Spliterator
        public /* synthetic */ Comparator getComparator() {
            return Spliterator.CC.$default$getComparator(this);
        }

        @Override // p010j$.util.Spliterator
        public /* synthetic */ long getExactSizeIfKnown() {
            return Spliterator.CC.$default$getExactSizeIfKnown(this);
        }

        @Override // p010j$.util.Spliterator
        public /* synthetic */ boolean hasCharacteristics(int i) {
            return Spliterator.CC.$default$hasCharacteristics(this, i);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$InfiniteSupplyingSpliterator != java.util.stream.StreamSpliterators$InfiniteSupplyingSpliterator<T> */
        protected InfiniteSupplyingSpliterator(long estimate) {
            this.estimate = estimate;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$InfiniteSupplyingSpliterator != java.util.stream.StreamSpliterators$InfiniteSupplyingSpliterator<T> */
        @Override // p010j$.util.Spliterator
        public long estimateSize() {
            return this.estimate;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$InfiniteSupplyingSpliterator != java.util.stream.StreamSpliterators$InfiniteSupplyingSpliterator<T> */
        @Override // p010j$.util.Spliterator
        public int characteristics() {
            return 1024;
        }

        /* loaded from: classes18.dex */
        static final class OfRef<T> extends InfiniteSupplyingSpliterator<T> {

            /* renamed from: s */
            final Supplier<? extends T> f835s;

            /* JADX INFO: Access modifiers changed from: package-private */
            /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$InfiniteSupplyingSpliterator$OfRef != java.util.stream.StreamSpliterators$InfiniteSupplyingSpliterator$OfRef<T> */
            public OfRef(long size, Supplier<? extends T> s) {
                super(size);
                this.f835s = s;
            }

            /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$InfiniteSupplyingSpliterator$OfRef != java.util.stream.StreamSpliterators$InfiniteSupplyingSpliterator$OfRef<T> */
            @Override // p010j$.util.Spliterator
            public boolean tryAdvance(Consumer<? super T> consumer) {
                Objects.requireNonNull(consumer);
                consumer.accept(this.f835s.get());
                return true;
            }

            /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$InfiniteSupplyingSpliterator$OfRef != java.util.stream.StreamSpliterators$InfiniteSupplyingSpliterator$OfRef<T> */
            @Override // p010j$.util.Spliterator
            public Spliterator<T> trySplit() {
                if (this.estimate == 0) {
                    return null;
                }
                long j = this.estimate >>> 1;
                this.estimate = j;
                return new OfRef(j, this.f835s);
            }
        }

        /* loaded from: classes18.dex */
        static final class OfInt extends InfiniteSupplyingSpliterator<Integer> implements Spliterator.OfInt {

            /* renamed from: s */
            final IntSupplier f833s;

            @Override // j$.util.Spliterator.OfPrimitive
            public /* bridge */ /* synthetic */ void forEachRemaining(IntConsumer intConsumer) {
                forEachRemaining((IntConsumer) intConsumer);
            }

            @Override // j$.util.stream.StreamSpliterators.InfiniteSupplyingSpliterator, p010j$.util.Spliterator
            public /* synthetic */ void forEachRemaining(Consumer consumer) {
                Spliterator.OfInt.CC.$default$forEachRemaining((Spliterator.OfInt) this, consumer);
            }

            @Override // j$.util.Spliterator.OfInt
            public /* synthetic */ void forEachRemaining(IntConsumer intConsumer) {
                Spliterator.OfInt.CC.$default$forEachRemaining((Spliterator.OfInt) this, intConsumer);
            }

            @Override // p010j$.util.Spliterator
            public /* synthetic */ boolean tryAdvance(Consumer consumer) {
                return Spliterator.OfInt.CC.$default$tryAdvance((Spliterator.OfInt) this, consumer);
            }

            /* JADX INFO: Access modifiers changed from: package-private */
            public OfInt(long size, IntSupplier s) {
                super(size);
                this.f833s = s;
            }

            @Override // j$.util.Spliterator.OfPrimitive
            public boolean tryAdvance(IntConsumer action) {
                Objects.requireNonNull(action);
                action.accept(this.f833s.getAsInt());
                return true;
            }

            @Override // p010j$.util.Spliterator
            public Spliterator.OfInt trySplit() {
                if (this.estimate == 0) {
                    return null;
                }
                long j = this.estimate >>> 1;
                this.estimate = j;
                return new OfInt(j, this.f833s);
            }
        }

        /* loaded from: classes18.dex */
        static final class OfLong extends InfiniteSupplyingSpliterator<Long> implements Spliterator.OfLong {

            /* renamed from: s */
            final LongSupplier f834s;

            @Override // j$.util.Spliterator.OfPrimitive
            public /* bridge */ /* synthetic */ void forEachRemaining(LongConsumer longConsumer) {
                forEachRemaining((LongConsumer) longConsumer);
            }

            @Override // j$.util.stream.StreamSpliterators.InfiniteSupplyingSpliterator, p010j$.util.Spliterator
            public /* synthetic */ void forEachRemaining(Consumer consumer) {
                Spliterator.OfLong.CC.$default$forEachRemaining((Spliterator.OfLong) this, consumer);
            }

            @Override // j$.util.Spliterator.OfLong
            public /* synthetic */ void forEachRemaining(LongConsumer longConsumer) {
                Spliterator.OfLong.CC.$default$forEachRemaining((Spliterator.OfLong) this, longConsumer);
            }

            @Override // p010j$.util.Spliterator
            public /* synthetic */ boolean tryAdvance(Consumer consumer) {
                return Spliterator.OfLong.CC.$default$tryAdvance((Spliterator.OfLong) this, consumer);
            }

            /* JADX INFO: Access modifiers changed from: package-private */
            public OfLong(long size, LongSupplier s) {
                super(size);
                this.f834s = s;
            }

            @Override // j$.util.Spliterator.OfPrimitive
            public boolean tryAdvance(LongConsumer action) {
                Objects.requireNonNull(action);
                action.accept(this.f834s.getAsLong());
                return true;
            }

            @Override // p010j$.util.Spliterator
            public Spliterator.OfLong trySplit() {
                if (this.estimate == 0) {
                    return null;
                }
                long j = this.estimate >>> 1;
                this.estimate = j;
                return new OfLong(j, this.f834s);
            }
        }

        /* loaded from: classes18.dex */
        static final class OfDouble extends InfiniteSupplyingSpliterator<Double> implements Spliterator.OfDouble {

            /* renamed from: s */
            final DoubleSupplier f832s;

            @Override // j$.util.Spliterator.OfPrimitive
            public /* bridge */ /* synthetic */ void forEachRemaining(DoubleConsumer doubleConsumer) {
                forEachRemaining((DoubleConsumer) doubleConsumer);
            }

            @Override // j$.util.stream.StreamSpliterators.InfiniteSupplyingSpliterator, p010j$.util.Spliterator
            public /* synthetic */ void forEachRemaining(Consumer consumer) {
                Spliterator.OfDouble.CC.$default$forEachRemaining((Spliterator.OfDouble) this, consumer);
            }

            @Override // j$.util.Spliterator.OfDouble
            public /* synthetic */ void forEachRemaining(DoubleConsumer doubleConsumer) {
                Spliterator.OfDouble.CC.$default$forEachRemaining((Spliterator.OfDouble) this, doubleConsumer);
            }

            @Override // p010j$.util.Spliterator
            public /* synthetic */ boolean tryAdvance(Consumer consumer) {
                return Spliterator.OfDouble.CC.$default$tryAdvance((Spliterator.OfDouble) this, consumer);
            }

            /* JADX INFO: Access modifiers changed from: package-private */
            public OfDouble(long size, DoubleSupplier s) {
                super(size);
                this.f832s = s;
            }

            @Override // j$.util.Spliterator.OfPrimitive
            public boolean tryAdvance(DoubleConsumer action) {
                Objects.requireNonNull(action);
                action.accept(this.f832s.getAsDouble());
                return true;
            }

            @Override // p010j$.util.Spliterator
            public Spliterator.OfDouble trySplit() {
                if (this.estimate == 0) {
                    return null;
                }
                long j = this.estimate >>> 1;
                this.estimate = j;
                return new OfDouble(j, this.f832s);
            }
        }
    }

    /* loaded from: classes18.dex */
    static abstract class ArrayBuffer {
        int index;

        ArrayBuffer() {
        }

        void reset() {
            this.index = 0;
        }

        /* loaded from: classes18.dex */
        static final class OfRef<T> extends ArrayBuffer implements Consumer<T> {
            final Object[] array;

            @Override // java.util.function.Consumer
            public /* synthetic */ Consumer andThen(Consumer consumer) {
                return Consumer$CC.$default$andThen(this, consumer);
            }

            /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$ArrayBuffer$OfRef != java.util.stream.StreamSpliterators$ArrayBuffer$OfRef<T> */
            OfRef(int size) {
                this.array = new Object[size];
            }

            /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$ArrayBuffer$OfRef != java.util.stream.StreamSpliterators$ArrayBuffer$OfRef<T> */
            @Override // java.util.function.Consumer
            public void accept(T t) {
                Object[] objArr = this.array;
                int i = this.index;
                this.index = i + 1;
                objArr[i] = t;
            }

            /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$ArrayBuffer$OfRef != java.util.stream.StreamSpliterators$ArrayBuffer$OfRef<T> */
            public void forEach(Consumer<? super T> action, long fence) {
                for (int i = 0; i < fence; i++) {
                    action.accept(this.array[i]);
                }
            }
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* loaded from: classes18.dex */
        public static abstract class OfPrimitive<T_CONS> extends ArrayBuffer {
            int index;

            abstract void forEach(T_CONS t_cons, long j);

            /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$ArrayBuffer$OfPrimitive != java.util.stream.StreamSpliterators$ArrayBuffer$OfPrimitive<T_CONS> */
            OfPrimitive() {
            }

            /* JADX WARN: Generic types in debug info not equals: j$.util.stream.StreamSpliterators$ArrayBuffer$OfPrimitive != java.util.stream.StreamSpliterators$ArrayBuffer$OfPrimitive<T_CONS> */
            @Override // j$.util.stream.StreamSpliterators.ArrayBuffer
            void reset() {
                this.index = 0;
            }
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* loaded from: classes18.dex */
        public static final class OfInt extends OfPrimitive<IntConsumer> implements IntConsumer {
            final int[] array;

            @Override // java.util.function.IntConsumer
            public /* synthetic */ IntConsumer andThen(IntConsumer intConsumer) {
                return IntConsumer$CC.$default$andThen(this, intConsumer);
            }

            OfInt(int size) {
                this.array = new int[size];
            }

            @Override // java.util.function.IntConsumer
            public void accept(int t) {
                int[] iArr = this.array;
                int i = this.index;
                this.index = i + 1;
                iArr[i] = t;
            }

            @Override // j$.util.stream.StreamSpliterators.ArrayBuffer.OfPrimitive
            public void forEach(IntConsumer action, long fence) {
                for (int i = 0; i < fence; i++) {
                    action.accept(this.array[i]);
                }
            }
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* loaded from: classes18.dex */
        public static final class OfLong extends OfPrimitive<LongConsumer> implements LongConsumer {
            final long[] array;

            @Override // java.util.function.LongConsumer
            public /* synthetic */ LongConsumer andThen(LongConsumer longConsumer) {
                return LongConsumer$CC.$default$andThen(this, longConsumer);
            }

            OfLong(int size) {
                this.array = new long[size];
            }

            @Override // java.util.function.LongConsumer
            public void accept(long t) {
                long[] jArr = this.array;
                int i = this.index;
                this.index = i + 1;
                jArr[i] = t;
            }

            @Override // j$.util.stream.StreamSpliterators.ArrayBuffer.OfPrimitive
            public void forEach(LongConsumer action, long fence) {
                for (int i = 0; i < fence; i++) {
                    action.accept(this.array[i]);
                }
            }
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* loaded from: classes18.dex */
        public static final class OfDouble extends OfPrimitive<DoubleConsumer> implements DoubleConsumer {
            final double[] array;

            @Override // java.util.function.DoubleConsumer
            public /* synthetic */ DoubleConsumer andThen(DoubleConsumer doubleConsumer) {
                return DoubleConsumer$CC.$default$andThen(this, doubleConsumer);
            }

            OfDouble(int size) {
                this.array = new double[size];
            }

            @Override // java.util.function.DoubleConsumer
            public void accept(double t) {
                double[] dArr = this.array;
                int i = this.index;
                this.index = i + 1;
                dArr[i] = t;
            }

            /* JADX INFO: Access modifiers changed from: package-private */
            @Override // j$.util.stream.StreamSpliterators.ArrayBuffer.OfPrimitive
            public void forEach(DoubleConsumer action, long fence) {
                for (int i = 0; i < fence; i++) {
                    action.accept(this.array[i]);
                }
            }
        }
    }
}
