package id.icapps.savera.service.devices.sony.wena3.protocol.packets.settings;

import id.icapps.savera.service.devices.sony.wena3.protocol.Wena3Packetable;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/* loaded from: classes9.dex */
public class DoNotDisturbSettings implements Wena3Packetable {
    public final boolean enable;
    public final int endHour;
    public final int endMinute;
    public final int startHour;
    public final int startMinute;

    public DoNotDisturbSettings(boolean enable, int startHour, int startMinute, int endHour, int endMinute) {
        this.enable = enable;
        this.startHour = startHour;
        this.startMinute = startMinute;
        this.endHour = endHour;
        this.endMinute = endMinute;
    }

    @Override // id.icapps.savera.service.devices.sony.wena3.protocol.Wena3Packetable
    public byte[] toByteArray() {
        return ByteBuffer.allocate(6).order(ByteOrder.LITTLE_ENDIAN).put((byte) 20).put(this.enable ? (byte) 1 : (byte) 0).put((byte) this.startHour).put((byte) this.startMinute).put((byte) this.endHour).put((byte) this.endMinute).array();
    }
}
