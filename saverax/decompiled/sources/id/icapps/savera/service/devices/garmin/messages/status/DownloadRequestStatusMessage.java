package id.icapps.savera.service.devices.garmin.messages.status;

import id.icapps.savera.service.devices.garmin.messages.GFDIMessage;

/* loaded from: classes15.dex */
public class DownloadRequestStatusMessage extends GFDIStatusMessage {
    private final DownloadStatus downloadStatus;
    private final int maxFileSize;
    private final GFDIMessage.Status status;

    public DownloadRequestStatusMessage(GFDIMessage.GarminMessage garminMessage, GFDIMessage.Status status, DownloadStatus downloadStatus, int maxFileSize) {
        this.garminMessage = garminMessage;
        this.status = status;
        this.downloadStatus = downloadStatus;
        this.maxFileSize = maxFileSize;
    }

    public static DownloadRequestStatusMessage parseIncoming(GFDIMessage.MessageReader reader, GFDIMessage.GarminMessage garminMessage) {
        GFDIMessage.Status status = GFDIMessage.Status.fromCode(reader.readByte());
        if (!status.equals(GFDIMessage.Status.ACK)) {
            return null;
        }
        DownloadStatus downloadStatus = DownloadStatus.fromId(reader.readByte());
        int maxFileSize = reader.readInt();
        if (!DownloadStatus.OK.equals(downloadStatus)) {
            LOG.warn("Received {} / {} for message {}", status, downloadStatus, garminMessage);
        } else {
            LOG.info("Received {} / {} for message {}", status, downloadStatus, garminMessage);
        }
        return new DownloadRequestStatusMessage(garminMessage, status, downloadStatus, maxFileSize);
    }

    public int getMaxFileSize() {
        return this.maxFileSize;
    }

    public boolean canProceed() {
        return this.status.equals(GFDIMessage.Status.ACK) && this.downloadStatus.equals(DownloadStatus.OK);
    }

    /* loaded from: classes15.dex */
    public enum DownloadStatus {
        OK,
        INDEX_UNKNOWN,
        INDEX_NOT_READABLE,
        NO_SPACE_LEFT,
        INVALID,
        NOT_READY,
        CRC_INCORRECT;

        public static DownloadStatus fromId(int id2) {
            for (DownloadStatus downloadStatus : values()) {
                if (downloadStatus.ordinal() == id2) {
                    return downloadStatus;
                }
            }
            return null;
        }
    }
}
