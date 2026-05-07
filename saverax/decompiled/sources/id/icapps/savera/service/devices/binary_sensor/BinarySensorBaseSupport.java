package id.icapps.savera.service.devices.binary_sensor;

import id.icapps.savera.service.btle.AbstractBTLEDeviceSupport;
import org.slf4j.Logger;

/* loaded from: classes9.dex */
public class BinarySensorBaseSupport extends AbstractBTLEDeviceSupport {
    public BinarySensorBaseSupport(Logger logger) {
        super(logger);
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public boolean useAutoConnect() {
        return false;
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport
    public boolean getImplicitCallbackModify() {
        return true;
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport
    public boolean getSendWriteRequestResponse() {
        return false;
    }
}
