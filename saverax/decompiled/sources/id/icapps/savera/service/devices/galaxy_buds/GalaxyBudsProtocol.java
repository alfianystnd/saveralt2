package id.icapps.savera.service.devices.galaxy_buds;

import android.content.SharedPreferences;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.deviceevents.GBDeviceEvent;
import id.icapps.savera.deviceevents.GBDeviceEventBatteryInfo;
import id.icapps.savera.deviceevents.GBDeviceEventVersionInfo;
import id.icapps.savera.devices.makibeshr3.MakibesHR3Constants;
import id.icapps.savera.devices.miband.MiBandConst;
import id.icapps.savera.devices.pebble.PebbleIconID;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.BatteryState;
import id.icapps.savera.model.DeviceType;
import id.icapps.savera.service.serial.GBDeviceProtocol;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.CheckSums;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import org.apache.commons.lang3.CharUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes13.dex */
public class GalaxyBudsProtocol extends GBDeviceProtocol {
    private static final byte EOM_BUDS = -18;
    private static final byte EOM_BUDS_PLUS = -35;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) GalaxyBudsProtocol.class);
    private static final byte SOM_BUDS = -2;
    private static final byte SOM_BUDS_PLUS = -3;
    private static final byte battery_status = 96;
    private static final byte battery_status2 = 97;
    private static final byte extra_high_ambient = -106;
    private static final byte find_device_start = -96;
    private static final byte find_device_stop = -95;
    private static final byte get_debug_build_info = 40;
    private static final byte get_debug_get_all_data = 38;
    private static final byte get_debug_get_version = 36;
    private static final byte get_serial_number = 41;
    private static final byte in_ear_detection = 110;
    private static final byte set_adjust_sound_sync = -123;
    private static final byte set_ambient_mode = Byte.MIN_VALUE;
    private static final byte set_ambient_mode_during_calls = -117;
    private static final byte set_ambient_voice_focus = -123;
    private static final byte set_ambient_volume = -124;
    private static final byte set_automatic_noise_cancelling = -104;
    private static final byte set_balance = -113;
    private static final byte set_customize_ambient_sound = -126;
    private static final byte set_detect_conversations = 122;
    private static final byte set_detect_conversations_duration = 123;
    private static final byte set_equalizer = -122;
    private static final byte set_game_mode = -121;
    private static final byte set_live_pro_game_mode = -123;
    private static final byte set_lock_touch = -112;
    private static final byte set_mute_earbud = -94;
    private static final byte set_noise_controls = 120;
    private static final byte set_noise_controls_with_one_earbud = 111;
    private static final byte set_noise_reduction_level = -125;
    private static final byte set_outside_double_tap = -107;
    private static final byte set_pressure_relief = -97;
    private static final byte set_reset = 80;
    private static final byte set_seamless_connection = -81;
    private static final byte set_spatial_audio_control = -61;
    private static final byte set_speak_seamlessly = 125;
    private static final byte set_touch_and_hold_noise_controls = 121;
    private static final byte set_touchpad_options = -110;
    private static final byte set_voice_noti_status = -92;
    private static final byte set_voice_wake_up = -105;
    private static final byte voice_wake_up_event = -102;
    private static final byte voice_wake_up_language = -103;
    private byte EndOfMessage;
    private byte StartOfMessage;
    final UUID UUID_GALAXY_BUDS_DEVICE_CTRL;
    final UUID UUID_GALAXY_BUDS_LIVE_DEVICE_CTRL;
    private boolean isFirstExchange;

    @Override // id.icapps.savera.service.serial.GBDeviceProtocol
    public GBDeviceEvent[] decodeResponse(byte[] responseData) {
        int length;
        List<GBDeviceEvent> devEvts = new ArrayList<>();
        LOG.debug("received data: " + C2505GB.hexdump(responseData));
        LOG.debug("received data length: " + responseData.length);
        if (this.isFirstExchange) {
            this.isFirstExchange = false;
            devEvts.add(new GBDeviceEventVersionInfo());
        }
        ByteBuffer incoming = ByteBuffer.wrap(responseData);
        incoming.order(ByteOrder.LITTLE_ENDIAN);
        byte sof = incoming.get();
        if (sof != this.StartOfMessage) {
            LOG.error("Error in message, wrong start of frame: " + C2505GB.hexdump(responseData));
            return null;
        }
        if (this.StartOfMessage == -3) {
            length = incoming.get() & 255;
            incoming.get();
        } else {
            incoming.get();
            length = incoming.get() & 255;
        }
        byte message_id = incoming.get();
        try {
            byte[] payload = Arrays.copyOfRange(responseData, incoming.position(), incoming.position() + length);
            switch (message_id) {
                case 96:
                    devEvts.addAll(handleBatteryInfo(Arrays.copyOfRange(payload, 1, 11)));
                    break;
                case PebbleIconID.THUMBS_UP /* 97 */:
                    devEvts.addAll(handleBatteryInfo(Arrays.copyOfRange(payload, 2, 12)));
                    break;
                default:
                    LOG.debug("Unhandled: " + C2505GB.hexdump(responseData));
                    break;
            }
            return (GBDeviceEvent[]) devEvts.toArray(new GBDeviceEvent[devEvts.size()]);
        } catch (Exception e) {
            LOG.error("Error getting payload data: " + length + " , " + e);
            return null;
        }
    }

    byte[] encodeMessage(byte command) {
        ByteBuffer msgBuf = ByteBuffer.allocate(7);
        msgBuf.order(ByteOrder.LITTLE_ENDIAN);
        msgBuf.put(this.StartOfMessage);
        if (this.StartOfMessage == -3) {
            msgBuf.put((byte) 3);
            msgBuf.put((byte) 0);
        } else {
            msgBuf.put((byte) 0);
            msgBuf.put((byte) 3);
        }
        msgBuf.put(command);
        msgBuf.putShort((short) CheckSums.crc16_ccitt(new byte[]{command}));
        msgBuf.put(this.EndOfMessage);
        LOG.debug("DEBUG: " + C2505GB.hexdump(msgBuf.array()));
        return msgBuf.array();
    }

    byte[] encodeMessage(byte command, byte parameter) {
        ByteBuffer msgBuf = ByteBuffer.allocate(8);
        msgBuf.order(ByteOrder.LITTLE_ENDIAN);
        msgBuf.put(this.StartOfMessage);
        if (this.StartOfMessage == -3) {
            msgBuf.put((byte) 4);
            msgBuf.put((byte) 0);
        } else {
            msgBuf.put((byte) 0);
            msgBuf.put((byte) 4);
        }
        msgBuf.put(command);
        msgBuf.put(parameter);
        msgBuf.putShort((short) CheckSums.crc16_ccitt(new byte[]{command, parameter}));
        msgBuf.put(this.EndOfMessage);
        LOG.debug("DEBUG: " + C2505GB.hexdump(msgBuf.array()));
        return msgBuf.array();
    }

    byte[] encodeMessage(byte command, byte parameter, byte value) {
        ByteBuffer msgBuf = ByteBuffer.allocate(9);
        msgBuf.order(ByteOrder.LITTLE_ENDIAN);
        msgBuf.put(this.StartOfMessage);
        if (this.StartOfMessage == -3) {
            msgBuf.put((byte) 5);
            msgBuf.put((byte) 0);
        } else {
            msgBuf.put((byte) 0);
            msgBuf.put((byte) 5);
        }
        msgBuf.put(command);
        msgBuf.put(parameter);
        msgBuf.put(value);
        msgBuf.putShort((short) CheckSums.crc16_ccitt(new byte[]{command, parameter, value}));
        msgBuf.put(this.EndOfMessage);
        LOG.debug("DEBUG: " + C2505GB.hexdump(msgBuf.array()));
        return msgBuf.array();
    }

    byte[] encodeMessage(byte command, byte[] payload) {
        byte payload_size = (byte) (payload.length + 3);
        ByteBuffer msgBuf = ByteBuffer.allocate(payload_size + 4);
        msgBuf.order(ByteOrder.LITTLE_ENDIAN);
        msgBuf.put(this.StartOfMessage);
        if (this.StartOfMessage == -3) {
            msgBuf.put(payload_size);
            msgBuf.put((byte) 0);
        } else {
            msgBuf.put((byte) 0);
            msgBuf.put(payload_size);
        }
        msgBuf.put(command);
        msgBuf.put(payload);
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        try {
            outputStream.write(command);
            outputStream.write(payload);
        } catch (IOException e) {
            LOG.warn("Assembling message failed: " + e.getMessage());
        }
        msgBuf.putShort((short) CheckSums.crc16_ccitt(outputStream.toByteArray()));
        msgBuf.put(this.EndOfMessage);
        LOG.debug("DEBUG: " + C2505GB.hexdump(msgBuf.array()));
        return msgBuf.array();
    }

    @Override // id.icapps.savera.service.serial.GBDeviceProtocol
    public byte[] encodeFindDevice(boolean start) {
        byte command = start ? (byte) -96 : (byte) -95;
        return encodeMessage(command);
    }

    @Override // id.icapps.savera.service.serial.GBDeviceProtocol
    public byte[] encodeReset(int reset) {
        if (reset == 2) {
            return encodeMessage((byte) 80);
        }
        return null;
    }

    @Override // id.icapps.savera.service.serial.GBDeviceProtocol
    public byte[] encodeTestNewFunction() {
        return null;
    }

    @Override // id.icapps.savera.service.serial.GBDeviceProtocol
    public byte[] encodeSendConfiguration(String str) {
        String str2;
        String str3;
        String str4;
        String str5;
        String str6;
        char c;
        String str7;
        SharedPreferences deviceSpecificSharedPrefs = GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress());
        switch (str.hashCode()) {
            case -1746287375:
                str2 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_EQUALIZER;
                str3 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_LEFT;
                str4 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_VOICE_FOCUS;
                str5 = DeviceSettingsPreferenceConst.PREFS_NOISE_CONTROL_WITH_ONE_EARBUD;
                str6 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_MODE_DURING_CALL;
                if (str.equals(str6)) {
                    c = 3;
                    break;
                }
                c = 65535;
                break;
            case -1514503247:
                str2 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_EQUALIZER;
                str4 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_VOICE_FOCUS;
                str3 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_LEFT;
                if (str.equals(str3)) {
                    str5 = DeviceSettingsPreferenceConst.PREFS_NOISE_CONTROL_WITH_ONE_EARBUD;
                    str6 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_MODE_DURING_CALL;
                    c = 23;
                    break;
                }
                str5 = DeviceSettingsPreferenceConst.PREFS_NOISE_CONTROL_WITH_ONE_EARBUD;
                str6 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_MODE_DURING_CALL;
                c = 65535;
                break;
            case -1509103896:
                str7 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_VOICE_FOCUS;
                str2 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_EQUALIZER;
                if (str.equals(str2)) {
                    str4 = str7;
                    str3 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_LEFT;
                    str5 = DeviceSettingsPreferenceConst.PREFS_NOISE_CONTROL_WITH_ONE_EARBUD;
                    str6 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_MODE_DURING_CALL;
                    c = 20;
                    break;
                }
                str4 = str7;
                str3 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_LEFT;
                str5 = DeviceSettingsPreferenceConst.PREFS_NOISE_CONTROL_WITH_ONE_EARBUD;
                str6 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_MODE_DURING_CALL;
                c = 65535;
                break;
            case -1487495942:
                str7 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_VOICE_FOCUS;
                if (!str.equals(str7)) {
                    str2 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_EQUALIZER;
                    str4 = str7;
                    str3 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_LEFT;
                    str5 = DeviceSettingsPreferenceConst.PREFS_NOISE_CONTROL_WITH_ONE_EARBUD;
                    str6 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_MODE_DURING_CALL;
                    c = 65535;
                    break;
                } else {
                    str2 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_EQUALIZER;
                    str4 = str7;
                    str3 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_LEFT;
                    str5 = DeviceSettingsPreferenceConst.PREFS_NOISE_CONTROL_WITH_ONE_EARBUD;
                    str6 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_MODE_DURING_CALL;
                    c = 16;
                    break;
                }
            case -1400490220:
                if (str.equals(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_MODE)) {
                    str2 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_EQUALIZER;
                    str3 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_LEFT;
                    str4 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_VOICE_FOCUS;
                    str5 = DeviceSettingsPreferenceConst.PREFS_NOISE_CONTROL_WITH_ONE_EARBUD;
                    str6 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_MODE_DURING_CALL;
                    c = 14;
                    break;
                }
                str2 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_EQUALIZER;
                str3 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_LEFT;
                str4 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_VOICE_FOCUS;
                str5 = DeviceSettingsPreferenceConst.PREFS_NOISE_CONTROL_WITH_ONE_EARBUD;
                str6 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_MODE_DURING_CALL;
                c = 65535;
                break;
            case -1351682586:
                if (str.equals(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_GAME_MODE)) {
                    str2 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_EQUALIZER;
                    str3 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_LEFT;
                    str4 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_VOICE_FOCUS;
                    str5 = DeviceSettingsPreferenceConst.PREFS_NOISE_CONTROL_WITH_ONE_EARBUD;
                    str6 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_MODE_DURING_CALL;
                    c = 19;
                    break;
                }
                str2 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_EQUALIZER;
                str3 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_LEFT;
                str4 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_VOICE_FOCUS;
                str5 = DeviceSettingsPreferenceConst.PREFS_NOISE_CONTROL_WITH_ONE_EARBUD;
                str6 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_MODE_DURING_CALL;
                c = 65535;
                break;
            case -1304507519:
                if (str.equals(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_2_NOISE_CONTROL)) {
                    str2 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_EQUALIZER;
                    str3 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_LEFT;
                    str4 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_VOICE_FOCUS;
                    str5 = DeviceSettingsPreferenceConst.PREFS_NOISE_CONTROL_WITH_ONE_EARBUD;
                    str6 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_MODE_DURING_CALL;
                    c = '\b';
                    break;
                }
                str2 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_EQUALIZER;
                str3 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_LEFT;
                str4 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_VOICE_FOCUS;
                str5 = DeviceSettingsPreferenceConst.PREFS_NOISE_CONTROL_WITH_ONE_EARBUD;
                str6 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_MODE_DURING_CALL;
                c = 65535;
                break;
            case -1288418229:
                if (str.equals(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_VOLUME)) {
                    str2 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_EQUALIZER;
                    str3 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_LEFT;
                    str4 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_VOICE_FOCUS;
                    str5 = DeviceSettingsPreferenceConst.PREFS_NOISE_CONTROL_WITH_ONE_EARBUD;
                    str6 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_MODE_DURING_CALL;
                    c = 17;
                    break;
                }
                str2 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_EQUALIZER;
                str3 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_LEFT;
                str4 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_VOICE_FOCUS;
                str5 = DeviceSettingsPreferenceConst.PREFS_NOISE_CONTROL_WITH_ONE_EARBUD;
                str6 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_MODE_DURING_CALL;
                c = 65535;
                break;
            case -1228607511:
                if (str.equals(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_PRO_AMBIENT_VOLUME_LEFT)) {
                    str2 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_EQUALIZER;
                    str3 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_LEFT;
                    str4 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_VOICE_FOCUS;
                    str5 = DeviceSettingsPreferenceConst.PREFS_NOISE_CONTROL_WITH_ONE_EARBUD;
                    str6 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_MODE_DURING_CALL;
                    c = '\f';
                    break;
                }
                str2 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_EQUALIZER;
                str3 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_LEFT;
                str4 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_VOICE_FOCUS;
                str5 = DeviceSettingsPreferenceConst.PREFS_NOISE_CONTROL_WITH_ONE_EARBUD;
                str6 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_MODE_DURING_CALL;
                c = 65535;
                break;
            case -1068998466:
                if (str.equals(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_PRO_IN_EAR_DETECTION)) {
                    str2 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_EQUALIZER;
                    str3 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_LEFT;
                    str4 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_VOICE_FOCUS;
                    str5 = DeviceSettingsPreferenceConst.PREFS_NOISE_CONTROL_WITH_ONE_EARBUD;
                    str6 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_MODE_DURING_CALL;
                    c = 5;
                    break;
                }
                str2 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_EQUALIZER;
                str3 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_LEFT;
                str4 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_VOICE_FOCUS;
                str5 = DeviceSettingsPreferenceConst.PREFS_NOISE_CONTROL_WITH_ONE_EARBUD;
                str6 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_MODE_DURING_CALL;
                c = 65535;
                break;
            case -888477790:
                if (str.equals(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_PRESSURE_RELIEF)) {
                    str2 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_EQUALIZER;
                    str3 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_LEFT;
                    str4 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_VOICE_FOCUS;
                    str5 = DeviceSettingsPreferenceConst.PREFS_NOISE_CONTROL_WITH_ONE_EARBUD;
                    str6 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_MODE_DURING_CALL;
                    c = 28;
                    break;
                }
                str2 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_EQUALIZER;
                str3 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_LEFT;
                str4 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_VOICE_FOCUS;
                str5 = DeviceSettingsPreferenceConst.PREFS_NOISE_CONTROL_WITH_ONE_EARBUD;
                str6 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_MODE_DURING_CALL;
                c = 65535;
                break;
            case -837298302:
                if (str.equals(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_LEFT_SWITCH)) {
                    str2 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_EQUALIZER;
                    str3 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_LEFT;
                    str4 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_VOICE_FOCUS;
                    str5 = DeviceSettingsPreferenceConst.PREFS_NOISE_CONTROL_WITH_ONE_EARBUD;
                    str6 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_MODE_DURING_CALL;
                    c = 26;
                    break;
                }
                str2 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_EQUALIZER;
                str3 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_LEFT;
                str4 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_VOICE_FOCUS;
                str5 = DeviceSettingsPreferenceConst.PREFS_NOISE_CONTROL_WITH_ONE_EARBUD;
                str6 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_MODE_DURING_CALL;
                c = 65535;
                break;
            case -719506335:
                if (str.equals(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_RIGHT_SWITCH)) {
                    str2 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_EQUALIZER;
                    str3 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_LEFT;
                    str4 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_VOICE_FOCUS;
                    str5 = DeviceSettingsPreferenceConst.PREFS_NOISE_CONTROL_WITH_ONE_EARBUD;
                    str6 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_MODE_DURING_CALL;
                    c = 25;
                    break;
                }
                str2 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_EQUALIZER;
                str3 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_LEFT;
                str4 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_VOICE_FOCUS;
                str5 = DeviceSettingsPreferenceConst.PREFS_NOISE_CONTROL_WITH_ONE_EARBUD;
                str6 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_MODE_DURING_CALL;
                c = 65535;
                break;
            case -459966018:
                if (str.equals(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_SOUND)) {
                    str2 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_EQUALIZER;
                    str3 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_LEFT;
                    str4 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_VOICE_FOCUS;
                    str5 = DeviceSettingsPreferenceConst.PREFS_NOISE_CONTROL_WITH_ONE_EARBUD;
                    str6 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_MODE_DURING_CALL;
                    c = '\n';
                    break;
                }
                str2 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_EQUALIZER;
                str3 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_LEFT;
                str4 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_VOICE_FOCUS;
                str5 = DeviceSettingsPreferenceConst.PREFS_NOISE_CONTROL_WITH_ONE_EARBUD;
                str6 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_MODE_DURING_CALL;
                c = 65535;
                break;
            case -275022532:
                if (str.equals(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_PRO_NOISE_CONTROL)) {
                    str2 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_EQUALIZER;
                    str3 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_LEFT;
                    str4 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_VOICE_FOCUS;
                    str5 = DeviceSettingsPreferenceConst.PREFS_NOISE_CONTROL_WITH_ONE_EARBUD;
                    str6 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_MODE_DURING_CALL;
                    c = 7;
                    break;
                }
                str2 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_EQUALIZER;
                str3 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_LEFT;
                str4 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_VOICE_FOCUS;
                str5 = DeviceSettingsPreferenceConst.PREFS_NOISE_CONTROL_WITH_ONE_EARBUD;
                str6 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_MODE_DURING_CALL;
                c = 65535;
                break;
            case -7259117:
                if (str.equals(DeviceSettingsPreferenceConst.PREFS_NOISE_CONTROL_WITH_ONE_EARBUD)) {
                    str2 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_EQUALIZER;
                    str3 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_LEFT;
                    str4 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_VOICE_FOCUS;
                    str5 = DeviceSettingsPreferenceConst.PREFS_NOISE_CONTROL_WITH_ONE_EARBUD;
                    str6 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_MODE_DURING_CALL;
                    c = 4;
                    break;
                }
                str2 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_EQUALIZER;
                str3 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_LEFT;
                str4 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_VOICE_FOCUS;
                str5 = DeviceSettingsPreferenceConst.PREFS_NOISE_CONTROL_WITH_ONE_EARBUD;
                str6 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_MODE_DURING_CALL;
                c = 65535;
                break;
            case 200334629:
                if (str.equals(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_PRO_AMBIENT_SOUND_TONE)) {
                    str2 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_EQUALIZER;
                    str3 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_LEFT;
                    str4 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_VOICE_FOCUS;
                    str5 = DeviceSettingsPreferenceConst.PREFS_NOISE_CONTROL_WITH_ONE_EARBUD;
                    str6 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_MODE_DURING_CALL;
                    c = CharUtils.f879CR;
                    break;
                }
                str2 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_EQUALIZER;
                str3 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_LEFT;
                str4 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_VOICE_FOCUS;
                str5 = DeviceSettingsPreferenceConst.PREFS_NOISE_CONTROL_WITH_ONE_EARBUD;
                str6 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_MODE_DURING_CALL;
                c = 65535;
                break;
            case 300700594:
                if (str.equals(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_RIGHT)) {
                    str2 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_EQUALIZER;
                    str3 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_LEFT;
                    str4 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_VOICE_FOCUS;
                    str5 = DeviceSettingsPreferenceConst.PREFS_NOISE_CONTROL_WITH_ONE_EARBUD;
                    str6 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_MODE_DURING_CALL;
                    c = 24;
                    break;
                }
                str2 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_EQUALIZER;
                str3 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_LEFT;
                str4 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_VOICE_FOCUS;
                str5 = DeviceSettingsPreferenceConst.PREFS_NOISE_CONTROL_WITH_ONE_EARBUD;
                str6 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_MODE_DURING_CALL;
                c = 65535;
                break;
            case 573533818:
                if (str.equals(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_PRO_AMBIENT_VOLUME_RIGHT)) {
                    str2 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_EQUALIZER;
                    str3 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_LEFT;
                    str4 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_VOICE_FOCUS;
                    str5 = DeviceSettingsPreferenceConst.PREFS_NOISE_CONTROL_WITH_ONE_EARBUD;
                    str6 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_MODE_DURING_CALL;
                    c = 11;
                    break;
                }
                str2 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_EQUALIZER;
                str3 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_LEFT;
                str4 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_VOICE_FOCUS;
                str5 = DeviceSettingsPreferenceConst.PREFS_NOISE_CONTROL_WITH_ONE_EARBUD;
                str6 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_MODE_DURING_CALL;
                c = 65535;
                break;
            case 590377639:
                if (str.equals(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_PRO_VOICE_DETECT_DURATION)) {
                    str2 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_EQUALIZER;
                    str3 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_LEFT;
                    str4 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_VOICE_FOCUS;
                    str5 = DeviceSettingsPreferenceConst.PREFS_NOISE_CONTROL_WITH_ONE_EARBUD;
                    str6 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_MODE_DURING_CALL;
                    c = 2;
                    break;
                }
                str2 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_EQUALIZER;
                str3 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_LEFT;
                str4 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_VOICE_FOCUS;
                str5 = DeviceSettingsPreferenceConst.PREFS_NOISE_CONTROL_WITH_ONE_EARBUD;
                str6 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_MODE_DURING_CALL;
                c = 65535;
                break;
            case 884401631:
                if (str.equals(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_PRO_ANC_LEVEL)) {
                    str2 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_EQUALIZER;
                    str3 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_LEFT;
                    str4 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_VOICE_FOCUS;
                    str5 = DeviceSettingsPreferenceConst.PREFS_NOISE_CONTROL_WITH_ONE_EARBUD;
                    str6 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_MODE_DURING_CALL;
                    c = '\t';
                    break;
                }
                str2 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_EQUALIZER;
                str3 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_LEFT;
                str4 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_VOICE_FOCUS;
                str5 = DeviceSettingsPreferenceConst.PREFS_NOISE_CONTROL_WITH_ONE_EARBUD;
                str6 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_MODE_DURING_CALL;
                c = 65535;
                break;
            case 1203946976:
                if (str.equals(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_PRO_BALANCE)) {
                    str2 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_EQUALIZER;
                    str3 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_LEFT;
                    str4 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_VOICE_FOCUS;
                    str5 = DeviceSettingsPreferenceConst.PREFS_NOISE_CONTROL_WITH_ONE_EARBUD;
                    str6 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_MODE_DURING_CALL;
                    c = 6;
                    break;
                }
                str2 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_EQUALIZER;
                str3 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_LEFT;
                str4 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_VOICE_FOCUS;
                str5 = DeviceSettingsPreferenceConst.PREFS_NOISE_CONTROL_WITH_ONE_EARBUD;
                str6 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_MODE_DURING_CALL;
                c = 65535;
                break;
            case 1248243881:
                if (str.equals(DeviceSettingsPreferenceConst.PREFS_GALAXY_BUDS_SEAMLESS_CONNECTION)) {
                    str2 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_EQUALIZER;
                    str3 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_LEFT;
                    str4 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_VOICE_FOCUS;
                    str5 = DeviceSettingsPreferenceConst.PREFS_NOISE_CONTROL_WITH_ONE_EARBUD;
                    str6 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_MODE_DURING_CALL;
                    c = 15;
                    break;
                }
                str2 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_EQUALIZER;
                str3 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_LEFT;
                str4 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_VOICE_FOCUS;
                str5 = DeviceSettingsPreferenceConst.PREFS_NOISE_CONTROL_WITH_ONE_EARBUD;
                str6 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_MODE_DURING_CALL;
                c = 65535;
                break;
            case 1298472090:
                if (str.equals(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_EQUALIZER_MODE)) {
                    str2 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_EQUALIZER;
                    str3 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_LEFT;
                    str4 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_VOICE_FOCUS;
                    str5 = DeviceSettingsPreferenceConst.PREFS_NOISE_CONTROL_WITH_ONE_EARBUD;
                    str6 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_MODE_DURING_CALL;
                    c = 22;
                    break;
                }
                str2 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_EQUALIZER;
                str3 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_LEFT;
                str4 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_VOICE_FOCUS;
                str5 = DeviceSettingsPreferenceConst.PREFS_NOISE_CONTROL_WITH_ONE_EARBUD;
                str6 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_MODE_DURING_CALL;
                c = 65535;
                break;
            case 1318688213:
                if (str.equals(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_LOCK_TOUCH)) {
                    str2 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_EQUALIZER;
                    str3 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_LEFT;
                    str4 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_VOICE_FOCUS;
                    str5 = DeviceSettingsPreferenceConst.PREFS_NOISE_CONTROL_WITH_ONE_EARBUD;
                    str6 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_MODE_DURING_CALL;
                    c = 18;
                    break;
                }
                str2 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_EQUALIZER;
                str3 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_LEFT;
                str4 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_VOICE_FOCUS;
                str5 = DeviceSettingsPreferenceConst.PREFS_NOISE_CONTROL_WITH_ONE_EARBUD;
                str6 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_MODE_DURING_CALL;
                c = 65535;
                break;
            case 1342112045:
                if (str.equals(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_LIVE_ANC)) {
                    str2 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_EQUALIZER;
                    str3 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_LEFT;
                    str4 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_VOICE_FOCUS;
                    str5 = DeviceSettingsPreferenceConst.PREFS_NOISE_CONTROL_WITH_ONE_EARBUD;
                    str6 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_MODE_DURING_CALL;
                    c = 27;
                    break;
                }
                str2 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_EQUALIZER;
                str3 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_LEFT;
                str4 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_VOICE_FOCUS;
                str5 = DeviceSettingsPreferenceConst.PREFS_NOISE_CONTROL_WITH_ONE_EARBUD;
                str6 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_MODE_DURING_CALL;
                c = 65535;
                break;
            case 1589625153:
                if (str.equals(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_EQUALIZER_DOLBY)) {
                    str2 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_EQUALIZER;
                    str3 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_LEFT;
                    str4 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_VOICE_FOCUS;
                    str5 = DeviceSettingsPreferenceConst.PREFS_NOISE_CONTROL_WITH_ONE_EARBUD;
                    str6 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_MODE_DURING_CALL;
                    c = 21;
                    break;
                }
                str2 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_EQUALIZER;
                str3 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_LEFT;
                str4 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_VOICE_FOCUS;
                str5 = DeviceSettingsPreferenceConst.PREFS_NOISE_CONTROL_WITH_ONE_EARBUD;
                str6 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_MODE_DURING_CALL;
                c = 65535;
                break;
            case 2039452642:
                if (str.equals(DeviceSettingsPreferenceConst.PREF_GALAXY_PRO_DOUBLE_TAP_EDGE)) {
                    str2 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_EQUALIZER;
                    str3 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_LEFT;
                    str4 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_VOICE_FOCUS;
                    str5 = DeviceSettingsPreferenceConst.PREFS_NOISE_CONTROL_WITH_ONE_EARBUD;
                    str6 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_MODE_DURING_CALL;
                    c = 0;
                    break;
                }
                str2 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_EQUALIZER;
                str3 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_LEFT;
                str4 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_VOICE_FOCUS;
                str5 = DeviceSettingsPreferenceConst.PREFS_NOISE_CONTROL_WITH_ONE_EARBUD;
                str6 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_MODE_DURING_CALL;
                c = 65535;
                break;
            case 2114605516:
                if (str.equals(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_PRO_VOICE_DETECT)) {
                    str2 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_EQUALIZER;
                    str3 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_LEFT;
                    str4 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_VOICE_FOCUS;
                    str5 = DeviceSettingsPreferenceConst.PREFS_NOISE_CONTROL_WITH_ONE_EARBUD;
                    str6 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_MODE_DURING_CALL;
                    c = 1;
                    break;
                }
                str2 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_EQUALIZER;
                str3 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_LEFT;
                str4 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_VOICE_FOCUS;
                str5 = DeviceSettingsPreferenceConst.PREFS_NOISE_CONTROL_WITH_ONE_EARBUD;
                str6 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_MODE_DURING_CALL;
                c = 65535;
                break;
            default:
                str2 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_EQUALIZER;
                str3 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_LEFT;
                str4 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_VOICE_FOCUS;
                str5 = DeviceSettingsPreferenceConst.PREFS_NOISE_CONTROL_WITH_ONE_EARBUD;
                str6 = DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_MODE_DURING_CALL;
                c = 65535;
                break;
        }
        String str8 = str6;
        switch (c) {
            case 0:
                return encodeMessage((byte) -107, deviceSpecificSharedPrefs.getBoolean(DeviceSettingsPreferenceConst.PREF_GALAXY_PRO_DOUBLE_TAP_EDGE, false) ? (byte) 1 : (byte) 0);
            case 1:
                return encodeMessage((byte) 122, deviceSpecificSharedPrefs.getBoolean(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_PRO_VOICE_DETECT, false) ? (byte) 1 : (byte) 0);
            case 2:
                return encodeMessage((byte) 123, (byte) Integer.parseInt(deviceSpecificSharedPrefs.getString(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_PRO_VOICE_DETECT_DURATION, MiBandConst.MI_1)));
            case 3:
                return encodeMessage(set_ambient_mode_during_calls, deviceSpecificSharedPrefs.getBoolean(str8, false) ? (byte) 1 : (byte) 0);
            case 4:
                return encodeMessage((byte) 111, deviceSpecificSharedPrefs.getBoolean(str5, false) ? (byte) 1 : (byte) 0);
            case 5:
                return encodeMessage(in_ear_detection, deviceSpecificSharedPrefs.getBoolean(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_PRO_IN_EAR_DETECTION, false) ? (byte) 1 : (byte) 0);
            case 6:
                return encodeMessage((byte) -113, (byte) deviceSpecificSharedPrefs.getInt(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_PRO_BALANCE, 16));
            case 7:
                return encodeMessage((byte) 120, (byte) Integer.parseInt(deviceSpecificSharedPrefs.getString(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_PRO_NOISE_CONTROL, "0")));
            case '\b':
                return encodeMessage((byte) 120, (byte) Integer.parseInt(deviceSpecificSharedPrefs.getString(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_2_NOISE_CONTROL, "0")));
            case '\t':
                return encodeMessage(set_noise_reduction_level, (byte) Integer.parseInt(deviceSpecificSharedPrefs.getString(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_PRO_ANC_LEVEL, "0")));
            case '\n':
            case 11:
            case '\f':
            case '\r':
                return encodeMessage(set_customize_ambient_sound, new byte[]{deviceSpecificSharedPrefs.getBoolean(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_SOUND, true), (byte) deviceSpecificSharedPrefs.getInt(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_PRO_AMBIENT_VOLUME_LEFT, 1), (byte) deviceSpecificSharedPrefs.getInt(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_PRO_AMBIENT_VOLUME_RIGHT, 1), (byte) deviceSpecificSharedPrefs.getInt(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_PRO_AMBIENT_SOUND_TONE, 1)});
            case 14:
                return encodeMessage(Byte.MIN_VALUE, deviceSpecificSharedPrefs.getBoolean(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_MODE, false) ? (byte) 1 : (byte) 0);
            case 15:
                return encodeMessage(set_seamless_connection, (byte) (!deviceSpecificSharedPrefs.getBoolean(DeviceSettingsPreferenceConst.PREFS_GALAXY_BUDS_SEAMLESS_CONNECTION, false) ? 1 : 0));
            case 16:
                return encodeMessage(MakibesHR3Constants.CMD_85, deviceSpecificSharedPrefs.getBoolean(str4, false) ? (byte) 1 : (byte) 0);
            case 17:
                return encodeMessage((byte) -124, (byte) deviceSpecificSharedPrefs.getInt(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_VOLUME, 0));
            case 18:
                return encodeMessage((byte) -112, deviceSpecificSharedPrefs.getBoolean(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_LOCK_TOUCH, false) ? (byte) 1 : (byte) 0);
            case 19:
                if (this.StartOfMessage == -3) {
                    return encodeMessage(MakibesHR3Constants.CMD_85, deviceSpecificSharedPrefs.getBoolean(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_GAME_MODE, false) ? (byte) 1 : (byte) 0);
                }
                return encodeMessage(set_game_mode, (byte) (deviceSpecificSharedPrefs.getBoolean(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_GAME_MODE, false) ? 2 : 0));
            case 20:
            case 21:
            case 22:
                byte b = deviceSpecificSharedPrefs.getBoolean(str2, false) ? (byte) 1 : (byte) 0;
                boolean z = deviceSpecificSharedPrefs.getBoolean(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_EQUALIZER_DOLBY, false);
                int i = 0;
                if (!z) {
                    i = 5;
                }
                String string = deviceSpecificSharedPrefs.getString(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_EQUALIZER_MODE, "0");
                return this.StartOfMessage == -3 ? encodeMessage(set_equalizer, (byte) Integer.parseInt(string)) : encodeMessage(set_equalizer, b, (byte) (Integer.parseInt(string) + i));
            case 23:
            case 24:
                return encodeMessage((byte) -110, (byte) Integer.parseInt(deviceSpecificSharedPrefs.getString(str3, MiBandConst.MI_1)), (byte) Integer.parseInt(deviceSpecificSharedPrefs.getString(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_RIGHT, MiBandConst.MI_1)));
            case 25:
            case 26:
                String string2 = deviceSpecificSharedPrefs.getString(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_RIGHT_SWITCH, MiBandConst.MI_1);
                String string3 = deviceSpecificSharedPrefs.getString(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_LEFT_SWITCH, MiBandConst.MI_1);
                byte[] encode_touch_switch = encode_touch_switch(string2);
                byte[] encode_touch_switch2 = encode_touch_switch(string3);
                ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                try {
                    byteArrayOutputStream.write(encode_touch_switch2);
                    byteArrayOutputStream.write(encode_touch_switch);
                } catch (IOException e) {
                    LOG.warn("Assembling message failed: " + e.getMessage());
                }
                return encodeMessage((byte) 121, byteArrayOutputStream.toByteArray());
            case 27:
                return encodeMessage(set_automatic_noise_cancelling, deviceSpecificSharedPrefs.getBoolean(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_LIVE_ANC, false) ? (byte) 1 : (byte) 0);
            case 28:
                return encodeMessage(set_pressure_relief, deviceSpecificSharedPrefs.getBoolean(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_PRESSURE_RELIEF, false) ? (byte) 1 : (byte) 0);
            default:
                LOG.debug("CONFIG: " + str);
                return super.encodeSendConfiguration(str);
        }
    }

    private List<GBDeviceEvent> handleBatteryInfo(byte[] payload) {
        List<GBDeviceEvent> deviceEvents = new ArrayList<>();
        LOG.debug("Battery payload: " + C2505GB.hexdump(payload));
        LOG.debug("pl: " + payload.length);
        LOG.debug("p0: " + ((int) payload[0]));
        LOG.debug("p1: " + ((int) payload[1]));
        LOG.debug("p2: " + ((int) payload[5]));
        int batteryLevel1 = payload[0];
        int batteryLevel2 = payload[1];
        int batteryLevel3 = payload[5];
        GBDeviceEventBatteryInfo evBattery1 = new GBDeviceEventBatteryInfo();
        evBattery1.batteryIndex = 0;
        evBattery1.level = -1;
        evBattery1.level = batteryLevel1 > 0 ? batteryLevel1 : -1;
        evBattery1.state = batteryLevel1 > 0 ? BatteryState.BATTERY_NORMAL : BatteryState.UNKNOWN;
        deviceEvents.add(evBattery1);
        GBDeviceEventBatteryInfo evBattery2 = new GBDeviceEventBatteryInfo();
        evBattery2.batteryIndex = 1;
        evBattery2.level = -1;
        evBattery2.level = batteryLevel2 > 0 ? batteryLevel2 : -1;
        evBattery2.state = batteryLevel2 > 0 ? BatteryState.BATTERY_NORMAL : BatteryState.UNKNOWN;
        deviceEvents.add(evBattery2);
        if (this.StartOfMessage == -3) {
            GBDeviceEventBatteryInfo evBattery3 = new GBDeviceEventBatteryInfo();
            evBattery1.batteryIndex = 1;
            evBattery2.batteryIndex = 2;
            evBattery3.batteryIndex = 0;
            evBattery3.level = -1;
            evBattery3.level = batteryLevel3 > 0 ? batteryLevel3 : -1;
            evBattery3.state = batteryLevel3 > 0 ? BatteryState.BATTERY_NORMAL : BatteryState.UNKNOWN;
            deviceEvents.add(evBattery3);
        }
        return deviceEvents;
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    private byte[] encode_touch_switch(String input) {
        char c;
        switch (input.hashCode()) {
            case 49:
                if (input.equals(MiBandConst.MI_1)) {
                    c = 0;
                    break;
                }
                c = 65535;
                break;
            case 50:
                if (input.equals("2")) {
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
                return new byte[]{1, 0, 1};
            case 1:
                return new byte[]{0, 1, 1};
            default:
                return new byte[]{1, 1, 0};
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public GalaxyBudsProtocol(GBDevice device) {
        super(device);
        this.UUID_GALAXY_BUDS_DEVICE_CTRL = UUID.fromString("00001102-0000-1000-8000-00805f9b34fd");
        this.UUID_GALAXY_BUDS_LIVE_DEVICE_CTRL = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");
        this.StartOfMessage = (byte) -2;
        this.EndOfMessage = (byte) -18;
        this.isFirstExchange = true;
        DeviceType type = device.getType();
        if (type.equals(DeviceType.GALAXY_BUDS_LIVE) || type.equals(DeviceType.GALAXY_BUDS_PRO) || type.equals(DeviceType.GALAXY_BUDS2) || type.equals(DeviceType.GALAXY_BUDS2_PRO)) {
            this.StartOfMessage = (byte) -3;
            this.EndOfMessage = (byte) -35;
        }
    }
}
