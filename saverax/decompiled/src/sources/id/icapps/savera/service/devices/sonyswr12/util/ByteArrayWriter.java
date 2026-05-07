package id.icapps.savera.service.devices.sonyswr12.util;

import java.util.Arrays;

/* loaded from: classes5.dex */
public class ByteArrayWriter {
    public byte[] byteArray;
    private int bytesWritten = 0;

    private void addIntToValue(long n, IntFormat intFormat) {
        for (int i = 0; i < intFormat.bytesCount; i++) {
            byte[] bArr = this.byteArray;
            int i2 = this.bytesWritten;
            this.bytesWritten = i2 + 1;
            bArr[i2] = (byte) ((n >> (i * 8)) & 255);
        }
    }

    public void appendUint16(int n) {
        appendValue(n, IntFormat.UINT16);
    }

    public void appendUint32(long n) {
        appendValue(n, IntFormat.UINT32);
    }

    public void appendUint8(int n) {
        appendValue(n, IntFormat.UINT8);
    }

    public void appendValue(long lng, IntFormat intFormat) {
        if (intFormat == null) {
            throw new IllegalArgumentException("wrong int format");
        }
        if (lng > intFormat.max || lng < intFormat.min) {
            throw new IllegalArgumentException("wrong value for intFormat. max: " + intFormat.max + " min: " + intFormat.min + " value: " + lng);
        }
        increaseByteArray(intFormat.bytesCount);
        long n = lng;
        if (intFormat.isSigned) {
            int n2 = intFormat.bytesCount * 8;
            n = lng;
            if (lng < 0) {
                n = (1 << (n2 - 1)) + (((1 << (n2 - 1)) - 1) & lng);
            }
        }
        addIntToValue(n, intFormat);
    }

    public void increaseByteArray(int n) {
        if (this.byteArray == null) {
            this.byteArray = new byte[n];
        } else {
            this.byteArray = Arrays.copyOf(this.byteArray, this.byteArray.length + n);
        }
    }

    public byte[] getByteArray() {
        return (byte[]) this.byteArray.clone();
    }
}
