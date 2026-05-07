package id.icapps.savera.service.devices.withingssteelhr.communication.notification;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import p010j$.util.DesugarCollections;

/* loaded from: classes13.dex */
public class GetNotificationAttributes {
    private List<RequestedNotificationAttribute> attributes = new ArrayList();
    private byte commandID;
    private int notificationUID;

    public byte getCommandID() {
        return this.commandID;
    }

    public void setCommandID(byte commandID) {
        this.commandID = commandID;
    }

    public int getNotificationUID() {
        return this.notificationUID;
    }

    public void setNotificationUID(int notificationUID) {
        this.notificationUID = notificationUID;
    }

    public List<RequestedNotificationAttribute> getAttributes() {
        return DesugarCollections.unmodifiableList(this.attributes);
    }

    public void addAttribute(RequestedNotificationAttribute attribute) {
        this.attributes.add(attribute);
    }

    public void deserialize(byte[] rawData) {
        ByteBuffer buffer = ByteBuffer.wrap(rawData);
        this.commandID = buffer.get();
        this.notificationUID = buffer.getInt();
        while (buffer.hasRemaining()) {
            RequestedNotificationAttribute requestedNotificationAttribute = new RequestedNotificationAttribute();
            int length = 1;
            if (buffer.remaining() >= 3) {
                length = 3;
            }
            byte[] rawAttributeData = new byte[length];
            buffer.get(rawAttributeData);
            requestedNotificationAttribute.deserialize(rawAttributeData);
            this.attributes.add(requestedNotificationAttribute);
        }
    }

    public byte[] serialize() {
        return new byte[0];
    }
}
