package id.icapps.savera.service.devices.qhybrid.requests.misfit;

import id.icapps.savera.service.devices.qhybrid.requests.Request;
import java.nio.ByteBuffer;

/* loaded from: classes9.dex */
public class SetCountdownSettings extends Request {
    public SetCountdownSettings(int startTime, int endTime, short offset) {
        ByteBuffer buffer = createBuffer();
        buffer.putInt(startTime);
        buffer.putInt(endTime);
        buffer.putShort(offset);
        this.data = buffer.array();
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.Request
    public byte[] getStartSequence() {
        return new byte[]{2, 19, 1};
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.Request
    public int getPayloadLength() {
        return 13;
    }
}
