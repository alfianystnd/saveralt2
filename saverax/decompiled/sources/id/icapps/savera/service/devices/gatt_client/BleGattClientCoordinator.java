package id.icapps.savera.service.devices.gatt_client;

import id.icapps.savera.C1661R;
import id.icapps.savera.GBException;
import id.icapps.savera.devices.AbstractBLEDeviceCoordinator;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.Device;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.impl.GBDeviceCandidate;
import id.icapps.savera.service.DeviceSupport;

/* loaded from: classes13.dex */
public class BleGattClientCoordinator extends AbstractBLEDeviceCoordinator {
    @Override // id.icapps.savera.devices.DeviceCoordinator
    public String getManufacturer() {
        return "Generic";
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public Class<? extends DeviceSupport> getDeviceSupportClass() {
        return BleGattClientSupport.class;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supports(GBDeviceCandidate candidate) {
        return false;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public int getDeviceNameResource() {
        return C1661R.string.devicetype_ble_gatt_client;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getDefaultIconResource() {
        return C1661R.drawable.ic_device_scannable;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getDisabledIconResource() {
        return C1661R.drawable.ic_device_scannable_disabled;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator
    protected void deleteDevice(GBDevice gbDevice, Device device, DaoSession session) throws GBException {
    }
}
