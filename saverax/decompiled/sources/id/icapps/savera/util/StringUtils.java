package id.icapps.savera.util;

import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;

/* loaded from: classes3.dex */
public class StringUtils {
    public static String truncate(String s, int maxLength) {
        int length;
        if (s == null || (length = Math.min(s.length(), maxLength)) < 0) {
            return "";
        }
        return s.substring(0, length);
    }

    public static byte[] truncateToBytes(String s, int len) {
        String subString;
        if (isNullOrEmpty(s)) {
            return new byte[0];
        }
        int i = 0;
        do {
            i++;
            if (i >= s.length()) {
                break;
            }
            subString = s.substring(0, i + 1);
        } while (subString.getBytes(StandardCharsets.UTF_8).length <= len);
        return s.substring(0, i).getBytes(StandardCharsets.UTF_8);
    }

    public static int utf8ByteLength(String string, int length) {
        if (string == null) {
            return 0;
        }
        ByteBuffer outBuf = ByteBuffer.allocate(length);
        CharBuffer inBuf = CharBuffer.wrap(string.toCharArray());
        StandardCharsets.UTF_8.newEncoder().encode(inBuf, outBuf, true);
        return outBuf.position();
    }

    public static String pad(String s, int length) {
        return pad(s, length, ' ');
    }

    public static String pad(String s, int length, char padChar) {
        StringBuilder sBuilder = new StringBuilder(s);
        while (sBuilder.length() < length) {
            sBuilder.append(padChar);
        }
        String s2 = sBuilder.toString();
        return s2;
    }

    public static StringBuilder join(String separator, String... elements) {
        StringBuilder builder = new StringBuilder();
        if (elements == null) {
            return builder;
        }
        boolean hasAdded = false;
        for (String element : elements) {
            if (element != null && element.length() > 0) {
                if (hasAdded) {
                    builder.append(separator);
                }
                builder.append(element);
                hasAdded = true;
            }
        }
        return builder;
    }

    public static String getFirstOf(String first, String second) {
        if (first != null && !first.isEmpty()) {
            return first;
        }
        if (second != null) {
            return second;
        }
        return "";
    }

    public static boolean isNullOrEmpty(CharSequence string) {
        return string == null || string.length() == 0;
    }

    public static boolean isEmpty(CharSequence string) {
        return string != null && string.length() == 0;
    }

    public static String ensureNotNull(String message) {
        if (message != null) {
            return message;
        }
        return "";
    }

    public static String terminateNull(String input) {
        if (input != null && input.length() != 0) {
            char lastChar = input.charAt(input.length() - 1);
            if (lastChar == 0) {
                return input;
            }
            byte[] newArray = new byte[input.getBytes().length + 1];
            System.arraycopy(input.getBytes(), 0, newArray, 0, input.getBytes().length);
            newArray[newArray.length - 1] = 0;
            return new String(newArray);
        }
        return new String(new byte[]{0});
    }

    public static String untilNullTerminator(byte[] bytes, int startOffset) {
        for (int i = startOffset; i < bytes.length; i++) {
            if (bytes[i] == 0) {
                return new String(org.apache.commons.lang3.ArrayUtils.subarray(bytes, startOffset, i));
            }
        }
        return null;
    }

    public static String untilNullTerminator(ByteBuffer buf) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        while (buf.position() < buf.limit()) {
            byte b = buf.get();
            if (b == 0) {
                return baos.toString();
            }
            baos.write(b);
        }
        return null;
    }

    public static String bytesToHex(byte[] array) {
        return C2505GB.hexdump(array, 0, -1);
    }

    public static byte[] hexToBytes(String hexString) {
        if (hexString.length() % 2 == 1) {
            hexString = "0" + hexString;
        }
        byte[] bytes = new byte[hexString.length() / 2];
        for (int i = 0; i < bytes.length; i++) {
            String slice = hexString.substring(i * 2, (i * 2) + 2);
            bytes[i] = (byte) Integer.parseInt(slice, 16);
        }
        return bytes;
    }

    public static String shortenPackageName(String packageName) {
        String[] parts = packageName.split("\\.");
        StringBuilder result = new StringBuilder();
        int index = 0;
        while (true) {
            if (index >= parts.length) {
                break;
            }
            if (index == parts.length - 1) {
                result.append(parts[index]);
                break;
            }
            result.append(parts[index].charAt(0)).append(".");
            index++;
        }
        return result.toString();
    }
}
