package org.apache.commons.lang3.time;

import androidx.appcompat.app.AppCompatDelegate;
import id.icapps.savera.devices.huami.HuamiExtendedSampleProvider;
import id.icapps.savera.devices.pebble.PebbleIconID;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.TimeZone;
import java.util.function.Predicate;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.Validate;
import org.apache.commons.lang3.time.DurationFormatUtils;
import p010j$.util.Objects;
import p010j$.util.function.Predicate$CC;
import p010j$.util.stream.Stream;

/* loaded from: classes19.dex */
public class DurationFormatUtils {

    /* renamed from: H */
    static final String f887H = "H";
    private static final int HOURS_PER_DAY = 24;
    public static final String ISO_EXTENDED_FORMAT_PATTERN = "'P'yyyy'Y'M'M'd'DT'H'H'm'M's.SSS'S'";

    /* renamed from: M */
    static final String f888M = "M";
    private static final int MINUTES_PER_HOUR = 60;

    /* renamed from: S */
    static final String f889S = "S";
    private static final int SECONDS_PER_MINUTES = 60;

    /* renamed from: d */
    static final String f890d = "d";

    /* renamed from: m */
    static final String f891m = "m";

    /* renamed from: s */
    static final String f892s = "s";

    /* renamed from: y */
    static final String f893y = "y";

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes19.dex */
    public static class Token {
        private static final Token[] EMPTY_ARRAY = new Token[0];
        private int count = 1;
        private int optionalIndex;
        private final CharSequence value;

