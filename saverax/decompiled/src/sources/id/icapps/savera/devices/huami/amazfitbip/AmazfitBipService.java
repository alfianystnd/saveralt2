package id.icapps.savera.devices.huami.amazfitbip;

import id.icapps.savera.devices.huami.HuamiService;
import java.util.UUID;

/* loaded from: classes6.dex */
public class AmazfitBipService {
    public static final UUID UUID_CHARACTERISTIC_WEATHER = UUID.fromString("0000000e-0000-3512-2118-0009af100700");
    public static final byte[] COMMAND_SET_LANGUAGE_SIMPLIFIED_CHINESE = {HuamiService.ENDPOINT_DISPLAY, 19, 0, 0};
    public static final byte[] COMMAND_SET_LANGUAGE_TRADITIONAL_CHINESE = {HuamiService.ENDPOINT_DISPLAY, 19, 0, 1};
    public static final byte[] COMMAND_SET_LANGUAGE_ENGLISH = {HuamiService.ENDPOINT_DISPLAY, 19, 0, 2};
    public static final byte[] COMMAND_SET_LANGUAGE_SPANISH = {HuamiService.ENDPOINT_DISPLAY, 19, 0, 3};
    public static final byte[] COMMAND_ACK_FIND_PHONE_IN_PROGRESS = {HuamiService.ENDPOINT_DISPLAY, 20, 0, 0};
}
