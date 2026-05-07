package id.icapps.savera.service.devices.withingssteelhr.communication.notification;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes13.dex */
public class GetNotificationAttributesResponse {
    private int notificationUID;
    private byte commandID = 0;
    private List<NotificationAttribute> attributes = new ArrayList();

    public GetNotificationAttributesResponse(int notificationUID) {
        this.notificationUID = notificationUID;
    }

    public void addAttribute(NotificationAttribute attribute) {
        this.attributes.add(attribute);
    }

    public byte[] serialize() {
        ByteBuffer buffer = ByteBuffer.allocate(getLength());
        buffer.put(this.commandID);
        buffer.order(ByteOrder.LITTLE_ENDIAN);
        buffer.putInt(this.notificationUID);
        buffer.order(ByteOrder.BIG_ENDIAN);
        for (NotificationAttribute attribute : this.attributes) {
            buffer.put(attribute.serialize());
        }
        return buffer.array();
    }

    private int getLength() {
        int length = 5;
        for (NotificationAttribute attribute : this.attributes) {
            length += attribute.getAttributeLength() + 3;
        }
        return length;
    }
}
