package id.icapps.savera.service.devices.garmin.messages;

import id.icapps.savera.service.devices.garmin.messages.GFDIMessage;

/* loaded from: classes8.dex */
public class NotificationDataMessage extends GFDIMessage {
    private final byte[] chunk;
    private final int crc;
    private final int dataOffset;
    private final int messageSize;
    private final boolean sendOutgoing;

    public NotificationDataMessage(byte[] chunk, int messageSize, int dataOffset, int crc) {
        this(chunk, messageSize, dataOffset, crc, true);
    }

    public NotificationDataMessage(byte[] chunk, int messageSize, int dataOffset, int crc, boolean sendOutgoing) {
        this.garminMessage = GFDIMessage.GarminMessage.NOTIFICATION_DATA;
        this.dataOffset = dataOffset;
        this.crc = crc;
        this.chunk = chunk;
        this.messageSize = messageSize;
        this.sendOutgoing = sendOutgoing;
    }

    public int getCrc() {
        return this.crc;
    }

    @Override // id.icapps.savera.service.devices.garmin.messages.GFDIMessage
    protected boolean generateOutgoing() {
        MessageWriter writer = new MessageWriter(this.response);
        writer.writeShort(0);
        writer.writeShort(this.garminMessage.getId());
        writer.writeShort(this.messageSize);
        writer.writeShort(this.crc);
        writer.writeShort(this.dataOffset);
        writer.writeBytes(this.chunk);
        return this.sendOutgoing;
    }
}
