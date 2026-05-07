package org.apache.commons.lang3.function;

import java.lang.Throwable;
import org.apache.commons.lang3.function.FailableSupplier;

@FunctionalInterface
/* loaded from: classes19.dex */
public interface FailableSupplier<T, E extends Throwable> {
    public static final FailableSupplier NUL = new FailableSupplier() { // from class: org.apache.commons.lang3.function.FailableSupplier$$ExternalSyntheticLambda0
        @Override // org.apache.commons.lang3.function.FailableSupplier
        public final Object get() {
            return FailableSupplier.CC.lambda$static$0();
        }
    };

    T get() throws Throwable;

    /* renamed from: org.apache.commons.lang3.function.FailableSupplier$-CC, reason: invalid class name */
    /* loaded from: classes19.dex */
    public final /* synthetic */ class CC {
        static {
            FailableSupplier failableSupplier = FailableSupplier.NUL;
        }

        public static /* synthetic */ Object lambda$static$0() throws Throwable {
            return null;
        }

        public static <T, E extends Exception> FailableSupplier<T, E> nul() {
            return FailableSupplier.NUL;
        }
    }
}
