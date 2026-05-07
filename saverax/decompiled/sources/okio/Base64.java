package okio;

import id.icapps.savera.devices.colmi.ColmiR0xConstants;
import id.icapps.savera.devices.hplus.HPlusConstants;
import id.icapps.savera.devices.huawei.packets.P2P;
import id.icapps.savera.devices.liveview.LiveviewConstants;
import id.icapps.savera.devices.makibeshr3.MakibesHR3Constants;
import id.icapps.savera.devices.xwatch.XWatchService;
import id.icapps.savera.devices.zetime.ZeTimeConstants;
import id.icapps.savera.service.devices.casio.Casio2C2DSupport;
import java.io.UnsupportedEncodingException;

/* loaded from: classes19.dex */
final class Base64 {
    private static final byte[] MAP = {65, LiveviewConstants.MSG_GETSCREENMODE, 67, 68, Casio2C2DSupport.FEATURE_SETTING_FOR_USER_PROFILE, XWatchService.COMMAND_ACTIVITY_TOTALS, 71, HPlusConstants.CMD_SET_UNITS, 73, 74, 75, XWatchService.COMMAND_ACTION_BUTTON, 77, HPlusConstants.CMD_SET_BLOOD, 79, 80, 81, 82, ZeTimeConstants.CMD_DELETE_STEP_COUNT, ZeTimeConstants.CMD_GET_STEP_COUNT, ZeTimeConstants.CMD_DELETE_SLEEP_DATA, ZeTimeConstants.CMD_GET_SLEEP_DATA, 87, 88, 89, 90, ZeTimeConstants.CMD_GET_HEARTRATE_EXDATA, 98, 99, 100, 101, 102, 103, 104, ColmiR0xConstants.CMD_MANUAL_HEART_RATE, 106, 107, 108, 109, 110, ZeTimeConstants.CMD_PREAMBLE, ZeTimeConstants.CMD_REQUEST, 113, MakibesHR3Constants.CMD_SEND_NOTIFICATION, 115, MakibesHR3Constants.CMD_SET_PERSONAL_INFORMATION, MakibesHR3Constants.CMD_SET_SEDENTARY_REMINDER, 118, 119, MakibesHR3Constants.CMD_78, MakibesHR3Constants.CMD_SET_PHOTOGRAPH_MODE, MakibesHR3Constants.CMD_SET_LOST_REMINDER, 48, 49, 50, HPlusConstants.DATA_STATS, P2P.f534id, HPlusConstants.CMD_SET_ALLDAY_HRM, 54, 55, 56, 57, 43, ColmiR0xConstants.CMD_PACKET_SIZE};
    private static final byte[] URL_MAP = {65, LiveviewConstants.MSG_GETSCREENMODE, 67, 68, Casio2C2DSupport.FEATURE_SETTING_FOR_USER_PROFILE, XWatchService.COMMAND_ACTIVITY_TOTALS, 71, HPlusConstants.CMD_SET_UNITS, 73, 74, 75, XWatchService.COMMAND_ACTION_BUTTON, 77, HPlusConstants.CMD_SET_BLOOD, 79, 80, 81, 82, ZeTimeConstants.CMD_DELETE_STEP_COUNT, ZeTimeConstants.CMD_GET_STEP_COUNT, ZeTimeConstants.CMD_DELETE_SLEEP_DATA, ZeTimeConstants.CMD_GET_SLEEP_DATA, 87, 88, 89, 90, ZeTimeConstants.CMD_GET_HEARTRATE_EXDATA, 98, 99, 100, 101, 102, 103, 104, ColmiR0xConstants.CMD_MANUAL_HEART_RATE, 106, 107, 108, 109, 110, ZeTimeConstants.CMD_PREAMBLE, ZeTimeConstants.CMD_REQUEST, 113, MakibesHR3Constants.CMD_SEND_NOTIFICATION, 115, MakibesHR3Constants.CMD_SET_PERSONAL_INFORMATION, MakibesHR3Constants.CMD_SET_SEDENTARY_REMINDER, 118, 119, MakibesHR3Constants.CMD_78, MakibesHR3Constants.CMD_SET_PHOTOGRAPH_MODE, MakibesHR3Constants.CMD_SET_LOST_REMINDER, 48, 49, 50, HPlusConstants.DATA_STATS, P2P.f534id, HPlusConstants.CMD_SET_ALLDAY_HRM, 54, 55, 56, 57, HPlusConstants.CMD_SET_GENDER, HPlusConstants.CMD_SET_WEATHER_STATE};

