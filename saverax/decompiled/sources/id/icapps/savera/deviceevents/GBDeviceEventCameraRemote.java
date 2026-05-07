package id.icapps.savera.deviceevents;

/* loaded from: classes8.dex */
public class GBDeviceEventCameraRemote extends GBDeviceEvent {
    public Event event = Event.UNKNOWN;

    /* loaded from: classes8.dex */
    public enum Event {
        UNKNOWN,
        OPEN_CAMERA,
        TAKE_PICTURE,
        CLOSE_CAMERA,
        EXCEPTION
    }

    public static int eventToInt(Event event) {
        switch (event) {
            case UNKNOWN:
                return 0;
            case OPEN_CAMERA:
                return 1;
            case TAKE_PICTURE:
                return 2;
            case CLOSE_CAMERA:
                return 3;
            default:
                return -1;
        }
    }

    public static Event intToEvent(int event) {
        switch (event) {
            case 0:
                return Event.UNKNOWN;
            case 1:
                return Event.OPEN_CAMERA;
            case 2:
                return Event.TAKE_PICTURE;
            case 3:
                return Event.CLOSE_CAMERA;
            default:
                return Event.EXCEPTION;
        }
    }
}
