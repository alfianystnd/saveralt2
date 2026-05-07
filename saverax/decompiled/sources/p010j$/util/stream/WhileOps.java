package p010j$.util.stream;

import java.util.Comparator;
import java.util.concurrent.CountedCompleter;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.DoublePredicate;
import java.util.function.IntConsumer;
import java.util.function.IntFunction;
import java.util.function.IntPredicate;
import java.util.function.LongConsumer;
import java.util.function.LongPredicate;
import java.util.function.Predicate;
import p010j$.util.Objects;
import p010j$.util.Spliterator;
import p010j$.util.function.Consumer$CC;
import p010j$.util.function.DoubleConsumer$CC;
import p010j$.util.function.IntConsumer$CC;
import p010j$.util.function.LongConsumer$CC;
import p010j$.util.stream.DoublePipeline;
import p010j$.util.stream.IntPipeline;
import p010j$.util.stream.LongPipeline;
import p010j$.util.stream.Node;
import p010j$.util.stream.ReferencePipeline;
import p010j$.util.stream.Sink;
import p010j$.util.stream.WhileOps;

/* loaded from: classes18.dex */
final class WhileOps {
    static final int TAKE_FLAGS = StreamOpFlag.NOT_SIZED | StreamOpFlag.IS_SHORT_CIRCUIT;
    static final int DROP_FLAGS = StreamOpFlag.NOT_SIZED;

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes18.dex */
    public interface DropWhileOp<T> {
        DropWhileSink<T> opWrapSink(Sink<T> sink, boolean z);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes18.dex */
    public interface DropWhileSink<T> extends Sink<T> {
        long getDropCount();
    }

