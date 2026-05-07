package id.icapps.savera.devices.hama.fit6900;

import ch.qos.logback.core.net.SyslogConstants;
import id.icapps.savera.devices.qhybrid.PackageConfigHelper;
import id.icapps.savera.model.Alarm;
import id.icapps.savera.util.StringUtils;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/* loaded from: classes4.dex */
public final class Message {
    static final /* synthetic */ boolean $assertionsDisabled = false;
    private static final byte HEADER_MAGIC_NUMBER = -70;
    private static final Map<String, Integer> LANGUAGES = new HashMap<String, Integer>() { // from class: id.icapps.savera.devices.hama.fit6900.Message.1
        {
            put("en", 1);
            put("es", 3);
            put("de", 4);
            put("it", 5);
            put("fr", 6);
            put("sv", 18);
            put("ru", 2);
            put("pt", 7);
            put("pl", 8);
            put("nl", 9);
            put("el", 10);
            put("tr", 11);
            put("ro", 12);
            put("ja", 13);
            put("he", 15);
            put("da", 16);
            put("sr", 17);
            put("cs", 19);
            put("sk", 20);
            put("hu", 21);
            put("ar", 22);
            put("bg", 23);
            put("th", 24);
            put("uk", 25);
            put("fi", 26);
            put("nb", 27);
            put("ko", 28);
            put(PackageConfigHelper.DB_ID, 29);
            put("lv", 30);
            put("lt", 31);
            put("et", 32);
            put("my", 33);
            put("vi", 34);
            put("hr", 35);
        }
    };
    private static final byte PROTOCOL_VERSION_0 = 0;

    /* loaded from: classes4.dex */
    public static class CommandMessage {
        public int cmd;
        public byte[] cmdArgs;
        public int key;
        public byte msgType;
    }

    /* loaded from: classes4.dex */
    public enum Gender {
        FEMALE,
        MALE
    }

    /* loaded from: classes4.dex */
    public enum TimeFormat {
        Format12H,
        Format24H
    }

    private static byte encodeBoolean(boolean z) {
        return z ? (byte) 1 : (byte) 0;
    }

    private static void encodeInt16(byte[] data, int offset, int value) {
        data[offset + 0] = (byte) (value & 255);
        data[offset + 1] = (byte) ((value >> 8) & 255);
    }

    private static void encodeInt32(byte[] data, int offset, int value) {
        data[offset + 0] = (byte) (value & 255);
        data[offset + 1] = (byte) ((value >> 8) & 255);
        data[offset + 2] = (byte) ((value >> 16) & 255);
        data[offset + 3] = (byte) ((value >> 24) & 255);
    }

    private static void encodeInt32Goal(byte[] data, int offset, int value) {
        encodeInt32(data, offset, value);
        data[offset + 3] = 0;
    }

    private static byte encodeTimeFormat(TimeFormat tf) {
        return (byte) (tf == TimeFormat.Format12H ? 1 : 0);
    }

    public static int decodeInt32(byte[] data, int offset) {
        return ((data[offset] & 255) << 24) | ((data[offset + 1] & 255) << 16) | ((data[offset + 2] & 255) << 8) | (data[offset + 3] & 255);
    }

    private static byte[] byteArrayAdd(byte[] b1, byte[] b2) {
        if (b2 == null || b2.length == 0) {
            return b1;
        }
        byte[] result = new byte[b1.length + b2.length];
        System.arraycopy(b1, 0, result, 0, b1.length);
        System.arraycopy(b2, 0, result, b1.length, b2.length);
        return result;
    }

    public static int calculateCrc(byte[] data) {
        int crc = 255;
        for (byte b : data) {
            crc ^= b & 255;
            for (int k = 0; k < 8; k++) {
                if ((crc & 1) != 0) {
                    crc = (crc >> 1) ^ SyslogConstants.LOG_LOCAL7;
                } else {
                    crc >>= 1;
                }
            }
        }
        return crc;
    }

    private static byte[] encodeMessage(byte[] commandData) {
        int length = commandData.length;
        int crc = calculateCrc(commandData);
        byte[] header = {HEADER_MAGIC_NUMBER, (byte) ((1 << 5) | (0 << 4) | 0), (byte) ((length >> 8) & 255), (byte) (length & 255), (byte) ((crc >> 8) & 255), (byte) (crc & 255), (byte) ((0 >> 8) & 255), (byte) (0 & 255)};
        return byteArrayAdd(header, commandData);
    }

