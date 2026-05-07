package id.icapps.savera.service.devices.garmin.messages;

import id.icapps.savera.service.devices.garmin.messages.GFDIMessage;
import java.util.EnumSet;
import org.apache.commons.lang3.EnumUtils;

/* loaded from: classes8.dex */
public class SetFileFlagsMessage extends GFDIMessage {
    private final int fileIndex;
    private final FileFlags flags;

    public SetFileFlagsMessage(int fileIndex, FileFlags flags) {
        this.garminMessage = GFDIMessage.GarminMessage.SET_FILE_FLAG;
        this.fileIndex = fileIndex;
        this.flags = flags;
    }

    @Override // id.icapps.savera.service.devices.garmin.messages.GFDIMessage
    protected boolean generateOutgoing() {
        MessageWriter writer = new MessageWriter(this.response);
        writer.writeShort(0);
        writer.writeShort(this.garminMessage.getId());
        writer.writeShort(this.fileIndex);
        writer.writeByte((int) EnumUtils.generateBitVector(FileFlags.class, this.flags));
        return true;
    }

    /* loaded from: classes8.dex */
    public enum FileFlags {
        UNK_00000001,
        UNK_00000010,
        UNK_00000100,
        UNK_00001000,
        ARCHIVE;

        public static EnumSet<FileFlags> fromBitMask(int code) {
            return EnumUtils.processBitVector(FileFlags.class, code);
        }
    }
}
