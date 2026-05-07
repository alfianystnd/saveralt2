package id.icapps.savera.service.devices.withingssteelhr.communication.datastructures;

import java.nio.ByteBuffer;

/* loaded from: classes6.dex */
public class ChallengeResponse extends WithingsStructure {
    private byte[] response = new byte[0];

    public byte[] getResponse() {
        return this.response;
    }

    public void setResponse(byte[] response) {
        this.response = response;
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure
    public short getLength() {
        return (short) ((this.response != null ? this.response.length : 0) + 5);
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure
    protected void fillinTypeSpecificData(ByteBuffer buffer) {
        addByteArrayWithLengthByte(buffer, this.response);
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure
    public void fillFromRawDataAsBuffer(ByteBuffer rawDataBuffer) {
        this.response = getNextByteArray(rawDataBuffer);
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure
    public short getType() {
        return WithingsStructureType.CHALLENGE_RESPONSE;
    }
}
