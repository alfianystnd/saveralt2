package org.apache.commons.lang3;

import java.util.function.Function;
import p010j$.util.function.Function$CC;

/* compiled from: D8$$SyntheticClass */
/* loaded from: classes19.dex */
public final /* synthetic */ class StringUtils$$ExternalSyntheticLambda1 implements Function {
    @Override // java.util.function.Function
    public /* synthetic */ Function andThen(Function function) {
        return Function$CC.$default$andThen(this, function);
    }

    @Override // java.util.function.Function
    public final Object apply(Object obj) {
        String stringOrEmpty;
        stringOrEmpty = StringUtils.toStringOrEmpty(obj);
        return stringOrEmpty;
    }

    @Override // java.util.function.Function
    public /* synthetic */ Function compose(Function function) {
        return Function$CC.$default$compose(this, function);
    }
}
