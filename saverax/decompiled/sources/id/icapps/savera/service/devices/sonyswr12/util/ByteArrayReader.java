package id.icapps.savera.service.devices.sonyswr12.util;

/* loaded from: classes5.dex */
public class ByteArrayReader {
    public final byte[] byteArray;
    public int bytesRead = 0;

    public ByteArrayReader(byte[] array) {
        if (array == null || array.length <= 0) {
            throw new IllegalArgumentException("wrong byte array");
        }
        this.byteArray = (byte[]) array.clone();
    }

    public int getBytesLeft() {
        return this.byteArray.length - this.bytesRead;
    }

    public long readInt(IntFormat intFormat) {
        if (intFormat == null) {
            throw new IllegalArgumentException("wrong intFormat");
        }
        int i = 0;
        long n = 0;
        while (i < intFormat.bytesCount) {
            try {
                byte[] bArr = this.byteArray;
                int i2 = this.bytesRead;
                this.bytesRead = i2 + 1;
                long n2 = bArr[i2] & 255;
                int n3 = i + 1;
                n += n2 << (i * 8);
                i = n3;
            } catch (ArrayIndexOutOfBoundsException ex) {
                throw new RuntimeException("reading outside of byte array", ex.getCause());
            }
        }
        long n4 = n;
        if (intFormat.isSigned) {
            int n5 = intFormat.bytesCount * 8;
            long n42 = n;
            if (((1 << (n5 - 1)) & n) != 0) {
                long n43 = ((1 << (n5 - 1)) - (((1 << (n5 - 1)) - 1) & n)) * (-1);
                return n43;
            }
            return n42;
        }
        return n4;
    }

    public int readUint16() {
        return (int) readInt(IntFormat.UINT16);
    }

    public int readUint8() {
        return (int) readInt(IntFormat.UINT8);
    }
}
