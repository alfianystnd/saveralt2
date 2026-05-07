package java.util.function;

/* loaded from: classes18.dex */
public interface IntPredicate {
    IntPredicate and(IntPredicate intPredicate);

    IntPredicate negate();

    /* renamed from: or */
    IntPredicate mo838or(IntPredicate intPredicate);

    boolean test(int i);
}
