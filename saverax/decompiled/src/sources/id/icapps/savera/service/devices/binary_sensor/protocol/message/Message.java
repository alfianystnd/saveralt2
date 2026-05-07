package id.icapps.savera.service.devices.binary_sensor.protocol.message;

import id.icapps.savera.service.devices.binary_sensor.protocol.constants.MessageId;
import id.icapps.savera.service.devices.binary_sensor.protocol.parameter.Parameter;
import java.nio.ByteBuffer;

/* loaded from: classes5.dex */
public class Message {
    MessageId messageId;
    Parameter[] parameters;

    public Message(MessageId messageId, Parameter[] parameters) {
        this.messageId = messageId;
        this.parameters = parameters;
    }

    public byte[] encode() {
        int dataLength = 4;
        for (Parameter parameter : this.parameters) {
            dataLength += parameter.getPayloadLength() + 4;
        }
        ByteBuffer buffer = ByteBuffer.allocate(dataLength);
        buffer.put((byte) 0).put(this.messageId.getMessageIdByte()).put((byte) 0).put((byte) this.parameters.length);
        for (Parameter parameter2 : this.parameters) {
            buffer.put(parameter2.encode());
        }
        return buffer.array();
    }
}
