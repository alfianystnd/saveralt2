package id.icapps.savera.service.devices.garmin.messages;

import id.icapps.savera.deviceevents.GBDeviceEvent;
import id.icapps.savera.service.devices.garmin.ChecksumCalculator;
import id.icapps.savera.service.devices.garmin.GarminByteBufferReader;
import id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeShort$$ExternalSyntheticBackport0;
import id.icapps.savera.service.devices.garmin.messages.status.GFDIStatusMessage;
import id.icapps.savera.service.devices.garmin.messages.status.GenericStatusMessage;
import id.icapps.savera.util.GB;
import java.lang.reflect.Method;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Collections;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes8.dex */
public abstract class GFDIMessage {
    protected static final Logger LOG = LoggerFactory.getLogger((Class<?>) GFDIMessage.class);
    private static int maxPacketSize = 375;
    protected GarminMessage garminMessage;
    protected final ByteBuffer response = ByteBuffer.allocate(1000);
    protected GFDIStatusMessage statusMessage;

    protected abstract boolean generateOutgoing();

    public static int getMaxPacketSize() {
        return maxPacketSize;
    }

    public static void setMaxPacketSize(int maxPacketSize2) {
        maxPacketSize = maxPacketSize2;
    }

    public static GFDIMessage parseIncoming(byte[] message) {
        MessageReader messageReader = new MessageReader(message);
        int messageType = messageReader.readShort();
        try {
            GarminMessage garminMessage = GarminMessage.fromId(messageType);
            if (garminMessage == null) {
                LOG.warn("Unknown message type {}, message {}", Integer.valueOf(messageType), message);
                return new UnhandledMessage(messageType);
            }
            Method m = garminMessage.objectClass.getMethod("parseIncoming", MessageReader.class, GarminMessage.class);
            return (GFDIMessage) garminMessage.objectClass.cast(m.invoke(null, messageReader, garminMessage));
        } catch (Exception e) {
            LOG.error("UNHANDLED GFDI MESSAGE TYPE {}, MESSAGE {}", Integer.valueOf(messageType), message, e);
            return new UnhandledMessage(messageType);
        } finally {
            messageReader.warnIfLeftover(messageType);
        }
    }

