package id.icapps.savera.service.devices.garmin.messages.status;

import id.icapps.savera.service.devices.garmin.messages.GFDIMessage;

/* loaded from: classes15.dex */
public class UploadRequestStatusMessage extends GFDIStatusMessage {
    private final int crcSeed;
    private final int dataOffset;
    private final int maxFileSize;
    private final GFDIMessage.Status status;
    private final UploadStatus uploadStatus;

    public UploadRequestStatusMessage(GFDIMessage.GarminMessage garminMessage, GFDIMessage.Status status, UploadStatus uploadStatus, int dataOffset, int maxFileSize, int crcSeed) {
        this.garminMessage = garminMessage;
        this.status = status;
        this.uploadStatus = uploadStatus;
        this.dataOffset = dataOffset;
        this.maxFileSize = maxFileSize;
        this.crcSeed = crcSeed;
    }

    public static UploadRequestStatusMessage parseIncoming(GFDIMessage.MessageReader reader, GFDIMessage.GarminMessage garminMessage) {
        GFDIMessage.Status status = GFDIMessage.Status.fromCode(reader.readByte());
        if (!status.equals(GFDIMessage.Status.ACK)) {
            return null;
        }
        UploadStatus uploadStatus = UploadStatus.fromId(reader.readByte());
        int dataOffset = reader.readInt();
        int maxFileSize = reader.readInt();
        int crcSeed = reader.readShort();
        if (!UploadStatus.OK.equals(uploadStatus)) {
            LOG.warn("Received {} / {} for message {}", status, uploadStatus, garminMessage);
        } else {
            LOG.info("Received {} / {} for message {}", status, uploadStatus, garminMessage);
        }
        return new UploadRequestStatusMessage(garminMessage, status, uploadStatus, dataOffset, maxFileSize, crcSeed);
    }

    public int getDataOffset() {
        return this.dataOffset;
    }

    public int getCrcSeed() {
        return this.crcSeed;
    }

    public boolean canProceed() {
        return this.status.equals(GFDIMessage.Status.ACK) && this.uploadStatus.equals(UploadStatus.OK);
    }

    /* loaded from: classes15.dex */
    public enum UploadStatus {
        OK,
        INDEX_UNKNOWN,
        INDEX_NOT_WRITEABLE,
        NO_SPACE_LEFT,
        INVALID,
        NOT_READY,
        CRC_INCORRECT;

        public static UploadStatus fromId(int id2) {
            for (UploadStatus uploadStatus : values()) {
                if (uploadStatus.ordinal() == id2) {
                    return uploadStatus;
                }
            }
            return null;
        }
    }
}
