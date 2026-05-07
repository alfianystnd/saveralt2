package id.icapps.savera.service.devices.garmin.messages.status;

import id.icapps.savera.service.devices.garmin.messages.GFDIMessage;
import id.icapps.savera.service.devices.garmin.messages.MessageWriter;

/* loaded from: classes15.dex */
public class FileTransferDataStatusMessage extends GFDIStatusMessage {
    private final int dataOffset;
    private final boolean sendOutgoing;
    private final GFDIMessage.Status status;
    private final TransferStatus transferStatus;

    public FileTransferDataStatusMessage(GFDIMessage.GarminMessage garminMessage, GFDIMessage.Status status, TransferStatus transferStatus, int dataOffset) {
        this(garminMessage, status, transferStatus, dataOffset, true);
    }

    public FileTransferDataStatusMessage(GFDIMessage.GarminMessage garminMessage, GFDIMessage.Status status, TransferStatus transferStatus, int dataOffset, boolean sendOutgoing) {
        this.garminMessage = garminMessage;
        this.status = status;
        this.transferStatus = transferStatus;
        this.dataOffset = dataOffset;
        this.sendOutgoing = sendOutgoing;
    }

    public static FileTransferDataStatusMessage parseIncoming(GFDIMessage.MessageReader reader, GFDIMessage.GarminMessage garminMessage) {
        GFDIMessage.Status status = GFDIMessage.Status.fromCode(reader.readByte());
        if (!status.equals(GFDIMessage.Status.ACK)) {
            return null;
        }
        TransferStatus transferStatus = TransferStatus.fromId(reader.readByte());
        int dataOffset = reader.readInt();
        if (!TransferStatus.OK.equals(transferStatus)) {
            LOG.warn("Received {} / {} for message {}", status, transferStatus, garminMessage);
        } else {
            LOG.info("Received {} / {} for message {}", status, transferStatus, garminMessage);
        }
        return new FileTransferDataStatusMessage(garminMessage, status, transferStatus, dataOffset, false);
    }

    public int getDataOffset() {
        return this.dataOffset;
    }

    public boolean canProceed() {
        return this.status.equals(GFDIMessage.Status.ACK) && this.transferStatus.equals(TransferStatus.OK);
    }

    @Override // id.icapps.savera.service.devices.garmin.messages.status.GFDIStatusMessage, id.icapps.savera.service.devices.garmin.messages.GFDIMessage
    protected boolean generateOutgoing() {
        MessageWriter writer = new MessageWriter(this.response);
        writer.writeShort(0);
        writer.writeShort(GFDIMessage.GarminMessage.RESPONSE.getId());
        writer.writeShort(this.garminMessage.getId());
        writer.writeByte(this.status.ordinal());
        writer.writeByte(this.transferStatus.ordinal());
        writer.writeInt(this.dataOffset);
        return this.sendOutgoing;
    }

    /* loaded from: classes15.dex */
    public enum TransferStatus {
        OK,
        RESEND,
        ABORT,
        CRC_MISMATCH,
        OFFSET_MISMATCH,
        SYNC_PAUSED;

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
