package id.icapps.savera.service.devices.withingssteelhr.communication.message;

import id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure;
import java.util.List;

/* loaded from: classes6.dex */
public interface Message {
    void addDataStructure(WithingsStructure withingsStructure);

    List<WithingsStructure> getDataStructures();

    byte[] getRawData();

    <T extends WithingsStructure> T getStructureByType(Class<T> cls);

    short getType();

    boolean isIncomingMessage();

    boolean needsEOT();

    boolean needsResponse();
}
