package id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1;

import ch.qos.logback.core.net.SyslogConstants;
import id.icapps.savera.service.devices.sony.headphones.protocol.MessageType;

/* loaded from: classes16.dex */
public enum PayloadTypeV1 {
    INIT_REQUEST(MessageType.COMMAND_1, 0),
    INIT_REPLY(MessageType.COMMAND_1, 1),
    FW_VERSION_REQUEST(MessageType.COMMAND_1, 4),
    FW_VERSION_REPLY(MessageType.COMMAND_1, 5),
    INIT_2_REQUEST(MessageType.COMMAND_1, 6),
    INIT_2_REPLY(MessageType.COMMAND_1, 7),
    BATTERY_LEVEL_REQUEST(MessageType.COMMAND_1, 16),
    BATTERY_LEVEL_REPLY(MessageType.COMMAND_1, 17),
    BATTERY_LEVEL_NOTIFY(MessageType.COMMAND_1, 19),
    AUDIO_CODEC_REQUEST(MessageType.COMMAND_1, 24),
    AUDIO_CODEC_REPLY(MessageType.COMMAND_1, 25),
    AUDIO_CODEC_NOTIFY(MessageType.COMMAND_1, 27),
    POWER_OFF(MessageType.COMMAND_1, 34),
    SOUND_POSITION_OR_MODE_GET(MessageType.COMMAND_1, 70),
    SOUND_POSITION_OR_MODE_RET(MessageType.COMMAND_1, 71),
    SOUND_POSITION_OR_MODE_SET(MessageType.COMMAND_1, 72),
    SOUND_POSITION_OR_MODE_NOTIFY(MessageType.COMMAND_1, 73),
    EQUALIZER_GET(MessageType.COMMAND_1, 86),
    EQUALIZER_RET(MessageType.COMMAND_1, 87),
    EQUALIZER_SET(MessageType.COMMAND_1, 88),
    EQUALIZER_NOTIFY(MessageType.COMMAND_1, 89),
    AMBIENT_SOUND_CONTROL_GET(MessageType.COMMAND_1, 102),
    AMBIENT_SOUND_CONTROL_RET(MessageType.COMMAND_1, 103),
    AMBIENT_SOUND_CONTROL_SET(MessageType.COMMAND_1, 104),
    AMBIENT_SOUND_CONTROL_NOTIFY(MessageType.COMMAND_1, 105),
    VOLUME_GET(MessageType.COMMAND_1, 166),
    VOLUME_RET(MessageType.COMMAND_1, 167),
    VOLUME_SET(MessageType.COMMAND_1, SyslogConstants.LOG_LOCAL5),
    VOLUME_NOTIFY(MessageType.COMMAND_1, 169),
    NOISE_CANCELLING_OPTIMIZER_START(MessageType.COMMAND_1, 132),
    NOISE_CANCELLING_OPTIMIZER_STATUS(MessageType.COMMAND_1, 133),
    NOISE_CANCELLING_OPTIMIZER_STATE_GET(MessageType.COMMAND_1, 134),
    NOISE_CANCELLING_OPTIMIZER_STATE_RET(MessageType.COMMAND_1, 135),
    NOISE_CANCELLING_OPTIMIZER_STATE_NOTIFY(MessageType.COMMAND_1, 137),
    TOUCH_SENSOR_GET(MessageType.COMMAND_1, 214),
    TOUCH_SENSOR_RET(MessageType.COMMAND_1, 215),
    TOUCH_SENSOR_SET(MessageType.COMMAND_1, 216),
    TOUCH_SENSOR_NOTIFY(MessageType.COMMAND_1, 217),
    AUDIO_UPSAMPLING_GET(MessageType.COMMAND_1, 230),
    AUDIO_UPSAMPLING_RET(MessageType.COMMAND_1, 231),
    AUDIO_UPSAMPLING_SET(MessageType.COMMAND_1, 232),
    AUDIO_UPSAMPLING_NOTIFY(MessageType.COMMAND_1, 233),
    AUTOMATIC_POWER_OFF_BUTTON_MODE_GET(MessageType.COMMAND_1, 246),
    AUTOMATIC_POWER_OFF_BUTTON_MODE_RET(MessageType.COMMAND_1, 247),
    AUTOMATIC_POWER_OFF_BUTTON_MODE_SET(MessageType.COMMAND_1, 248),
    AUTOMATIC_POWER_OFF_BUTTON_MODE_NOTIFY(MessageType.COMMAND_1, 249),
    SPEAK_TO_CHAT_CONFIG_GET(MessageType.COMMAND_1, 250),
    SPEAK_TO_CHAT_CONFIG_RET(MessageType.COMMAND_1, 251),
    SPEAK_TO_CHAT_CONFIG_SET(MessageType.COMMAND_1, 252),
    SPEAK_TO_CHAT_CONFIG_NOTIFY(MessageType.COMMAND_1, 253),
    JSON_GET(MessageType.COMMAND_1, 196),
    JSON_RET(MessageType.COMMAND_1, 201),
    SOMETHING_GET(MessageType.COMMAND_1, 144),
    SOMETHING_RET(MessageType.COMMAND_1, 145),
    VOICE_NOTIFICATIONS_GET(MessageType.COMMAND_2, 70),
    VOICE_NOTIFICATIONS_RET(MessageType.COMMAND_2, 71),
    VOICE_NOTIFICATIONS_SET(MessageType.COMMAND_2, 72),
    VOICE_NOTIFICATIONS_NOTIFY(MessageType.COMMAND_2, 73),
    UNKNOWN(MessageType.UNKNOWN, 255);

    private final byte code;
    private final MessageType messageType;

    PayloadTypeV1(MessageType messageType, int code) {
        this.messageType = messageType;
        this.code = (byte) code;
    }

    public MessageType getMessageType() {
        return this.messageType;
    }

    public byte getCode() {
        return this.code;
    }

    public static PayloadTypeV1 fromCode(MessageType messageType, byte code) {
        for (PayloadTypeV1 payloadType : values()) {
            if (messageType.equals(payloadType.messageType) && payloadType.code == code) {
                return payloadType;
            }
        }
        return UNKNOWN;
    }
}
