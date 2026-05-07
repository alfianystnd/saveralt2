package id.icapps.savera.devices.mijia_lywsd;

import id.icapps.savera.R;
import java.util.regex.Pattern;

/* loaded from: classes10.dex */
public class MijiaLywsd02Coordinator extends AbstractMijiaLywsdCoordinator {
    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator
    protected Pattern getSupportedDeviceName() {
        return Pattern.compile("LYWSD02|LYWSD02MMC");
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public int getDeviceNameResource() {
        return R.string.devicetype_mijia_lywsd02;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getDefaultIconResource() {
        return R.drawable.ic_device_pebble;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getDisabledIconResource() {
        return R.drawable.ic_device_pebble_disabled;
    }

    @Override // id.icapps.savera.devices.mijia_lywsd.AbstractMijiaLywsdCoordinator
    public boolean supportsSetTime() {
        return true;
    }
}
