package org.apache.commons.lang3.reflect;

import j$.util.function.Consumer$CC;
import java.lang.reflect.Method;
import java.util.List;
import java.util.function.Consumer;

/* compiled from: D8$$SyntheticClass */
/* loaded from: classes19.dex */
public final /* synthetic */ class MethodUtils$$ExternalSyntheticLambda12 implements Consumer {
    public final /* synthetic */ List f$0;

    @Override // java.util.function.Consumer
    public final void accept(Object obj) {
        this.f$0.add((Method) obj);
    }

    @Override // java.util.function.Consumer
    public /* synthetic */ Consumer andThen(Consumer consumer) {
        return Consumer$CC.$default$andThen(this, consumer);
    }
}
