package co.nstant.in.cbor.decoder;

import co.nstant.in.cbor.CborDecoder;
import co.nstant.in.cbor.CborException;
import co.nstant.in.cbor.model.SinglePrecisionFloat;
import java.io.InputStream;

/* loaded from: classes.dex */
public class SinglePrecisionFloatDecoder extends AbstractDecoder<SinglePrecisionFloat> {
    public SinglePrecisionFloatDecoder(CborDecoder decoder, InputStream inputStream) {
        super(decoder, inputStream);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // co.nstant.in.cbor.decoder.AbstractDecoder
    public SinglePrecisionFloat decode(int initialByte) throws CborException {
        byte[] symbols = nextSymbols(4);
        int bits = 0 | (symbols[0] & 255);
        return new SinglePrecisionFloat(Float.intBitsToFloat((((((bits << 8) | (symbols[1] & 255)) << 8) | (symbols[2] & 255)) << 8) | (symbols[3] & 255)));
    }
}
