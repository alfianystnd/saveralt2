package id.icapps.savera.service.devices.soundcore.motion300;

import androidx.core.view.InputDeviceCompat;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.deviceevents.GBDeviceEvent;
import id.icapps.savera.deviceevents.GBDeviceEventBatteryInfo;
import id.icapps.savera.deviceevents.GBDeviceEventSendBytes;
import id.icapps.savera.deviceevents.GBDeviceEventUpdateDeviceInfo;
import id.icapps.savera.deviceevents.GBDeviceEventUpdateDeviceState;
import id.icapps.savera.deviceevents.GBDeviceEventUpdatePreferences;
import id.icapps.savera.deviceevents.GBDeviceEventVersionInfo;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.BatteryState;
import id.icapps.savera.service.devices.soundcore.SoundcorePacket;
import id.icapps.savera.service.serial.GBDeviceProtocol;
import id.icapps.savera.util.Prefs;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import org.apache.commons.lang3.CharUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes16.dex */
public class SoundcoreMotion300Protocol extends GBDeviceProtocol {
    private static final short CMD_GET_BUTTON_BRIGHTNESS = -27888;
    private static final short CMD_GET_CURRENT_DIRECTION = -29694;
    private static final short CMD_GET_DEVICE_INFO = 257;
    private static final short CMD_GET_EQUALIZER = -30462;
    private static final short CMD_GET_LDAC_MODE = 32513;
    private static final short CMD_NOTIFY_BASS_MODE = -29182;
    private static final short CMD_NOTIFY_BATTERY_INFO = 769;
    private static final short CMD_NOTIFY_CHARGING_INFO = 1025;
    private static final short CMD_NOTIFY_PLAYBACK_INFO = 8449;
    private static final short CMD_NOTIFY_VOLUME_INFO = 2305;
    private static final short CMD_POWER_OFF = -30463;
    private static final short CMD_SET_ADAPTIVE_DIRECTION = -30206;
    private static final short CMD_SET_AUTO_POWER_OFF = -31231;
    private static final short CMD_SET_BUTTON_BRIGHTNESS = -28144;
    private static final short CMD_SET_EQUALIZER_CUSTOM = -29438;
    private static final short CMD_SET_EQUALIZER_PRESET = -29950;
    private static final short CMD_SET_LDAC_MODE = -255;
    private static final short CMD_SET_VOICE_PROMPTS = -28671;
    private final GBDeviceEventBatteryInfo batteryInfo;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) SoundcoreMotion300Protocol.class);
    public static final String[] EQUALIZER_PREFS_FREQ = {DeviceSettingsPreferenceConst.PREF_SOUNDCORE_EQUALIZER_BAND1_FREQ, DeviceSettingsPreferenceConst.PREF_SOUNDCORE_EQUALIZER_BAND2_FREQ, DeviceSettingsPreferenceConst.PREF_SOUNDCORE_EQUALIZER_BAND3_FREQ, DeviceSettingsPreferenceConst.PREF_SOUNDCORE_EQUALIZER_BAND4_FREQ, DeviceSettingsPreferenceConst.PREF_SOUNDCORE_EQUALIZER_BAND5_FREQ, DeviceSettingsPreferenceConst.PREF_SOUNDCORE_EQUALIZER_BAND6_FREQ, DeviceSettingsPreferenceConst.PREF_SOUNDCORE_EQUALIZER_BAND7_FREQ, DeviceSettingsPreferenceConst.PREF_SOUNDCORE_EQUALIZER_BAND8_FREQ, DeviceSettingsPreferenceConst.PREF_SOUNDCORE_EQUALIZER_BAND9_FREQ};
    public static final String[] EQUALIZER_PREFS_VALUE = {DeviceSettingsPreferenceConst.PREF_SOUNDCORE_EQUALIZER_BAND1_VALUE, DeviceSettingsPreferenceConst.PREF_SOUNDCORE_EQUALIZER_BAND2_VALUE, DeviceSettingsPreferenceConst.PREF_SOUNDCORE_EQUALIZER_BAND3_VALUE, DeviceSettingsPreferenceConst.PREF_SOUNDCORE_EQUALIZER_BAND4_VALUE, DeviceSettingsPreferenceConst.PREF_SOUNDCORE_EQUALIZER_BAND5_VALUE, DeviceSettingsPreferenceConst.PREF_SOUNDCORE_EQUALIZER_BAND6_VALUE, DeviceSettingsPreferenceConst.PREF_SOUNDCORE_EQUALIZER_BAND7_VALUE, DeviceSettingsPreferenceConst.PREF_SOUNDCORE_EQUALIZER_BAND8_VALUE, DeviceSettingsPreferenceConst.PREF_SOUNDCORE_EQUALIZER_BAND9_VALUE};

    /* JADX INFO: Access modifiers changed from: protected */
    public SoundcoreMotion300Protocol(GBDevice device) {
        super(device);
        this.batteryInfo = new GBDeviceEventBatteryInfo();
    }

    @Override // id.icapps.savera.service.serial.GBDeviceProtocol
    public GBDeviceEvent[] decodeResponse(byte[] data) {
        ByteBuffer buf = ByteBuffer.wrap(data);
        SoundcorePacket packet = SoundcorePacket.decode(buf);
        if (packet == null) {
            return null;
        }
        short cmd = packet.getCommand();
        byte[] payload = packet.getPayload();
        switch (cmd) {
            case -30462:
                return handlePacketEqualizer(payload);
            case -30206:
                return handlePacketAdaptiveDirection(payload);
            case -27888:
                return handlePacketButtonBrightness(payload);
            case 257:
                return handlePacketDeviceInfo(payload);
            case 769:
                return handlePacketBatteryInfo(payload);
            case InputDeviceCompat.SOURCE_GAMEPAD /* 1025 */:
                return handlePacketChargingInfo(payload);
            case 32513:
                return handlePacketLdacMode(payload);
            default:
                return null;
        }
    }

    private GBDeviceEvent[] handlePacketDeviceInfo(byte[] payload) {
        if (payload.length != 29) {
            return null;
        }
        ByteBuffer buf = ByteBuffer.wrap(payload);
        byte volume = buf.get();
        byte batteryLevel = buf.get();
        byte batteryCharging = buf.get();
        byte currentlyPlaying = buf.get();
        byte voicePrompts = buf.get();
        byte autoPowerOffEnabled = buf.get();
        byte autoPowerOffDuration = buf.get();
        byte[] firmwareBytes = new byte[5];
        byte[] serialBytes = new byte[17];
        buf.get(firmwareBytes);
        buf.get(serialBytes);
        String fwVersion = new String(firmwareBytes, StandardCharsets.UTF_8);
        String serialNumber = new String(serialBytes, StandardCharsets.UTF_8);
        GBDeviceEventVersionInfo versionInfo = new GBDeviceEventVersionInfo();
        versionInfo.fwVersion = fwVersion;
        this.batteryInfo.state = batteryCharging == 0 ? BatteryState.BATTERY_NORMAL : BatteryState.BATTERY_CHARGING;
        this.batteryInfo.level = batteryLevel * 20;
        LOG.debug("Device info: volume={}, battery={}, charging={}, playing={}, prompts={}, autoOff={}, autoOffDuration={}", Byte.valueOf(volume), Byte.valueOf(batteryLevel), Byte.valueOf(batteryCharging), Byte.valueOf(currentlyPlaying), Byte.valueOf(voicePrompts), Byte.valueOf(autoPowerOffEnabled), Byte.valueOf(autoPowerOffDuration));
        GBDeviceEvent[] gBDeviceEventArr = new GBDeviceEvent[6];
        gBDeviceEventArr[0] = versionInfo;
        gBDeviceEventArr[1] = this.batteryInfo;
        gBDeviceEventArr[2] = new GBDeviceEventUpdateDeviceInfo("SERIAL: ", serialNumber);
        gBDeviceEventArr[3] = new GBDeviceEventUpdatePreferences(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_VOICE_PROMPTS, Boolean.valueOf(voicePrompts != 0));
        gBDeviceEventArr[4] = new GBDeviceEventUpdatePreferences(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_AUTO_POWER_OFF, String.valueOf(autoPowerOffDuration + 1));
        gBDeviceEventArr[5] = new GBDeviceEventSendBytes(encodeRequest(CMD_GET_LDAC_MODE));
        return gBDeviceEventArr;
    }

    private GBDeviceEvent[] handlePacketLdacMode(byte[] payload) {
        if (payload.length != 1) {
            return null;
        }
        GBDeviceEvent[] gBDeviceEventArr = new GBDeviceEvent[2];
        gBDeviceEventArr[0] = new GBDeviceEventUpdatePreferences(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_LDAC_MODE, Boolean.valueOf(payload[0] != 0));
        gBDeviceEventArr[1] = new GBDeviceEventSendBytes(encodeRequest(CMD_GET_BUTTON_BRIGHTNESS));
        return gBDeviceEventArr;
    }

    private GBDeviceEvent[] handlePacketButtonBrightness(byte[] payload) {
        if (payload.length != 1) {
            return null;
        }
        return new GBDeviceEvent[]{new GBDeviceEventUpdatePreferences(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_BUTTON_BRIGHTNESS, String.valueOf((int) payload[0])), new GBDeviceEventSendBytes(encodeRequest(CMD_GET_EQUALIZER))};
    }

    private GBDeviceEvent[] handlePacketEqualizer(byte[] payload) {
        if (payload.length != 57) {
            return null;
        }
        Prefs prefs = getDevicePrefs();
        int equalizerDirection = Integer.parseInt(prefs.getString(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_EQUALIZER_DIRECTION, "0"));
        ByteBuffer buf = ByteBuffer.wrap(payload);
        byte adaptiveDirection = buf.get();
        byte currentDirection = buf.get();
        int equalizerPreset = SoundcoreMotion300Protocol$$ExternalSyntheticBackport0.m632m(buf.get());
        byte[] equalizer = new byte[18];
        buf.position(buf.position() + (equalizer.length * equalizerDirection));
        buf.get(equalizer);
        LOG.debug("Equalizer: adaptiveDirection={}, direction={}, preset={}", Byte.valueOf(adaptiveDirection), Byte.valueOf(currentDirection), Integer.valueOf(equalizerPreset));
        Map<String, Object> newPrefs = equalizerToPrefs(equalizer);
        newPrefs.put(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_ADAPTIVE_DIRECTION, Boolean.valueOf(adaptiveDirection != 0));
        newPrefs.put(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_EQUALIZER_PRESET, String.valueOf(equalizerPreset));
        return new GBDeviceEvent[]{new GBDeviceEventUpdatePreferences(newPrefs), new GBDeviceEventUpdateDeviceState(GBDevice.State.INITIALIZED)};
    }

    private GBDeviceEvent[] handlePacketAdaptiveDirection(byte[] payload) {
        if (payload.length != 0) {
            return null;
        }
        Prefs prefs = getDevicePrefs();
        if (prefs.getBoolean(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_ADAPTIVE_DIRECTION, true)) {
            return null;
        }
        return new GBDeviceEvent[]{new GBDeviceEventUpdatePreferences(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_EQUALIZER_DIRECTION, "0"), new GBDeviceEventSendBytes(encodeRequest(CMD_GET_EQUALIZER))};
    }

    private GBDeviceEvent[] handlePacketBatteryInfo(byte[] payload) {
        if (payload.length != 1) {
            return null;
        }
        this.batteryInfo.level = payload[0] * 20;
        return new GBDeviceEvent[]{this.batteryInfo};
    }

    private GBDeviceEvent[] handlePacketChargingInfo(byte[] payload) {
        if (payload.length != 1) {
            return null;
        }
        this.batteryInfo.state = payload[0] == 0 ? BatteryState.BATTERY_NORMAL : BatteryState.BATTERY_CHARGING;
        return new GBDeviceEvent[]{this.batteryInfo};
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    @Override // id.icapps.savera.service.serial.GBDeviceProtocol
    public byte[] encodeSendConfiguration(String config) {
        char c;
        Prefs prefs = getDevicePrefs();
        switch (config.hashCode()) {
            case -1811432939:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_VOICE_PROMPTS)) {
                    c = 0;
                    break;
                }
                c = 65535;
                break;
            case -1660377546:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_EQUALIZER_BAND3_VALUE)) {
                    c = '\f';
                    break;
                }
                c = 65535;
                break;
            case -1517826437:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_EQUALIZER_BAND8_VALUE)) {
                    c = 22;
                    break;
                }
                c = 65535;
                break;
            case -1419808701:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_ADAPTIVE_DIRECTION)) {
                    c = 4;
                    break;
                }
                c = 65535;
                break;
            case -772873865:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_EQUALIZER_BAND4_VALUE)) {
                    c = 14;
                    break;
                }
                c = 65535;
                break;
            case -630322756:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_EQUALIZER_BAND9_VALUE)) {
                    c = 24;
                    break;
                }
                c = 65535;
                break;
            case -87456142:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_AUTO_POWER_OFF)) {
                    c = 2;
                    break;
                }
                c = 65535;
                break;
            case 114629816:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_EQUALIZER_BAND5_VALUE)) {
                    c = 16;
                    break;
                }
                c = 65535;
                break;
            case 165815253:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_EQUALIZER_BAND1_FREQ)) {
                    c = 7;
                    break;
                }
                c = 65535;
                break;
            case 194444404:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_EQUALIZER_BAND2_FREQ)) {
                    c = '\t';
                    break;
                }
                c = 65535;
                break;
            case 223073555:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_EQUALIZER_BAND3_FREQ)) {
                    c = 11;
                    break;
                }
                c = 65535;
                break;
            case 251702706:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_EQUALIZER_BAND4_FREQ)) {
                    c = CharUtils.f879CR;
                    break;
                }
                c = 65535;
                break;
            case 280331857:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_EQUALIZER_BAND5_FREQ)) {
                    c = 15;
                    break;
                }
                c = 65535;
                break;
            case 308961008:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_EQUALIZER_BAND6_FREQ)) {
                    c = 17;
                    break;
                }
                c = 65535;
                break;
            case 337590159:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_EQUALIZER_BAND7_FREQ)) {
                    c = 19;
                    break;
                }
                c = 65535;
                break;
            case 366219310:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_EQUALIZER_BAND8_FREQ)) {
                    c = 21;
                    break;
                }
                c = 65535;
                break;
            case 394848461:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_EQUALIZER_BAND9_FREQ)) {
                    c = 23;
                    break;
                }
                c = 65535;
                break;
            case 415790737:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_BUTTON_BRIGHTNESS)) {
                    c = 1;
                    break;
                }
                c = 65535;
                break;
            case 859582388:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_EQUALIZER_BAND1_VALUE)) {
                    c = '\b';
                    break;
                }
                c = 65535;
                break;
            case 1002133497:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_EQUALIZER_BAND6_VALUE)) {
                    c = 18;
                    break;
                }
                c = 65535;
                break;
            case 1051775865:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_EQUALIZER_PRESET)) {
                    c = 5;
                    break;
                }
                c = 65535;
                break;
            case 1257404731:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_LDAC_MODE)) {
                    c = 3;
                    break;
                }
                c = 65535;
                break;
            case 1627658405:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_EQUALIZER_DIRECTION)) {
                    c = 6;
                    break;
                }
                c = 65535;
                break;
            case 1747086069:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_EQUALIZER_BAND2_VALUE)) {
                    c = '\n';
                    break;
                }
                c = 65535;
                break;
            case 1889637178:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_EQUALIZER_BAND7_VALUE)) {
                    c = 20;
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
                return encodeSetBoolean(prefs, DeviceSettingsPreferenceConst.PREF_SOUNDCORE_VOICE_PROMPTS, CMD_SET_VOICE_PROMPTS);
            case 1:
                return encodeSetByte(prefs, DeviceSettingsPreferenceConst.PREF_SOUNDCORE_BUTTON_BRIGHTNESS, CMD_SET_BUTTON_BRIGHTNESS);
            case 2:
                return encodeSetAutoPowerOff(prefs);
            case 3:
                return encodeSetBoolean(prefs, DeviceSettingsPreferenceConst.PREF_SOUNDCORE_LDAC_MODE, CMD_SET_LDAC_MODE);
            case 4:
                return encodeSetBoolean(prefs, DeviceSettingsPreferenceConst.PREF_SOUNDCORE_ADAPTIVE_DIRECTION, CMD_SET_ADAPTIVE_DIRECTION);
            case 5:
                return encodeSetByte(prefs, DeviceSettingsPreferenceConst.PREF_SOUNDCORE_EQUALIZER_PRESET, CMD_SET_EQUALIZER_PRESET);
            case 6:
                return encodeRequest(CMD_GET_EQUALIZER);
            case 7:
            case '\b':
            case '\t':
            case '\n':
            case 11:
            case '\f':
            case '\r':
            case 14:
            case 15:
            case 16:
            case 17:
            case 18:
            case 19:
            case 20:
            case 21:
            case 22:
            case 23:
            case 24:
                return encodeSetEqualizerCustom(prefs);
            default:
                return super.encodeSendConfiguration(config);
        }
    }

    private byte[] encodeRequest(short cmd) {
        return new SoundcorePacket(cmd).encode();
    }

    public byte[] encodeGetDeviceInfo() {
        return encodeRequest((short) 257);
    }

    @Override // id.icapps.savera.service.serial.GBDeviceProtocol
    public byte[] encodePowerOff() {
        return encodeRequest(CMD_POWER_OFF);
    }

    private byte[] encodeSetBoolean(Prefs prefs, String pref, short cmd) {
        byte[] payload = {prefs.getBoolean(pref, true)};
        return new SoundcorePacket(cmd, payload).encode();
    }

    private byte[] encodeSetByte(Prefs prefs, String pref, short cmd) {
        byte value = (byte) Integer.parseInt(prefs.getString(pref, "0"));
        byte[] payload = {value};
        return new SoundcorePacket(cmd, payload).encode();
    }

    private byte[] encodeSetAutoPowerOff(Prefs prefs) {
        byte[] payload;
        byte duration = (byte) Integer.parseInt(prefs.getString(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_AUTO_POWER_OFF, "2"));
        if (duration > 0) {
            payload = new byte[]{1, (byte) (duration - 1)};
        } else {
            payload = new byte[]{0, 0};
        }
        return new SoundcorePacket(CMD_SET_AUTO_POWER_OFF, payload).encode();
    }

    private byte[] encodeSetEqualizerCustom(Prefs prefs) {
        ByteBuffer buf = ByteBuffer.allocate(21);
        int eqDirection = Integer.parseInt(prefs.getString(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_EQUALIZER_DIRECTION, "0"));
        byte[] equalizer = equalizerFromPrefs(prefs);
        buf.put((byte) (1 << eqDirection));
        buf.put((byte) 1);
        buf.put((byte) -1);
        buf.put(equalizer);
        return new SoundcorePacket(CMD_SET_EQUALIZER_CUSTOM, buf.array()).encode();
    }

    private Map<String, Object> equalizerToPrefs(byte[] equalizer) {
        Map<String, Object> prefs = new HashMap<>();
        for (int i = 0; i < EQUALIZER_PREFS_FREQ.length; i++) {
            byte freq = equalizer[(i * 2) + 1];
            int value = SoundcoreMotion300Protocol$$ExternalSyntheticBackport0.m632m(equalizer[i * 2]);
            prefs.put(EQUALIZER_PREFS_FREQ[i], Byte.valueOf(freq));
            prefs.put(EQUALIZER_PREFS_VALUE[i], Integer.valueOf(value - 60));
        }
        return prefs;
    }

    private byte[] equalizerFromPrefs(Prefs prefs) {
        byte[] equalizer = new byte[EQUALIZER_PREFS_FREQ.length * 2];
        for (int i = 0; i < EQUALIZER_PREFS_FREQ.length; i++) {
            int freq = Integer.parseInt(prefs.getString(EQUALIZER_PREFS_FREQ[i], "0"));
            int value = prefs.getInt(EQUALIZER_PREFS_VALUE[i], 60);
            equalizer[(i * 2) + 1] = (byte) freq;
            equalizer[i * 2] = (byte) (value + 60);
        }
        return equalizer;
    }
}
