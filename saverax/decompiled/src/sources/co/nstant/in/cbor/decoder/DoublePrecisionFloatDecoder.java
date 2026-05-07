package co.nstant.in.cbor.decoder;

import co.nstant.in.cbor.CborDecoder;
import co.nstant.in.cbor.CborException;
import co.nstant.in.cbor.model.DoublePrecisionFloat;
import java.io.InputStream;

/* loaded from: classes.dex */
public class DoublePrecisionFloatDecoder extends AbstractDecoder<DoublePrecisionFloat> {
    public DoublePrecisionFloatDecoder(CborDecoder decoder, InputStream inputStream) {
        super(decoder, inputStream);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // co.nstant.in.cbor.decoder.AbstractDecoder
    public DoublePrecisionFloat decode(int initialByte) throws CborException {
        byte[] symbols = nextSymbols(8);
        long bits = 0 | (symbols[0] & 255);
        return new DoublePrecisionFloat(Double.longBitsToDouble((((((((((((((bits << 8) | (symbols[1] & 255)) << 8) | (symbols[2] & 255)) << 8) | (symbols[3] & 255)) << 8) | (symbols[4] & 255)) << 8) | (symbols[5] & 255)) << 8) | (symbols[6] & 255)) << 8) | (symbols[7] & 255)));
    }
}
