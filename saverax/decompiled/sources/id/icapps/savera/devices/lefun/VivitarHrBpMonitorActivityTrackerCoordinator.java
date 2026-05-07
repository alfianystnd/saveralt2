package id.icapps.savera.devices.lefun;

import id.icapps.savera.C1661R;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.impl.GBDeviceCandidate;

/* loaded from: classes10.dex */
public class VivitarHrBpMonitorActivityTrackerCoordinator extends LefunDeviceCoordinator {
    @Override // id.icapps.savera.devices.lefun.LefunDeviceCoordinator, id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supports(GBDeviceCandidate candidate) {
        return "IMP-2027".equals(candidate.getName());
    }

    @Override // id.icapps.savera.devices.lefun.LefunDeviceCoordinator, id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int[] getSupportedDeviceSpecificSettings(GBDevice device) {
        return new int[]{C1661R.xml.devicesettings_liftwrist_display_noshed, C1661R.xml.devicesettings_timeformat, C1661R.xml.devicesettings_inactivity, C1661R.xml.devicesettings_hydration_reminder, C1661R.xml.devicesettings_lefun_interface_language, C1661R.xml.devicesettings_transliteration};
    }

    @Override // id.icapps.savera.devices.lefun.LefunDeviceCoordinator, id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsRealtimeData() {
        return false;
    }

    @Override // id.icapps.savera.devices.lefun.LefunDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getDeviceNameResource() {
        return C1661R.string.devicetype_vivitar_hr_bp_monitor_activity_tracker;
    }

    @Override // id.icapps.savera.devices.lefun.LefunDeviceCoordinator, id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getDefaultIconResource() {
        return C1661R.drawable.ic_device_h30_h10;
    }

    @Override // id.icapps.savera.devices.lefun.LefunDeviceCoordinator, id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getDisabledIconResource() {
        return C1661R.drawable.ic_device_h30_h10_disabled;
    }
}
