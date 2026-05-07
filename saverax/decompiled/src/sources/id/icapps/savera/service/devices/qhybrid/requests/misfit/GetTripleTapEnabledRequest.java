package id.icapps.savera.service.devices.qhybrid.requests.misfit;

import id.icapps.savera.service.devices.qhybrid.requests.Request;

/* loaded from: classes9.dex */
public class GetTripleTapEnabledRequest extends Request {
    @Override // id.icapps.savera.service.devices.qhybrid.requests.Request
    public byte[] getStartSequence() {
        return new byte[]{1, 7, 3};
    }
}