        static boolean containsTokenWithValue(Token[] tokens, final Object value) {
            return Stream.CC.m851of((Object[]) tokens).anyMatch(new Predicate() { // from class: org.apache.commons.lang3.time.DurationFormatUtils$Token$$ExternalSyntheticLambda0
                @Override // java.util.function.Predicate
                public /* synthetic */ Predicate and(Predicate predicate) {
                    return Predicate$CC.$default$and(this, predicate);
                }

                @Override // java.util.function.Predicate
                public /* synthetic */ Predicate negate() {
                    return Predicate$CC.$default$negate(this);
                }

                @Override // java.util.function.Predicate
                /* renamed from: or */
                public /* synthetic */ Predicate mo298or(Predicate predicate) {
                    return Predicate$CC.$default$or(this, predicate);
                }

                @Override // java.util.function.Predicate
                public final boolean test(Object obj) {
                    return DurationFormatUtils.Token.lambda$containsTokenWithValue$0(value, (DurationFormatUtils.Token) obj);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        public static /* synthetic */ boolean lambda$containsTokenWithValue$0(Object value, Token token) {
            return token.getValue() == value;
        }

        Token(CharSequence value, boolean optional, int optionalIndex) {
            this.optionalIndex = -1;
            this.value = (CharSequence) Objects.requireNonNull(value, "value");
            if (optional) {
                this.optionalIndex = optionalIndex;
            }
        }

        public boolean equals(Object obj2) {
            if (!(obj2 instanceof Token)) {
                return false;
            }
            Token tok2 = (Token) obj2;
            if (this.value.getClass() != tok2.value.getClass() || this.count != tok2.count) {
                return false;
            }
            if (this.value instanceof StringBuilder) {
                return this.value.toString().equals(tok2.value.toString());
            }
            if (this.value instanceof Number) {
                return this.value.equals(tok2.value);
            }
            return this.value == tok2.value;
        }

        int getCount() {
            return this.count;
        }

        Object getValue() {
            return this.value;
        }

        public int hashCode() {
            return this.value.hashCode();
        }

        void increment() {
            this.count++;
        }

        public String toString() {
            return StringUtils.repeat(this.value.toString(), this.count);
        }
    }

    static String format(Token[] tokens, long years, long months, long days, long hours, long minutes, long seconds, long milliseconds, boolean padWithZeros) {
        int optionalStart;
        StringBuilder buffer;
        int optionalIndex;
        boolean lastOutputSeconds;
        long j;
        int i;
        int i2;
        boolean lastOutputSeconds2;
        boolean lastOutputZero;
        Token[] tokenArr = tokens;
        long j2 = years;
        long j3 = months;
        long j4 = days;
        boolean z = padWithZeros;
        StringBuilder buffer2 = new StringBuilder();
        boolean lastOutputSeconds3 = false;
        boolean lastOutputZero2 = false;
        int optionalStart2 = -1;
        boolean firstOptionalNonLiteral = false;
        boolean inOptional = false;
        int length = tokenArr.length;
        int optionalIndex2 = -1;
        int i3 = 0;
        while (i3 < length) {
            Token token = tokenArr[i3];
            Object value = token.getValue();
            int i4 = i3;
            boolean isLiteral = value instanceof StringBuilder;
            int i5 = length;
            int count = token.getCount();
            if (optionalIndex2 != token.optionalIndex) {
                int optionalIndex3 = token.optionalIndex;
                if (optionalIndex3 > -1) {
                    optionalStart = buffer2.length();
                    lastOutputZero2 = false;
                    firstOptionalNonLiteral = false;
                    inOptional = true;
                    optionalIndex2 = optionalIndex3;
                } else {
                    optionalIndex2 = optionalIndex3;
                    inOptional = false;
                    optionalStart = optionalStart2;
                }
            } else {
                optionalStart = optionalStart2;
            }
            if (!isLiteral) {
                buffer = buffer2;
                optionalIndex = optionalIndex2;
                if (value.equals(f893y)) {
                    boolean lastOutputZero3 = j2 == 0;
                    if (inOptional && lastOutputZero3) {
                        lastOutputSeconds3 = false;
                    } else {
                        lastOutputSeconds3 = false;
                        buffer.append(paddedValue(j2, z, count));
                    }
                    lastOutputZero2 = lastOutputZero3;
                    lastOutputSeconds = z;
                    i = i4;
                    i2 = i5;
                    j = minutes;
                } else if (value.equals("M")) {
                    boolean lastOutputZero4 = j3 == 0;
                    if (!inOptional || !lastOutputZero4) {
                        buffer.append(paddedValue(j3, z, count));
                    }
                    lastOutputSeconds3 = false;
                    lastOutputZero2 = lastOutputZero4;
                    lastOutputSeconds = z;
                    i = i4;
                    i2 = i5;
                    j = minutes;
                } else {
                    if (value.equals("d")) {
                        lastOutputSeconds2 = false;
                        lastOutputZero = j4 == 0;
                        if (!inOptional || !lastOutputZero) {
                            buffer.append(paddedValue(j4, z, count));
                        }
                    } else if (value.equals(f887H)) {
                        lastOutputSeconds2 = false;
                        lastOutputZero = hours == 0;
                        if (!inOptional || !lastOutputZero) {
                            buffer.append(paddedValue(hours, z, count));
                        }
                    } else if (value.equals(f891m)) {
                        j = minutes;
                        boolean lastOutputZero5 = j == 0;
                        if (inOptional && lastOutputZero5) {
                            lastOutputSeconds = padWithZeros;
                            lastOutputSeconds3 = false;
                        } else {
                            lastOutputSeconds = padWithZeros;
                            lastOutputSeconds3 = false;
                            buffer.append(paddedValue(j, lastOutputSeconds, count));
                        }
                        lastOutputZero2 = lastOutputZero5;
                        i = i4;
                        i2 = i5;
                    } else {
                        lastOutputSeconds = z;
                        j = minutes;
                        if (value.equals(f892s)) {
                            i = i4;
                            boolean lastOutputZero6 = seconds == 0;
                            if (inOptional && lastOutputZero6) {
                                lastOutputSeconds3 = true;
                            } else {
                                lastOutputSeconds3 = true;
                                buffer.append(paddedValue(seconds, lastOutputSeconds, count));
                            }
                            lastOutputZero2 = lastOutputZero6;
                            i2 = i5;
                        } else {
                            i = i4;
                            if (value.equals("S")) {
                                i2 = i5;
                                lastOutputZero2 = milliseconds == 0;
                                if (!inOptional || !lastOutputZero2) {
                                    if (lastOutputSeconds3) {
                                        int width = lastOutputSeconds ? Math.max(3, count) : 3;
                                        buffer.append(paddedValue(milliseconds, true, width));
                                    } else {
                                        buffer.append(paddedValue(milliseconds, lastOutputSeconds, count));
                                    }
                                }
                                lastOutputSeconds3 = false;
                            } else {
                                i2 = i5;
                            }
                        }
                    }
                    lastOutputSeconds3 = lastOutputSeconds2;
                    lastOutputZero2 = lastOutputZero;
                    lastOutputSeconds = z;
                    i = i4;
                    i2 = i5;
                    j = minutes;
                }
            } else if (inOptional && lastOutputZero2) {
                lastOutputSeconds = z;
                buffer = buffer2;
                i = i4;
                i2 = i5;
                optionalIndex = optionalIndex2;
                j = minutes;
            } else {
                buffer = buffer2;
                buffer.append(value.toString());
                optionalIndex = optionalIndex2;
                lastOutputSeconds = z;
                i = i4;
                i2 = i5;
                j = minutes;
            }
            if (inOptional && !isLiteral && !firstOptionalNonLiteral) {
                if (lastOutputZero2) {
                    buffer.delete(optionalStart, buffer.length());
                }
                firstOptionalNonLiteral = true;
            }
            i3 = i + 1;
            tokenArr = tokens;
            j2 = years;
            j3 = months;
            length = i2;
            optionalStart2 = optionalStart;
            j4 = days;
            z = lastOutputSeconds;
            optionalIndex2 = optionalIndex;
            buffer2 = buffer;
        }
        return buffer2.toString();
    }

    public static String formatDuration(long durationMillis, String format) {
        return formatDuration(durationMillis, format, true);
    }

    public static String formatDuration(long durationMillis, String format, boolean padWithZeros) {
        long seconds;
        long milliseconds;
        Validate.inclusiveBetween(0L, Long.MAX_VALUE, durationMillis, "durationMillis must not be negative");
        Token[] tokens = lexx(format);
        long days = 0;
        long hours = 0;
        long minutes = 0;
        long milliseconds2 = durationMillis;
        if (Token.containsTokenWithValue(tokens, "d")) {
            days = milliseconds2 / 86400000;
            milliseconds2 -= 86400000 * days;
        }
        if (Token.containsTokenWithValue(tokens, f887H)) {
            hours = milliseconds2 / 3600000;
            milliseconds2 -= 3600000 * hours;
        }
        if (Token.containsTokenWithValue(tokens, f891m)) {
            minutes = milliseconds2 / 60000;
            milliseconds2 -= 60000 * minutes;
        }
        if (!Token.containsTokenWithValue(tokens, f892s)) {
            seconds = 0;
            milliseconds = milliseconds2;
        } else {
            long seconds2 = milliseconds2 / 1000;
            seconds = seconds2;
            milliseconds = milliseconds2 - (1000 * seconds2);
        }
        return format(tokens, 0L, 0L, days, hours, minutes, seconds, milliseconds, padWithZeros);
    }

    public static String formatDurationHMS(long durationMillis) {
        return formatDuration(durationMillis, "HH:mm:ss.SSS");
    }

    public static String formatDurationISO(long durationMillis) {
        return formatDuration(durationMillis, ISO_EXTENDED_FORMAT_PATTERN, false);
    }

    public static String formatDurationWords(long durationMillis, boolean suppressLeadingZeroElements, boolean suppressTrailingZeroElements) {
        String duration = formatDuration(durationMillis, "d' days 'H' hours 'm' minutes 's' seconds'");
        if (suppressLeadingZeroElements) {
            duration = StringUtils.SPACE + duration;
            String tmp = StringUtils.replaceOnce(duration, " 0 days", "");
            if (tmp.length() != duration.length()) {
                duration = tmp;
                String tmp2 = StringUtils.replaceOnce(duration, " 0 hours", "");
                if (tmp2.length() != duration.length()) {
                    duration = StringUtils.replaceOnce(tmp2, " 0 minutes", "");
                }
            }
            if (!duration.isEmpty()) {
                duration = duration.substring(1);
            }
        }
        if (suppressTrailingZeroElements) {
            String tmp3 = StringUtils.replaceOnce(duration, " 0 seconds", "");
            if (tmp3.length() != duration.length()) {
                duration = tmp3;
                String tmp4 = StringUtils.replaceOnce(duration, " 0 minutes", "");
                if (tmp4.length() != duration.length()) {
                    duration = tmp4;
                    String tmp5 = StringUtils.replaceOnce(duration, " 0 hours", "");
                    if (tmp5.length() != duration.length()) {
                        duration = StringUtils.replaceOnce(tmp5, " 0 days", "");
                    }
                }
            }
        }
        return StringUtils.replaceOnce(StringUtils.replaceOnce(StringUtils.replaceOnce(StringUtils.replaceOnce(StringUtils.SPACE + duration, " 1 seconds", " 1 second"), " 1 minutes", " 1 minute"), " 1 hours", " 1 hour"), " 1 days", " 1 day").trim();
    }

    public static String formatPeriod(long startMillis, long endMillis, String format) {
        return formatPeriod(startMillis, endMillis, format, true, TimeZone.getDefault());
    }

    public static String formatPeriod(long startMillis, long endMillis, String format, boolean padWithZeros, TimeZone timezone) {
        int months;
        int years;
        long milliseconds;
        Validate.isTrue(startMillis <= endMillis, "startMillis must not be greater than endMillis", new Object[0]);
        Token[] tokens = lexx(format);
        Calendar start = Calendar.getInstance(timezone);
        start.setTime(new Date(startMillis));
        Calendar end = Calendar.getInstance(timezone);
        end.setTime(new Date(endMillis));
        long milliseconds2 = end.get(14) - start.get(14);
        int seconds = end.get(13) - start.get(13);
        int minutes = end.get(12) - start.get(12);
        int hours = end.get(11) - start.get(11);
        int i = 5;
        int days = end.get(5) - start.get(5);
        int months2 = end.get(2) - start.get(2);
        int years2 = end.get(1) - start.get(1);
        while (milliseconds2 < 0) {
            milliseconds2 += 1000;
            seconds--;
        }
        while (seconds < 0) {
            seconds += 60;
            minutes--;
        }
        while (minutes < 0) {
            minutes += 60;
            hours--;
        }
        while (hours < 0) {
            hours += 24;
            days--;
        }
        if (Token.containsTokenWithValue(tokens, "M")) {
            while (days < 0) {
                days += start.getActualMaximum(i);
                months2--;
                start.add(2, 1);
                i = 5;
            }
            while (months2 < 0) {
                months2 += 12;
                years2--;
            }
            if (!Token.containsTokenWithValue(tokens, f893y) && years2 != 0) {
                while (years2 != 0) {
                    months2 += years2 * 12;
                    years2 = 0;
                }
                months = months2;
                years = years2;
            } else {
                months = months2;
                years = years2;
            }
        } else {
            if (!Token.containsTokenWithValue(tokens, f893y)) {
                int target = end.get(1);
                if (months2 < 0) {
                    target--;
                }
                for (int i2 = 1; start.get(i2) != target; i2 = 1) {
                    int days2 = days + (start.getActualMaximum(6) - start.get(6));
                    if ((start instanceof GregorianCalendar) && start.get(2) == 1 && start.get(5) == 29) {
                        days2++;
                    }
                    start.add(1, 1);
                    days = days2 + start.get(6);
                }
                years2 = 0;
            }
            while (start.get(2) != end.get(2)) {
                days += start.getActualMaximum(5);
                start.add(2, 1);
            }
            int months3 = 0;
            while (days < 0) {
                days += start.getActualMaximum(5);
                months3--;
                start.add(2, 1);
            }
            months = months3;
            years = years2;
        }
        if (!Token.containsTokenWithValue(tokens, "d")) {
            hours += days * 24;
            days = 0;
        }
        if (!Token.containsTokenWithValue(tokens, f887H)) {
            minutes += hours * 60;
            hours = 0;
        }
        if (!Token.containsTokenWithValue(tokens, f891m)) {
            seconds += minutes * 60;
            minutes = 0;
        }
        if (Token.containsTokenWithValue(tokens, f892s)) {
            milliseconds = milliseconds2;
        } else {
            long milliseconds3 = milliseconds2 + (seconds * 1000);
            seconds = 0;
            milliseconds = milliseconds3;
        }
        long milliseconds4 = milliseconds;
        long milliseconds5 = hours;
        return format(tokens, years, months, days, milliseconds5, minutes, seconds, milliseconds4, padWithZeros);
    }

    public static String formatPeriodISO(long startMillis, long endMillis) {
        return formatPeriod(startMillis, endMillis, ISO_EXTENDED_FORMAT_PATTERN, false, TimeZone.getDefault());
    }

    static Token[] lexx(String format) {
        ArrayList<Token> list = new ArrayList<>(format.length());
        boolean inLiteral = false;
        StringBuilder buffer = null;
        Token previous = null;
        boolean inOptional = false;
        int optionalIndex = -1;
        for (int i = 0; i < format.length(); i++) {
            char ch2 = format.charAt(i);
            if (inLiteral && ch2 != '\'') {
                buffer.append(ch2);
            } else {
                String value = null;
                switch (ch2) {
                    case '\'':
                        if (inLiteral) {
                            buffer = null;
                            inLiteral = false;
                            break;
                        } else {
                            buffer = new StringBuilder();
                            list.add(new Token(buffer, inOptional, optionalIndex));
                            inLiteral = true;
                            break;
                        }
                    case 'H':
                        value = f887H;
                        break;
                    case PebbleIconID.NOTIFICATION_HIPCHAT /* 77 */:
                        value = "M";
                        break;
                    case PebbleIconID.SETTINGS /* 83 */:
                        value = "S";
                        break;
                    case '[':
                        if (inOptional) {
                            throw new IllegalArgumentException("Nested optional block at index: " + i);
                        }
                        optionalIndex++;
                        inOptional = true;
                        break;
                    case ']':
                        if (!inOptional) {
                            throw new IllegalArgumentException("Attempting to close unopened optional block at index: " + i);
                        }
                        inOptional = false;
                        break;
                    case 'd':
                        value = "d";
                        break;
                    case AppCompatDelegate.FEATURE_SUPPORT_ACTION_BAR_OVERLAY /* 109 */:
                        value = f891m;
                        break;
                    case 's':
                        value = f892s;
                        break;
                    case HuamiExtendedSampleProvider.TYPE_CUSTOM_DEEP_SLEEP /* 121 */:
                        value = f893y;
                        break;
                    default:
                        if (buffer == null) {
                            buffer = new StringBuilder();
                            list.add(new Token(buffer, inOptional, optionalIndex));
                        }
                        buffer.append(ch2);
                        break;
                }
                if (value != null) {
                    if (previous != null && previous.getValue().equals(value)) {
                        previous.increment();
                    } else {
                        Token token = new Token(value, inOptional, optionalIndex);
                        list.add(token);
                        previous = token;
                    }
                    buffer = null;
                }
            }
        }
        if (inLiteral) {
            throw new IllegalArgumentException("Unmatched quote in format: " + format);
        }
        if (!inOptional) {
            return (Token[]) list.toArray(Token.EMPTY_ARRAY);
        }
        throw new IllegalArgumentException("Unmatched optional in format: " + format);
    }

    private static String paddedValue(long value, boolean padWithZeros, int count) {
        String longString = Long.toString(value);
        return padWithZeros ? StringUtils.leftPad(longString, count, '0') : longString;
    }

    @Deprecated
    public DurationFormatUtils() {
    }
}
