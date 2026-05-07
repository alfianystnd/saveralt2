package id.icapps.savera.service.devices.garmin.messages.status;

import id.icapps.savera.service.devices.garmin.FileType;
import id.icapps.savera.service.devices.garmin.messages.GFDIMessage;

/* loaded from: classes15.dex */
public class CreateFileStatusMessage extends GFDIStatusMessage {
    private final CreateStatus createStatus;
    private final int fileIndex;
    private final int fileNumber;
    private final FileType.FILETYPE filetype;
    private final GFDIMessage.Status status;

    public CreateFileStatusMessage(GFDIMessage.GarminMessage garminMessage, GFDIMessage.Status status, CreateStatus createStatus, int fileIndex, FileType.FILETYPE filetype, int fileNumber) {
        this.garminMessage = garminMessage;
        this.status = status;
        this.createStatus = createStatus;
        this.fileIndex = fileIndex;
        this.filetype = filetype;
        this.fileNumber = fileNumber;
    }

    public static CreateFileStatusMessage parseIncoming(GFDIMessage.MessageReader reader, GFDIMessage.GarminMessage garminMessage) {
        GFDIMessage.Status status = GFDIMessage.Status.fromCode(reader.readByte());
        if (!status.equals(GFDIMessage.Status.ACK)) {
            return null;
        }
        CreateStatus createStatus = CreateStatus.fromId(reader.readByte());
        int fileIndex = reader.readShort();
        int dataType = reader.readByte();
        int subType = reader.readByte();
        FileType.FILETYPE filetype = FileType.FILETYPE.fromDataTypeSubType(dataType, subType);
        int fileNumber = reader.readShort();
        if (!CreateStatus.OK.equals(createStatus)) {
            LOG.warn("Received {} / {} for message {}", status, createStatus, garminMessage);
        } else {
            LOG.info("Received {} / {} for message {}", status, createStatus, garminMessage);
        }
        return new CreateFileStatusMessage(garminMessage, status, createStatus, fileIndex, filetype, fileNumber);
    }

    public int getFileIndex() {
        return this.fileIndex;
    }

    public int getFileNumber() {
        return this.fileNumber;
    }

    public boolean canProceed() {
        return this.status.equals(GFDIMessage.Status.ACK) && this.createStatus.equals(CreateStatus.OK);
    }

    /* loaded from: classes15.dex */
    public enum CreateStatus {
        OK,
        DUPLICATE,
        NO_SPACE,
        UNSUPPORTED,
        NO_SLOTS,
        NO_SPACE_FOR_TYPE;

        public static CreateStatus fromId(int id2) {
            for (CreateStatus createStatus : values()) {
                if (createStatus.ordinal() == id2) {
                    return createStatus;
                }
            }
            return null;
        }
    }
}
