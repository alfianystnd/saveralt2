package id.icapps.savera.service.devices.qhybrid.requests.misfit;

import id.icapps.savera.service.devices.qhybrid.requests.Request;
import java.nio.ByteBuffer;

/* loaded from: classes9.dex */
public class SetTimeRequest extends Request {
    public SetTimeRequest(int epochSeconds, short millis, short minutesOffset) {
        ByteBuffer buffer = createBuffer();
        buffer.putInt(epochSeconds);
        buffer.putShort(millis);
        buffer.putShort(minutesOffset);
        this.data = buffer.array();
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.Request
    public byte[] getStartSequence() {
        return new byte[]{2, 4};
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.Request
    public int getPayloadLength() {
        return 10;
    }
}
