package id.icapps.savera.deviceevents;

/* loaded from: classes8.dex */
public class GBDeviceEventSilentMode extends GBDeviceEvent {
    private final boolean enabled;

    public GBDeviceEventSilentMode(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isEnabled() {
        return this.enabled;
    }
}
