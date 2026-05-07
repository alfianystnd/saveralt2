package id.icapps.savera.service.devices.sony.headphones.deviceevents;

import id.icapps.savera.deviceevents.GBDeviceEvent;
import id.icapps.savera.service.devices.sony.headphones.protocol.Request;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/* loaded from: classes11.dex */
public class SonyHeadphonesEnqueueRequestEvent extends GBDeviceEvent {
    private final List<Request> requests = new ArrayList();

    public SonyHeadphonesEnqueueRequestEvent(Request request) {
        this.requests.add(request);
    }

    public SonyHeadphonesEnqueueRequestEvent(Collection<Request> requests) {
        this.requests.addAll(requests);
    }

    public List<Request> getRequests() {
        return this.requests;
    }
}
