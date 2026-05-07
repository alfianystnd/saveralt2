package kotlin.ranges;

/* compiled from: D8$$SyntheticClass */
/* loaded from: classes19.dex */
public final /* synthetic */ class ClosedDoubleRange$$ExternalSyntheticBackport0 {
    /* renamed from: m */
    public static /* synthetic */ int m886m(double d) {
        long doubleToLongBits = Double.doubleToLongBits(d);
        return (int) (doubleToLongBits ^ (doubleToLongBits >>> 32));
    }
}
