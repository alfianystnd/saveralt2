package id.icapps.savera.devices.sony.headphones.coordinators;

import id.icapps.savera.C1661R;
import id.icapps.savera.devices.sony.headphones.SonyHeadphonesCapabilities;
import id.icapps.savera.devices.sony.headphones.SonyHeadphonesCoordinator;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

/* loaded from: classes5.dex */
public class SonyWISP600NCoordinator extends SonyHeadphonesCoordinator {
    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator
    protected Pattern getSupportedDeviceName() {
        return Pattern.compile(".*WI-SP600N.*");
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public int getDeviceNameResource() {
        return C1661R.string.devicetype_sony_wi_sp600n;
    }

    @Override // id.icapps.savera.devices.sony.headphones.SonyHeadphonesCoordinator
    public List<SonyHeadphonesCapabilities> getCapabilities() {
        return Arrays.asList(SonyHeadphonesCapabilities.BatterySingle, SonyHeadphonesCapabilities.AmbientSoundControl, SonyHeadphonesCapabilities.WindNoiseReduction, SonyHeadphonesCapabilities.EqualizerWithCustomBands, SonyHeadphonesCapabilities.SoundPosition, SonyHeadphonesCapabilities.SurroundMode, SonyHeadphonesCapabilities.PowerOffFromPhone, SonyHeadphonesCapabilities.AutomaticPowerOffByTime, SonyHeadphonesCapabilities.VoiceNotifications, SonyHeadphonesCapabilities.Volume);
    }
}
