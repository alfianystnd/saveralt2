package p010j$.time.temporal;

/* compiled from: D8$$SyntheticClass */
/* loaded from: classes18.dex */
public final /* synthetic */ class WeekFields$ComputedDayOfField$$ExternalSyntheticBackport0 {
    /* renamed from: m */
    public static /* synthetic */ int m778m(int i, int i2) {
        int i3 = i % i2;
        if (i3 == 0) {
            return 0;
        }
        return (((i ^ i2) >> 31) | 1) > 0 ? i3 : i3 + i2;
    }
}
