package id.icapps.savera.util;

import java.util.Collection;

/* loaded from: classes3.dex */
public class ArrayUtils {
    public static boolean equals(byte[] first, byte[] second, int startIndex) {
        if (first == null) {
            throw new IllegalArgumentException("first must not be null");
        }
        if (second == null) {
            throw new IllegalArgumentException("second must not be null");
        }
        if (startIndex < 0) {
            throw new IllegalArgumentException("startIndex must be >= 0");
        }
        if (second.length + startIndex > first.length) {
            return false;
        }
        for (int i = 0; i < second.length; i++) {
            if (first[startIndex + i] != second[i]) {
                return false;
            }
        }
        return true;
    }

    public static int[] toIntArray(Collection<Integer> values) {
        if (values == null) {
            return null;
        }
        int i = 0;
        int[] result = new int[values.size()];
        for (Integer value : values) {
            result[i] = value.intValue();
            i++;
        }
        return result;
    }

    public static boolean startsWith(byte[] array, byte[] values) {
        return equals(array, values, 0);
    }

    public static String arrayToString(byte[] array) {
        StringBuilder stringBuilder = new StringBuilder();
        for (byte i : array) {
            stringBuilder.append(String.format("0x%02X ", Byte.valueOf(i)));
        }
        return stringBuilder.toString();
    }

    public static int indexOf(byte value, byte[] array) {
        return indexOf(value, array, 0, array.length);
    }

    public static int indexOf(byte value, byte[] array, int offset, int size) {
        for (int i = offset; i < offset + size; i++) {
            if (array[i] == value) {
                return i;
            }
        }
        return -1;
    }
}
