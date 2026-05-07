package id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1;

import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.deviceevents.GBDeviceEvent;
import id.icapps.savera.deviceevents.GBDeviceEventBatteryInfo;
import id.icapps.savera.deviceevents.GBDeviceEventUpdateDeviceInfo;
import id.icapps.savera.deviceevents.GBDeviceEventUpdatePreferences;
import id.icapps.savera.deviceevents.GBDeviceEventVersionInfo;
import id.icapps.savera.devices.sony.headphones.SonyHeadphonesCapabilities;
import id.icapps.savera.devices.sony.headphones.SonyHeadphonesCoordinator;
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
import id.icapps.savera.model.BatteryState;
import id.icapps.savera.service.devices.sony.headphones.deviceevents.SonyHeadphonesEnqueueRequestEvent;
import id.icapps.savera.service.devices.sony.headphones.protocol.MessageType;
import id.icapps.savera.service.devices.sony.headphones.protocol.Request;
import id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl;
import id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.params.AudioCodec;
import id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.params.BatteryType;
import id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.params.NoiseCancellingOptimizerStatus;
import id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.params.VirtualSoundParam;
import id.icapps.savera.util.C2505GB;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes16.dex */
public class SonyProtocolImplV1 extends AbstractSonyProtocolImpl {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) SonyProtocolImplV1.class);

    public SonyProtocolImplV1(GBDevice device) {
        super(device);
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request getAmbientSoundControl() {
        return new Request(PayloadTypeV1.AMBIENT_SOUND_CONTROL_GET.getMessageType(), new byte[]{PayloadTypeV1.AMBIENT_SOUND_CONTROL_GET.getCode(), 2});
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request setAmbientSoundControl(AmbientSoundControl ambientSoundControl) {
        ByteBuffer allocate = ByteBuffer.allocate(8);
        allocate.put(PayloadTypeV1.AMBIENT_SOUND_CONTROL_SET.getCode());
        allocate.put((byte) 2);
        if (AmbientSoundControl.Mode.OFF.equals(ambientSoundControl.getMode())) {
            allocate.put((byte) 0);
        } else {
            allocate.put((byte) 17);
        }
        if (supportsWindNoiseCancelling()) {
            allocate.put((byte) 2);
            switch (ambientSoundControl.getMode()) {
                case NOISE_CANCELLING:
                    allocate.put((byte) 2);
                    break;
                case WIND_NOISE_REDUCTION:
                    allocate.put((byte) 1);
                    break;
                default:
                    allocate.put((byte) 0);
                    break;
            }
        } else {
            allocate.put((byte) 0);
            if (AmbientSoundControl.Mode.NOISE_CANCELLING.equals(ambientSoundControl.getMode())) {
                allocate.put((byte) 1);
            } else {
                allocate.put((byte) 0);
            }
        }
        allocate.put((byte) 1);
        allocate.put(ambientSoundControl.isFocusOnVoice() ? (byte) 1 : (byte) 0);
        switch (ambientSoundControl.getMode()) {
            case NOISE_CANCELLING:
            case WIND_NOISE_REDUCTION:
                allocate.put((byte) 0);
                break;
            case OFF:
            case AMBIENT_SOUND:
                allocate.put((byte) ambientSoundControl.getAmbientSound());
                break;
        }
        return new Request(PayloadTypeV1.AMBIENT_SOUND_CONTROL_SET.getMessageType(), allocate.array());
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request setAdaptiveVolumeControl(AdaptiveVolumeControl config) {
        LOG.warn("Adaptive volume control not implemented for V1");
        return null;
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request getAdaptiveVolumeControl() {
        LOG.warn("Adaptive volume control not implemented for V1");
        return null;
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request setSpeakToChatEnabled(SpeakToChatEnabled speakToChatEnabled) {
        return new Request(PayloadTypeV1.AUTOMATIC_POWER_OFF_BUTTON_MODE_SET.getMessageType(), new byte[]{PayloadTypeV1.AUTOMATIC_POWER_OFF_BUTTON_MODE_SET.getCode(), 5, 1, speakToChatEnabled.isEnabled() ? (byte) 1 : (byte) 0});
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request getSpeakToChatEnabled() {
        return new Request(PayloadTypeV1.AUTOMATIC_POWER_OFF_BUTTON_MODE_GET.getMessageType(), new byte[]{PayloadTypeV1.AUTOMATIC_POWER_OFF_BUTTON_MODE_GET.getCode(), 5});
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request setSpeakToChatConfig(SpeakToChatConfig speakToChatConfig) {
        return new Request(PayloadTypeV1.SPEAK_TO_CHAT_CONFIG_SET.getMessageType(), new byte[]{PayloadTypeV1.SPEAK_TO_CHAT_CONFIG_SET.getCode(), 5, 0, speakToChatConfig.getSensitivity().getCode(), speakToChatConfig.isFocusOnVoice() ? (byte) 1 : (byte) 0, speakToChatConfig.getTimeout().getCode()});
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request getSpeakToChatConfig() {
        return new Request(PayloadTypeV1.SPEAK_TO_CHAT_CONFIG_GET.getMessageType(), new byte[]{PayloadTypeV1.SPEAK_TO_CHAT_CONFIG_GET.getCode(), 5});
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request getNoiseCancellingOptimizerState() {
        return new Request(PayloadTypeV1.NOISE_CANCELLING_OPTIMIZER_STATE_GET.getMessageType(), new byte[]{PayloadTypeV1.NOISE_CANCELLING_OPTIMIZER_STATE_GET.getCode(), 1});
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request getAudioCodec() {
        return new Request(PayloadTypeV1.AUDIO_CODEC_REQUEST.getMessageType(), new byte[]{PayloadTypeV1.AUDIO_CODEC_REQUEST.getCode(), 0});
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request getBattery(BatteryType batteryType) {
        return new Request(PayloadTypeV1.BATTERY_LEVEL_REQUEST.getMessageType(), new byte[]{PayloadTypeV1.BATTERY_LEVEL_REQUEST.getCode(), encodeBatteryType(batteryType)});
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request getFirmwareVersion() {
        return new Request(PayloadTypeV1.FW_VERSION_REQUEST.getMessageType(), new byte[]{PayloadTypeV1.FW_VERSION_REQUEST.getCode(), 2});
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request getAudioUpsampling() {
        return new Request(PayloadTypeV1.AUDIO_UPSAMPLING_GET.getMessageType(), new byte[]{PayloadTypeV1.AUDIO_UPSAMPLING_GET.getCode(), 2});
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request setAudioUpsampling(AudioUpsampling audioUpsampling) {
        return new Request(PayloadTypeV1.AUDIO_UPSAMPLING_SET.getMessageType(), new byte[]{PayloadTypeV1.AUDIO_UPSAMPLING_SET.getCode(), 2, 0, audioUpsampling.isEnabled() ? (byte) 1 : (byte) 0});
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request getAutomaticPowerOff() {
        return new Request(PayloadTypeV1.AUTOMATIC_POWER_OFF_BUTTON_MODE_GET.getMessageType(), new byte[]{PayloadTypeV1.AUTOMATIC_POWER_OFF_BUTTON_MODE_GET.getCode(), 4});
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request setAutomaticPowerOff(AutomaticPowerOff config) {
        return new Request(PayloadTypeV1.AUTOMATIC_POWER_OFF_BUTTON_MODE_SET.getMessageType(), new byte[]{PayloadTypeV1.AUTOMATIC_POWER_OFF_BUTTON_MODE_SET.getCode(), 4, 1, config.getCode()[0], config.getCode()[1]});
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request setWideAreaTap(WideAreaTap config) {
        LOG.warn("Adaptive volume control not implemented for V1");
        return null;
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request getWideAreaTap() {
        LOG.warn("Adaptive volume control not implemented for V1");
        return null;
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request getButtonModes() {
        return new Request(PayloadTypeV1.AUTOMATIC_POWER_OFF_BUTTON_MODE_GET.getMessageType(), new byte[]{PayloadTypeV1.AUTOMATIC_POWER_OFF_BUTTON_MODE_GET.getCode(), 6});
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request setButtonModes(ButtonModes config) {
        return new Request(PayloadTypeV1.AUTOMATIC_POWER_OFF_BUTTON_MODE_SET.getMessageType(), new byte[]{PayloadTypeV1.AUTOMATIC_POWER_OFF_BUTTON_MODE_SET.getCode(), 6, 2, encodeButtonMode(config.getModeLeft()), encodeButtonMode(config.getModeRight())});
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request getQuickAccess() {
        LOG.warn("Quick access not implemented for V1");
        return null;
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request setQuickAccess(QuickAccess quickAccess) {
        LOG.warn("Quick access not implemented for V1");
        return null;
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request getAmbientSoundControlButtonMode() {
        LOG.warn("Ambient sound control button modes not implemented for V1");
        return null;
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request setAmbientSoundControlButtonMode(AmbientSoundControlButtonMode ambientSoundControlButtonMode) {
        LOG.warn("Ambient sound control button modes not implemented for V1");
        return null;
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request getPauseWhenTakenOff() {
        return new Request(PayloadTypeV1.AUTOMATIC_POWER_OFF_BUTTON_MODE_GET.getMessageType(), new byte[]{PayloadTypeV1.AUTOMATIC_POWER_OFF_BUTTON_MODE_GET.getCode(), 3});
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request setPauseWhenTakenOff(PauseWhenTakenOff pauseWhenTakenOff) {
        return new Request(PayloadTypeV1.AUTOMATIC_POWER_OFF_BUTTON_MODE_SET.getMessageType(), new byte[]{PayloadTypeV1.AUTOMATIC_POWER_OFF_BUTTON_MODE_SET.getCode(), 3, 0, pauseWhenTakenOff.isEnabled() ? (byte) 1 : (byte) 0});
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request getEqualizer() {
        return new Request(PayloadTypeV1.EQUALIZER_GET.getMessageType(), new byte[]{PayloadTypeV1.EQUALIZER_GET.getCode(), 1});
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request setEqualizerPreset(EqualizerPreset config) {
        return new Request(PayloadTypeV1.EQUALIZER_SET.getMessageType(), new byte[]{PayloadTypeV1.EQUALIZER_SET.getCode(), 1, config.getCode(), 0});
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request setEqualizerCustomBands(EqualizerCustomBands config) {
        ByteBuffer buf = ByteBuffer.allocate(10);
        buf.put(PayloadTypeV1.EQUALIZER_SET.getCode());
        buf.put((byte) 1);
        buf.put((byte) -1);
        buf.put((byte) 6);
        buf.put((byte) (config.getBass() + 10));
        for (Integer band : config.getBands()) {
            buf.put((byte) (band.intValue() + 10));
        }
        return new Request(PayloadTypeV1.EQUALIZER_SET.getMessageType(), buf.array());
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request getSoundPosition() {
        return new Request(PayloadTypeV1.SOUND_POSITION_OR_MODE_GET.getMessageType(), new byte[]{PayloadTypeV1.SOUND_POSITION_OR_MODE_GET.getCode(), 2});
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request setSoundPosition(SoundPosition config) {
        return new Request(PayloadTypeV1.SOUND_POSITION_OR_MODE_SET.getMessageType(), new byte[]{PayloadTypeV1.SOUND_POSITION_OR_MODE_SET.getCode(), VirtualSoundParam.SOUND_POSITION.getCode(), config.getCode()});
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request getSurroundMode() {
        return new Request(PayloadTypeV1.SOUND_POSITION_OR_MODE_GET.getMessageType(), new byte[]{PayloadTypeV1.SOUND_POSITION_OR_MODE_GET.getCode(), VirtualSoundParam.SURROUND_MODE.getCode()});
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request setSurroundMode(SurroundMode config) {
        return new Request(PayloadTypeV1.SOUND_POSITION_OR_MODE_SET.getMessageType(), new byte[]{PayloadTypeV1.SOUND_POSITION_OR_MODE_SET.getCode(), VirtualSoundParam.SURROUND_MODE.getCode(), config.getCode()});
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request getTouchSensor() {
        return new Request(PayloadTypeV1.TOUCH_SENSOR_GET.getMessageType(), new byte[]{PayloadTypeV1.TOUCH_SENSOR_GET.getCode(), -46});
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request setTouchSensor(TouchSensor touchSensor) {
        return new Request(PayloadTypeV1.TOUCH_SENSOR_SET.getMessageType(), new byte[]{PayloadTypeV1.TOUCH_SENSOR_SET.getCode(), -46, 1, touchSensor.isEnabled() ? (byte) 1 : (byte) 0});
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request getVoiceNotifications() {
        return new Request(PayloadTypeV1.VOICE_NOTIFICATIONS_GET.getMessageType(), new byte[]{PayloadTypeV1.VOICE_NOTIFICATIONS_GET.getCode(), 1, 1});
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request setVoiceNotifications(VoiceNotifications voiceNotifications) {
        return new Request(PayloadTypeV1.VOICE_NOTIFICATIONS_SET.getMessageType(), new byte[]{PayloadTypeV1.VOICE_NOTIFICATIONS_SET.getCode(), 1, 1, voiceNotifications.isEnabled() ? (byte) 1 : (byte) 0});
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request startNoiseCancellingOptimizer(boolean z) {
        return new Request(PayloadTypeV1.NOISE_CANCELLING_OPTIMIZER_START.getMessageType(), new byte[]{PayloadTypeV1.NOISE_CANCELLING_OPTIMIZER_START.getCode(), 1, 0, z ? (byte) 1 : (byte) 0});
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request powerOff() {
        return new Request(PayloadTypeV1.POWER_OFF.getMessageType(), new byte[]{PayloadTypeV1.POWER_OFF.getCode(), 0, 1});
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request getVolume() {
        return new Request(PayloadTypeV1.VOLUME_GET.getMessageType(), new byte[]{PayloadTypeV1.VOLUME_GET.getCode(), 1, 32});
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public Request setVolume(int volume) {
        return new Request(PayloadTypeV1.VOLUME_SET.getMessageType(), new byte[]{PayloadTypeV1.VOLUME_SET.getCode(), 1, 32, (byte) volume});
    }

    @Override // id.icapps.savera.service.devices.sony.headphones.protocol.impl.AbstractSonyProtocolImpl
    public List<? extends GBDeviceEvent> handlePayload(MessageType messageType, byte[] payload) {
        PayloadTypeV1 payloadType = PayloadTypeV1.fromCode(messageType, payload[0]);
        switch (payloadType) {
            case INIT_REPLY:
                return handleInitResponse(payload);
            case FW_VERSION_REPLY:
                return handleFirmwareVersion(payload);
            case BATTERY_LEVEL_REPLY:
            case BATTERY_LEVEL_NOTIFY:
                return handleBattery(payload);
            case AUDIO_CODEC_REPLY:
            case AUDIO_CODEC_NOTIFY:
                return handleAudioCodec(payload);
            case SOUND_POSITION_OR_MODE_RET:
            case SOUND_POSITION_OR_MODE_NOTIFY:
                return handleVirtualSound(payload);
            case EQUALIZER_RET:
            case EQUALIZER_NOTIFY:
                return handleEqualizer(payload);
            case AMBIENT_SOUND_CONTROL_RET:
            case AMBIENT_SOUND_CONTROL_NOTIFY:
                return handleAmbientSoundControl(payload);
            case VOLUME_RET:
            case VOLUME_NOTIFY:
                return handleVolume(payload);
            case NOISE_CANCELLING_OPTIMIZER_STATUS:
                return handleNoiseCancellingOptimizerStatus(payload);
            case NOISE_CANCELLING_OPTIMIZER_STATE_RET:
            case NOISE_CANCELLING_OPTIMIZER_STATE_NOTIFY:
                return handleNoiseCancellingOptimizerState(payload);
            case TOUCH_SENSOR_RET:
            case TOUCH_SENSOR_NOTIFY:
                return handleTouchSensor(payload);
            case AUDIO_UPSAMPLING_RET:
            case AUDIO_UPSAMPLING_NOTIFY:
                return handleAudioUpsampling(payload);
            case AUTOMATIC_POWER_OFF_BUTTON_MODE_RET:
            case AUTOMATIC_POWER_OFF_BUTTON_MODE_NOTIFY:
                return handleAutomaticPowerOffButtonMode(payload);
            case SPEAK_TO_CHAT_CONFIG_RET:
            case SPEAK_TO_CHAT_CONFIG_NOTIFY:
                return handleSpeakToChatConfig(payload);
            case VOICE_NOTIFICATIONS_RET:
            case VOICE_NOTIFICATIONS_NOTIFY:
                return handleVoiceNotifications(payload);
            case JSON_RET:
                return handleJson(payload);
            default:
                LOG.warn("Unhandled payload type code {}", String.format("%02x", Byte.valueOf(payload[0])));
                return Collections.emptyList();
        }
    }

    public List<? extends GBDeviceEvent> handleInitResponse(byte[] payload) {
        SonyHeadphonesCoordinator coordinator = getCoordinator();
        List<Request> capabilityRequests = new ArrayList<>();
        capabilityRequests.add(getFirmwareVersion());
        capabilityRequests.add(getAudioCodec());
        Map<SonyHeadphonesCapabilities, Request> capabilityRequestMap = new LinkedHashMap<SonyHeadphonesCapabilities, Request>() { // from class: id.icapps.savera.service.devices.sony.headphones.protocol.impl.v1.SonyProtocolImplV1.1
            {
                put(SonyHeadphonesCapabilities.BatterySingle, SonyProtocolImplV1.this.getBattery(BatteryType.SINGLE));
                put(SonyHeadphonesCapabilities.BatteryDual, SonyProtocolImplV1.this.getBattery(BatteryType.DUAL));
                put(SonyHeadphonesCapabilities.BatteryDual2, SonyProtocolImplV1.this.getBattery(BatteryType.DUAL2));
                put(SonyHeadphonesCapabilities.BatteryCase, SonyProtocolImplV1.this.getBattery(BatteryType.CASE));
                put(SonyHeadphonesCapabilities.AmbientSoundControl, SonyProtocolImplV1.this.getAmbientSoundControl());
                put(SonyHeadphonesCapabilities.AmbientSoundControl2, SonyProtocolImplV1.this.getAmbientSoundControl());
                put(SonyHeadphonesCapabilities.AncOptimizer, SonyProtocolImplV1.this.getNoiseCancellingOptimizerState());
                put(SonyHeadphonesCapabilities.AudioUpsampling, SonyProtocolImplV1.this.getAudioUpsampling());
                put(SonyHeadphonesCapabilities.ButtonModesLeftRight, SonyProtocolImplV1.this.getButtonModes());
                put(SonyHeadphonesCapabilities.VoiceNotifications, SonyProtocolImplV1.this.getVoiceNotifications());
                put(SonyHeadphonesCapabilities.AutomaticPowerOffWhenTakenOff, SonyProtocolImplV1.this.getAutomaticPowerOff());
                put(SonyHeadphonesCapabilities.AutomaticPowerOffByTime, SonyProtocolImplV1.this.getAutomaticPowerOff());
                put(SonyHeadphonesCapabilities.TouchSensorSingle, SonyProtocolImplV1.this.getTouchSensor());
                put(SonyHeadphonesCapabilities.EqualizerSimple, SonyProtocolImplV1.this.getEqualizer());
                put(SonyHeadphonesCapabilities.EqualizerWithCustomBands, SonyProtocolImplV1.this.getEqualizer());
                put(SonyHeadphonesCapabilities.SoundPosition, SonyProtocolImplV1.this.getSoundPosition());
                put(SonyHeadphonesCapabilities.SurroundMode, SonyProtocolImplV1.this.getSurroundMode());
                put(SonyHeadphonesCapabilities.SpeakToChatEnabled, SonyProtocolImplV1.this.getSpeakToChatEnabled());
                put(SonyHeadphonesCapabilities.SpeakToChatConfig, SonyProtocolImplV1.this.getSpeakToChatConfig());
                put(SonyHeadphonesCapabilities.PauseWhenTakenOff, SonyProtocolImplV1.this.getPauseWhenTakenOff());
                put(SonyHeadphonesCapabilities.AmbientSoundControlButtonMode, SonyProtocolImplV1.this.getAmbientSoundControlButtonMode());
                put(SonyHeadphonesCapabilities.QuickAccess, SonyProtocolImplV1.this.getQuickAccess());
                put(SonyHeadphonesCapabilities.Volume, SonyProtocolImplV1.this.getVolume());
                put(SonyHeadphonesCapabilities.AdaptiveVolumeControl, SonyProtocolImplV1.this.getAdaptiveVolumeControl());
                put(SonyHeadphonesCapabilities.WideAreaTap, SonyProtocolImplV1.this.getWideAreaTap());
            }
        };
        for (Map.Entry<SonyHeadphonesCapabilities, Request> capabilityEntry : capabilityRequestMap.entrySet()) {
            if (coordinator.supports(capabilityEntry.getKey())) {
                capabilityRequests.add(capabilityEntry.getValue());
            }
        }
        capabilityRequests.removeAll(Collections.singleton(null));
        return Collections.singletonList(new SonyHeadphonesEnqueueRequestEvent(capabilityRequests));
    }

    public List<? extends GBDeviceEvent> handleAmbientSoundControl(byte[] payload) {
        if (payload.length != 8) {
            LOG.warn("Unexpected payload length {}", Integer.valueOf(payload.length));
            return Collections.emptyList();
        }
        AmbientSoundControl.Mode mode = null;
        if (payload[2] == 0) {
            mode = AmbientSoundControl.Mode.OFF;
        } else if (payload[2] == 1) {
            if (payload[3] != 0) {
                if (payload[3] == 2) {
                    if (payload[4] == 0) {
                        mode = AmbientSoundControl.Mode.AMBIENT_SOUND;
                    } else if (payload[4] != 1) {
                        if (payload[4] == 2) {
                            mode = AmbientSoundControl.Mode.NOISE_CANCELLING;
                        }
                    } else {
                        mode = AmbientSoundControl.Mode.WIND_NOISE_REDUCTION;
                    }
                }
            } else if (payload[4] == 0) {
                mode = AmbientSoundControl.Mode.AMBIENT_SOUND;
            } else if (payload[4] == 1) {
                mode = AmbientSoundControl.Mode.NOISE_CANCELLING;
            }
        }
        if (mode == null) {
            LOG.warn("Unable to determine ambient sound control mode from {}", C2505GB.hexdump(payload));
            return Collections.emptyList();
        }
        Boolean focusOnVoice = booleanFromByte(payload[6]);
        if (focusOnVoice == null) {
            LOG.warn("Unknown focus on voice mode {}", String.format("%02x", Byte.valueOf(payload[6])));
            return Collections.emptyList();
        }
        int ambientSound = payload[7];
        if (ambientSound < 0 || ambientSound > 20) {
            LOG.warn("Ambient sound level {} is out of range", String.format("%02x", Byte.valueOf(payload[7])));
            return Collections.emptyList();
        }
        AmbientSoundControl ambientSoundControl = new AmbientSoundControl(mode, focusOnVoice.booleanValue(), ambientSound);
        LOG.debug("Ambient sound control: {}", ambientSoundControl);
        GBDeviceEventUpdatePreferences eventUpdatePreferences = new GBDeviceEventUpdatePreferences().withPreferences(ambientSoundControl.toPreferences());
        return Collections.singletonList(eventUpdatePreferences);
    }

    public List<? extends GBDeviceEvent> handleVolume(byte[] payload) {
        if (payload.length != 4) {
            LOG.warn("Unexpected payload length {}", Integer.valueOf(payload.length));
            return Collections.emptyList();
        }
        if (payload[1] != 1) {
            LOG.warn("Unexpected byte at position 1 for volume: {}", Byte.valueOf(payload[1]));
            return Collections.emptyList();
        }
        if (payload[2] != 32) {
            LOG.warn("Unexpected byte at position 2 for volume: {}", Byte.valueOf(payload[1]));
            return Collections.emptyList();
        }
        int volume = payload[3];
        if (volume < 0 || volume > 30) {
            LOG.warn("Volume {} is out of range", String.format("%02x", Byte.valueOf(payload[3])));
            return Collections.emptyList();
        }
        LOG.debug("Volume: {}", Integer.valueOf(volume));
        GBDeviceEventUpdatePreferences eventUpdatePreferences = new GBDeviceEventUpdatePreferences().withPreference(DeviceSettingsPreferenceConst.PREF_VOLUME, Integer.valueOf(volume));
        return Collections.singletonList(eventUpdatePreferences);
    }

    public List<? extends GBDeviceEvent> handleNoiseCancellingOptimizerStatus(byte[] payload) {
        if (payload.length != 4) {
            LOG.warn("Unexpected payload length {}", Integer.valueOf(payload.length));
            return Collections.emptyList();
        }
        NoiseCancellingOptimizerStatus status = NoiseCancellingOptimizerStatus.fromCode(payload[3]);
        if (status == null) {
            LOG.warn("Unable to determine noise cancelling opptimizer status from {}", C2505GB.hexdump(payload));
            return Collections.emptyList();
        }
        LOG.info("Noise Cancelling Optimizer status: {}", status);
        GBDeviceEventUpdatePreferences event = new GBDeviceEventUpdatePreferences().withPreference(DeviceSettingsPreferenceConst.PREF_SONY_NOISE_OPTIMIZER_STATUS, status.name().toLowerCase(Locale.ROOT));
        return Collections.singletonList(event);
    }

    public List<? extends GBDeviceEvent> handleNoiseCancellingOptimizerState(byte[] payload) {
        if (payload.length != 6) {
            LOG.warn("Unexpected payload length {}", Integer.valueOf(payload.length));
            return Collections.emptyList();
        }
        float pressure = payload[5] / 10.0f;
        if (pressure <= 0.0f || pressure > 1.0f) {
            LOG.warn("Invalid Noise Cancelling Optimizer pressure: {} atm, ignoring", Float.valueOf(pressure));
            return Collections.emptyList();
        }
        LOG.info("Noise Cancelling Optimizer pressure: {} atm", Float.valueOf(pressure));
        GBDeviceEventUpdatePreferences event = new GBDeviceEventUpdatePreferences().withPreference(DeviceSettingsPreferenceConst.PREF_SONY_NOISE_OPTIMIZER_STATE_PRESSURE, String.format(Locale.getDefault(), "%.2f atm", Float.valueOf(pressure)));
        return Collections.singletonList(event);
    }

    public List<? extends GBDeviceEvent> handleAudioUpsampling(byte[] payload) {
        if (payload.length != 4) {
            LOG.warn("Unexpected payload length {}", Integer.valueOf(payload.length));
            return Collections.emptyList();
        }
        Boolean enabled = booleanFromByte(payload[3]);
        if (enabled == null) {
            LOG.warn("Unknown audio upsampling code {}", String.format("%02x", Byte.valueOf(payload[3])));
            return Collections.emptyList();
        }
        LOG.debug("Audio Upsampling: {}", enabled);
        GBDeviceEventUpdatePreferences event = new GBDeviceEventUpdatePreferences().withPreferences(new AudioUpsampling(enabled.booleanValue()).toPreferences());
        return Collections.singletonList(event);
    }

    public List<? extends GBDeviceEvent> handleAutomaticPowerOff(byte[] payload) {
        if (payload.length != 5) {
            LOG.warn("Unexpected payload length {}", Integer.valueOf(payload.length));
            return Collections.emptyList();
        }
        if (payload[1] != 4) {
            LOG.warn("Not automatic power off config, ignoring");
            return Collections.emptyList();
        }
        AutomaticPowerOff mode = AutomaticPowerOff.fromCode(payload[3], payload[4]);
        if (mode == null) {
            LOG.warn("Unknown automatic power off codes {}", String.format("%02x %02x", Byte.valueOf(payload[3]), Byte.valueOf(payload[4])));
            return Collections.emptyList();
        }
        LOG.debug("Automatic Power Off: {}", mode);
        GBDeviceEventUpdatePreferences event = new GBDeviceEventUpdatePreferences().withPreferences(mode.toPreferences());
        return Collections.singletonList(event);
    }

    public List<? extends GBDeviceEvent> handleSpeakToChatEnabled(byte[] payload) {
        if (payload.length != 4) {
            LOG.warn("Unexpected payload length {}", Integer.valueOf(payload.length));
            return Collections.emptyList();
        }
        if (payload[2] != 1) {
            LOG.warn("Not speak to chat enabled, ignoring");
            return Collections.emptyList();
        }
        Boolean enabled = booleanFromByte(payload[3]);
        if (enabled == null) {
            LOG.warn("Unknown speak to chat code {}", String.format("%02x", Byte.valueOf(payload[3])));
            return Collections.emptyList();
        }
        LOG.debug("Speak to chat: {}", enabled);
        GBDeviceEventUpdatePreferences event = new GBDeviceEventUpdatePreferences().withPreferences(new SpeakToChatEnabled(enabled.booleanValue()).toPreferences());
        return Collections.singletonList(event);
    }

    public List<? extends GBDeviceEvent> handleButtonModes(byte[] payload) {
        if (payload.length != 5) {
            LOG.warn("Unexpected payload length {}", Integer.valueOf(payload.length));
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

    public List<? extends GBDeviceEvent> handlePauseWhenTakenOff(byte[] payload) {
        if (payload.length != 4) {
            LOG.warn("Unexpected payload length {}", Integer.valueOf(payload.length));
            return Collections.emptyList();
        }
        Boolean enabled = booleanFromByte(payload[3]);
        if (enabled == null) {
            LOG.warn("Unknown pause when taken off code {}", String.format("%02x", Byte.valueOf(payload[3])));
            return Collections.emptyList();
        }
        LOG.debug("Pause when taken off: {}", enabled);
        GBDeviceEventUpdatePreferences event = new GBDeviceEventUpdatePreferences().withPreferences(new PauseWhenTakenOff(enabled.booleanValue()).toPreferences());
        return Collections.singletonList(event);
    }

    public List<? extends GBDeviceEvent> handleBattery(byte[] bArr) {
        BatteryType decodeBatteryType = decodeBatteryType(bArr[1]);
        if (decodeBatteryType == null) {
            LOG.warn("Unknown battery type code {}", String.format("%02x", Byte.valueOf(bArr[1])));
            return Collections.emptyList();
        }
        ArrayList arrayList = new ArrayList();
        if (BatteryType.SINGLE.equals(decodeBatteryType) || BatteryType.CASE.equals(decodeBatteryType)) {
            LOG.debug("Battery Level: {}: {}", decodeBatteryType, Byte.valueOf(bArr[2]));
            GBDeviceEventBatteryInfo gBDeviceEventBatteryInfo = new GBDeviceEventBatteryInfo();
            gBDeviceEventBatteryInfo.batteryIndex = 0;
            gBDeviceEventBatteryInfo.level = bArr[2];
            gBDeviceEventBatteryInfo.state = bArr[3] == 1 ? BatteryState.BATTERY_CHARGING : BatteryState.BATTERY_NORMAL;
            arrayList.add(gBDeviceEventBatteryInfo);
        } else if (BatteryType.DUAL.equals(decodeBatteryType) || BatteryType.DUAL2.equals(decodeBatteryType)) {
            LOG.debug("Battery Level: {}: L: {}, R: {}", decodeBatteryType, Byte.valueOf(bArr[2]), Byte.valueOf(bArr[4]));
            boolean supports = getCoordinator().supports(SonyHeadphonesCapabilities.BatteryCase);
            if (bArr[2] != 0) {
                GBDeviceEventBatteryInfo gBDeviceEventBatteryInfo2 = new GBDeviceEventBatteryInfo();
                gBDeviceEventBatteryInfo2.batteryIndex = supports ? 1 : 0;
                gBDeviceEventBatteryInfo2.level = bArr[2];
                gBDeviceEventBatteryInfo2.state = bArr[3] == 1 ? BatteryState.BATTERY_CHARGING : BatteryState.BATTERY_NORMAL;
                arrayList.add(gBDeviceEventBatteryInfo2);
            }
            if (bArr[4] != 0) {
                GBDeviceEventBatteryInfo gBDeviceEventBatteryInfo3 = new GBDeviceEventBatteryInfo();
                gBDeviceEventBatteryInfo3.batteryIndex = supports ? 2 : 1;
                gBDeviceEventBatteryInfo3.level = bArr[4];
                gBDeviceEventBatteryInfo3.state = bArr[5] == 1 ? BatteryState.BATTERY_CHARGING : BatteryState.BATTERY_NORMAL;
                arrayList.add(gBDeviceEventBatteryInfo3);
            }
        }
        return arrayList;
    }

    public List<? extends GBDeviceEvent> handleAudioCodec(byte[] payload) {
        if (payload.length != 3) {
            LOG.warn("Unexpected payload length {}", Integer.valueOf(payload.length));
            return Collections.emptyList();
        }
        if (payload[1] != 0) {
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

    public List<? extends GBDeviceEvent> handleEqualizer(byte[] payload) {
        if (payload.length != 10) {
            LOG.warn("Unexpected payload length {}", Integer.valueOf(payload.length));
            return Collections.emptyList();
        }
        EqualizerPreset mode = EqualizerPreset.fromCode(payload[2]);
        if (mode == null) {
            LOG.warn("Unknown equalizer preset code {}", String.format("%02x", Byte.valueOf(payload[2])));
            return Collections.emptyList();
        }
        LOG.debug("Equalizer Preset: {}", mode);
        int clearBass = payload[4] - 10;
        List<Integer> bands = new ArrayList<>(5);
        for (int i = 0; i < 5; i++) {
            bands.add(Integer.valueOf(payload[i + 5] - 10));
        }
        EqualizerCustomBands customBands = new EqualizerCustomBands(bands, clearBass);
        LOG.info("Equalizer Custom Bands: {}", customBands);
        GBDeviceEventUpdatePreferences event = new GBDeviceEventUpdatePreferences().withPreferences(mode.toPreferences()).withPreferences(customBands.toPreferences());
        return Collections.singletonList(event);
    }

    public List<? extends GBDeviceEvent> handleFirmwareVersion(byte[] payload) {
        Pattern VERSION_REGEX = Pattern.compile("^[0-9.\\-a-zA-Z_]+$");
        if (payload[1] != 2) {
            LOG.warn("Not firmware version, ignoring");
            return Collections.emptyList();
        }
        if (payload.length < 4) {
            LOG.warn("Unexpected payload length {}", Integer.valueOf(payload.length));
            return Collections.emptyList();
        }
        String firmwareVersion = new String(Arrays.copyOfRange(payload, 3, payload.length));
        int expectedLength = payload[2] & 255;
        if (firmwareVersion.length() != expectedLength) {
            LOG.warn("Unexpected firmware version length {}, expected {}", Integer.valueOf(firmwareVersion.length()), Integer.valueOf(expectedLength));
            return Collections.emptyList();
        }
        if (!VERSION_REGEX.matcher(firmwareVersion).find()) {
            LOG.warn("Unexpected characters in version '{}'", firmwareVersion);
            return Collections.emptyList();
        }
        LOG.debug("Firmware Version: {}", firmwareVersion);
        GBDeviceEventVersionInfo gbDeviceEventVersionInfo = new GBDeviceEventVersionInfo();
        gbDeviceEventVersionInfo.fwVersion = firmwareVersion;
        return Collections.singletonList(gbDeviceEventVersionInfo);
    }

    public List<? extends GBDeviceEvent> handleJson(byte[] payload) {
        if (payload.length < 4) {
            LOG.warn("Unexpected payload length {}", Integer.valueOf(payload.length));
            return Collections.emptyList();
        }
        String jsonString = new String(Arrays.copyOfRange(payload, 4, payload.length));
        LOG.debug("Got json: {}", jsonString);
        return Collections.emptyList();
    }

    public List<? extends GBDeviceEvent> handleAutomaticPowerOffButtonMode(byte[] payload) {
        switch (payload[1]) {
            case 3:
                return handlePauseWhenTakenOff(payload);
            case 4:
                return handleAutomaticPowerOff(payload);
            case 5:
                return handleSpeakToChatEnabled(payload);
            case 6:
                return handleButtonModes(payload);
            default:
                return Collections.emptyList();
        }
    }

    public List<? extends GBDeviceEvent> handleVirtualSound(byte[] payload) {
        if (payload.length != 3) {
            LOG.warn("Unexpected payload length {}", Integer.valueOf(payload.length));
            return Collections.emptyList();
        }
        VirtualSoundParam virtualSoundParam = VirtualSoundParam.fromCode(payload[1]);
        if (virtualSoundParam == null) {
            LOG.warn("Unknown payload subtype code {}", String.format("%02x", Byte.valueOf(payload[1])));
            return Collections.emptyList();
        }
        switch (virtualSoundParam) {
            case SURROUND_MODE:
                return handleSurroundMode(payload);
            case SOUND_POSITION:
                return handleSoundPosition(payload);
            default:
                return Collections.emptyList();
        }
    }

    public List<? extends GBDeviceEvent> handleSoundPosition(byte[] payload) {
        if (payload.length != 3) {
            LOG.warn("Unexpected payload length {}", Integer.valueOf(payload.length));
            return Collections.emptyList();
        }
        SoundPosition mode = null;
        SoundPosition[] values = SoundPosition.values();
        int length = values.length;
        int i = 0;
        while (true) {
            if (i >= length) {
                break;
            }
            SoundPosition value = values[i];
            if (value.getCode() != payload[2]) {
                i++;
            } else {
                mode = value;
                break;
            }
        }
        if (mode == null) {
            LOG.warn("Unknown sound position code {}", String.format("%02x", Byte.valueOf(payload[2])));
            return Collections.emptyList();
        }
        LOG.debug("Sound Position: {}", mode);
        GBDeviceEventUpdatePreferences event = new GBDeviceEventUpdatePreferences().withPreferences(mode.toPreferences());
        return Collections.singletonList(event);
    }

    public List<? extends GBDeviceEvent> handleSurroundMode(byte[] payload) {
        if (payload.length != 3) {
            LOG.warn("Unexpected payload length {}", Integer.valueOf(payload.length));
            return Collections.emptyList();
        }
        SurroundMode mode = null;
        SurroundMode[] values = SurroundMode.values();
        int length = values.length;
        int i = 0;
        while (true) {
            if (i >= length) {
                break;
            }
            SurroundMode value = values[i];
            if (value.getCode() != payload[2]) {
                i++;
            } else {
                mode = value;
                break;
            }
        }
        if (mode == null) {
            LOG.warn("Unknown surround mode code {}", String.format("%02x", Byte.valueOf(payload[2])));
            return Collections.emptyList();
        }
        LOG.debug("Surround Mode: {}", mode);
        GBDeviceEventUpdatePreferences event = new GBDeviceEventUpdatePreferences().withPreferences(mode.toPreferences());
        return Collections.singletonList(event);
    }

    public List<? extends GBDeviceEvent> handleTouchSensor(byte[] payload) {
        boolean enabled;
        if (payload.length != 4) {
            LOG.warn("Unexpected payload length {}", Integer.valueOf(payload.length));
            return Collections.emptyList();
        }
        switch (payload[3]) {
            case 0:
                enabled = false;
                break;
            case 1:
                enabled = true;
                break;
            default:
                LOG.warn("Unknown touch sensor code {}", String.format("%02x", Byte.valueOf(payload[3])));
                return Collections.emptyList();
        }
        LOG.debug("Touch Sensor: {}", Boolean.valueOf(enabled));
        GBDeviceEventUpdatePreferences event = new GBDeviceEventUpdatePreferences().withPreferences(new TouchSensor(enabled).toPreferences());
        return Collections.singletonList(event);
    }

    public List<? extends GBDeviceEvent> handleSpeakToChatConfig(byte[] payload) {
        if (payload.length != 6) {
            LOG.warn("Unexpected payload length {}", Integer.valueOf(payload.length));
            return Collections.emptyList();
        }
        if (payload[1] != 5) {
            LOG.warn("Not speak to chat config, ignoring");
            return Collections.emptyList();
        }
        SpeakToChatConfig.Sensitivity sensitivity = SpeakToChatConfig.Sensitivity.fromCode(payload[3]);
        if (sensitivity == null) {
            LOG.warn("Unknown sensitivity code {}", String.format("%02x", Byte.valueOf(payload[3])));
            return Collections.emptyList();
        }
        Boolean focusOnVoice = booleanFromByte(payload[4]);
        if (focusOnVoice == null) {
            LOG.warn("Unknown focus on voice code {}", String.format("%02x", Byte.valueOf(payload[3])));
            return Collections.emptyList();
        }
        SpeakToChatConfig.Timeout timeout = SpeakToChatConfig.Timeout.fromCode(payload[5]);
        if (timeout == null) {
            LOG.warn("Unknown timeout code {}", String.format("%02x", Byte.valueOf(payload[3])));
            return Collections.emptyList();
        }
        SpeakToChatConfig speakToChatConfig = new SpeakToChatConfig(focusOnVoice.booleanValue(), sensitivity, timeout);
        LOG.debug("Speak to chat config: {}", speakToChatConfig);
        GBDeviceEventUpdatePreferences event = new GBDeviceEventUpdatePreferences().withPreferences(speakToChatConfig.toPreferences());
        return Collections.singletonList(event);
    }

    public List<? extends GBDeviceEvent> handleVoiceNotifications(byte[] payload) {
        boolean enabled;
        if (payload.length != 4) {
            LOG.warn("Unexpected payload length {}", Integer.valueOf(payload.length));
            return Collections.emptyList();
        }
        switch (payload[3]) {
            case 0:
                enabled = false;
                break;
            case 1:
                enabled = true;
                break;
            default:
                LOG.warn("Unknown voice notifications code {}", String.format("%02x", Byte.valueOf(payload[3])));
                return Collections.emptyList();
        }
        LOG.debug("Voice Notifications: {}", Boolean.valueOf(enabled));
        GBDeviceEventUpdatePreferences event = new GBDeviceEventUpdatePreferences().withPreferences(new VoiceNotifications(enabled).toPreferences());
        return Collections.singletonList(event);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static Boolean booleanFromByte(byte b) {
        switch (b) {
            case 0:
                return false;
            case 1:
                return true;
            default:
                return null;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean supportsWindNoiseCancelling() {
        SonyHeadphonesCoordinator coordinator = getCoordinator();
        return coordinator.supports(SonyHeadphonesCapabilities.WindNoiseReduction);
    }

    protected BatteryType decodeBatteryType(byte b) {
        switch (b) {
            case 0:
                return BatteryType.SINGLE;
            case 1:
                return BatteryType.DUAL;
            case 2:
                return BatteryType.CASE;
            default:
                return null;
        }
    }

    protected byte encodeBatteryType(BatteryType batteryType) {
        switch (batteryType) {
            case SINGLE:
                return (byte) 0;
            case DUAL:
                return (byte) 1;
            case CASE:
                return (byte) 2;
            default:
                throw new IllegalArgumentException("Unknown battery type " + batteryType);
        }
    }

    protected ButtonModes.Mode decodeButtonMode(byte b) {
        switch (b) {
            case -1:
                return ButtonModes.Mode.OFF;
            case 0:
                return ButtonModes.Mode.AMBIENT_SOUND_CONTROL;
            case 16:
                return ButtonModes.Mode.VOLUME_CONTROL;
            case 32:
                return ButtonModes.Mode.PLAYBACK_CONTROL;
            default:
                return null;
        }
    }

    protected byte encodeButtonMode(ButtonModes.Mode buttonMode) {
        switch (buttonMode) {
            case OFF:
                return (byte) -1;
            case AMBIENT_SOUND_CONTROL:
                return (byte) 0;
            case PLAYBACK_CONTROL:
                return (byte) 32;
            case VOLUME_CONTROL:
                return (byte) 16;
            default:
                throw new IllegalArgumentException("Unknown button mode " + buttonMode);
        }
    }
}
