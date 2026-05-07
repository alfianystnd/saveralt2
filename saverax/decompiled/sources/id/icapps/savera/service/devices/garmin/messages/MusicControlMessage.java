package id.icapps.savera.service.devices.garmin.messages;

import id.icapps.savera.deviceevents.GBDeviceEvent;
import id.icapps.savera.deviceevents.GBDeviceEventMusicControl;
import id.icapps.savera.service.devices.garmin.messages.GFDIMessage;
import id.icapps.savera.service.devices.garmin.messages.MusicControlCapabilitiesMessage;
import java.util.Collections;
import java.util.List;

/* loaded from: classes8.dex */
public class MusicControlMessage extends GFDIMessage {
    private static final MusicControlCapabilitiesMessage.GarminMusicControlCommand[] commands = MusicControlCapabilitiesMessage.GarminMusicControlCommand.values();
    private final GBDeviceEventMusicControl event = new GBDeviceEventMusicControl();

    public MusicControlMessage(GFDIMessage.GarminMessage garminMessage, MusicControlCapabilitiesMessage.GarminMusicControlCommand command) {
        this.garminMessage = garminMessage;
        switch (command) {
            case TOGGLE_PLAY_PAUSE:
                this.event.event = GBDeviceEventMusicControl.Event.PLAYPAUSE;
                break;
            case SKIP_TO_NEXT_ITEM:
                this.event.event = GBDeviceEventMusicControl.Event.NEXT;
                break;
            case SKIP_TO_PREVIOUS_ITEM:
                this.event.event = GBDeviceEventMusicControl.Event.PREVIOUS;
                break;
            case VOLUME_UP:
                this.event.event = GBDeviceEventMusicControl.Event.VOLUMEUP;
                break;
            case VOLUME_DOWN:
                this.event.event = GBDeviceEventMusicControl.Event.VOLUMEDOWN;
                break;
        }
        this.statusMessage = getStatusMessage();
    }

    public static MusicControlMessage parseIncoming(GFDIMessage.MessageReader reader, GFDIMessage.GarminMessage garminMessage) {
        MusicControlCapabilitiesMessage.GarminMusicControlCommand command = commands[reader.readByte()];
        return new MusicControlMessage(garminMessage, command);
    }

    @Override // id.icapps.savera.service.devices.garmin.messages.GFDIMessage
    public List<GBDeviceEvent> getGBDeviceEvent() {
        return Collections.singletonList(this.event);
    }

    @Override // id.icapps.savera.service.devices.garmin.messages.GFDIMessage
    protected boolean generateOutgoing() {
        return false;
    }
}
