package id.icapps.savera.devices.galaxy_buds;

import id.icapps.savera.C1661R;
import id.icapps.savera.activities.devicesettings.DeviceSpecificSettings;
import id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsScreen;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.BatteryConfig;
import java.util.List;
import java.util.regex.Pattern;

/* loaded from: classes8.dex */
public class GalaxyBudsLiveDeviceCoordinator extends GalaxyBudsGenericCoordinator {
    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator
    protected Pattern getSupportedDeviceName() {
        return Pattern.compile("Galaxy Buds Live \\(.*");
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getBatteryCount() {
        return 3;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public BatteryConfig[] getBatteryConfig(GBDevice device) {
        BatteryConfig battery1 = new BatteryConfig(0, C1661R.drawable.ic_tws_case, C1661R.string.battery_case);
        BatteryConfig battery2 = new BatteryConfig(1, C1661R.drawable.ic_galaxy_buds_live_l, C1661R.string.left_earbud);
        BatteryConfig battery3 = new BatteryConfig(2, C1661R.drawable.ic_galaxy_buds_live_r, C1661R.string.right_earbud);
        return new BatteryConfig[]{battery1, battery2, battery3};
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public DeviceSpecificSettings getDeviceSpecificSettings(GBDevice device) {
        DeviceSpecificSettings deviceSpecificSettings = new DeviceSpecificSettings();
        List<Integer> audio = deviceSpecificSettings.addRootScreen(DeviceSpecificSettingsScreen.AUDIO);
        audio.add(Integer.valueOf(C1661R.xml.devicesettings_galaxy_buds_live));
        List<Integer> callsAndNotif = deviceSpecificSettings.addRootScreen(DeviceSpecificSettingsScreen.CALLS_AND_NOTIFICATIONS);
        callsAndNotif.add(Integer.valueOf(C1661R.xml.devicesettings_headphones));
        return deviceSpecificSettings;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public int getDeviceNameResource() {
        return C1661R.string.devicetype_galaxybuds_live;
    }

    @Override // id.icapps.savera.devices.galaxy_buds.GalaxyBudsGenericCoordinator, id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getDefaultIconResource() {
        return C1661R.drawable.ic_device_galaxy_buds_live;
    }

    @Override // id.icapps.savera.devices.galaxy_buds.GalaxyBudsGenericCoordinator, id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getDisabledIconResource() {
        return C1661R.drawable.ic_device_galaxy_buds_live_disabled;
    }
}
