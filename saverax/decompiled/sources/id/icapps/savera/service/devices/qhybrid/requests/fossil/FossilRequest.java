package id.icapps.savera.service.devices.qhybrid.requests.fossil;

import id.icapps.savera.service.devices.qhybrid.requests.Request;
import java.util.UUID;

/* loaded from: classes5.dex */
public abstract class FossilRequest extends Request {
    public abstract boolean isFinished();

    public byte getType() {
        return getStartSequence()[0];
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.Request
    public UUID getRequestUUID() {
        return UUID.fromString("3dda0003-957f-7d4a-34a6-74696673696d");
    }
}
