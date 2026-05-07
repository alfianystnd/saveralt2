package id.icapps.savera.service.devices.garmin;

import java.nio.ByteBuffer;

/* loaded from: classes13.dex */
public final class ChecksumCalculator {
    private static final int[] CONSTANTS = {0, 52225, 55297, 5120, 61441, 15360, 10240, 58369, 40961, 27648, 30720, 46081, 20480, 39937, 34817, 17408};

    private ChecksumCalculator() {
    }

    public static int computeCrc(byte[] data, int offset, int length) {
        return computeCrc(0, data, offset, length);
    }

    public static int computeCrc(ByteBuffer byteBuffer, int offset, int length) {
        byteBuffer.rewind();
        byte[] data = new byte[length];
        byteBuffer.get(data);
        return computeCrc(0, data, offset, length);
    }

    public static int computeCrc(int initialCrc, byte[] data, int offset, int length) {
        int crc = initialCrc;
        for (int i = offset; i < offset + length; i++) {
            int b = data[i];
            int crc2 = (((crc >> 4) & 4095) ^ CONSTANTS[crc & 15]) ^ CONSTANTS[b & 15];
            crc = (((crc2 >> 4) & 4095) ^ CONSTANTS[crc2 & 15]) ^ CONSTANTS[(b >> 4) & 15];
        }
        return crc;
    }
}
