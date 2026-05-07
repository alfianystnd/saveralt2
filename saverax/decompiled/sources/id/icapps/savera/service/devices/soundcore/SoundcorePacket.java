package id.icapps.savera.service.devices.soundcore;

import id.icapps.savera.util.C2505GB;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes6.dex */
public class SoundcorePacket {
    private static final byte DIRECTION_DEVICE = 1;
    private static final byte DIRECTION_HOST = 0;
    private static final int HEADER_LENGTH = 10;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) SoundcorePacket.class);
    private static final short START_OF_PACKET_DEVICE = -247;
    private static final short START_OF_PACKET_HOST = -4600;
    private short command;
    private byte[] payload;

    public SoundcorePacket(short command) {
        this(command, new byte[0]);
    }

    public SoundcorePacket(short command, byte[] payload) {
        LOG.debug("Packet: command={}", String.format("0x%04x", Short.valueOf(command)));
        this.command = command;
        this.payload = payload;
    }

    public short getCommand() {
        return this.command;
    }

    public byte[] getPayload() {
        return this.payload;
    }

    public static SoundcorePacket decode(ByteBuffer buf) {
        if (buf.remaining() < 10) {
            return null;
        }
        buf.order(ByteOrder.LITTLE_ENDIAN);
        if (buf.getShort() != -247) {
            LOG.error("Invalid start of packet: {}", C2505GB.hexdump(buf.array()));
            return null;
        }
        buf.getShort();
        if (buf.get() != 1) {
            LOG.error("Invalid direction: {}", C2505GB.hexdump(buf.array()));
            return null;
        }
        short command = buf.getShort();
        short length = buf.getShort();
        if (length < 10) {
            LOG.error("Invalid length: {}", C2505GB.hexdump(buf.array()));
            return null;
        }
        byte[] payload = new byte[length - 10];
        buf.get(payload);
        return new SoundcorePacket(command, payload);
    }

    public byte[] encode() {
        ByteBuffer buf = ByteBuffer.allocate(this.payload.length + 10);
        buf.order(ByteOrder.LITTLE_ENDIAN);
        buf.putShort(START_OF_PACKET_HOST);
        buf.putShort((short) 0);
        buf.put((byte) 0);
        buf.putShort(this.command);
        buf.putShort((short) (this.payload.length + 10));
        buf.put(this.payload);
        byte checksum = 0;
        for (byte val : buf.array()) {
            checksum = (byte) (checksum + val);
        }
        buf.put(checksum);
        return buf.array();
    }
}
