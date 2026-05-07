package id.icapps.savera.devices.lefun;

import id.icapps.savera.R;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.impl.GBDeviceCandidate;

/* loaded from: classes10.dex */
public class BohemicSmartBraceletDeviceCoordinator extends LefunDeviceCoordinator {
    @Override // id.icapps.savera.devices.lefun.LefunDeviceCoordinator, id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supports(GBDeviceCandidate candidate) {
        return ".bohemic".equals(candidate.getName());
    }

    @Override // id.icapps.savera.devices.lefun.LefunDeviceCoordinator, id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int[] getSupportedDeviceSpecificSettings(GBDevice device) {
        return new int[]{R.xml.devicesettings_liftwrist_display_noshed, R.xml.devicesettings_timeformat, R.xml.devicesettings_inactivity, R.xml.devicesettings_hydration_reminder, R.xml.devicesettings_lefun_interface_language, R.xml.devicesettings_transliteration};
    }

    @Override // id.icapps.savera.devices.lefun.LefunDeviceCoordinator, id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsRealtimeData() {
        return false;
    }

    @Override // id.icapps.savera.devices.lefun.LefunDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getDeviceNameResource() {
        return R.string.devicetype_bohemic_smart_bracelet;
    }

    @Override // id.icapps.savera.devices.lefun.LefunDeviceCoordinator, id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getDefaultIconResource() {
        return R.drawable.ic_device_h30_h10;
    }

    @Override // id.icapps.savera.devices.lefun.LefunDeviceCoordinator, id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getDisabledIconResource() {
        return R.drawable.ic_device_h30_h10_disabled;
    }
}
