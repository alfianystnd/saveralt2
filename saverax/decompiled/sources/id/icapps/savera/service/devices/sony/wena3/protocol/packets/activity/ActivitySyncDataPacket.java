package id.icapps.savera.service.devices.sony.wena3.protocol.packets.activity;

import id.icapps.savera.service.devices.sony.wena3.protocol.logic.ActivityPacketCrc;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import org.apache.commons.lang3.BooleanUtils;

/* loaded from: classes3.dex */
public class ActivitySyncDataPacket {
    public int crc;
    public final byte[] data;
    public int expectedCrc;
    public boolean isCrcValid;
    public final int sequenceNo;
    public final PacketType type;

    /* loaded from: classes3.dex */
    public enum PacketType {
        HEADER,
        DATA,
        FINISH;

        static final PacketType[] LUT = {HEADER, DATA, FINISH};
    }

    public ActivitySyncDataPacket(byte[] packet) {
        ByteBuffer buf = ByteBuffer.wrap(packet).order(ByteOrder.LITTLE_ENDIAN);
        this.sequenceNo = Integer.valueOf(buf.get() & 255).intValue();
        this.crc = buf.getShort();
        this.crc &= 65535;
        this.type = PacketType.LUT[buf.get()];
        this.data = new byte[buf.remaining()];
        buf.get(this.data);
        checkCrc();
    }

    private void checkCrc() {
        ActivityPacketCrc calc = new ActivityPacketCrc();
        ByteBuffer tmp = ByteBuffer.allocate(this.data.length + 1).put((byte) this.type.ordinal()).put(this.data);
        calc.next(tmp.array());
        this.expectedCrc = calc.getResult();
        this.isCrcValid = this.expectedCrc == this.crc;
    }

    public String toString() {
        return String.format("<ASDP type %d, Seq.No: %d, CRC: %x, Valid: %s, Data: %s>", Integer.valueOf(this.type.ordinal()), Integer.valueOf(this.sequenceNo), Integer.valueOf(this.crc), this.isCrcValid ? BooleanUtils.YES : String.format("NO [expected %x]", Integer.valueOf(this.expectedCrc)), toHexString(this.data));
    }

    private static String toHexString(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        if (bytes != null) {
            for (byte b : bytes) {
                String hexString = Integer.toHexString(b & 255);
                if (hexString.length() == 1) {
                    sb.append('0');
                }
                sb.append(hexString).append(' ');
            }
        }
        return sb.toString().toUpperCase();
    }

    public ByteBuffer dataBuffer() {
        return ByteBuffer.wrap(this.data).order(ByteOrder.LITTLE_ENDIAN);
    }
}
