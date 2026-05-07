package id.icapps.savera.service.devices.sony.wena3.protocol.packets.settings;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/* loaded from: classes9.dex */
public class AutoPowerOffSettings extends DoNotDisturbSettings {
    public AutoPowerOffSettings(boolean enable, int startHour, int startMinute, int endHour, int endMinute) {
        super(enable, startHour, startMinute, endHour, endMinute);
    }

    @Override // id.icapps.savera.service.devices.sony.wena3.protocol.packets.settings.DoNotDisturbSettings, id.icapps.savera.service.devices.sony.wena3.protocol.Wena3Packetable
    public byte[] toByteArray() {
        return ByteBuffer.allocate(6).order(ByteOrder.LITTLE_ENDIAN).put((byte) 21).put(this.enable ? (byte) 1 : (byte) 0).put((byte) this.startHour).put((byte) this.startMinute).put((byte) this.endHour).put((byte) this.endMinute).array();
    }
}
