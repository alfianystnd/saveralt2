package id.icapps.savera.service.btle;

import id.icapps.savera.model.NotificationType;
import id.icapps.savera.service.btle.profiles.alertnotification.AlertCategory;
import id.icapps.savera.service.devices.sony.wena3.protocol.logic.parsers.OneBytePerSamplePacketParser;
import java.nio.charset.StandardCharsets;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;
import p010j$.time.ZonedDateTime;
import p010j$.util.DesugarTimeZone;

/* loaded from: classes11.dex */
public class BLETypeConversions {
    public static final int TZ_FLAG_INCLUDE_DST_IN_TZ = 1;
    public static final int TZ_FLAG_NONE = 0;

    public static byte[] calendarToCurrentTime(Calendar timestamp, int reason) {
        byte[] year = fromUint16(timestamp.get(1));
        return new byte[]{year[0], year[1], fromUint8(timestamp.get(2) + 1), fromUint8(timestamp.get(5)), fromUint8(timestamp.get(11)), fromUint8(timestamp.get(12)), fromUint8(timestamp.get(13)), dayOfWeekToRawBytes(timestamp), fromUint8((int) ((timestamp.get(14) / 1000.0d) * 256.0d)), (byte) reason};
    }

    public static byte[] toCurrentTime(ZonedDateTime timestamp, int reason) {
        byte[] year = fromUint16(timestamp.getYear());
        return new byte[]{year[0], year[1], fromUint8(timestamp.getMonthValue()), fromUint8(timestamp.getDayOfMonth()), fromUint8(timestamp.getHour()), fromUint8(timestamp.getMinute()), fromUint8(timestamp.getSecond()), fromUint8(timestamp.getDayOfWeek().getValue()), fromUint8((int) ((timestamp.getNano() / 1.0E9d) * 256.0d)), (byte) reason};
    }

    public static byte[] calendarToLocalTime(Calendar timestamp) {
        TimeZone timeZone = timestamp.getTimeZone();
        int offsetMillisTimezone = timeZone.getRawOffset();
        int utcOffsetInQuarterHours = offsetMillisTimezone / 900000;
        int offsetMillisIncludingDST = timestamp.getTimeZone().getOffset(timestamp.getTimeInMillis());
        int dstOffsetMillis = offsetMillisIncludingDST - offsetMillisTimezone;
        int dstOffsetInQuarterHours = dstOffsetMillis / 900000;
        return new byte[]{(byte) utcOffsetInQuarterHours, (byte) dstOffsetInQuarterHours};
    }

    public static byte[] shortCalendarToRawBytes(Calendar timestamp) {
        byte[] year = fromUint16(timestamp.get(1));
        return new byte[]{year[0], year[1], fromUint8(timestamp.get(2) + 1), fromUint8(timestamp.get(5)), fromUint8(timestamp.get(11)), fromUint8(timestamp.get(12))};
    }

    private static int getMiBand2TimeZone(int rawOffset) {
        int offsetMinutes = (rawOffset / 1000) / 60;
        int rawOffset2 = offsetMinutes < 0 ? -1 : 1;
        int offsetMinutes2 = Math.abs(offsetMinutes);
        int offsetHours = offsetMinutes2 / 60;
        return rawOffset2 * (((offsetMinutes2 % 60) / 15) + (offsetHours * 4));
    }

    public static byte dayOfWeekToRawBytes(Calendar cal) {
        int calValue = cal.get(7);
        switch (calValue) {
            case 1:
                return (byte) 7;
            default:
                return (byte) (calValue - 1);
        }
    }

    public static GregorianCalendar rawBytesToCalendar(byte[] value) {
        if (value.length >= 7) {
            int year = toUint16(value[0], value[1]);
            GregorianCalendar timestamp = new GregorianCalendar(year, (value[2] & 255) - 1, value[3] & 255, value[4] & 255, value[5] & 255, value[6] & 255);
            if (value.length > 7) {
                TimeZone timeZone = DesugarTimeZone.getTimeZone("UTC");
                timeZone.setRawOffset(value[7] * 15 * 60 * 1000);
                timestamp.setTimeZone(timeZone);
            }
            return timestamp;
        }
        return createCalendar();
    }

