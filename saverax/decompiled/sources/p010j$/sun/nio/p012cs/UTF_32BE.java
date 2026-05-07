package p010j$.sun.nio.p012cs;

import java.nio.charset.Charset;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CharsetEncoder;
import p010j$.sun.nio.p012cs.UTF_32Coder;

/* loaded from: classes18.dex */
public class UTF_32BE extends Unicode {
    @Override // p010j$.sun.nio.p012cs.Unicode, java.nio.charset.Charset
    public /* bridge */ /* synthetic */ boolean contains(Charset charset) {
        return super.contains(charset);
    }

    public UTF_32BE() {
        super("UTF-32BE", StandardCharsets.aliases_UTF_32BE());
    }

    @Override // p010j$.sun.nio.p012cs.HistoricallyNamedCharset
    public String historicalName() {
        return "UTF-32BE";
    }

    @Override // java.nio.charset.Charset
    public CharsetDecoder newDecoder() {
        return new UTF_32Coder.Decoder(this, 1);
    }

    @Override // java.nio.charset.Charset
    public CharsetEncoder newEncoder() {
        return new UTF_32Coder.Encoder(this, 1, false);
    }
}
