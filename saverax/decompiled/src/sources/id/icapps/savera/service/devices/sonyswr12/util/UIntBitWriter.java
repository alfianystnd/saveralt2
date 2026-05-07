package id.icapps.savera.service.devices.sonyswr12.util;

/* loaded from: classes5.dex */
public class UIntBitWriter {
    private long offset;
    private long value = 0;

    public UIntBitWriter(int offset) {
        this.offset = offset;
    }

    public void append(int offset, int value) {
        if (value < 0 || value > (1 << offset) - 1) {
            throw new IllegalArgumentException("value is out of range: " + value);
        }
        this.offset -= offset;
        if (this.offset < 0) {
            throw new IllegalArgumentException("Write offset out of range");
        }
        this.value |= value << ((int) this.offset);
    }

    public void appendBoolean(boolean b) {
        if (!b) {
            append(1, 0);
        } else {
            append(1, 1);
        }
    }

    public long getValue() {
        if (this.offset != 0) {
            throw new IllegalStateException("value is not complete yet: " + this.offset);
        }
        return this.value;
    }
}
