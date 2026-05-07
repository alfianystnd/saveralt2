package id.icapps.savera.service.devices.garmin.messages;

import id.icapps.savera.service.devices.garmin.messages.GFDIMessage;

/* loaded from: classes8.dex */
public class UploadRequestMessage extends GFDIMessage {
    private final int crcSeed;
    private final int dataOffset;
    private final int fileIndex;
    private final boolean generateOutgoing;
    private final int size;

    public UploadRequestMessage(GFDIMessage.GarminMessage garminMessage, int fileIndex, int size, int dataOffset, int crcSeed) {
        this.garminMessage = garminMessage;
        this.fileIndex = fileIndex;
        this.size = size;
        this.dataOffset = dataOffset;
        this.crcSeed = crcSeed;
        this.statusMessage = getStatusMessage();
        this.generateOutgoing = false;
    }

    public UploadRequestMessage(int fileIndex, int size) {
        this.garminMessage = GFDIMessage.GarminMessage.UPLOAD_REQUEST;
        this.fileIndex = fileIndex;
        this.size = size;
        this.dataOffset = 0;
        this.crcSeed = 0;
        this.statusMessage = getStatusMessage();
        this.generateOutgoing = true;
    }

    @Override // id.icapps.savera.service.devices.garmin.messages.GFDIMessage
    protected boolean generateOutgoing() {
        MessageWriter writer = new MessageWriter(this.response);
        writer.writeShort(0);
        writer.writeShort(this.garminMessage.getId());
        writer.writeShort(this.fileIndex);
        writer.writeInt(this.size);
        writer.writeInt(this.dataOffset);
        writer.writeShort(this.crcSeed);
        return this.generateOutgoing;
    }
}