    private static byte[] encodeCommand(byte cmd, byte cmdKey, byte[] argsData) {
        int length = argsData != null ? argsData.length : 0;
        byte[] header = {cmd, 0, cmdKey, (byte) ((length >> 8) & 1), (byte) (length & 255)};
        return byteArrayAdd(header, argsData);
    }

    public static byte[] encodeCommandMessage(int cmd, int cmdKey, byte[] cmdArgsData) {
        if (cmd <= 0) {
            throw new AssertionError();
        }
        if (cmd > 255) {
            throw new AssertionError();
        }
        if (cmdKey <= 0) {
            throw new AssertionError();
        }
        if (cmdKey > 255) {
            throw new AssertionError();
        }
        return encodeMessage(encodeCommand((byte) cmd, (byte) cmdKey, cmdArgsData));
    }

    public static CommandMessage decodeCommandMessage(byte[] data) {
        if (data[0] != -70) {
            return null;
        }
        byte messageType = (byte) (data[1] >> 5);
        int messageLength = ((data[2] & 255) << 8) | (data[3] & 255);
        int crcReceived = (data[5] & 255) | ((data[4] & 255) << 8);
        if (data.length != messageLength + 8) {
            return null;
        }
        byte[] commandData = new byte[messageLength];
        System.arraycopy(data, 8, commandData, 0, messageLength);
        int crc = calculateCrc(commandData);
        if (crc != crcReceived) {
            return null;
        }
        int cmd = data[8] & 255;
        int version = data[9] & 255;
        int key = data[10] & 255;
        int commandLength = ((1 & data[11]) << 8) | (data[12] & 255);
        if (version != 0 || data.length != commandLength + 13) {
            return null;
        }
        byte[] commandArgs = new byte[commandLength];
        System.arraycopy(data, 13, commandArgs, 0, commandLength);
        CommandMessage result = new CommandMessage();
        result.msgType = messageType;
        result.cmd = cmd;
        result.key = key;
        result.cmdArgs = commandArgs;
        return result;
    }

    public static byte[] encodeGetFirmwareVersion() {
        return encodeCommandMessage(1, 18, null);
    }

    public static byte[] encodeGetBatteryStatus() {
        return encodeCommandMessage(4, 64, null);
    }

    private static void encodeDateTime(byte[] data, int dataOffset, int year, int month, int day, int hour, int minute, int second) {
        data[dataOffset + 0] = (byte) ((year % 100) & 255);
        data[dataOffset + 1] = (byte) (month & 255);
        data[dataOffset + 2] = (byte) (day & 255);
        data[dataOffset + 3] = (byte) (hour & 255);
        data[dataOffset + 4] = (byte) (minute & 255);
        data[dataOffset + 5] = (byte) (second & 255);
    }

    public static byte[] encodeSetDateTime(Calendar dt, TimeFormat timeFormat) {
        byte[] args = new byte[7];
        encodeDateTime(args, 0, dt.get(1), dt.get(2) + 1, dt.get(5), dt.get(11), dt.get(12), dt.get(13));
        args[6] = encodeTimeFormat(timeFormat);
        return encodeCommandMessage(2, 32, args);
    }

    public static byte[] encodeSetUserInfo(Gender gender, int age, int heightCm, int weightKg, int stepsGoal) {
        byte[] args = new byte[8];
        args[0] = (byte) (gender == Gender.MALE ? 1 : 0);
        args[1] = (byte) (age & 255);
        args[2] = (byte) (heightCm & 255);
        args[3] = (byte) (weightKg & 255);
        encodeInt32Goal(args, 4, stepsGoal);
        return encodeCommandMessage(2, 35, args);
    }

    public static byte[] encodeFindDevice() {
        return encodeCommandMessage(5, 80, null);
    }

    /* loaded from: classes4.dex */
    public enum NotificationType {
        INCOMING_CALL(0),
        SMS(1),
        MQQ(2),
        WEIXIN(3),
        FACEBOOK(4),
        TWITTER(6),
        WHATSAPP(7),
        INSTAGRAM(8),
        LINKEDIN(9),
        CALL_REJECT(15),
        CALL_ACCEPT(16),
        UNKNOWN(255);

        private final byte value;

        NotificationType(int value) {
            this.value = (byte) value;
        }

        public byte getValue() {
            return this.value;
        }
    }

