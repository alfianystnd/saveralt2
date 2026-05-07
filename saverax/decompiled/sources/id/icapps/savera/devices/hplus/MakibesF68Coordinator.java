package id.icapps.savera.devices.hplus;

import id.icapps.savera.C1661R;
import id.icapps.savera.impl.GBDeviceCandidate;

/* loaded from: classes13.dex */
public class MakibesF68Coordinator extends HPlusCoordinator {
    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supports(GBDeviceCandidate candidate) {
        String name = candidate.getName();
        if (name != null && name.startsWith("SPORT") && !name.startsWith("SPORTAGE")) {
            return true;
        }
        return false;
    }

    @Override // id.icapps.savera.devices.hplus.HPlusCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public String getManufacturer() {
        return "Makibes";
    }

    @Override // id.icapps.savera.devices.hplus.HPlusCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getDeviceNameResource() {
        return C1661R.string.devicetype_makibes_f68;
    }
}
