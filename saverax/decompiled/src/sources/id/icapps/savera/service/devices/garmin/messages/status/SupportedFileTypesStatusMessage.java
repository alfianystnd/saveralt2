package id.icapps.savera.service.devices.garmin.messages.status;

import id.icapps.savera.deviceevents.GBDeviceEvent;
import id.icapps.savera.service.devices.garmin.FileType;
import id.icapps.savera.service.devices.garmin.deviceevents.SupportedFileTypesDeviceEvent;
import id.icapps.savera.service.devices.garmin.messages.GFDIMessage;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/* loaded from: classes15.dex */
public class SupportedFileTypesStatusMessage extends GFDIStatusMessage {
    private final List<FileType> fileTypeInfoList;
    private final GFDIMessage.Status status;

    public SupportedFileTypesStatusMessage(GFDIMessage.GarminMessage garminMessage, GFDIMessage.Status status, List<FileType> fileTypeInfoList) {
        this.garminMessage = garminMessage;
        this.status = status;
        this.fileTypeInfoList = fileTypeInfoList;
    }

    public static SupportedFileTypesStatusMessage parseIncoming(GFDIMessage.MessageReader reader, GFDIMessage.GarminMessage garminMessage) {
        GFDIMessage.Status status = GFDIMessage.Status.fromCode(reader.readByte());
        if (!status.equals(GFDIMessage.Status.ACK)) {
            return null;
        }
        int typeCount = reader.readByte();
        List<FileType> types = new ArrayList<>(typeCount);
        for (int i = 0; i < typeCount; i++) {
            int fileDataType = reader.readByte();
            int fileSubType = reader.readByte();
            String garminDeviceFileType = reader.readString();
            FileType fileType = new FileType(fileDataType, fileSubType, garminDeviceFileType);
            if (fileType.getFileType() == null) {
                LOG.warn("Watch supports a filetype that we do not support: {}/{}: {}", Integer.valueOf(fileDataType), Integer.valueOf(fileSubType), garminDeviceFileType);
            } else {
                types.add(fileType);
            }
        }
        return new SupportedFileTypesStatusMessage(garminMessage, status, types);
    }

    @Override // id.icapps.savera.service.devices.garmin.messages.GFDIMessage
    public List<GBDeviceEvent> getGBDeviceEvent() {
        return Collections.singletonList(new SupportedFileTypesDeviceEvent(this.fileTypeInfoList));
    }
}
