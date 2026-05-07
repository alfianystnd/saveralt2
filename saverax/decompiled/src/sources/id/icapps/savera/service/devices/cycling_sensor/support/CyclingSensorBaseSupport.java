package id.icapps.savera.service.devices.cycling_sensor.support;

import id.icapps.savera.service.btle.AbstractBTLEDeviceSupport;
import org.slf4j.Logger;

/* loaded from: classes12.dex */
public class CyclingSensorBaseSupport extends AbstractBTLEDeviceSupport {
    public CyclingSensorBaseSupport(Logger logger) {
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
