package id.icapps.savera.devices.huami.miband3;

import id.icapps.savera.devices.huami.HuamiService;

/* loaded from: classes4.dex */
public class MiBand3Service {
    public static final byte[] COMMAND_ENABLE_BAND_SCREEN_UNLOCK = {HuamiService.ENDPOINT_DISPLAY, 22, 0, 1};
    public static final byte[] COMMAND_DISABLE_BAND_SCREEN_UNLOCK = {HuamiService.ENDPOINT_DISPLAY, 22, 0, 0};
    public static final byte[] COMMAND_NIGHT_MODE_OFF = {26, 0};
    public static final byte[] COMMAND_NIGHT_MODE_SUNSET = {26, 2};
    public static final byte[] COMMAND_NIGHT_MODE_SCHEDULED = {26, 1, 16, 0, 7, 0};
}
