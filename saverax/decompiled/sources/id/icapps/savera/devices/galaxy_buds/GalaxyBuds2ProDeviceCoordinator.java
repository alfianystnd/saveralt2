package id.icapps.savera.devices.galaxy_buds;

import id.icapps.savera.C1661R;
import id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsCustomizer;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.BatteryConfig;
import java.util.regex.Pattern;

/* loaded from: classes8.dex */
public class GalaxyBuds2ProDeviceCoordinator extends GalaxyBudsGenericCoordinator {
    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator
    protected Pattern getSupportedDeviceName() {
        return Pattern.compile("^(Galaxy )?Buds2 Pro.*");
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public DeviceSpecificSettingsCustomizer getDeviceSpecificSettingsCustomizer(GBDevice device) {
        return new GalaxyBudsSettingsCustomizer(device);
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getBatteryCount() {
        return 3;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public BatteryConfig[] getBatteryConfig(GBDevice device) {
        BatteryConfig battery1 = new BatteryConfig(0, C1661R.drawable.ic_buds_pro_case, C1661R.string.battery_case);
        BatteryConfig battery2 = new BatteryConfig(1, C1661R.drawable.ic_buds_pro_left, C1661R.string.left_earbud);
        BatteryConfig battery3 = new BatteryConfig(2, C1661R.drawable.ic_buds_pro_right, C1661R.string.right_earbud);
        return new BatteryConfig[]{battery1, battery2, battery3};
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int[] getSupportedDeviceSpecificSettings(GBDevice device) {
        return new int[]{C1661R.xml.devicesettings_galaxy_buds_2_pro};
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public int getDeviceNameResource() {
        return C1661R.string.devicetype_galaxybuds_2_pro;
    }

    @Override // id.icapps.savera.devices.galaxy_buds.GalaxyBudsGenericCoordinator, id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getDefaultIconResource() {
        return C1661R.drawable.ic_device_galaxy_buds_pro;
    }

    @Override // id.icapps.savera.devices.galaxy_buds.GalaxyBudsGenericCoordinator, id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getDisabledIconResource() {
        return C1661R.drawable.ic_device_galaxy_buds_pro_disabled;
    }
}
