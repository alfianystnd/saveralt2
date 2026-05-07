package p010j$.util;

import java.io.Serializable;
import java.util.Comparator;
import java.util.Map;
import p010j$.util.Map;

/* compiled from: D8$$SyntheticClass */
/* loaded from: classes18.dex */
public final /* synthetic */ class Map$Entry$$ExternalSyntheticLambda0 implements Comparator, Serializable {
    public final /* synthetic */ Comparator f$0;

    public /* synthetic */ Map$Entry$$ExternalSyntheticLambda0(Comparator comparator) {
        this.f$0 = comparator;
    }

    @Override // java.util.Comparator
    public final int compare(Object obj, Object obj2) {
        return Map.Entry.CC.lambda$comparingByValue$827a17d5$1(this.f$0, (Map.Entry) obj, (Map.Entry) obj2);
    }
}
