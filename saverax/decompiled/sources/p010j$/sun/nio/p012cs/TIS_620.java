package p010j$.sun.nio.p012cs;

import com.google.android.material.internal.ViewUtils;
import java.nio.charset.Charset;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CharsetEncoder;
import p010j$.sun.nio.p012cs.SingleByte;

/* loaded from: classes18.dex */
public class TIS_620 extends Charset implements HistoricallyNamedCharset {
    private static final String b2cTable = "�������������������������������� กขฃคฅฆงจฉชซฌญฎฏฐฑฒณดตถทธนบปผฝพฟภมยรฤลฦวศษสหฬอฮฯะัาำิีึืฺุู����฿เแโใไๅๆ็่้๊๋์ํ๎๏๐๑๒๓๔๕๖๗๘๙๚๛����\u0000\u0001\u0002\u0003\u0004\u0005\u0006\u0007\b\t\n\u000b\f\r\u000e\u000f\u0010\u0011\u0012\u0013\u0014\u0015\u0016\u0017\u0018\u0019\u001a\u001b\u001c\u001d\u001e\u001f !\"#$%&'()*+,-./0123456789:;<=>?@ABCDEFGHIJKLMNOPQRSTUVWXYZ[\\]^_`abcdefghijklmnopqrstuvwxyz{|}~\u007f";
    private static final char[] b2c = b2cTable.toCharArray();
    private static final char[] c2b = new char[ViewUtils.EDGE_TO_EDGE_FLAGS];
    private static final char[] c2bIndex = new char[256];

    public TIS_620() {
        super("TIS-620", StandardCharsets.aliases_TIS_620());
    }

    @Override // p010j$.sun.nio.p012cs.HistoricallyNamedCharset
    public String historicalName() {
        return "TIS620";
    }

    @Override // java.nio.charset.Charset
    public boolean contains(Charset cs) {
        return cs.name().equals("US-ASCII") || (cs instanceof TIS_620);
    }

    @Override // java.nio.charset.Charset
    public CharsetDecoder newDecoder() {
        return new SingleByte.Decoder(this, b2c, true);
    }

    @Override // java.nio.charset.Charset
    public CharsetEncoder newEncoder() {
        return new SingleByte.Encoder(this, c2b, c2bIndex, true);
    }

    static {
        char[] b2cMap = b2c;
        SingleByte.initC2B(b2cMap, null, c2b, c2bIndex);
    }
}