    public static long toUnsigned(int unsignedInt) {
        return unsignedInt & 4294967295L;
    }

    public static int toUnsigned(short value) {
        return 65535 & value;
    }

    public static int toUnsigned(byte value) {
        return value & 255;
    }

    public static int toUnsigned(byte[] bytes, int offset) {
        return bytes[offset + 0] & 255;
    }

    public static int toUint16(byte value) {
        return toUnsigned(value);
    }

    public static int toUint16(byte... bytes) {
        return (bytes[0] & 255) | ((bytes[1] & 255) << 8);
    }

    public static int toUint16(byte[] bytes, int offset) {
        return (bytes[offset + 0] & 255) | ((bytes[offset + 1] & 255) << 8);
    }

    public static int toInt16(byte... bytes) {
        return (short) ((bytes[0] & 255) | ((bytes[1] & 255) << 8));
    }

    public static int toUint32(byte... bytes) {
        return (bytes[0] & 255) | ((bytes[1] & 255) << 8) | ((bytes[2] & 255) << 16) | ((bytes[3] & 255) << 24);
    }

    public static int toUint32(byte[] bytes, int offset) {
        return (bytes[offset + 0] & 255) | ((bytes[offset + 1] & 255) << 8) | ((bytes[offset + 2] & 255) << 16) | ((bytes[offset + 3] & 255) << 24);
    }

    public static long toUint64(byte... bytes) {
        return (bytes[0] & 255) | ((bytes[1] & 255) << 8) | ((bytes[2] & 255) << 16) | ((bytes[3] & 255) << 24) | ((bytes[4] & 255) << 32) | ((bytes[5] & 255) << 40) | ((bytes[6] & 255) << 48) | ((255 & bytes[7]) << 56);
    }

    public static long toUint64(byte[] bytes, int offset) {
        return (bytes[offset + 0] & 255) | ((bytes[offset + 1] & 255) << 8) | ((bytes[offset + 2] & 255) << 16) | ((bytes[offset + 3] & 255) << 24) | ((bytes[offset + 4] & 255) << 32) | ((bytes[offset + 5] & 255) << 40) | ((bytes[offset + 6] & 255) << 48) | ((255 & bytes[offset + 7]) << 56);
    }

    public static byte[] fromUint16(int value) {
        return new byte[]{(byte) (value & 255), (byte) ((value >> 8) & 255)};
    }

    public static byte[] fromUint24(int value) {
        return new byte[]{(byte) (value & 255), (byte) ((value >> 8) & 255), (byte) ((value >> 16) & 255)};
    }

    public static byte[] fromUint32(int value) {
        return new byte[]{(byte) (value & 255), (byte) ((value >> 8) & 255), (byte) ((value >> 16) & 255), (byte) ((value >> 24) & 255)};
    }

    public static byte[] fromUint64(long value) {
        return new byte[]{(byte) (value & 255), (byte) ((value >> 8) & 255), (byte) ((value >> 16) & 255), (byte) ((value >> 24) & 255), (byte) ((value >> 32) & 255), (byte) ((value >> 40) & 255), (byte) ((value >> 48) & 255), (byte) (255 & (value >> 56))};
    }

    public static byte fromUint8(int value) {
        return (byte) (value & 255);
    }

    public static void writeUint8(byte[] array, int offset, int value) {
        array[offset] = (byte) value;
    }

    public static void writeUint16(byte[] array, int offset, int value) {
        array[offset] = (byte) value;
        array[offset + 1] = (byte) (value >> 8);
    }

