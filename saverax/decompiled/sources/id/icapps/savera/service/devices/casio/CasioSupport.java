package id.icapps.savera.service.devices.casio;

import id.icapps.savera.devices.casio.CasioConstants;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.service.btle.AbstractBTLEDeviceSupport;
import id.icapps.savera.service.btle.BLETypeConversions;
import id.icapps.savera.service.devices.huami.HuamiSupport;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.time.ZonedDateTime;

/* loaded from: classes14.dex */
public abstract class CasioSupport extends AbstractBTLEDeviceSupport {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) HuamiSupport.class);
    protected boolean mFirstConnect;

    public CasioSupport(Logger logger) {
        super(logger);
        this.mFirstConnect = false;
        addSupportedService(CasioConstants.WATCH_FEATURES_SERVICE_UUID);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.service.DeviceSupport
    public boolean connectFirstTime() {
        this.mFirstConnect = true;
        return connect();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static byte[] prepareCurrentTime(ZonedDateTime time) {
        return BLETypeConversions.toCurrentTime(time, 1);
    }

    public void setInitialized() {
        this.mFirstConnect = false;
        this.gbDevice.setState(GBDevice.State.INITIALIZED);
        this.gbDevice.sendDeviceUpdateIntent(getContext());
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
