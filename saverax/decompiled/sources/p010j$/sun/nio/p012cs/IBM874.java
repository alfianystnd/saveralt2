package p010j$.sun.nio.p012cs;

import java.nio.charset.Charset;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CharsetEncoder;
import p010j$.sun.nio.p012cs.SingleByte;

/* loaded from: classes18.dex */
public class IBM874 extends Charset implements HistoricallyNamedCharset {
    private static final String b2cTable = "€�������������������������������่กขฃคฅฆงจฉชซฌญฎฏฐฑฒณดตถทธนบปผฝพฟภมยรฤลฦวศษสหฬอฮฯะัาำิีึืฺุู้๊๋์฿เแโใไๅๆ็่้๊๋์ํ๎๏๐๑๒๓๔๕๖๗๘๙๚๛¢¬¦ \u0000\u0001\u0002\u0003\u0004\u0005\u0006\u0007\b\t\n\u000b\f\r\u000e\u000f\u0010\u0011\u0012\u0013\u0014\u0015\u0016\u0017\u0018\u0019\u001a\u001b\u001c\u001d\u001e\u001f !\"#$%&'()*+,-./0123456789:;<=>?@ABCDEFGHIJKLMNOPQRSTUVWXYZ[\\]^_`abcdefghijklmnopqrstuvwxyz{|}~\u007f";
    private static final char[] b2c = b2cTable.toCharArray();
    private static final char[] c2b = new char[1024];
    private static final char[] c2bIndex = new char[256];

    public IBM874() {
        super("x-IBM874", StandardCharsets.aliases_IBM874());
    }

    @Override // p010j$.sun.nio.p012cs.HistoricallyNamedCharset
    public String historicalName() {
        return "Cp874";
    }

    @Override // java.nio.charset.Charset
    public boolean contains(Charset cs) {
        return cs instanceof IBM874;
    }

    @Override // java.nio.charset.Charset
    public CharsetDecoder newDecoder() {
        return new SingleByte.Decoder(this, b2c, false);
    }

    @Override // java.nio.charset.Charset
    public CharsetEncoder newEncoder() {
        return new SingleByte.Encoder(this, c2b, c2bIndex, false);
    }

    static {
        char[] cArr = b2c;
        char[] b2cMap = b2cTable.toCharArray();
        b2cMap[32] = CharsetMapping.UNMAPPABLE_DECODING;
        b2cMap[91] = CharsetMapping.UNMAPPABLE_DECODING;
        b2cMap[92] = CharsetMapping.UNMAPPABLE_DECODING;
        b2cMap[93] = CharsetMapping.UNMAPPABLE_DECODING;
        b2cMap[94] = CharsetMapping.UNMAPPABLE_DECODING;
        SingleByte.initC2B(b2cMap, null, c2b, c2bIndex);
    }
}
