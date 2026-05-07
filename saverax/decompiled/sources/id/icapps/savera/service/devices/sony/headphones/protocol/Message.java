package id.icapps.savera.service.devices.sony.headphones.protocol;

import androidx.core.view.MotionEventCompat;
import androidx.core.view.ViewCompat;
import id.icapps.savera.util.C2505GB;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes9.dex */
public class Message {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) Message.class);
    public static final byte MESSAGE_ESCAPE = 61;
    public static final byte MESSAGE_ESCAPE_MASK = -17;
    public static final byte MESSAGE_HEADER = 62;
    public static final byte MESSAGE_TRAILER = 60;
    private final byte[] payload;
    private final byte sequenceNumber;
    private final MessageType type;

    public Message(MessageType type, byte sequenceNumber, byte[] payload) {
        this.type = type;
        this.sequenceNumber = sequenceNumber;
        this.payload = payload;
    }

    public byte[] encode() {
        ByteBuffer buf = ByteBuffer.allocate(this.payload.length + 6);
        buf.order(ByteOrder.BIG_ENDIAN);
        buf.put(this.type.getCode());
        buf.put(this.sequenceNumber);
        buf.putInt(this.payload.length);
        buf.put(this.payload);
        return encodeMessage(buf.array());
    }

    public MessageType getType() {
        return this.type;
    }

    public byte getSequenceNumber() {
        return this.sequenceNumber;
    }

    public byte[] getPayload() {
        return this.payload;
    }

    public String toString() {
        return this.payload.length > 0 ? String.format(Locale.getDefault(), "Message{Cmd=%s, Seq=%d, PayloadType=%d, Payload=%s}", this.type, Byte.valueOf(this.sequenceNumber), Byte.valueOf(this.payload[0]), C2505GB.hexdump(this.payload)) : String.format(Locale.getDefault(), "Message{Cmd=%s, Seq=%d}", this.type, Byte.valueOf(this.sequenceNumber));
    }

    public static Message fromBytes(byte[] rawBytes) {
        if (rawBytes[0] != 62) {
            throw new IllegalArgumentException(String.format("Invalid header %02x", Byte.valueOf(rawBytes[0])));
        }
        if (rawBytes[rawBytes.length - 1] != 60) {
            throw new IllegalArgumentException(String.format("Invalid trailer %02x", Byte.valueOf(rawBytes[0])));
        }
        byte[] messageBytes = unescape(rawBytes);
        String hexdump = C2505GB.hexdump(messageBytes, 0, messageBytes.length);
        byte messageChecksum = messageBytes[messageBytes.length - 2];
        byte expectedChecksum = calcChecksum(messageBytes, 1, messageBytes.length - 2);
        if (messageChecksum != expectedChecksum) {
            LOG.warn(String.format("Invalid checksum %02x for %s (expected %02x)", Byte.valueOf(messageChecksum), hexdump, Byte.valueOf(expectedChecksum)));
            return null;
        }
        int payloadLength = ((messageBytes[3] << 24) & ViewCompat.MEASURED_STATE_MASK) | ((messageBytes[4] << 16) & 16711680) | ((messageBytes[5] << 8) & MotionEventCompat.ACTION_POINTER_INDEX_MASK) | (messageBytes[6] & 255);
        if (payloadLength != messageBytes.length - 9) {
            LOG.warn("Unexpected payload length {}, expected {}", Integer.valueOf(messageBytes.length - 7), Integer.valueOf(payloadLength));
            return null;
        }
        byte rawMessageType = messageBytes[1];
        MessageType messageType = MessageType.fromCode(rawMessageType);
        if (messageType == null) {
            LOG.warn("Unknown message type {}", String.format("%02x", Byte.valueOf(rawMessageType)));
            return null;
        }
        byte sequenceNumber = messageBytes[2];
        byte[] payload = new byte[payloadLength];
        System.arraycopy(messageBytes, 7, payload, 0, payloadLength);
        return new Message(messageType, sequenceNumber, payload);
    }

    public static byte[] encodeMessage(byte[] message) {
        ByteArrayOutputStream cmdStream = new ByteArrayOutputStream(message.length + 2);
        cmdStream.write(62);
        byte checksum = calcChecksum(message, 0, message.length);
        try {
            cmdStream.write(escape(message));
            cmdStream.write(escape(new byte[]{checksum}));
        } catch (IOException e) {
            LOG.error("This should never happen", (Throwable) e);
        }
        cmdStream.write(60);
        return cmdStream.toByteArray();
    }

    public static byte[] escape(byte[] bytes) {
        ByteArrayOutputStream escapedStream = new ByteArrayOutputStream(bytes.length);
        for (byte b : bytes) {
            switch (b) {
                case 60:
                case 61:
                case 62:
                    escapedStream.write(61);
                    escapedStream.write(b & (-17));
                    break;
                default:
                    escapedStream.write(b);
                    break;
            }
        }
        return escapedStream.toByteArray();
    }

    public static byte[] unescape(byte[] bytes) {
        ByteArrayOutputStream unescapedStream = new ByteArrayOutputStream(bytes.length);
        int i = 0;
        while (i < bytes.length) {
            byte b = bytes[i];
            if (b == 61) {
                i++;
                if (i >= bytes.length) {
                    throw new IllegalArgumentException("Invalid escape character at end of array");
                }
                unescapedStream.write(bytes[i] | 16);
            } else {
                unescapedStream.write(b);
            }
            i++;
        }
        return unescapedStream.toByteArray();
    }

    public static byte calcChecksum(byte[] message, int start, int end) {
        int chk = 0;
        for (int i = start; i < end; i++) {
            chk += message[i] & 255;
        }
        return (byte) chk;
    }

    public static byte[] hexToBytes(String payloadHex) {
        String[] parts = payloadHex.split(":");
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        for (String b : parts) {
            stream.write((byte) ((Character.digit(b.charAt(0), 16) << 4) + Character.digit(b.charAt(1), 16)));
        }
        return stream.toByteArray();
    }
}
