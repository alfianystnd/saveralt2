package id.icapps.savera.service.devices.sony.headphones.protocol;

/* loaded from: classes9.dex */
public enum MessageType {
    ACK(1),
    COMMAND_1(12),
    COMMAND_2(14),
    UNKNOWN(255);

    private final byte code;

    MessageType(int code) {
        this.code = (byte) code;
    }

    public byte getCode() {
        return this.code;
    }

    public static MessageType fromCode(byte code) {
        for (MessageType messageType : values()) {
            if (messageType.code == code) {
                return messageType;
            }
        }
        return UNKNOWN;
    }
}
