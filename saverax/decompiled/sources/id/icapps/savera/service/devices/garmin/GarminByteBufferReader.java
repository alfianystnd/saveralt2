package id.icapps.savera.service.devices.garmin;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;

/* loaded from: classes13.dex */
public class GarminByteBufferReader {
    protected final ByteBuffer byteBuffer;

    public GarminByteBufferReader(byte[] data) {
        this.byteBuffer = ByteBuffer.wrap(data);
    }

    public int remaining() {
        return this.byteBuffer.remaining();
    }

    public ByteBuffer asReadOnlyBuffer() {
        return this.byteBuffer.asReadOnlyBuffer();
    }

    public void setByteOrder(ByteOrder byteOrder) {
        this.byteBuffer.order(byteOrder);
    }

    public int readByte() {
        return GarminByteBufferReader$$ExternalSyntheticBackport1.m612m(this.byteBuffer.get());
    }

    public int getPosition() {
        return this.byteBuffer.position();
    }

    public int readShort() {
        return GarminByteBufferReader$$ExternalSyntheticBackport0.m611m(this.byteBuffer.getShort());
    }

    public int readInt() {
        return this.byteBuffer.getInt();
    }

    public long readLong() {
        return this.byteBuffer.getLong();
    }

    public float readFloat32() {
        return this.byteBuffer.getFloat();
    }

    public double readFloat64() {
        return this.byteBuffer.getDouble();
    }

    public String readString() {
        int size = readByte();
        byte[] bytes = new byte[size];
        this.byteBuffer.get(bytes);
        return new String(bytes, StandardCharsets.UTF_8);
    }

    public String readNullTerminatedString() {
        int position = this.byteBuffer.position();
        int size = 0;
        while (this.byteBuffer.hasRemaining() && this.byteBuffer.get() != 0) {
            size++;
        }
        this.byteBuffer.position(position);
        byte[] bytes = new byte[size];
        this.byteBuffer.get(bytes);
        return new String(bytes, StandardCharsets.UTF_8);
    }

    public byte[] readBytes(int size) {
        byte[] bytes = new byte[size];
        this.byteBuffer.get(bytes);
        return bytes;
    }
}
