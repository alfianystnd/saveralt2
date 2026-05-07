package id.icapps.savera.service.devices.garmin.messages;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/* loaded from: classes8.dex */
public class MessageWriter {
    private static final int DEFAULT_BUFFER_SIZE = 16384;
    private final ByteBuffer byteBuffer;

    public MessageWriter() {
        this(16384);
    }

    public MessageWriter(int bufferSize) {
        this.byteBuffer = ByteBuffer.allocate(bufferSize);
        this.byteBuffer.order(ByteOrder.LITTLE_ENDIAN);
    }

    public MessageWriter(ByteBuffer byteBuffer) {
        this.byteBuffer = byteBuffer;
        this.byteBuffer.clear();
        this.byteBuffer.order(ByteOrder.LITTLE_ENDIAN);
    }

    public void setByteOrder(ByteOrder byteOrder) {
        this.byteBuffer.order(byteOrder);
    }

    public void writeByte(int value) {
        this.byteBuffer.put((byte) value);
    }

    public void writeShort(int value) {
        this.byteBuffer.putShort((short) value);
    }

    public void writeInt(int value) {
        this.byteBuffer.putInt(value);
    }

    public void writeLong(long value) {
        this.byteBuffer.putLong(value);
    }

    public void writeFloat32(float value) {
        this.byteBuffer.putFloat(value);
    }

    public void writeFloat64(double value) {
        this.byteBuffer.putDouble(value);
    }

    public void writeString(String value) {
        byte[] bytes = value.getBytes(StandardCharsets.UTF_8);
        int size = bytes.length;
        if (size > 255) {
            throw new IllegalArgumentException("Too long string");
        }
        this.byteBuffer.put((byte) size);
        this.byteBuffer.put(bytes);
    }

    public byte[] getBytes() {
        return this.byteBuffer.hasRemaining() ? Arrays.copyOf(this.byteBuffer.array(), this.byteBuffer.position()) : this.byteBuffer.array();
    }

    public byte[] peekBytes() {
        return this.byteBuffer.array();
    }

    public int getSize() {
        return this.byteBuffer.position();
    }

    public int getLimit() {
        return this.byteBuffer.limit();
    }

    public void writeBytes(byte[] bytes) {
        writeBytes(bytes, 0, bytes.length);
    }

    public void writeBytes(byte[] bytes, int offset, int size) {
        this.byteBuffer.put(Arrays.copyOfRange(bytes, offset, offset + size));
    }
}
