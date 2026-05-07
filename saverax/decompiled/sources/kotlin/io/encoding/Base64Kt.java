package kotlin.io.encoding;

import id.icapps.savera.devices.colmi.ColmiR0xConstants;
import id.icapps.savera.devices.hplus.HPlusConstants;
import id.icapps.savera.devices.huawei.packets.P2P;
import id.icapps.savera.devices.liveview.LiveviewConstants;
import id.icapps.savera.devices.makibeshr3.MakibesHR3Constants;
import id.icapps.savera.devices.xwatch.XWatchService;
import id.icapps.savera.devices.zetime.ZeTimeConstants;
import id.icapps.savera.service.devices.casio.Casio2C2DSupport;
import kotlin.Metadata;
import kotlin.collections.ArraysKt;

/* compiled from: Base64.kt */
@Metadata(m858d1 = {"\u0000\u001e\n\u0000\n\u0002\u0010\u0015\n\u0002\b\u0003\n\u0002\u0010\u0012\n\u0002\b\u0006\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\b\n\u0000\u001a\u0010\u0010\u000b\u001a\u00020\f2\u0006\u0010\r\u001a\u00020\u000eH\u0001\"\u0016\u0010\u0000\u001a\u00020\u00018\u0002X\u0083\u0004¢\u0006\b\n\u0000\u0012\u0004\b\u0002\u0010\u0003\"\u0016\u0010\u0004\u001a\u00020\u00058\u0002X\u0083\u0004¢\u0006\b\n\u0000\u0012\u0004\b\u0006\u0010\u0003\"\u0016\u0010\u0007\u001a\u00020\u00018\u0002X\u0083\u0004¢\u0006\b\n\u0000\u0012\u0004\b\b\u0010\u0003\"\u0016\u0010\t\u001a\u00020\u00058\u0002X\u0083\u0004¢\u0006\b\n\u0000\u0012\u0004\b\n\u0010\u0003¨\u0006\u000f"}, m859d2 = {"base64DecodeMap", "", "getBase64DecodeMap$annotations", "()V", "base64EncodeMap", "", "getBase64EncodeMap$annotations", "base64UrlDecodeMap", "getBase64UrlDecodeMap$annotations", "base64UrlEncodeMap", "getBase64UrlEncodeMap$annotations", "isInMimeAlphabet", "", "symbol", "", "kotlin-stdlib"}, m860k = 2, m861mv = {1, 8, 0}, m863xi = 48)
/* loaded from: classes19.dex */
public final class Base64Kt {
    private static final int[] base64DecodeMap;
    private static final byte[] base64EncodeMap = {65, LiveviewConstants.MSG_GETSCREENMODE, 67, 68, Casio2C2DSupport.FEATURE_SETTING_FOR_USER_PROFILE, XWatchService.COMMAND_ACTIVITY_TOTALS, 71, HPlusConstants.CMD_SET_UNITS, 73, 74, 75, XWatchService.COMMAND_ACTION_BUTTON, 77, HPlusConstants.CMD_SET_BLOOD, 79, 80, 81, 82, ZeTimeConstants.CMD_DELETE_STEP_COUNT, ZeTimeConstants.CMD_GET_STEP_COUNT, ZeTimeConstants.CMD_DELETE_SLEEP_DATA, ZeTimeConstants.CMD_GET_SLEEP_DATA, 87, 88, 89, 90, ZeTimeConstants.CMD_GET_HEARTRATE_EXDATA, 98, 99, 100, 101, 102, 103, 104, ColmiR0xConstants.CMD_MANUAL_HEART_RATE, 106, 107, 108, 109, 110, ZeTimeConstants.CMD_PREAMBLE, ZeTimeConstants.CMD_REQUEST, 113, MakibesHR3Constants.CMD_SEND_NOTIFICATION, 115, MakibesHR3Constants.CMD_SET_PERSONAL_INFORMATION, MakibesHR3Constants.CMD_SET_SEDENTARY_REMINDER, 118, 119, MakibesHR3Constants.CMD_78, MakibesHR3Constants.CMD_SET_PHOTOGRAPH_MODE, MakibesHR3Constants.CMD_SET_LOST_REMINDER, 48, 49, 50, HPlusConstants.DATA_STATS, P2P.f534id, HPlusConstants.CMD_SET_ALLDAY_HRM, 54, 55, 56, 57, 43, ColmiR0xConstants.CMD_PACKET_SIZE};
    private static final int[] base64UrlDecodeMap;
    private static final byte[] base64UrlEncodeMap;

