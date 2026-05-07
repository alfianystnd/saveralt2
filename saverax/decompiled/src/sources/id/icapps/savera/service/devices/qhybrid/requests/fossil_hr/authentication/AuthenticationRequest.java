package id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.authentication;

import id.icapps.savera.service.devices.qhybrid.requests.fossil.FossilRequest;
import java.util.UUID;

/* loaded from: classes15.dex */
public abstract class AuthenticationRequest extends FossilRequest {
    @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.FossilRequest, id.icapps.savera.service.devices.qhybrid.requests.Request
    public UUID getRequestUUID() {
        return UUID.fromString("3dda0005-957f-7d4a-34a6-74696673696d");
    }
}
