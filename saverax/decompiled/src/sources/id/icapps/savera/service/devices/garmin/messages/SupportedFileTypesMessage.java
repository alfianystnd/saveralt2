package id.icapps.savera.service.devices.garmin.messages;

import id.icapps.savera.service.devices.garmin.messages.GFDIMessage;

/* loaded from: classes8.dex */
public class SupportedFileTypesMessage extends GFDIMessage {
    public SupportedFileTypesMessage() {
        this.garminMessage = GFDIMessage.GarminMessage.SUPPORTED_FILE_TYPES_REQUEST;
    }

    @Override // id.icapps.savera.service.devices.garmin.messages.GFDIMessage
    protected boolean generateOutgoing() {
        MessageWriter writer = new MessageWriter(this.response);
        writer.writeShort(0);
        writer.writeShort(this.garminMessage.getId());
        return true;
    }
}
