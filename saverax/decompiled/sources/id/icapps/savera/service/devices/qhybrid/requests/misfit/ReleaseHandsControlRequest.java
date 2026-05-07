package id.icapps.savera.service.devices.qhybrid.requests.misfit;

import id.icapps.savera.service.devices.qhybrid.requests.Request;
import java.nio.ByteBuffer;

/* loaded from: classes9.dex */
public class ReleaseHandsControlRequest extends Request {
    public ReleaseHandsControlRequest() {
        init((short) 0);
    }

    private void init(short delayBeforeRelease) {
        ByteBuffer buffer = createBuffer();
        buffer.putShort(3, delayBeforeRelease);
        this.data = buffer.array();
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.Request
    public byte[] getStartSequence() {
        return new byte[]{2, 21, 2};
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.Request
    public int getPayloadLength() {
        return 5;
    }
}
