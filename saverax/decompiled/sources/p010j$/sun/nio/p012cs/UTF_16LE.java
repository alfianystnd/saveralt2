package p010j$.sun.nio.p012cs;

import java.nio.charset.Charset;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CharsetEncoder;

/* loaded from: classes18.dex */
public class UTF_16LE extends Unicode {
    @Override // p010j$.sun.nio.p012cs.Unicode, java.nio.charset.Charset
    public /* bridge */ /* synthetic */ boolean contains(Charset charset) {
        return super.contains(charset);
    }

    public UTF_16LE() {
        super("UTF-16LE", StandardCharsets.aliases_UTF_16LE());
    }

    @Override // p010j$.sun.nio.p012cs.HistoricallyNamedCharset
    public String historicalName() {
        return "UnicodeLittleUnmarked";
    }

    @Override // java.nio.charset.Charset
    public CharsetDecoder newDecoder() {
        return new Decoder(this);
    }

    @Override // java.nio.charset.Charset
    public CharsetEncoder newEncoder() {
        return new Encoder(this);
    }

    /* loaded from: classes18.dex */
    private static class Decoder extends UnicodeDecoder {
        public Decoder(Charset cs) {
            super(cs, 2);
        }
    }

    /* loaded from: classes18.dex */
    private static class Encoder extends UnicodeEncoder {
        public Encoder(Charset cs) {
            super(cs, 1, false);
        }
    }
}
