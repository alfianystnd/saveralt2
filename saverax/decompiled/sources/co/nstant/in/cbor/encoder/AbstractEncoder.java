package co.nstant.in.cbor.encoder;

import android.support.v4.media.session.PlaybackStateCompat;
import co.nstant.in.cbor.CborEncoder;
import co.nstant.in.cbor.CborException;
import co.nstant.in.cbor.model.AdditionalInformation;
import co.nstant.in.cbor.model.ByteString;
import co.nstant.in.cbor.model.MajorType;
import co.nstant.in.cbor.model.Tag;
import java.io.IOException;
import java.io.OutputStream;
import java.math.BigInteger;

/* loaded from: classes.dex */
public abstract class AbstractEncoder<T> {
    protected final CborEncoder encoder;
    private final OutputStream outputStream;

    public abstract void encode(T t) throws CborException;

    public AbstractEncoder(CborEncoder encoder, OutputStream outputStream) {
        this.encoder = encoder;
        this.outputStream = outputStream;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void encodeTypeChunked(MajorType majorType) throws CborException {
        int symbol = majorType.getValue() << 5;
        try {
            this.outputStream.write(symbol | AdditionalInformation.INDEFINITE.getValue());
        } catch (IOException ioException) {
            throw new CborException(ioException);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void encodeTypeAndLength(MajorType majorType, long length) throws CborException {
        int symbol = majorType.getValue() << 5;
        if (length <= 23) {
            write((byte) (symbol | length));
            return;
        }
        if (length <= 255) {
            write((byte) (symbol | AdditionalInformation.ONE_BYTE.getValue()), (byte) length);
            return;
        }
        if (length <= 65535) {
            write((byte) (symbol | AdditionalInformation.TWO_BYTES.getValue()), (byte) (length >> 8), (byte) (255 & length));
        } else if (length <= 4294967295L) {
            write((byte) (symbol | AdditionalInformation.FOUR_BYTES.getValue()), (byte) ((length >> 24) & 255), (byte) ((length >> 16) & 255), (byte) ((length >> 8) & 255), (byte) (255 & length));
        } else {
            write((byte) (symbol | AdditionalInformation.EIGHT_BYTES.getValue()), (byte) ((length >> 56) & 255), (byte) ((length >> 48) & 255), (byte) ((length >> 40) & 255), (byte) ((length >> 32) & 255), (byte) ((length >> 24) & 255), (byte) ((length >> 16) & 255), (byte) ((length >> 8) & 255), (byte) (255 & length));
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void encodeTypeAndLength(MajorType majorType, BigInteger length) throws CborException {
        boolean negative = majorType == MajorType.NEGATIVE_INTEGER;
        int symbol = majorType.getValue() << 5;
        if (length.compareTo(BigInteger.valueOf(24L)) == -1) {
            write(length.intValue() | symbol);
            return;
        }
        if (length.compareTo(BigInteger.valueOf(256L)) == -1) {
            write((byte) (symbol | AdditionalInformation.ONE_BYTE.getValue()), (byte) length.intValue());
            return;
        }
        if (length.compareTo(BigInteger.valueOf(PlaybackStateCompat.ACTION_PREPARE_FROM_SEARCH)) == -1) {
            int symbol2 = symbol | AdditionalInformation.TWO_BYTES.getValue();
            long twoByteValue = length.longValue();
            write((byte) symbol2, (byte) (twoByteValue >> 8), (byte) (twoByteValue & 255));
        } else if (length.compareTo(BigInteger.valueOf(4294967296L)) == -1) {
            int symbol3 = symbol | AdditionalInformation.FOUR_BYTES.getValue();
            long fourByteValue = length.longValue();
            write((byte) symbol3, (byte) ((fourByteValue >> 24) & 255), (byte) ((fourByteValue >> 16) & 255), (byte) ((fourByteValue >> 8) & 255), (byte) (fourByteValue & 255));
        } else if (length.compareTo(new BigInteger("18446744073709551616")) == -1) {
            int symbol4 = symbol | AdditionalInformation.EIGHT_BYTES.getValue();
            BigInteger mask = BigInteger.valueOf(255L);
            write((byte) symbol4, length.shiftRight(56).and(mask).byteValue(), length.shiftRight(48).and(mask).byteValue(), length.shiftRight(40).and(mask).byteValue(), length.shiftRight(32).and(mask).byteValue(), length.shiftRight(24).and(mask).byteValue(), length.shiftRight(16).and(mask).byteValue(), length.shiftRight(8).and(mask).byteValue(), length.and(mask).byteValue());
        } else {
            if (negative) {
                this.encoder.encode(new Tag(3L));
            } else {
                this.encoder.encode(new Tag(2L));
            }
            this.encoder.encode(new ByteString(length.toByteArray()));
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void write(int b) throws CborException {
        try {
            this.outputStream.write(b);
        } catch (IOException ioException) {
            throw new CborException(ioException);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void write(byte... bytes) throws CborException {
        try {
            this.outputStream.write(bytes);
        } catch (IOException ioException) {
            throw new CborException(ioException);
        }
    }
}
