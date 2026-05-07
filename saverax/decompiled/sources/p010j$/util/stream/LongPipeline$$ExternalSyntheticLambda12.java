package p010j$.util.stream;

import java.util.function.LongConsumer;
import p010j$.util.function.LongConsumer$CC;

/* compiled from: D8$$SyntheticClass */
/* loaded from: classes18.dex */
public final /* synthetic */ class LongPipeline$$ExternalSyntheticLambda12 implements LongConsumer {
    public final /* synthetic */ Sink f$0;

    @Override // java.util.function.LongConsumer
    public final void accept(long j) {
        this.f$0.accept(j);
    }

    @Override // java.util.function.LongConsumer
    public /* synthetic */ LongConsumer andThen(LongConsumer longConsumer) {
        return LongConsumer$CC.$default$andThen(this, longConsumer);
    }
}
