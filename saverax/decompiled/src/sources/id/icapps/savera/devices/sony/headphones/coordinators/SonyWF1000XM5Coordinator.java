package id.icapps.savera.devices.sony.headphones.coordinators;

import id.icapps.savera.R;
import id.icapps.savera.devices.sony.headphones.SonyHeadphonesCapabilities;
import id.icapps.savera.devices.sony.headphones.SonyHeadphonesCoordinator;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.BatteryConfig;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

/* loaded from: classes5.dex */
public class SonyWF1000XM5Coordinator extends SonyHeadphonesCoordinator {
    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator
    protected Pattern getSupportedDeviceName() {
        return Pattern.compile(".*WF-1000XM5.*");
    }

    @Override // id.icapps.savera.devices.sony.headphones.SonyHeadphonesCoordinator, id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public BatteryConfig[] getBatteryConfig(GBDevice device) {
        BatteryConfig battery1 = new BatteryConfig(0, R.drawable.ic_tws_case, R.string.battery_case);
        BatteryConfig battery2 = new BatteryConfig(1, R.drawable.ic_galaxy_buds_l, R.string.left_earbud);
        BatteryConfig battery3 = new BatteryConfig(2, R.drawable.ic_galaxy_buds_r, R.string.right_earbud);
        return new BatteryConfig[]{battery1, battery2, battery3};
    }

    @Override // id.icapps.savera.devices.sony.headphones.SonyHeadphonesCoordinator
    public List<SonyHeadphonesCapabilities> getCapabilities() {
        return Arrays.asList(SonyHeadphonesCapabilities.BatteryDual, SonyHeadphonesCapabilities.BatteryCase, SonyHeadphonesCapabilities.AmbientSoundControl, SonyHeadphonesCapabilities.WindNoiseReduction, SonyHeadphonesCapabilities.EqualizerSimple, SonyHeadphonesCapabilities.AudioUpsampling, SonyHeadphonesCapabilities.ButtonModesLeftRight, SonyHeadphonesCapabilities.PauseWhenTakenOff, SonyHeadphonesCapabilities.AutomaticPowerOffWhenTakenOff);
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public int getDeviceNameResource() {
        return R.string.devicetype_sony_wf_1000xm5;
    }

    @Override // id.icapps.savera.devices.sony.headphones.SonyHeadphonesCoordinator, id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getDefaultIconResource() {
        return R.drawable.ic_device_galaxy_buds;
    }

    @Override // id.icapps.savera.devices.sony.headphones.SonyHeadphonesCoordinator, id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getDisabledIconResource() {
        return R.drawable.ic_device_galaxy_buds_disabled;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean isExperimental() {
        return true;
    }
}
