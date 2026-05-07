package id.icapps.savera.service.devices.sony.headphones.protocol.impl;

import id.icapps.savera.deviceevents.GBDeviceEvent;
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
import id.icapps.savera.service.devices.sony.headphones.protocol.MessageType;
import id.icapps.savera.service.devices.sony.headphones.protocol.Request;
import id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.params.BatteryType;
import java.util.List;

/* loaded from: classes4.dex */
public abstract class AbstractSonyProtocolImpl {
    private final GBDevice device;

    public abstract Request getAdaptiveVolumeControl();

    public abstract Request getAmbientSoundControl();

    public abstract Request getAmbientSoundControlButtonMode();

    public abstract Request getAudioCodec();

    public abstract Request getAudioUpsampling();

    public abstract Request getAutomaticPowerOff();

    public abstract Request getBattery(BatteryType batteryType);

    public abstract Request getButtonModes();

    public abstract Request getEqualizer();

    public abstract Request getFirmwareVersion();

    public abstract Request getNoiseCancellingOptimizerState();

    public abstract Request getPauseWhenTakenOff();

    public abstract Request getQuickAccess();

    public abstract Request getSoundPosition();

    public abstract Request getSpeakToChatConfig();

    public abstract Request getSpeakToChatEnabled();

    public abstract Request getSurroundMode();

    public abstract Request getTouchSensor();

    public abstract Request getVoiceNotifications();

    public abstract Request getVolume();

    public abstract Request getWideAreaTap();

    public abstract List<? extends GBDeviceEvent> handlePayload(MessageType messageType, byte[] bArr);

    public abstract Request powerOff();

    public abstract Request setAdaptiveVolumeControl(AdaptiveVolumeControl adaptiveVolumeControl);

    public abstract Request setAmbientSoundControl(AmbientSoundControl ambientSoundControl);

    public abstract Request setAmbientSoundControlButtonMode(AmbientSoundControlButtonMode ambientSoundControlButtonMode);

    public abstract Request setAudioUpsampling(AudioUpsampling audioUpsampling);

    public abstract Request setAutomaticPowerOff(AutomaticPowerOff automaticPowerOff);

    public abstract Request setButtonModes(ButtonModes buttonModes);

    public abstract Request setEqualizerCustomBands(EqualizerCustomBands equalizerCustomBands);

    public abstract Request setEqualizerPreset(EqualizerPreset equalizerPreset);

    public abstract Request setPauseWhenTakenOff(PauseWhenTakenOff pauseWhenTakenOff);

    public abstract Request setQuickAccess(QuickAccess quickAccess);

    public abstract Request setSoundPosition(SoundPosition soundPosition);

    public abstract Request setSpeakToChatConfig(SpeakToChatConfig speakToChatConfig);

    public abstract Request setSpeakToChatEnabled(SpeakToChatEnabled speakToChatEnabled);

    public abstract Request setSurroundMode(SurroundMode surroundMode);

    public abstract Request setTouchSensor(TouchSensor touchSensor);

    public abstract Request setVoiceNotifications(VoiceNotifications voiceNotifications);

    public abstract Request setVolume(int i);

    public abstract Request setWideAreaTap(WideAreaTap wideAreaTap);

    public abstract Request startNoiseCancellingOptimizer(boolean z);

    public AbstractSonyProtocolImpl(GBDevice device) {
        this.device = device;
    }

    protected GBDevice getDevice() {
        return this.device;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public SonyHeadphonesCoordinator getCoordinator() {
        return (SonyHeadphonesCoordinator) getDevice().getDeviceCoordinator();
    }
}
