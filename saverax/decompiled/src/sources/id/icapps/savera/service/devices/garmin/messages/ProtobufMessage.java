package id.icapps.savera.service.devices.garmin.messages;

import id.icapps.savera.service.devices.garmin.messages.GFDIMessage;
import id.icapps.savera.service.devices.garmin.messages.status.GenericStatusMessage;
import id.icapps.savera.service.devices.garmin.messages.status.ProtobufStatusMessage;

/* loaded from: classes8.dex */
public class ProtobufMessage extends GFDIMessage {
    private final int dataOffset;
    private final byte[] messageBytes;
    private final int protobufDataLength;
    private final int requestId;
    private final boolean sendOutgoing;
    private final int totalProtobufLength;

    public ProtobufMessage(GFDIMessage.GarminMessage garminMessage, int requestId, int dataOffset, int totalProtobufLength, int protobufDataLength, byte[] messageBytes, boolean sendOutgoing) {
        this.garminMessage = garminMessage;
        this.requestId = requestId;
        this.dataOffset = dataOffset;
        this.totalProtobufLength = totalProtobufLength;
        this.protobufDataLength = protobufDataLength;
        this.messageBytes = messageBytes;
        this.sendOutgoing = sendOutgoing;
        if (isComplete()) {
            this.statusMessage = new GenericStatusMessage(garminMessage, GFDIMessage.Status.ACK);
        } else {
            this.statusMessage = new ProtobufStatusMessage(garminMessage, GFDIMessage.Status.ACK, requestId, dataOffset, ProtobufStatusMessage.ProtobufChunkStatus.KEPT, ProtobufStatusMessage.ProtobufStatusCode.NO_ERROR);
        }
    }

    public ProtobufMessage(GFDIMessage.GarminMessage garminMessage, int requestId, int dataOffset, int totalProtobufLength, int protobufDataLength, byte[] messageBytes) {
        this(garminMessage, requestId, dataOffset, totalProtobufLength, protobufDataLength, messageBytes, true);
    }

    public void setStatusMessage(ProtobufStatusMessage protobufStatusMessage) {
        this.statusMessage = protobufStatusMessage;
    }

    public static ProtobufMessage parseIncoming(GFDIMessage.MessageReader reader, GFDIMessage.GarminMessage garminMessage) {
        int requestID = reader.readShort();
        int dataOffset = reader.readInt();
        int totalProtobufLength = reader.readInt();
        int protobufDataLength = reader.readInt();
        byte[] messageBytes = reader.readBytes(protobufDataLength);
        return new ProtobufMessage(garminMessage, requestID, dataOffset, totalProtobufLength, protobufDataLength, messageBytes, false);
    }

    public int getRequestId() {
        return this.requestId;
    }

    public GFDIMessage.GarminMessage getMessageType() {
        return this.garminMessage;
    }

    public int getDataOffset() {
        return this.dataOffset;
    }

    public int getTotalProtobufLength() {
        return this.totalProtobufLength;
    }

    public byte[] getMessageBytes() {
        return this.messageBytes;
    }

    public boolean isChunked() {
        return this.totalProtobufLength != this.protobufDataLength;
    }

    public boolean isComplete() {
        return this.dataOffset == 0 && !isChunked();
    }

    @Override // id.icapps.savera.service.devices.garmin.messages.GFDIMessage
    protected boolean generateOutgoing() {
        MessageWriter writer = new MessageWriter(this.response);
        writer.writeShort(0);
        writer.writeShort(this.garminMessage.getId());
        writer.writeShort(this.requestId);
        writer.writeInt(this.dataOffset);
        writer.writeInt(this.totalProtobufLength);
        writer.writeInt(this.protobufDataLength);
        writer.writeBytes(this.messageBytes);
        return this.sendOutgoing;
    }
}
