package co.nstant.in.cbor.decoder;

import co.nstant.in.cbor.CborDecoder;
import co.nstant.in.cbor.CborException;
import co.nstant.in.cbor.model.DataItem;
import co.nstant.in.cbor.model.MajorType;
import co.nstant.in.cbor.model.Special;
import co.nstant.in.cbor.model.UnicodeString;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/* loaded from: classes.dex */
public class UnicodeStringDecoder extends AbstractDecoder<UnicodeString> {
    public UnicodeStringDecoder(CborDecoder decoder, InputStream inputStream) {
        super(decoder, inputStream);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // co.nstant.in.cbor.decoder.AbstractDecoder
    public UnicodeString decode(int initialByte) throws CborException {
        long length = getLength(initialByte);
        if (length == -1) {
            if (this.decoder.isAutoDecodeInfinitiveUnicodeStrings()) {
                return decodeInfinitiveLength();
            }
            UnicodeString unicodeString = new UnicodeString(null);
            unicodeString.setChunked(true);
            return unicodeString;
        }
        return decodeFixedLength(length);
    }

    private UnicodeString decodeInfinitiveLength() throws CborException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        while (true) {
            DataItem dataItem = this.decoder.decodeNext();
            if (dataItem == null) {
                throw new CborException("Unexpected end of stream");
            }
            MajorType majorType = dataItem.getMajorType();
            if (!Special.BREAK.equals(dataItem)) {
                if (majorType == MajorType.UNICODE_STRING) {
                    UnicodeString unicodeString = (UnicodeString) dataItem;
                    byte[] byteArray = unicodeString.toString().getBytes(StandardCharsets.UTF_8);
                    bytes.write(byteArray, 0, byteArray.length);
                } else {
                    throw new CborException("Unexpected major type " + majorType);
                }
            } else {
                return new UnicodeString(new String(bytes.toByteArray(), StandardCharsets.UTF_8));
            }
        }
    }

    private UnicodeString decodeFixedLength(long length) throws CborException {
        return new UnicodeString(new String(decodeBytes(length), StandardCharsets.UTF_8));
    }
}
