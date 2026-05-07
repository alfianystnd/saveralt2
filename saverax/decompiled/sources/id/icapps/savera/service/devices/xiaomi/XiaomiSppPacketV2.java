package id.icapps.savera.service.devices.xiaomi;

import id.icapps.savera.service.devices.cmfwatchpro.CmfWatchProSupport;
import id.icapps.savera.service.devices.xiaomi.XiaomiChannelHandler;
import id.icapps.savera.util.C2505GB;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Arrays;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes12.dex */
public abstract class XiaomiSppPacketV2 {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) XiaomiSppPacketV2.class);
    public static final byte[] PACKET_PREAMBLE = {CmfWatchProSupport.f655A5, CmfWatchProSupport.f655A5};
    public static final int PACKET_TYPE_ACK = 1;
    public static final int PACKET_TYPE_DATA = 3;
    public static final int PACKET_TYPE_SESSION_CONFIG = 2;
    public static final int PACKET_TYPE_UNKNOWN = -1;
    private final int packetType;
    private final int sequenceNumber;

    protected abstract byte[] getPacketPayloadBytes(XiaomiAuthService xiaomiAuthService);

    /* loaded from: classes12.dex */
    public static abstract class Builder<T extends Builder<T>> {
        int packetNumber = -1;
        int packetType = -1;

        public abstract XiaomiSppPacketV2 build();

        public T setSequenceNumber(int packetNumber) {
            this.packetNumber = packetNumber;
            return this;
        }

        public T setPacketType(int packetType) {
            this.packetType = packetType;
            return this;
        }
    }

    /* loaded from: classes12.dex */
    public static class AckPacket extends XiaomiSppPacketV2 {

        /* loaded from: classes12.dex */
        public static class Builder extends Builder<Builder> {
            public Builder() {
                setPacketType(1);
            }

            @Override // id.icapps.savera.service.devices.xiaomi.XiaomiSppPacketV2.Builder
            public XiaomiSppPacketV2 build() {
                return new AckPacket(this);
            }
        }

        protected AckPacket(Builder builder) {
            super(builder.packetType, builder.packetNumber);
        }

        @Override // id.icapps.savera.service.devices.xiaomi.XiaomiSppPacketV2
        protected byte[] getPacketPayloadBytes(XiaomiAuthService authService) {
            return new byte[0];
        }
    }

    /* loaded from: classes12.dex */
    public static class SessionConfigPacket extends XiaomiSppPacketV2 {
        public static final int KEY_MAX_PACKET_SIZE = 2;
        public static final int KEY_SEND_TIMEOUT = 4;
        public static final int KEY_TX_WIN = 3;
        public static final int KEY_VERSION = 1;
        public static final int OPCODE_START_SESSION_REQUEST = 1;
        public static final int OPCODE_START_SESSION_RESPONSE = 2;
        public static final int OPCODE_STOP_SESSION_REQUEST = 3;
        public static final int OPCODE_STOP_SESSION_RESPONSE = 4;
        private static final int VALUE_SIZE_MAX_PACKET_SIZE = 2;
        private static final int VALUE_SIZE_SEND_TIMEOUT = 2;
        private static final int VALUE_SIZE_TX_WIN = 2;
        private static final int VALUE_SIZE_VERSION = 3;
        private final int opCode;

        /* loaded from: classes12.dex */
        public static class Builder extends Builder<Builder> {
            private int opCode = -1;

            public Builder() {
                setPacketType(2);
            }

            public Builder setOpCode(int opCode) {
                this.opCode = opCode;
                return this;
            }

            @Override // id.icapps.savera.service.devices.xiaomi.XiaomiSppPacketV2.Builder
            public XiaomiSppPacketV2 build() {
                return new SessionConfigPacket(this);
            }
        }

        protected SessionConfigPacket(Builder builder) {
            super(builder.packetType, builder.packetNumber);
            this.opCode = builder.opCode;
        }

        public int getOpCode() {
            return this.opCode;
        }

        @Override // id.icapps.savera.service.devices.xiaomi.XiaomiSppPacketV2
        protected byte[] getPacketPayloadBytes(XiaomiAuthService authService) {
            return new byte[]{(byte) this.opCode, 1, 3, 0, 1, 0, 0, 2, 2, 0, 0, -4, 3, 2, 0, 32, 0, 4, 2, 16, 39};
        }

        /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
        public static XiaomiSppPacketV2 decodePayloadBytes(int sequenceNumber, byte[] payloadBytes) {
            ByteBuffer buffer = ByteBuffer.wrap(payloadBytes).order(ByteOrder.LITTLE_ENDIAN);
            if (buffer.remaining() < 1) {
                XiaomiSppPacketV2.LOG.warn("SessionConfig.decodePayloadBytes(): at least 1 byte required to decode");
                return null;
            }
            int opCode = buffer.get() & 255;
            switch (opCode) {
                case 1:
                case 2:
                    while (true) {
                        if (buffer.remaining() < 3) {
                            break;
                        } else {
                            int key = buffer.get() & 255;
                            int valueSize = buffer.getShort() & 65535;
                            if (buffer.remaining() < valueSize) {
                                XiaomiSppPacketV2.LOG.warn("not enough bytes remaining to extract value");
                                break;
                            } else {
                                switch (key) {
                                    case 1:
                                        if (valueSize != 3) {
                                            XiaomiSppPacketV2.LOG.warn("expected {} bytes for version value, got {}", (Object) 3, (Object) Integer.valueOf(valueSize));
                                            buffer.get(new byte[valueSize]);
                                            break;
                                        } else {
                                            byte[] version = new byte[valueSize];
                                            buffer.get(version);
                                            XiaomiSppPacketV2.LOG.debug("received SPPv2 version: {}", C2505GB.hexdump(version));
                                            break;
                                        }
                                    case 2:
                                        if (valueSize != 2) {
                                            XiaomiSppPacketV2.LOG.warn("expected 2 bytes for maximum packet size, got {}", Integer.valueOf(valueSize));
                                            buffer.get(new byte[valueSize]);
                                            break;
                                        } else {
                                            XiaomiSppPacketV2.LOG.debug("received max packet size: {}", Integer.valueOf(65535 & buffer.getShort()));
                                            break;
                                        }
                                    case 3:
                                        if (valueSize == 2) {
                                            XiaomiSppPacketV2.LOG.debug("received tx win: {}", Integer.valueOf(65535 & buffer.getShort()));
                                            break;
                                        } else {
                                            XiaomiSppPacketV2.LOG.warn("expected {} bytes for transmission window, got {}", (Object) 2, (Object) Integer.valueOf(valueSize));
                                            buffer.get(new byte[valueSize]);
                                            break;
                                        }
                                    case 4:
                                        if (valueSize == 2) {
                                            XiaomiSppPacketV2.LOG.debug("received send timeout: {}ms", Integer.valueOf(65535 & buffer.getShort()));
                                            break;
                                        } else {
                                            XiaomiSppPacketV2.LOG.warn("expected {} bytes for send timeout value, got {}", (Object) 2, (Object) Integer.valueOf(valueSize));
                                            buffer.get(new byte[valueSize]);
                                            break;
                                        }
                                    default:
                                        byte[] value = new byte[valueSize];
                                        XiaomiSppPacketV2.LOG.debug("received unknown config type {} with byte value {}", Integer.valueOf(key), C2505GB.hexdump(value));
                                        break;
                                }
                            }
                        }
                    }
                case 3:
                case 4:
                    break;
                default:
                    XiaomiSppPacketV2.LOG.error("SessionConfigPacket#decode(): unknown opcode {}", Integer.valueOf(opCode));
                    break;
            }
            return new Builder().setSequenceNumber(sequenceNumber).setOpCode(opCode).build();
        }
    }

    /* loaded from: classes12.dex */
    public static class DataPacket extends XiaomiSppPacketV2 {
        private static final int CHANNEL_ACTIVITY = 5;
        private static final int CHANNEL_DATA = 2;
        private static final int CHANNEL_PROTOBUF = 1;
        private static final int CHANNEL_UNKNOWN = -1;
        public static final int OPCODE_SEND_ENCRYPTED = 2;
        public static final int OPCODE_SEND_PLAINTEXT = 1;
        public static final int OPCODE_UNKNOWN = -1;
        private final XiaomiChannelHandler.Channel channel;
        private final int opCode;
        private final byte[] payload;

        /* loaded from: classes12.dex */
        public static class Builder extends Builder<Builder> {
            private XiaomiChannelHandler.Channel channel = XiaomiChannelHandler.Channel.Unknown;
            private int opCode = -1;
            private byte[] payload = new byte[0];

            public Builder() {
                setPacketType(3);
            }

            public Builder setOpCode(int opCode) {
                this.opCode = opCode;
                return this;
            }

            public Builder setChannel(XiaomiChannelHandler.Channel channel) {
                this.channel = channel;
                return this;
            }

            public Builder setPayload(byte[] payload) {
                this.payload = payload;
                return this;
            }

            @Override // id.icapps.savera.service.devices.xiaomi.XiaomiSppPacketV2.Builder
            public XiaomiSppPacketV2 build() {
                return new DataPacket(this);
            }
        }

        protected DataPacket(Builder builder) {
            super(builder.packetType, builder.packetNumber);
            this.channel = builder.channel;
            this.opCode = builder.opCode;
            this.payload = builder.payload;
        }

        private static byte getRawChannel(XiaomiChannelHandler.Channel channel) {
            switch (channel) {
                case Authentication:
                case ProtobufCommand:
                    return (byte) 1;
                case Data:
                    return (byte) 2;
                case Activity:
                    return (byte) 5;
                default:
                    XiaomiSppPacketV2.LOG.warn("getRawChannel(): unable to get raw channel value for channel '{}'", channel);
                    return (byte) -1;
            }
        }

        private static XiaomiChannelHandler.Channel getChannelFromRaw(int rawChannel) {
            switch (rawChannel) {
                case 1:
                    return XiaomiChannelHandler.Channel.ProtobufCommand;
                case 2:
                    return XiaomiChannelHandler.Channel.Data;
                case 3:
                case 4:
                default:
                    XiaomiSppPacketV2.LOG.warn("getChannelFromRaw(): unknown raw channel {}", Integer.valueOf(rawChannel));
                    return XiaomiChannelHandler.Channel.Unknown;
                case 5:
                    return XiaomiChannelHandler.Channel.Activity;
            }
        }

        public static int getOpCodeForChannel(XiaomiChannelHandler.Channel channel) {
            switch (channel) {
                case Authentication:
                case Data:
                    return 1;
                case ProtobufCommand:
                case Activity:
                    return 2;
                default:
                    XiaomiSppPacketV2.LOG.warn("getOpCodeForChannel(): conversion for channel {} unknown", channel);
                    return -1;
            }
        }

        public static XiaomiSppPacketV2 decodePacketPayload(int sequenceNumber, byte[] payloadBytes) {
            if (payloadBytes == null || payloadBytes.length < 2) {
                XiaomiSppPacketV2.LOG.error("DataPacket.decodePacketPayload(): not enough bytes to decode data packet payload");
                return null;
            }
            ByteBuffer buffer = ByteBuffer.wrap(payloadBytes).order(ByteOrder.LITTLE_ENDIAN);
            int rawChannel = buffer.get() & 15;
            int opCode = buffer.get() & 255;
            byte[] payload = new byte[buffer.remaining()];
            buffer.get(payload);
            return new Builder().setSequenceNumber(sequenceNumber).setChannel(getChannelFromRaw(rawChannel)).setOpCode(opCode).setPayload(payload).build();
        }

        @Override // id.icapps.savera.service.devices.xiaomi.XiaomiSppPacketV2
        protected byte[] getPacketPayloadBytes(XiaomiAuthService authService) {
            ByteBuffer buffer = ByteBuffer.allocate(this.payload.length + 2);
            buffer.put((byte) (getRawChannel(this.channel) & 15));
            buffer.put((byte) (this.opCode & 255));
            buffer.put(this.opCode == 2 ? authService.encryptV2(this.payload) : this.payload);
            return buffer.array();
        }

        public XiaomiChannelHandler.Channel getChannel() {
            return this.channel;
        }

        public byte[] getPayloadBytes(XiaomiAuthService authService) {
            if (this.opCode == 2) {
                return authService.decryptV2(this.payload);
            }
            return this.payload;
        }
    }

    protected XiaomiSppPacketV2(int packetType, int sequenceNumber) {
        this.packetType = packetType;
        this.sequenceNumber = sequenceNumber;
    }

    public static SessionConfigPacket.Builder newSessionConfigPacketBuilder() {
        return new SessionConfigPacket.Builder();
    }

    public static DataPacket.Builder newDataPacketBuilder() {
        return new DataPacket.Builder();
    }

    public int getPacketType() {
        return this.packetType;
    }

    public int getSequenceNumber() {
        return this.sequenceNumber;
    }

    private static int calculatePayloadChecksum(byte[] payload) {
        int crc = 0;
        for (byte b : payload) {
            for (int j = 0; j < 8; j++) {
                crc <<= 1;
                if ((((crc >> 16) & 1) ^ ((b >> j) & 1)) == 1) {
                    crc ^= 32773;
                }
            }
        }
        return Integer.reverse(crc) >>> 16;
    }

    public byte[] encode(XiaomiAuthService authService) {
        byte[] payloadBytes = getPacketPayloadBytes(authService);
        ByteBuffer buffer = ByteBuffer.allocate(payloadBytes.length + 8).order(ByteOrder.LITTLE_ENDIAN);
        buffer.put(PACKET_PREAMBLE);
        buffer.put((byte) (this.packetType & 15));
        buffer.put((byte) (this.sequenceNumber & 255));
        buffer.putShort((short) payloadBytes.length);
        buffer.putShort((short) calculatePayloadChecksum(payloadBytes));
        buffer.put(payloadBytes);
        return buffer.array();
    }

    public static XiaomiSppPacketV2 decode(byte[] packetBytes) {
        if (packetBytes.length < 8) {
            LOG.warn("decode(): at least 8 bytes required, got {}", Integer.valueOf(packetBytes.length));
            return null;
        }
        ByteBuffer packetBuffer = ByteBuffer.wrap(packetBytes).order(ByteOrder.LITTLE_ENDIAN);
        byte[] preamble = new byte[PACKET_PREAMBLE.length];
        packetBuffer.get(preamble);
        if (!Arrays.equals(PACKET_PREAMBLE, preamble)) {
            LOG.error("decode(): packet header mismatch: expected {}, got {}", C2505GB.hexdump(PACKET_PREAMBLE), C2505GB.hexdump(preamble));
            return null;
        }
        byte b = packetBuffer.get();
        int packetType = b & 15;
        int sequenceNumber = packetBuffer.get() & 255;
        int payloadLength = packetBuffer.getShort() & 65535;
        int givenChecksum = 65535 & packetBuffer.getShort();
        if (packetBuffer.remaining() < payloadLength) {
            LOG.error("decode(): expected at least {} bytes in buffer, got {} (missing {} bytes to complete packet)", Integer.valueOf(payloadLength + 8), Integer.valueOf(packetBytes.length), Integer.valueOf(payloadLength - packetBuffer.remaining()));
            return null;
        }
        byte[] payloadBytes = new byte[payloadLength];
        packetBuffer.get(payloadBytes);
        int calculatedChecksum = calculatePayloadChecksum(payloadBytes);
        if (calculatedChecksum != givenChecksum) {
            LOG.error("decode(): payload checksum mismatch (given {} != calculated {})", Integer.valueOf(givenChecksum), Integer.valueOf(calculatedChecksum));
            return null;
        }
        switch (packetType) {
            case 1:
                XiaomiSppPacketV2 decodedPacket = new AckPacket.Builder().setSequenceNumber(sequenceNumber).build();
                return decodedPacket;
            case 2:
                XiaomiSppPacketV2 decodedPacket2 = SessionConfigPacket.decodePayloadBytes(sequenceNumber, payloadBytes);
                return decodedPacket2;
            case 3:
                XiaomiSppPacketV2 decodedPacket3 = DataPacket.decodePacketPayload(sequenceNumber, payloadBytes);
                return decodedPacket3;
            default:
                LOG.warn("decode(): unhandled packet type {}", Integer.valueOf(packetType));
                return null;
        }
    }
}
