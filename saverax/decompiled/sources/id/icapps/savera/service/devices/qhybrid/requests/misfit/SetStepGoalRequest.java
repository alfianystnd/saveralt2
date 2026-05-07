package id.icapps.savera.service.devices.qhybrid.requests.misfit;

import id.icapps.savera.service.devices.qhybrid.requests.Request;
import java.nio.ByteBuffer;

/* loaded from: classes9.dex */
public class SetStepGoalRequest extends Request {
    public SetStepGoalRequest(int goal) {
        init(goal);
    }

    private void init(int goal) {
        ByteBuffer buffer = createBuffer();
        buffer.putInt(goal);
        this.data = buffer.array();
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.Request
    public int getPayloadLength() {
        return 6;
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.Request
    public byte[] getStartSequence() {
        return new byte[]{2, 16};
    }
}
