package id.icapps.savera.deviceevents;

/* loaded from: classes8.dex */
public class GBDeviceEventSendBytes extends GBDeviceEvent {
    public byte[] encodedBytes;

    public GBDeviceEventSendBytes() {
    }

    public GBDeviceEventSendBytes(byte[] encodedBytes) {
        this.encodedBytes = encodedBytes;
    }
}