    private static /* synthetic */ void getBase64DecodeMap$annotations() {
    }

    private static /* synthetic */ void getBase64EncodeMap$annotations() {
    }

    private static /* synthetic */ void getBase64UrlDecodeMap$annotations() {
    }

    private static /* synthetic */ void getBase64UrlEncodeMap$annotations() {
    }

    static {
        int[] $this$base64DecodeMap_u24lambda_u241 = new int[256];
        ArraysKt.fill$default($this$base64DecodeMap_u24lambda_u241, -1, 0, 0, 6, (Object) null);
        $this$base64DecodeMap_u24lambda_u241[61] = -2;
        byte[] $this$forEachIndexed$iv = base64EncodeMap;
        int index$iv = 0;
        int length = $this$forEachIndexed$iv.length;
        int i = 0;
        while (i < length) {
            byte item$iv = $this$forEachIndexed$iv[i];
            $this$base64DecodeMap_u24lambda_u241[item$iv] = index$iv;
            i++;
            index$iv++;
        }
        base64DecodeMap = $this$base64DecodeMap_u24lambda_u241;
        base64UrlEncodeMap = new byte[]{65, LiveviewConstants.MSG_GETSCREENMODE, 67, 68, Casio2C2DSupport.FEATURE_SETTING_FOR_USER_PROFILE, XWatchService.COMMAND_ACTIVITY_TOTALS, 71, HPlusConstants.CMD_SET_UNITS, 73, 74, 75, XWatchService.COMMAND_ACTION_BUTTON, 77, HPlusConstants.CMD_SET_BLOOD, 79, 80, 81, 82, ZeTimeConstants.CMD_DELETE_STEP_COUNT, ZeTimeConstants.CMD_GET_STEP_COUNT, ZeTimeConstants.CMD_DELETE_SLEEP_DATA, ZeTimeConstants.CMD_GET_SLEEP_DATA, 87, 88, 89, 90, ZeTimeConstants.CMD_GET_HEARTRATE_EXDATA, 98, 99, 100, 101, 102, 103, 104, ColmiR0xConstants.CMD_MANUAL_HEART_RATE, 106, 107, 108, 109, 110, ZeTimeConstants.CMD_PREAMBLE, ZeTimeConstants.CMD_REQUEST, 113, MakibesHR3Constants.CMD_SEND_NOTIFICATION, 115, MakibesHR3Constants.CMD_SET_PERSONAL_INFORMATION, MakibesHR3Constants.CMD_SET_SEDENTARY_REMINDER, 118, 119, MakibesHR3Constants.CMD_78, MakibesHR3Constants.CMD_SET_PHOTOGRAPH_MODE, MakibesHR3Constants.CMD_SET_LOST_REMINDER, 48, 49, 50, HPlusConstants.DATA_STATS, P2P.f534id, HPlusConstants.CMD_SET_ALLDAY_HRM, 54, 55, 56, 57, HPlusConstants.CMD_SET_GENDER, HPlusConstants.CMD_SET_WEATHER_STATE};
        int[] $this$base64UrlDecodeMap_u24lambda_u243 = new int[256];
        ArraysKt.fill$default($this$base64UrlDecodeMap_u24lambda_u243, -1, 0, 0, 6, (Object) null);
        $this$base64UrlDecodeMap_u24lambda_u243[61] = -2;
        byte[] $this$forEachIndexed$iv2 = base64UrlEncodeMap;
        int index$iv2 = 0;
        int length2 = $this$forEachIndexed$iv2.length;
        int i2 = 0;
        while (i2 < length2) {
            byte item$iv2 = $this$forEachIndexed$iv2[i2];
            $this$base64UrlDecodeMap_u24lambda_u243[item$iv2] = index$iv2;
            i2++;
            index$iv2++;
        }
        base64UrlDecodeMap = $this$base64UrlDecodeMap_u24lambda_u243;
    }

    public static final boolean isInMimeAlphabet(int symbol) {
        return (symbol >= 0 && symbol < base64DecodeMap.length) && base64DecodeMap[symbol] != -1;
    }
}
