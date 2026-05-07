package id.icapps.savera.service.devices.soundcore.liberty;

import id.icapps.savera.service.serial.AbstractSerialDeviceSupport;
import id.icapps.savera.service.serial.GBDeviceIoThread;
import id.icapps.savera.service.serial.GBDeviceProtocol;
import java.util.UUID;

/* loaded from: classes4.dex */
public class SoundcoreLiberty3ProDeviceSupport extends AbstractSerialDeviceSupport {
    public static final UUID UUID_DEVICE_CTRL = UUID.fromString("0cf12d31-fac3-4553-bd80-d6832e7b3952");

    @Override // id.icapps.savera.service.DeviceSupport
    public boolean connect() {
        getDeviceIOThread().start();
        return true;
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public boolean useAutoConnect() {
        return false;
    }

    @Override // id.icapps.savera.service.serial.AbstractSerialDeviceSupport
    protected GBDeviceProtocol createDeviceProtocol() {
        return new SoundcoreLibertyProtocol(getDevice());
    }

    @Override // id.icapps.savera.service.serial.AbstractSerialDeviceSupport
    protected synchronized GBDeviceIoThread createDeviceIOThread() {
        return new SoundcoreLibertyIOThread(getDevice(), getContext(), (SoundcoreLibertyProtocol) getDeviceProtocol(), UUID_DEVICE_CTRL, this, getBluetoothAdapter());
    }
}
