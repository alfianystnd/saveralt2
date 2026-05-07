package co.nstant.in.cbor.encoder;

import co.nstant.in.cbor.CborEncoder;
import co.nstant.in.cbor.CborException;
import co.nstant.in.cbor.model.DoublePrecisionFloat;
import java.io.OutputStream;

/* loaded from: classes.dex */
public class DoublePrecisionFloatEncoder extends AbstractEncoder<DoublePrecisionFloat> {
    public DoublePrecisionFloatEncoder(CborEncoder encoder, OutputStream outputStream) {
        super(encoder, outputStream);
    }

    @Override // co.nstant.in.cbor.encoder.AbstractEncoder
    public void encode(DoublePrecisionFloat dataItem) throws CborException {
        long bits = Double.doubleToRawLongBits(dataItem.getValue());
        write(-5, (byte) ((bits >> 56) & 255), (byte) ((bits >> 48) & 255), (byte) ((bits >> 40) & 255), (byte) ((bits >> 32) & 255), (byte) ((bits >> 24) & 255), (byte) ((bits >> 16) & 255), (byte) ((bits >> 8) & 255), (byte) (255 & (bits >> 0)));
    }
}
