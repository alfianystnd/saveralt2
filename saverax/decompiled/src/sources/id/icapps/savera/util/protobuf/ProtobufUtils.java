package id.icapps.savera.util.protobuf;

import java.io.ByteArrayOutputStream;

/* loaded from: classes7.dex */
public class ProtobufUtils {
    public static byte[] encode_varint(int value) {
        if (value == 0) {
            return new byte[]{0};
        }
        ByteArrayOutputStream bytes = new ByteArrayOutputStream(4);
        while (value > 0) {
            byte newByte = (byte) (value & 127);
            value >>= 7;
            if (value != 0) {
                newByte = (byte) (newByte | 128);
            }
            bytes.write(newByte);
        }
        return bytes.toByteArray();
    }
}
