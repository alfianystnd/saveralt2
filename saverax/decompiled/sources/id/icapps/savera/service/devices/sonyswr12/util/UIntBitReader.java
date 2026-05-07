package id.icapps.savera.service.devices.sonyswr12.util;

/* loaded from: classes5.dex */
public class UIntBitReader {
    private int offset;
    private final long value;

    public UIntBitReader(long value, int offset) {
        this.value = value;
        this.offset = offset;
    }

    public int read(int offset) {
        this.offset -= offset;
        if (this.offset < 0) {
            throw new IllegalArgumentException("Read out of range");
        }
        return (int) (((1 << offset) - 1) & (this.value >>> this.offset));
    }

    public boolean readBoolean() {
        if (read(1) != 0) {
            return true;
        }
        return false;
    }
}
