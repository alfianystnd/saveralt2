package id.icapps.savera.devices.asteroidos;

import id.icapps.savera.deviceevents.GBDeviceEventMusicControl;

/* loaded from: classes10.dex */
public class AsteroidOSMediaCommand {
    public static final byte COMMAND_NEXT = 1;
    public static final byte COMMAND_PAUSE = 3;
    public static final byte COMMAND_PLAY = 2;
    public static final byte COMMAND_PREVIOUS = 0;
    public static final byte COMMAND_VOLUME = 4;
    public byte command;

    public AsteroidOSMediaCommand(byte value) {
        this.command = value;
    }

    public GBDeviceEventMusicControl toMusicControlEvent() {
        GBDeviceEventMusicControl event = new GBDeviceEventMusicControl();
        switch (this.command) {
            case 0:
                event.event = GBDeviceEventMusicControl.Event.PREVIOUS;
                return event;
            case 1:
                event.event = GBDeviceEventMusicControl.Event.NEXT;
                return event;
            case 2:
                event.event = GBDeviceEventMusicControl.Event.PLAY;
                return event;
            case 3:
                event.event = GBDeviceEventMusicControl.Event.PAUSE;
                return event;
            default:
                event.event = GBDeviceEventMusicControl.Event.UNKNOWN;
                return event;
        }
    }
}