    public static byte[] encodeShowNotification(NotificationType type, String text) {
        String text2 = text.trim();
        if (text2.length() > 64) {
            text2 = StringUtils.truncate(text2, 64).trim();
        }
        byte[] args = byteArrayAdd(new byte[]{type.getValue()}, text2.getBytes(StandardCharsets.UTF_16LE));
        return encodeCommandMessage(6, 96, args);
    }

    public static byte[] encodeSetAlarms(ArrayList<? extends Alarm> alarms) {
        byte[] args = new byte[25];
        Arrays.fill(args, (byte) 0);
        int offset = 0;
        Iterator<? extends Alarm> it = alarms.iterator();
        while (it.hasNext()) {
            Alarm alarm = it.next();
            if (alarm.getEnabled() && !alarm.getUnused()) {
                args[offset + 0] = (byte) alarm.getHour();
                args[offset + 1] = (byte) alarm.getMinute();
                args[offset + 2] = (byte) alarm.getRepetition();
                args[offset + 3] = 1;
                args[offset + 4] = encodeBoolean(alarm.getEnabled());
                offset += 5;
            }
        }
        return encodeCommandMessage(2, 33, args);
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    private static int resolveLanguageId(String language_, String country_) {
        char c;
        String language = language_.toLowerCase();
        String country = country_.toLowerCase();
        if (language.equals("zh")) {
            switch (country.hashCode()) {
                case 3179:
                    if (country.equals("cn")) {
                        c = 0;
                        break;
                    }
                    c = 65535;
                    break;
                case 3331:
                    if (country.equals("hk")) {
                        c = 2;
                        break;
                    }
                    c = 65535;
                    break;
                case 3490:
                    if (country.equals("mo")) {
                        c = 3;
                        break;
                    }
                    c = 65535;
                    break;
                case 3715:
                    if (country.equals("tw")) {
                        c = 1;
                        break;
                    }
                    c = 65535;
                    break;
                default:
                    c = 65535;
                    break;
            }
            switch (c) {
                case 0:
                    return 0;
                case 1:
                case 2:
                case 3:
                    return 14;
            }
        }
        if (language.equals("pt") && country.equals("br")) {
            return 36;
        }
        Integer languageId = LANGUAGES.get(language);
        if (languageId != null) {
            return languageId.intValue();
        }
        return LANGUAGES.get("en").intValue();
    }

    public static byte[] encodeSetSystemData(String lang, String country, TimeFormat timeFormat) {
        byte[] args = {(byte) resolveLanguageId(lang, country), encodeTimeFormat(timeFormat), id.icapps.savera.service.devices.sony.headphones.protocol.Message.MESSAGE_TRAILER, 0};
        return encodeCommandMessage(2, 39, args);
    }

    public static byte[] encodeSetDoNotDisturb(boolean enable, int startHour, int startMinute, int endHour, int endMinute) {
        byte[] args = {encodeBoolean(enable), (byte) startHour, (byte) startMinute, (byte) endHour, (byte) endMinute};
        return encodeCommandMessage(6, 100, args);
    }

    public static byte[] encodeSetUnit(boolean z) {
        byte b = (byte) (!z ? 1 : 0);
        return encodeCommandMessage(2, 1, new byte[]{b, b});
    }

    public static byte[] encodeSetLiftWristDisplayOn(boolean enable) {
        byte[] args = {1, encodeBoolean(enable), encodeBoolean(enable)};
        return encodeCommandMessage(4, 74, args);
    }

    public static byte[] encodeSetAutoHeartRate(boolean enable, int startHour, int startMinute, int endHour, int endMinute, int intervalMinutes) {
        byte[] args = {encodeBoolean(enable), (byte) startHour, (byte) startMinute, (byte) endHour, (byte) endMinute};
        encodeInt16(args, 5, intervalMinutes);
        return encodeCommandMessage(9, 146, args);
    }

    public static byte[] encodeSetHydrationReminder(boolean enable, int startHour, int startMinute, int endHour, int endMinute, int intervalMinutes) {
        byte[] args = {encodeBoolean(enable), (byte) startHour, (byte) startMinute, (byte) endHour, (byte) endMinute, Byte.MAX_VALUE};
        encodeInt16(args, 6, intervalMinutes);
        return encodeCommandMessage(2, 40, args);
    }

    public static byte[] encodeFactoryReset() {
        return encodeCommandMessage(2, 199, null);
    }
}
