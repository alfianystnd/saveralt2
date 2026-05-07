package p010j$.time;

/* compiled from: D8$$SyntheticClass */
/* loaded from: classes18.dex */
public final /* synthetic */ class DesugarLocalDate$$ExternalSyntheticBackport0 {
    /* renamed from: m */
    public static /* synthetic */ long m651m(long j, long j2) {
        long j3 = j / j2;
        return (j - (j2 * j3) != 0 && (((j ^ j2) >> 63) | 1) < 0) ? j3 - 1 : j3;
    }
}
