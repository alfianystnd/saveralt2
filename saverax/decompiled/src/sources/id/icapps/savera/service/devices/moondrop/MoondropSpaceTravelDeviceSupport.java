package id.icapps.savera.service.devices.moondrop;

import id.icapps.savera.service.AbstractHeadphoneDeviceSupport;
import id.icapps.savera.service.serial.GBDeviceIoThread;
import id.icapps.savera.service.serial.GBDeviceProtocol;

/* loaded from: classes13.dex */
public class MoondropSpaceTravelDeviceSupport extends AbstractHeadphoneDeviceSupport {
    @Override // id.icapps.savera.service.DeviceSupport
    public boolean useAutoConnect() {
        return false;
    }

    @Override // id.icapps.savera.service.serial.AbstractSerialDeviceSupport
    protected GBDeviceProtocol createDeviceProtocol() {
        return new MoondropSpaceTravelProtocol(getDevice());
    }

    @Override // id.icapps.savera.service.serial.AbstractSerialDeviceSupport
    protected GBDeviceIoThread createDeviceIOThread() {
        return new MoondropSpaceTravelIOThread(getDevice(), getContext(), (MoondropSpaceTravelProtocol) getDeviceProtocol(), this, getBluetoothAdapter());
    }
}
