package id.icapps.savera.service.devices.unknown;

import id.icapps.savera.service.AbstractDeviceSupport;

/* loaded from: classes10.dex */
public class UnknownDeviceSupport extends AbstractDeviceSupport {
    @Override // id.icapps.savera.service.DeviceSupport
    public boolean connect() {
        return false;
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public void dispose() {
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public boolean useAutoConnect() {
        return false;
    }
}
