package id.icapps.savera.service.devices.garmin.messages.status;

import id.icapps.savera.service.devices.garmin.messages.GFDIMessage;
import id.icapps.savera.service.devices.garmin.messages.MessageWriter;

/* loaded from: classes15.dex */
public class NotificationSubscriptionStatusMessage extends GFDIStatusMessage {
    private final int enableRaw;
    private final NotificationStatus notificationStatus;
    private final boolean sendOutgoing;
    private final GFDIMessage.Status status;
    private final int unk;

    public NotificationSubscriptionStatusMessage(GFDIMessage.Status status, NotificationStatus notificationStatus, boolean z, int i) {
        this.garminMessage = GFDIMessage.GarminMessage.NOTIFICATION_SUBSCRIPTION;
        this.status = status;
        this.notificationStatus = notificationStatus;
        this.enableRaw = z ? 1 : 0;
        this.unk = i;
        this.sendOutgoing = true;
    }

    @Override // id.icapps.savera.service.devices.garmin.messages.status.GFDIStatusMessage, id.icapps.savera.service.devices.garmin.messages.GFDIMessage
    protected boolean generateOutgoing() {
        MessageWriter writer = new MessageWriter(this.response);
        writer.writeShort(0);
        writer.writeShort(GFDIMessage.GarminMessage.RESPONSE.getId());
        writer.writeShort(this.garminMessage.getId());
        writer.writeByte(this.status.ordinal());
        writer.writeByte(this.notificationStatus.ordinal());
        writer.writeByte(this.enableRaw);
        writer.writeByte(this.unk);
        return this.sendOutgoing;
    }

    /* loaded from: classes15.dex */
    public enum NotificationStatus {
        ENABLED,
        DISABLED;

        public static NotificationStatus fromId(int id2) {
            for (NotificationStatus notificationStatus : values()) {
                if (notificationStatus.ordinal() == id2) {
                    return notificationStatus;
                }
            }
            return null;
        }
    }
}
