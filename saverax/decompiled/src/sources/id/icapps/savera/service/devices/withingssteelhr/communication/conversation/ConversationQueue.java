package id.icapps.savera.service.devices.withingssteelhr.communication.conversation;

import id.icapps.savera.service.devices.withingssteelhr.WithingsSteelHRDeviceSupport;
import id.icapps.savera.service.devices.withingssteelhr.communication.message.Message;
import java.util.Iterator;
import java.util.LinkedList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes12.dex */
public class ConversationQueue implements ConversationObserver {
    private static final Logger logger = LoggerFactory.getLogger((Class<?>) WithingsSteelHRDeviceSupport.class);
    private final LinkedList<Conversation> queue = new LinkedList<>();
    private WithingsSteelHRDeviceSupport support;

    public ConversationQueue(WithingsSteelHRDeviceSupport support) {
        this.support = support;
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.conversation.ConversationObserver
    public void onConversationCompleted(short conversationType) {
        this.queue.remove(getConversation(conversationType));
        send();
    }

    public void clear() {
        this.queue.clear();
    }

    public void send() {
        Conversation nextInLine;
        logger.debug("Sending of queued messages has been requested.");
        if (!this.queue.isEmpty() && (nextInLine = this.queue.peek()) != null) {
            logger.debug("Sending next queued message.");
            Message request = nextInLine.getRequest();
            this.support.sendToDevice(request);
        }
    }

    public void addConversation(Conversation conversation) {
        if (conversation == null) {
            return;
        }
        if (conversation.getRequest().needsResponse() || conversation.getRequest().needsEOT()) {
            this.queue.add(conversation);
            conversation.registerObserver(this);
        } else {
            this.support.sendToDevice(conversation.getRequest());
        }
    }

    public void processResponse(Message response) {
        Conversation conversation = getConversation(response.getType());
        if (conversation != null) {
            conversation.handleResponse(response);
        }
    }

    private Conversation getConversation(short requestType) {
        Iterator<Conversation> it = this.queue.iterator();
        while (it.hasNext()) {
            Conversation conversation = it.next();
            if (conversation.getRequest() != null && conversation.getRequest().getType() == requestType) {
                return conversation;
            }
        }
        return null;
    }
}
