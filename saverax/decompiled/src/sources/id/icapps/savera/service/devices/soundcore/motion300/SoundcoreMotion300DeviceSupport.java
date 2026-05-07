package id.icapps.savera.service.devices.soundcore.motion300;

import id.icapps.savera.service.AbstractHeadphoneDeviceSupport;
import id.icapps.savera.service.serial.GBDeviceIoThread;
import id.icapps.savera.service.serial.GBDeviceProtocol;

/* loaded from: classes16.dex */
public class SoundcoreMotion300DeviceSupport extends AbstractHeadphoneDeviceSupport {
    @Override // id.icapps.savera.service.DeviceSupport
    public boolean useAutoConnect() {
        return false;
    }

    @Override // id.icapps.savera.service.serial.AbstractSerialDeviceSupport
    protected GBDeviceProtocol createDeviceProtocol() {
        return new SoundcoreMotion300Protocol(getDevice());
    }

    @Override // id.icapps.savera.service.serial.AbstractSerialDeviceSupport
    protected GBDeviceIoThread createDeviceIOThread() {
        return new SoundcoreMotion300IOThread(getDevice(), getContext(), (SoundcoreMotion300Protocol) getDeviceProtocol(), this, getBluetoothAdapter());
    }
}
