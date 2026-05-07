package id.icapps.savera.devices.lenovo;

import id.icapps.savera.devices.hplus.HPlusConstants;
import id.icapps.savera.devices.huawei.packets.P2P;
import id.icapps.savera.devices.zetime.ZeTimeConstants;

/* loaded from: classes14.dex */
public class LenovoWatchConstants {
    public static final String ACTION_CALIBRATION = "id.icapps.savera.devices.action.lenovowatch.start_calibration";
    public static final String ACTION_CALIBRATION_HOLD = "id.icapps.savera.devices.action.lenovowatch.keep_calibrating";
    public static final String ACTION_CALIBRATION_SEND = "id.icapps.savera.devices.action.lenovowatch.send_calibration";
    public static final String ACTION_ENABLE = "action.watch9.enable";
    public static final byte KEEP_ALIVE = Byte.MIN_VALUE;
    public static final byte READ_VALUE = 2;
    public static final byte REQUEST = 49;
    public static final byte RESPONSE = 19;
    public static final byte TASK = 4;
    public static final String VALUE_CALIBRATION_HOUR = "value.lenovowatch.calibration_hour";
    public static final String VALUE_CALIBRATION_MINUTE = "value.lenovowatch.calibration_minute";
    public static final String VALUE_CALIBRATION_SECOND = "value.lenovowatch.calibration_second";
    public static final byte WRITE_VALUE = 1;
    public static final byte[] CMD_HEADER = {35, 1, 0, 0, 0};
    public static final byte[] CMD_FIRMWARE_INFO = {1, 2};
    public static final byte[] CMD_AUTHORIZATION_TASK = {1, 5};
    public static final byte[] CMD_TIME_SETTINGS = {1, 8};
    public static final byte[] CMD_ALARM_SETTINGS = {1, 10};
    public static final byte[] CMD_BATTERY_INFO = {1, 20};
    public static final byte[] CMD_NOTIFICATION_TASK = {3, 1};
    public static final byte[] CMD_NOTIFICATION_SETTINGS = {3, 2};
    public static final byte[] CMD_CALIBRATION_INIT_TASK = {3, 49};
    public static final byte[] CMD_CALIBRATION_TASK = {3, HPlusConstants.DATA_STATS, 1};
    public static final byte[] CMD_CALIBRATION_KEEP_ALIVE = {3, P2P.f534id};
    public static final byte[] CMD_DO_NOT_DISTURB_SETTINGS = {3, ZeTimeConstants.CMD_GET_HEARTRATE_EXDATA};
    public static final byte[] CMD_FITNESS_GOAL_SETTINGS = {16, 2};
    public static final byte[] RESP_AUTHORIZATION_TASK = {1, 1, 5};
    public static final byte[] RESP_BUTTON_INDICATOR = {4, 3, 17};
    public static final byte[] RESP_ALARM_INDICATOR = {Byte.MIN_VALUE, 1, 10};
    public static final byte[] RESP_FIRMWARE_INFO = {8, 1, 2};
    public static final byte[] RESP_TIME_SETTINGS = {8, 1, 8};
    public static final byte[] RESP_BATTERY_INFO = {8, 1, 20};
    public static final byte[] RESP_NOTIFICATION_SETTINGS = {1, 3, 2};
}
