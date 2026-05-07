package id.icapps.savera.service.devices.withingssteelhr.communication.conversation;

import id.icapps.savera.service.devices.withingssteelhr.communication.message.Message;

/* loaded from: classes12.dex */
public class SimpleConversation extends AbstractConversation {
    public SimpleConversation(ResponseHandler responseHandler) {
        super(responseHandler);
    }

    public SimpleConversation() {
        super(null);
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.conversation.AbstractConversation
    protected void doSendRequest(Message message) {
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.conversation.AbstractConversation
    protected void doHandleResponse(Message message) {
        if (this.responseHandler != null) {
            this.responseHandler.handleResponse(message);
        }
    }
}
