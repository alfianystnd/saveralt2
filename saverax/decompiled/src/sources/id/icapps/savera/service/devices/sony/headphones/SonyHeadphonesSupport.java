package id.icapps.savera.service.devices.sony.headphones;

import id.icapps.savera.deviceevents.GBDeviceEvent;
import id.icapps.savera.service.AbstractHeadphoneDeviceSupport;
import id.icapps.savera.service.devices.sony.headphones.deviceevents.SonyHeadphonesEnqueueRequestEvent;
import id.icapps.savera.service.serial.GBDeviceIoThread;
import id.icapps.savera.service.serial.GBDeviceProtocol;

/* loaded from: classes15.dex */
public class SonyHeadphonesSupport extends AbstractHeadphoneDeviceSupport {
    @Override // id.icapps.savera.service.serial.AbstractSerialDeviceSupport
    protected GBDeviceProtocol createDeviceProtocol() {
        return new SonyHeadphonesProtocol(getDevice());
    }

    @Override // id.icapps.savera.service.serial.AbstractSerialDeviceSupport
    protected GBDeviceIoThread createDeviceIOThread() {
        return new SonyHeadphonesIoThread(getDevice(), getContext(), (SonyHeadphonesProtocol) getDeviceProtocol(), this, getBluetoothAdapter());
    }

    @Override // id.icapps.savera.service.serial.AbstractSerialDeviceSupport
    public synchronized SonyHeadphonesIoThread getDeviceIOThread() {
        return (SonyHeadphonesIoThread) super.getDeviceIOThread();
    }

    @Override // id.icapps.savera.service.serial.AbstractSerialDeviceSupport, id.icapps.savera.service.AbstractDeviceSupport
    public void evaluateGBDeviceEvent(GBDeviceEvent deviceEvent) {
        SonyHeadphonesProtocol sonyProtocol = (SonyHeadphonesProtocol) getDeviceProtocol();
        if (deviceEvent instanceof SonyHeadphonesEnqueueRequestEvent) {
            SonyHeadphonesEnqueueRequestEvent enqueueRequestEvent = (SonyHeadphonesEnqueueRequestEvent) deviceEvent;
            sonyProtocol.enqueueRequests(enqueueRequestEvent.getRequests());
            if (sonyProtocol.getPendingAcks() == 0) {
                SonyHeadphonesIoThread deviceIOThread = getDeviceIOThread();
                deviceIOThread.write(sonyProtocol.getFromQueue());
            }
        }
        super.evaluateGBDeviceEvent(deviceEvent);
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public boolean useAutoConnect() {
        return false;
    }
}
