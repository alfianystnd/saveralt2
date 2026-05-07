package id.icapps.savera.service.devices.garmin.messages;

import id.icapps.savera.service.devices.garmin.messages.GFDIMessage;

/* loaded from: classes8.dex */
public class DownloadRequestMessage extends GFDIMessage {
    private final int crcSeed;
    private final int dataOffset;
    private final int dataSize;
    private final int fileIndex;
    private final REQUEST_TYPE requestType;

    /* loaded from: classes8.dex */
    public enum REQUEST_TYPE {
        CONTINUE,
        NEW
    }

    public DownloadRequestMessage(GFDIMessage.GarminMessage garminMessage, int fileIndex, int size, REQUEST_TYPE requestType, int crcSeed, int dataSize, int dataOffset) {
        this.requestType = requestType;
        this.crcSeed = crcSeed;
        this.dataSize = dataSize;
        this.dataOffset = dataOffset;
        this.garminMessage = garminMessage;
        this.fileIndex = fileIndex;
        this.statusMessage = getStatusMessage();
    }

    public DownloadRequestMessage(int fileIndex, int dataSize, REQUEST_TYPE requestType, int crcSeed, int dataOffset) {
        this(GFDIMessage.GarminMessage.DOWNLOAD_REQUEST, fileIndex, dataSize, requestType, crcSeed, dataSize, dataOffset);
    }

    @Override // id.icapps.savera.service.devices.garmin.messages.GFDIMessage
    protected boolean generateOutgoing() {
        MessageWriter writer = new MessageWriter(this.response);
        writer.writeShort(0);
        writer.writeShort(this.garminMessage.getId());
        writer.writeShort(this.fileIndex);
        writer.writeInt(this.dataOffset);
        writer.writeByte(this.requestType.ordinal());
        writer.writeShort(this.crcSeed);
        writer.writeInt(this.dataSize);
        return true;
    }
}
