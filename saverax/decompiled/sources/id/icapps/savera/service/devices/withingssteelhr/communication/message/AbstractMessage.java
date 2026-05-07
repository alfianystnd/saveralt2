package id.icapps.savera.service.devices.withingssteelhr.communication.message;

import id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure;
import id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructureType;
import id.icapps.savera.util.C2505GB;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import p010j$.util.DesugarCollections;

/* loaded from: classes6.dex */
public abstract class AbstractMessage implements Message {
    protected static final short EOM_SIZE = 4;
    private static final int HEADER_SIZE = 5;
    private List<WithingsStructure> dataStructures = new ArrayList();

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.message.Message
    public List<WithingsStructure> getDataStructures() {
        return DesugarCollections.unmodifiableList(this.dataStructures);
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.message.Message
    public void addDataStructure(WithingsStructure data) {
        this.dataStructures.add(data);
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.message.Message
    public byte[] getRawData() {
        short structureLength = 0;
        boolean setEndOfMessage = false;
        for (WithingsStructure structure : this.dataStructures) {
            if (structure.withEndOfMessage()) {
                setEndOfMessage = true;
            }
            structureLength = (short) (structure.getLength() + structureLength);
        }
        if (setEndOfMessage) {
            structureLength = (short) (structureLength + 4);
        }
        ByteBuffer rawDataBuffer = ByteBuffer.allocate(structureLength + 5);
        rawDataBuffer.put((byte) 1);
        rawDataBuffer.putShort(getType());
        rawDataBuffer.putShort(structureLength);
        Iterator<WithingsStructure> it = this.dataStructures.iterator();
        while (it.hasNext()) {
            rawDataBuffer.put(it.next().getRawData());
        }
        if (setEndOfMessage) {
            addEndOfMessageBytes(rawDataBuffer);
        }
        return rawDataBuffer.array();
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.message.Message
    public <T extends WithingsStructure> T getStructureByType(Class<T> type) {
        Iterator<WithingsStructure> it = getDataStructures().iterator();
        while (it.hasNext()) {
            T t = (T) it.next();
            if (type.isInstance(t)) {
                return t;
            }
        }
        return null;
    }

    private void addEndOfMessageBytes(ByteBuffer buffer) {
        buffer.putShort(WithingsStructureType.END_OF_TRANSMISSION);
        buffer.putShort((short) 0);
    }

    public String toString() {
        return C2505GB.hexdump(getRawData()).toLowerCase(Locale.ROOT);
    }
}
