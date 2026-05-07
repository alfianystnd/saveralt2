package java.util.function;

/* loaded from: classes18.dex */
public interface LongPredicate {
    LongPredicate and(LongPredicate longPredicate);

    LongPredicate negate();

    /* renamed from: or */
    LongPredicate mo839or(LongPredicate longPredicate);

    boolean test(long j);
}
