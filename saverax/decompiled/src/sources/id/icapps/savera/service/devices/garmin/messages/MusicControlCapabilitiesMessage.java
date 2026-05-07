package id.icapps.savera.service.devices.garmin.messages;

import id.icapps.savera.service.devices.garmin.messages.GFDIMessage;

/* loaded from: classes8.dex */
public class MusicControlCapabilitiesMessage extends GFDIMessage {
    private final GarminMusicControlCommand[] commands = GarminMusicControlCommand.values();
    private final int supportedCapabilities;

    /* loaded from: classes8.dex */
    public enum GarminMusicControlCommand {
        TOGGLE_PLAY_PAUSE,
        SKIP_TO_NEXT_ITEM,
        SKIP_TO_PREVIOUS_ITEM,
        VOLUME_UP,
        VOLUME_DOWN,
        PLAY,
        PAUSE,
        SKIP_FORWARD,
        SKIP_BACKWARDS
    }

    public MusicControlCapabilitiesMessage(GFDIMessage.GarminMessage garminMessage, int supportedCapabilities) {
        this.garminMessage = garminMessage;
        this.supportedCapabilities = supportedCapabilities;
        this.statusMessage = null;
    }

    public static MusicControlCapabilitiesMessage parseIncoming(GFDIMessage.MessageReader reader, GFDIMessage.GarminMessage garminMessage) {
        int supportedCapabilities = reader.readByte();
        return new MusicControlCapabilitiesMessage(garminMessage, supportedCapabilities);
    }

    @Override // id.icapps.savera.service.devices.garmin.messages.GFDIMessage
    protected boolean generateOutgoing() {
        if (this.commands.length > 255) {
            throw new IllegalArgumentException("Too many supported commands");
        }
        MessageWriter writer = new MessageWriter(this.response);
        writer.writeShort(0);
        writer.writeShort(GFDIMessage.GarminMessage.RESPONSE.getId());
        writer.writeShort(this.garminMessage.getId());
        writer.writeByte(GFDIMessage.Status.ACK.ordinal());
        writer.writeByte(this.commands.length);
        for (GarminMusicControlCommand command : this.commands) {
            writer.writeByte(command.ordinal());
        }
        return true;
    }
}
