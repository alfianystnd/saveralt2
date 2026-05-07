package p010j$.util.stream;

import java.util.function.DoubleConsumer;
import p010j$.util.function.DoubleConsumer$CC;

/* compiled from: D8$$SyntheticClass */
/* loaded from: classes18.dex */
public final /* synthetic */ class DoublePipeline$$ExternalSyntheticLambda0 implements DoubleConsumer {
    public final /* synthetic */ Sink f$0;

    @Override // java.util.function.DoubleConsumer
    public final void accept(double d) {
        this.f$0.accept(d);
    }

    @Override // java.util.function.DoubleConsumer
    public /* synthetic */ DoubleConsumer andThen(DoubleConsumer doubleConsumer) {
        return DoubleConsumer$CC.$default$andThen(this, doubleConsumer);
    }
}
