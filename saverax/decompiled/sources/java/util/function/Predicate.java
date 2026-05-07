package java.util.function;

/* loaded from: classes18.dex */
public interface Predicate<T> {
    Predicate<T> and(Predicate<? super T> predicate);

    Predicate<T> negate();

    /* renamed from: or */
    Predicate<T> mo298or(Predicate<? super T> predicate);

    boolean test(T t);
}
