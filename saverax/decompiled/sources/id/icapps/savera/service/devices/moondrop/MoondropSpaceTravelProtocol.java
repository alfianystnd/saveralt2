package id.icapps.savera.service.devices.moondrop;

import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.deviceevents.GBDeviceEvent;
import id.icapps.savera.deviceevents.GBDeviceEventUpdatePreferences;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.service.serial.GBDeviceProtocol;
import id.icapps.savera.util.Prefs;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.apache.commons.lang3.CharUtils;

/* loaded from: classes13.dex */
public class MoondropSpaceTravelProtocol extends GBDeviceProtocol {
    private static final byte EQUALIZER_PRESET_FEATURE = 5;
    private static final byte EQUALIZER_PRESET_PDU_GET = 2;
    private static final byte EQUALIZER_PRESET_PDU_SET = 3;
    private static final int EQUALIZER_PRESET_PKT_LEN = 1;
    private static final byte TOUCH_ACTIONS_FEATURE = 1;
    private static final byte TOUCH_ACTIONS_PDU_GET = 2;
    private static final byte TOUCH_ACTIONS_PDU_SET = 3;
    private static final int TOUCH_ACTIONS_PKT_LEN = 12;

    /* JADX INFO: Access modifiers changed from: protected */
    public MoondropSpaceTravelProtocol(GBDevice device) {
        super(device);
    }

    @Override // id.icapps.savera.service.serial.GBDeviceProtocol
    public GBDeviceEvent[] decodeResponse(byte[] data) {
        GaiaPacket packet;
        List<GBDeviceEvent> events = new ArrayList<>();
        ByteBuffer buf = ByteBuffer.wrap(data);
        while (buf.hasRemaining() && (packet = GaiaPacket.decode(buf)) != null) {
            if (packet.getPduType() == 2) {
                short featureId = packet.getFeatureId();
                short pduId = packet.getPduId();
                byte[] payload = packet.getPayload();
                if (featureId == 5 && pduId == 2) {
                    events.add(handlePacketEqualizerPreset(payload));
                } else if (featureId == 1 && pduId == 2) {
                    events.add(handlePacketTouchActions(payload));
                }
            }
        }
        return (GBDeviceEvent[]) events.toArray(new GBDeviceEvent[0]);
    }

    private GBDeviceEvent handlePacketEqualizerPreset(byte[] payload) {
        if (payload.length != 1) {
            return null;
        }
        byte preset = payload[0];
        return new GBDeviceEventUpdatePreferences(DeviceSettingsPreferenceConst.PREF_MOONDROP_EQUALIZER_PRESET, String.valueOf((int) preset));
    }

