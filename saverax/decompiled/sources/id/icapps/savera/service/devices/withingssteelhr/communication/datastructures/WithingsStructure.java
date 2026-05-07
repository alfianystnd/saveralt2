package id.icapps.savera.service.devices.withingssteelhr.communication.datastructures;

import com.bumptech.glide.load.Key;
import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

/* loaded from: classes6.dex */
public abstract class WithingsStructure {
    protected static final short HEADER_SIZE = 4;

    protected abstract void fillinTypeSpecificData(ByteBuffer byteBuffer);

    public abstract short getLength();

    public abstract short getType();

    public boolean withEndOfMessage() {
        return false;
    }

    public byte[] getRawData() {
        short length = getLength();
        ByteBuffer rawDataBuffer = ByteBuffer.allocate(length);
        rawDataBuffer.putShort(getType());
        rawDataBuffer.putShort((short) (length - 4));
        fillinTypeSpecificData(rawDataBuffer);
        return rawDataBuffer.array();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void addStringAsBytesWithLengthByte(ByteBuffer buffer, String str) {
        if (str == null) {
            buffer.put((byte) 0);
            return;
        }
        byte[] stringAsBytes = str.getBytes(StandardCharsets.UTF_8);
        buffer.put((byte) stringAsBytes.length);
        buffer.put(stringAsBytes);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void fillFromRawData(byte[] rawData) {
        fillFromRawDataAsBuffer(ByteBuffer.wrap(rawData));
    }

    protected void fillFromRawDataAsBuffer(ByteBuffer rawDataBuffer) {
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public String getNextString(ByteBuffer byteBuffer) {
        int stringLength = (short) (byteBuffer.get() & 255);
        byte[] stringBytes = new byte[stringLength];
        byteBuffer.get(stringBytes);
        return new String(stringBytes, Charset.forName(Key.STRING_CHARSET_NAME));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public byte[] getNextByteArray(ByteBuffer byteBuffer) {
        int arrayLength = (short) (byteBuffer.get() & 255);
        byte[] nextByteArray = new byte[arrayLength];
        byteBuffer.get(nextByteArray);
        return nextByteArray;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public int[] getNextIntArray(ByteBuffer byteBuffer) {
        int arrayLength = (short) (byteBuffer.get() & 255);
        int[] nextIntArray = new int[arrayLength];
        for (int i = 0; i < arrayLength; i++) {
            nextIntArray[i] = byteBuffer.getInt();
        }
        return nextIntArray;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void addByteArrayWithLengthByte(ByteBuffer buffer, byte[] data) {
        buffer.put((byte) data.length);
        if (data.length != 0) {
            buffer.put(data);
        }
    }
}
