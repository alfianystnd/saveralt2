package id.icapps.savera.service.devices.withingssteelhr.communication.datastructures;

import java.nio.ByteBuffer;

/* loaded from: classes6.dex */
public class Challenge extends WithingsStructure {
    private byte[] challenge;
    private String macAddress;

    public void setMacAddress(String macAddress) {
        this.macAddress = macAddress;
    }

    public void setChallenge(byte[] challenge) {
        this.challenge = challenge;
    }

    public String getMacAddress() {
        return this.macAddress;
    }

    public byte[] getChallenge() {
        return this.challenge;
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure
    public short getLength() {
        int challengeLength = 0;
        int macAddressLength = (this.macAddress != null ? this.macAddress.getBytes().length : 0) + 1;
        if (this.challenge != null) {
            challengeLength = this.challenge.length;
        }
        return (short) (macAddressLength + challengeLength + 5);
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure
    protected void fillinTypeSpecificData(ByteBuffer buffer) {
        addStringAsBytesWithLengthByte(buffer, this.macAddress);
        if (this.challenge != null) {
            buffer.put((byte) this.challenge.length);
            buffer.put(this.challenge);
        } else {
            buffer.put((byte) 0);
        }
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure
    public void fillFromRawDataAsBuffer(ByteBuffer rawDataBuffer) {
        this.macAddress = getNextString(rawDataBuffer);
        this.challenge = getNextByteArray(rawDataBuffer);
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure
    public short getType() {
        return WithingsStructureType.CHALLENGE;
    }
}
