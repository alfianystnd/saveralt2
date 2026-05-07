package id.icapps.savera.service.devices.sony.headphones.protocol;

import id.icapps.savera.util.C2505GB;

/* loaded from: classes9.dex */
public class Request {
    private final MessageType messageType;
    private final byte[] payload;

    public Request(MessageType messageType, byte[] payload) {
        this.messageType = messageType;
        this.payload = payload;
    }

    public Request(MessageType messageType, int... payload) {
        this.messageType = messageType;
        this.payload = new byte[payload.length];
        for (int i = 0; i < payload.length; i++) {
            this.payload[i] = (byte) payload[i];
        }
    }

    public MessageType messageType() {
        return this.messageType;
    }

    public byte[] payload() {
        return this.payload;
    }

    public final Message toMessage(byte sequenceNumber) {
        return new Message(messageType(), sequenceNumber, payload());
    }

    public final byte[] encode(byte sequenceNumber) {
        return toMessage(sequenceNumber).encode();
    }

    public static Request fromHex(MessageType messageType, String payload) {
        return new Request(messageType, C2505GB.hexStringToByteArray(payload));
    }
}
