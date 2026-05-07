package co.nstant.in.cbor.decoder;

import co.nstant.in.cbor.CborDecoder;
import co.nstant.in.cbor.CborException;
import co.nstant.in.cbor.model.HalfPrecisionFloat;
import java.io.InputStream;

/* loaded from: classes.dex */
public class HalfPrecisionFloatDecoder extends AbstractDecoder<HalfPrecisionFloat> {
    public HalfPrecisionFloatDecoder(CborDecoder decoder, InputStream inputStream) {
        super(decoder, inputStream);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // co.nstant.in.cbor.decoder.AbstractDecoder
    public HalfPrecisionFloat decode(int initialByte) throws CborException {
        byte[] symbols = nextSymbols(2);
        int bits = ((symbols[0] & 255) << 8) | (symbols[1] & 255);
        return new HalfPrecisionFloat(toFloat(bits));
    }

    private static float toFloat(int bits) {
        int s = (32768 & bits) >> 15;
        int e = (bits & 31744) >> 10;
        int f = bits & 1023;
        if (e == 0) {
            return (float) ((s == 0 ? 1 : -1) * Math.pow(2.0d, -14.0d) * (f / Math.pow(2.0d, 10.0d)));
        }
        if (e != 31) {
            return (float) ((s == 0 ? 1 : -1) * Math.pow(2.0d, e - 15) * ((f / Math.pow(2.0d, 10.0d)) + 1.0d));
        }
        if (f != 0) {
            return Float.NaN;
        }
        return (s == 0 ? 1 : -1) * Float.POSITIVE_INFINITY;
    }
}
