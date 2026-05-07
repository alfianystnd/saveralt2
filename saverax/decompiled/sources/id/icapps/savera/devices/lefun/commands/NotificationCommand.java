package id.icapps.savera.devices.lefun.commands;

import java.nio.ByteBuffer;

/* loaded from: classes15.dex */
public class NotificationCommand extends BaseCommand {
    public static final byte EXTENDED_SERVICE_TYPE_FACEBOOK = 1;
    public static final byte EXTENDED_SERVICE_TYPE_KAKAOTALK = 6;
    public static final byte EXTENDED_SERVICE_TYPE_LINE = 5;
    public static final byte EXTENDED_SERVICE_TYPE_LINKEDIN = 3;
    public static final byte EXTENDED_SERVICE_TYPE_TWITTER = 2;
    public static final byte EXTENDED_SERVICE_TYPE_WHATSAPP = 4;
    public static final int MAX_MESSAGE_LENGTH = 254;
    public static final int MAX_PAYLOAD_LENGTH = 13;
    public static final byte SERVICE_TYPE_CALL = 0;
    public static final byte SERVICE_TYPE_EXTENDED = 4;
    public static final byte SERVICE_TYPE_QQ = 2;
    public static final byte SERVICE_TYPE_TEXT = 1;
    public static final byte SERVICE_TYPE_WECHAT = 3;
    private byte currentPiece;
    private byte extendedServiceType;
    private byte[] payload;
    private byte serviceType;
    private byte totalPieces;

    public int getServiceType() {
        return getLowestSetBitIndex(this.serviceType);
    }

    public void setServiceType(int type) {
        if (type < 0 || type > 4) {
            throw new IllegalArgumentException("Invalid service type");
        }
        this.serviceType = (byte) (1 << type);
    }

    public byte getTotalPieces() {
        return this.totalPieces;
    }

    public void setTotalPieces(byte totalPieces) {
        if (totalPieces == 0) {
            throw new IllegalArgumentException("Total pieces must not be 0");
        }
        this.totalPieces = totalPieces;
    }

    public byte getCurrentPiece() {
        return this.currentPiece;
    }

    public void setCurrentPiece(byte currentPiece) {
        if (currentPiece == 0) {
            throw new IllegalArgumentException("Current piece must not be 0");
        }
        this.currentPiece = currentPiece;
    }

    public byte getExtendedServiceType() {
        return this.extendedServiceType;
    }

    public void setExtendedServiceType(byte extendedServiceType) {
        this.extendedServiceType = extendedServiceType;
    }

    public byte[] getPayload() {
        return this.payload;
    }

    public void setPayload(byte[] payload) {
        if (payload == null) {
            throw new IllegalArgumentException("Payload must not be null");
        }
        if (payload.length > 13) {
            throw new IllegalArgumentException("Payload is too long");
        }
        this.payload = payload;
    }

    @Override // id.icapps.savera.devices.lefun.commands.BaseCommand
    protected void deserializeParams(byte id2, ByteBuffer params) {
        throw new UnsupportedOperationException();
    }

    @Override // id.icapps.savera.devices.lefun.commands.BaseCommand
    protected byte serializeParams(ByteBuffer params) {
        boolean hasExtendedServiceType = ((this.serviceType & 16) == 0 || (this.extendedServiceType & 15) == 0) ? false : true;
        int maxPayloadLength = hasExtendedServiceType ? 13 - 1 : 13;
        if (this.payload.length > maxPayloadLength) {
            throw new IllegalStateException("Payload is too long");
        }
        params.put(this.serviceType);
        params.put(this.totalPieces);
        params.put(this.currentPiece);
        if (hasExtendedServiceType) {
            params.put(this.extendedServiceType);
        }
        params.put(this.payload);
        return (byte) 23;
    }
}
