package id.icapps.savera.service.devices.qhybrid.requests.misfit;

import id.icapps.savera.service.devices.qhybrid.requests.Request;
import java.nio.ByteBuffer;

/* loaded from: classes9.dex */
public class SetVibrationStrengthRequest extends Request {
    public SetVibrationStrengthRequest(short strength) {
        init(strength);
    }

    private void init(int strength) {
        ByteBuffer buffer = createBuffer();
        buffer.put((byte) strength);
        this.data = buffer.array();
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.Request
    public int getPayloadLength() {
        return 4;
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.Request
    public byte[] getStartSequence() {
        return new byte[]{2, 15, 8};
    }
}
