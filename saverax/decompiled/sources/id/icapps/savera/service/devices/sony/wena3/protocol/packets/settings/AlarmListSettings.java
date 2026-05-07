package id.icapps.savera.service.devices.sony.wena3.protocol.packets.settings;

import id.icapps.savera.service.devices.sony.wena3.protocol.Wena3Packetable;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.List;

/* loaded from: classes9.dex */
public class AlarmListSettings implements Wena3Packetable {
    static final /* synthetic */ boolean $assertionsDisabled = false;
    public static final int MAX_ALARMS_IN_PACKET = 3;
    public final int alarmListOffset;
    public final List<SingleAlarmSetting> alarms;

    public AlarmListSettings(List<SingleAlarmSetting> alarms, int alarmListOffset) {
        this.alarms = alarms;
        this.alarmListOffset = alarmListOffset;
        if (this.alarmListOffset % 3 != 0) {
            throw new AssertionError();
        }
        if (this.alarms.size() > 3) {
            throw new AssertionError();
        }
    }

    @Override // id.icapps.savera.service.devices.sony.wena3.protocol.Wena3Packetable
    public byte[] toByteArray() {
        ByteBuffer buf = ByteBuffer.allocate(19).order(ByteOrder.LITTLE_ENDIAN);
        buf.put((byte) 6);
        for (int i = 0; i < 3; i++) {
            buf.put((byte) (this.alarmListOffset + i));
            if (i < this.alarms.size()) {
                SingleAlarmSetting alarm = this.alarms.get(i);
                buf.put(alarm.toByteArray());
            } else {
                buf.put(SingleAlarmSetting.emptyPacket());
            }
        }
        return buf.array();
    }
}
