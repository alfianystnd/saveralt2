package id.icapps.savera.devices.xiaomi.miband10;

import id.icapps.savera.R;
import id.icapps.savera.devices.DeviceCoordinator;
import id.icapps.savera.devices.xiaomi.XiaomiCoordinator;
import java.util.regex.Pattern;

/* loaded from: classes14.dex */
public class MiBand10Coordinator extends XiaomiCoordinator {
    @Override // id.icapps.savera.devices.DeviceCoordinator
    public int getDeviceNameResource() {
        return R.string.devicetype_miband10;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator
    protected Pattern getSupportedDeviceName() {
        return Pattern.compile("^Xiaomi Smart Band 10 [0-9A-F]{4}$");
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getDefaultIconResource() {
        return R.drawable.ic_device_miband6;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getDisabledIconResource() {
        return R.drawable.ic_device_miband6_disabled;
    }

    @Override // id.icapps.savera.devices.AbstractBLEDeviceCoordinator, id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public DeviceCoordinator.ConnectionType getConnectionType() {
        return DeviceCoordinator.ConnectionType.BT_CLASSIC;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean isExperimental() {
        return true;
    }
}
