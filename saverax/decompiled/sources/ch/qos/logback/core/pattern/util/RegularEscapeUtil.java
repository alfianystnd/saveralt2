package ch.qos.logback.core.pattern.util;

import id.icapps.savera.devices.pebble.PebbleIconID;
import org.apache.commons.lang3.CharUtils;

/* loaded from: classes.dex */
public class RegularEscapeUtil implements IEscapeUtil {
    public static String basicEscape(String str) {
        int length = str.length();
        StringBuilder sb = new StringBuilder(length);
        int i = 0;
        while (i < length) {
            int i2 = i + 1;
            char charAt = str.charAt(i);
            if (charAt == '\\') {
                int i3 = i2 + 1;
                char charAt2 = str.charAt(i2);
                if (charAt2 == 'n') {
                    i2 = i3;
                    charAt = '\n';
                } else if (charAt2 == 'r') {
                    i2 = i3;
                    charAt = CharUtils.f879CR;
                } else if (charAt2 == 't') {
                    i2 = i3;
                    charAt = '\t';
                } else if (charAt2 == 'f') {
                    i2 = i3;
                    charAt = '\f';
                } else {
                    i2 = i3;
                    charAt = charAt2;
                }
            }
            sb.append(charAt);
            i = i2;
        }
        return sb.toString();
    }

    /* JADX WARN: Failed to find 'out' block for switch in B:6:0x000a. Please report as an issue. */
    @Override // ch.qos.logback.core.pattern.util.IEscapeUtil
    public void escape(String str, StringBuffer stringBuffer, char c, int i) {
        char c2;
        if (str.indexOf(c) < 0) {
            switch (c) {
                case '\\':
                    break;
                case PebbleIconID.DURING_PHONE_CALL_CENTERED /* 95 */:
                    return;
                case PebbleIconID.NOTIFICATION_FACETIME /* 110 */:
                    c2 = '\n';
                    stringBuffer.append(c2);
                    return;
                case PebbleIconID.NOTIFICATION_IOS_PHOTOS /* 114 */:
                    c2 = CharUtils.f879CR;
                    stringBuffer.append(c2);
                    return;
                case PebbleIconID.NOTIFICATION_SLACK /* 116 */:
                    c2 = '\t';
                    stringBuffer.append(c2);
                    return;
                default:
                    throw new IllegalArgumentException("Illegal char '" + c + " at column " + i + ". Only \\\\, \\_" + formatEscapeCharsForListing(str) + ", \\t, \\n, \\r combinations are allowed as escape characters.");
            }
        }
        stringBuffer.append(c);
    }

    String formatEscapeCharsForListing(String str) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < str.length(); i++) {
            sb.append(", \\").append(str.charAt(i));
        }
        return sb.toString();
    }
}
