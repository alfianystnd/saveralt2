package id.icapps.savera.devices.xiaomi.redmiwatch2;

import id.icapps.savera.C1661R;
import id.icapps.savera.devices.xiaomi.XiaomiCoordinator;
import java.util.regex.Pattern;

/* loaded from: classes12.dex */
public class RedmiWatch2Coordinator extends XiaomiCoordinator {
    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean isExperimental() {
        return true;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator
    protected Pattern getSupportedDeviceName() {
        return Pattern.compile("^Redmi Watch 2 [A-Z0-9]{4}$");
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public int getDeviceNameResource() {
        return C1661R.string.devicetype_redmi_watch_2;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getDefaultIconResource() {
        return C1661R.drawable.ic_device_amazfit_bip;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getDisabledIconResource() {
        return C1661R.drawable.ic_device_amazfit_bip_disabled;
    }
}
