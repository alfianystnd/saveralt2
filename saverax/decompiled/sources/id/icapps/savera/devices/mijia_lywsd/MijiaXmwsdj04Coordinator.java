package id.icapps.savera.devices.mijia_lywsd;

import id.icapps.savera.C1661R;
import java.util.regex.Pattern;

/* loaded from: classes10.dex */
public class MijiaXmwsdj04Coordinator extends AbstractMijiaLywsdCoordinator {
    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator
    protected Pattern getSupportedDeviceName() {
        return Pattern.compile("XMWSDJ04MMC");
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public int getDeviceNameResource() {
        return C1661R.string.devicetype_mijia_xmwsdj04;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getDefaultIconResource() {
        return C1661R.drawable.ic_device_thermometer;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getDisabledIconResource() {
        return C1661R.drawable.ic_device_thermometer_disabled;
    }

    @Override // id.icapps.savera.devices.mijia_lywsd.AbstractMijiaLywsdCoordinator
    public boolean supportsSetTime() {
        return false;
    }
}
