package id.icapps.savera.devices.xiaomi.watchs1active;

import id.icapps.savera.C1661R;
import id.icapps.savera.devices.DeviceCoordinator;
import id.icapps.savera.devices.xiaomi.XiaomiCoordinator;
import java.util.regex.Pattern;

/* loaded from: classes5.dex */
public class XiaomiWatchS1ActiveCoordinator extends XiaomiCoordinator {
    @Override // id.icapps.savera.devices.DeviceCoordinator
    public int getDeviceNameResource() {
        return C1661R.string.devicetype_xiaomi_watch_s1_active;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator
    protected Pattern getSupportedDeviceName() {
        return Pattern.compile("^XiaomiWatchS1Active [0-9A-Z]{4}$");
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean isExperimental() {
        return true;
    }

    @Override // id.icapps.savera.devices.AbstractBLEDeviceCoordinator, id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public DeviceCoordinator.ConnectionType getConnectionType() {
        return DeviceCoordinator.ConnectionType.BOTH;
    }

    @Override // id.icapps.savera.devices.xiaomi.XiaomiCoordinator, id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsFindDevice() {
        return false;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getDefaultIconResource() {
        return C1661R.drawable.ic_device_miwatch;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getDisabledIconResource() {
        return C1661R.drawable.ic_device_miwatch_disabled;
    }
}
