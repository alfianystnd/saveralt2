package p010j$.util.concurrent.atomic;

import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BinaryOperator;
import java.util.function.UnaryOperator;
import p010j$.util.concurrent.C2627x12cd702b;

/* loaded from: classes18.dex */
public class DesugarAtomicReference {
    private DesugarAtomicReference() {
    }

    public static <V> V getAndUpdate(AtomicReference<V> atomic, UnaryOperator<V> updateFunction) {
        V prev;
        do {
            prev = atomic.get();
        } while (!C2627x12cd702b.m835m(atomic, prev, updateFunction.apply(prev)));
        return prev;
    }

    public static <V> V updateAndGet(AtomicReference<V> atomicReference, UnaryOperator<V> unaryOperator) {
        V v;
        V v2;
        do {
            v = atomicReference.get();
            v2 = (V) unaryOperator.apply(v);
        } while (!C2627x12cd702b.m835m(atomicReference, v, v2));
        return v2;
    }

    public static <V> V getAndAccumulate(AtomicReference<V> atomic, V x, BinaryOperator<V> accumulatorFunction) {
        V prev;
        do {
            prev = atomic.get();
        } while (!C2627x12cd702b.m835m(atomic, prev, accumulatorFunction.apply(prev, x)));
        return prev;
    }

    public static <V> V accumulateAndGet(AtomicReference<V> atomicReference, V v, BinaryOperator<V> binaryOperator) {
        V v2;
        V v3;
        do {
            v2 = atomicReference.get();
            v3 = (V) binaryOperator.apply(v2, v);
        } while (!C2627x12cd702b.m835m(atomicReference, v2, v3));
        return v3;
    }
}
