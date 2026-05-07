package id.icapps.savera.devices.huawei;

import id.icapps.savera.util.StringUtils;

/* compiled from: HuaweiTLV.java */
/* loaded from: classes15.dex */
final class VarInt {
    int dValue;
    byte[] eValue;
    int size;

    public VarInt(byte[] src, int offset) {
        this.dValue = getVarIntValue(src, offset);
        this.eValue = putVarIntValue(this.dValue);
        this.size = this.eValue.length;
    }

    public String toString() {
        return "VarInt(dValue: " + this.dValue + ", size: " + this.size + ", eValue: " + StringUtils.bytesToHex(this.eValue) + ")";
    }

    public static int getVarIntSize(int value) {
        int result = 0;
        do {
            result++;
            value >>>= 7;
        } while (value != 0);
        return result;
    }

    public static int getVarIntValue(byte[] src, int offset) {
        int result = 0;
        while (true) {
            int b = src[offset];
            int result2 = result + (b & 127);
            if ((b & 128) != 0) {
                result = result2 << 7;
                offset++;
            } else {
                return result2;
            }
        }
    }

    public static byte[] putVarIntValue(int value) {
        int size = getVarIntSize(value);
        byte[] result = new byte[size];
        result[size - 1] = (byte) (value & 127);
        for (int offset = size - 2; offset >= 0; offset--) {
            value >>>= 7;
            result[offset] = (byte) ((value & 127) | 128);
        }
        return result;
    }
}
