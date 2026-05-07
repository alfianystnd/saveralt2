package id.icapps.savera.devices.galaxy_buds;

import id.icapps.savera.C1661R;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.BatteryConfig;
import java.util.regex.Pattern;

/* loaded from: classes8.dex */
public class GalaxyBudsDeviceCoordinator extends GalaxyBudsGenericCoordinator {
    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator
    protected Pattern getSupportedDeviceName() {
        return Pattern.compile("Galaxy Buds \\(.*");
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getBatteryCount() {
        return 2;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public BatteryConfig[] getBatteryConfig(GBDevice device) {
        BatteryConfig battery1 = new BatteryConfig(0, C1661R.drawable.ic_galaxy_buds_l, C1661R.string.left_earbud);
        BatteryConfig battery2 = new BatteryConfig(1, C1661R.drawable.ic_galaxy_buds_r, C1661R.string.right_earbud);
        return new BatteryConfig[]{battery1, battery2};
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public int getDeviceNameResource() {
        return C1661R.string.devicetype_galaxybuds;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int[] getSupportedDeviceSpecificSettings(GBDevice device) {
        return new int[]{C1661R.xml.devicesettings_galaxy_buds};
    }
}
