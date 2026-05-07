package id.icapps.savera.service.devices.moondrop;

import id.icapps.savera.util.C2505GB;
import java.nio.ByteBuffer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes13.dex */
public class GaiaPacket {
    private static final byte FLAGS_NO_CHECK = 0;
    private static final int HEADER_LENGTH = 8;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) GaiaPacket.class);
    public static final byte PDU_COMMAND = 0;
    public static final byte PDU_ERROR = 3;
    public static final byte PDU_NOTIFICATION = 1;
    public static final byte PDU_RESPONSE = 2;
    private static final byte START_OF_PACKET = -1;
    private static final short VENDOR_ID = 29;
    private static final byte VERSION = 4;
    private byte featureId;
    private byte[] payload;
    private byte pduId;
    private byte pduType;

    public GaiaPacket(byte featureId, byte pduId) {
        this(featureId, pduId, new byte[0]);
    }

    public GaiaPacket(byte featureId, byte pduId, byte[] payload) {
        this(featureId, (byte) 0, pduId, payload);
    }

    private GaiaPacket(byte featureId, byte pduType, byte pduId, byte[] payload) {
        LOG.debug("Packet: featureId={}, pduType={}, pduId={}, length={}", String.format("0x%02x", Byte.valueOf(featureId)), String.format("0x%02x", Byte.valueOf(pduType)), String.format("0x%02x", Byte.valueOf(pduId)), Integer.valueOf(payload.length));
        this.featureId = featureId;
        this.pduType = pduType;
        this.pduId = pduId;
        this.payload = payload;
    }

    public byte getFeatureId() {
        return this.featureId;
    }

    public byte getPduType() {
        return this.pduType;
    }

    public byte getPduId() {
        return this.pduId;
    }

    public byte[] getPayload() {
        return this.payload;
    }

    public static GaiaPacket decode(ByteBuffer buf) {
        if (buf.remaining() < 8) {
            return null;
        }
        if (buf.get() != -1) {
            LOG.error("Invalid GAIA start of packet: {}", C2505GB.hexdump(buf.array()));
            return null;
        }
        if (buf.get() != 4) {
            LOG.error("Invalid GAIA version: {}", C2505GB.hexdump(buf.array()));
            return null;
        }
        if (buf.get() != 0) {
            LOG.error("Invalid GAIA flags: {}", C2505GB.hexdump(buf.array()));
            return null;
        }
        int i = buf.get();
        if (buf.getShort() != 29) {
            LOG.error("Invalid GAIA vendor ID: {}", C2505GB.hexdump(buf.array()));
            return null;
        }
        short commandId = buf.getShort();
        byte featureId = (byte) ((65024 & commandId) >> 9);
        byte pduType = (byte) ((commandId & 384) >> 7);
        byte pduId = (byte) (commandId & 127);
        byte[] payload = new byte[i];
        buf.get(payload);
        return new GaiaPacket(featureId, pduType, pduId, payload);
    }

    public byte[] encode() {
        ByteBuffer buf = ByteBuffer.allocate(this.payload.length + 8);
        buf.put((byte) -1);
        buf.put((byte) 4);
        buf.put((byte) 0);
        buf.put((byte) this.payload.length);
        buf.putShort((short) 29);
        buf.putShort((short) ((this.featureId << 9) | (this.pduType << 7) | this.pduId));
        buf.put(this.payload);
        return buf.array();
    }
}
