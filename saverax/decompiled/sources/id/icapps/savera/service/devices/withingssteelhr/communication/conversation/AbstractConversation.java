package id.icapps.savera.service.devices.withingssteelhr.communication.conversation;

import id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure;
import id.icapps.savera.service.devices.withingssteelhr.communication.message.Message;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes12.dex */
public abstract class AbstractConversation implements Conversation {
    private boolean complete;
    private List<ConversationObserver> observers = new ArrayList();
    protected Message request;
    private short requestType;
    protected ResponseHandler responseHandler;

    protected abstract void doHandleResponse(Message message);

    protected abstract void doSendRequest(Message message);

    public AbstractConversation(ResponseHandler responseHandler) {
        this.responseHandler = responseHandler;
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.conversation.Conversation
    public void registerObserver(ConversationObserver observer) {
        this.observers.add(observer);
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.conversation.Conversation
    public void removeObserver(ConversationObserver observer) {
        this.observers.remove(observer);
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.conversation.Conversation
    public void setRequest(Message message) {
        this.request = message;
        this.requestType = message.getType();
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.conversation.Conversation
    public Message getRequest() {
        return this.request;
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.conversation.Conversation
    public void handleResponse(Message response) {
        if (response.getType() == this.requestType) {
            if (this.request.needsResponse()) {
                this.complete = true;
            } else if (this.request.needsEOT()) {
                this.complete = hasEOT(response);
            }
            doHandleResponse(response);
            if (this.complete) {
                notifyObservers(this.requestType);
            }
        }
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.conversation.Conversation
    public boolean isComplete() {
        return this.complete;
    }

    protected void notifyObservers(short messageType) {
        for (ConversationObserver observer : this.observers) {
            observer.onConversationCompleted(messageType);
        }
    }

    private boolean hasEOT(Message message) {
        List<WithingsStructure> dataList = message.getDataStructures();
        if (dataList != null) {
            for (WithingsStructure strucuter : dataList) {
                if (strucuter.getType() == 256) {
                    return true;
                }
            }
            return false;
        }
        return false;
    }
}
