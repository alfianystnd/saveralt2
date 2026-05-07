package id.icapps.savera.service.devices.flipper.zero.support;

import id.icapps.savera.service.btle.AbstractBTLEDeviceSupport;
import org.slf4j.LoggerFactory;

/* loaded from: classes9.dex */
public class FlipperZeroBaseSupport extends AbstractBTLEDeviceSupport {
    public FlipperZeroBaseSupport() {
        super(LoggerFactory.getLogger((Class<?>) FlipperZeroBaseSupport.class));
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
