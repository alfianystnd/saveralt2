package org.apache.commons.lang3.concurrent;

import java.lang.Exception;
import org.apache.commons.lang3.builder.AbstractSupplier;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.apache.commons.lang3.function.FailableConsumer;
import org.apache.commons.lang3.function.FailableSupplier;
import p010j$.util.Objects;

/* loaded from: classes19.dex */
public abstract class AbstractConcurrentInitializer<T, E extends Exception> implements ConcurrentInitializer<T> {
    private final FailableConsumer<? super T, ? extends Exception> closer;
    private final FailableSupplier<? extends T, ? extends Exception> initializer;

    protected abstract E getTypedException(Exception exc);

    protected abstract boolean isInitialized();

    /* loaded from: classes19.dex */
    public static abstract class AbstractBuilder<I extends AbstractConcurrentInitializer<T, E>, T, B extends AbstractBuilder<I, T, B, E>, E extends Exception> extends AbstractSupplier<I, B, E> {
        private FailableConsumer<T, ? extends Exception> closer = FailableConsumer.CC.nop();
        private FailableSupplier<T, ? extends Exception> initializer = FailableSupplier.CC.nul();

        public FailableConsumer<T, ? extends Exception> getCloser() {
            return this.closer;
        }

        public FailableSupplier<T, ? extends Exception> getInitializer() {
            return this.initializer;
        }

        public B setCloser(FailableConsumer<T, ? extends Exception> closer) {
            this.closer = closer != null ? closer : FailableConsumer.CC.nop();
            return (B) asThis();
        }

        public B setInitializer(FailableSupplier<T, ? extends Exception> initializer) {
            this.initializer = initializer != null ? initializer : FailableSupplier.CC.nul();
            return (B) asThis();
        }
    }

    public AbstractConcurrentInitializer() {
        this(FailableSupplier.CC.nul(), FailableConsumer.CC.nop());
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public AbstractConcurrentInitializer(FailableSupplier<? extends T, ? extends Exception> initializer, FailableConsumer<? super T, ? extends Exception> closer) {
        this.closer = (FailableConsumer) Objects.requireNonNull(closer, "closer");
        this.initializer = (FailableSupplier) Objects.requireNonNull(initializer, "initializer");
    }

    public void close() throws ConcurrentException {
        if (isInitialized()) {
            try {
                this.closer.accept(get());
            } catch (Exception e) {
                throw new ConcurrentException(ExceptionUtils.throwUnchecked(e));
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public T initialize() throws Exception {
        try {
            return this.initializer.get();
        } catch (Exception e) {
            ExceptionUtils.throwUnchecked(e);
            E typedException = getTypedException(e);
            if (typedException.getClass().isAssignableFrom(e.getClass())) {
                throw e;
            }
            throw typedException;
        }
    }
}
