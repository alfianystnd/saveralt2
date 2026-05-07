package org.apache.commons.lang3.function;

import org.apache.commons.lang3.function.BooleanConsumer;
import p010j$.util.Objects;

@FunctionalInterface
/* loaded from: classes19.dex */
public interface BooleanConsumer {
    public static final BooleanConsumer NOP = new BooleanConsumer() { // from class: org.apache.commons.lang3.function.BooleanConsumer$$ExternalSyntheticLambda0
        @Override // org.apache.commons.lang3.function.BooleanConsumer
        public final void accept(boolean z) {
            BooleanConsumer.CC.lambda$static$0(z);
        }

        @Override // org.apache.commons.lang3.function.BooleanConsumer
        public /* synthetic */ BooleanConsumer andThen(BooleanConsumer booleanConsumer) {
            return BooleanConsumer.CC.$default$andThen(this, booleanConsumer);
        }
    };

    void accept(boolean z);

    BooleanConsumer andThen(BooleanConsumer booleanConsumer);

    /* renamed from: org.apache.commons.lang3.function.BooleanConsumer$-CC, reason: invalid class name */
    /* loaded from: classes19.dex */
    public final /* synthetic */ class CC {
        static {
            BooleanConsumer booleanConsumer = BooleanConsumer.NOP;
        }

        public static /* synthetic */ void lambda$static$0(boolean t) {
        }

        public static BooleanConsumer nop() {
            return BooleanConsumer.NOP;
        }

        public static BooleanConsumer $default$andThen(final BooleanConsumer _this, final BooleanConsumer after) {
            Objects.requireNonNull(after);
            return new BooleanConsumer() { // from class: org.apache.commons.lang3.function.BooleanConsumer$$ExternalSyntheticLambda1
                @Override // org.apache.commons.lang3.function.BooleanConsumer
                public final void accept(boolean z) {
                    BooleanConsumer.CC.$private$lambda$andThen$1(BooleanConsumer.this, after, z);
                }

                @Override // org.apache.commons.lang3.function.BooleanConsumer
                public /* synthetic */ BooleanConsumer andThen(BooleanConsumer booleanConsumer) {
                    return BooleanConsumer.CC.$default$andThen(this, booleanConsumer);
                }
            };
        }

        public static /* synthetic */ void $private$lambda$andThen$1(BooleanConsumer _this, BooleanConsumer after, boolean t) {
            _this.accept(t);
            after.accept(t);
        }
    }
}
