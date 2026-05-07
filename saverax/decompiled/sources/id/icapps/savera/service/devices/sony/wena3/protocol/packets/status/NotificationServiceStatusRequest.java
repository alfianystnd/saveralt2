package id.icapps.savera.service.devices.sony.wena3.protocol.packets.status;

/* loaded from: classes5.dex */
public class NotificationServiceStatusRequest {
    public final int requestType;
    public int unknown;

    public NotificationServiceStatusRequest(byte[] packet) {
        this.requestType = Integer.valueOf(packet[0]).intValue();
    }
}
