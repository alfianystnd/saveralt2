package id.icapps.savera.service.devices.garmin.messages;

import id.icapps.savera.service.devices.garmin.messages.GFDIMessage;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/* loaded from: classes8.dex */
public class MusicControlEntityUpdateMessage extends GFDIMessage {
    private final Map<MusicEntity, String> attributes;

    /* loaded from: classes8.dex */
    public interface MusicEntity {
        int getEntityId();

        int ordinal();
    }

    public MusicControlEntityUpdateMessage(Map<MusicEntity, String> attributes) {
        this.attributes = attributes;
        this.garminMessage = GFDIMessage.GarminMessage.MUSIC_CONTROL_ENTITY_UPDATE;
    }

    public static MusicControlEntityUpdateMessage parseIncoming(GFDIMessage.MessageReader reader, GFDIMessage.GarminMessage garminMessage) {
        Map<MusicEntity, String> attributes = new HashMap<>();
        while (reader.remaining() > 0) {
            int len = reader.readByte();
            int entityId = reader.readByte();
            int ordinal = reader.readByte();
            reader.readByte();
            byte[] bytes = reader.readBytes(len - 3);
            new String(bytes, StandardCharsets.UTF_8);
            switch (entityId) {
                case 0:
                    PLAYER player = PLAYER.values()[ordinal];
                    break;
                case 1:
                    QUEUE queue = QUEUE.values()[ordinal];
                    break;
                case 2:
                    TRACK track = TRACK.values()[ordinal];
                    break;
                default:
                    LOG.warn("Unknown entity {}", Integer.valueOf(entityId));
                    break;
            }
        }
        return new MusicControlEntityUpdateMessage(attributes);
    }

    @Override // id.icapps.savera.service.devices.garmin.messages.GFDIMessage
    protected boolean generateOutgoing() {
        MessageWriter writer = new MessageWriter(this.response);
        writer.writeShort(0);
        writer.writeShort(this.garminMessage.getId());
        for (Map.Entry<MusicEntity, String> entry : this.attributes.entrySet()) {
            MusicEntity a = entry.getKey();
            String value = entry.getValue();
            if (value == null) {
                value = "";
            }
            byte[] v = value.getBytes(StandardCharsets.UTF_8);
            if (v.length > 252) {
                throw new IllegalArgumentException("Too long value");
            }
            writer.writeByte((v.length + 3) & 255);
            writer.writeByte(a.getEntityId());
            writer.writeByte(a.ordinal());
            writer.writeByte(0);
            writer.writeBytes(v);
        }
        return true;
    }

    /* loaded from: classes8.dex */
    public enum PLAYER implements MusicEntity {
        NAME,
        PLAYBACK_INFO,
        VOLUME;

        @Override // id.icapps.savera.service.devices.garmin.messages.MusicControlEntityUpdateMessage.MusicEntity
        public int getEntityId() {
            return 0;
        }
    }

    /* loaded from: classes8.dex */
    public enum QUEUE implements MusicEntity {
        INDEX,
        COUNT,
        SHUFFLE,
        REPEAT;

        @Override // id.icapps.savera.service.devices.garmin.messages.MusicControlEntityUpdateMessage.MusicEntity
        public int getEntityId() {
            return 1;
        }
    }

    /* loaded from: classes8.dex */
    public enum TRACK implements MusicEntity {
        ARTIST,
        ALBUM,
        TITLE,
        DURATION;

        @Override // id.icapps.savera.service.devices.garmin.messages.MusicControlEntityUpdateMessage.MusicEntity
        public int getEntityId() {
            return 2;
        }
    }
}
