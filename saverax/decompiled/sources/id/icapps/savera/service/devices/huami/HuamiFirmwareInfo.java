package id.icapps.savera.service.devices.huami;

import id.icapps.savera.devices.colmi.ColmiR0xConstants;
import id.icapps.savera.devices.hplus.HPlusConstants;
import id.icapps.savera.devices.makibeshr3.MakibesHR3Constants;
import id.icapps.savera.devices.pebble.PebbleColor;
import id.icapps.savera.devices.xwatch.XWatchService;
import id.icapps.savera.devices.zetime.ZeTimeConstants;
import id.icapps.savera.service.devices.casio.Casio2C2DSupport;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/* loaded from: classes9.dex */
public abstract class HuamiFirmwareInfo extends AbstractHuamiFirmwareInfo {
    protected static final int COMPRESSED_RES_HEADER_OFFSET = 9;
    protected static final int COMPRESSED_RES_HEADER_OFFSET_NEW = 13;
    protected static final int FONT_TYPE_OFFSET = 9;
    protected static final byte[] RES_HEADER = {HPlusConstants.CMD_SET_UNITS, 77, 82, Casio2C2DSupport.FEATURE_SETTING_FOR_USER_PROFILE, ZeTimeConstants.CMD_DELETE_STEP_COUNT};
    protected static final byte[] NEWRES_HEADER = {HPlusConstants.CMD_SET_BLOOD, Casio2C2DSupport.FEATURE_SETTING_FOR_USER_PROFILE, 82, Casio2C2DSupport.FEATURE_SETTING_FOR_USER_PROFILE, ZeTimeConstants.CMD_DELETE_STEP_COUNT};
    protected static final byte[] WATCHFACE_HEADER = {HPlusConstants.CMD_SET_UNITS, 77, 68, 73, 65, XWatchService.COMMAND_ACTION_BUTTON};
    public static final byte[] UIHH_HEADER = {ZeTimeConstants.CMD_DELETE_SLEEP_DATA, 73, HPlusConstants.CMD_SET_UNITS, HPlusConstants.CMD_SET_UNITS};
    public static final byte[] AGPS_UIHH_HEADER = {ZeTimeConstants.CMD_DELETE_SLEEP_DATA, 73, HPlusConstants.CMD_SET_UNITS, HPlusConstants.CMD_SET_UNITS, 4};
    protected static final byte[] FT_HEADER = {HPlusConstants.CMD_SET_UNITS, 77, 90, 75};
    protected static final byte[] NEWFT_HEADER = {HPlusConstants.CMD_SET_BLOOD, Casio2C2DSupport.FEATURE_SETTING_FOR_USER_PROFILE, 90, 75};
    public static final byte[] GPS_ALMANAC_HEADER = {-96, Byte.MIN_VALUE, 8, 0, -117};
    public static final byte[] GPS_CEP_HEADER = {42, 18, -96, 2};
    protected static final byte[][] GPS_HEADERS = {new byte[]{PebbleColor.VividCerulean, 81, -63, 48, 65, -98, ZeTimeConstants.CMD_INACTIVITY_ALERT, -45, 81, HPlusConstants.CMD_SET_ALLDAY_HRM, PebbleColor.ElectricBlue, 102, PebbleColor.Inchworm, PebbleColor.MayGreen, HPlusConstants.CMD_SET_WEATHER_STATE, -89}, new byte[]{16, 80, 38, 118, ZeTimeConstants.CMD_END, 74, -95, 73, -89, 38, -48, -26, 74, 33, -120, -44}, new byte[]{PebbleColor.BabyBlueEyes, -6, PebbleColor.MidnightGreen, -119, -16, ZeTimeConstants.CMD_AUTO_HEARTRATE, HPlusConstants.DATA_VERSION1, PebbleColor.Green, -6, -13, 98, PebbleColor.BabyBlueEyes, MakibesHR3Constants.RPRT_SOFTWARE, PebbleColor.CobaltBlue, -95, -69}, new byte[]{11, ZeTimeConstants.CMD_GET_HEARTRATE_EXDATA, ZeTimeConstants.CMD_DELETE_STEP_COUNT, PebbleColor.Inchworm, -125, -84, 7, 33, -116, 54, HPlusConstants.DATA_VERSION1, -116, -100, 8, ZeTimeConstants.CMD_GET_STEP_COUNT, -90}, new byte[]{-20, 81, 115, 34, ZeTimeConstants.CMD_CALORIES_TYPE, 2, 20, -73, -75, PebbleColor.LightGray, 75, 34, ZeTimeConstants.CMD_HEARTRATE_ALARM_LIMITS, 35, -27, 79}, new byte[]{115, MakibesHR3Constants.CMD_SET_SEDENTARY_REMINDER, 104, -48, ZeTimeConstants.CMD_REQUEST, 115, -69, 90, 62, -61, -45, 9, -98, 29, -45, PebbleColor.JaegerGreen}, new byte[]{0, 0, 0, 1, 0, 9, ZeTimeConstants.CMD_PREAMBLE, -48, 0, 1, 0, 2, 61, PebbleColor.DarkCandyAppleRed, 0, ColmiR0xConstants.CMD_MANUAL_HEART_RATE}, new byte[]{0, 0, 0, 1, 0, 9, 50, ZeTimeConstants.CMD_REQUEST, 0, 1, 0, 2, 61, PebbleColor.DarkCandyAppleRed, 0, PebbleColor.Green}};

