package id.icapps.savera.util;

/* loaded from: classes3.dex */
public class BcdUtil {
    public static byte toBcd8(int value) {
        int high = (value / 10) << 4;
        int low = value % 10;
        return (byte) (high | low);
    }

    public static int fromBcd8(byte value) {
        int high = ((value & 240) >> 4) * 10;
        int low = value & 15;
        return high + low;
    }
}
