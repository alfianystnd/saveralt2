package id.icapps.savera.service.devices.garmin.messages.status;

import id.icapps.savera.service.devices.garmin.messages.GFDIMessage;
import id.icapps.savera.service.devices.garmin.messages.SetFileFlagsMessage;
import java.util.EnumSet;

/* loaded from: classes15.dex */
public class SetFileFlagsStatusMessage extends GFDIStatusMessage {
    private final EnumSet<SetFileFlagsMessage.FileFlags> fileFlags;
    private final int fileIdentifier;
    private final FlagsStatus flagsStatus;
    private final GFDIMessage.Status status;

    public SetFileFlagsStatusMessage(GFDIMessage.GarminMessage garminMessage, GFDIMessage.Status status, FlagsStatus flagsStatus, int fileIdentifier, EnumSet<SetFileFlagsMessage.FileFlags> fileFlags) {
        this.garminMessage = garminMessage;
        this.status = status;
        this.flagsStatus = flagsStatus;
        this.fileIdentifier = fileIdentifier;
        this.fileFlags = fileFlags;
    }

    public static SetFileFlagsStatusMessage parseIncoming(GFDIMessage.MessageReader reader, GFDIMessage.GarminMessage garminMessage) {
        GFDIMessage.Status status = GFDIMessage.Status.fromCode(reader.readByte());
        if (!status.equals(GFDIMessage.Status.ACK)) {
            return null;
        }
        FlagsStatus flagsStatus = FlagsStatus.fromCode(reader.readByte());
        int originalFileIdentifier = reader.readShort() + 1;
        EnumSet<SetFileFlagsMessage.FileFlags> fileFlags = SetFileFlagsMessage.FileFlags.fromBitMask(reader.readByte());
        if (!FlagsStatus.APPLIED.equals(flagsStatus)) {
            LOG.warn("Received {} / {} for file identifier {} and flags {} - message {}", status, flagsStatus, Integer.valueOf(originalFileIdentifier), fileFlags, garminMessage);
        } else {
            LOG.info("Received {} / {} for file identifier {} and flags {} - message {}", status, flagsStatus, Integer.valueOf(originalFileIdentifier), fileFlags, garminMessage);
        }
        return new SetFileFlagsStatusMessage(garminMessage, status, flagsStatus, originalFileIdentifier, fileFlags);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes15.dex */
    public enum FlagsStatus {
        APPLIED,
        ERROR;

        public static FlagsStatus fromCode(int code) {
            for (FlagsStatus status : values()) {
                if (status.ordinal() == code) {
                    return status;
                }
            }
            throw new IllegalArgumentException("Unknown FlagsStatus code " + code);
        }
    }
}
