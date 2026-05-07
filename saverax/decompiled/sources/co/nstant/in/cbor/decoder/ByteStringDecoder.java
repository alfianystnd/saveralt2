package co.nstant.in.cbor.decoder;

import co.nstant.in.cbor.CborDecoder;
import co.nstant.in.cbor.CborException;
import co.nstant.in.cbor.model.ByteString;
import co.nstant.in.cbor.model.DataItem;
import co.nstant.in.cbor.model.MajorType;
import co.nstant.in.cbor.model.Special;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;

/* loaded from: classes.dex */
public class ByteStringDecoder extends AbstractDecoder<ByteString> {
    public ByteStringDecoder(CborDecoder decoder, InputStream inputStream) {
        super(decoder, inputStream);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // co.nstant.in.cbor.decoder.AbstractDecoder
    public ByteString decode(int initialByte) throws CborException {
        long length = getLength(initialByte);
        if (length == -1) {
            if (this.decoder.isAutoDecodeInfinitiveByteStrings()) {
                return decodeInfinitiveLength();
            }
            ByteString byteString = new ByteString(null);
            byteString.setChunked(true);
            return byteString;
        }
        return decodeFixedLength(length);
    }

    private ByteString decodeInfinitiveLength() throws CborException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        while (true) {
            DataItem dataItem = this.decoder.decodeNext();
            if (dataItem == null) {
                throw new CborException("Unexpected end of stream");
            }
            MajorType majorType = dataItem.getMajorType();
            if (!Special.BREAK.equals(dataItem)) {
                if (majorType == MajorType.BYTE_STRING) {
                    ByteString byteString = (ByteString) dataItem;
                    byte[] byteArray = byteString.getBytes();
                    if (byteArray != null) {
                        bytes.write(byteArray, 0, byteArray.length);
                    }
                } else {
                    throw new CborException("Unexpected major type " + majorType);
                }
            } else {
                return new ByteString(bytes.toByteArray());
            }
        }
    }

    private ByteString decodeFixedLength(long length) throws CborException {
        return new ByteString(decodeBytes(length));
    }
}
