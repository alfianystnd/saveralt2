package org.apache.commons.lang3.text;

import j$.util.function.Consumer$CC;
import java.util.function.Consumer;

/* compiled from: D8$$SyntheticClass */
/* loaded from: classes19.dex */
public final /* synthetic */ class StrBuilder$$ExternalSyntheticLambda3 implements Consumer {
    public final /* synthetic */ StrBuilder f$0;

    @Override // java.util.function.Consumer
    public final void accept(Object obj) {
        this.f$0.append(obj);
    }

    @Override // java.util.function.Consumer
    public /* synthetic */ Consumer andThen(Consumer consumer) {
        return Consumer$CC.$default$andThen(this, consumer);
    }
}
