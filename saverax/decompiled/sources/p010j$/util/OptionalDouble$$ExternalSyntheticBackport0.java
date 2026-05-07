package p010j$.util;

/* compiled from: D8$$SyntheticClass */
/* loaded from: classes18.dex */
public final /* synthetic */ class OptionalDouble$$ExternalSyntheticBackport0 {
    /* renamed from: m */
    public static /* synthetic */ int m819m(double d) {
        long doubleToLongBits = Double.doubleToLongBits(d);
        return (int) (doubleToLongBits ^ (doubleToLongBits >>> 32));
    }
}