    public byte[] getOutgoingMessage() {
        this.response.clear();
        boolean toSend = generateOutgoing();
        this.response.order(ByteOrder.LITTLE_ENDIAN);
        if (!toSend) {
            return null;
        }
        addLengthAndChecksum();
        this.response.flip();
        byte[] packet = new byte[this.response.limit()];
        this.response.get(packet);
        return packet;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public GFDIStatusMessage getStatusMessage() {
        return new GenericStatusMessage(this.garminMessage, Status.ACK);
    }

    public List<GBDeviceEvent> getGBDeviceEvent() {
        return Collections.emptyList();
    }

    public byte[] getAckBytestream() {
        if (this.statusMessage == null) {
            return null;
        }
        return this.statusMessage.getOutgoingMessage();
    }

    private void addLengthAndChecksum() {
        this.response.putShort(0, (short) (this.response.position() + 2));
        this.response.putShort((short) ChecksumCalculator.computeCrc(this.response.asReadOnlyBuffer(), 0, this.response.position()));
    }

    /* loaded from: classes8.dex */
    public enum GarminMessage {
        RESPONSE(5000, GFDIStatusMessage.class),
        DOWNLOAD_REQUEST(5002, DownloadRequestMessage.class),
        UPLOAD_REQUEST(5003, UploadRequestMessage.class),
        FILE_TRANSFER_DATA(5004, FileTransferDataMessage.class),
        CREATE_FILE(5005, CreateFileMessage.class),
        SET_FILE_FLAG(5008, SetFileFlagsMessage.class),
        FIT_DEFINITION(5011, FitDefinitionMessage.class),
        FIT_DATA(5012, FitDataMessage.class),
        WEATHER_REQUEST(5014, WeatherMessage.class),
        DEVICE_INFORMATION(5024, DeviceInformationMessage.class),
        DEVICE_SETTINGS(5026, SetDeviceSettingsMessage.class),
        SYSTEM_EVENT(5030, SystemEventMessage.class),
        SUPPORTED_FILE_TYPES_REQUEST(5031, SupportedFileTypesMessage.class),
        NOTIFICATION_UPDATE(5033, NotificationUpdateMessage.class),
        NOTIFICATION_CONTROL(5034, NotificationControlMessage.class),
        NOTIFICATION_DATA(5035, NotificationDataMessage.class),
        NOTIFICATION_SUBSCRIPTION(5036, NotificationSubscriptionMessage.class),
        FIND_MY_PHONE_REQUEST(5039, FindMyPhoneRequestMessage.class),
        FIND_MY_PHONE_CANCEL(5040, FindMyPhoneCancelMessage.class),
        MUSIC_CONTROL(5041, MusicControlMessage.class),
        MUSIC_CONTROL_CAPABILITIES(5042, MusicControlCapabilitiesMessage.class),
        PROTOBUF_REQUEST(5043, ProtobufMessage.class),
        PROTOBUF_RESPONSE(5044, ProtobufMessage.class),
        MUSIC_CONTROL_ENTITY_UPDATE(5049, MusicControlEntityUpdateMessage.class),
        CONFIGURATION(5050, ConfigurationMessage.class),
        CURRENT_TIME_REQUEST(5052, CurrentTimeRequestMessage.class),
        AUTH_NEGOTIATION(5101, AuthNegotiationMessage.class);


        /* renamed from: id, reason: collision with root package name */
        private final int f206id;
        private final Class<? extends GFDIMessage> objectClass;

        GarminMessage(int id2, Class cls) {
            this.f206id = id2;
            this.objectClass = cls;
        }

        public static Class<? extends GFDIMessage> getClassFromId(int id2) {
            for (GarminMessage garminMessage : values()) {
                if (garminMessage.getId() == id2) {
                    return garminMessage.getObjectClass();
                }
            }
            return null;
        }

        public static GarminMessage fromId(int id2) {
            for (GarminMessage garminMessage : values()) {
                if (garminMessage.getId() == id2) {
                    return garminMessage;
                }
            }
            return null;
        }

        public int getId() {
            return this.f206id;
        }

        private Class<? extends GFDIMessage> getObjectClass() {
            return this.objectClass;
        }
    }

    /* loaded from: classes8.dex */
    public enum Status {
        ACK,
        NAK,
        UNSUPPORTED,
        DECODE_ERROR,
        CRC_ERROR,
        LENGTH_ERROR;

        public static Status fromCode(int code) {
            for (Status status : values()) {
                if (status.ordinal() == code) {
                    return status;
                }
            }
            throw new IllegalArgumentException("Unknown status code " + code);
        }
    }

    /* loaded from: classes8.dex */
    public static class MessageReader extends GarminByteBufferReader {
        private final int payloadSize;

        public MessageReader(byte[] data) {
            super(data);
            this.byteBuffer.order(ByteOrder.LITTLE_ENDIAN);
            this.payloadSize = readShort();
            checkSize();
            checkCRC();
            this.byteBuffer.limit(this.payloadSize - 2);
        }

        public void skip(int offset) {
            if (remaining() < offset) {
                throw new IllegalStateException();
            }
            this.byteBuffer.position(this.byteBuffer.position() + offset);
        }

        private void checkSize() {
            if (this.payloadSize != this.byteBuffer.capacity()) {
                GFDIMessage.LOG.error("Received GFDI packet with invalid length: {} vs {}", Integer.valueOf(this.payloadSize), Integer.valueOf(this.byteBuffer.capacity()));
                throw new IllegalArgumentException("Received GFDI packet with invalid length");
            }
        }

        private void checkCRC() {
            int crc = BaseTypeShort$$ExternalSyntheticBackport0.m(this.byteBuffer.getShort(this.payloadSize - 2));
            int correctCrc = ChecksumCalculator.computeCrc(this.byteBuffer.asReadOnlyBuffer(), 0, this.payloadSize - 2);
            if (crc != correctCrc) {
                GFDIMessage.LOG.error("Received GFDI packet with invalid CRC: {} vs {}", Integer.valueOf(crc), Integer.valueOf(correctCrc));
                throw new IllegalArgumentException("Received GFDI packet with invalid CRC");
            }
        }

        public void warnIfLeftover(int messageType) {
            if (this.byteBuffer.hasRemaining() && this.byteBuffer.position() < this.byteBuffer.limit()) {
                int pos = this.byteBuffer.position();
                int numBytes = this.byteBuffer.limit() - this.byteBuffer.position();
                byte[] leftover = new byte[numBytes];
                this.byteBuffer.get(leftover);
                this.byteBuffer.position(pos);
                GFDIMessage.LOG.warn("Leftover bytes when parsing message type {}. Bytes: {}, complete message: {}", Integer.valueOf(messageType), GB.hexdump(leftover), GB.hexdump(this.byteBuffer.array()));
            }
        }
    }
}
