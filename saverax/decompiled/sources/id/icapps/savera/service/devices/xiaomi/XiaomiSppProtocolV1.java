package id.icapps.savera.service.devices.xiaomi;

import id.icapps.savera.service.devices.xiaomi.AbstractXiaomiSppProtocol;
import id.icapps.savera.service.devices.xiaomi.XiaomiChannelHandler;
import id.icapps.savera.util.C2505GB;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicInteger;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes12.dex */
public class XiaomiSppProtocolV1 extends AbstractXiaomiSppProtocol {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) XiaomiSppProtocolV1.class);
    private final XiaomiSppSupport support;
    private final AtomicInteger frameCounter = new AtomicInteger(0);
    private final AtomicInteger encryptionCounter = new AtomicInteger(0);

    public XiaomiSppProtocolV1(XiaomiSppSupport support) {
        this.support = support;
    }

    @Override // id.icapps.savera.service.devices.xiaomi.AbstractXiaomiSppProtocol
    public int findNextPacketOffset(byte[] buffer) {
        for (int i = 1; i < buffer.length; i++) {
            if (buffer[i] == XiaomiSppPacketV1.PACKET_PREAMBLE[0]) {
                return i;
            }
        }
        return -1;
    }

    @Override // id.icapps.savera.service.devices.xiaomi.AbstractXiaomiSppProtocol
    public AbstractXiaomiSppProtocol.ParseResult processPacket(byte[] buffer) {
        if (buffer.length < 11) {
            LOG.debug("processPacket(): not enough bytes in rx buffer to decode packet header");
            return new AbstractXiaomiSppProtocol.ParseResult(AbstractXiaomiSppProtocol.ParseResult.Status.Incomplete);
        }
        ByteBuffer headerBuffer = ByteBuffer.wrap(buffer).order(ByteOrder.LITTLE_ENDIAN);
        byte[] preamble = new byte[XiaomiSppPacketV1.PACKET_PREAMBLE.length];
        headerBuffer.get(preamble);
        if (!Arrays.equals(XiaomiSppPacketV1.PACKET_PREAMBLE, preamble)) {
            LOG.debug("processPacket(): header mismatch, expected {}, got {}", C2505GB.hexdump(XiaomiSppPacketV1.PACKET_PREAMBLE), C2505GB.hexdump(preamble));
            return new AbstractXiaomiSppProtocol.ParseResult(AbstractXiaomiSppProtocol.ParseResult.Status.Invalid);
        }
        headerBuffer.getShort();
        int payloadSize = headerBuffer.getShort() & 65535;
        int packetSize = payloadSize + 8;
        if (buffer.length < packetSize) {
            LOG.debug("processPacket(): received {}, missing {}/{} packet bytes", Integer.valueOf(buffer.length), Integer.valueOf(packetSize - buffer.length), Integer.valueOf(packetSize));
            return new AbstractXiaomiSppProtocol.ParseResult(AbstractXiaomiSppProtocol.ParseResult.Status.Incomplete);
        }
        LOG.debug("processPacket(): all bytes for packet of {} bytes in buffer", Integer.valueOf(packetSize));
        XiaomiSppPacketV1 receivedPacket = XiaomiSppPacketV1.decode(buffer);
        if (receivedPacket == null) {
            LOG.debug("processPacket(): decoded packet is null");
            return new AbstractXiaomiSppProtocol.ParseResult(AbstractXiaomiSppProtocol.ParseResult.Status.Invalid);
        }
        LOG.debug("processPacket(): Packet received: {}", receivedPacket);
        this.support.onPacketReceived(receivedPacket.getChannel(), receivedPacket.getDecryptedPayload(this.support.getAuthService()));
        return new AbstractXiaomiSppProtocol.ParseResult(AbstractXiaomiSppProtocol.ParseResult.Status.Complete, packetSize);
    }

    @Override // id.icapps.savera.service.devices.xiaomi.AbstractXiaomiSppProtocol
    public byte[] encodePacket(XiaomiChannelHandler.Channel channel, byte[] data) {
        return XiaomiSppPacketV1.newBuilder().channel(channel).opCode(2).frameSerial(this.frameCounter.getAndIncrement()).dataType(XiaomiSppPacketV1.getDataTypeForChannel(channel)).payload(data).build().encode(this.support.getAuthService(), this.encryptionCounter);
    }
}
