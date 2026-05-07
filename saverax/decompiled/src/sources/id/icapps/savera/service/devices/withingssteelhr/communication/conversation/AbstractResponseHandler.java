package id.icapps.savera.service.devices.withingssteelhr.communication.conversation;

import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.service.devices.withingssteelhr.WithingsSteelHRDeviceSupport;

/* loaded from: classes12.dex */
public abstract class AbstractResponseHandler implements ResponseHandler {
    protected GBDevice device;
    protected WithingsSteelHRDeviceSupport support;

    public AbstractResponseHandler(WithingsSteelHRDeviceSupport support) {
        this.support = support;
        this.device = support.getDevice();
    }
}
