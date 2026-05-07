package id.icapps.savera.service.devices.garmin.messages.status;

import id.icapps.savera.service.devices.garmin.messages.AuthNegotiationMessage;
import id.icapps.savera.service.devices.garmin.messages.GFDIMessage;
import id.icapps.savera.service.devices.garmin.messages.MessageWriter;
import java.util.EnumSet;
import org.apache.commons.lang3.EnumUtils;

/* loaded from: classes15.dex */
public class AuthNegotiationStatusMessage extends GFDIStatusMessage {
    private final EnumSet<AuthNegotiationMessage.AuthFlags> authFlags;
    private final AuthNegotiationStatus authNegotiationStatus;
    private final boolean sendOutgoing;
    private final GFDIMessage.Status status;
    private final int unknown;

    public AuthNegotiationStatusMessage(GFDIMessage.GarminMessage garminMessage, GFDIMessage.Status status, AuthNegotiationStatus authNegotiationStatus, int unknown, EnumSet<AuthNegotiationMessage.AuthFlags> authFlags) {
        this(garminMessage, status, authNegotiationStatus, unknown, authFlags, true);
    }

    public AuthNegotiationStatusMessage(GFDIMessage.GarminMessage garminMessage, GFDIMessage.Status status, AuthNegotiationStatus authNegotiationStatus, int unknown, EnumSet<AuthNegotiationMessage.AuthFlags> authFlags, boolean sendOutgoing) {
        this.garminMessage = garminMessage;
        this.status = status;
        this.authNegotiationStatus = authNegotiationStatus;
        this.unknown = unknown;
        this.authFlags = authFlags;
        this.sendOutgoing = sendOutgoing;
    }

    public static AuthNegotiationStatusMessage parseIncoming(GFDIMessage.MessageReader reader, GFDIMessage.GarminMessage garminMessage) {
        GFDIMessage.Status status = GFDIMessage.Status.fromCode(reader.readByte());
        int authNegotiationStatusCode = reader.readByte();
        AuthNegotiationStatus authNegotiationStatus = AuthNegotiationStatus.fromCode(authNegotiationStatusCode);
        if (authNegotiationStatus == null) {
            LOG.warn("Unknown auth negotiation status code {}", Integer.valueOf(authNegotiationStatusCode));
            return null;
        }
        int unk = reader.readByte();
        EnumSet<AuthNegotiationMessage.AuthFlags> authFlags = AuthNegotiationMessage.AuthFlags.fromBitMask(reader.readInt());
        switch (authNegotiationStatus) {
            case GUESS_OK:
                LOG.info("Received {}/{} for message {} unkByte: {}, flags: {}", status, authNegotiationStatus, garminMessage, Integer.valueOf(unk), authFlags);
                break;
            default:
                LOG.warn("Received {}/{} for message {} unkByte: {}, flags: {}", status, authNegotiationStatus, garminMessage, Integer.valueOf(unk), authFlags);
                break;
        }
        return new AuthNegotiationStatusMessage(garminMessage, status, authNegotiationStatus, unk, authFlags, false);
    }

    @Override // id.icapps.savera.service.devices.garmin.messages.status.GFDIStatusMessage, id.icapps.savera.service.devices.garmin.messages.GFDIMessage
    protected boolean generateOutgoing() {
        MessageWriter writer = new MessageWriter(this.response);
        writer.writeShort(0);
        writer.writeShort(GFDIMessage.GarminMessage.RESPONSE.getId());
        writer.writeShort(this.garminMessage.getId());
        writer.writeByte(this.status.ordinal());
        writer.writeByte(this.authNegotiationStatus.ordinal());
        writer.writeByte(this.unknown);
        writer.writeInt((int) EnumUtils.generateBitVector(AuthNegotiationMessage.AuthFlags.class, this.authFlags));
        return this.sendOutgoing;
    }

    /* loaded from: classes15.dex */
    public enum AuthNegotiationStatus {
        GUESS_OK,
        GUESS_KO;

        public static AuthNegotiationStatus fromCode(int code) {
            for (AuthNegotiationStatus authNegotiationStatus : values()) {
                if (authNegotiationStatus.ordinal() == code) {
                    return authNegotiationStatus;
                }
            }
            return null;
        }
    }
}
