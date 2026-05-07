package java.util.function;

/* loaded from: classes18.dex */
public interface Consumer<T> {
    void accept(T t);

    Consumer<T> andThen(Consumer<? super T> consumer);
}
