package co.nstant.in.cbor.encoder;

import co.nstant.in.cbor.CborEncoder;
import co.nstant.in.cbor.CborException;
import co.nstant.in.cbor.model.SinglePrecisionFloat;
import java.io.OutputStream;

/* loaded from: classes.dex */
public class SinglePrecisionFloatEncoder extends AbstractEncoder<SinglePrecisionFloat> {
    public SinglePrecisionFloatEncoder(CborEncoder encoder, OutputStream outputStream) {
        super(encoder, outputStream);
    }

    @Override // co.nstant.in.cbor.encoder.AbstractEncoder
    public void encode(SinglePrecisionFloat dataItem) throws CborException {
        int bits = Float.floatToRawIntBits(dataItem.getValue());
        write(-6, (byte) ((bits >> 24) & 255), (byte) ((bits >> 16) & 255), (byte) ((bits >> 8) & 255), (byte) ((bits >> 0) & 255));
    }
}
