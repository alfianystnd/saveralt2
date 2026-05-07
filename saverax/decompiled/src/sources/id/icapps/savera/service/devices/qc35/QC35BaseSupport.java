package id.icapps.savera.service.devices.qc35;

import id.icapps.savera.service.serial.AbstractSerialDeviceSupport;
import id.icapps.savera.service.serial.GBDeviceIoThread;
import id.icapps.savera.service.serial.GBDeviceProtocol;

/* loaded from: classes6.dex */
public class QC35BaseSupport extends AbstractSerialDeviceSupport {
    @Override // id.icapps.savera.service.DeviceSupport
    public boolean connect() {
        getDeviceProtocol();
        getDeviceIOThread().start();
        return true;
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public boolean useAutoConnect() {
        return false;
    }

    @Override // id.icapps.savera.service.serial.AbstractSerialDeviceSupport
    protected GBDeviceProtocol createDeviceProtocol() {
        return new QC35Protocol(getDevice());
    }

    @Override // id.icapps.savera.service.serial.AbstractSerialDeviceSupport
    protected GBDeviceIoThread createDeviceIOThread() {
        return new QC35IOThread(getDevice(), getContext(), (QC35Protocol) createDeviceProtocol(), this, getBluetoothAdapter());
    }
}
