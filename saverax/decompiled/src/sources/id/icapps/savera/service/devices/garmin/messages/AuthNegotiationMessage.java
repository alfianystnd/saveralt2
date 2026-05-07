package id.icapps.savera.service.devices.garmin.messages;

import id.icapps.savera.service.devices.garmin.messages.GFDIMessage;
import id.icapps.savera.service.devices.garmin.messages.status.AuthNegotiationStatusMessage;
import java.util.EnumSet;
import org.apache.commons.lang3.EnumUtils;

/* loaded from: classes8.dex */
public class AuthNegotiationMessage extends GFDIMessage {
    private final EnumSet<AuthFlags> requestedAuthFlags;
    private final int unknown;

    public AuthNegotiationMessage(GFDIMessage.GarminMessage garminMessage, int unknown, EnumSet<AuthFlags> requestedAuthFlags) {
        this.garminMessage = garminMessage;
        this.unknown = unknown;
        this.requestedAuthFlags = requestedAuthFlags;
        LOG.info("Message {}, unkByte: {}, flags: {}", garminMessage, Integer.valueOf(unknown), requestedAuthFlags);
        this.statusMessage = new AuthNegotiationStatusMessage(garminMessage, GFDIMessage.Status.ACK, AuthNegotiationStatusMessage.AuthNegotiationStatus.GUESS_OK, this.unknown, requestedAuthFlags);
    }

    public static AuthNegotiationMessage parseIncoming(GFDIMessage.MessageReader reader, GFDIMessage.GarminMessage garminMessage) {
        int unk = reader.readByte();
        EnumSet<AuthFlags> authFlags = AuthFlags.fromBitMask(reader.readInt());
        return new AuthNegotiationMessage(garminMessage, unk, authFlags);
    }

    @Override // id.icapps.savera.service.devices.garmin.messages.GFDIMessage
    protected boolean generateOutgoing() {
        MessageWriter writer = new MessageWriter(this.response);
        writer.writeShort(0);
        writer.writeShort(this.garminMessage.getId());
        writer.writeByte(0);
        writer.writeInt((int) EnumUtils.generateBitVector(AuthFlags.class, EnumSet.noneOf(AuthFlags.class)));
        return false;
    }

    /* loaded from: classes8.dex */
    public enum AuthFlags {
        UNK_00000001,
        UNK_00000010,
        UNK_00000100,
        UNK_00001000,
        UNK_00010000,
        UNK_00100000,
        UNK_01000000,
        UNK_10000000;

        public static EnumSet<AuthFlags> fromBitMask(int code) {
            return EnumUtils.processBitVector(AuthFlags.class, code);
        }
    }
}
