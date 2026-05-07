package java.util.function;

/* loaded from: classes18.dex */
public interface DoublePredicate {
    DoublePredicate and(DoublePredicate doublePredicate);

    DoublePredicate negate();

    /* renamed from: or */
    DoublePredicate mo791or(DoublePredicate doublePredicate);

    boolean test(double d);
}
