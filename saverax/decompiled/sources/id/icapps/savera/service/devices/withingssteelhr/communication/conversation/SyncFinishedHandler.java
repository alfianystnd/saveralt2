package id.icapps.savera.service.devices.withingssteelhr.communication.conversation;

import id.icapps.savera.service.devices.withingssteelhr.WithingsSteelHRDeviceSupport;
import id.icapps.savera.service.devices.withingssteelhr.communication.message.Message;

/* loaded from: classes12.dex */
public class SyncFinishedHandler extends AbstractResponseHandler {
    public SyncFinishedHandler(WithingsSteelHRDeviceSupport support) {
        super(support);
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.conversation.ResponseHandler
    public void handleResponse(Message response) {
        if (response.getType() == 277) {
            this.support.finishSync();
        }
    }
}
