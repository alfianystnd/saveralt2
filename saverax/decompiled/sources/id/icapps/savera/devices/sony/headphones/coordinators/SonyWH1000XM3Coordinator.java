package id.icapps.savera.devices.sony.headphones.coordinators;

import id.icapps.savera.C1661R;
import id.icapps.savera.devices.sony.headphones.SonyHeadphonesCapabilities;
import id.icapps.savera.devices.sony.headphones.SonyHeadphonesCoordinator;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

/* loaded from: classes5.dex */
public class SonyWH1000XM3Coordinator extends SonyHeadphonesCoordinator {
    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator
    protected Pattern getSupportedDeviceName() {
        return Pattern.compile(".*WH-1000XM3.*");
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public int getDeviceNameResource() {
        return C1661R.string.devicetype_sony_wh_1000xm3;
    }

    @Override // id.icapps.savera.devices.sony.headphones.SonyHeadphonesCoordinator
    public List<SonyHeadphonesCapabilities> getCapabilities() {
        return Arrays.asList(SonyHeadphonesCapabilities.BatterySingle, SonyHeadphonesCapabilities.AmbientSoundControl, SonyHeadphonesCapabilities.WindNoiseReduction, SonyHeadphonesCapabilities.AncOptimizer, SonyHeadphonesCapabilities.AudioSettingsOnlyOnSbcCodec, SonyHeadphonesCapabilities.EqualizerWithCustomBands, SonyHeadphonesCapabilities.SoundPosition, SonyHeadphonesCapabilities.SurroundMode, SonyHeadphonesCapabilities.AudioUpsampling, SonyHeadphonesCapabilities.TouchSensorSingle, SonyHeadphonesCapabilities.AutomaticPowerOffByTime, SonyHeadphonesCapabilities.VoiceNotifications, SonyHeadphonesCapabilities.Volume);
    }
}
