package p010j$.util.stream;

import java.util.List;
import java.util.function.BiConsumer;
import p010j$.util.function.BiConsumer$CC;

/* compiled from: D8$$SyntheticClass */
/* loaded from: classes18.dex */
public final /* synthetic */ class Collectors$$ExternalSyntheticLambda22 implements BiConsumer {
    @Override // java.util.function.BiConsumer
    public final void accept(Object obj, Object obj2) {
        ((List) obj).add(obj2);
    }

    @Override // java.util.function.BiConsumer
    public /* synthetic */ BiConsumer andThen(BiConsumer biConsumer) {
        return BiConsumer$CC.$default$andThen(this, biConsumer);
    }
}
