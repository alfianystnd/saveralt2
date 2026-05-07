package id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.quickreply;

import id.icapps.savera.service.devices.qhybrid.requests.fossil.FossilRequest;
import java.util.UUID;

/* loaded from: classes16.dex */
public class QuickReplyConfirmationPutRequest extends FossilRequest {
    public QuickReplyConfirmationPutRequest(byte callId) {
        this.data = new byte[]{2, 4, callId, 0, 0, 0, 3, 0};
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.FossilRequest
    public boolean isFinished() {
        return true;
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.Request
    public byte[] getStartSequence() {
        return null;
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.FossilRequest, id.icapps.savera.service.devices.qhybrid.requests.Request
    public UUID getRequestUUID() {
        return UUID.fromString("3dda0006-957f-7d4a-34a6-74696673696d");
    }
}
