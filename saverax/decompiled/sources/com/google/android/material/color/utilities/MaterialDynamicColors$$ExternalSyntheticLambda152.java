package com.google.android.material.color.utilities;

import java.util.function.Function;
import p010j$.util.function.Function$CC;

/* compiled from: D8$$SyntheticClass */
/* loaded from: classes19.dex */
public final /* synthetic */ class MaterialDynamicColors$$ExternalSyntheticLambda152 implements Function {
    public final /* synthetic */ MaterialDynamicColors f$0;

    @Override // java.util.function.Function
    public /* synthetic */ Function andThen(Function function) {
        return Function$CC.$default$andThen(this, function);
    }

    @Override // java.util.function.Function
    public final Object apply(Object obj) {
        return this.f$0.highestSurface((DynamicScheme) obj);
    }

    @Override // java.util.function.Function
    public /* synthetic */ Function compose(Function function) {
        return Function$CC.$default$compose(this, function);
    }
}
