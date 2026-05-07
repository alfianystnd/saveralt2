package id.icapps.savera.service.devices.qhybrid.requests.misfit;

import id.icapps.savera.service.devices.qhybrid.requests.Request;
import java.nio.ByteBuffer;

/* loaded from: classes9.dex */
public class SetCurrentTimeServiceRequest extends Request {
    public SetCurrentTimeServiceRequest(int timeStampSecs, short millis, short offsetInMins) {
        init(timeStampSecs, millis, offsetInMins);
    }

    private void init(int timeStampSecs, short millis, short offsetInMins) {
        ByteBuffer buffer = createBuffer();
        buffer.putInt(timeStampSecs);
        buffer.putShort(millis);
        buffer.putShort(offsetInMins);
        this.data = buffer.array();
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.Request
    public int getPayloadLength() {
        return 11;
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.Request
    public byte[] getStartSequence() {
        return new byte[]{2, 18, 2};
    }
}
