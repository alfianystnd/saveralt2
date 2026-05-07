package id.icapps.savera.service.devices.qhybrid.requests.misfit;

import id.icapps.savera.service.devices.qhybrid.requests.Request;
import java.nio.ByteBuffer;

/* loaded from: classes9.dex */
public class RequestHandControlRequest extends Request {
    public RequestHandControlRequest(byte priority, boolean moveCompleteNotify, boolean controlLostNOtify) {
        init(priority, moveCompleteNotify, controlLostNOtify);
    }

    public RequestHandControlRequest() {
        init((byte) 1, false, false);
    }

    private void init(byte b, boolean z, boolean z2) {
        ByteBuffer createBuffer = createBuffer();
        createBuffer.put(b);
        createBuffer.put(z ? (byte) 1 : (byte) 0);
        createBuffer.put(z2 ? (byte) 1 : (byte) 0);
        this.data = createBuffer.array();
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.Request
    public byte[] getStartSequence() {
        return new byte[]{2, 21, 1};
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.Request
    public int getPayloadLength() {
        return 6;
    }
}
