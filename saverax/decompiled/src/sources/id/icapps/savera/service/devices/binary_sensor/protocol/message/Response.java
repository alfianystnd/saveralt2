package id.icapps.savera.service.devices.binary_sensor.protocol.message;

import id.icapps.savera.service.devices.binary_sensor.protocol.constants.MessageId;
import id.icapps.savera.service.devices.binary_sensor.protocol.parameter.Parameter;

/* loaded from: classes5.dex */
public class Response {
    MessageId messageId;
    Parameter[] parameters;

    public MessageId getMessageId() {
        return this.messageId;
    }

    public Parameter[] getParameters() {
        return this.parameters;
    }

    public Response(MessageId messageId, Parameter[] parameters) {
        this.messageId = messageId;
        this.parameters = parameters;
    }
}