    @Override // id.icapps.savera.service.devices.huami.AbstractHuamiFirmwareInfo
    public String toVersion(int crc16) {
        byte versionByte;
        byte[] bytes = getBytes();
        String version = getCrcMap().get(Integer.valueOf(crc16));
        if (version == null) {
            switch (this.firmwareType) {
                case FIRMWARE:
                    version = searchFirmwareVersion(bytes);
                    break;
                case RES:
                    version = "RES " + ((int) bytes[5]);
                    break;
                case RES_COMPRESSED:
                    if (bytes[11] == 82 && bytes[12] == 69 && bytes[13] == 83) {
                        versionByte = bytes[14];
                    } else {
                        versionByte = bytes[18];
                    }
                    version = "RES " + (versionByte & 255);
                    break;
                case FONT:
                    version = "FONT " + ((int) bytes[4]);
                    break;
                case FONT_LATIN:
                    version = "FONT LATIN " + ((int) bytes[4]);
                    break;
            }
        }
        if (version == null) {
            switch (this.firmwareType) {
                case FIRMWARE:
                    return "(unknown)";
                case RES:
                case RES_COMPRESSED:
                default:
                    return version;
                case FONT:
                case FONT_LATIN:
                    return "(unknown font)";
                case GPS:
                    return "(unknown GPS)";
                case GPS_CEP:
                    return "(unknown CEP)";
                case GPS_ALMANAC:
                    return "(unknown ALM)";
                case AGPS_UIHH:
                    return "(unknown AGPS)";
                case WATCHFACE:
                    return "(unknown watchface)";
            }
        }
        return version;
    }

    public HuamiFirmwareInfo(byte[] bytes) {
        super(bytes);
    }

    protected String searchFirmwareVersion(byte[] fwbytes) {
        ByteBuffer buf = ByteBuffer.wrap(fwbytes);
        buf.order(ByteOrder.BIG_ENDIAN);
        while (buf.remaining() > 3) {
            int word = buf.getInt();
            if (word == 1445291054) {
                int word2 = buf.getInt();
                if (word2 == 627322405) {
                    int word3 = buf.getInt();
                    if (word3 == 1680745828) {
                        int word4 = buf.getInt();
                        if (word4 == 0) {
                            byte[] version = new byte[8];
                            buf.get(version);
                            return new String(version);
                        }
                    } else {
                        continue;
                    }
                } else {
                    continue;
                }
            }
        }
        return null;
    }
}
