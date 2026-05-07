package id.icapps.savera.devices.hplus;

import id.icapps.savera.C1661R;
import java.util.regex.Pattern;

/* loaded from: classes13.dex */
public class Q8Coordinator extends HPlusCoordinator {
    @Override // id.icapps.savera.devices.hplus.HPlusCoordinator, id.icapps.savera.devices.AbstractDeviceCoordinator
    protected Pattern getSupportedDeviceName() {
        return Pattern.compile("Q8.*");
    }

    @Override // id.icapps.savera.devices.hplus.HPlusCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public String getManufacturer() {
        return "Makibes";
    }

    @Override // id.icapps.savera.devices.hplus.HPlusCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getDeviceNameResource() {
        return C1661R.string.devicetype_q8;
    }
}
