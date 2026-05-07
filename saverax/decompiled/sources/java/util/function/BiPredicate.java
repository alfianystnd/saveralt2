package java.util.function;

/* loaded from: classes18.dex */
public interface BiPredicate<T, U> {
    BiPredicate<T, U> and(BiPredicate<? super T, ? super U> biPredicate);

    BiPredicate<T, U> negate();

    /* renamed from: or */
    BiPredicate<T, U> mo837or(BiPredicate<? super T, ? super U> biPredicate);

    boolean test(T t, U u);
}
