package id.icapps.savera.util.protobuf.messagefields;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

/* loaded from: classes10.dex */
public abstract class MessageField {
    int fieldNumber;
    FieldType fieldType;

    /* loaded from: classes10.dex */
    public enum FieldType {
        VARINT,
        INT_64_BIT,
        LENGTH_DELIMITED,
        START_GROUP,
        END_GROUP,
        INT_32_BIT
    }

    public abstract void encode(ByteArrayOutputStream byteArrayOutputStream) throws IOException;

    /* JADX INFO: Access modifiers changed from: protected */
    public MessageField(int fieldNumber, FieldType fieldType) {
        this.fieldNumber = fieldNumber;
        this.fieldType = fieldType;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public byte[] getStartBytes() {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream(4);
        byte result = (byte) (this.fieldType.ordinal() & 7);
        int fieldNumber = this.fieldNumber;
        byte result2 = (byte) (((fieldNumber & 15) << 3) | result);
        int fieldNumber2 = fieldNumber >> 4;
        if (fieldNumber2 > 0) {
            result2 = (byte) (result2 | 128);
        }
        bytes.write(result2);
        while (fieldNumber2 > 0) {
            byte newByte = (byte) (fieldNumber2 & 127);
            fieldNumber2 >>= 7;
            if (fieldNumber2 != 0) {
                newByte = (byte) (newByte | 128);
            }
            bytes.write(newByte);
        }
        return bytes.toByteArray();
    }

    public byte[] encodeToBytes() throws IOException {
        ByteArrayOutputStream os = new ByteArrayOutputStream();
        encode(os);
        return os.toByteArray();
    }
}
