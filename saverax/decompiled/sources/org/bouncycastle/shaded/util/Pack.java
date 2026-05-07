package org.bouncycastle.shaded.util;

/* loaded from: classes6.dex */
public abstract class Pack {
    public static int bigEndianToInt(byte[] bs, int off) {
        int n = bs[off] << 24;
        int off2 = off + 1;
        int n2 = n | ((bs[off2] & 255) << 16);
        int off3 = off2 + 1;
        return n2 | ((bs[off3] & 255) << 8) | (bs[off3 + 1] & 255);
    }

    public static long bigEndianToLong(byte[] bs, int off) {
        int hi = bigEndianToInt(bs, off);
        int lo = bigEndianToInt(bs, off + 4);
        return ((hi & 4294967295L) << 32) | (4294967295L & lo);
    }

    public static int littleEndianToInt(byte[] bs, int off) {
        int n = bs[off] & 255;
        int off2 = off + 1;
        int n2 = n | ((bs[off2] & 255) << 8);
        int off3 = off2 + 1;
        return n2 | ((bs[off3] & 255) << 16) | (bs[off3 + 1] << 24);
    }

    public static void intToLittleEndian(int n, byte[] bs, int off) {
        bs[off] = (byte) n;
        int off2 = off + 1;
        bs[off2] = (byte) (n >>> 8);
        int off3 = off2 + 1;
        bs[off3] = (byte) (n >>> 16);
        bs[off3 + 1] = (byte) (n >>> 24);
    }
}
