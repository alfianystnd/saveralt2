package id.icapps.savera.devices.xiaomi.redmiwatch3active;

import id.icapps.savera.C1661R;
import id.icapps.savera.devices.DeviceCoordinator;
import id.icapps.savera.devices.xiaomi.XiaomiCoordinator;
import id.icapps.savera.impl.GBDevice;
import java.util.regex.Pattern;

/* loaded from: classes13.dex */
public class RedmiWatch3ActiveCoordinator extends XiaomiCoordinator {
    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean isExperimental() {
        return true;
    }

    @Override // id.icapps.savera.devices.AbstractBLEDeviceCoordinator, id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public DeviceCoordinator.ConnectionType getConnectionType() {
        return DeviceCoordinator.ConnectionType.BOTH;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator
    protected Pattern getSupportedDeviceName() {
        return Pattern.compile("^Redmi Watch 3 Active [A-Z0-9]{4}$");
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public int getDeviceNameResource() {
        return C1661R.string.devicetype_redmiwatch3active;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getDefaultIconResource() {
        return C1661R.drawable.ic_device_amazfit_bip;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getDisabledIconResource() {
        return C1661R.drawable.ic_device_amazfit_bip_disabled;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getContactsSlotCount(GBDevice device) {
        return 10;
    }
}
