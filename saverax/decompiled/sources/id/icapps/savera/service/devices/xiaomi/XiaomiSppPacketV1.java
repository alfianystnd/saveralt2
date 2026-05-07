package id.icapps.savera.service.devices.xiaomi;

import id.icapps.savera.proto.xiaomi.XiaomiProto;
import id.icapps.savera.service.devices.xiaomi.XiaomiChannelHandler;
import id.icapps.savera.util.C2505GB;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Arrays;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes12.dex */
public class XiaomiSppPacketV1 {
    public static final int CHANNEL_FITNESS = 3;
    public static final int CHANNEL_MASS = 5;
    public static final int CHANNEL_OTA = 7;
    public static final int CHANNEL_PROTO_RX = 1;
    public static final int CHANNEL_PROTO_TX = 2;
    public static final int CHANNEL_VERSION = 0;
    public static final int CHANNEL_VOICE = 4;
    public static final int DATA_TYPE_AUTH = 2;
    public static final int DATA_TYPE_ENCRYPTED = 1;
    public static final int DATA_TYPE_PLAIN = 0;
    public static final int OPCODE_READ = 0;
    public static final int OPCODE_SEND = 2;
    private XiaomiChannelHandler.Channel channel;
    private int dataType;
    private boolean flag;
    private int frameSerial;
    private boolean needsResponse;
    private int opCode;
    private byte[] payload;
    private int rawChannel;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) XiaomiSppPacketV1.class);
    public static final byte[] PACKET_PREAMBLE = {-70, -36, -2};
    public static final byte[] PACKET_EPILOGUE = {-17};

    public static int getDataTypeForChannel(XiaomiChannelHandler.Channel channel) {
        switch (channel) {
            case Authentication:
                return 2;
            case ProtobufCommand:
            case Version:
            case Data:
                return 1;
            case Activity:
                return 0;
            default:
                LOG.warn("getDataTypeForChannel(): cannot determine data type for channel {}", channel);
                return 0;
        }
    }

    /* loaded from: classes12.dex */
    public static class Builder {
        private byte[] payload = new byte[0];
        private boolean flag = true;
        private boolean needsResponse = false;
        private XiaomiChannelHandler.Channel channel = XiaomiChannelHandler.Channel.Unknown;
        private int opCode = -1;
        private int frameSerial = -1;
        private int dataType = -1;

        public XiaomiSppPacketV1 build() {
            XiaomiSppPacketV1 result = new XiaomiSppPacketV1();
            result.channel = this.channel;
            result.flag = this.flag;
            result.needsResponse = this.needsResponse;
            result.opCode = this.opCode;
            result.frameSerial = this.frameSerial;
            result.dataType = this.dataType;
            result.payload = this.payload;
            result.rawChannel = XiaomiSppPacketV1.getRawChannel(this.channel, true);
            return result;
        }

        public Builder channel(XiaomiChannelHandler.Channel channel) {
            this.channel = channel;
            return this;
        }

        public Builder flag(boolean flag) {
            this.flag = flag;
            return this;
        }

        public Builder needsResponse(boolean needsResponse) {
            this.needsResponse = needsResponse;
            return this;
        }

        public Builder opCode(int opCode) {
            this.opCode = opCode;
            return this;
        }

        public Builder frameSerial(int frameSerial) {
            this.frameSerial = frameSerial;
            return this;
        }

        public Builder dataType(int dataType) {
            this.dataType = dataType;
            return this;
        }

        public Builder payload(byte[] payload) {
            this.payload = payload;
            return this;
        }
    }

    public XiaomiChannelHandler.Channel getChannel() {
        return this.channel;
    }

    public int getDataType() {
        return this.dataType;
    }

    public byte[] getPayload() {
        return this.payload;
    }

    public byte[] getDecryptedPayload(XiaomiAuthService authService) {
        if (this.payload == null) {
            LOG.warn("getDecryptedPayload(): payload is null");
            return null;
        }
        if (authService == null) {
            LOG.warn("getDecryptedPayload(): authService is null");
            return this.payload;
        }
        if (!authService.isEncryptionInitialized() && this.dataType == 1) {
            LOG.warn("getDecryptedPayload(): authService is not ready to decrypt");
            return this.payload;
        }
        if (this.dataType == 1) {
            return authService.decrypt(this.payload);
        }
        return this.payload;
    }

    public boolean needsResponse() {
        return this.needsResponse;
    }

    public boolean hasFlag() {
        return this.flag;
    }

    public static XiaomiSppPacketV1 fromXiaomiCommand(XiaomiProto.Command command, int frameCounter, boolean needsResponse) {
        Builder needsResponse2 = newBuilder().channel(XiaomiChannelHandler.Channel.ProtobufCommand).needsResponse(needsResponse);
        int i = 1;
        if (command.getType() == 1 && command.getSubtype() >= 17) {
            i = 2;
        }
        return needsResponse2.dataType(i).frameSerial(frameCounter).opCode(2).payload(command.toByteArray()).build();
    }

    public static Builder newBuilder() {
        return new Builder();
    }

    public String toString() {
        return String.format(Locale.ROOT, "SppPacket{ channel=%s, rawChannel=%d, flag=%b, needsResponse=%b, opCode=0x%x, frameSerial=0x%x, dataType=0x%x, payloadSize=%d }", this.channel, Integer.valueOf(this.rawChannel), Boolean.valueOf(this.flag), Boolean.valueOf(this.needsResponse), Integer.valueOf(this.opCode), Integer.valueOf(this.frameSerial), Integer.valueOf(this.dataType), Integer.valueOf(this.payload.length));
    }

    public static int getRawChannel(XiaomiChannelHandler.Channel channel, boolean tx) {
        switch (channel) {
            case Authentication:
            case ProtobufCommand:
                return tx ? 2 : 1;
            case Version:
                return 0;
            case Data:
                return 5;
            case Activity:
                return 3;
            default:
                LOG.warn("Raw channel for {} unknown", channel);
                return -1;
        }
    }

    public static XiaomiChannelHandler.Channel getChannel(byte rawChannel) {
        switch (rawChannel & 255) {
            case 0:
                return XiaomiChannelHandler.Channel.Version;
            case 1:
            case 2:
                return XiaomiChannelHandler.Channel.ProtobufCommand;
            case 3:
                return XiaomiChannelHandler.Channel.Activity;
            case 4:
            default:
                LOG.warn("Cannot convert raw channel {} to known channel", Integer.valueOf(rawChannel & 255));
                return XiaomiChannelHandler.Channel.Unknown;
            case 5:
                return XiaomiChannelHandler.Channel.Data;
        }
    }

    public static XiaomiSppPacketV1 decode(byte[] packet) {
        if (packet.length < 11) {
            LOG.error("Cannot decode incomplete packet");
            return null;
        }
        ByteBuffer buffer = ByteBuffer.wrap(packet).order(ByteOrder.LITTLE_ENDIAN);
        byte[] preamble = new byte[PACKET_PREAMBLE.length];
        buffer.get(preamble);
        if (!Arrays.equals(PACKET_PREAMBLE, preamble)) {
            LOG.error("Expected preamble (0x{}) does not match found preamble (0x{})", C2505GB.hexdump(PACKET_PREAMBLE), C2505GB.hexdump(preamble));
            return null;
        }
        byte channel = buffer.get();
        if ((channel & 240) != 0) {
            LOG.warn("Reserved bits in channel byte are non-zero: 0b{}", Integer.toBinaryString((channel & 240) >> 4));
            channel = 15;
        }
        byte flags = buffer.get();
        boolean flag = (flags & 128) != 0;
        boolean needsResponse = (flags & 64) != 0;
        if ((flags & 15) != 0) {
            LOG.warn("Reserved bits in flags byte are non-zero: 0b{}", Integer.toBinaryString(flags & 15));
        }
        int payloadLength = (buffer.getShort() & 65535) - 3;
        if (payloadLength + 11 > packet.length) {
            LOG.error("Packet incomplete (expected length: {}, actual length: {})", Integer.valueOf(payloadLength + 11), Integer.valueOf(packet.length));
            return null;
        }
        int opCode = buffer.get() & 255;
        int frameSerial = buffer.get() & 255;
        int dataType = buffer.get() & 255;
        byte[] payload = new byte[payloadLength];
        buffer.get(payload);
        byte[] epilogue = new byte[PACKET_EPILOGUE.length];
        buffer.get(epilogue);
        if (!Arrays.equals(PACKET_EPILOGUE, epilogue)) {
            LOG.error("Expected epilogue (0x{}) does not match actual epilogue (0x{})", C2505GB.hexdump(PACKET_EPILOGUE), C2505GB.hexdump(epilogue));
            return null;
        }
        XiaomiSppPacketV1 result = new XiaomiSppPacketV1();
        result.rawChannel = channel;
        result.channel = getChannel(channel);
        result.flag = flag;
        result.needsResponse = needsResponse;
        result.opCode = opCode;
        result.frameSerial = frameSerial;
        result.dataType = dataType;
        result.payload = payload;
        return result;
    }

    public byte[] encode(XiaomiAuthService authService, AtomicInteger encryptionCounter) {
        byte[] payload = this.payload;
        if (this.dataType == 1 && this.channel == XiaomiChannelHandler.Channel.ProtobufCommand) {
            int packetCounter = encryptionCounter.incrementAndGet();
            byte[] payload2 = authService.encrypt(payload, packetCounter);
            payload = ByteBuffer.allocate(payload2.length + 2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) packetCounter).put(payload2).array();
        } else if (this.dataType == 1) {
            payload = authService.encrypt(payload, 0);
        }
        ByteBuffer buffer = ByteBuffer.allocate(payload.length + 11).order(ByteOrder.LITTLE_ENDIAN);
        buffer.put(PACKET_PREAMBLE);
        buffer.put((byte) (getRawChannel(this.channel, true) & 15));
        buffer.put((byte) ((this.needsResponse ? 64 : 0) | (this.flag ? 128 : 0)));
        buffer.putShort((short) (payload.length + 3));
        buffer.put((byte) (this.opCode & 255));
        buffer.put((byte) (this.frameSerial & 255));
        buffer.put((byte) (this.dataType & 255));
        buffer.put(payload);
        buffer.put(PACKET_EPILOGUE);
        return buffer.array();
    }
}
