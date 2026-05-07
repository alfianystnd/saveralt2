package id.icapps.savera.devices.colmi;

import java.util.UUID;

/* loaded from: classes4.dex */
public class ColmiR0xConstants {
    public static final byte BIG_DATA_TYPE_SLEEP = 39;
    public static final byte BIG_DATA_TYPE_SPO2 = 42;
    public static final byte CMD_AUTO_HRV_PREF = 56;
    public static final byte CMD_AUTO_HR_PREF = 22;
    public static final byte CMD_AUTO_SPO2_PREF = 44;
    public static final byte CMD_AUTO_STRESS_PREF = 54;
    public static final byte CMD_BATTERY = 3;
    public static final byte CMD_BIG_DATA_V2 = -68;
    public static final byte CMD_FACTORY_RESET = -1;
    public static final byte CMD_FIND_DEVICE = 80;
    public static final byte CMD_GOALS = 33;
    public static final byte CMD_MANUAL_HEART_RATE = 105;
    public static final byte CMD_NOTIFICATION = 115;
    public static final byte CMD_PACKET_SIZE = 47;
    public static final byte CMD_PHONE_NAME = 4;
    public static final byte CMD_POWER_OFF = 8;
    public static final byte CMD_PREFERENCES = 10;
    public static final byte CMD_SET_DATE_TIME = 1;
    public static final byte CMD_SYNC_ACTIVITY = 67;
    public static final byte CMD_SYNC_HEART_RATE = 21;
    public static final byte CMD_SYNC_HRV = 57;
    public static final byte CMD_SYNC_STRESS = 55;
    public static final byte NOTIFICATION_BATTERY_LEVEL = 12;
    public static final byte NOTIFICATION_LIVE_ACTIVITY = 18;
    public static final byte NOTIFICATION_NEW_HR_DATA = 1;
    public static final byte NOTIFICATION_NEW_SPO2_DATA = 3;
    public static final byte NOTIFICATION_NEW_STEPS_DATA = 4;
    public static final byte PREF_DELETE = 3;
    public static final byte PREF_READ = 1;
    public static final byte PREF_WRITE = 2;
    public static final byte SLEEP_TYPE_AWAKE = 5;
    public static final byte SLEEP_TYPE_DEEP = 3;
    public static final byte SLEEP_TYPE_LIGHT = 2;
    public static final byte SLEEP_TYPE_REM = 4;
    public static final UUID CHARACTERISTIC_SERVICE_V1 = UUID.fromString("6e40fff0-b5a3-f393-e0a9-e50e24dcca9e");
    public static final UUID CHARACTERISTIC_SERVICE_V2 = UUID.fromString("de5bf728-d711-4e47-af26-65e3012a5dc7");
    public static final UUID CHARACTERISTIC_WRITE = UUID.fromString("6e400002-b5a3-f393-e0a9-e50e24dcca9e");
    public static final UUID CHARACTERISTIC_COMMAND = UUID.fromString("de5bf72a-d711-4e47-af26-65e3012a5dc7");
    public static final UUID CHARACTERISTIC_NOTIFY_V1 = UUID.fromString("6e400003-b5a3-f393-e0a9-e50e24dcca9e");
    public static final UUID CHARACTERISTIC_NOTIFY_V2 = UUID.fromString("de5bf729-d711-4e47-af26-65e3012a5dc7");
}
