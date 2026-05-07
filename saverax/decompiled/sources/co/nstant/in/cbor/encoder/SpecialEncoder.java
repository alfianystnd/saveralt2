package co.nstant.in.cbor.encoder;

import co.nstant.in.cbor.CborEncoder;
import co.nstant.in.cbor.CborException;
import co.nstant.in.cbor.model.DoublePrecisionFloat;
import co.nstant.in.cbor.model.HalfPrecisionFloat;
import co.nstant.in.cbor.model.SimpleValue;
import co.nstant.in.cbor.model.SimpleValueType;
import co.nstant.in.cbor.model.SinglePrecisionFloat;
import co.nstant.in.cbor.model.Special;
import java.io.OutputStream;

/* loaded from: classes.dex */
public class SpecialEncoder extends AbstractEncoder<Special> {
    private final DoublePrecisionFloatEncoder doublePrecisionFloatEncoder;
    private final HalfPrecisionFloatEncoder halfPrecisionFloatEncoder;
    private final SinglePrecisionFloatEncoder singlePrecisionFloatEncoder;

    public SpecialEncoder(CborEncoder encoder, OutputStream outputStream) {
        super(encoder, outputStream);
        this.halfPrecisionFloatEncoder = new HalfPrecisionFloatEncoder(encoder, outputStream);
        this.singlePrecisionFloatEncoder = new SinglePrecisionFloatEncoder(encoder, outputStream);
        this.doublePrecisionFloatEncoder = new DoublePrecisionFloatEncoder(encoder, outputStream);
    }

    @Override // co.nstant.in.cbor.encoder.AbstractEncoder
    public void encode(Special dataItem) throws CborException {
        switch (dataItem.getSpecialType()) {
            case BREAK:
                write(255);
                return;
            case SIMPLE_VALUE:
                SimpleValue simpleValue = (SimpleValue) dataItem;
                switch (simpleValue.getSimpleValueType()) {
                    case FALSE:
                    case NULL:
                    case TRUE:
                    case UNDEFINED:
                        SimpleValueType type = simpleValue.getSimpleValueType();
                        write(type.getValue() | 224);
                        return;
                    case UNALLOCATED:
                        write(simpleValue.getValue() | 224);
                        return;
                    default:
                        return;
                }
            case UNALLOCATED:
                throw new CborException("Unallocated special type");
            case IEEE_754_HALF_PRECISION_FLOAT:
                if (!(dataItem instanceof HalfPrecisionFloat)) {
                    throw new CborException("Wrong data item type");
                }
                this.halfPrecisionFloatEncoder.encode((HalfPrecisionFloat) dataItem);
                return;
            case IEEE_754_SINGLE_PRECISION_FLOAT:
                if (!(dataItem instanceof SinglePrecisionFloat)) {
                    throw new CborException("Wrong data item type");
                }
                this.singlePrecisionFloatEncoder.encode((SinglePrecisionFloat) dataItem);
                return;
            case IEEE_754_DOUBLE_PRECISION_FLOAT:
                if (!(dataItem instanceof DoublePrecisionFloat)) {
                    throw new CborException("Wrong data item type");
                }
                this.doublePrecisionFloatEncoder.encode((DoublePrecisionFloat) dataItem);
                return;
            case SIMPLE_VALUE_NEXT_BYTE:
                if (!(dataItem instanceof SimpleValue)) {
                    throw new CborException("Wrong data item type");
                }
                SimpleValue simpleValueNextByte = (SimpleValue) dataItem;
                write(-8, (byte) simpleValueNextByte.getValue());
                return;
            default:
                return;
        }
    }
}
