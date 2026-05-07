package p010j$.time;

/* compiled from: D8$$SyntheticClass */
/* loaded from: classes18.dex */
public final /* synthetic */ class Clock$TickClock$$ExternalSyntheticBackport0 {
    /* renamed from: m */
    public static /* synthetic */ long m649m(long j, long j2) {
        long j3 = j % j2;
        if (j3 == 0) {
            return 0L;
        }
        return (((j ^ j2) >> 63) | 1) > 0 ? j3 : j3 + j2;
    }
}
