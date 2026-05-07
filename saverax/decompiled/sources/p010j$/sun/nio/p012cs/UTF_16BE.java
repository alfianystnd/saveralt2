package p010j$.sun.nio.p012cs;

import java.nio.charset.Charset;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CharsetEncoder;

/* loaded from: classes18.dex */
public class UTF_16BE extends Unicode {
    @Override // p010j$.sun.nio.p012cs.Unicode, java.nio.charset.Charset
    public /* bridge */ /* synthetic */ boolean contains(Charset charset) {
        return super.contains(charset);
    }

    public UTF_16BE() {
        super("UTF-16BE", StandardCharsets.aliases_UTF_16BE());
    }

    @Override // p010j$.sun.nio.p012cs.HistoricallyNamedCharset
    public String historicalName() {
        return "UnicodeBigUnmarked";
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
            super(cs, 1);
        }
    }

    /* loaded from: classes18.dex */
    private static class Encoder extends UnicodeEncoder {
        public Encoder(Charset cs) {
            super(cs, 0, false);
        }
    }
}
