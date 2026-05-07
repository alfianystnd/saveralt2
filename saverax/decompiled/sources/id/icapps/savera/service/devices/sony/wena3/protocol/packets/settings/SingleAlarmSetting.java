package id.icapps.savera.service.devices.sony.wena3.protocol.packets.settings;

import id.icapps.savera.service.devices.sony.wena3.protocol.Wena3Packetable;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/* loaded from: classes9.dex */
public class SingleAlarmSetting implements Wena3Packetable {
    public final boolean enable;
    public final int hour;
    public final int minute;
    public final byte repetition;
    public final int smartAlarmMargin;

    public SingleAlarmSetting(boolean enable, byte repetition, int smartAlarmMargin, int hour, int minute) {
        this.enable = enable;
        this.repetition = repetition;
        this.smartAlarmMargin = smartAlarmMargin;
        this.hour = hour;
        this.minute = minute;
    }

    @Override // id.icapps.savera.service.devices.sony.wena3.protocol.Wena3Packetable
    public byte[] toByteArray() {
        byte newRepetition = (byte) ((((this.repetition & (-65)) << 1) | ((this.repetition & 64) >> 6)) & 255);
        return ByteBuffer.allocate(5).order(ByteOrder.LITTLE_ENDIAN).put((byte) (this.enable ? 2 : 1)).put(newRepetition).put((byte) this.smartAlarmMargin).put((byte) this.hour).put((byte) this.minute).array();
    }

    public static byte[] emptyPacket() {
        return ByteBuffer.allocate(5).order(ByteOrder.LITTLE_ENDIAN).put(new byte[]{0, 0, 0, 0, 0}).array();
    }
}
