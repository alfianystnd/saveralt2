package id.icapps.savera.service.devices.qhybrid.requests.fossil;

import id.icapps.savera.impl.GBDevice;

/* loaded from: classes5.dex */
public class SetDeviceStateRequest extends FossilRequest {
    private GBDevice.State deviceState;

    public SetDeviceStateRequest(GBDevice.State deviceState) {
        this.deviceState = deviceState;
    }

    public GBDevice.State getDeviceState() {
        return this.deviceState;
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.FossilRequest
    public boolean isFinished() {
        return true;
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.Request
    public byte[] getStartSequence() {
        return new byte[0];
    }
}
