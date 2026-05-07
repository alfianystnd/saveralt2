package p010j$.util;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/* compiled from: D8$$SyntheticClass */
/* loaded from: classes18.dex */
public final /* synthetic */ class CollSer$$ExternalSyntheticBackport0 {
    /* renamed from: m */
    public static /* synthetic */ Set m787m(Object[] objArr) {
        HashSet hashSet = new HashSet(objArr.length);
        for (Object obj : objArr) {
            if (!hashSet.add(Objects.requireNonNull(obj))) {
                throw new IllegalArgumentException("duplicate element: " + obj);
            }
        }
        return Collections.unmodifiableSet(hashSet);
    }
}
