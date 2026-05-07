package org.apache.commons.lang3;

import java.util.function.IntFunction;
import p010j$.util.Objects;

/* loaded from: classes19.dex */
public class CharUtils {

    /* renamed from: CR */
    public static final char f879CR = '\r';

    /* renamed from: LF */
    public static final char f880LF = '\n';
    public static final char NUL = 0;
    private static final String[] CHAR_STRING_ARRAY = new String[128];
    private static final char[] HEX_DIGITS = {'0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'a', 'b', 'c', 'd', 'e', 'f'};

    static {
        ArrayUtils.setAll(CHAR_STRING_ARRAY, new IntFunction() { // from class: org.apache.commons.lang3.CharUtils$$ExternalSyntheticLambda0
            @Override // java.util.function.IntFunction
            public final Object apply(int i) {
                String valueOf;
                valueOf = String.valueOf((char) i);
                return valueOf;
            }
        });
    }

    public static int compare(char x, char y) {
        return x - y;
    }

    public static boolean isAscii(char ch2) {
        return ch2 < 128;
    }

    public static boolean isAsciiAlpha(char ch2) {
        return isAsciiAlphaUpper(ch2) || isAsciiAlphaLower(ch2);
    }

    public static boolean isAsciiAlphaLower(char ch2) {
        return ch2 >= 'a' && ch2 <= 'z';
    }

    public static boolean isAsciiAlphanumeric(char ch2) {
        return isAsciiAlpha(ch2) || isAsciiNumeric(ch2);
    }

    public static boolean isAsciiAlphaUpper(char ch2) {
        return ch2 >= 'A' && ch2 <= 'Z';
    }

    public static boolean isAsciiControl(char ch2) {
        return ch2 < ' ' || ch2 == 127;
    }

    public static boolean isAsciiNumeric(char ch2) {
        return ch2 >= '0' && ch2 <= '9';
    }

    public static boolean isAsciiPrintable(char ch2) {
        return ch2 >= ' ' && ch2 < 127;
    }

    public static char toChar(Character ch2) {
        return ((Character) Objects.requireNonNull(ch2, "ch")).charValue();
    }

    public static char toChar(Character ch2, char defaultValue) {
        return ch2 != null ? ch2.charValue() : defaultValue;
    }

    public static char toChar(String str) {
        Validate.notEmpty(str, "The String must not be empty", new Object[0]);
        return str.charAt(0);
    }

    public static char toChar(String str, char defaultValue) {
        return StringUtils.isEmpty(str) ? defaultValue : str.charAt(0);
    }

    @Deprecated
    public static Character toCharacterObject(char c) {
        return Character.valueOf(c);
    }

    public static Character toCharacterObject(String str) {
        if (StringUtils.isEmpty(str)) {
            return null;
        }
        return Character.valueOf(str.charAt(0));
    }

    public static int toIntValue(char ch2) {
        if (!isAsciiNumeric(ch2)) {
            throw new IllegalArgumentException("The character " + ch2 + " is not in the range '0' - '9'");
        }
        return ch2 - '0';
    }

    public static int toIntValue(char ch2, int defaultValue) {
        return isAsciiNumeric(ch2) ? ch2 - '0' : defaultValue;
    }

    public static int toIntValue(Character ch2) {
        return toIntValue(toChar(ch2));
    }

    public static int toIntValue(Character ch2, int defaultValue) {
        return ch2 != null ? toIntValue(ch2.charValue(), defaultValue) : defaultValue;
    }

    public static String toString(char ch2) {
        if (ch2 < CHAR_STRING_ARRAY.length) {
            return CHAR_STRING_ARRAY[ch2];
        }
        return String.valueOf(ch2);
    }

    public static String toString(Character ch2) {
        if (ch2 != null) {
            return toString(ch2.charValue());
        }
        return null;
    }

    public static String unicodeEscaped(char ch2) {
        return "\\u" + HEX_DIGITS[(ch2 >> '\f') & 15] + HEX_DIGITS[(ch2 >> '\b') & 15] + HEX_DIGITS[(ch2 >> 4) & 15] + HEX_DIGITS[ch2 & 15];
    }

    public static String unicodeEscaped(Character ch2) {
        if (ch2 != null) {
            return unicodeEscaped(ch2.charValue());
        }
        return null;
    }

    @Deprecated
    public CharUtils() {
    }
}
