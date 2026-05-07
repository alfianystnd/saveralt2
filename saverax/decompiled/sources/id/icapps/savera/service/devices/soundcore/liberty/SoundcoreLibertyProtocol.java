package id.icapps.savera.service.devices.soundcore.liberty;

import android.content.SharedPreferences;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.deviceevents.GBDeviceEvent;
import id.icapps.savera.deviceevents.GBDeviceEventBatteryInfo;
import id.icapps.savera.deviceevents.GBDeviceEventVersionInfo;
import id.icapps.savera.devices.sony.headphones.prefs.AmbientSoundControlButtonMode;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.service.devices.soundcore.SoundcorePacket;
import id.icapps.savera.service.serial.GBDeviceProtocol;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.Prefs;
import id.icapps.savera.util.preferences.DevicePrefs;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import org.apache.commons.lang3.CharUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes4.dex */
public class SoundcoreLibertyProtocol extends GBDeviceProtocol {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) SoundcoreLibertyProtocol.class);
    private static final int battery_case = 0;
    private static final int battery_earphone_left = 1;
    private static final int battery_earphone_right = 2;

    /* JADX INFO: Access modifiers changed from: protected */
    public SoundcoreLibertyProtocol(GBDevice device) {
        super(device);
    }

    private GBDeviceEventBatteryInfo buildBatteryInfo(int batteryIndex, int level) {
        GBDeviceEventBatteryInfo info = new GBDeviceEventBatteryInfo();
        info.batteryIndex = batteryIndex;
        info.level = level;
        return info;
    }

    private GBDeviceEventVersionInfo buildVersionInfo(String firmware1, String firmware2, String serialNumber) {
        GBDeviceEventVersionInfo info = new GBDeviceEventVersionInfo();
        info.hwVersion = serialNumber;
        info.fwVersion = firmware1;
        info.fwVersion2 = firmware2;
        return info;
    }

    private String readString(byte[] data, int position, int size) {
        if (position + size > data.length) {
            throw new IllegalStateException();
        }
        return new String(data, position, size, StandardCharsets.UTF_8);
    }

    @Override // id.icapps.savera.service.serial.GBDeviceProtocol
    public GBDeviceEvent[] decodeResponse(byte[] responseData) {
        ByteBuffer buf = ByteBuffer.wrap(responseData);
        SoundcorePacket packet = SoundcorePacket.decode(buf);
        if (packet == null) {
            return null;
        }
        List<GBDeviceEvent> devEvts = new ArrayList<>();
        short cmd = packet.getCommand();
        byte[] payload = packet.getPayload();
        if (cmd == 257) {
            String firmware1 = readString(payload, 6, 5);
            String firmware2 = readString(payload, 11, 5);
            String serialNumber = readString(payload, 16, 16);
            devEvts.add(buildVersionInfo(firmware1, firmware2, serialNumber));
        } else if (cmd == -29439) {
            LOG.debug("Unknown incoming message - command: " + ((int) cmd) + ", dump: " + C2505GB.hexdump(responseData));
        } else if (cmd == -32251) {
            LOG.debug("Unknown incoming message - command: " + ((int) cmd) + ", dump: " + C2505GB.hexdump(responseData));
        } else if (cmd == 261) {
            LOG.debug("Unknown incoming message - command: " + ((int) cmd) + ", dump: " + C2505GB.hexdump(responseData));
        } else if (cmd == 262) {
            decodeAudioMode(payload);
        } else if (cmd == 769) {
            int batteryLeft = payload[0] * 20;
            int batteryRight = payload[1] * 20;
            int batteryCase = payload[2] * 20;
            devEvts.add(buildBatteryInfo(0, batteryCase));
            devEvts.add(buildBatteryInfo(1, batteryLeft));
            devEvts.add(buildBatteryInfo(2, batteryRight));
        } else {
            LOG.debug("Unknown incoming message - command: " + ((int) cmd) + ", dump: " + C2505GB.hexdump(responseData));
        }
        return (GBDeviceEvent[]) devEvts.toArray(new GBDeviceEvent[devEvts.size()]);
    }

    private void decodeAudioMode(byte[] payload) {
        String soundmode;
        SharedPreferences prefs = getDevicePrefs().getPreferences();
        SharedPreferences.Editor editor = prefs.edit();
        int anc_strength = 0;
        if (payload[0] == 0) {
            soundmode = "noise_cancelling";
        } else if (payload[0] == 1) {
            soundmode = "ambient_sound";
        } else {
            byte b = payload[0];
            soundmode = "off";
        }
        if (payload[1] == 16) {
            anc_strength = 0;
        } else if (payload[1] == 32) {
            anc_strength = 1;
        } else if (payload[1] == 48) {
            anc_strength = 2;
        }
        boolean vocal_mode = payload[2] == 1;
        boolean adaptive_anc = payload[3] == 1;
        boolean windnoiseReduction = payload[4] == 1;
        editor.putString(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_AMBIENT_SOUND_CONTROL, soundmode);
        editor.putInt(DeviceSettingsPreferenceConst.PREF_SONY_AMBIENT_SOUND_LEVEL, anc_strength);
        editor.putBoolean(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_TRANSPARENCY_VOCAL_MODE, vocal_mode);
        editor.putBoolean(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_ADAPTIVE_NOISE_CANCELLING, adaptive_anc);
        editor.putBoolean(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_WIND_NOISE_REDUCTION, windnoiseReduction);
        editor.apply();
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r3v78 */
    /* JADX WARN: Type inference failed for: r3v79, types: [boolean] */
    /* JADX WARN: Type inference failed for: r3v81 */
    @Override // id.icapps.savera.service.serial.GBDeviceProtocol
    public byte[] encodeSendConfiguration(String str) {
        String str2;
        String str3;
        char c;
        SoundcoreLibertyProtocol soundcoreLibertyProtocol;
        int i;
        ?? r3;
        DevicePrefs devicePrefs;
        DevicePrefs devicePrefs2 = getDevicePrefs();
        switch (str.hashCode()) {
            case -2029095840:
                str2 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_DOUBLE_TAP_DISABLED;
                str3 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_LONG_PRESS_ACTION_LEFT;
                if (str.equals(str3)) {
                    c = 15;
                    break;
                }
                c = 65535;
                break;
            case -1942741415:
                str2 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_DOUBLE_TAP_DISABLED;
                if (str.equals(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_AMBIENT_SOUND_CONTROL)) {
                    str3 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_LONG_PRESS_ACTION_LEFT;
                    c = 0;
                    break;
                }
                str3 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_LONG_PRESS_ACTION_LEFT;
                c = 65535;
                break;
            case -1873784137:
                str2 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_DOUBLE_TAP_DISABLED;
                if (str.equals(str2)) {
                    str3 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_LONG_PRESS_ACTION_LEFT;
                    c = 6;
                    break;
                }
                str3 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_LONG_PRESS_ACTION_LEFT;
                c = 65535;
                break;
            case -1725906617:
                if (str.equals(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_TRANSPARENCY_VOCAL_MODE)) {
                    str2 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_DOUBLE_TAP_DISABLED;
                    str3 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_LONG_PRESS_ACTION_LEFT;
                    c = 2;
                    break;
                }
                str2 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_DOUBLE_TAP_DISABLED;
                str3 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_LONG_PRESS_ACTION_LEFT;
                c = 65535;
                break;
            case -905468751:
                if (str.equals(DeviceSettingsPreferenceConst.PREF_SONY_AMBIENT_SOUND_LEVEL)) {
                    str2 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_DOUBLE_TAP_DISABLED;
                    str3 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_LONG_PRESS_ACTION_LEFT;
                    c = 4;
                    break;
                }
                str2 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_DOUBLE_TAP_DISABLED;
                str3 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_LONG_PRESS_ACTION_LEFT;
                c = 65535;
                break;
            case -360933236:
                if (str.equals(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_LONG_PRESS_DISABLED)) {
                    str2 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_DOUBLE_TAP_DISABLED;
                    str3 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_LONG_PRESS_ACTION_LEFT;
                    c = '\b';
                    break;
                }
                str2 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_DOUBLE_TAP_DISABLED;
                str3 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_LONG_PRESS_ACTION_LEFT;
                c = 65535;
                break;
            case -220341022:
                if (str.equals(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_TRIPLE_TAP_ACTION_LEFT)) {
                    str2 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_DOUBLE_TAP_DISABLED;
                    str3 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_LONG_PRESS_ACTION_LEFT;
                    c = CharUtils.f879CR;
                    break;
                }
                str2 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_DOUBLE_TAP_DISABLED;
                str3 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_LONG_PRESS_ACTION_LEFT;
                c = 65535;
                break;
            case 16516693:
                if (str.equals(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_DOUBLE_TAP_ACTION_LEFT)) {
                    str2 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_DOUBLE_TAP_DISABLED;
                    str3 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_LONG_PRESS_ACTION_LEFT;
                    c = 11;
                    break;
                }
                str2 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_DOUBLE_TAP_DISABLED;
                str3 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_LONG_PRESS_ACTION_LEFT;
                c = 65535;
                break;
            case 410010980:
                if (str.equals(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_WIND_NOISE_REDUCTION)) {
                    str2 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_DOUBLE_TAP_DISABLED;
                    str3 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_LONG_PRESS_ACTION_LEFT;
                    c = 1;
                    break;
                }
                str2 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_DOUBLE_TAP_DISABLED;
                str3 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_LONG_PRESS_ACTION_LEFT;
                c = 65535;
                break;
            case 499480386:
                if (str.equals(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_ADAPTIVE_NOISE_CANCELLING)) {
                    str2 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_DOUBLE_TAP_DISABLED;
                    str3 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_LONG_PRESS_ACTION_LEFT;
                    c = 3;
                    break;
                }
                str2 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_DOUBLE_TAP_DISABLED;
                str3 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_LONG_PRESS_ACTION_LEFT;
                c = 65535;
                break;
            case 517678478:
                if (str.equals(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_DOUBLE_TAP_ACTION_RIGHT)) {
                    str2 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_DOUBLE_TAP_DISABLED;
                    str3 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_LONG_PRESS_ACTION_LEFT;
                    c = '\f';
                    break;
                }
                str2 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_DOUBLE_TAP_DISABLED;
                str3 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_LONG_PRESS_ACTION_LEFT;
                c = 65535;
                break;
            case 589304091:
                if (str.equals(DeviceSettingsPreferenceConst.PREF_SONY_AMBIENT_SOUND_CONTROL_BUTTON_MODE)) {
                    str2 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_DOUBLE_TAP_DISABLED;
                    str3 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_LONG_PRESS_ACTION_LEFT;
                    c = 17;
                    break;
                }
                str2 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_DOUBLE_TAP_DISABLED;
                str3 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_LONG_PRESS_ACTION_LEFT;
                c = 65535;
                break;
            case 890569632:
                if (str.equals(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_SINGLE_TAP_DISABLED)) {
                    str2 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_DOUBLE_TAP_DISABLED;
                    str3 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_LONG_PRESS_ACTION_LEFT;
                    c = 5;
                    break;
                }
                str2 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_DOUBLE_TAP_DISABLED;
                str3 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_LONG_PRESS_ACTION_LEFT;
                c = 65535;
                break;
            case 1086931647:
                if (str.equals(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_TOUCH_TONE)) {
                    str2 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_DOUBLE_TAP_DISABLED;
                    str3 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_LONG_PRESS_ACTION_LEFT;
                    c = 20;
                    break;
                }
                str2 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_DOUBLE_TAP_DISABLED;
                str3 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_LONG_PRESS_ACTION_LEFT;
                c = 65535;
                break;
            case 1176715468:
                if (str.equals(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_SINGLE_TAP_ACTION_LEFT)) {
                    str2 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_DOUBLE_TAP_DISABLED;
                    str3 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_LONG_PRESS_ACTION_LEFT;
                    c = '\t';
                    break;
                }
                str2 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_DOUBLE_TAP_DISABLED;
                str3 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_LONG_PRESS_ACTION_LEFT;
                c = 65535;
                break;
            case 1185926986:
                if (str.equals(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_TRIPLE_TAP_DISABLED)) {
                    str2 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_DOUBLE_TAP_DISABLED;
                    str3 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_LONG_PRESS_ACTION_LEFT;
                    c = 7;
                    break;
                }
                str2 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_DOUBLE_TAP_DISABLED;
                str3 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_LONG_PRESS_ACTION_LEFT;
                c = 65535;
                break;
            case 1345282140:
                if (str.equals(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_WEARING_DETECTION)) {
                    str2 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_DOUBLE_TAP_DISABLED;
                    str3 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_LONG_PRESS_ACTION_LEFT;
                    c = 18;
                    break;
                }
                str2 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_DOUBLE_TAP_DISABLED;
                str3 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_LONG_PRESS_ACTION_LEFT;
                c = 65535;
                break;
            case 1528199395:
                if (str.equals(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_LONG_PRESS_ACTION_RIGHT)) {
                    str2 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_DOUBLE_TAP_DISABLED;
                    str3 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_LONG_PRESS_ACTION_LEFT;
                    c = 16;
                    break;
                }
                str2 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_DOUBLE_TAP_DISABLED;
                str3 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_LONG_PRESS_ACTION_LEFT;
                c = 65535;
                break;
            case 1765023905:
                if (str.equals(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_TRIPLE_TAP_ACTION_RIGHT)) {
                    str2 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_DOUBLE_TAP_DISABLED;
                    str3 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_LONG_PRESS_ACTION_LEFT;
                    c = 14;
                    break;
                }
                str2 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_DOUBLE_TAP_DISABLED;
                str3 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_LONG_PRESS_ACTION_LEFT;
                c = 65535;
                break;
            case 2118142267:
                if (str.equals(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_WEARING_TONE)) {
                    str2 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_DOUBLE_TAP_DISABLED;
                    str3 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_LONG_PRESS_ACTION_LEFT;
                    c = 19;
                    break;
                }
                str2 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_DOUBLE_TAP_DISABLED;
                str3 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_LONG_PRESS_ACTION_LEFT;
                c = 65535;
                break;
            case 2124102135:
                if (str.equals(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_SINGLE_TAP_ACTION_RIGHT)) {
                    str2 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_DOUBLE_TAP_DISABLED;
                    str3 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_LONG_PRESS_ACTION_LEFT;
                    c = '\n';
                    break;
                }
                str2 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_DOUBLE_TAP_DISABLED;
                str3 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_LONG_PRESS_ACTION_LEFT;
                c = 65535;
                break;
            default:
                str2 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_DOUBLE_TAP_DISABLED;
                str3 = DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_LONG_PRESS_ACTION_LEFT;
                c = 65535;
                break;
        }
        switch (c) {
            case 0:
            case 1:
            case 2:
            case 3:
            case 4:
                return encodeAudioMode();
            case 5:
                return encodeControlTouchLockMessage(TapAction.SINGLE_TAP, devicePrefs2.getBoolean(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_SINGLE_TAP_DISABLED, false));
            case 6:
                return encodeControlTouchLockMessage(TapAction.DOUBLE_TAP, devicePrefs2.getBoolean(str2, false));
            case 7:
                return encodeControlTouchLockMessage(TapAction.TRIPLE_TAP, devicePrefs2.getBoolean(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_TRIPLE_TAP_DISABLED, false));
            case '\b':
                return encodeControlTouchLockMessage(TapAction.LONG_PRESS, devicePrefs2.getBoolean(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_LONG_PRESS_DISABLED, false));
            case '\t':
                return encodeControlFunctionMessage(TapAction.SINGLE_TAP, false, TapFunction.valueOf(devicePrefs2.getString(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_SINGLE_TAP_ACTION_LEFT, "")));
            case '\n':
                return encodeControlFunctionMessage(TapAction.SINGLE_TAP, true, TapFunction.valueOf(devicePrefs2.getString(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_SINGLE_TAP_ACTION_RIGHT, "")));
            case 11:
                return encodeControlFunctionMessage(TapAction.DOUBLE_TAP, false, TapFunction.valueOf(devicePrefs2.getString(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_DOUBLE_TAP_ACTION_LEFT, "")));
            case '\f':
                return encodeControlFunctionMessage(TapAction.DOUBLE_TAP, true, TapFunction.valueOf(devicePrefs2.getString(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_DOUBLE_TAP_ACTION_RIGHT, "")));
            case '\r':
                return encodeControlFunctionMessage(TapAction.TRIPLE_TAP, false, TapFunction.valueOf(devicePrefs2.getString(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_TRIPLE_TAP_ACTION_LEFT, "")));
            case 14:
                return encodeControlFunctionMessage(TapAction.TRIPLE_TAP, true, TapFunction.valueOf(devicePrefs2.getString(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_TRIPLE_TAP_ACTION_RIGHT, "")));
            case 15:
                return encodeControlFunctionMessage(TapAction.LONG_PRESS, false, TapFunction.valueOf(devicePrefs2.getString(str3, "")));
            case 16:
                return encodeControlFunctionMessage(TapAction.LONG_PRESS, true, TapFunction.valueOf(devicePrefs2.getString(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_LONG_PRESS_ACTION_RIGHT, "")));
            case 17:
                soundcoreLibertyProtocol = this;
                DevicePrefs devicePrefs3 = devicePrefs2;
                switch (AmbientSoundControlButtonMode.fromPreferences(devicePrefs3.getPreferences())) {
                    case NC_AS_OFF:
                        return soundcoreLibertyProtocol.encodeControlAmbientModeMessage(true, true, true);
                    case NC_AS:
                        return soundcoreLibertyProtocol.encodeControlAmbientModeMessage(true, true, false);
                    case NC_OFF:
                        return soundcoreLibertyProtocol.encodeControlAmbientModeMessage(true, false, true);
                    case AS_OFF:
                        return soundcoreLibertyProtocol.encodeControlAmbientModeMessage(false, true, true);
                    default:
                        i = 1;
                        r3 = 0;
                        devicePrefs = devicePrefs3;
                        break;
                }
            case 18:
                soundcoreLibertyProtocol = this;
                devicePrefs = devicePrefs2;
                i = 1;
                r3 = 0;
                break;
            case 19:
                return new SoundcorePacket((short) -29695, new byte[]{encodeBoolean(devicePrefs2.getBoolean(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_WEARING_TONE, false))}).encode();
            case 20:
                return new SoundcorePacket((short) -31999, new byte[]{encodeBoolean(devicePrefs2.getBoolean(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_TOUCH_TONE, false))}).encode();
            default:
                LOG.debug("Unsupported CONFIG: " + str);
                return super.encodeSendConfiguration(str);
        }
        byte[] bArr = new byte[i];
        bArr[r3] = soundcoreLibertyProtocol.encodeBoolean(devicePrefs.getBoolean(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_WEARING_DETECTION, r3));
        return new SoundcorePacket((short) -32511, bArr).encode();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public byte[] encodeDeviceInfoRequest() {
        return new SoundcorePacket((short) 257).encode();
    }

    byte[] encodeMysteryDataRequest1() {
        byte[] payload = {0};
        return new SoundcorePacket((short) -29439, payload).encode();
    }

    byte[] encodeMysteryDataRequest2() {
        return new SoundcorePacket((short) 261).encode();
    }

    byte[] encodeMysteryDataRequest3() {
        byte[] payload = {0};
        return new SoundcorePacket((short) -32251, payload).encode();
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    private byte[] encodeAudioMode() {
        char c;
        byte anc_mode;
        byte anc_strength;
        Prefs prefs = getDevicePrefs();
        String string = prefs.getString(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_AMBIENT_SOUND_CONTROL, "off");
        switch (string.hashCode()) {
            case -1699885912:
                if (string.equals("ambient_sound")) {
                    c = 1;
                    break;
                }
                c = 65535;
                break;
            case 109935:
                if (string.equals("off")) {
                    c = 2;
                    break;
                }
                c = 65535;
                break;
            case 1714793397:
                if (string.equals("noise_cancelling")) {
                    c = 0;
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
                anc_mode = 0;
                break;
            case 1:
                anc_mode = 1;
                break;
            case 2:
                anc_mode = 2;
                break;
            default:
                LOG.error("Invalid Audio Mode selected");
                return null;
        }
        switch (prefs.getInt(DeviceSettingsPreferenceConst.PREF_SONY_AMBIENT_SOUND_LEVEL, 0)) {
            case 0:
                anc_strength = 16;
                break;
            case 1:
                anc_strength = 32;
                break;
            case 2:
                anc_strength = 48;
                break;
            default:
                LOG.error("Invalid ANC Strength selected");
                return null;
        }
        byte adaptive_anc = encodeBoolean(prefs.getBoolean(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_ADAPTIVE_NOISE_CANCELLING, true));
        byte vocal_mode = encodeBoolean(prefs.getBoolean(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_TRANSPARENCY_VOCAL_MODE, false));
        byte windnoise_reduction = encodeBoolean(prefs.getBoolean(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_WIND_NOISE_REDUCTION, false));
        byte[] payload = {anc_mode, anc_strength, vocal_mode, adaptive_anc, windnoise_reduction, 1};
        return new SoundcorePacket((short) -32506, payload).encode();
    }

    private byte[] encodeControlTouchLockMessage(TapAction action, boolean disabled) {
        byte enabled_byte;
        boolean enabled = !disabled;
        switch (action) {
            case SINGLE_TAP:
            case TRIPLE_TAP:
                enabled_byte = encodeBoolean(enabled);
                break;
            case DOUBLE_TAP:
            case LONG_PRESS:
                if (!enabled) {
                    enabled_byte = 16;
                    break;
                } else {
                    enabled_byte = 17;
                    break;
                }
            default:
                LOG.error("Invalid Tap action");
                return null;
        }
        byte[] payload = {0, action.getCode(), enabled_byte};
        return new SoundcorePacket((short) -31996, payload).encode();
    }

    private byte[] encodeControlFunctionMessage(TapAction action, boolean right, TapFunction function) {
        byte function_byte;
        switch (action) {
            case SINGLE_TAP:
            case DOUBLE_TAP:
                function_byte = (byte) (function.getCode() + 96);
                break;
            case TRIPLE_TAP:
                function_byte = (byte) (function.getCode() + 64);
                break;
            case LONG_PRESS:
                function_byte = (byte) (function.getCode() + 80);
                break;
            default:
                LOG.error("Invalid Tap action");
                return null;
        }
        byte[] payload = {encodeBoolean(right), action.getCode(), function_byte};
        return new SoundcorePacket((short) -32508, payload).encode();
    }

    private byte[] encodeControlAmbientModeMessage(boolean z, boolean z2, boolean z3) {
        return new SoundcorePacket((short) -32250, new byte[]{(byte) (((z3 ? 1 : 0) * 4) + ((z2 ? 1 : 0) * 2) + (z ? 1 : 0))}).encode();
    }

    private byte encodeBoolean(boolean bool) {
        return bool ? (byte) 1 : (byte) 0;
    }
}
