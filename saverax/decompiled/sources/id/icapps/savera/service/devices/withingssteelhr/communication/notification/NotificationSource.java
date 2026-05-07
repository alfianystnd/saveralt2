package id.icapps.savera.service.devices.withingssteelhr.communication.notification;

import java.nio.ByteBuffer;
import java.util.Random;

/* loaded from: classes13.dex */
public class NotificationSource {
    private byte categoryCount;
    private byte categoryId;
    private byte eventFlags;
    private byte eventID;
    private int notificationUID = Integer.valueOf(new Random().nextInt()).intValue();

    public NotificationSource(int notificationUID, byte eventID, byte eventFlags, byte categoryId, byte categoryCount) {
        this.eventID = eventID;
        this.eventFlags = eventFlags;
        this.categoryId = categoryId;
        this.categoryCount = categoryCount;
    }

    public int getNotificationUID() {
        return this.notificationUID;
    }

    void setNotificationUID(int notificationUID) {
        this.notificationUID = notificationUID;
    }

    public byte[] serialize() {
        ByteBuffer buffer = ByteBuffer.allocate(8);
        buffer.put(this.eventID);
        buffer.put(this.eventFlags);
        buffer.put(this.categoryId);
        buffer.put(this.categoryCount);
        buffer.putInt(this.notificationUID);
        return buffer.array();
    }
}
