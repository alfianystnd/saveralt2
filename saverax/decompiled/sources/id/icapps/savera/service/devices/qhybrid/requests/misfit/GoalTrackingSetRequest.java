package id.icapps.savera.service.devices.qhybrid.requests.misfit;

import id.icapps.savera.service.devices.qhybrid.requests.Request;

/* loaded from: classes9.dex */
public class GoalTrackingSetRequest extends Request {
    public GoalTrackingSetRequest(int id2, boolean state) {
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.Request
    public byte[] getStartSequence() {
        return new byte[]{2, 20, 1};
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.Request
    public int getPayloadLength() {
        return 5;
    }
}
