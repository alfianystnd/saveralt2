package id.icapps.savera.service.devices.xiaomi;

import id.icapps.savera.service.btbr.TransactionBuilder;
import id.icapps.savera.service.devices.xiaomi.AbstractXiaomiSppProtocol;
import id.icapps.savera.service.devices.xiaomi.XiaomiChannelHandler;
import id.icapps.savera.service.devices.xiaomi.XiaomiSppPacketV2;
import id.icapps.savera.util.C2505GB;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Arrays;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes12.dex */
public class XiaomiSppProtocolV2 extends AbstractXiaomiSppProtocol {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) XiaomiSppProtocolV2.class);
    private final AtomicInteger packetSequenceCounter = new AtomicInteger(0);
    private final XiaomiSppSupport support;

    public XiaomiSppProtocolV2(XiaomiSppSupport support) {
        this.support = support;
    }

    private void sendAck(int sequenceNumber) {
        TransactionBuilder b = this.support.commsSupport.createTransactionBuilder(String.format(Locale.ROOT, "send ack for %d", Integer.valueOf(sequenceNumber)));
        b.write(new XiaomiSppPacketV2.AckPacket.Builder().setSequenceNumber(sequenceNumber).build().encode(null));
        b.queue(this.support.commsSupport.getQueue());
    }

    @Override // id.icapps.savera.service.devices.xiaomi.AbstractXiaomiSppProtocol
    public int findNextPacketOffset(byte[] buffer) {
        for (int i = 1; i < buffer.length; i++) {
            if (buffer[i] == XiaomiSppPacketV2.PACKET_PREAMBLE[0]) {
                return i;
            }
        }
        return -1;
    }

    @Override // id.icapps.savera.service.devices.xiaomi.AbstractXiaomiSppProtocol
    public AbstractXiaomiSppProtocol.ParseResult processPacket(byte[] rxBuf) {
        if (rxBuf.length < 8) {
            LOG.debug("processPacket(): not enough bytes in buffer to process packet (got {} of required {} bytes)", (Object) Integer.valueOf(rxBuf.length), (Object) 8);
            return new AbstractXiaomiSppProtocol.ParseResult(AbstractXiaomiSppProtocol.ParseResult.Status.Incomplete);
        }
        ByteBuffer buffer = ByteBuffer.wrap(rxBuf).order(ByteOrder.LITTLE_ENDIAN);
        byte[] headerMagic = new byte[XiaomiSppPacketV2.PACKET_PREAMBLE.length];
        buffer.get(headerMagic);
        if (!Arrays.equals(XiaomiSppPacketV2.PACKET_PREAMBLE, headerMagic)) {
            LOG.warn("processPacket(): invalid header magic (expected {}, got {})", C2505GB.hexdump(XiaomiSppPacketV2.PACKET_PREAMBLE), C2505GB.hexdump(headerMagic));
            return new AbstractXiaomiSppProtocol.ParseResult(AbstractXiaomiSppProtocol.ParseResult.Status.Invalid);
        }
        buffer.get();
        buffer.get();
        int packetSize = (buffer.getShort() & 65535) + 8;
        buffer.getShort();
        if (rxBuf.length < packetSize) {
            LOG.debug("processPacket(): missing {} bytes (got {}/{} bytes)", Integer.valueOf(packetSize - rxBuf.length), Integer.valueOf(rxBuf.length), Integer.valueOf(packetSize));
            return new AbstractXiaomiSppProtocol.ParseResult(AbstractXiaomiSppProtocol.ParseResult.Status.Incomplete);
        }
        XiaomiSppPacketV2 decodedPacket = XiaomiSppPacketV2.decode(rxBuf);
        if (decodedPacket != null) {
            switch (decodedPacket.getPacketType()) {
                case 1:
                    LOG.debug("receive ack for packet {}", Integer.valueOf(decodedPacket.getSequenceNumber()));
                    break;
                case 2:
                    LOG.info("Received session config, opcode={}", Integer.valueOf(((XiaomiSppPacketV2.SessionConfigPacket) decodedPacket).getOpCode()));
                    this.support.getAuthService().startEncryptedHandshake();
                    break;
                case 3:
                    XiaomiSppPacketV2.DataPacket dataPacket = (XiaomiSppPacketV2.DataPacket) decodedPacket;
                    this.support.onPacketReceived(dataPacket.getChannel(), dataPacket.getPayloadBytes(this.support.getAuthService()));
                    sendAck(decodedPacket.getSequenceNumber());
                    break;
                default:
                    LOG.warn("Unhandled packet with type {} (decoded type {})", Integer.valueOf(decodedPacket.getPacketType()), decodedPacket.getClass().getSimpleName());
                    break;
            }
        }
        return new AbstractXiaomiSppProtocol.ParseResult(AbstractXiaomiSppProtocol.ParseResult.Status.Complete, packetSize);
    }

    @Override // id.icapps.savera.service.devices.xiaomi.AbstractXiaomiSppProtocol
    public boolean initializeSession() {
        TransactionBuilder builder = this.support.commsSupport.createTransactionBuilder("send session config");
        builder.write(XiaomiSppPacketV2.newSessionConfigPacketBuilder().setOpCode(1).setSequenceNumber(0).build().encode(null));
        builder.queue(this.support.commsSupport.getQueue());
        return false;
    }

    @Override // id.icapps.savera.service.devices.xiaomi.AbstractXiaomiSppProtocol
    public byte[] encodePacket(XiaomiChannelHandler.Channel channel, byte[] payloadBytes) {
        return XiaomiSppPacketV2.newDataPacketBuilder().setChannel(channel).setSequenceNumber(this.packetSequenceCounter.getAndIncrement()).setOpCode(XiaomiSppPacketV2.DataPacket.getOpCodeForChannel(channel)).setPayload(payloadBytes).build().encode(this.support.getAuthService());
    }
}
