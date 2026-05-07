package id.icapps.savera.devices.xiaomi.miband8;

import id.icapps.savera.C1661R;
import id.icapps.savera.devices.xiaomi.XiaomiCoordinator;
import java.util.regex.Pattern;

/* loaded from: classes15.dex */
public class MiBand8Coordinator extends XiaomiCoordinator {
    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean isExperimental() {
        return true;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator
    protected Pattern getSupportedDeviceName() {
        return Pattern.compile("^Xiaomi Smart Band 8 [A-Z0-9]{4}$");
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public int getDeviceNameResource() {
        return C1661R.string.devicetype_miband8;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getDefaultIconResource() {
        return C1661R.drawable.ic_device_miband6;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getDisabledIconResource() {
        return C1661R.drawable.ic_device_miband6_disabled;
    }
}
