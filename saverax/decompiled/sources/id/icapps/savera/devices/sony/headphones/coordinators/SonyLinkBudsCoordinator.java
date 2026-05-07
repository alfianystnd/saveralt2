package id.icapps.savera.devices.sony.headphones.coordinators;

import id.icapps.savera.C1661R;
import id.icapps.savera.devices.sony.headphones.SonyHeadphonesCapabilities;
import id.icapps.savera.devices.sony.headphones.SonyHeadphonesCoordinator;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

/* loaded from: classes5.dex */
public class SonyLinkBudsCoordinator extends SonyHeadphonesCoordinator {
    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator
    protected Pattern getSupportedDeviceName() {
        return Pattern.compile("^LinkBuds$");
    }

    @Override // id.icapps.savera.devices.sony.headphones.SonyHeadphonesCoordinator
    public List<SonyHeadphonesCapabilities> getCapabilities() {
        return Arrays.asList(SonyHeadphonesCapabilities.BatteryDual, SonyHeadphonesCapabilities.BatteryCase, SonyHeadphonesCapabilities.SpeakToChatEnabled, SonyHeadphonesCapabilities.SpeakToChatConfig, SonyHeadphonesCapabilities.AdaptiveVolumeControl, SonyHeadphonesCapabilities.EqualizerWithCustomBands, SonyHeadphonesCapabilities.AudioUpsampling, SonyHeadphonesCapabilities.ButtonModesLeftRight, SonyHeadphonesCapabilities.PauseWhenTakenOff, SonyHeadphonesCapabilities.AutomaticPowerOffWhenTakenOff, SonyHeadphonesCapabilities.WideAreaTap, SonyHeadphonesCapabilities.VoiceNotifications);
    }

    @Override // id.icapps.savera.devices.sony.headphones.SonyHeadphonesCoordinator
    public boolean preferServiceV2() {
        return true;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public int getDeviceNameResource() {
        return C1661R.string.devicetype_sony_linkbuds;
    }

    @Override // id.icapps.savera.devices.sony.headphones.SonyHeadphonesCoordinator, id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getDefaultIconResource() {
        return C1661R.drawable.ic_device_galaxy_buds;
    }

    @Override // id.icapps.savera.devices.sony.headphones.SonyHeadphonesCoordinator, id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getDisabledIconResource() {
        return C1661R.drawable.ic_device_galaxy_buds_disabled;
    }
}
