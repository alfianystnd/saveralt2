package id.icapps.savera.service.devices.sony.wena3.protocol.packets.activity;

import id.icapps.savera.service.devices.sony.wena3.protocol.Wena3Packetable;
import id.icapps.savera.service.devices.sony.wena3.protocol.util.TimeUtil;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Date;

/* loaded from: classes3.dex */
abstract class ActivitySyncTimePacketTemplate implements Wena3Packetable {
    public final Date date1;
    public final Date date2;
    public final Date date3;
    public final Date date4;
    public final byte header;

    public ActivitySyncTimePacketTemplate(byte header, Date date1, Date date2, Date date3, Date date4) {
        this.header = header;
        this.date1 = date1;
        this.date2 = date2;
        this.date3 = date3;
        this.date4 = date4;
    }

    @Override // id.icapps.savera.service.devices.sony.wena3.protocol.Wena3Packetable
    public byte[] toByteArray() {
        ByteBuffer buf = ByteBuffer.allocate(17).order(ByteOrder.LITTLE_ENDIAN).put(this.header);
        if (this.date1 == null) {
            buf.putInt(0);
        } else {
            buf.putInt(TimeUtil.dateToWenaTime(this.date1));
        }
        if (this.date2 == null) {
            buf.putInt(0);
        } else {
            buf.putInt(TimeUtil.dateToWenaTime(this.date2));
        }
        if (this.date3 == null) {
            buf.putInt(0);
        } else {
            buf.putInt(TimeUtil.dateToWenaTime(this.date3));
        }
        if (this.date4 == null) {
            buf.putInt(0);
        } else {
            buf.putInt(TimeUtil.dateToWenaTime(this.date4));
        }
        return buf.array();
    }
}
