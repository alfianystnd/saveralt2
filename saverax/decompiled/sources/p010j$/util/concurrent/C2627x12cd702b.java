package p010j$.util.concurrent;

import java.util.concurrent.atomic.AtomicReference;

/* compiled from: D8$$SyntheticClass */
/* renamed from: j$.util.concurrent.ConcurrentHashMap$SearchEntriesTask$$ExternalSyntheticBackportWithForwarding0 */
/* loaded from: classes18.dex */
public final /* synthetic */ class C2627x12cd702b {
    /* renamed from: m */
    public static /* synthetic */ boolean m835m(AtomicReference atomicReference, Object obj, Object obj2) {
        while (!atomicReference.compareAndSet(obj, obj2)) {
            if (atomicReference.get() != obj) {
                return false;
            }
        }
        return true;
    }
}
