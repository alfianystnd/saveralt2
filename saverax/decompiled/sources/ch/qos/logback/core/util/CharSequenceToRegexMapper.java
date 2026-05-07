package ch.qos.logback.core.util;

import androidx.appcompat.app.AppCompatDelegate;
import id.icapps.savera.devices.huami.HuamiExtendedSampleProvider;
import id.icapps.savera.devices.pebble.PebbleIconID;
import java.text.DateFormatSymbols;

/* loaded from: classes.dex */
class CharSequenceToRegexMapper {
    DateFormatSymbols symbols = DateFormatSymbols.getInstance();

    static int[] findMinMaxLengthsInSymbols(String[] strArr) {
        int i = Integer.MAX_VALUE;
        int i2 = 0;
        for (String str : strArr) {
            int length = str.length();
            if (length != 0) {
                i = Math.min(i, length);
                i2 = Math.max(i2, length);
            }
        }
        return new int[]{i, i2};
    }

    private String getRegexForAmPms() {
        return symbolArrayToRegex(this.symbols.getAmPmStrings());
    }

    private String getRegexForLongDaysOfTheWeek() {
        return symbolArrayToRegex(this.symbols.getWeekdays());
    }

    private String getRegexForLongMonths() {
        return symbolArrayToRegex(this.symbols.getMonths());
    }

    private String getRegexForShortDaysOfTheWeek() {
        return symbolArrayToRegex(this.symbols.getShortWeekdays());
    }

    private String number(int i) {
        return "\\d{" + i + "}";
    }

    private String symbolArrayToRegex(String[] strArr) {
        int[] findMinMaxLengthsInSymbols = findMinMaxLengthsInSymbols(strArr);
        return ".{" + findMinMaxLengthsInSymbols[0] + "," + findMinMaxLengthsInSymbols[1] + "}";
    }

    String getRegexForShortMonths() {
        return symbolArrayToRegex(this.symbols.getShortMonths());
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public String toRegex(CharSequenceState charSequenceState) {
        int i = charSequenceState.occurrences;
        char c = charSequenceState.f141c;
        switch (charSequenceState.f141c) {
            case '\'':
                if (i == 1) {
                    return "";
                }
                throw new IllegalStateException("Too many single quotes");
            case '.':
                return "\\.";
            case 'D':
            case 'F':
            case 'H':
            case PebbleIconID.DISMISSED_PHONE_CALL /* 75 */:
            case PebbleIconID.SETTINGS /* 83 */:
            case 'W':
            case 'd':
            case 'h':
            case 'k':
            case AppCompatDelegate.FEATURE_SUPPORT_ACTION_BAR_OVERLAY /* 109 */:
            case 's':
            case 'w':
            case HuamiExtendedSampleProvider.TYPE_CUSTOM_DEEP_SLEEP /* 121 */:
                return number(i);
            case PebbleIconID.NOTIFICATION_SNAPCHAT /* 69 */:
                return i >= 4 ? getRegexForLongDaysOfTheWeek() : getRegexForShortDaysOfTheWeek();
            case PebbleIconID.NOTIFICATION_WECHAT /* 71 */:
            case HuamiExtendedSampleProvider.TYPE_CUSTOM_REM_SLEEP /* 122 */:
                return ".*";
            case PebbleIconID.NOTIFICATION_HIPCHAT /* 77 */:
                return i <= 2 ? number(i) : i == 3 ? getRegexForShortMonths() : getRegexForLongMonths();
            case 'Z':
                return "(\\+|-)\\d{4}";
            case '\\':
                throw new IllegalStateException("Forward slashes are not allowed");
            case PebbleIconID.THUMBS_UP /* 97 */:
                return getRegexForAmPms();
            default:
                return (i == 1 ? new StringBuilder().append("").append(c) : new StringBuilder().append(c).append("{").append(i).append("}")).toString();
        }
    }
}
