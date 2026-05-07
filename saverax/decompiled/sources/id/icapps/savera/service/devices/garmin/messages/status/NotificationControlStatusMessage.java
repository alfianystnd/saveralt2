package id.icapps.savera.service.devices.garmin.messages.status;

import ch.qos.logback.core.net.SyslogConstants;
import id.icapps.savera.service.devices.garmin.messages.GFDIMessage;
import id.icapps.savera.service.devices.garmin.messages.MessageWriter;

/* loaded from: classes15.dex */
public class NotificationControlStatusMessage extends GFDIStatusMessage {
    private final NotificationChunkStatus notificationChunkStatus;
    private final NotificationStatusCode notificationStatusCode;
    private final boolean sendOutgoing;
    private final GFDIMessage.Status status;

    public NotificationControlStatusMessage(GFDIMessage.GarminMessage garminMessage, GFDIMessage.Status status, NotificationChunkStatus notificationChunkStatus, NotificationStatusCode notificationStatusCode) {
        this.garminMessage = garminMessage;
        this.status = status;
        this.notificationChunkStatus = notificationChunkStatus;
        this.notificationStatusCode = notificationStatusCode;
        this.sendOutgoing = true;
    }

    @Override // id.icapps.savera.service.devices.garmin.messages.status.GFDIStatusMessage, id.icapps.savera.service.devices.garmin.messages.GFDIMessage
    protected boolean generateOutgoing() {
        MessageWriter writer = new MessageWriter(this.response);
        writer.writeShort(0);
        writer.writeShort(GFDIMessage.GarminMessage.RESPONSE.getId());
        writer.writeShort(this.garminMessage.getId());
        writer.writeByte(this.status.ordinal());
        writer.writeByte(this.notificationChunkStatus.ordinal());
        writer.writeByte(this.notificationStatusCode.getCode());
        return this.sendOutgoing;
    }

    /* loaded from: classes15.dex */
    public enum NotificationChunkStatus {
        OK,
        ERROR;

        public static NotificationChunkStatus fromId(int id2) {
            for (NotificationChunkStatus notificationChunkStatus : values()) {
                if (notificationChunkStatus.ordinal() == id2) {
                    return notificationChunkStatus;
                }
            }
            return null;
        }
    }

    /* loaded from: classes15.dex */
    public enum NotificationStatusCode {
        NO_ERROR(0),
        UNKNOWN_COMMAND(SyslogConstants.LOG_LOCAL4);

        private final int code;

        NotificationStatusCode(int code) {
            this.code = code;
        }

        public static NotificationStatusCode fromCode(int code) {
            for (NotificationStatusCode notificationStatusCode : values()) {
                if (notificationStatusCode.getCode() == code) {
                    return notificationStatusCode;
                }
            }
            return null;
        }

        public int getCode() {
            return this.code;
        }
    }
}
