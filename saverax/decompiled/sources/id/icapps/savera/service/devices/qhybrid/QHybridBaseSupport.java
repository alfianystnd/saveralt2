package id.icapps.savera.service.devices.qhybrid;

import id.icapps.savera.service.btle.AbstractBTLEDeviceSupport;
import org.slf4j.Logger;

/* loaded from: classes10.dex */
class QHybridBaseSupport extends AbstractBTLEDeviceSupport {
    /* JADX INFO: Access modifiers changed from: package-private */
    public QHybridBaseSupport(Logger logger) {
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
