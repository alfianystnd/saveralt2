package id.icapps.savera.devices;

import id.icapps.savera.devices.DeviceCoordinator;

/* loaded from: classes3.dex */
public abstract class AbstractBLClassicDeviceCoordinator extends AbstractDeviceCoordinator {
    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public DeviceCoordinator.ConnectionType getConnectionType() {
        return DeviceCoordinator.ConnectionType.BT_CLASSIC;
    }
}
