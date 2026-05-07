package id.icapps.savera.service.devices.sony.headphones.protocol.impl.p009v2;

import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.deviceevents.GBDeviceEvent;
import id.icapps.savera.deviceevents.GBDeviceEventUpdateDeviceInfo;
import id.icapps.savera.deviceevents.GBDeviceEventUpdatePreferences;
import id.icapps.savera.devices.sony.headphones.SonyHeadphonesCapabilities;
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
import id.icapps.savera.service.devices.sony.headphones.protocol.MessageType;
import id.icapps.savera.service.devices.sony.headphones.protocol.Request;
import id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.PayloadTypeV1;
import id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.SonyProtocolImplV1;
import id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.params.AudioCodec;
import id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.params.BatteryType;
import id.icapps.savera.util.C2505GB;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes17.dex */
public class SonyProtocolImplV2 extends SonyProtocolImplV1 {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) SonyProtocolImplV2.class);

    public SonyProtocolImplV2(GBDevice device) {
        super(device);
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.SonyProtocolImplV1, id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request getAmbientSoundControl() {
        return new Request(PayloadTypeV1.AMBIENT_SOUND_CONTROL_GET.getMessageType(), new byte[]{PayloadTypeV1.AMBIENT_SOUND_CONTROL_GET.getCode(), (byte) ((supportsWindNoiseCancelling() || getCoordinator().supports(SonyHeadphonesCapabilities.AmbientSoundControl2)) ? 23 : 21)});
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.SonyProtocolImplV1, id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request setAmbientSoundControl(AmbientSoundControl ambientSoundControl) {
        ByteBuffer allocate = ByteBuffer.allocate(supportsWindNoiseCancelling() ? 8 : 7);
        allocate.put(PayloadTypeV1.AMBIENT_SOUND_CONTROL_SET.getCode());
        allocate.put((byte) ((supportsWindNoiseCancelling() || getCoordinator().supports(SonyHeadphonesCapabilities.AmbientSoundControl2)) ? 23 : 21));
        allocate.put((byte) 1);
        if (AmbientSoundControl.Mode.OFF.equals(ambientSoundControl.getMode())) {
            allocate.put((byte) 0);
        } else {
            allocate.put((byte) 1);
        }
        if (AmbientSoundControl.Mode.AMBIENT_SOUND.equals(ambientSoundControl.getMode())) {
            allocate.put((byte) 1);
        } else {
            allocate.put((byte) 0);
        }
        if (supportsWindNoiseCancelling()) {
            if (AmbientSoundControl.Mode.WIND_NOISE_REDUCTION.equals(ambientSoundControl.getMode())) {
                allocate.put((byte) 3);
            } else {
                allocate.put((byte) 2);
            }
        }
        allocate.put(ambientSoundControl.isFocusOnVoice() ? (byte) 1 : (byte) 0);
        allocate.put((byte) ambientSoundControl.getAmbientSound());
        return new Request(PayloadTypeV1.AMBIENT_SOUND_CONTROL_SET.getMessageType(), allocate.array());
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.SonyProtocolImplV1, id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request setAdaptiveVolumeControl(AdaptiveVolumeControl adaptiveVolumeControl) {
        return new Request(PayloadTypeV1.AUTOMATIC_POWER_OFF_BUTTON_MODE_SET.getMessageType(), new byte[]{PayloadTypeV1.AUTOMATIC_POWER_OFF_BUTTON_MODE_SET.getCode(), 10, (byte) (!adaptiveVolumeControl.isEnabled() ? 1 : 0)});
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.SonyProtocolImplV1, id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request getAdaptiveVolumeControl() {
        return new Request(PayloadTypeV1.AUTOMATIC_POWER_OFF_BUTTON_MODE_GET.getMessageType(), new byte[]{PayloadTypeV1.AUTOMATIC_POWER_OFF_BUTTON_MODE_GET.getCode(), 10});
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.SonyProtocolImplV1, id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request setSpeakToChatEnabled(SpeakToChatEnabled speakToChatEnabled) {
        return new Request(PayloadTypeV1.AUTOMATIC_POWER_OFF_BUTTON_MODE_SET.getMessageType(), new byte[]{PayloadTypeV1.AUTOMATIC_POWER_OFF_BUTTON_MODE_SET.getCode(), 12, (byte) (!speakToChatEnabled.isEnabled() ? 1 : 0), 1});
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.SonyProtocolImplV1, id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request getSpeakToChatEnabled() {
        return new Request(PayloadTypeV1.AUTOMATIC_POWER_OFF_BUTTON_MODE_GET.getMessageType(), new byte[]{PayloadTypeV1.AUTOMATIC_POWER_OFF_BUTTON_MODE_GET.getCode(), 12});
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.SonyProtocolImplV1, id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request setSpeakToChatConfig(SpeakToChatConfig config) {
        return new Request(PayloadTypeV1.SPEAK_TO_CHAT_CONFIG_SET.getMessageType(), new byte[]{PayloadTypeV1.SPEAK_TO_CHAT_CONFIG_SET.getCode(), 12, config.getSensitivity().getCode(), config.getTimeout().getCode()});
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.SonyProtocolImplV1, id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request getSpeakToChatConfig() {
        return new Request(PayloadTypeV1.SPEAK_TO_CHAT_CONFIG_GET.getMessageType(), new byte[]{PayloadTypeV1.SPEAK_TO_CHAT_CONFIG_GET.getCode(), 12});
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.SonyProtocolImplV1, id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request getNoiseCancellingOptimizerState() {
        LOG.warn("Noise cancelling optimizer not implemented for V2");
        return null;
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.SonyProtocolImplV1, id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request getAudioCodec() {
        return new Request(PayloadTypeV2.AUDIO_CODEC_REQUEST.getMessageType(), new byte[]{PayloadTypeV2.AUDIO_CODEC_REQUEST.getCode(), 2});
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.SonyProtocolImplV1, id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request getBattery(BatteryType batteryType) {
        return new Request(PayloadTypeV2.BATTERY_LEVEL_REQUEST.getMessageType(), new byte[]{PayloadTypeV2.BATTERY_LEVEL_REQUEST.getCode(), encodeBatteryType(batteryType)});
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.SonyProtocolImplV1, id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request getFirmwareVersion() {
        return super.getFirmwareVersion();
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.SonyProtocolImplV1, id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request getAudioUpsampling() {
        return new Request(PayloadTypeV1.AUDIO_UPSAMPLING_GET.getMessageType(), new byte[]{PayloadTypeV1.AUDIO_UPSAMPLING_GET.getCode(), 1});
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.SonyProtocolImplV1, id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request setAudioUpsampling(AudioUpsampling audioUpsampling) {
        return new Request(PayloadTypeV1.AUDIO_UPSAMPLING_SET.getMessageType(), new byte[]{PayloadTypeV1.AUDIO_UPSAMPLING_SET.getCode(), 1, audioUpsampling.isEnabled() ? (byte) 1 : (byte) 0});
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.SonyProtocolImplV1, id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request getAutomaticPowerOff() {
        return new Request(PayloadTypeV2.AUTOMATIC_POWER_OFF_GET.getMessageType(), new byte[]{PayloadTypeV2.AUTOMATIC_POWER_OFF_GET.getCode(), 5});
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.SonyProtocolImplV1, id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request setAutomaticPowerOff(AutomaticPowerOff config) {
        return new Request(PayloadTypeV2.AUTOMATIC_POWER_OFF_SET.getMessageType(), new byte[]{PayloadTypeV2.AUTOMATIC_POWER_OFF_SET.getCode(), 5, config.getCode()[0], config.getCode()[1]});
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.SonyProtocolImplV1, id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request setWideAreaTap(WideAreaTap wideAreaTap) {
        return new Request(PayloadTypeV1.TOUCH_SENSOR_SET.getMessageType(), new byte[]{PayloadTypeV1.TOUCH_SENSOR_SET.getCode(), -47, 0, (byte) (!wideAreaTap.isEnabled() ? 1 : 0)});
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.SonyProtocolImplV1, id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request getWideAreaTap() {
        return new Request(PayloadTypeV1.TOUCH_SENSOR_GET.getMessageType(), new byte[]{PayloadTypeV1.TOUCH_SENSOR_GET.getCode(), -47});
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.SonyProtocolImplV1, id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request getButtonModes() {
        return new Request(PayloadTypeV1.AUTOMATIC_POWER_OFF_BUTTON_MODE_GET.getMessageType(), new byte[]{PayloadTypeV1.AUTOMATIC_POWER_OFF_BUTTON_MODE_GET.getCode(), 3});
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.SonyProtocolImplV1, id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request setButtonModes(ButtonModes config) {
        return new Request(PayloadTypeV1.AUTOMATIC_POWER_OFF_BUTTON_MODE_SET.getMessageType(), new byte[]{PayloadTypeV1.AUTOMATIC_POWER_OFF_BUTTON_MODE_SET.getCode(), 3, 2, encodeButtonMode(config.getModeLeft()), encodeButtonMode(config.getModeRight())});
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.SonyProtocolImplV1, id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request getQuickAccess() {
        return new Request(PayloadTypeV1.AUTOMATIC_POWER_OFF_BUTTON_MODE_GET.getMessageType(), new byte[]{PayloadTypeV1.AUTOMATIC_POWER_OFF_BUTTON_MODE_GET.getCode(), 13});
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.SonyProtocolImplV1, id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request setQuickAccess(QuickAccess quickAccess) {
        return new Request(PayloadTypeV1.AUTOMATIC_POWER_OFF_BUTTON_MODE_SET.getMessageType(), new byte[]{PayloadTypeV1.AUTOMATIC_POWER_OFF_BUTTON_MODE_SET.getCode(), 13, 2, quickAccess.getModeDoubleTap().getCode(), quickAccess.getModeTripleTap().getCode()});
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.SonyProtocolImplV1, id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request getAmbientSoundControlButtonMode() {
        return new Request(PayloadTypeV2.AMBIENT_SOUND_CONTROL_BUTTON_MODE_GET.getMessageType(), new byte[]{PayloadTypeV2.AMBIENT_SOUND_CONTROL_BUTTON_MODE_GET.getCode(), 3});
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.SonyProtocolImplV1, id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request setAmbientSoundControlButtonMode(AmbientSoundControlButtonMode ambientSoundControlButtonMode) {
        return new Request(PayloadTypeV2.AMBIENT_SOUND_CONTROL_BUTTON_MODE_SET.getMessageType(), new byte[]{PayloadTypeV2.AMBIENT_SOUND_CONTROL_BUTTON_MODE_SET.getCode(), 3, 1, (byte) (getCoordinator().supports(SonyHeadphonesCapabilities.AmbientSoundControl2) ? 0 : 53), 1, 0, ambientSoundControlButtonMode.getCode()});
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.SonyProtocolImplV1, id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request getPauseWhenTakenOff() {
        return new Request(PayloadTypeV2.AUTOMATIC_POWER_OFF_GET.getMessageType(), new byte[]{PayloadTypeV2.AUTOMATIC_POWER_OFF_GET.getCode(), 1});
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.SonyProtocolImplV1, id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request setPauseWhenTakenOff(PauseWhenTakenOff pauseWhenTakenOff) {
        return new Request(PayloadTypeV1.AUTOMATIC_POWER_OFF_BUTTON_MODE_SET.getMessageType(), new byte[]{PayloadTypeV1.AUTOMATIC_POWER_OFF_BUTTON_MODE_SET.getCode(), 1, (byte) (!pauseWhenTakenOff.isEnabled() ? 1 : 0)});
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.SonyProtocolImplV1, id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request getEqualizer() {
        return new Request(PayloadTypeV1.EQUALIZER_GET.getMessageType(), new byte[]{PayloadTypeV1.EQUALIZER_GET.getCode(), 0});
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.SonyProtocolImplV1, id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request setEqualizerPreset(EqualizerPreset config) {
        return new Request(PayloadTypeV1.EQUALIZER_SET.getMessageType(), new byte[]{PayloadTypeV1.EQUALIZER_SET.getCode(), 0, config.getCode(), 0});
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.SonyProtocolImplV1, id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request setEqualizerCustomBands(EqualizerCustomBands config) {
        ByteBuffer buf = ByteBuffer.allocate(10);
        buf.put(PayloadTypeV1.EQUALIZER_SET.getCode());
        buf.put((byte) 0);
        buf.put((byte) -96);
        buf.put((byte) 6);
        buf.put((byte) (config.getBass() + 10));
        for (Integer band : config.getBands()) {
            buf.put((byte) (band.intValue() + 10));
        }
        return new Request(PayloadTypeV1.EQUALIZER_SET.getMessageType(), buf.array());
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.SonyProtocolImplV1, id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request getSoundPosition() {
        LOG.warn("Sound position not implemented for V2");
        return null;
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.SonyProtocolImplV1, id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request setSoundPosition(SoundPosition config) {
        LOG.warn("Sound position not implemented for V2");
        return null;
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.SonyProtocolImplV1, id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request getSurroundMode() {
        LOG.warn("Surround mode not implemented for V2");
        return null;
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.SonyProtocolImplV1, id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request setSurroundMode(SurroundMode config) {
        LOG.warn("Surround mode not implemented for V2");
        return null;
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.SonyProtocolImplV1, id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request getTouchSensor() {
        LOG.warn("Touch sensor not implemented for V2");
        return null;
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.SonyProtocolImplV1, id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request setTouchSensor(TouchSensor config) {
        LOG.warn("Touch sensor not implemented for V2");
        return null;
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.SonyProtocolImplV1, id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request getVoiceNotifications() {
        return new Request(PayloadTypeV1.VOICE_NOTIFICATIONS_GET.getMessageType(), new byte[]{PayloadTypeV1.VOICE_NOTIFICATIONS_GET.getCode(), 1});
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.SonyProtocolImplV1, id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request setVoiceNotifications(VoiceNotifications voiceNotifications) {
        return new Request(PayloadTypeV1.VOICE_NOTIFICATIONS_SET.getMessageType(), new byte[]{PayloadTypeV1.VOICE_NOTIFICATIONS_SET.getCode(), 1, (byte) (!voiceNotifications.isEnabled() ? 1 : 0)});
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.SonyProtocolImplV1, id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request startNoiseCancellingOptimizer(boolean start) {
        LOG.warn("Noise cancelling optimizer not implemented for V2");
        return null;
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.SonyProtocolImplV1, id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request powerOff() {
        return new Request(PayloadTypeV2.POWER_SET.getMessageType(), new byte[]{PayloadTypeV2.POWER_SET.getCode(), 3, 1});
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.SonyProtocolImplV1, id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request getVolume() {
        LOG.warn("Volume not implemented for V2");
        return null;
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.SonyProtocolImplV1, id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request setVolume(int volume) {
        LOG.warn("Volume not implemented for V2");
        return null;
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.SonyProtocolImplV1, id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public List<? extends GBDeviceEvent> handlePayload(MessageType messageType, byte[] payload) {
        PayloadTypeV2 payloadType = PayloadTypeV2.fromCode(messageType, payload[0]);
        switch (payloadType) {
            case AUDIO_CODEC_REPLY:
            case AUDIO_CODEC_NOTIFY:
                return handleAudioCodec(payload);
            case BATTERY_LEVEL_NOTIFY:
            case BATTERY_LEVEL_REPLY:
                return handleBattery(payload);
            case AUTOMATIC_POWER_OFF_RET:
            case AUTOMATIC_POWER_OFF_NOTIFY:
                return handleAutomaticPowerOff(payload);
            case AMBIENT_SOUND_CONTROL_BUTTON_MODE_RET:
            case AMBIENT_SOUND_CONTROL_BUTTON_MODE_NOTIFY:
                return handleAmbientSoundControlButtonMode(payload);
            default:
                return super.handlePayload(messageType, payload);
        }
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.SonyProtocolImplV1
    public List<? extends GBDeviceEvent> handleInitResponse(byte[] payload) {
        return super.handleInitResponse(payload);
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.SonyProtocolImplV1
    public List<? extends GBDeviceEvent> handleAmbientSoundControl(byte[] payload) {
        if (payload.length != 8 && payload.length != 7) {
            LOG.warn("Unexpected payload length {}", Integer.valueOf(payload.length));
            return Collections.emptyList();
        }
        if (payload[1] != 21 && payload[1] != 23) {
            LOG.warn("Not ambient sound control, ignoring {}", Byte.valueOf(payload[1]));
            return Collections.emptyList();
        }
        boolean includesWindNoiseReduction = payload[1] == 23 && payload.length > 7;
        AmbientSoundControl.Mode mode = null;
        if (payload[3] != 0) {
            if (payload[3] == 1) {
                if (includesWindNoiseReduction) {
                    if (payload[5] == 3 || payload[5] == 5) {
                        mode = AmbientSoundControl.Mode.WIND_NOISE_REDUCTION;
                    } else if (payload[5] == 2) {
                        if (payload[4] != 0) {
                            if (payload[4] == 1) {
                                mode = AmbientSoundControl.Mode.AMBIENT_SOUND;
                            }
                        } else {
                            mode = AmbientSoundControl.Mode.NOISE_CANCELLING;
                        }
                    }
                } else if (payload[4] != 0) {
                    if (payload[4] == 1) {
                        mode = AmbientSoundControl.Mode.AMBIENT_SOUND;
                    }
                } else {
                    mode = AmbientSoundControl.Mode.NOISE_CANCELLING;
                }
            }
        } else {
            mode = AmbientSoundControl.Mode.OFF;
        }
        if (mode == null) {
            LOG.warn("Unable to determine ambient sound control mode from {}", C2505GB.hexdump(payload));
            return Collections.emptyList();
        }
        int i = includesWindNoiseReduction ? 6 : 5;
        Boolean focusOnVoice = booleanFromByte(payload[i]);
        if (focusOnVoice == null) {
            LOG.warn("Unknown focus on voice mode {}", String.format("%02x", Byte.valueOf(payload[i])));
            return Collections.emptyList();
        }
        int i2 = i + 1;
        int ambientSound = payload[i2];
        if (ambientSound < 0 || ambientSound > 20) {
            LOG.warn("Ambient sound level {} is out of range", String.format("%02x", Byte.valueOf(payload[i2])));
            return Collections.emptyList();
        }
        AmbientSoundControl ambientSoundControl = new AmbientSoundControl(mode, focusOnVoice.booleanValue(), ambientSound);
        LOG.debug("Ambient sound control: {}", ambientSoundControl);
        GBDeviceEventUpdatePreferences eventUpdatePreferences = new GBDeviceEventUpdatePreferences().withPreferences(ambientSoundControl.toPreferences());
        return Collections.singletonList(eventUpdatePreferences);
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.SonyProtocolImplV1
    public List<? extends GBDeviceEvent> handleNoiseCancellingOptimizerStatus(byte[] payload) {
        LOG.warn("Touch sensor not implemented for V2");
        return Collections.emptyList();
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.SonyProtocolImplV1
    public List<? extends GBDeviceEvent> handleNoiseCancellingOptimizerState(byte[] payload) {
        LOG.warn("Touch sensor not implemented for V2");
        return Collections.emptyList();
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.SonyProtocolImplV1
    public List<? extends GBDeviceEvent> handleAudioUpsampling(byte[] payload) {
        if (payload.length != 3) {
            LOG.warn("Unexpected payload length {}", Integer.valueOf(payload.length));
            return Collections.emptyList();
        }
        if (payload[1] != 1) {
            LOG.warn("Not audio upsampling, ignoring {}", Byte.valueOf(payload[1]));
            return Collections.emptyList();
        }
        Boolean enabled = booleanFromByte(payload[2]);
        if (enabled == null) {
            LOG.warn("Unknown audio upsampling code {}", String.format("%02x", Byte.valueOf(payload[2])));
            return Collections.emptyList();
        }
        LOG.debug("Audio Upsampling: {}", enabled);
        GBDeviceEventUpdatePreferences event = new GBDeviceEventUpdatePreferences().withPreferences(new AudioUpsampling(enabled.booleanValue()).toPreferences());
        return Collections.singletonList(event);
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.SonyProtocolImplV1
    public List<? extends GBDeviceEvent> handleAutomaticPowerOff(byte[] payload) {
        if (payload.length != 4) {
            LOG.warn("Unexpected payload length {}", Integer.valueOf(payload.length));
            return Collections.emptyList();
        }
        if (payload[1] != 5) {
            LOG.warn("Not automatic power off config, ignoring");
            return Collections.emptyList();
        }
        AutomaticPowerOff mode = AutomaticPowerOff.fromCode(payload[2], payload[3]);
        if (mode == null) {
            LOG.warn("Unknown automatic power off codes {}", String.format("%02x %02x", Byte.valueOf(payload[3]), Byte.valueOf(payload[4])));
            return Collections.emptyList();
        }
        LOG.debug("Automatic Power Off: {}", mode);
        GBDeviceEventUpdatePreferences event = new GBDeviceEventUpdatePreferences().withPreferences(mode.toPreferences());
        return Collections.singletonList(event);
    }

    public List<? extends GBDeviceEvent> handleAdaptiveVolumeControl(byte[] payload) {
        if (payload.length != 3) {
            LOG.warn("Unexpected payload length {}", Integer.valueOf(payload.length));
            return Collections.emptyList();
        }
        if (payload[1] != 10) {
            LOG.warn("Not adaptive volume control, ignoring");
            return Collections.emptyList();
        }
        Boolean disabled = booleanFromByte(payload[2]);
        if (disabled != null) {
            LOG.debug("Adaptive volume control: {}", Boolean.valueOf(!disabled.booleanValue()));
            GBDeviceEventUpdatePreferences event = new GBDeviceEventUpdatePreferences().withPreferences(new AdaptiveVolumeControl(true ^ disabled.booleanValue()).toPreferences());
            return Collections.singletonList(event);
        }
        LOG.warn("Unknown adaptive volume control code {}", String.format("%02x", Byte.valueOf(payload[2])));
        return Collections.emptyList();
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.SonyProtocolImplV1
    public List<? extends GBDeviceEvent> handleSpeakToChatEnabled(byte[] payload) {
        if (payload.length != 4) {
            LOG.warn("Unexpected payload length {}", Integer.valueOf(payload.length));
            return Collections.emptyList();
        }
        if (payload[1] != 12) {
            LOG.warn("Not speak to chat enabled, ignoring");
            return Collections.emptyList();
        }
        Boolean disabled = booleanFromByte(payload[2]);
        if (disabled != null) {
            LOG.debug("Speak to chat: {}", Boolean.valueOf(!disabled.booleanValue()));
            GBDeviceEventUpdatePreferences event = new GBDeviceEventUpdatePreferences().withPreferences(new SpeakToChatEnabled(true ^ disabled.booleanValue()).toPreferences());
            return Collections.singletonList(event);
        }
        LOG.warn("Unknown speak to chat enabled code {}", String.format("%02x", Byte.valueOf(payload[2])));
        return Collections.emptyList();
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.SonyProtocolImplV1
    public List<? extends GBDeviceEvent> handleSpeakToChatConfig(byte[] payload) {
        if (payload.length != 4) {
            LOG.warn("Unexpected payload length {}", Integer.valueOf(payload.length));
            return Collections.emptyList();
        }
        if (payload[1] != 12) {
            LOG.warn("Not speak to chat config, ignoring");
            return Collections.emptyList();
        }
        SpeakToChatConfig.Sensitivity sensitivity = SpeakToChatConfig.Sensitivity.fromCode(payload[2]);
        if (sensitivity == null) {
            LOG.warn("Unknown sensitivity code {}", String.format("%02x", Byte.valueOf(payload[2])));
            return Collections.emptyList();
        }
        SpeakToChatConfig.Timeout timeout = SpeakToChatConfig.Timeout.fromCode(payload[3]);
        if (timeout == null) {
            LOG.warn("Unknown timeout code {}", String.format("%02x", Byte.valueOf(payload[3])));
            return Collections.emptyList();
        }
        SpeakToChatConfig speakToChatConfig = new SpeakToChatConfig(false, sensitivity, timeout);
        LOG.debug("Speak to chat config: {}", speakToChatConfig);
        GBDeviceEventUpdatePreferences event = new GBDeviceEventUpdatePreferences().withPreferences(speakToChatConfig.toPreferences());
        return Collections.singletonList(event);
    }

    public List<? extends GBDeviceEvent> handleQuickAccess(byte[] payload) {
        if (payload.length != 5) {
            LOG.warn("Unexpected payload length {}", Integer.valueOf(payload.length));
            return Collections.emptyList();
        }
        if (payload[1] != 13 || payload[2] != 2) {
            LOG.warn("Unexpected quick access payload bytes {}", String.format("%02x %02x", Byte.valueOf(payload[1]), Byte.valueOf(payload[2])));
            return Collections.emptyList();
        }
        QuickAccess.Mode modeDouble = QuickAccess.Mode.fromCode(payload[3]);
        QuickAccess.Mode modeTriple = QuickAccess.Mode.fromCode(payload[4]);
        if (modeDouble == null || modeTriple == null) {
            LOG.warn("Unknown quick access codes {}", String.format("%02x %02x", Byte.valueOf(payload[3]), Byte.valueOf(payload[4])));
            return Collections.emptyList();
        }
        LOG.debug("Quick Access: Double Tap: {}, Triple Tap: {}", modeDouble, modeTriple);
        GBDeviceEventUpdatePreferences event = new GBDeviceEventUpdatePreferences().withPreferences(new QuickAccess(modeDouble, modeTriple).toPreferences());
        return Collections.singletonList(event);
    }

    public List<? extends GBDeviceEvent> handleAmbientSoundControlButtonMode(byte[] payload) {
        if (payload.length == 4 && payload[1] == 12) {
            return handleSpeakToChatConfig(payload);
        }
        if (payload.length != 7) {
            LOG.warn("Unexpected payload length {}", Integer.valueOf(payload.length));
            return Collections.emptyList();
        }
        if (payload[1] != 3 || payload[2] != 1 || ((payload[3] != 0 && payload[3] != 53) || payload[4] != 1 || payload[5] != 0)) {
            LOG.warn("Unexpected ambient sound control button mode payload bytes {}", String.format("%02x %02x %02x %02x %02x", Byte.valueOf(payload[1]), Byte.valueOf(payload[2]), Byte.valueOf(payload[3]), Byte.valueOf(payload[4]), Byte.valueOf(payload[5])));
            return Collections.emptyList();
        }
        AmbientSoundControlButtonMode mode = AmbientSoundControlButtonMode.fromCode(payload[6]);
        if (mode == null) {
            LOG.warn("Unknown ambient sound control button mode code {}", String.format("%02x", Byte.valueOf(payload[6])));
            return Collections.emptyList();
        }
        LOG.debug("Ambient Sound Control Button Mode: {}", mode);
        GBDeviceEventUpdatePreferences event = new GBDeviceEventUpdatePreferences().withPreferences(mode.toPreferences());
        return Collections.singletonList(event);
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.SonyProtocolImplV1
    public List<? extends GBDeviceEvent> handleButtonModes(byte[] payload) {
        if (payload.length != 5) {
            LOG.warn("Unexpected payload length {}", Integer.valueOf(payload.length));
            return Collections.emptyList();
        }
        if (payload[1] != 3) {
            LOG.warn("Not button mode config, ignoring");
            return Collections.emptyList();
        }
        ButtonModes.Mode modeLeft = decodeButtonMode(payload[3]);
        ButtonModes.Mode modeRight = decodeButtonMode(payload[4]);
        if (modeLeft == null || modeRight == null) {
            LOG.warn("Unknown button mode codes {}", String.format("%02x %02x", Byte.valueOf(payload[3]), Byte.valueOf(payload[4])));
            return Collections.emptyList();
        }
        LOG.debug("Button Modes: L: {}, R: {}", modeLeft, modeRight);
        GBDeviceEventUpdatePreferences event = new GBDeviceEventUpdatePreferences().withPreferences(new ButtonModes(modeLeft, modeRight).toPreferences());
        return Collections.singletonList(event);
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.SonyProtocolImplV1
    public List<? extends GBDeviceEvent> handlePauseWhenTakenOff(byte[] payload) {
        if (payload.length != 3) {
            LOG.warn("Unexpected payload length {}", Integer.valueOf(payload.length));
            return Collections.emptyList();
        }
        if (payload[1] != 1) {
            LOG.warn("Not pause when taken off, ignoring");
            return Collections.emptyList();
        }
        Boolean disabled = booleanFromByte(payload[2]);
        if (disabled != null) {
            LOG.debug("Pause when taken off: {}", Boolean.valueOf(!disabled.booleanValue()));
            GBDeviceEventUpdatePreferences event = new GBDeviceEventUpdatePreferences().withPreferences(new PauseWhenTakenOff(true ^ disabled.booleanValue()).toPreferences());
            return Collections.singletonList(event);
        }
        LOG.warn("Unknown pause when taken off code {}", String.format("%02x", Byte.valueOf(payload[2])));
        return Collections.emptyList();
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.SonyProtocolImplV1
    public List<? extends GBDeviceEvent> handleBattery(byte[] payload) {
        return super.handleBattery(payload);
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.SonyProtocolImplV1
    public List<? extends GBDeviceEvent> handleAudioCodec(byte[] payload) {
        if (payload.length != 3) {
            LOG.warn("Unexpected payload length {}", Integer.valueOf(payload.length));
            return Collections.emptyList();
        }
        if (payload[1] != 2) {
            LOG.warn("Not audio codec, ignoring");
            return Collections.emptyList();
        }
        AudioCodec audioCodec = AudioCodec.fromCode(payload[2]);
        if (audioCodec == null) {
            LOG.warn("Unable to determine audio codec from {}", C2505GB.hexdump(payload));
            return Collections.emptyList();
        }
        GBDeviceEventUpdateDeviceInfo gbDeviceEventUpdateDeviceInfo = new GBDeviceEventUpdateDeviceInfo("AUDIO_CODEC: ", audioCodec.name());
        GBDeviceEventUpdatePreferences gbDeviceEventUpdatePreferences = new GBDeviceEventUpdatePreferences().withPreference(DeviceSettingsPreferenceConst.PREF_SONY_AUDIO_CODEC, audioCodec.name().toLowerCase(Locale.getDefault()));
        return Arrays.asList(gbDeviceEventUpdateDeviceInfo, gbDeviceEventUpdatePreferences);
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.SonyProtocolImplV1
    public List<? extends GBDeviceEvent> handleEqualizer(byte[] payload) {
        return super.handleEqualizer(payload);
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.SonyProtocolImplV1
    public List<? extends GBDeviceEvent> handleFirmwareVersion(byte[] payload) {
        return super.handleFirmwareVersion(payload);
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.SonyProtocolImplV1
    public List<? extends GBDeviceEvent> handleJson(byte[] payload) {
        LOG.warn("JSON not implemented for V2");
        return Collections.emptyList();
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.SonyProtocolImplV1
    public List<? extends GBDeviceEvent> handleAutomaticPowerOffButtonMode(byte[] payload) {
        switch (payload[1]) {
            case 1:
                return handlePauseWhenTakenOff(payload);
            case 3:
                return handleButtonModes(payload);
            case 10:
                return handleAdaptiveVolumeControl(payload);
            case 12:
                return handleSpeakToChatEnabled(payload);
            case 13:
                return handleQuickAccess(payload);
            default:
                return Collections.emptyList();
        }
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.SonyProtocolImplV1
    public List<? extends GBDeviceEvent> handleVirtualSound(byte[] payload) {
        LOG.warn("Virtual sound not implemented for V2");
        return Collections.emptyList();
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.SonyProtocolImplV1
    public List<? extends GBDeviceEvent> handleSoundPosition(byte[] payload) {
        LOG.warn("Sound position not implemented for V2");
        return Collections.emptyList();
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.SonyProtocolImplV1
    public List<? extends GBDeviceEvent> handleSurroundMode(byte[] payload) {
        LOG.warn("Surround mode not implemented for V2");
        return Collections.emptyList();
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.SonyProtocolImplV1
    public List<? extends GBDeviceEvent> handleTouchSensor(byte[] payload) {
        boolean enabled;
        if (payload.length != 4) {
            LOG.warn("Unexpected payload length {}", Integer.valueOf(payload.length));
            return Collections.emptyList();
        }
        if (payload[1] != -47) {
            LOG.warn("Not wide area tap");
            return Collections.emptyList();
        }
        switch (payload[3]) {
            case 0:
                enabled = true;
                break;
            case 1:
                enabled = false;
                break;
            default:
                LOG.warn("Unknown wide area tap code {}", String.format("%02x", Byte.valueOf(payload[3])));
                return Collections.emptyList();
        }
        LOG.debug("Wide Area Tap: {}", Boolean.valueOf(enabled));
        GBDeviceEventUpdatePreferences event = new GBDeviceEventUpdatePreferences().withPreferences(new WideAreaTap(enabled).toPreferences());
        return Collections.singletonList(event);
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.SonyProtocolImplV1
    public List<? extends GBDeviceEvent> handleVoiceNotifications(byte[] payload) {
        boolean enabled;
        if (payload.length != 4) {
            LOG.warn("Unexpected payload length {}", Integer.valueOf(payload.length));
            return Collections.emptyList();
        }
        switch (payload[2]) {
            case 0:
                enabled = true;
                break;
            case 1:
                enabled = false;
                break;
            default:
                LOG.warn("Unknown voice notifications code {}", String.format("%02x", Byte.valueOf(payload[3])));
                return Collections.emptyList();
        }
        LOG.debug("Voice Notifications: {}", Boolean.valueOf(enabled));
        GBDeviceEventUpdatePreferences event = new GBDeviceEventUpdatePreferences().withPreferences(new VoiceNotifications(enabled).toPreferences());
        return Collections.singletonList(event);
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.SonyProtocolImplV1
    protected BatteryType decodeBatteryType(byte b) {
        switch (b) {
            case 0:
                return BatteryType.SINGLE;
            case 1:
                return BatteryType.DUAL2;
            case 9:
                return BatteryType.DUAL;
            case 10:
                return BatteryType.CASE;
            default:
                return null;
        }
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.SonyProtocolImplV1
    protected byte encodeBatteryType(BatteryType batteryType) {
        switch (batteryType) {
            case SINGLE:
                return (byte) 0;
            case DUAL2:
                return (byte) 1;
            case DUAL:
                return (byte) 9;
            case CASE:
                return (byte) 10;
            default:
                throw new IllegalArgumentException("Unknown battery type " + batteryType);
        }
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.SonyProtocolImplV1
    protected ButtonModes.Mode decodeButtonMode(byte b) {
        switch (b) {
            case -1:
                return ButtonModes.Mode.OFF;
            case 0:
            case 53:
                return ButtonModes.Mode.AMBIENT_SOUND_CONTROL;
            case 16:
                return ButtonModes.Mode.VOLUME_CONTROL;
            case 32:
                return ButtonModes.Mode.PLAYBACK_CONTROL;
            default:
                return null;
        }
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.SonyProtocolImplV1
    protected byte encodeButtonMode(ButtonModes.Mode buttonMode) {
        switch (buttonMode) {
            case OFF:
                return (byte) -1;
            case AMBIENT_SOUND_CONTROL:
                return (byte) (supportsWindNoiseCancelling() ? 53 : 0);
            case PLAYBACK_CONTROL:
                return (byte) 32;
            case VOLUME_CONTROL:
                return (byte) 16;
            default:
                throw new IllegalArgumentException("Unknown button mode " + buttonMode);
        }
    }
}
