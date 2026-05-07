package id.icapps.savera.service.devices.withingssteelhr.communication.message;

import id.icapps.savera.service.btle.BLETypeConversions;
import id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.DataStructureFactory;
import id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure;
import java.util.Arrays;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes6.dex */
public class MessageFactory {
    private static final Logger logger = LoggerFactory.getLogger((Class<?>) MessageFactory.class);
    private DataStructureFactory dataStructureFactory = new DataStructureFactory();

    public MessageFactory(DataStructureFactory dataStructureFactory) {
    }

    public Message createMessageFromRawData(byte[] rawData) {
        if (rawData.length < 5) {
            return null;
        }
        if (rawData[0] != 1) {
            return null;
        }
        short messageTypeFromResponse = (short) (BLETypeConversions.toInt16(rawData[2], rawData[1]) & 16383);
        boolean isIncoming = rawData[1] == 65 || rawData[1] == -127;
        Message message = new WithingsMessage(messageTypeFromResponse, isIncoming);
        byte[] rawStructureData = Arrays.copyOfRange(rawData, 5, rawData.length);
        List<WithingsStructure> structures = this.dataStructureFactory.createStructuresFromRawData(rawStructureData);
        for (WithingsStructure structure : structures) {
            message.addDataStructure(structure);
        }
        return message;
    }
}
