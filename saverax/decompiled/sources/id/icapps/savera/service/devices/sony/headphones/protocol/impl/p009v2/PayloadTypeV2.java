package id.icapps.savera.service.devices.sony.headphones.protocol.impl.p009v2;

import id.icapps.savera.service.devices.sony.headphones.protocol.MessageType;

/* loaded from: classes17.dex */
public enum PayloadTypeV2 {
    AUDIO_CODEC_REQUEST(MessageType.COMMAND_1, 18),
    AUDIO_CODEC_REPLY(MessageType.COMMAND_1, 19),
    AUDIO_CODEC_NOTIFY(MessageType.COMMAND_1, 21),
    BATTERY_LEVEL_REQUEST(MessageType.COMMAND_1, 34),
    BATTERY_LEVEL_REPLY(MessageType.COMMAND_1, 35),
    POWER_SET(MessageType.COMMAND_1, 36),
    BATTERY_LEVEL_NOTIFY(MessageType.COMMAND_1, 37),
    AUTOMATIC_POWER_OFF_GET(MessageType.COMMAND_1, 38),
    AUTOMATIC_POWER_OFF_RET(MessageType.COMMAND_1, 39),
    AUTOMATIC_POWER_OFF_SET(MessageType.COMMAND_1, 40),
    AUTOMATIC_POWER_OFF_NOTIFY(MessageType.COMMAND_1, 41),
    AMBIENT_SOUND_CONTROL_BUTTON_MODE_GET(MessageType.COMMAND_1, 250),
    AMBIENT_SOUND_CONTROL_BUTTON_MODE_RET(MessageType.COMMAND_1, 251),
    AMBIENT_SOUND_CONTROL_BUTTON_MODE_SET(MessageType.COMMAND_1, 252),
    AMBIENT_SOUND_CONTROL_BUTTON_MODE_NOTIFY(MessageType.COMMAND_1, 253),
    UNKNOWN(MessageType.UNKNOWN, 255);

    private final byte code;
    private final MessageType messageType;

    PayloadTypeV2(MessageType messageType, int code) {
        this.messageType = messageType;
        this.code = (byte) code;
    }

    public MessageType getMessageType() {
        return this.messageType;
    }

    public byte getCode() {
        return this.code;
    }

    public static PayloadTypeV2 fromCode(MessageType messageType, byte code) {
        for (PayloadTypeV2 payloadType : values()) {
            if (messageType.equals(payloadType.messageType) && payloadType.code == code) {
                return payloadType;
            }
        }
        return UNKNOWN;
    }
}
