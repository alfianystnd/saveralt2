package id.icapps.savera.service.devices.garmin.messages;

import id.icapps.savera.service.devices.garmin.fit.PredefinedLocalMessage;
import id.icapps.savera.service.devices.garmin.fit.RecordData;
import id.icapps.savera.service.devices.garmin.fit.RecordHeader;
import id.icapps.savera.service.devices.garmin.messages.GFDIMessage;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes8.dex */
public class FitDataMessage extends GFDIMessage {
    private final List<RecordData> recordDataList;

    public FitDataMessage(List<RecordData> recordDataList, GFDIMessage.GarminMessage garminMessage) {
        this.recordDataList = recordDataList;
        this.garminMessage = garminMessage;
    }

    public FitDataMessage(List<RecordData> recordDataList) {
        this.recordDataList = recordDataList;
        this.garminMessage = GFDIMessage.GarminMessage.FIT_DATA;
    }

    public static FitDataMessage parseIncoming(GFDIMessage.MessageReader reader, GFDIMessage.GarminMessage garminMessage) {
        List<RecordData> recordDataList = new ArrayList<>();
        while (reader.remaining() > 0) {
            RecordHeader recordHeader = new RecordHeader((byte) reader.readByte());
            if (recordHeader.isDefinition()) {
                return null;
            }
            PredefinedLocalMessage predefinedLocalMessage = PredefinedLocalMessage.fromType(recordHeader.getLocalMessageType());
            if (predefinedLocalMessage == null) {
                LOG.warn("Local message is null");
                return null;
            }
            RecordData recordData = new RecordData(predefinedLocalMessage.getRecordDefinition(), predefinedLocalMessage.getRecordDefinition().getRecordHeader());
            recordData.parseDataMessage(reader, null);
            recordDataList.add(recordData);
        }
        return new FitDataMessage(recordDataList, garminMessage);
    }

    public List<RecordData> getRecordDataList() {
        return this.recordDataList;
    }

    @Override // id.icapps.savera.service.devices.garmin.messages.GFDIMessage
    protected boolean generateOutgoing() {
        MessageWriter writer = new MessageWriter(this.response);
        writer.writeShort(0);
        writer.writeShort(this.garminMessage.getId());
        for (RecordData recordData : this.recordDataList) {
            recordData.generateOutgoingDataPayload(writer);
        }
        return true;
    }
}