    private GBDeviceEvent handlePacketTouchActions(byte[] payload) {
        if (payload.length != 12) {
            return null;
        }
        Map<String, Object> prefs = new HashMap<>();
        prefs.putAll(decodeTouchAction(DeviceSettingsPreferenceConst.PREF_MOONDROP_TOUCH_PLAY_PAUSE_EARBUD, DeviceSettingsPreferenceConst.PREF_MOONDROP_TOUCH_PLAY_PAUSE_TRIGGER, payload[1]));
        prefs.putAll(decodeTouchAction(DeviceSettingsPreferenceConst.PREF_MOONDROP_TOUCH_MEDIA_PREV_EARBUD, DeviceSettingsPreferenceConst.PREF_MOONDROP_TOUCH_MEDIA_PREV_TRIGGER, payload[2]));
        prefs.putAll(decodeTouchAction(DeviceSettingsPreferenceConst.PREF_MOONDROP_TOUCH_MEDIA_NEXT_EARBUD, DeviceSettingsPreferenceConst.PREF_MOONDROP_TOUCH_MEDIA_NEXT_TRIGGER, payload[3]));
        prefs.putAll(decodeTouchAction(DeviceSettingsPreferenceConst.PREF_MOONDROP_TOUCH_CALL_PICK_HANG_EARBUD, DeviceSettingsPreferenceConst.PREF_MOONDROP_TOUCH_CALL_PICK_HANG_TRIGGER, payload[6]));
        prefs.putAll(decodeTouchAction(DeviceSettingsPreferenceConst.PREF_MOONDROP_TOUCH_CALL_START_EARBUD, DeviceSettingsPreferenceConst.PREF_MOONDROP_TOUCH_CALL_START_TRIGGER, payload[7]));
        prefs.putAll(decodeTouchAction(DeviceSettingsPreferenceConst.PREF_MOONDROP_TOUCH_ASSISTANT_EARBUD, DeviceSettingsPreferenceConst.PREF_MOONDROP_TOUCH_ASSISTANT_TRIGGER, payload[8]));
        prefs.putAll(decodeTouchAction(DeviceSettingsPreferenceConst.PREF_MOONDROP_TOUCH_ANC_MODE_EARBUD, DeviceSettingsPreferenceConst.PREF_MOONDROP_TOUCH_ANC_MODE_TRIGGER, payload[10]));
        return new GBDeviceEventUpdatePreferences(prefs);
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    @Override // id.icapps.savera.service.serial.GBDeviceProtocol
    public byte[] encodeSendConfiguration(String config) {
        char c;
        switch (config.hashCode()) {
            case -1921264935:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_MOONDROP_TOUCH_MEDIA_PREV_EARBUD)) {
                    c = 3;
                    break;
                }
                c = 65535;
                break;
            case -1839942917:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_MOONDROP_TOUCH_CALL_PICK_HANG_TRIGGER)) {
                    c = '\b';
                    break;
                }
                c = 65535;
                break;
            case -1412614545:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_MOONDROP_TOUCH_ASSISTANT_EARBUD)) {
                    c = 11;
                    break;
                }
                c = 65535;
                break;
            case -1309947206:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_MOONDROP_TOUCH_MEDIA_NEXT_TRIGGER)) {
                    c = 6;
                    break;
                }
                c = 65535;
                break;
            case -1257015177:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_MOONDROP_TOUCH_PLAY_PAUSE_TRIGGER)) {
                    c = 2;
                    break;
                }
                c = 65535;
                break;
            case -1178158916:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_MOONDROP_TOUCH_PLAY_PAUSE_EARBUD)) {
                    c = 1;
                    break;
                }
                c = 65535;
                break;
            case -1144439909:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_MOONDROP_TOUCH_ANC_MODE_EARBUD)) {
                    c = CharUtils.f879CR;
                    break;
                }
                c = 65535;
                break;
            case -619575155:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_MOONDROP_TOUCH_CALL_START_TRIGGER)) {
                    c = '\n';
                    break;
                }
                c = 65535;
                break;
            case -504226376:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_MOONDROP_TOUCH_CALL_PICK_HANG_EARBUD)) {
                    c = 7;
                    break;
                }
                c = 65535;
                break;
            case -464859674:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_MOONDROP_TOUCH_CALL_START_EARBUD)) {
                    c = '\t';
                    break;
                }
                c = 65535;
                break;
            case -211725960:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_MOONDROP_TOUCH_ANC_MODE_TRIGGER)) {
                    c = 14;
                    break;
                }
                c = 65535;
                break;
            case 64794916:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_MOONDROP_TOUCH_ASSISTANT_TRIGGER)) {
                    c = '\f';
                    break;
                }
                c = 65535;
                break;
            case 331310271:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_MOONDROP_EQUALIZER_PRESET)) {
                    c = 0;
                    break;
                }
                c = 65535;
                break;
            case 759796249:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_MOONDROP_TOUCH_MEDIA_NEXT_EARBUD)) {
                    c = 5;
                    break;
                }
                c = 65535;
                break;
            case 1476502010:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_MOONDROP_TOUCH_MEDIA_PREV_TRIGGER)) {
                    c = 4;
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
                return encodeSetEqualizerPreset();
            case 1:
            case 2:
            case 3:
            case 4:
            case 5:
            case 6:
            case 7:
            case '\b':
            case '\t':
            case '\n':
            case 11:
            case '\f':
            case '\r':
            case 14:
                return encodeSetTouchActions();
            default:
                return super.encodeSendConfiguration(config);
        }
    }

    public byte[] encodeGetEqualizerPreset() {
        return new GaiaPacket((byte) 5, (byte) 2).encode();
    }

    public byte[] encodeGetTouchActions() {
        return new GaiaPacket((byte) 1, (byte) 2).encode();
    }

    private byte[] encodeSetEqualizerPreset() {
        Prefs prefs = getDevicePrefs();
        byte preset = Byte.parseByte(prefs.getString(DeviceSettingsPreferenceConst.PREF_MOONDROP_EQUALIZER_PRESET, "0"));
        byte[] payload = {preset};
        return new GaiaPacket((byte) 5, (byte) 3, payload).encode();
    }

    private byte[] encodeSetTouchActions() {
        Prefs prefs = getDevicePrefs();
        byte actionPlayPause = encodeTouchAction(prefs, DeviceSettingsPreferenceConst.PREF_MOONDROP_TOUCH_PLAY_PAUSE_EARBUD, DeviceSettingsPreferenceConst.PREF_MOONDROP_TOUCH_PLAY_PAUSE_TRIGGER);
        byte actionMediaPrev = encodeTouchAction(prefs, DeviceSettingsPreferenceConst.PREF_MOONDROP_TOUCH_MEDIA_PREV_EARBUD, DeviceSettingsPreferenceConst.PREF_MOONDROP_TOUCH_MEDIA_PREV_TRIGGER);
        byte actionMediaNext = encodeTouchAction(prefs, DeviceSettingsPreferenceConst.PREF_MOONDROP_TOUCH_MEDIA_NEXT_EARBUD, DeviceSettingsPreferenceConst.PREF_MOONDROP_TOUCH_MEDIA_NEXT_TRIGGER);
        byte actionCallPickHang = encodeTouchAction(prefs, DeviceSettingsPreferenceConst.PREF_MOONDROP_TOUCH_CALL_PICK_HANG_EARBUD, DeviceSettingsPreferenceConst.PREF_MOONDROP_TOUCH_CALL_PICK_HANG_TRIGGER);
        byte actionCallStart = encodeTouchAction(prefs, DeviceSettingsPreferenceConst.PREF_MOONDROP_TOUCH_CALL_START_EARBUD, DeviceSettingsPreferenceConst.PREF_MOONDROP_TOUCH_CALL_START_TRIGGER);
        byte actionAssistant = encodeTouchAction(prefs, DeviceSettingsPreferenceConst.PREF_MOONDROP_TOUCH_ASSISTANT_EARBUD, DeviceSettingsPreferenceConst.PREF_MOONDROP_TOUCH_ASSISTANT_TRIGGER);
        byte actionAncMode = encodeTouchAction(prefs, DeviceSettingsPreferenceConst.PREF_MOONDROP_TOUCH_ANC_MODE_EARBUD, DeviceSettingsPreferenceConst.PREF_MOONDROP_TOUCH_ANC_MODE_TRIGGER);
        byte[] payload = {1, actionPlayPause, actionMediaPrev, actionMediaNext, 48, 48, actionCallPickHang, actionCallStart, actionAssistant, actionAssistant, actionAncMode, actionAncMode};
        return new GaiaPacket((byte) 1, (byte) 3, payload).encode();
    }

    private byte encodeTouchAction(Prefs prefs, String prefEarbud, String prefTrigger) {
        int earbud = Integer.valueOf(prefs.getString(prefEarbud, "3")).intValue();
        int trigger = Integer.valueOf(prefs.getString(prefTrigger, "0")).intValue();
        return (byte) ((earbud << 4) | trigger);
    }

    private Map<String, Object> decodeTouchAction(final String prefEarbud, final String prefTrigger, byte action) {
        final int earbud = (action & 240) >> 4;
        final int trigger = action & 15;
        return new HashMap<String, Object>() { // from class: id.icapps.savera.service.devices.moondrop.MoondropSpaceTravelProtocol.1
            {
                put(prefEarbud, String.valueOf(earbud));
                put(prefTrigger, String.valueOf(trigger));
            }
        };
    }
}
