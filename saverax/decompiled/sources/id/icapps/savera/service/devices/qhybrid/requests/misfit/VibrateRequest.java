package id.icapps.savera.service.devices.qhybrid.requests.misfit;

import id.icapps.savera.service.devices.qhybrid.requests.Request;
import java.nio.ByteBuffer;

/* loaded from: classes9.dex */
public class VibrateRequest extends Request {
    public VibrateRequest(boolean z, short s, short s2) {
        ByteBuffer createBuffer = createBuffer();
        createBuffer.put(z ? (byte) 1 : (byte) 0);
        createBuffer.put((byte) s);
        createBuffer.putShort(s2);
        this.data = createBuffer.array();
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.Request
    public int getPayloadLength() {
        return 7;
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.Request
    public byte[] getStartSequence() {
        return new byte[]{2, 15, 5};
    }
}
