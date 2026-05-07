package id.icapps.savera.deviceevents;

/* loaded from: classes8.dex */
public class GBDeviceEventScreenshot extends GBDeviceEvent {
    private final byte[] data;

    public GBDeviceEventScreenshot(byte[] data) {
        this.data = data;
    }

    public byte[] getData() {
        return this.data;
    }
}
