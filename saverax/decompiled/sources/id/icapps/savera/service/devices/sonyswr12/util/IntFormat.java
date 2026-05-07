package id.icapps.savera.service.devices.sonyswr12.util;

/* loaded from: classes5.dex */
public enum IntFormat {
    UINT8(1, false),
    SINT8(1, true),
    UINT16(2, false),
    SINT16(2, true),
    UINT32(4, false),
    SINT32(4, true);

    final int bytesCount;
    final boolean isSigned;
    final long max;
    final long min;

    IntFormat(int bytesCount, boolean isSigned) {
        long min;
        this.bytesCount = bytesCount;
        this.isSigned = isSigned;
        int bitsCount = bytesCount * 8;
        long max = isSigned ? ((long) Math.pow(2.0d, bitsCount - 1)) - 1 : (long) (Math.pow(2.0d, bitsCount) - 1.0d);
        this.max = max;
        if (isSigned) {
            min = (long) (Math.pow(2.0d, bitsCount - 1) * (-1.0d));
        } else {
            min = 0;
        }
        this.min = min;
    }
}
