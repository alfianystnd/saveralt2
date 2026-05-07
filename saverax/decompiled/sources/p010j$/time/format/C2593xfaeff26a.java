package p010j$.time.format;

import java.math.BigDecimal;
import java.math.BigInteger;

/* compiled from: D8$$SyntheticClass */
/* renamed from: j$.time.format.DateTimeFormatterBuilder$FractionPrinterParser$$ExternalSyntheticBackportWithForwarding0 */
/* loaded from: classes18.dex */
public final /* synthetic */ class C2593xfaeff26a {
    /* renamed from: m */
    public static /* synthetic */ BigDecimal m768m(BigDecimal bigDecimal) {
        return bigDecimal.signum() == 0 ? new BigDecimal(BigInteger.ZERO, 0) : bigDecimal.stripTrailingZeros();
    }
}
