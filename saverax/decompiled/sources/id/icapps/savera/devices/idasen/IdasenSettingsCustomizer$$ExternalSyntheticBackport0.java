package id.icapps.savera.devices.idasen;

import java.util.ArrayList;
import java.util.List;
import p010j$.util.DesugarCollections;
import p010j$.util.Objects;

/* compiled from: D8$$SyntheticClass */
/* loaded from: classes15.dex */
public final /* synthetic */ class IdasenSettingsCustomizer$$ExternalSyntheticBackport0 {
    /* renamed from: m */
    public static /* synthetic */ List m584m(Object[] objArr) {
        ArrayList arrayList = new ArrayList(objArr.length);
        for (Object obj : objArr) {
            arrayList.add(Objects.requireNonNull(obj));
        }
        return DesugarCollections.unmodifiableList(arrayList);
    }
}
