package p010j$.util.stream;

import java.util.function.Function;
import p010j$.util.ConversionRuntimeException;
import p010j$.util.function.Function$CC;
import p010j$.util.stream.Stream;

/* loaded from: classes18.dex */
public class StackWalkerApiFlips {
    public static Function<?, ?> flipFunctionStream(Function<?, ?> function) {
        return new FunctionStreamWrapper(function);
    }

    /* loaded from: classes18.dex */
    public static class FunctionStreamWrapper<T, R> implements Function<T, R> {
        public Function<T, R> function;

        @Override // java.util.function.Function
        public /* synthetic */ Function andThen(Function function) {
            return Function$CC.$default$andThen(this, function);
        }

        @Override // java.util.function.Function
        public /* synthetic */ Function compose(Function function) {
            return Function$CC.$default$compose(this, function);
        }

        public FunctionStreamWrapper(Function<T, R> function) {
            this.function = function;
        }

        private T flipStream(T t) {
            if (t == null) {
                return null;
            }
            if (t instanceof Stream) {
                return (T) Stream.Wrapper.convert((Stream) t);
            }
            if (t instanceof java.util.stream.Stream) {
                return (T) Stream.VivifiedWrapper.convert((java.util.stream.Stream) t);
            }
            throw ConversionRuntimeException.exception("java.util.stream.Stream", t.getClass());
        }

        @Override // java.util.function.Function
        public R apply(T t) {
            return this.function.apply(flipStream(t));
        }
    }
}
