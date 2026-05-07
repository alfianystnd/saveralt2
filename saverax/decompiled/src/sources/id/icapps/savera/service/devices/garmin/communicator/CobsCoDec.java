package id.icapps.savera.service.devices.garmin.communicator;

import id.icapps.savera.devices.lefun.commands.NotificationCommand;
import java.nio.ByteBuffer;

/* loaded from: classes5.dex */
public class CobsCoDec {
    private static final long BUFFER_TIMEOUT = 1500;
    private final ByteBuffer byteBuffer = ByteBuffer.allocate(10000);
    private byte[] cobsDecodedMessage;
    private long lastUpdate;

    public void receivedBytes(byte[] bytes) {
        long now = System.currentTimeMillis();
        if (now - this.lastUpdate > BUFFER_TIMEOUT) {
            reset();
        }
        this.lastUpdate = now;
        this.byteBuffer.put(bytes);
        decode();
    }

    private void reset() {
        this.cobsDecodedMessage = null;
        this.byteBuffer.clear();
    }

    public byte[] retrieveMessage() {
        byte[] resultPacket = this.cobsDecodedMessage;
        this.cobsDecodedMessage = null;
        return resultPacket;
    }

    private void decode() {
        byte code;
        if (this.cobsDecodedMessage != null || this.byteBuffer.position() < 4 || this.byteBuffer.get(this.byteBuffer.position() - 1) != 0) {
            return;
        }
        this.byteBuffer.position(this.byteBuffer.position() - 1);
        this.byteBuffer.flip();
        if (this.byteBuffer.get() != 0) {
            return;
        }
        ByteBuffer decodedBytesBuffer = ByteBuffer.allocate(this.byteBuffer.limit());
        while (this.byteBuffer.hasRemaining() && (code = this.byteBuffer.get()) != 0) {
            int codeValue = code & 255;
            int payloadSize = codeValue - 1;
            for (int i = 0; i < payloadSize; i++) {
                decodedBytesBuffer.put(this.byteBuffer.get());
            }
            if (codeValue != 255 && this.byteBuffer.hasRemaining()) {
                decodedBytesBuffer.put((byte) 0);
            }
        }
        decodedBytesBuffer.flip();
        this.cobsDecodedMessage = new byte[decodedBytesBuffer.remaining()];
        decodedBytesBuffer.get(this.cobsDecodedMessage);
        this.byteBuffer.compact();
    }

    public byte[] encode(byte[] data) {
        ByteBuffer encodedBytesBuffer = ByteBuffer.allocate((data.length * 2) + 1);
        encodedBytesBuffer.put((byte) 0);
        ByteBuffer buffer = ByteBuffer.wrap(data);
        while (buffer.position() < buffer.limit()) {
            int startPos = buffer.position();
            int zeroIndex = buffer.position();
            while (buffer.hasRemaining() && buffer.get() != 0) {
                zeroIndex++;
            }
            int payloadSize = zeroIndex - startPos;
            while (payloadSize >= 254) {
                encodedBytesBuffer.put((byte) -1);
                encodedBytesBuffer.put(data, startPos, NotificationCommand.MAX_MESSAGE_LENGTH);
                payloadSize -= 254;
                startPos += NotificationCommand.MAX_MESSAGE_LENGTH;
            }
            encodedBytesBuffer.put((byte) (payloadSize + 1));
            encodedBytesBuffer.put(data, startPos, payloadSize);
            if (buffer.hasRemaining()) {
                zeroIndex++;
            }
            if (!buffer.hasRemaining() && payloadSize == 0) {
                break;
            }
            buffer.position(zeroIndex);
        }
        encodedBytesBuffer.put((byte) 0);
        encodedBytesBuffer.flip();
        byte[] encodedBytes = new byte[encodedBytesBuffer.remaining()];
        encodedBytesBuffer.get(encodedBytes);
        return encodedBytes;
    }
}
