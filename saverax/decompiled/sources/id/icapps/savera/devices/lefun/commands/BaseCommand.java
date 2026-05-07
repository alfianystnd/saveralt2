package id.icapps.savera.devices.lefun.commands;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/* loaded from: classes15.dex */
public abstract class BaseCommand {
    public static final byte OP_GET = 0;
    public static final byte OP_SET = 1;

    protected abstract void deserializeParams(byte b, ByteBuffer byteBuffer);

    protected abstract byte serializeParams(ByteBuffer byteBuffer);

    public static byte calculateChecksum(byte[] data, int offset, int length) {
        int checksum = 0;
        for (int i = offset; i < offset + length; i++) {
            byte b = data[i];
            for (int j = 0; j < 8; j++) {
                if (((b ^ checksum) & 1) == 0) {
                    checksum >>= 1;
                } else {
                    checksum = ((checksum ^ 24) >> 1) | 128;
                }
                b = (byte) (b >> 1);
            }
        }
        return (byte) checksum;
    }

    public void deserialize(byte[] response) {
        if (response.length < 4 || response.length < response[1]) {
            throw new IllegalArgumentException("Response is too short");
        }
        if (calculateChecksum(response, 0, response[1] - 1) != response[response[1] - 1]) {
            throw new IllegalArgumentException("Incorrect message checksum");
        }
        ByteBuffer buffer = ByteBuffer.wrap(response, 3, response[1] - 4);
        buffer.order(ByteOrder.BIG_ENDIAN);
        deserializeParams(response[2], buffer);
    }

    public byte[] serialize() {
        ByteBuffer buffer = ByteBuffer.allocate(16);
        buffer.order(ByteOrder.BIG_ENDIAN);
        byte id2 = serializeParams(buffer);
        return makeCommand(id2, buffer);
    }

    protected byte[] makeCommand(byte id2, ByteBuffer params) {
        if (params.position() > 16) {
            throw new IllegalArgumentException("params is too long to fit");
        }
        int paramsLength = params.position();
        byte[] request = new byte[paramsLength + 4];
        request[0] = -85;
        request[1] = (byte) request.length;
        request[2] = id2;
        params.flip();
        params.get(request, 3, paramsLength);
        request[request.length - 1] = calculateChecksum(request, 0, request.length - 1);
        return request;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void throwUnexpectedLength() {
        throw new IllegalArgumentException("Unexpected parameters length");
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void validateId(byte id2, byte expectedId) {
        if (id2 != expectedId) {
            throw new IllegalArgumentException("Wrong command ID");
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void validateIdAndLength(byte id2, ByteBuffer params, byte expectedId, int expectedLength) {
        validateId(id2, expectedId);
        if (params.limit() - params.position() != expectedLength) {
            throwUnexpectedLength();
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean getBit(int value, int mask) {
        return (value & mask) != 0;
    }

    protected int setBit(int value, int mask, boolean set) {
        if (set) {
            return value | mask;
        }
        return (~mask) & value;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public short setBit(short value, int mask, boolean set) {
        if (set) {
            return (short) (value | mask);
        }
        return (short) ((~mask) & value);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public byte setBit(byte value, int mask, boolean set) {
        if (set) {
            return (byte) (value | mask);
        }
        return (byte) ((~mask) & value);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public int getLowestSetBitIndex(int value) {
        if (value == 0) {
            return -1;
        }
        int i = 0;
        while ((value & 1) == 0) {
            i++;
            value >>= 1;
        }
        return i;
    }
}
