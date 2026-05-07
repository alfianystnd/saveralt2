package id.icapps.savera.service.devices.um25.Support;

import id.icapps.savera.service.btle.AbstractBTLEDeviceSupport;
import org.slf4j.Logger;

/* loaded from: classes5.dex */
public class UM25BaseSupport extends AbstractBTLEDeviceSupport {
    public UM25BaseSupport(Logger logger) {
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
