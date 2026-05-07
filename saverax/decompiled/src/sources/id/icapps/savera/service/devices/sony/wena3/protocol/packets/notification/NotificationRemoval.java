package id.icapps.savera.service.devices.sony.wena3.protocol.packets.notification;

import id.icapps.savera.service.devices.sony.wena3.protocol.Wena3Packetable;
import id.icapps.savera.service.devices.sony.wena3.protocol.packets.notification.defines.NotificationKind;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/* loaded from: classes6.dex */
public class NotificationRemoval implements Wena3Packetable {

    /* renamed from: id, reason: collision with root package name */
    public final int f216id;
    public final NotificationKind kind;

    public NotificationRemoval(NotificationKind kind, int id2) {
        this.kind = kind;
        this.f216id = id2;
    }

    @Override // id.icapps.savera.service.devices.sony.wena3.protocol.Wena3Packetable
    public byte[] toByteArray() {
        return ByteBuffer.allocate(7).order(ByteOrder.LITTLE_ENDIAN).put((byte) 1).put((byte) this.kind.ordinal()).putInt(this.f216id).array();
    }
}
