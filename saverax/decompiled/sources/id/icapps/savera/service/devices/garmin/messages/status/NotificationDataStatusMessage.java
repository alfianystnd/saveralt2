package id.icapps.savera.service.devices.garmin.messages.status;

import id.icapps.savera.service.devices.garmin.messages.GFDIMessage;

/* loaded from: classes15.dex */
public class NotificationDataStatusMessage extends GFDIStatusMessage {
    private final GFDIMessage.Status status;
    private final TransferStatus transferStatus;

    public NotificationDataStatusMessage(GFDIMessage.GarminMessage garminMessage, GFDIMessage.Status status, TransferStatus transferStatus) {
        this.garminMessage = garminMessage;
        this.status = status;
        this.transferStatus = transferStatus;
    }

    public static NotificationDataStatusMessage parseIncoming(GFDIMessage.MessageReader reader, GFDIMessage.GarminMessage garminMessage) {
        GFDIMessage.Status status = GFDIMessage.Status.fromCode(reader.readByte());
        if (!status.equals(GFDIMessage.Status.ACK)) {
            return null;
        }
        TransferStatus transferStatus = TransferStatus.fromId(reader.readByte());
        if (!TransferStatus.OK.equals(transferStatus)) {
            LOG.warn("Received {} / {} for message {}", status, transferStatus, garminMessage);
        } else {
            LOG.info("Received {} / {} for message {}", status, transferStatus, garminMessage);
        }
        return new NotificationDataStatusMessage(garminMessage, status, transferStatus);
    }

    public boolean canProceed() {
        return this.status.equals(GFDIMessage.Status.ACK) && this.transferStatus.equals(TransferStatus.OK);
    }

    /* loaded from: classes15.dex */
    public enum TransferStatus {
        OK,
        RESEND,
        ABORT,
        CRC_MISMATCH,
        OFFSET_MISMATCH;

        public static TransferStatus fromId(int id2) {
            for (TransferStatus transferStatus : values()) {
                if (transferStatus.ordinal() == id2) {
                    return transferStatus;
                }
            }
            return null;
        }
    }
}
