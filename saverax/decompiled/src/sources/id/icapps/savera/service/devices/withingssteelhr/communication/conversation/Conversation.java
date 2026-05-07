package id.icapps.savera.service.devices.withingssteelhr.communication.conversation;

import id.icapps.savera.service.devices.withingssteelhr.communication.message.Message;

/* loaded from: classes12.dex */
public interface Conversation {
    Message getRequest();

    void handleResponse(Message message);

    boolean isComplete();

    void registerObserver(ConversationObserver conversationObserver);

    void removeObserver(ConversationObserver conversationObserver);

    void setRequest(Message message);
}
