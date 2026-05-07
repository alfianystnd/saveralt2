package id.icapps.savera.service.devices.garmin.messages.status;

import id.icapps.savera.service.devices.garmin.messages.GFDIMessage;

/* loaded from: classes15.dex */
public abstract class GFDIStatusMessage extends GFDIMessage {
    private GFDIMessage.Status status;

    public static GFDIStatusMessage parseIncoming(GFDIMessage.MessageReader reader, GFDIMessage.GarminMessage garminMessage) {
        int originalMessageType = reader.readShort();
        GFDIMessage.GarminMessage originalGarminMessage = GFDIMessage.GarminMessage.fromId(originalMessageType);
        if (GFDIMessage.GarminMessage.PROTOBUF_REQUEST.equals(originalGarminMessage) || GFDIMessage.GarminMessage.PROTOBUF_RESPONSE.equals(originalGarminMessage)) {
            return ProtobufStatusMessage.parseIncoming(reader, originalGarminMessage);
        }
        if (GFDIMessage.GarminMessage.NOTIFICATION_DATA.equals(originalGarminMessage)) {
            return NotificationDataStatusMessage.parseIncoming(reader, originalGarminMessage);
        }
        if (GFDIMessage.GarminMessage.UPLOAD_REQUEST.equals(originalGarminMessage)) {
            return UploadRequestStatusMessage.parseIncoming(reader, originalGarminMessage);
        }
        if (GFDIMessage.GarminMessage.DOWNLOAD_REQUEST.equals(originalGarminMessage)) {
            return DownloadRequestStatusMessage.parseIncoming(reader, originalGarminMessage);
        }
        if (GFDIMessage.GarminMessage.FILE_TRANSFER_DATA.equals(originalGarminMessage)) {
            return FileTransferDataStatusMessage.parseIncoming(reader, originalGarminMessage);
        }
        if (GFDIMessage.GarminMessage.CREATE_FILE.equals(originalGarminMessage)) {
            return CreateFileStatusMessage.parseIncoming(reader, originalGarminMessage);
        }
        if (GFDIMessage.GarminMessage.SUPPORTED_FILE_TYPES_REQUEST.equals(originalGarminMessage)) {
            SupportedFileTypesStatusMessage supportedFileTypesStatusMessage = SupportedFileTypesStatusMessage.parseIncoming(reader, garminMessage);
            LOG.info("{}", supportedFileTypesStatusMessage);
            return supportedFileTypesStatusMessage;
        }
        if (GFDIMessage.GarminMessage.SET_FILE_FLAG.equals(originalGarminMessage)) {
            return SetFileFlagsStatusMessage.parseIncoming(reader, garminMessage);
        }
        if (GFDIMessage.GarminMessage.FIT_DEFINITION.equals(originalGarminMessage)) {
            return FitDefinitionStatusMessage.parseIncoming(reader, originalGarminMessage);
        }
        if (GFDIMessage.GarminMessage.FIT_DATA.equals(originalGarminMessage)) {
            return FitDataStatusMessage.parseIncoming(reader, originalGarminMessage);
        }
        if (GFDIMessage.GarminMessage.AUTH_NEGOTIATION.equals(originalGarminMessage)) {
            return AuthNegotiationStatusMessage.parseIncoming(reader, originalGarminMessage);
        }
        GFDIMessage.Status status = GFDIMessage.Status.fromCode(reader.readByte());
        if (GFDIMessage.Status.ACK == status) {
            LOG.info("Received ACK for message {}", originalGarminMessage);
        } else {
            LOG.warn("Received {} for message {}", status, originalGarminMessage == null ? Integer.valueOf(originalMessageType) : originalGarminMessage.name());
        }
        return new GenericStatusMessage(originalGarminMessage, status, false);
    }

    @Override // id.icapps.savera.service.devices.garmin.messages.GFDIMessage
    protected boolean generateOutgoing() {
        return false;
    }

    protected GFDIMessage.Status getStatus() {
        return this.status;
    }
}
