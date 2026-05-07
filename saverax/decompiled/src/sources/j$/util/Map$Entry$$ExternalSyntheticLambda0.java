package j$.util;

import j$.util.Map;
import java.io.Serializable;
import java.util.Map;

/* compiled from: D8$$SyntheticClass */
/* loaded from: classes18.dex */
public final /* synthetic */ class Map$Entry$$ExternalSyntheticLambda0 implements java.util.Comparator, Serializable {
    public final /* synthetic */ java.util.Comparator f$0;

    public /* synthetic */ Map$Entry$$ExternalSyntheticLambda0(java.util.Comparator comparator) {
        this.f$0 = comparator;
    }

    @Override // java.util.Comparator
    public final int compare(Object obj, Object obj2) {
        return Map.Entry.CC.lambda$comparingByValue$827a17d5$1(this.f$0, (Map.Entry) obj, (Map.Entry) obj2);
    }
}
