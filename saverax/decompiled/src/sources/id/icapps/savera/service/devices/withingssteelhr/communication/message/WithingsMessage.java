package id.icapps.savera.service.devices.withingssteelhr.communication.message;

import id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure;

/* loaded from: classes6.dex */
public class WithingsMessage extends AbstractMessage {
    private ExpectedResponse expectedResponse;
    private boolean isIncoming;
    private short type;

    public WithingsMessage(short type) {
        this.expectedResponse = ExpectedResponse.SIMPLE;
        this.type = type;
    }

    public WithingsMessage(short type, boolean incoming) {
        this.expectedResponse = ExpectedResponse.SIMPLE;
        this.type = type;
        this.isIncoming = incoming;
    }

    public WithingsMessage(short type, ExpectedResponse expectedResponse) {
        this.expectedResponse = ExpectedResponse.SIMPLE;
        this.type = type;
        this.expectedResponse = expectedResponse;
    }

    public WithingsMessage(short type, WithingsStructure dataStructure) {
        this.expectedResponse = ExpectedResponse.SIMPLE;
        this.type = type;
        addDataStructure(dataStructure);
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.message.Message
    public boolean needsResponse() {
        return this.expectedResponse == ExpectedResponse.SIMPLE;
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.message.Message
    public boolean needsEOT() {
        return this.expectedResponse == ExpectedResponse.EOT;
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.message.Message
    public short getType() {
        return this.type;
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.message.Message
    public boolean isIncomingMessage() {
        return this.isIncoming;
    }
}
