package co.nstant.in.cbor.encoder;

import co.nstant.in.cbor.CborEncoder;
import co.nstant.in.cbor.CborException;
import co.nstant.in.cbor.model.HalfPrecisionFloat;
import java.io.OutputStream;

/* loaded from: classes.dex */
public class HalfPrecisionFloatEncoder extends AbstractEncoder<HalfPrecisionFloat> {
    public HalfPrecisionFloatEncoder(CborEncoder encoder, OutputStream outputStream) {
        super(encoder, outputStream);
    }

    @Override // co.nstant.in.cbor.encoder.AbstractEncoder
    public void encode(HalfPrecisionFloat dataItem) throws CborException {
        int bits = fromFloat(dataItem.getValue());
        write(-7, (byte) ((bits >> 8) & 255), (byte) ((bits >> 0) & 255));
    }

    public static int fromFloat(float fval) {
        int fbits = Float.floatToIntBits(fval);
        int sign = (fbits >>> 16) & 32768;
        int val = (fbits + 4096) & Integer.MAX_VALUE;
        if (val >= 1199570944) {
            if ((Integer.MAX_VALUE & fbits) >= 1199570944) {
                if (val < 2139095040) {
                    return sign | 31744;
                }
                return sign | 31744 | ((8388607 & fbits) >>> 13);
            }
            return sign | 31743;
        }
        if (val >= 947912704) {
            return ((val - 939524096) >>> 13) | sign;
        }
        if (val < 855638016) {
            return sign;
        }
        int val2 = (Integer.MAX_VALUE & fbits) >>> 23;
        return ((((fbits & 8388607) | 8388608) + (8388608 >>> (val2 - 102))) >>> (126 - val2)) | sign;
    }
}