    WhileOps() {
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* JADX WARN: Generic types in debug info not equals: j$.util.stream.AbstractPipeline != java.util.stream.AbstractPipeline<?, T, ?> */
    public static <T> Stream<T> makeTakeWhileRef(AbstractPipeline<?, T, ?> abstractPipeline, final Predicate<? super T> predicate) {
        Objects.requireNonNull(predicate);
        return new ReferencePipeline.StatefulOp<T, T>(abstractPipeline, StreamShape.REFERENCE, TAKE_FLAGS) { // from class: j$.util.stream.WhileOps.1
            /* JADX WARN: Generic types in debug info not equals: j$.util.Spliterator != java.util.Spliterator<P_IN> */
            /* JADX WARN: Generic types in debug info not equals: j$.util.stream.PipelineHelper != java.util.stream.PipelineHelper<T> */
            @Override // p010j$.util.stream.AbstractPipeline
            <P_IN> Spliterator<T> opEvaluateParallelLazy(PipelineHelper<T> pipelineHelper, Spliterator<P_IN> spliterator) {
                if (StreamOpFlag.ORDERED.isKnown(pipelineHelper.getStreamAndOpFlags())) {
                    return opEvaluateParallel(pipelineHelper, spliterator, Nodes.castingArray()).spliterator();
                }
                return new UnorderedWhileSpliterator.OfRef.Taking(pipelineHelper.wrapSpliterator(spliterator), false, predicate);
            }

            /* JADX WARN: Generic types in debug info not equals: j$.util.Spliterator != java.util.Spliterator<P_IN> */
            /* JADX WARN: Generic types in debug info not equals: j$.util.stream.PipelineHelper != java.util.stream.PipelineHelper<T> */
            @Override // j$.util.stream.ReferencePipeline.StatefulOp, p010j$.util.stream.AbstractPipeline
            <P_IN> Node<T> opEvaluateParallel(PipelineHelper<T> pipelineHelper, Spliterator<P_IN> spliterator, IntFunction<T[]> generator) {
                return (Node) new TakeWhileTask(this, pipelineHelper, spliterator, generator).invoke();
            }

            /* JADX WARN: Generic types in debug info not equals: j$.util.stream.Sink != java.util.stream.Sink<T> */
            @Override // p010j$.util.stream.AbstractPipeline
            Sink<T> opWrapSink(int flags, Sink<T> sink) {
                return new Sink.ChainedReference<T, T>(sink) { // from class: j$.util.stream.WhileOps.1.1
                    boolean take = true;

                    @Override // j$.util.stream.Sink.ChainedReference, p010j$.util.stream.Sink
                    public void begin(long size) {
                        this.downstream.begin(-1L);
                    }

                    @Override // java.util.function.Consumer
                    public void accept(T t) {
                        if (this.take) {
                            boolean test = predicate.test(t);
                            this.take = test;
                            if (test) {
                                this.downstream.accept(t);
                            }
                        }
                    }

                    @Override // j$.util.stream.Sink.ChainedReference, p010j$.util.stream.Sink
                    public boolean cancellationRequested() {
                        return !this.take || this.downstream.cancellationRequested();
                    }
                };
            }
        };
    }

    /* renamed from: j$.util.stream.WhileOps$2 */
    /* loaded from: classes18.dex */
    class C27232 extends IntPipeline.StatefulOp<Integer> {
        final /* synthetic */ IntPredicate val$predicate;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.AbstractPipeline != java.util.stream.AbstractPipeline<?, java.lang.Integer, ?> */
        C27232(AbstractPipeline abstractPipeline, StreamShape inputShape, int opFlags, IntPredicate intPredicate) {
            super(abstractPipeline, inputShape, opFlags);
            this.val$predicate = intPredicate;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.Spliterator != java.util.Spliterator<P_IN> */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.PipelineHelper != java.util.stream.PipelineHelper<java.lang.Integer> */
        @Override // p010j$.util.stream.AbstractPipeline
        <P_IN> Spliterator<Integer> opEvaluateParallelLazy(PipelineHelper<Integer> pipelineHelper, Spliterator<P_IN> spliterator) {
            if (StreamOpFlag.ORDERED.isKnown(pipelineHelper.getStreamAndOpFlags())) {
                return opEvaluateParallel(pipelineHelper, spliterator, new IntFunction() { // from class: j$.util.stream.WhileOps$2$$ExternalSyntheticLambda0
                    @Override // java.util.function.IntFunction
                    public final Object apply(int i) {
                        return WhileOps.C27232.lambda$opEvaluateParallelLazy$0(i);
                    }
                }).spliterator();
            }
            return new UnorderedWhileSpliterator.OfInt.Taking((Spliterator.OfInt) pipelineHelper.wrapSpliterator(spliterator), false, this.val$predicate);
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        public static /* synthetic */ Integer[] lambda$opEvaluateParallelLazy$0(int x$0) {
            return new Integer[x$0];
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.Spliterator != java.util.Spliterator<P_IN> */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.PipelineHelper != java.util.stream.PipelineHelper<java.lang.Integer> */
        @Override // j$.util.stream.IntPipeline.StatefulOp, p010j$.util.stream.AbstractPipeline
        <P_IN> Node<Integer> opEvaluateParallel(PipelineHelper<Integer> pipelineHelper, Spliterator<P_IN> spliterator, IntFunction<Integer[]> generator) {
            return (Node) new TakeWhileTask(this, pipelineHelper, spliterator, generator).invoke();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.Sink != java.util.stream.Sink<java.lang.Integer> */
        @Override // p010j$.util.stream.AbstractPipeline
        Sink<Integer> opWrapSink(int flags, Sink<Integer> sink) {
            return new Sink.ChainedInt<Integer>(sink) { // from class: j$.util.stream.WhileOps.2.1
                boolean take = true;

                @Override // j$.util.stream.Sink.ChainedInt, p010j$.util.stream.Sink
                public void begin(long size) {
                    this.downstream.begin(-1L);
                }

                @Override // j$.util.stream.Sink.OfInt, p010j$.util.stream.Sink
                public void accept(int t) {
                    if (this.take) {
                        boolean test = C27232.this.val$predicate.test(t);
                        this.take = test;
                        if (test) {
                            this.downstream.accept(t);
                        }
                    }
                }

                @Override // j$.util.stream.Sink.ChainedInt, p010j$.util.stream.Sink
                public boolean cancellationRequested() {
                    return !this.take || this.downstream.cancellationRequested();
                }
            };
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* JADX WARN: Generic types in debug info not equals: j$.util.stream.AbstractPipeline != java.util.stream.AbstractPipeline<?, java.lang.Integer, ?> */
    public static IntStream makeTakeWhileInt(AbstractPipeline<?, Integer, ?> abstractPipeline, IntPredicate predicate) {
        Objects.requireNonNull(predicate);
        return new C27232(abstractPipeline, StreamShape.INT_VALUE, TAKE_FLAGS, predicate);
    }

    /* renamed from: j$.util.stream.WhileOps$3 */
    /* loaded from: classes18.dex */
    class C27243 extends LongPipeline.StatefulOp<Long> {
        final /* synthetic */ LongPredicate val$predicate;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.AbstractPipeline != java.util.stream.AbstractPipeline<?, java.lang.Long, ?> */
        C27243(AbstractPipeline abstractPipeline, StreamShape inputShape, int opFlags, LongPredicate longPredicate) {
            super(abstractPipeline, inputShape, opFlags);
            this.val$predicate = longPredicate;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.Spliterator != java.util.Spliterator<P_IN> */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.PipelineHelper != java.util.stream.PipelineHelper<java.lang.Long> */
        @Override // p010j$.util.stream.AbstractPipeline
        <P_IN> Spliterator<Long> opEvaluateParallelLazy(PipelineHelper<Long> pipelineHelper, Spliterator<P_IN> spliterator) {
            if (StreamOpFlag.ORDERED.isKnown(pipelineHelper.getStreamAndOpFlags())) {
                return opEvaluateParallel(pipelineHelper, spliterator, new IntFunction() { // from class: j$.util.stream.WhileOps$3$$ExternalSyntheticLambda0
                    @Override // java.util.function.IntFunction
                    public final Object apply(int i) {
                        return WhileOps.C27243.lambda$opEvaluateParallelLazy$0(i);
                    }
                }).spliterator();
            }
            return new UnorderedWhileSpliterator.OfLong.Taking((Spliterator.OfLong) pipelineHelper.wrapSpliterator(spliterator), false, this.val$predicate);
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        public static /* synthetic */ Long[] lambda$opEvaluateParallelLazy$0(int x$0) {
            return new Long[x$0];
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.Spliterator != java.util.Spliterator<P_IN> */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.PipelineHelper != java.util.stream.PipelineHelper<java.lang.Long> */
        @Override // j$.util.stream.LongPipeline.StatefulOp, p010j$.util.stream.AbstractPipeline
        <P_IN> Node<Long> opEvaluateParallel(PipelineHelper<Long> pipelineHelper, Spliterator<P_IN> spliterator, IntFunction<Long[]> generator) {
            return (Node) new TakeWhileTask(this, pipelineHelper, spliterator, generator).invoke();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.Sink != java.util.stream.Sink<java.lang.Long> */
        @Override // p010j$.util.stream.AbstractPipeline
        Sink<Long> opWrapSink(int flags, Sink<Long> sink) {
            return new Sink.ChainedLong<Long>(sink) { // from class: j$.util.stream.WhileOps.3.1
                boolean take = true;

                @Override // j$.util.stream.Sink.ChainedLong, p010j$.util.stream.Sink
                public void begin(long size) {
                    this.downstream.begin(-1L);
                }

                @Override // j$.util.stream.Sink.OfLong, p010j$.util.stream.Sink
                public void accept(long t) {
                    if (this.take) {
                        boolean test = C27243.this.val$predicate.test(t);
                        this.take = test;
                        if (test) {
                            this.downstream.accept(t);
                        }
                    }
                }

                @Override // j$.util.stream.Sink.ChainedLong, p010j$.util.stream.Sink
                public boolean cancellationRequested() {
                    return !this.take || this.downstream.cancellationRequested();
                }
            };
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* JADX WARN: Generic types in debug info not equals: j$.util.stream.AbstractPipeline != java.util.stream.AbstractPipeline<?, java.lang.Long, ?> */
    public static LongStream makeTakeWhileLong(AbstractPipeline<?, Long, ?> abstractPipeline, LongPredicate predicate) {
        Objects.requireNonNull(predicate);
        return new C27243(abstractPipeline, StreamShape.LONG_VALUE, TAKE_FLAGS, predicate);
    }

    /* renamed from: j$.util.stream.WhileOps$4 */
    /* loaded from: classes18.dex */
    class C27254 extends DoublePipeline.StatefulOp<Double> {
        final /* synthetic */ DoublePredicate val$predicate;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.AbstractPipeline != java.util.stream.AbstractPipeline<?, java.lang.Double, ?> */
        C27254(AbstractPipeline abstractPipeline, StreamShape inputShape, int opFlags, DoublePredicate doublePredicate) {
            super(abstractPipeline, inputShape, opFlags);
            this.val$predicate = doublePredicate;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.Spliterator != java.util.Spliterator<P_IN> */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.PipelineHelper != java.util.stream.PipelineHelper<java.lang.Double> */
        @Override // p010j$.util.stream.AbstractPipeline
        <P_IN> Spliterator<Double> opEvaluateParallelLazy(PipelineHelper<Double> pipelineHelper, Spliterator<P_IN> spliterator) {
            if (StreamOpFlag.ORDERED.isKnown(pipelineHelper.getStreamAndOpFlags())) {
                return opEvaluateParallel(pipelineHelper, spliterator, new IntFunction() { // from class: j$.util.stream.WhileOps$4$$ExternalSyntheticLambda0
                    @Override // java.util.function.IntFunction
                    public final Object apply(int i) {
                        return WhileOps.C27254.lambda$opEvaluateParallelLazy$0(i);
                    }
                }).spliterator();
            }
            return new UnorderedWhileSpliterator.OfDouble.Taking((Spliterator.OfDouble) pipelineHelper.wrapSpliterator(spliterator), false, this.val$predicate);
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        public static /* synthetic */ Double[] lambda$opEvaluateParallelLazy$0(int x$0) {
            return new Double[x$0];
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.Spliterator != java.util.Spliterator<P_IN> */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.PipelineHelper != java.util.stream.PipelineHelper<java.lang.Double> */
        @Override // j$.util.stream.DoublePipeline.StatefulOp, p010j$.util.stream.AbstractPipeline
        <P_IN> Node<Double> opEvaluateParallel(PipelineHelper<Double> pipelineHelper, Spliterator<P_IN> spliterator, IntFunction<Double[]> generator) {
            return (Node) new TakeWhileTask(this, pipelineHelper, spliterator, generator).invoke();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.Sink != java.util.stream.Sink<java.lang.Double> */
        @Override // p010j$.util.stream.AbstractPipeline
        Sink<Double> opWrapSink(int flags, Sink<Double> sink) {
            return new Sink.ChainedDouble<Double>(sink) { // from class: j$.util.stream.WhileOps.4.1
                boolean take = true;

                @Override // j$.util.stream.Sink.ChainedDouble, p010j$.util.stream.Sink
                public void begin(long size) {
                    this.downstream.begin(-1L);
                }

                @Override // j$.util.stream.Sink.OfDouble, p010j$.util.stream.Sink, java.util.function.DoubleConsumer
                public void accept(double t) {
                    if (this.take) {
                        boolean test = C27254.this.val$predicate.test(t);
                        this.take = test;
                        if (test) {
                            this.downstream.accept(t);
                        }
                    }
                }

                @Override // j$.util.stream.Sink.ChainedDouble, p010j$.util.stream.Sink
                public boolean cancellationRequested() {
                    return !this.take || this.downstream.cancellationRequested();
                }
            };
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* JADX WARN: Generic types in debug info not equals: j$.util.stream.AbstractPipeline != java.util.stream.AbstractPipeline<?, java.lang.Double, ?> */
    public static DoubleStream makeTakeWhileDouble(AbstractPipeline<?, Double, ?> abstractPipeline, DoublePredicate predicate) {
        Objects.requireNonNull(predicate);
        return new C27254(abstractPipeline, StreamShape.DOUBLE_VALUE, TAKE_FLAGS, predicate);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* JADX WARN: Generic types in debug info not equals: j$.util.stream.AbstractPipeline != java.util.stream.AbstractPipeline<?, T, ?> */
    public static <T> Stream<T> makeDropWhileRef(AbstractPipeline<?, T, ?> abstractPipeline, Predicate<? super T> predicate) {
        Objects.requireNonNull(predicate);
        return new C1Op(abstractPipeline, StreamShape.REFERENCE, DROP_FLAGS, predicate);
    }

    /* JADX INFO: Add missing generic type declarations: [T] */
    /* renamed from: j$.util.stream.WhileOps$1Op, reason: invalid class name */
    /* loaded from: classes18.dex */
    class C1Op<T> extends ReferencePipeline.StatefulOp<T, T> implements DropWhileOp<T> {
        final /* synthetic */ Predicate val$predicate;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.AbstractPipeline != java.util.stream.AbstractPipeline<?, T, ?> */
        /* JADX WARN: Multi-variable type inference failed */
        public C1Op(AbstractPipeline abstractPipeline, AbstractPipeline<?, T, ?> abstractPipeline2, StreamShape streamShape, int i) {
            super(abstractPipeline, abstractPipeline2, streamShape);
            this.val$predicate = i;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.Spliterator != java.util.Spliterator<P_IN> */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.PipelineHelper != java.util.stream.PipelineHelper<T> */
        @Override // p010j$.util.stream.AbstractPipeline
        <P_IN> Spliterator<T> opEvaluateParallelLazy(PipelineHelper<T> pipelineHelper, Spliterator<P_IN> spliterator) {
            if (StreamOpFlag.ORDERED.isKnown(pipelineHelper.getStreamAndOpFlags())) {
                return opEvaluateParallel(pipelineHelper, spliterator, Nodes.castingArray()).spliterator();
            }
            return new UnorderedWhileSpliterator.OfRef.Dropping(pipelineHelper.wrapSpliterator(spliterator), false, this.val$predicate);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.Spliterator != java.util.Spliterator<P_IN> */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.PipelineHelper != java.util.stream.PipelineHelper<T> */
        @Override // j$.util.stream.ReferencePipeline.StatefulOp, p010j$.util.stream.AbstractPipeline
        <P_IN> Node<T> opEvaluateParallel(PipelineHelper<T> pipelineHelper, Spliterator<P_IN> spliterator, IntFunction<T[]> generator) {
            return (Node) new DropWhileTask(this, pipelineHelper, spliterator, generator).invoke();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.Sink != java.util.stream.Sink<T> */
        @Override // p010j$.util.stream.AbstractPipeline
        Sink<T> opWrapSink(int flags, Sink<T> sink) {
            return opWrapSink((Sink) sink, false);
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* renamed from: j$.util.stream.WhileOps$1Op$1OpSink, reason: invalid class name */
        /* loaded from: classes18.dex */
        public class C1OpSink extends Sink.ChainedReference<T, T> implements DropWhileSink<T> {
            long dropCount;
            boolean take;
            final /* synthetic */ boolean val$retainAndCountDroppedElements;
            final /* synthetic */ Sink val$sink;

            /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
            C1OpSink(Sink sink, boolean z) {
                super(sink);
                this.val$sink = sink;
                this.val$retainAndCountDroppedElements = z;
            }

            @Override // java.util.function.Consumer
            public void accept(T t) {
                boolean z = true;
                if (!this.take) {
                    boolean z2 = !C1Op.this.val$predicate.test(t);
                    this.take = z2;
                    if (!z2) {
                        z = false;
                    }
                }
                boolean takeElement = z;
                if (this.val$retainAndCountDroppedElements && !takeElement) {
                    this.dropCount++;
                }
                if (this.val$retainAndCountDroppedElements || takeElement) {
                    this.downstream.accept(t);
                }
            }

            @Override // j$.util.stream.WhileOps.DropWhileSink
            public long getDropCount() {
                return this.dropCount;
            }
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.Sink != java.util.stream.Sink<T> */
        @Override // j$.util.stream.WhileOps.DropWhileOp
        public DropWhileSink<T> opWrapSink(Sink<T> sink, boolean retainAndCountDroppedElements) {
            return new C1OpSink(sink, retainAndCountDroppedElements);
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* JADX WARN: Generic types in debug info not equals: j$.util.stream.AbstractPipeline != java.util.stream.AbstractPipeline<?, java.lang.Integer, ?> */
    public static IntStream makeDropWhileInt(AbstractPipeline<?, Integer, ?> abstractPipeline, IntPredicate predicate) {
        Objects.requireNonNull(predicate);
        return new C2Op(abstractPipeline, StreamShape.INT_VALUE, DROP_FLAGS, predicate);
    }

    /* renamed from: j$.util.stream.WhileOps$2Op, reason: invalid class name */
    /* loaded from: classes18.dex */
    class C2Op extends IntPipeline.StatefulOp<Integer> implements DropWhileOp<Integer> {
        final /* synthetic */ IntPredicate val$predicate;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.AbstractPipeline != java.util.stream.AbstractPipeline<?, java.lang.Integer, ?> */
        /* JADX WARN: Multi-variable type inference failed */
        public C2Op(AbstractPipeline abstractPipeline, AbstractPipeline<?, Integer, ?> abstractPipeline2, StreamShape streamShape, int i) {
            super(abstractPipeline, abstractPipeline2, streamShape);
            this.val$predicate = i;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.Spliterator != java.util.Spliterator<P_IN> */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.PipelineHelper != java.util.stream.PipelineHelper<java.lang.Integer> */
        @Override // p010j$.util.stream.AbstractPipeline
        <P_IN> Spliterator<Integer> opEvaluateParallelLazy(PipelineHelper<Integer> pipelineHelper, Spliterator<P_IN> spliterator) {
            if (StreamOpFlag.ORDERED.isKnown(pipelineHelper.getStreamAndOpFlags())) {
                return opEvaluateParallel(pipelineHelper, spliterator, new IntFunction() { // from class: j$.util.stream.WhileOps$2Op$$ExternalSyntheticLambda0
                    @Override // java.util.function.IntFunction
                    public final Object apply(int i) {
                        return WhileOps.C2Op.lambda$opEvaluateParallelLazy$0(i);
                    }
                }).spliterator();
            }
            return new UnorderedWhileSpliterator.OfInt.Dropping((Spliterator.OfInt) pipelineHelper.wrapSpliterator(spliterator), false, this.val$predicate);
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        public static /* synthetic */ Integer[] lambda$opEvaluateParallelLazy$0(int x$0) {
            return new Integer[x$0];
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.Spliterator != java.util.Spliterator<P_IN> */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.PipelineHelper != java.util.stream.PipelineHelper<java.lang.Integer> */
        @Override // j$.util.stream.IntPipeline.StatefulOp, p010j$.util.stream.AbstractPipeline
        <P_IN> Node<Integer> opEvaluateParallel(PipelineHelper<Integer> pipelineHelper, Spliterator<P_IN> spliterator, IntFunction<Integer[]> generator) {
            return (Node) new DropWhileTask(this, pipelineHelper, spliterator, generator).invoke();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.Sink != java.util.stream.Sink<java.lang.Integer> */
        @Override // p010j$.util.stream.AbstractPipeline
        Sink<Integer> opWrapSink(int flags, Sink<Integer> sink) {
            return opWrapSink(sink, false);
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* renamed from: j$.util.stream.WhileOps$2Op$1OpSink, reason: invalid class name */
        /* loaded from: classes18.dex */
        public class C1OpSink extends Sink.ChainedInt<Integer> implements DropWhileSink<Integer> {
            long dropCount;
            boolean take;
            final /* synthetic */ boolean val$retainAndCountDroppedElements;
            final /* synthetic */ Sink val$sink;

            /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
            C1OpSink(Sink sink, boolean z) {
                super(sink);
                this.val$sink = sink;
                this.val$retainAndCountDroppedElements = z;
            }

            @Override // j$.util.stream.Sink.OfInt, p010j$.util.stream.Sink
            public void accept(int t) {
                boolean z = true;
                if (!this.take) {
                    boolean z2 = !C2Op.this.val$predicate.test(t);
                    this.take = z2;
                    if (!z2) {
                        z = false;
                    }
                }
                boolean takeElement = z;
                if (this.val$retainAndCountDroppedElements && !takeElement) {
                    this.dropCount++;
                }
                if (this.val$retainAndCountDroppedElements || takeElement) {
                    this.downstream.accept(t);
                }
            }

            @Override // j$.util.stream.WhileOps.DropWhileSink
            public long getDropCount() {
                return this.dropCount;
            }
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.Sink != java.util.stream.Sink<java.lang.Integer> */
        @Override // j$.util.stream.WhileOps.DropWhileOp
        public DropWhileSink<Integer> opWrapSink(Sink<Integer> sink, boolean retainAndCountDroppedElements) {
            return new C1OpSink(sink, retainAndCountDroppedElements);
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* JADX WARN: Generic types in debug info not equals: j$.util.stream.AbstractPipeline != java.util.stream.AbstractPipeline<?, java.lang.Long, ?> */
    public static LongStream makeDropWhileLong(AbstractPipeline<?, Long, ?> abstractPipeline, LongPredicate predicate) {
        Objects.requireNonNull(predicate);
        return new C3Op(abstractPipeline, StreamShape.LONG_VALUE, DROP_FLAGS, predicate);
    }

    /* renamed from: j$.util.stream.WhileOps$3Op, reason: invalid class name */
    /* loaded from: classes18.dex */
    class C3Op extends LongPipeline.StatefulOp<Long> implements DropWhileOp<Long> {
        final /* synthetic */ LongPredicate val$predicate;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.AbstractPipeline != java.util.stream.AbstractPipeline<?, java.lang.Long, ?> */
        /* JADX WARN: Multi-variable type inference failed */
        public C3Op(AbstractPipeline abstractPipeline, AbstractPipeline<?, Long, ?> abstractPipeline2, StreamShape streamShape, int i) {
            super(abstractPipeline, abstractPipeline2, streamShape);
            this.val$predicate = i;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.Spliterator != java.util.Spliterator<P_IN> */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.PipelineHelper != java.util.stream.PipelineHelper<java.lang.Long> */
        @Override // p010j$.util.stream.AbstractPipeline
        <P_IN> Spliterator<Long> opEvaluateParallelLazy(PipelineHelper<Long> pipelineHelper, Spliterator<P_IN> spliterator) {
            if (StreamOpFlag.ORDERED.isKnown(pipelineHelper.getStreamAndOpFlags())) {
                return opEvaluateParallel(pipelineHelper, spliterator, new IntFunction() { // from class: j$.util.stream.WhileOps$3Op$$ExternalSyntheticLambda0
                    @Override // java.util.function.IntFunction
                    public final Object apply(int i) {
                        return WhileOps.C3Op.lambda$opEvaluateParallelLazy$0(i);
                    }
                }).spliterator();
            }
            return new UnorderedWhileSpliterator.OfLong.Dropping((Spliterator.OfLong) pipelineHelper.wrapSpliterator(spliterator), false, this.val$predicate);
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        public static /* synthetic */ Long[] lambda$opEvaluateParallelLazy$0(int x$0) {
            return new Long[x$0];
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.Spliterator != java.util.Spliterator<P_IN> */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.PipelineHelper != java.util.stream.PipelineHelper<java.lang.Long> */
        @Override // j$.util.stream.LongPipeline.StatefulOp, p010j$.util.stream.AbstractPipeline
        <P_IN> Node<Long> opEvaluateParallel(PipelineHelper<Long> pipelineHelper, Spliterator<P_IN> spliterator, IntFunction<Long[]> generator) {
            return (Node) new DropWhileTask(this, pipelineHelper, spliterator, generator).invoke();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.Sink != java.util.stream.Sink<java.lang.Long> */
        @Override // p010j$.util.stream.AbstractPipeline
        Sink<Long> opWrapSink(int flags, Sink<Long> sink) {
            return opWrapSink(sink, false);
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* renamed from: j$.util.stream.WhileOps$3Op$1OpSink, reason: invalid class name */
        /* loaded from: classes18.dex */
        public class C1OpSink extends Sink.ChainedLong<Long> implements DropWhileSink<Long> {
            long dropCount;
            boolean take;
            final /* synthetic */ boolean val$retainAndCountDroppedElements;
            final /* synthetic */ Sink val$sink;

            /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
            C1OpSink(Sink sink, boolean z) {
                super(sink);
                this.val$sink = sink;
                this.val$retainAndCountDroppedElements = z;
            }

            @Override // j$.util.stream.Sink.OfLong, p010j$.util.stream.Sink
            public void accept(long t) {
                boolean z = true;
                if (!this.take) {
                    boolean z2 = !C3Op.this.val$predicate.test(t);
                    this.take = z2;
                    if (!z2) {
                        z = false;
                    }
                }
                boolean takeElement = z;
                if (this.val$retainAndCountDroppedElements && !takeElement) {
                    this.dropCount++;
                }
                if (this.val$retainAndCountDroppedElements || takeElement) {
                    this.downstream.accept(t);
                }
            }

            @Override // j$.util.stream.WhileOps.DropWhileSink
            public long getDropCount() {
                return this.dropCount;
            }
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.Sink != java.util.stream.Sink<java.lang.Long> */
        @Override // j$.util.stream.WhileOps.DropWhileOp
        public DropWhileSink<Long> opWrapSink(Sink<Long> sink, boolean retainAndCountDroppedElements) {
            return new C1OpSink(sink, retainAndCountDroppedElements);
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* JADX WARN: Generic types in debug info not equals: j$.util.stream.AbstractPipeline != java.util.stream.AbstractPipeline<?, java.lang.Double, ?> */
    public static DoubleStream makeDropWhileDouble(AbstractPipeline<?, Double, ?> abstractPipeline, DoublePredicate predicate) {
        Objects.requireNonNull(predicate);
        return new C4Op(abstractPipeline, StreamShape.DOUBLE_VALUE, DROP_FLAGS, predicate);
    }

    /* renamed from: j$.util.stream.WhileOps$4Op, reason: invalid class name */
    /* loaded from: classes18.dex */
    class C4Op extends DoublePipeline.StatefulOp<Double> implements DropWhileOp<Double> {
        final /* synthetic */ DoublePredicate val$predicate;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.AbstractPipeline != java.util.stream.AbstractPipeline<?, java.lang.Double, ?> */
        /* JADX WARN: Multi-variable type inference failed */
        public C4Op(AbstractPipeline abstractPipeline, AbstractPipeline<?, Double, ?> abstractPipeline2, StreamShape streamShape, int i) {
            super(abstractPipeline, abstractPipeline2, streamShape);
            this.val$predicate = i;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.Spliterator != java.util.Spliterator<P_IN> */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.PipelineHelper != java.util.stream.PipelineHelper<java.lang.Double> */
        @Override // p010j$.util.stream.AbstractPipeline
        <P_IN> Spliterator<Double> opEvaluateParallelLazy(PipelineHelper<Double> pipelineHelper, Spliterator<P_IN> spliterator) {
            if (StreamOpFlag.ORDERED.isKnown(pipelineHelper.getStreamAndOpFlags())) {
                return opEvaluateParallel(pipelineHelper, spliterator, new IntFunction() { // from class: j$.util.stream.WhileOps$4Op$$ExternalSyntheticLambda0
                    @Override // java.util.function.IntFunction
                    public final Object apply(int i) {
                        return WhileOps.C4Op.lambda$opEvaluateParallelLazy$0(i);
                    }
                }).spliterator();
            }
            return new UnorderedWhileSpliterator.OfDouble.Dropping((Spliterator.OfDouble) pipelineHelper.wrapSpliterator(spliterator), false, this.val$predicate);
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        public static /* synthetic */ Double[] lambda$opEvaluateParallelLazy$0(int x$0) {
            return new Double[x$0];
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.Spliterator != java.util.Spliterator<P_IN> */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.PipelineHelper != java.util.stream.PipelineHelper<java.lang.Double> */
        @Override // j$.util.stream.DoublePipeline.StatefulOp, p010j$.util.stream.AbstractPipeline
        <P_IN> Node<Double> opEvaluateParallel(PipelineHelper<Double> pipelineHelper, Spliterator<P_IN> spliterator, IntFunction<Double[]> generator) {
            return (Node) new DropWhileTask(this, pipelineHelper, spliterator, generator).invoke();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.Sink != java.util.stream.Sink<java.lang.Double> */
        @Override // p010j$.util.stream.AbstractPipeline
        Sink<Double> opWrapSink(int flags, Sink<Double> sink) {
            return opWrapSink(sink, false);
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* renamed from: j$.util.stream.WhileOps$4Op$1OpSink, reason: invalid class name */
        /* loaded from: classes18.dex */
        public class C1OpSink extends Sink.ChainedDouble<Double> implements DropWhileSink<Double> {
            long dropCount;
            boolean take;
            final /* synthetic */ boolean val$retainAndCountDroppedElements;
            final /* synthetic */ Sink val$sink;

            /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
            C1OpSink(Sink sink, boolean z) {
                super(sink);
                this.val$sink = sink;
                this.val$retainAndCountDroppedElements = z;
            }

            @Override // j$.util.stream.Sink.OfDouble, p010j$.util.stream.Sink, java.util.function.DoubleConsumer
            public void accept(double t) {
                boolean z = true;
                if (!this.take) {
                    boolean z2 = !C4Op.this.val$predicate.test(t);
                    this.take = z2;
                    if (!z2) {
                        z = false;
                    }
                }
                boolean takeElement = z;
                if (this.val$retainAndCountDroppedElements && !takeElement) {
                    this.dropCount++;
                }
                if (this.val$retainAndCountDroppedElements || takeElement) {
                    this.downstream.accept(t);
                }
            }

            @Override // j$.util.stream.WhileOps.DropWhileSink
            public long getDropCount() {
                return this.dropCount;
            }
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.Sink != java.util.stream.Sink<java.lang.Double> */
        @Override // j$.util.stream.WhileOps.DropWhileOp
        public DropWhileSink<Double> opWrapSink(Sink<Double> sink, boolean retainAndCountDroppedElements) {
            return new C1OpSink(sink, retainAndCountDroppedElements);
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes18.dex */
    public static abstract class UnorderedWhileSpliterator<T, T_SPLITR extends Spliterator<T>> implements Spliterator<T> {
        static final int CANCEL_CHECK_COUNT = 63;
        final AtomicBoolean cancel;
        int count;
        final boolean noSplitting;

        /* renamed from: s */
        final T_SPLITR f840s;
        boolean takeOrDrop;

        @Override // p010j$.util.Spliterator
        public /* synthetic */ void forEachRemaining(Consumer consumer) {
            Spliterator.CC.$default$forEachRemaining(this, consumer);
        }

        @Override // p010j$.util.Spliterator
        public /* synthetic */ boolean hasCharacteristics(int i) {
            return Spliterator.CC.$default$hasCharacteristics(this, i);
        }

        abstract T_SPLITR makeSpliterator(T_SPLITR t_splitr);

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.WhileOps$UnorderedWhileSpliterator != java.util.stream.WhileOps$UnorderedWhileSpliterator<T, T_SPLITR extends j$.util.Spliterator<T>> */
        UnorderedWhileSpliterator(T_SPLITR s, boolean noSplitting) {
            this.takeOrDrop = true;
            this.f840s = s;
            this.noSplitting = noSplitting;
            this.cancel = new AtomicBoolean();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.WhileOps$UnorderedWhileSpliterator != java.util.stream.WhileOps$UnorderedWhileSpliterator<T, T_SPLITR extends j$.util.Spliterator<T>> */
        UnorderedWhileSpliterator(T_SPLITR s, UnorderedWhileSpliterator<T, T_SPLITR> unorderedWhileSpliterator) {
            this.takeOrDrop = true;
            this.f840s = s;
            this.noSplitting = unorderedWhileSpliterator.noSplitting;
            this.cancel = unorderedWhileSpliterator.cancel;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.WhileOps$UnorderedWhileSpliterator != java.util.stream.WhileOps$UnorderedWhileSpliterator<T, T_SPLITR extends j$.util.Spliterator<T>> */
        @Override // p010j$.util.Spliterator
        public long estimateSize() {
            return this.f840s.estimateSize();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.WhileOps$UnorderedWhileSpliterator != java.util.stream.WhileOps$UnorderedWhileSpliterator<T, T_SPLITR extends j$.util.Spliterator<T>> */
        @Override // p010j$.util.Spliterator
        public int characteristics() {
            return this.f840s.characteristics() & (-16449);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.WhileOps$UnorderedWhileSpliterator != java.util.stream.WhileOps$UnorderedWhileSpliterator<T, T_SPLITR extends j$.util.Spliterator<T>> */
        @Override // p010j$.util.Spliterator
        public long getExactSizeIfKnown() {
            return -1L;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.WhileOps$UnorderedWhileSpliterator != java.util.stream.WhileOps$UnorderedWhileSpliterator<T, T_SPLITR extends j$.util.Spliterator<T>> */
        @Override // p010j$.util.Spliterator
        public Comparator<? super T> getComparator() {
            return this.f840s.getComparator();
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.WhileOps$UnorderedWhileSpliterator != java.util.stream.WhileOps$UnorderedWhileSpliterator<T, T_SPLITR extends j$.util.Spliterator<T>> */
        /* JADX WARN: Multi-variable type inference failed */
        @Override // p010j$.util.Spliterator
        public T_SPLITR trySplit() {
            Spliterator<T> trySplit = this.noSplitting ? null : this.f840s.trySplit();
            if (trySplit != null) {
                return (T_SPLITR) makeSpliterator(trySplit);
            }
            return null;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.WhileOps$UnorderedWhileSpliterator != java.util.stream.WhileOps$UnorderedWhileSpliterator<T, T_SPLITR extends j$.util.Spliterator<T>> */
        boolean checkCancelOnCount() {
            return (this.count == 0 && this.cancel.get()) ? false : true;
        }

        /* loaded from: classes18.dex */
        static abstract class OfRef<T> extends UnorderedWhileSpliterator<T, Spliterator<T>> implements Consumer<T> {

            /* renamed from: p */
            final Predicate<? super T> f847p;

            /* renamed from: t */
            T f848t;

            @Override // java.util.function.Consumer
            public /* synthetic */ Consumer andThen(Consumer consumer) {
                return Consumer$CC.$default$andThen(this, consumer);
            }

            /* JADX WARN: Generic types in debug info not equals: j$.util.Spliterator != java.util.Spliterator<T> */
            /* JADX WARN: Generic types in debug info not equals: j$.util.stream.WhileOps$UnorderedWhileSpliterator$OfRef != java.util.stream.WhileOps$UnorderedWhileSpliterator$OfRef<T> */
            OfRef(Spliterator<T> spliterator, boolean noSplitting, Predicate<? super T> p) {
                super(spliterator, noSplitting);
                this.f847p = p;
            }

            /* JADX WARN: Generic types in debug info not equals: j$.util.Spliterator != java.util.Spliterator<T> */
            /* JADX WARN: Generic types in debug info not equals: j$.util.stream.WhileOps$UnorderedWhileSpliterator$OfRef != java.util.stream.WhileOps$UnorderedWhileSpliterator$OfRef<T> */
            OfRef(Spliterator<T> spliterator, OfRef<T> ofRef) {
                super(spliterator, ofRef);
                this.f847p = ofRef.f847p;
            }

            /* JADX WARN: Generic types in debug info not equals: j$.util.stream.WhileOps$UnorderedWhileSpliterator$OfRef != java.util.stream.WhileOps$UnorderedWhileSpliterator$OfRef<T> */
            @Override // java.util.function.Consumer
            public void accept(T t) {
                this.count = (this.count + 1) & 63;
                this.f848t = t;
            }

            /* loaded from: classes18.dex */
            static final class Taking<T> extends OfRef<T> {
                /* JADX INFO: Access modifiers changed from: package-private */
                /* JADX WARN: Generic types in debug info not equals: j$.util.Spliterator != java.util.Spliterator<T> */
                /* JADX WARN: Generic types in debug info not equals: j$.util.stream.WhileOps$UnorderedWhileSpliterator$OfRef$Taking != java.util.stream.WhileOps$UnorderedWhileSpliterator$OfRef$Taking<T> */
                public Taking(Spliterator<T> spliterator, boolean noSplitting, Predicate<? super T> p) {
                    super(spliterator, noSplitting, p);
                }

                /* JADX WARN: Generic types in debug info not equals: j$.util.Spliterator != java.util.Spliterator<T> */
                /* JADX WARN: Generic types in debug info not equals: j$.util.stream.WhileOps$UnorderedWhileSpliterator$OfRef$Taking != java.util.stream.WhileOps$UnorderedWhileSpliterator$OfRef$Taking<T> */
                Taking(Spliterator<T> spliterator, Taking<T> taking) {
                    super(spliterator, taking);
                }

                /* JADX WARN: Generic types in debug info not equals: j$.util.stream.WhileOps$UnorderedWhileSpliterator$OfRef$Taking != java.util.stream.WhileOps$UnorderedWhileSpliterator$OfRef$Taking<T> */
                @Override // p010j$.util.Spliterator
                public boolean tryAdvance(Consumer<? super T> consumer) {
                    boolean z = true;
                    if (this.takeOrDrop && checkCancelOnCount() && this.f840s.tryAdvance(this)) {
                        boolean test = this.f847p.test(this.f848t);
                        z = test;
                        if (test) {
                            consumer.accept(this.f848t);
                            return true;
                        }
                    }
                    this.takeOrDrop = false;
                    if (!z) {
                        this.cancel.set(true);
                    }
                    return false;
                }

                /* JADX WARN: Generic types in debug info not equals: j$.util.stream.WhileOps$UnorderedWhileSpliterator$OfRef$Taking != java.util.stream.WhileOps$UnorderedWhileSpliterator$OfRef$Taking<T> */
                @Override // j$.util.stream.WhileOps.UnorderedWhileSpliterator, p010j$.util.Spliterator
                public Spliterator<T> trySplit() {
                    if (this.cancel.get()) {
                        return null;
                    }
                    return super.trySplit();
                }

                /* JADX WARN: Generic types in debug info not equals: j$.util.Spliterator != java.util.Spliterator<T> */
                /* JADX WARN: Generic types in debug info not equals: j$.util.stream.WhileOps$UnorderedWhileSpliterator$OfRef$Taking != java.util.stream.WhileOps$UnorderedWhileSpliterator$OfRef$Taking<T> */
                @Override // j$.util.stream.WhileOps.UnorderedWhileSpliterator
                Spliterator<T> makeSpliterator(Spliterator<T> spliterator) {
                    return new Taking(spliterator, this);
                }
            }

            /* loaded from: classes18.dex */
            static final class Dropping<T> extends OfRef<T> {
                /* JADX INFO: Access modifiers changed from: package-private */
                /* JADX WARN: Generic types in debug info not equals: j$.util.Spliterator != java.util.Spliterator<T> */
                /* JADX WARN: Generic types in debug info not equals: j$.util.stream.WhileOps$UnorderedWhileSpliterator$OfRef$Dropping != java.util.stream.WhileOps$UnorderedWhileSpliterator$OfRef$Dropping<T> */
                public Dropping(Spliterator<T> spliterator, boolean noSplitting, Predicate<? super T> p) {
                    super(spliterator, noSplitting, p);
                }

                /* JADX WARN: Generic types in debug info not equals: j$.util.Spliterator != java.util.Spliterator<T> */
                /* JADX WARN: Generic types in debug info not equals: j$.util.stream.WhileOps$UnorderedWhileSpliterator$OfRef$Dropping != java.util.stream.WhileOps$UnorderedWhileSpliterator$OfRef$Dropping<T> */
                Dropping(Spliterator<T> spliterator, Dropping<T> dropping) {
                    super(spliterator, dropping);
                }

                /* JADX WARN: Code restructure failed: missing block: B:13:0x0025, code lost:
                
                    if (r0 == false) goto L15;
                 */
                /* JADX WARN: Code restructure failed: missing block: B:14:0x0027, code lost:
                
                    r4.cancel.set(true);
                 */
                /* JADX WARN: Code restructure failed: missing block: B:15:0x002d, code lost:
                
                    r5.accept(r4.f848t);
                 */
                /* JADX WARN: Generic types in debug info not equals: j$.util.stream.WhileOps$UnorderedWhileSpliterator$OfRef$Dropping != java.util.stream.WhileOps$UnorderedWhileSpliterator$OfRef$Dropping<T> */
                @Override // p010j$.util.Spliterator
                /*
                    Code decompiled incorrectly, please refer to instructions dump.
                    To view partially-correct add '--show-bad-code' argument
                */
                public boolean tryAdvance(java.util.function.Consumer<? super T> r5) {
                    /*
                        r4 = this;
                        boolean r0 = r4.takeOrDrop
                        if (r0 == 0) goto L33
                        r0 = 0
                        r4.takeOrDrop = r0
                        r0 = 0
                    L8:
                        T_SPLITR extends j$.util.Spliterator<T> r1 = r4.f840s
                        boolean r1 = r1.tryAdvance(r4)
                        r2 = r1
                        if (r1 == 0) goto L23
                        boolean r1 = r4.checkCancelOnCount()
                        if (r1 == 0) goto L23
                        java.util.function.Predicate<? super T> r1 = r4.f847p
                        T r3 = r4.f848t
                        boolean r1 = r1.test(r3)
                        if (r1 == 0) goto L23
                        r0 = 1
                        goto L8
                    L23:
                        if (r2 == 0) goto L32
                        if (r0 == 0) goto L2d
                        java.util.concurrent.atomic.AtomicBoolean r1 = r4.cancel
                        r3 = 1
                        r1.set(r3)
                    L2d:
                        T r1 = r4.f848t
                        r5.accept(r1)
                    L32:
                        return r2
                    L33:
                        T_SPLITR extends j$.util.Spliterator<T> r0 = r4.f840s
                        boolean r0 = r0.tryAdvance(r5)
                        return r0
                    */
                    throw new UnsupportedOperationException("Method not decompiled: j$.util.stream.WhileOps.UnorderedWhileSpliterator.OfRef.Dropping.tryAdvance(java.util.function.Consumer):boolean");
                }

                /* JADX WARN: Generic types in debug info not equals: j$.util.Spliterator != java.util.Spliterator<T> */
                /* JADX WARN: Generic types in debug info not equals: j$.util.stream.WhileOps$UnorderedWhileSpliterator$OfRef$Dropping != java.util.stream.WhileOps$UnorderedWhileSpliterator$OfRef$Dropping<T> */
                @Override // j$.util.stream.WhileOps.UnorderedWhileSpliterator
                Spliterator<T> makeSpliterator(Spliterator<T> spliterator) {
                    return new Dropping(spliterator, this);
                }
            }
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* loaded from: classes18.dex */
        public static abstract class OfInt extends UnorderedWhileSpliterator<Integer, Spliterator.OfInt> implements IntConsumer, Spliterator.OfInt {

            /* renamed from: p */
            final IntPredicate f843p;

            /* renamed from: t */
            int f844t;

            @Override // java.util.function.IntConsumer
            public /* synthetic */ IntConsumer andThen(IntConsumer intConsumer) {
                return IntConsumer$CC.$default$andThen(this, intConsumer);
            }

            @Override // j$.util.Spliterator.OfPrimitive
            public /* bridge */ /* synthetic */ void forEachRemaining(IntConsumer intConsumer) {
                forEachRemaining((IntConsumer) intConsumer);
            }

            @Override // j$.util.stream.WhileOps.UnorderedWhileSpliterator, p010j$.util.Spliterator
            public /* synthetic */ void forEachRemaining(Consumer consumer) {
                Spliterator.OfInt.CC.$default$forEachRemaining((Spliterator.OfInt) this, consumer);
            }

            @Override // j$.util.Spliterator.OfInt
            public /* synthetic */ void forEachRemaining(IntConsumer intConsumer) {
                Spliterator.OfInt.CC.$default$forEachRemaining((Spliterator.OfInt) this, intConsumer);
            }

            @Override // j$.util.Spliterator.OfPrimitive
            public /* bridge */ /* synthetic */ boolean tryAdvance(IntConsumer intConsumer) {
                boolean tryAdvance;
                tryAdvance = tryAdvance((IntConsumer) intConsumer);
                return tryAdvance;
            }

            @Override // p010j$.util.Spliterator
            public /* synthetic */ boolean tryAdvance(Consumer consumer) {
                return Spliterator.OfInt.CC.$default$tryAdvance((Spliterator.OfInt) this, consumer);
            }

            @Override // j$.util.stream.WhileOps.UnorderedWhileSpliterator, p010j$.util.Spliterator
            public /* bridge */ /* synthetic */ Spliterator.OfInt trySplit() {
                return (Spliterator.OfInt) super.trySplit();
            }

            @Override // j$.util.stream.WhileOps.UnorderedWhileSpliterator, p010j$.util.Spliterator
            public /* bridge */ /* synthetic */ Spliterator.OfPrimitive trySplit() {
                return (Spliterator.OfPrimitive) super.trySplit();
            }

            OfInt(Spliterator.OfInt s, boolean noSplitting, IntPredicate p) {
                super(s, noSplitting);
                this.f843p = p;
            }

            OfInt(Spliterator.OfInt s, OfInt parent) {
                super(s, parent);
                this.f843p = parent.f843p;
            }

            @Override // java.util.function.IntConsumer
            public void accept(int t) {
                this.count = (this.count + 1) & 63;
                this.f844t = t;
            }

            /* loaded from: classes18.dex */
            static final class Taking extends OfInt {
                /* JADX INFO: Access modifiers changed from: package-private */
                public Taking(Spliterator.OfInt s, boolean noSplitting, IntPredicate p) {
                    super(s, noSplitting, p);
                }

                Taking(Spliterator.OfInt s, OfInt parent) {
                    super(s, parent);
                }

                @Override // j$.util.stream.WhileOps.UnorderedWhileSpliterator.OfInt, j$.util.Spliterator.OfPrimitive
                public boolean tryAdvance(IntConsumer action) {
                    boolean test = true;
                    if (this.takeOrDrop && checkCancelOnCount() && ((Spliterator.OfInt) this.f840s).tryAdvance((IntConsumer) this)) {
                        boolean test2 = this.f843p.test(this.f844t);
                        test = test2;
                        if (test2) {
                            action.accept(this.f844t);
                            return true;
                        }
                    }
                    this.takeOrDrop = false;
                    if (!test) {
                        this.cancel.set(true);
                    }
                    return false;
                }

                @Override // j$.util.stream.WhileOps.UnorderedWhileSpliterator, p010j$.util.Spliterator
                public Spliterator.OfInt trySplit() {
                    if (this.cancel.get()) {
                        return null;
                    }
                    return (Spliterator.OfInt) super.trySplit();
                }

                /* JADX INFO: Access modifiers changed from: package-private */
                @Override // j$.util.stream.WhileOps.UnorderedWhileSpliterator
                public Spliterator.OfInt makeSpliterator(Spliterator.OfInt s) {
                    return new Taking(s, this);
                }
            }

            /* loaded from: classes18.dex */
            static final class Dropping extends OfInt {
                @Override // j$.util.stream.WhileOps.UnorderedWhileSpliterator.OfInt, j$.util.stream.WhileOps.UnorderedWhileSpliterator, p010j$.util.Spliterator
                public /* bridge */ /* synthetic */ Spliterator.OfInt trySplit() {
                    return (Spliterator.OfInt) super.trySplit();
                }

                @Override // j$.util.stream.WhileOps.UnorderedWhileSpliterator.OfInt, j$.util.stream.WhileOps.UnorderedWhileSpliterator, p010j$.util.Spliterator
                public /* bridge */ /* synthetic */ Spliterator.OfPrimitive trySplit() {
                    return (Spliterator.OfPrimitive) super.trySplit();
                }

                /* JADX INFO: Access modifiers changed from: package-private */
                public Dropping(Spliterator.OfInt s, boolean noSplitting, IntPredicate p) {
                    super(s, noSplitting, p);
                }

                Dropping(Spliterator.OfInt s, OfInt parent) {
                    super(s, parent);
                }

                /* JADX WARN: Code restructure failed: missing block: B:13:0x0027, code lost:
                
                    if (r0 == false) goto L15;
                 */
                /* JADX WARN: Code restructure failed: missing block: B:14:0x0029, code lost:
                
                    r4.cancel.set(true);
                 */
                /* JADX WARN: Code restructure failed: missing block: B:15:0x002f, code lost:
                
                    r5.accept(r4.f844t);
                 */
                @Override // j$.util.stream.WhileOps.UnorderedWhileSpliterator.OfInt, j$.util.Spliterator.OfPrimitive
                /*
                    Code decompiled incorrectly, please refer to instructions dump.
                    To view partially-correct add '--show-bad-code' argument
                */
                public boolean tryAdvance(java.util.function.IntConsumer r5) {
                    /*
                        r4 = this;
                        boolean r0 = r4.takeOrDrop
                        if (r0 == 0) goto L35
                        r0 = 0
                        r4.takeOrDrop = r0
                        r0 = 0
                    L8:
                        T_SPLITR extends j$.util.Spliterator<T> r1 = r4.f840s
                        j$.util.Spliterator$OfInt r1 = (j$.util.Spliterator.OfInt) r1
                        boolean r1 = r1.tryAdvance(r4)
                        r2 = r1
                        if (r1 == 0) goto L25
                        boolean r1 = r4.checkCancelOnCount()
                        if (r1 == 0) goto L25
                        java.util.function.IntPredicate r1 = r4.f843p
                        int r3 = r4.f844t
                        boolean r1 = r1.test(r3)
                        if (r1 == 0) goto L25
                        r0 = 1
                        goto L8
                    L25:
                        if (r2 == 0) goto L34
                        if (r0 == 0) goto L2f
                        java.util.concurrent.atomic.AtomicBoolean r1 = r4.cancel
                        r3 = 1
                        r1.set(r3)
                    L2f:
                        int r1 = r4.f844t
                        r5.accept(r1)
                    L34:
                        return r2
                    L35:
                        T_SPLITR extends j$.util.Spliterator<T> r0 = r4.f840s
                        j$.util.Spliterator$OfInt r0 = (j$.util.Spliterator.OfInt) r0
                        boolean r0 = r0.tryAdvance(r5)
                        return r0
                    */
                    throw new UnsupportedOperationException("Method not decompiled: j$.util.stream.WhileOps.UnorderedWhileSpliterator.OfInt.Dropping.tryAdvance(java.util.function.IntConsumer):boolean");
                }

                /* JADX INFO: Access modifiers changed from: package-private */
                @Override // j$.util.stream.WhileOps.UnorderedWhileSpliterator
                public Spliterator.OfInt makeSpliterator(Spliterator.OfInt s) {
                    return new Dropping(s, this);
                }
            }
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* loaded from: classes18.dex */
        public static abstract class OfLong extends UnorderedWhileSpliterator<Long, Spliterator.OfLong> implements LongConsumer, Spliterator.OfLong {

            /* renamed from: p */
            final LongPredicate f845p;

            /* renamed from: t */
            long f846t;

            @Override // java.util.function.LongConsumer
            public /* synthetic */ LongConsumer andThen(LongConsumer longConsumer) {
                return LongConsumer$CC.$default$andThen(this, longConsumer);
            }

            @Override // j$.util.Spliterator.OfPrimitive
            public /* bridge */ /* synthetic */ void forEachRemaining(LongConsumer longConsumer) {
                forEachRemaining((LongConsumer) longConsumer);
            }

            @Override // j$.util.stream.WhileOps.UnorderedWhileSpliterator, p010j$.util.Spliterator
            public /* synthetic */ void forEachRemaining(Consumer consumer) {
                Spliterator.OfLong.CC.$default$forEachRemaining((Spliterator.OfLong) this, consumer);
            }

            @Override // j$.util.Spliterator.OfLong
            public /* synthetic */ void forEachRemaining(LongConsumer longConsumer) {
                Spliterator.OfLong.CC.$default$forEachRemaining((Spliterator.OfLong) this, longConsumer);
            }

            @Override // j$.util.Spliterator.OfPrimitive
            public /* bridge */ /* synthetic */ boolean tryAdvance(LongConsumer longConsumer) {
                boolean tryAdvance;
                tryAdvance = tryAdvance((LongConsumer) longConsumer);
                return tryAdvance;
            }

            @Override // p010j$.util.Spliterator
            public /* synthetic */ boolean tryAdvance(Consumer consumer) {
                return Spliterator.OfLong.CC.$default$tryAdvance((Spliterator.OfLong) this, consumer);
            }

            @Override // j$.util.stream.WhileOps.UnorderedWhileSpliterator, p010j$.util.Spliterator
            public /* bridge */ /* synthetic */ Spliterator.OfLong trySplit() {
                return (Spliterator.OfLong) super.trySplit();
            }

            @Override // j$.util.stream.WhileOps.UnorderedWhileSpliterator, p010j$.util.Spliterator
            public /* bridge */ /* synthetic */ Spliterator.OfPrimitive trySplit() {
                return (Spliterator.OfPrimitive) super.trySplit();
            }

            OfLong(Spliterator.OfLong s, boolean noSplitting, LongPredicate p) {
                super(s, noSplitting);
                this.f845p = p;
            }

            OfLong(Spliterator.OfLong s, OfLong parent) {
                super(s, parent);
                this.f845p = parent.f845p;
            }

            @Override // java.util.function.LongConsumer
            public void accept(long t) {
                this.count = (this.count + 1) & 63;
                this.f846t = t;
            }

            /* loaded from: classes18.dex */
            static final class Taking extends OfLong {
                /* JADX INFO: Access modifiers changed from: package-private */
                public Taking(Spliterator.OfLong s, boolean noSplitting, LongPredicate p) {
                    super(s, noSplitting, p);
                }

                Taking(Spliterator.OfLong s, OfLong parent) {
                    super(s, parent);
                }

                @Override // j$.util.stream.WhileOps.UnorderedWhileSpliterator.OfLong, j$.util.Spliterator.OfPrimitive
                public boolean tryAdvance(LongConsumer action) {
                    boolean test = true;
                    if (this.takeOrDrop && checkCancelOnCount() && ((Spliterator.OfLong) this.f840s).tryAdvance((LongConsumer) this)) {
                        boolean test2 = this.f845p.test(this.f846t);
                        test = test2;
                        if (test2) {
                            action.accept(this.f846t);
                            return true;
                        }
                    }
                    this.takeOrDrop = false;
                    if (!test) {
                        this.cancel.set(true);
                    }
                    return false;
                }

                @Override // j$.util.stream.WhileOps.UnorderedWhileSpliterator, p010j$.util.Spliterator
                public Spliterator.OfLong trySplit() {
                    if (this.cancel.get()) {
                        return null;
                    }
                    return (Spliterator.OfLong) super.trySplit();
                }

                /* JADX INFO: Access modifiers changed from: package-private */
                @Override // j$.util.stream.WhileOps.UnorderedWhileSpliterator
                public Spliterator.OfLong makeSpliterator(Spliterator.OfLong s) {
                    return new Taking(s, this);
                }
            }

            /* loaded from: classes18.dex */
            static final class Dropping extends OfLong {
                @Override // j$.util.stream.WhileOps.UnorderedWhileSpliterator.OfLong, j$.util.stream.WhileOps.UnorderedWhileSpliterator, p010j$.util.Spliterator
                public /* bridge */ /* synthetic */ Spliterator.OfLong trySplit() {
                    return (Spliterator.OfLong) super.trySplit();
                }

                @Override // j$.util.stream.WhileOps.UnorderedWhileSpliterator.OfLong, j$.util.stream.WhileOps.UnorderedWhileSpliterator, p010j$.util.Spliterator
                public /* bridge */ /* synthetic */ Spliterator.OfPrimitive trySplit() {
                    return (Spliterator.OfPrimitive) super.trySplit();
                }

                /* JADX INFO: Access modifiers changed from: package-private */
                public Dropping(Spliterator.OfLong s, boolean noSplitting, LongPredicate p) {
                    super(s, noSplitting, p);
                }

                Dropping(Spliterator.OfLong s, OfLong parent) {
                    super(s, parent);
                }

                /* JADX WARN: Code restructure failed: missing block: B:13:0x0027, code lost:
                
                    if (r0 == false) goto L15;
                 */
                /* JADX WARN: Code restructure failed: missing block: B:14:0x0029, code lost:
                
                    r5.cancel.set(true);
                 */
                /* JADX WARN: Code restructure failed: missing block: B:15:0x002f, code lost:
                
                    r6.accept(r5.f846t);
                 */
                @Override // j$.util.stream.WhileOps.UnorderedWhileSpliterator.OfLong, j$.util.Spliterator.OfPrimitive
                /*
                    Code decompiled incorrectly, please refer to instructions dump.
                    To view partially-correct add '--show-bad-code' argument
                */
                public boolean tryAdvance(java.util.function.LongConsumer r6) {
                    /*
                        r5 = this;
                        boolean r0 = r5.takeOrDrop
                        if (r0 == 0) goto L35
                        r0 = 0
                        r5.takeOrDrop = r0
                        r0 = 0
                    L8:
                        T_SPLITR extends j$.util.Spliterator<T> r1 = r5.f840s
                        j$.util.Spliterator$OfLong r1 = (j$.util.Spliterator.OfLong) r1
                        boolean r1 = r1.tryAdvance(r5)
                        r2 = r1
                        if (r1 == 0) goto L25
                        boolean r1 = r5.checkCancelOnCount()
                        if (r1 == 0) goto L25
                        java.util.function.LongPredicate r1 = r5.f845p
                        long r3 = r5.f846t
                        boolean r1 = r1.test(r3)
                        if (r1 == 0) goto L25
                        r0 = 1
                        goto L8
                    L25:
                        if (r2 == 0) goto L34
                        if (r0 == 0) goto L2f
                        java.util.concurrent.atomic.AtomicBoolean r1 = r5.cancel
                        r3 = 1
                        r1.set(r3)
                    L2f:
                        long r3 = r5.f846t
                        r6.accept(r3)
                    L34:
                        return r2
                    L35:
                        T_SPLITR extends j$.util.Spliterator<T> r0 = r5.f840s
                        j$.util.Spliterator$OfLong r0 = (j$.util.Spliterator.OfLong) r0
                        boolean r0 = r0.tryAdvance(r6)
                        return r0
                    */
                    throw new UnsupportedOperationException("Method not decompiled: j$.util.stream.WhileOps.UnorderedWhileSpliterator.OfLong.Dropping.tryAdvance(java.util.function.LongConsumer):boolean");
                }

                /* JADX INFO: Access modifiers changed from: package-private */
                @Override // j$.util.stream.WhileOps.UnorderedWhileSpliterator
                public Spliterator.OfLong makeSpliterator(Spliterator.OfLong s) {
                    return new Dropping(s, this);
                }
            }
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* loaded from: classes18.dex */
        public static abstract class OfDouble extends UnorderedWhileSpliterator<Double, Spliterator.OfDouble> implements DoubleConsumer, Spliterator.OfDouble {

            /* renamed from: p */
            final DoublePredicate f841p;

            /* renamed from: t */
            double f842t;

            @Override // java.util.function.DoubleConsumer
            public /* synthetic */ DoubleConsumer andThen(DoubleConsumer doubleConsumer) {
                return DoubleConsumer$CC.$default$andThen(this, doubleConsumer);
            }

            @Override // j$.util.Spliterator.OfPrimitive
            public /* bridge */ /* synthetic */ void forEachRemaining(DoubleConsumer doubleConsumer) {
                forEachRemaining((DoubleConsumer) doubleConsumer);
            }

            @Override // j$.util.stream.WhileOps.UnorderedWhileSpliterator, p010j$.util.Spliterator
            public /* synthetic */ void forEachRemaining(Consumer consumer) {
                Spliterator.OfDouble.CC.$default$forEachRemaining((Spliterator.OfDouble) this, consumer);
            }

            @Override // j$.util.Spliterator.OfDouble
            public /* synthetic */ void forEachRemaining(DoubleConsumer doubleConsumer) {
                Spliterator.OfDouble.CC.$default$forEachRemaining((Spliterator.OfDouble) this, doubleConsumer);
            }

            @Override // j$.util.Spliterator.OfPrimitive
            public /* bridge */ /* synthetic */ boolean tryAdvance(DoubleConsumer doubleConsumer) {
                boolean tryAdvance;
                tryAdvance = tryAdvance((DoubleConsumer) doubleConsumer);
                return tryAdvance;
            }

            @Override // p010j$.util.Spliterator
            public /* synthetic */ boolean tryAdvance(Consumer consumer) {
                return Spliterator.OfDouble.CC.$default$tryAdvance((Spliterator.OfDouble) this, consumer);
            }

            @Override // j$.util.stream.WhileOps.UnorderedWhileSpliterator, p010j$.util.Spliterator
            public /* bridge */ /* synthetic */ Spliterator.OfDouble trySplit() {
                return (Spliterator.OfDouble) super.trySplit();
            }

            @Override // j$.util.stream.WhileOps.UnorderedWhileSpliterator, p010j$.util.Spliterator
            public /* bridge */ /* synthetic */ Spliterator.OfPrimitive trySplit() {
                return (Spliterator.OfPrimitive) super.trySplit();
            }

            OfDouble(Spliterator.OfDouble s, boolean noSplitting, DoublePredicate p) {
                super(s, noSplitting);
                this.f841p = p;
            }

            OfDouble(Spliterator.OfDouble s, OfDouble parent) {
                super(s, parent);
                this.f841p = parent.f841p;
            }

            @Override // java.util.function.DoubleConsumer
            public void accept(double t) {
                this.count = (this.count + 1) & 63;
                this.f842t = t;
            }

            /* loaded from: classes18.dex */
            static final class Taking extends OfDouble {
                /* JADX INFO: Access modifiers changed from: package-private */
                public Taking(Spliterator.OfDouble s, boolean noSplitting, DoublePredicate p) {
                    super(s, noSplitting, p);
                }

                Taking(Spliterator.OfDouble s, OfDouble parent) {
                    super(s, parent);
                }

                @Override // j$.util.stream.WhileOps.UnorderedWhileSpliterator.OfDouble, j$.util.Spliterator.OfPrimitive
                public boolean tryAdvance(DoubleConsumer action) {
                    boolean test = true;
                    if (this.takeOrDrop && checkCancelOnCount() && ((Spliterator.OfDouble) this.f840s).tryAdvance((DoubleConsumer) this)) {
                        boolean test2 = this.f841p.test(this.f842t);
                        test = test2;
                        if (test2) {
                            action.accept(this.f842t);
                            return true;
                        }
                    }
                    this.takeOrDrop = false;
                    if (!test) {
                        this.cancel.set(true);
                    }
                    return false;
                }

                @Override // j$.util.stream.WhileOps.UnorderedWhileSpliterator, p010j$.util.Spliterator
                public Spliterator.OfDouble trySplit() {
                    if (this.cancel.get()) {
                        return null;
                    }
                    return (Spliterator.OfDouble) super.trySplit();
                }

                /* JADX INFO: Access modifiers changed from: package-private */
                @Override // j$.util.stream.WhileOps.UnorderedWhileSpliterator
                public Spliterator.OfDouble makeSpliterator(Spliterator.OfDouble s) {
                    return new Taking(s, this);
                }
            }

            /* loaded from: classes18.dex */
            static final class Dropping extends OfDouble {
                @Override // j$.util.stream.WhileOps.UnorderedWhileSpliterator.OfDouble, j$.util.stream.WhileOps.UnorderedWhileSpliterator, p010j$.util.Spliterator
                public /* bridge */ /* synthetic */ Spliterator.OfDouble trySplit() {
                    return (Spliterator.OfDouble) super.trySplit();
                }

                @Override // j$.util.stream.WhileOps.UnorderedWhileSpliterator.OfDouble, j$.util.stream.WhileOps.UnorderedWhileSpliterator, p010j$.util.Spliterator
                public /* bridge */ /* synthetic */ Spliterator.OfPrimitive trySplit() {
                    return (Spliterator.OfPrimitive) super.trySplit();
                }

                /* JADX INFO: Access modifiers changed from: package-private */
                public Dropping(Spliterator.OfDouble s, boolean noSplitting, DoublePredicate p) {
                    super(s, noSplitting, p);
                }

                Dropping(Spliterator.OfDouble s, OfDouble parent) {
                    super(s, parent);
                }

                /* JADX WARN: Code restructure failed: missing block: B:13:0x0027, code lost:
                
                    if (r0 == false) goto L15;
                 */
                /* JADX WARN: Code restructure failed: missing block: B:14:0x0029, code lost:
                
                    r5.cancel.set(true);
                 */
                /* JADX WARN: Code restructure failed: missing block: B:15:0x002f, code lost:
                
                    r6.accept(r5.f842t);
                 */
                @Override // j$.util.stream.WhileOps.UnorderedWhileSpliterator.OfDouble, j$.util.Spliterator.OfPrimitive
                /*
                    Code decompiled incorrectly, please refer to instructions dump.
                    To view partially-correct add '--show-bad-code' argument
                */
                public boolean tryAdvance(java.util.function.DoubleConsumer r6) {
                    /*
                        r5 = this;
                        boolean r0 = r5.takeOrDrop
                        if (r0 == 0) goto L35
                        r0 = 0
                        r5.takeOrDrop = r0
                        r0 = 0
                    L8:
                        T_SPLITR extends j$.util.Spliterator<T> r1 = r5.f840s
                        j$.util.Spliterator$OfDouble r1 = (j$.util.Spliterator.OfDouble) r1
                        boolean r1 = r1.tryAdvance(r5)
                        r2 = r1
                        if (r1 == 0) goto L25
                        boolean r1 = r5.checkCancelOnCount()
                        if (r1 == 0) goto L25
                        java.util.function.DoublePredicate r1 = r5.f841p
                        double r3 = r5.f842t
                        boolean r1 = r1.test(r3)
                        if (r1 == 0) goto L25
                        r0 = 1
                        goto L8
                    L25:
                        if (r2 == 0) goto L34
                        if (r0 == 0) goto L2f
                        java.util.concurrent.atomic.AtomicBoolean r1 = r5.cancel
                        r3 = 1
                        r1.set(r3)
                    L2f:
                        double r3 = r5.f842t
                        r6.accept(r3)
                    L34:
                        return r2
                    L35:
                        T_SPLITR extends j$.util.Spliterator<T> r0 = r5.f840s
                        j$.util.Spliterator$OfDouble r0 = (j$.util.Spliterator.OfDouble) r0
                        boolean r0 = r0.tryAdvance(r6)
                        return r0
                    */
                    throw new UnsupportedOperationException("Method not decompiled: j$.util.stream.WhileOps.UnorderedWhileSpliterator.OfDouble.Dropping.tryAdvance(java.util.function.DoubleConsumer):boolean");
                }

                /* JADX INFO: Access modifiers changed from: package-private */
                @Override // j$.util.stream.WhileOps.UnorderedWhileSpliterator
                public Spliterator.OfDouble makeSpliterator(Spliterator.OfDouble s) {
                    return new Dropping(s, this);
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes18.dex */
    public static final class TakeWhileTask<P_IN, P_OUT> extends AbstractShortCircuitTask<P_IN, P_OUT, Node<P_OUT>, TakeWhileTask<P_IN, P_OUT>> {
        private volatile boolean completed;
        private final IntFunction<P_OUT[]> generator;
        private final boolean isOrdered;

        /* renamed from: op */
        private final AbstractPipeline<P_OUT, P_OUT, ?> f839op;
        private boolean shortCircuited;
        private long thisNodeSize;

        /* JADX WARN: Generic types in debug info not equals: j$.util.Spliterator != java.util.Spliterator<P_IN> */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.AbstractPipeline != java.util.stream.AbstractPipeline<P_OUT, P_OUT, ?> */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.PipelineHelper != java.util.stream.PipelineHelper<P_OUT> */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.WhileOps$TakeWhileTask != java.util.stream.WhileOps$TakeWhileTask<P_IN, P_OUT> */
        TakeWhileTask(AbstractPipeline<P_OUT, P_OUT, ?> abstractPipeline, PipelineHelper<P_OUT> pipelineHelper, Spliterator<P_IN> spliterator, IntFunction<P_OUT[]> generator) {
            super(pipelineHelper, spliterator);
            this.f839op = abstractPipeline;
            this.generator = generator;
            this.isOrdered = StreamOpFlag.ORDERED.isKnown(pipelineHelper.getStreamAndOpFlags());
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.Spliterator != java.util.Spliterator<P_IN> */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.WhileOps$TakeWhileTask != java.util.stream.WhileOps$TakeWhileTask<P_IN, P_OUT> */
        TakeWhileTask(TakeWhileTask<P_IN, P_OUT> takeWhileTask, Spliterator<P_IN> spliterator) {
            super(takeWhileTask, spliterator);
            this.f839op = takeWhileTask.f839op;
            this.generator = takeWhileTask.generator;
            this.isOrdered = takeWhileTask.isOrdered;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        /* JADX WARN: Generic types in debug info not equals: j$.util.Spliterator != java.util.Spliterator<P_IN> */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.WhileOps$TakeWhileTask != java.util.stream.WhileOps$TakeWhileTask<P_IN, P_OUT> */
        @Override // p010j$.util.stream.AbstractTask
        public TakeWhileTask<P_IN, P_OUT> makeChild(Spliterator<P_IN> spliterator) {
            return new TakeWhileTask<>(this, spliterator);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.WhileOps$TakeWhileTask != java.util.stream.WhileOps$TakeWhileTask<P_IN, P_OUT> */
        @Override // p010j$.util.stream.AbstractShortCircuitTask
        public final Node<P_OUT> getEmptyResult() {
            return Nodes.emptyNode(this.f839op.getOutputShape());
        }

        /* JADX INFO: Access modifiers changed from: protected */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.Node != java.util.stream.Node<P_OUT> */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.Node$Builder != java.util.stream.Node$Builder<P_OUT> */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.Sink != java.util.stream.Sink<P_OUT> */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.WhileOps$TakeWhileTask != java.util.stream.WhileOps$TakeWhileTask<P_IN, P_OUT> */
        @Override // p010j$.util.stream.AbstractTask
        public final Node<P_OUT> doLeaf() {
            Node.Builder<P_OUT> makeNodeBuilder = this.helper.makeNodeBuilder(-1L, this.generator);
            boolean copyIntoWithCancel = this.helper.copyIntoWithCancel(this.helper.wrapSink(this.f839op.opWrapSink(this.helper.getStreamAndOpFlags(), makeNodeBuilder)), this.spliterator);
            this.shortCircuited = copyIntoWithCancel;
            if (copyIntoWithCancel) {
                cancelLaterNodes();
            }
            Node<P_OUT> build2 = makeNodeBuilder.build2();
            this.thisNodeSize = build2.count();
            return build2;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.Node != java.util.stream.Node<P_OUT> */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.WhileOps$TakeWhileTask != java.util.stream.WhileOps$TakeWhileTask<P_IN, P_OUT> */
        @Override // p010j$.util.stream.AbstractTask, java.util.concurrent.CountedCompleter
        public final void onCompletion(CountedCompleter<?> caller) {
            Node<P_OUT> merge;
            if (!isLeaf()) {
                this.shortCircuited = ((TakeWhileTask) this.leftChild).shortCircuited | ((TakeWhileTask) this.rightChild).shortCircuited;
                if (this.isOrdered && this.canceled) {
                    this.thisNodeSize = 0L;
                    merge = getEmptyResult();
                } else if (this.isOrdered && ((TakeWhileTask) this.leftChild).shortCircuited) {
                    this.thisNodeSize = ((TakeWhileTask) this.leftChild).thisNodeSize;
                    merge = ((TakeWhileTask) this.leftChild).getLocalResult();
                } else {
                    java.util.stream.Node<P_OUT> result = this.leftChild;
                    this.thisNodeSize = ((TakeWhileTask) result).thisNodeSize + ((TakeWhileTask) this.rightChild).thisNodeSize;
                    merge = merge();
                }
                setLocalResult(merge);
            }
            this.completed = true;
            super.onCompletion(caller);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.WhileOps$TakeWhileTask != java.util.stream.WhileOps$TakeWhileTask<P_IN, P_OUT> */
        Node<P_OUT> merge() {
            if (((TakeWhileTask) this.leftChild).thisNodeSize == 0) {
                return ((TakeWhileTask) this.rightChild).getLocalResult();
            }
            if (((TakeWhileTask) this.rightChild).thisNodeSize == 0) {
                return ((TakeWhileTask) this.leftChild).getLocalResult();
            }
            return Nodes.conc(this.f839op.getOutputShape(), ((TakeWhileTask) this.leftChild).getLocalResult(), ((TakeWhileTask) this.rightChild).getLocalResult());
        }

        /* JADX INFO: Access modifiers changed from: protected */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.WhileOps$TakeWhileTask != java.util.stream.WhileOps$TakeWhileTask<P_IN, P_OUT> */
        @Override // p010j$.util.stream.AbstractShortCircuitTask
        public void cancel() {
            super.cancel();
            if (this.isOrdered && this.completed) {
                setLocalResult(getEmptyResult());
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes18.dex */
    public static final class DropWhileTask<P_IN, P_OUT> extends AbstractTask<P_IN, P_OUT, Node<P_OUT>, DropWhileTask<P_IN, P_OUT>> {
        static final /* synthetic */ boolean $assertionsDisabled = false;
        private final IntFunction<P_OUT[]> generator;
        private long index;
        private final boolean isOrdered;

        /* renamed from: op */
        private final AbstractPipeline<P_OUT, P_OUT, ?> f838op;
        private long thisNodeSize;

        /* JADX WARN: Generic types in debug info not equals: j$.util.Spliterator != java.util.Spliterator<P_IN> */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.AbstractPipeline != java.util.stream.AbstractPipeline<P_OUT, P_OUT, ?> */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.PipelineHelper != java.util.stream.PipelineHelper<P_OUT> */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.WhileOps$DropWhileTask != java.util.stream.WhileOps$DropWhileTask<P_IN, P_OUT> */
        DropWhileTask(AbstractPipeline<P_OUT, P_OUT, ?> abstractPipeline, PipelineHelper<P_OUT> pipelineHelper, Spliterator<P_IN> spliterator, IntFunction<P_OUT[]> generator) {
            super(pipelineHelper, spliterator);
            this.f838op = abstractPipeline;
            this.generator = generator;
            this.isOrdered = StreamOpFlag.ORDERED.isKnown(pipelineHelper.getStreamAndOpFlags());
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.Spliterator != java.util.Spliterator<P_IN> */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.WhileOps$DropWhileTask != java.util.stream.WhileOps$DropWhileTask<P_IN, P_OUT> */
        DropWhileTask(DropWhileTask<P_IN, P_OUT> dropWhileTask, Spliterator<P_IN> spliterator) {
            super(dropWhileTask, spliterator);
            this.f838op = dropWhileTask.f838op;
            this.generator = dropWhileTask.generator;
            this.isOrdered = dropWhileTask.isOrdered;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        /* JADX WARN: Generic types in debug info not equals: j$.util.Spliterator != java.util.Spliterator<P_IN> */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.WhileOps$DropWhileTask != java.util.stream.WhileOps$DropWhileTask<P_IN, P_OUT> */
        @Override // p010j$.util.stream.AbstractTask
        public DropWhileTask<P_IN, P_OUT> makeChild(Spliterator<P_IN> spliterator) {
            return new DropWhileTask<>(this, spliterator);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.Node != java.util.stream.Node<P_OUT> */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.Node$Builder != java.util.stream.Node$Builder<P_OUT> */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.WhileOps$DropWhileOp != java.util.stream.WhileOps$DropWhileOp<P_OUT> */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.WhileOps$DropWhileSink != java.util.stream.WhileOps$DropWhileSink<P_OUT> */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.WhileOps$DropWhileTask != java.util.stream.WhileOps$DropWhileTask<P_IN, P_OUT> */
        @Override // p010j$.util.stream.AbstractTask
        public final Node<P_OUT> doLeaf() {
            long j;
            boolean z = !isRoot();
            if (z && this.isOrdered && StreamOpFlag.SIZED.isPreserved(this.f838op.sourceOrOpFlags)) {
                j = this.f838op.exactOutputSizeIfKnown(this.spliterator);
            } else {
                j = -1;
            }
            Node.Builder<P_OUT> makeNodeBuilder = this.helper.makeNodeBuilder(j, this.generator);
            DropWhileSink opWrapSink = ((DropWhileOp) this.f838op).opWrapSink(makeNodeBuilder, this.isOrdered && z);
            this.helper.wrapAndCopyInto(opWrapSink, this.spliterator);
            Node<P_OUT> build2 = makeNodeBuilder.build2();
            this.thisNodeSize = build2.count();
            this.index = opWrapSink.getDropCount();
            return build2;
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.Node != java.util.stream.Node<P_OUT> */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.WhileOps$DropWhileTask != java.util.stream.WhileOps$DropWhileTask<P_IN, P_OUT> */
        @Override // p010j$.util.stream.AbstractTask, java.util.concurrent.CountedCompleter
        public final void onCompletion(CountedCompleter<?> caller) {
            if (!isLeaf()) {
                if (this.isOrdered) {
                    this.index = ((DropWhileTask) this.leftChild).index;
                    if (this.index == ((DropWhileTask) this.leftChild).thisNodeSize) {
                        this.index += ((DropWhileTask) this.rightChild).index;
                    }
                }
                this.thisNodeSize = ((DropWhileTask) this.leftChild).thisNodeSize + ((DropWhileTask) this.rightChild).thisNodeSize;
                Node<P_OUT> merge = merge();
                setLocalResult(isRoot() ? doTruncate(merge) : merge);
            }
            super.onCompletion(caller);
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.WhileOps$DropWhileTask != java.util.stream.WhileOps$DropWhileTask<P_IN, P_OUT> */
        private Node<P_OUT> merge() {
            if (((DropWhileTask) this.leftChild).thisNodeSize == 0) {
                return ((DropWhileTask) this.rightChild).getLocalResult();
            }
            if (((DropWhileTask) this.rightChild).thisNodeSize == 0) {
                return ((DropWhileTask) this.leftChild).getLocalResult();
            }
            return Nodes.conc(this.f838op.getOutputShape(), ((DropWhileTask) this.leftChild).getLocalResult(), ((DropWhileTask) this.rightChild).getLocalResult());
        }

        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.Node != java.util.stream.Node<P_OUT> */
        /* JADX WARN: Generic types in debug info not equals: j$.util.stream.WhileOps$DropWhileTask != java.util.stream.WhileOps$DropWhileTask<P_IN, P_OUT> */
        private Node<P_OUT> doTruncate(Node<P_OUT> node) {
            if (this.isOrdered) {
                return node.truncate(this.index, node.count(), this.generator);
            }
            return node;
        }
    }
}
