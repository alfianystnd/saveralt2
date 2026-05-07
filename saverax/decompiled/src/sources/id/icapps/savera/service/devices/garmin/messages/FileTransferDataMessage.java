package id.icapps.savera.service.devices.garmin.messages;

import id.icapps.savera.service.devices.garmin.messages.GFDIMessage;
import id.icapps.savera.service.devices.garmin.messages.status.FileTransferDataStatusMessage;

/* loaded from: classes8.dex */
public class FileTransferDataMessage extends GFDIMessage {
    private final int crc;
    private final int dataOffset;
    private final byte[] message;
    private final boolean sendOutgoing;

    public FileTransferDataMessage(byte[] message, int dataOffset, int crc) {
        this(message, dataOffset, crc, true);
    }

    public FileTransferDataMessage(byte[] message, int dataOffset, int crc, boolean sendOutgoing) {
        this.garminMessage = GFDIMessage.GarminMessage.FILE_TRANSFER_DATA;
        this.dataOffset = dataOffset;
        this.crc = crc;
        this.message = message;
        this.statusMessage = new FileTransferDataStatusMessage(GFDIMessage.GarminMessage.FILE_TRANSFER_DATA, GFDIMessage.Status.ACK, FileTransferDataStatusMessage.TransferStatus.OK, dataOffset);
        this.sendOutgoing = sendOutgoing;
    }

    public static FileTransferDataMessage parseIncoming(GFDIMessage.MessageReader reader, GFDIMessage.GarminMessage garminMessage) {
        reader.readByte();
        int crc = reader.readShort();
        int dataOffset = reader.readInt();
        byte[] message = reader.readBytes(reader.remaining());
        return new FileTransferDataMessage(message, dataOffset, crc, false);
    }

    public byte[] getMessage() {
        return this.message;
    }

    public int getCrc() {
        return this.crc;
    }

    public int getDataOffset() {
        return this.dataOffset;
    }

    @Override // id.icapps.savera.service.devices.garmin.messages.GFDIMessage
    protected boolean generateOutgoing() {
        MessageWriter writer = new MessageWriter(this.response);
        writer.writeShort(0);
        writer.writeShort(this.garminMessage.getId());
        writer.writeByte(0);
        writer.writeShort(this.crc);
        writer.writeInt(this.dataOffset);
        writer.writeBytes(this.message);
        return this.sendOutgoing;
    }
}
