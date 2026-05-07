package id.icapps.savera.service.devices.sony.headphones;

import android.content.SharedPreferences;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.deviceevents.GBDeviceEvent;
import id.icapps.savera.deviceevents.GBDeviceEventSendBytes;
import id.icapps.savera.deviceevents.GBDeviceEventUpdateDeviceState;
import id.icapps.savera.devices.sony.headphones.prefs.AdaptiveVolumeControl;
import id.icapps.savera.devices.sony.headphones.prefs.AmbientSoundControl;
import id.icapps.savera.devices.sony.headphones.prefs.AmbientSoundControlButtonMode;
import id.icapps.savera.devices.sony.headphones.prefs.AudioUpsampling;
import id.icapps.savera.devices.sony.headphones.prefs.AutomaticPowerOff;
import id.icapps.savera.devices.sony.headphones.prefs.ButtonModes;
import id.icapps.savera.devices.sony.headphones.prefs.EqualizerCustomBands;
import id.icapps.savera.devices.sony.headphones.prefs.EqualizerPreset;
import id.icapps.savera.devices.sony.headphones.prefs.PauseWhenTakenOff;
import id.icapps.savera.devices.sony.headphones.prefs.QuickAccess;
import id.icapps.savera.devices.sony.headphones.prefs.SoundPosition;
import id.icapps.savera.devices.sony.headphones.prefs.SpeakToChatConfig;
import id.icapps.savera.devices.sony.headphones.prefs.SpeakToChatEnabled;
import id.icapps.savera.devices.sony.headphones.prefs.SurroundMode;
import id.icapps.savera.devices.sony.headphones.prefs.TouchSensor;
import id.icapps.savera.devices.sony.headphones.prefs.VoiceNotifications;
import id.icapps.savera.devices.sony.headphones.prefs.WideAreaTap;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.service.devices.sony.headphones.protocol.Message;
import id.icapps.savera.service.devices.sony.headphones.protocol.MessageType;
import id.icapps.savera.service.devices.sony.headphones.protocol.Request;
import id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl;
import id.icapps.savera.service.serial.GBDeviceProtocol;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import org.apache.commons.lang3.CharUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes15.dex */
public class SonyHeadphonesProtocol extends GBDeviceProtocol {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) SonyHeadphonesProtocol.class);
    private int pendingAcks;
    private AbstractSonyProtocolImpl protocolImpl;
    private final Queue<Request> requestQueue;
    private byte sequenceNumber;

    public SonyHeadphonesProtocol(GBDevice device) {
        super(device);
        this.sequenceNumber = (byte) 0;
        this.requestQueue = new LinkedList();
        this.pendingAcks = 0;
        this.protocolImpl = null;
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Code restructure failed: missing block: B:31:0x00d6, code lost:
    
        if (r9.equals("v2") != false) goto L44;
     */
    @Override // id.icapps.savera.service.serial.GBDeviceProtocol
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public id.icapps.savera.deviceevents.GBDeviceEvent[] decodeResponse(byte[] r13) {
        /*
            Method dump skipped, instructions count: 392
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: id.icapps.savera.service.devices.sony.headphones.SonyHeadphonesProtocol.decodeResponse(byte[]):id.icapps.savera.deviceevents.GBDeviceEvent[]");
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    @Override // id.icapps.savera.service.serial.GBDeviceProtocol
    public byte[] encodeSendConfiguration(String config) {
        char c;
        Request configRequest;
        if (this.protocolImpl == null) {
            LOG.error("No protocol implementation, ignoring config {}", config);
            return super.encodeSendConfiguration(config);
        }
        SharedPreferences prefs = GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress());
        switch (config.hashCode()) {
            case -2128498253:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_SONY_SPEAK_TO_CHAT)) {
                    c = 26;
                    break;
                }
                c = 65535;
                break;
            case -2068201883:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_SONY_SPEAK_TO_CHAT_FOCUS_ON_VOICE)) {
                    c = 28;
                    break;
                }
                c = 65535;
                break;
            case -1807931307:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_SONY_SOUND_POSITION)) {
                    c = 6;
                    break;
                }
                c = 65535;
                break;
            case -1718306409:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_SONY_PAUSE_WHEN_TAKEN_OFF)) {
                    c = 23;
                    break;
                }
                c = 65535;
                break;
            case -1690314934:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_SONY_AMBIENT_SOUND_CONTROL)) {
                    c = 0;
                    break;
                }
                c = 65535;
                break;
            case -1462572054:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_SONY_EQUALIZER_BAND_16000)) {
                    c = CharUtils.f879CR;
                    break;
                }
                c = 65535;
                break;
            case -1142051903:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_SONY_WIDE_AREA_TAP)) {
                    c = 31;
                    break;
                }
                c = 65535;
                break;
            case -905468751:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_SONY_AMBIENT_SOUND_LEVEL)) {
                    c = 2;
                    break;
                }
                c = 65535;
                break;
            case -878469504:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_SONY_EQUALIZER_BAND_1000)) {
                    c = '\n';
                    break;
                }
                c = 65535;
                break;
            case -878434908:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_SONY_EQUALIZER_BAND_2500)) {
                    c = 11;
                    break;
                }
                c = 65535;
                break;
            case -878317666:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_SONY_EQUALIZER_BAND_6300)) {
                    c = '\f';
                    break;
                }
                c = 65535;
                break;
            case -810883302:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_VOLUME)) {
                    c = 16;
                    break;
                }
                c = 65535;
                break;
            case -718124201:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_SONY_NOTIFICATION_VOICE_GUIDE)) {
                    c = 24;
                    break;
                }
                c = 65535;
                break;
            case -582524173:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_SONY_EQUALIZER_BAND_400)) {
                    c = '\t';
                    break;
                }
                c = 65535;
                break;
            case -504634313:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_SONY_NOISE_OPTIMIZER_START)) {
                    c = 4;
                    break;
                }
                c = 65535;
                break;
            case -268412376:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_SONY_EQUALIZER_BASS)) {
                    c = 14;
                    break;
                }
                c = 65535;
                break;
            case -268071700:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_SONY_EQUALIZER_MODE)) {
                    c = '\b';
                    break;
                }
                c = 65535;
                break;
            case -221898846:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_SONY_QUICK_ACCESS_DOUBLE_TAP)) {
                    c = 21;
                    break;
                }
                c = 65535;
                break;
            case -97281617:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_SONY_QUICK_ACCESS_TRIPLE_TAP)) {
                    c = 22;
                    break;
                }
                c = 65535;
                break;
            case -52528079:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_SONY_BUTTON_MODE_RIGHT)) {
                    c = 20;
                    break;
                }
                c = 65535;
                break;
            case 38110213:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_SONY_ADAPTIVE_VOLUME_CONTROL)) {
                    c = 30;
                    break;
                }
                c = 65535;
                break;
            case 184107733:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_SONY_SPEAK_TO_CHAT_TIMEOUT)) {
                    c = 29;
                    break;
                }
                c = 65535;
                break;
            case 197198471:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_SONY_AUDIO_UPSAMPLING)) {
                    c = 15;
                    break;
                }
                c = 65535;
                break;
            case 469223833:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_SONY_CONNECT_TWO_DEVICES)) {
                    c = 25;
                    break;
                }
                c = 65535;
                break;
            case 589304091:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_SONY_AMBIENT_SOUND_CONTROL_BUTTON_MODE)) {
                    c = 3;
                    break;
                }
                c = 65535;
                break;
            case 827210259:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_SONY_SPEAK_TO_CHAT_SENSITIVITY)) {
                    c = 27;
                    break;
                }
                c = 65535;
                break;
            case 967954258:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_SONY_BUTTON_MODE_LEFT)) {
                    c = 19;
                    break;
                }
                c = 65535;
                break;
            case 1060964677:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_SONY_NOISE_OPTIMIZER_CANCEL)) {
                    c = 5;
                    break;
                }
                c = 65535;
                break;
            case 1331843510:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_SONY_TOUCH_SENSOR)) {
                    c = 17;
                    break;
                }
                c = 65535;
                break;
            case 1583156872:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_SONY_SURROUND_MODE)) {
                    c = 7;
                    break;
                }
                c = 65535;
                break;
            case 1858733477:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_SONY_AUTOMATIC_POWER_OFF)) {
                    c = 18;
                    break;
                }
                c = 65535;
                break;
            case 2026066575:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_SONY_FOCUS_VOICE)) {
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
            case 1:
            case 2:
                configRequest = this.protocolImpl.setAmbientSoundControl(AmbientSoundControl.fromPreferences(prefs));
                break;
            case 3:
                configRequest = this.protocolImpl.setAmbientSoundControlButtonMode(AmbientSoundControlButtonMode.fromPreferences(prefs));
                break;
            case 4:
                configRequest = this.protocolImpl.startNoiseCancellingOptimizer(true);
                break;
            case 5:
                configRequest = this.protocolImpl.startNoiseCancellingOptimizer(false);
                break;
            case 6:
                configRequest = this.protocolImpl.setSoundPosition(SoundPosition.fromPreferences(prefs));
                break;
            case 7:
                configRequest = this.protocolImpl.setSurroundMode(SurroundMode.fromPreferences(prefs));
                break;
            case '\b':
                configRequest = this.protocolImpl.setEqualizerPreset(EqualizerPreset.fromPreferences(prefs));
                break;
            case '\t':
            case '\n':
            case 11:
            case '\f':
            case '\r':
            case 14:
                configRequest = this.protocolImpl.setEqualizerCustomBands(EqualizerCustomBands.fromPreferences(prefs));
                break;
            case 15:
                configRequest = this.protocolImpl.setAudioUpsampling(AudioUpsampling.fromPreferences(prefs));
                break;
            case 16:
                configRequest = this.protocolImpl.setVolume(prefs.getInt(config, 15));
                break;
            case 17:
                configRequest = this.protocolImpl.setTouchSensor(TouchSensor.fromPreferences(prefs));
                break;
            case 18:
                configRequest = this.protocolImpl.setAutomaticPowerOff(AutomaticPowerOff.fromPreferences(prefs));
                break;
            case 19:
            case 20:
                configRequest = this.protocolImpl.setButtonModes(ButtonModes.fromPreferences(prefs));
                break;
            case 21:
            case 22:
                configRequest = this.protocolImpl.setQuickAccess(QuickAccess.fromPreferences(prefs));
                break;
            case 23:
                configRequest = this.protocolImpl.setPauseWhenTakenOff(PauseWhenTakenOff.fromPreferences(prefs));
                break;
            case 24:
                configRequest = this.protocolImpl.setVoiceNotifications(VoiceNotifications.fromPreferences(prefs));
                break;
            case 25:
                LOG.warn("Connection to two devices not implemented ('{}')", config);
                return super.encodeSendConfiguration(config);
            case 26:
                configRequest = this.protocolImpl.setSpeakToChatEnabled(SpeakToChatEnabled.fromPreferences(prefs));
                break;
            case 27:
            case 28:
            case 29:
                configRequest = this.protocolImpl.setSpeakToChatConfig(SpeakToChatConfig.fromPreferences(prefs));
                break;
            case 30:
                configRequest = this.protocolImpl.setAdaptiveVolumeControl(AdaptiveVolumeControl.fromPreferences(prefs));
                break;
            case 31:
                configRequest = this.protocolImpl.setWideAreaTap(WideAreaTap.fromPreferences(prefs));
                break;
            default:
                LOG.warn("Unknown config '{}'", config);
                return super.encodeSendConfiguration(config);
        }
        if (configRequest == null) {
            LOG.warn("Failed to encode config request for {}", config);
            return super.encodeSendConfiguration(config);
        }
        this.pendingAcks++;
        return configRequest.encode(this.sequenceNumber);
    }

    @Override // id.icapps.savera.service.serial.GBDeviceProtocol
    public byte[] encodeTestNewFunction() {
        return null;
    }

    @Override // id.icapps.savera.service.serial.GBDeviceProtocol
    public byte[] encodePowerOff() {
        if (this.protocolImpl != null) {
            return this.protocolImpl.powerOff().encode(this.sequenceNumber);
        }
        return super.encodePowerOff();
    }

    public byte[] encodeAck(byte sequenceNumber) {
        return new Message(MessageType.ACK, (byte) (1 - sequenceNumber), new byte[0]).encode();
    }

    public byte[] encodeInit() {
        this.pendingAcks++;
        return new Message(MessageType.COMMAND_1, this.sequenceNumber, new byte[]{0, 0}).encode();
    }

    public void enqueueRequests(List<Request> requests) {
        LOG.debug("Enqueueing {} requests", Integer.valueOf(requests.size()));
        this.requestQueue.addAll(requests);
    }

    public int getPendingAcks() {
        return this.pendingAcks;
    }

    public void decreasePendingAcks() {
        this.pendingAcks--;
    }

    public byte[] getFromQueue() {
        return this.requestQueue.remove().encode(this.sequenceNumber);
    }

    public boolean hasProtocolImplementation() {
        return this.protocolImpl != null;
    }

    private GBDeviceEvent handleAck() {
        this.pendingAcks--;
        if (!this.requestQueue.isEmpty()) {
            LOG.debug("Outstanding requests in queue: {}", Integer.valueOf(this.requestQueue.size()));
            Request request = this.requestQueue.remove();
            return new GBDeviceEventSendBytes(request.encode(this.sequenceNumber));
        }
        if (GBDevice.State.INITIALIZING.equals(getDevice().getState())) {
            return new GBDeviceEventUpdateDeviceState(GBDevice.State.INITIALIZED);
        }
        return null;
    }
}
