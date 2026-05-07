package id.icapps.savera.service.devices.sony.wena3.protocol.packets.settings;

import id.icapps.savera.service.devices.sony.wena3.protocol.Wena3Packetable;
import id.icapps.savera.service.devices.sony.wena3.protocol.logic.parsers.OneBytePerSamplePacketParser;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Date;
import java.util.TimeZone;

/* loaded from: classes9.dex */
public class TimeZoneSetting implements Wena3Packetable {
    public final Date referenceDate;
    public final TimeZone timeZone;

    public TimeZoneSetting(TimeZone tz, Date referenceDate) {
        this.timeZone = tz;
        this.referenceDate = referenceDate;
    }

    @Override // id.icapps.savera.service.devices.sony.wena3.protocol.Wena3Packetable
    public byte[] toByteArray() {
        int offset = this.timeZone.getOffset(this.referenceDate.getTime());
        return ByteBuffer.allocate(3).order(ByteOrder.LITTLE_ENDIAN).put((byte) 17).put((byte) (offset / 3600000)).put((byte) ((offset / OneBytePerSamplePacketParser.ONE_MINUTE_IN_MS) % 60)).array();
    }
}