    private Base64() {
    }

    public static byte[] decode(String in) {
        int bits;
        char c;
        int limit = in.length();
        while (limit > 0 && ((c = in.charAt(limit - 1)) == '=' || c == '\n' || c == '\r' || c == ' ' || c == '\t')) {
            limit--;
        }
        byte[] out = new byte[(int) ((limit * 6) / 8)];
        int outCount = 0;
        int inCount = 0;
        int word = 0;
        for (int pos = 0; pos < limit; pos++) {
            char c2 = in.charAt(pos);
            if (c2 >= 'A' && c2 <= 'Z') {
                bits = c2 - 'A';
            } else if (c2 >= 'a' && c2 <= 'z') {
                bits = c2 - 'G';
            } else if (c2 >= '0' && c2 <= '9') {
                bits = c2 + 4;
            } else if (c2 == '+' || c2 == '-') {
                bits = 62;
            } else if (c2 == '/' || c2 == '_') {
                bits = 63;
            } else {
                if (c2 != '\n' && c2 != '\r' && c2 != ' ' && c2 != '\t') {
                    return null;
                }
            }
            word = (word << 6) | ((byte) bits);
            inCount++;
            if (inCount % 4 == 0) {
                int outCount2 = outCount + 1;
                out[outCount] = (byte) (word >> 16);
                int outCount3 = outCount2 + 1;
                out[outCount2] = (byte) (word >> 8);
                out[outCount3] = (byte) word;
                outCount = outCount3 + 1;
            }
        }
        int lastWordChars = inCount % 4;
        if (lastWordChars == 1) {
            return null;
        }
        if (lastWordChars == 2) {
            out[outCount] = (byte) ((word << 12) >> 16);
            outCount++;
        } else if (lastWordChars == 3) {
            int word2 = word << 6;
            int outCount4 = outCount + 1;
            out[outCount] = (byte) (word2 >> 16);
            outCount = outCount4 + 1;
            out[outCount4] = (byte) (word2 >> 8);
        }
        if (outCount == out.length) {
            return out;
        }
        byte[] prefix = new byte[outCount];
        System.arraycopy(out, 0, prefix, 0, outCount);
        return prefix;
    }

    public static String encode(byte[] in) {
        return encode(in, MAP);
    }

    public static String encodeUrl(byte[] in) {
        return encode(in, URL_MAP);
    }

    private static String encode(byte[] in, byte[] map) {
        int length = ((in.length + 2) / 3) * 4;
        byte[] out = new byte[length];
        int index = 0;
        int end = in.length - (in.length % 3);
        for (int i = 0; i < end; i += 3) {
            int index2 = index + 1;
            out[index] = map[(in[i] & 255) >> 2];
            int index3 = index2 + 1;
            out[index2] = map[((in[i] & 3) << 4) | ((in[i + 1] & 255) >> 4)];
            int index4 = index3 + 1;
            out[index3] = map[((in[i + 1] & 15) << 2) | ((in[i + 2] & 255) >> 6)];
            index = index4 + 1;
            out[index4] = map[in[i + 2] & 63];
        }
        int i2 = in.length;
        switch (i2 % 3) {
            case 1:
                int index5 = index + 1;
                out[index] = map[(in[end] & 255) >> 2];
                int index6 = index5 + 1;
                out[index5] = map[(in[end] & 3) << 4];
                int index7 = index6 + 1;
                out[index6] = 61;
                int i3 = index7 + 1;
                out[index7] = 61;
                break;
            case 2:
                int index8 = index + 1;
                out[index] = map[(in[end] & 255) >> 2];
                int index9 = index8 + 1;
                out[index8] = map[((in[end] & 3) << 4) | ((in[end + 1] & 255) >> 4)];
                int index10 = index9 + 1;
                out[index9] = map[(in[end + 1] & 15) << 2];
                int i4 = index10 + 1;
                out[index10] = 61;
                break;
        }
        try {
            return new String(out, "US-ASCII");
        } catch (UnsupportedEncodingException e) {
            throw new AssertionError(e);
        }
    }
}
