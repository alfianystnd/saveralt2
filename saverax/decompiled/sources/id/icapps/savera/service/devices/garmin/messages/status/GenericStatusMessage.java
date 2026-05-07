package id.icapps.savera.service.devices.garmin.messages.status;

import id.icapps.savera.service.devices.garmin.messages.GFDIMessage;
import id.icapps.savera.service.devices.garmin.messages.MessageWriter;

/* loaded from: classes15.dex */
public class GenericStatusMessage extends GFDIStatusMessage {
    private int messageType;
    private boolean sendOutgoing;
    private final GFDIMessage.Status status;

    public GenericStatusMessage(GFDIMessage.GarminMessage originalMessage, GFDIMessage.Status status) {
        this.garminMessage = originalMessage;
        this.status = status;
        this.sendOutgoing = true;
    }

    public GenericStatusMessage(GFDIMessage.GarminMessage originalMessage, GFDIMessage.Status status, boolean sendOutgoing) {
        this.garminMessage = originalMessage;
        this.status = status;
        this.sendOutgoing = sendOutgoing;
    }

    public GenericStatusMessage(int messageType, GFDIMessage.Status status) {
        this.messageType = messageType;
        this.status = status;
        this.sendOutgoing = false;
    }

    @Override // id.icapps.savera.service.devices.garmin.messages.status.GFDIStatusMessage, id.icapps.savera.service.devices.garmin.messages.GFDIMessage
    protected boolean generateOutgoing() {
        MessageWriter writer = new MessageWriter(this.response);
        writer.writeShort(0);
        writer.writeShort(GFDIMessage.GarminMessage.RESPONSE.getId());
        writer.writeShort(this.messageType != 0 ? this.messageType : this.garminMessage.getId());
        writer.writeByte(this.status.ordinal());
        return this.sendOutgoing;
    }
}
