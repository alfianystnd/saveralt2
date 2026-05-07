package id.icapps.savera.deviceevents;

/* loaded from: classes8.dex */
public class GBDeviceEventCallControl extends GBDeviceEvent {
    public Event event;

    /* loaded from: classes8.dex */
    public enum Event {
        UNKNOWN,
        ACCEPT,
        END,
        INCOMING,
        OUTGOING,
        REJECT,
        START,
        IGNORE
    }

    public GBDeviceEventCallControl() {
        this.event = Event.UNKNOWN;
    }

    public GBDeviceEventCallControl(Event event) {
        this.event = Event.UNKNOWN;
        this.event = event;
    }
}
