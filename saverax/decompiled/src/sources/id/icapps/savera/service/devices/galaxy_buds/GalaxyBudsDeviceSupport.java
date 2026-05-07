package id.icapps.savera.service.devices.galaxy_buds;

import id.icapps.savera.service.AbstractHeadphoneDeviceSupport;
import id.icapps.savera.service.serial.GBDeviceIoThread;
import id.icapps.savera.service.serial.GBDeviceProtocol;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes13.dex */
public class GalaxyBudsDeviceSupport extends AbstractHeadphoneDeviceSupport {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) GalaxyBudsDeviceSupport.class);

    @Override // id.icapps.savera.service.AbstractHeadphoneDeviceSupport, id.icapps.savera.service.serial.AbstractSerialDeviceSupport, id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSendConfiguration(String config) {
        super.onSendConfiguration(config);
    }

    @Override // id.icapps.savera.service.serial.AbstractSerialDeviceSupport, id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onTestNewFunction() {
        super.onTestNewFunction();
    }

    @Override // id.icapps.savera.service.serial.AbstractSerialDeviceSupport
    public synchronized GalaxyBudsIOThread getDeviceIOThread() {
        return (GalaxyBudsIOThread) super.getDeviceIOThread();
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public boolean useAutoConnect() {
        return false;
    }

    @Override // id.icapps.savera.service.serial.AbstractSerialDeviceSupport
    protected GBDeviceProtocol createDeviceProtocol() {
        return new GalaxyBudsProtocol(getDevice());
    }

    @Override // id.icapps.savera.service.serial.AbstractSerialDeviceSupport
    protected GBDeviceIoThread createDeviceIOThread() {
        return new GalaxyBudsIOThread(getDevice(), getContext(), (GalaxyBudsProtocol) getDeviceProtocol(), this, getBluetoothAdapter());
    }
}
