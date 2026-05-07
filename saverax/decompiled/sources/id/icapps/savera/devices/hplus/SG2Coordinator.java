package id.icapps.savera.devices.hplus;

import id.icapps.savera.C1661R;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.impl.GBDeviceCandidate;

/* loaded from: classes13.dex */
public class SG2Coordinator extends HPlusCoordinator {
    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supports(GBDeviceCandidate candidate) {
        String name = candidate.getName();
        if (name == null || !name.startsWith("SG2")) {
            return false;
        }
        HPlusCoordinator.setNotificationLinesNumber(candidate.getDevice().getAddress(), 9);
        HPlusCoordinator.setUnicodeSupport(candidate.getDevice().getAddress(), true);
        HPlusCoordinator.setDisplayIncomingMessageIcon(candidate.getDevice().getAddress(), false);
        return true;
    }

    @Override // id.icapps.savera.devices.hplus.HPlusCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public String getManufacturer() {
        return "Lemfo";
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsWeather() {
        return true;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsSmartWakeup(GBDevice device, int position) {
        return true;
    }

    @Override // id.icapps.savera.devices.hplus.HPlusCoordinator, id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getBondingStyle() {
        return 2;
    }

    @Override // id.icapps.savera.devices.hplus.HPlusCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getDeviceNameResource() {
        return C1661R.string.devicetype_sg2;
    }
}
