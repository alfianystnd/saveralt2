package co.nstant.in.cbor.builder;

import co.nstant.in.cbor.CborException;
import co.nstant.in.cbor.decoder.HalfPrecisionFloatDecoder;
import co.nstant.in.cbor.encoder.HalfPrecisionFloatEncoder;
import co.nstant.in.cbor.model.ByteString;
import co.nstant.in.cbor.model.DataItem;
import co.nstant.in.cbor.model.DoublePrecisionFloat;
import co.nstant.in.cbor.model.HalfPrecisionFloat;
import co.nstant.in.cbor.model.NegativeInteger;
import co.nstant.in.cbor.model.SimpleValue;
import co.nstant.in.cbor.model.SinglePrecisionFloat;
import co.nstant.in.cbor.model.Tag;
import co.nstant.in.cbor.model.UnicodeString;
import co.nstant.in.cbor.model.UnsignedInteger;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigInteger;

/* loaded from: classes.dex */
public abstract class AbstractBuilder<T> {
    private final T parent;

    public AbstractBuilder(T parent) {
        this.parent = parent;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public T getParent() {
        return this.parent;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void addChunk(DataItem dataItem) {
        throw new IllegalStateException();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public DataItem convert(long value) {
        if (value >= 0) {
            return new UnsignedInteger(value);
        }
        return new NegativeInteger(value);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public DataItem convert(BigInteger value) {
        if (value.signum() == -1) {
            return new NegativeInteger(value);
        }
        return new UnsignedInteger(value);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public DataItem convert(boolean value) {
        if (value) {
            return SimpleValue.TRUE;
        }
        return SimpleValue.FALSE;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public DataItem convert(byte[] bytes) {
        return new ByteString(bytes);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public DataItem convert(String string) {
        return new UnicodeString(string);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public DataItem convert(float value) {
        if (isHalfPrecisionEnough(value)) {
            return new HalfPrecisionFloat(value);
        }
        return new SinglePrecisionFloat(value);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public DataItem convert(double value) {
        return new DoublePrecisionFloat(value);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public Tag tag(long value) {
        return new Tag(value);
    }

    private boolean isHalfPrecisionEnough(float value) {
        try {
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            HalfPrecisionFloatEncoder encoder = getHalfPrecisionFloatEncoder(outputStream);
            encoder.encode(new HalfPrecisionFloat(value));
            byte[] bytes = outputStream.toByteArray();
            ByteArrayInputStream inputStream = new ByteArrayInputStream(bytes);
            HalfPrecisionFloatDecoder decoder = getHalfPrecisionFloatDecoder(inputStream);
            if (inputStream.read() == -1) {
                throw new CborException("unexpected end of stream");
            }
            HalfPrecisionFloat halfPrecisionFloat = decoder.decode(0);
            return value == halfPrecisionFloat.getValue();
        } catch (CborException e) {
            return false;
        }
    }

    protected HalfPrecisionFloatEncoder getHalfPrecisionFloatEncoder(OutputStream outputStream) {
        return new HalfPrecisionFloatEncoder(null, outputStream);
    }

    protected HalfPrecisionFloatDecoder getHalfPrecisionFloatDecoder(InputStream inputStream) {
        return new HalfPrecisionFloatDecoder(null, inputStream);
    }
}
