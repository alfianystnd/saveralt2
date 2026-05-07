package id.icapps.savera.devices.sony.headphones.coordinators;

import id.icapps.savera.C1661R;
import id.icapps.savera.devices.sony.headphones.SonyHeadphonesCapabilities;
import id.icapps.savera.devices.sony.headphones.SonyHeadphonesCoordinator;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.BatteryConfig;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

/* loaded from: classes5.dex */
public class SonyWFSP800NCoordinator extends SonyHeadphonesCoordinator {
    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator
    protected Pattern getSupportedDeviceName() {
        return Pattern.compile(".*WF-SP800N.*");
    }

    @Override // id.icapps.savera.devices.sony.headphones.SonyHeadphonesCoordinator, id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public BatteryConfig[] getBatteryConfig(GBDevice device) {
        BatteryConfig battery1 = new BatteryConfig(0, C1661R.drawable.ic_sony_wf_800n_case, C1661R.string.battery_case);
        BatteryConfig battery2 = new BatteryConfig(1, C1661R.drawable.ic_sony_wf_800n_left, C1661R.string.left_earbud);
        BatteryConfig battery3 = new BatteryConfig(2, C1661R.drawable.ic_sony_wf_800n_right, C1661R.string.right_earbud);
        return new BatteryConfig[]{battery1, battery2, battery3};
    }

    @Override // id.icapps.savera.devices.sony.headphones.SonyHeadphonesCoordinator
    public List<SonyHeadphonesCapabilities> getCapabilities() {
        return Arrays.asList(SonyHeadphonesCapabilities.BatteryDual, SonyHeadphonesCapabilities.BatteryCase, SonyHeadphonesCapabilities.PowerOffFromPhone, SonyHeadphonesCapabilities.AmbientSoundControl, SonyHeadphonesCapabilities.EqualizerWithCustomBands, SonyHeadphonesCapabilities.ButtonModesLeftRight, SonyHeadphonesCapabilities.PauseWhenTakenOff, SonyHeadphonesCapabilities.AutomaticPowerOffWhenTakenOff, SonyHeadphonesCapabilities.VoiceNotifications, SonyHeadphonesCapabilities.Volume);
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public int getDeviceNameResource() {
        return C1661R.string.devicetype_sony_wf_sp800n;
    }

    @Override // id.icapps.savera.devices.sony.headphones.SonyHeadphonesCoordinator, id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getDefaultIconResource() {
        return C1661R.drawable.ic_device_sony_wf_800n;
    }

    @Override // id.icapps.savera.devices.sony.headphones.SonyHeadphonesCoordinator, id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getDisabledIconResource() {
        return C1661R.drawable.ic_device_sony_wf_800n_disabled;
    }
}