    public static void writeUint32(byte[] array, int offset, int value) {
        array[offset] = (byte) value;
        array[offset + 1] = (byte) (value >> 8);
        array[offset + 2] = (byte) (value >> 16);
        array[offset + 3] = (byte) (value >> 24);
    }

    public static void writeUint64(byte[] array, int offset, long value) {
        array[offset] = (byte) value;
        array[offset + 1] = (byte) (value >> 8);
        array[offset + 2] = (byte) (value >> 16);
        array[offset + 3] = (byte) (value >> 24);
        array[offset + 4] = (byte) (value >> 32);
        array[offset + 5] = (byte) (value >> 40);
        array[offset + 6] = (byte) (value >> 48);
        array[offset + 7] = (byte) (value >> 56);
    }

    public static GregorianCalendar createCalendar() {
        return new GregorianCalendar();
    }

    public static byte[] join(byte[] start, byte[] end) {
        if (start == null || start.length == 0) {
            return end;
        }
        if (end == null || end.length == 0) {
            return start;
        }
        byte[] result = new byte[start.length + end.length];
        System.arraycopy(start, 0, result, 0, start.length);
        System.arraycopy(end, 0, result, start.length, end.length);
        return result;
    }

    public static byte[] calendarToLocalTimeBytes(GregorianCalendar now) {
        byte[] result = {mapTimeZone(now.getTimeZone()), mapDstOffset(now)};
        return result;
    }

    public static byte mapTimeZone(TimeZone timeZone) {
        int offsetMillis = timeZone.getRawOffset();
        int utcOffsetInQuarterHours = offsetMillis / 900000;
        return (byte) utcOffsetInQuarterHours;
    }

    public static byte mapTimeZone(Calendar calendar, int timezoneFlags) {
        int offsetMillis = calendar.getTimeZone().getRawOffset();
        if (timezoneFlags == 1) {
            offsetMillis = calendar.getTimeZone().getOffset(calendar.getTimeInMillis());
        }
        int utcOffsetInQuarterHours = offsetMillis / 900000;
        return (byte) utcOffsetInQuarterHours;
    }

    public static byte mapDstOffset(Calendar now) {
        TimeZone timeZone = now.getTimeZone();
        int dstSavings = timeZone.getDSTSavings();
        if (dstSavings == 0 || !timeZone.inDaylightTime(now.getTime())) {
            return (byte) 0;
        }
        int dstInMinutes = dstSavings / OneBytePerSamplePacketParser.ONE_MINUTE_IN_MS;
        switch (dstInMinutes) {
            case 30:
                return (byte) 2;
            case 60:
                return (byte) 4;
            case 120:
                return (byte) 8;
            default:
                return fromUint8(255);
        }
    }

    public static byte[] toUtf8s(String message) {
        return message.getBytes(StandardCharsets.UTF_8);
    }

    public static AlertCategory toAlertCategory(NotificationType type) {
        switch (type) {
            case GENERIC_ALARM_CLOCK:
                return AlertCategory.HighPriorityAlert;
            case GENERIC_SMS:
                return AlertCategory.SMS;
            case GENERIC_EMAIL:
            case GMAIL:
            case OUTLOOK:
            case YAHOO_MAIL:
                return AlertCategory.Email;
            case GENERIC_NAVIGATION:
                return AlertCategory.Simple;
            case CONVERSATIONS:
            case FACEBOOK_MESSENGER:
            case GOOGLE_MESSENGER:
            case GOOGLE_HANGOUTS:
            case HIPCHAT:
            case KAKAO_TALK:
            case LINE:
            case RIOT:
            case SIGNAL:
            case WIRE:
            case SKYPE:
            case SNAPCHAT:
            case TELEGRAM:
            case THREEMA:
            case KONTALK:
            case ANTOX:
            case TWITTER:
            case WHATSAPP:
            case VIBER:
            case WECHAT:
                return AlertCategory.InstantMessage;
            default:
                return AlertCategory.Simple;
        }
    }
}
