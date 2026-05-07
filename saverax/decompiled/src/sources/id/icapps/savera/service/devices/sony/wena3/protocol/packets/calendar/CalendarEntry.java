package id.icapps.savera.service.devices.sony.wena3.protocol.packets.calendar;

import id.icapps.savera.service.devices.sony.wena3.protocol.Wena3Packetable;
import id.icapps.savera.service.devices.sony.wena3.protocol.util.TimeUtil;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/* loaded from: classes12.dex */
public class CalendarEntry implements Wena3Packetable {
    public final Date begin;
    public final Date end;
    public final boolean isAllDay;
    public final String location;
    public final byte position;
    public final String title;
    public final byte totalItemCount;

    public CalendarEntry(Date begin, Date end, boolean isAllDay, String title, String location, byte position, byte totalItemCount) {
        this.begin = begin;
        this.end = end;
        this.isAllDay = isAllDay;
        this.title = title;
        this.location = location;
        this.position = position;
        this.totalItemCount = totalItemCount;
    }

    @Override // id.icapps.savera.service.devices.sony.wena3.protocol.Wena3Packetable
    public byte[] toByteArray() {
        byte[] bytes = this.title.getBytes(StandardCharsets.UTF_8);
        byte[] bytes2 = this.location.getBytes(StandardCharsets.UTF_8);
        return ByteBuffer.allocate(bytes.length + 14 + bytes2.length).order(ByteOrder.LITTLE_ENDIAN).put((byte) 2).put(this.position).put(this.totalItemCount).put((byte) bytes.length).put((byte) bytes2.length).put(this.isAllDay ? (byte) 1 : (byte) 0).putInt(TimeUtil.dateToWenaTime(this.begin)).putInt(TimeUtil.dateToWenaTime(this.end)).put(bytes).put(bytes2).array();
    }

    public static byte[] byteArrayForEmptyEvent(byte position, byte totalItemCount) {
        return ByteBuffer.allocate(14).order(ByteOrder.LITTLE_ENDIAN).put((byte) 2).put(position).put(totalItemCount).put((byte) 0).put((byte) 0).put((byte) 0).putInt(0).putInt(0).array();
    }
}
