package id.icapps.savera.service.devices.withingssteelhr.communication.message;

import id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure;
import id.icapps.savera.util.C2505GB;
import java.util.List;

/* loaded from: classes6.dex */
public class SimpleHexToByteMessage implements Message {
    private String hexString;

    public SimpleHexToByteMessage(String hexString) {
        this.hexString = hexString;
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.message.Message
    public List<WithingsStructure> getDataStructures() {
        return null;
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.message.Message
    public void addDataStructure(WithingsStructure data) {
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.message.Message
    public short getType() {
        return (short) 0;
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.message.Message
    public byte[] getRawData() {
        return C2505GB.hexStringToByteArray(this.hexString);
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.message.Message
    public boolean needsResponse() {
        return false;
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.message.Message
    public boolean needsEOT() {
        return false;
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.message.Message
    public boolean isIncomingMessage() {
        return false;
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.message.Message
    public <T extends WithingsStructure> T getStructureByType(Class<T> type) {
        return null;
    }
}
