package id.icapps.savera.service.devices.garmin.messages;

import id.icapps.savera.service.devices.garmin.FileType;
import id.icapps.savera.service.devices.garmin.messages.GFDIMessage;
import java.util.Random;

/* loaded from: classes8.dex */
public class CreateFileMessage extends GFDIMessage {
    private final int fileSize;
    private final FileType.FILETYPE filetype;
    private final boolean generateOutgoing;

    public CreateFileMessage(GFDIMessage.GarminMessage garminMessage, int fileSize, FileType.FILETYPE filetype) {
        this.fileSize = fileSize;
        this.filetype = filetype;
        this.garminMessage = garminMessage;
        this.statusMessage = getStatusMessage();
        this.generateOutgoing = false;
    }

    public CreateFileMessage(int fileSize, FileType.FILETYPE filetype) {
        this.garminMessage = GFDIMessage.GarminMessage.CREATE_FILE;
        this.fileSize = fileSize;
        this.filetype = filetype;
        this.statusMessage = getStatusMessage();
        this.generateOutgoing = true;
    }

    public static CreateFileMessage parseIncoming(GFDIMessage.MessageReader reader, GFDIMessage.GarminMessage garminMessage) {
        int fileSize = reader.readInt();
        int dataType = reader.readByte();
        int subType = reader.readByte();
        FileType.FILETYPE filetype = FileType.FILETYPE.fromDataTypeSubType(dataType, subType);
        reader.readShort();
        reader.readByte();
        reader.readByte();
        reader.readShort();
        return new CreateFileMessage(garminMessage, fileSize, filetype);
    }

    @Override // id.icapps.savera.service.devices.garmin.messages.GFDIMessage
    protected boolean generateOutgoing() {
        Random random = new Random();
        MessageWriter writer = new MessageWriter(this.response);
        writer.writeShort(0);
        writer.writeShort(this.garminMessage.getId());
        writer.writeInt(this.fileSize);
        writer.writeByte(this.filetype.getType());
        writer.writeByte(this.filetype.getSubType());
        writer.writeShort(0);
        writer.writeByte(0);
        writer.writeByte(0);
        writer.writeShort(65535);
        writer.writeShort(0);
        writer.writeLong(random.nextLong());
        return this.generateOutgoing;
    }
}
