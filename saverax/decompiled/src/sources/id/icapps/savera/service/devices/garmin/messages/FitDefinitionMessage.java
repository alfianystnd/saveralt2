package id.icapps.savera.service.devices.garmin.messages;

import id.icapps.savera.service.devices.garmin.fit.RecordDefinition;
import id.icapps.savera.service.devices.garmin.fit.RecordHeader;
import id.icapps.savera.service.devices.garmin.messages.GFDIMessage;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes8.dex */
public class FitDefinitionMessage extends GFDIMessage {
    private final List<RecordDefinition> recordDefinitions;

    public FitDefinitionMessage(List<RecordDefinition> recordDefinitions, GFDIMessage.GarminMessage garminMessage) {
        this.recordDefinitions = recordDefinitions;
        this.garminMessage = garminMessage;
        this.statusMessage = getStatusMessage();
    }

    public FitDefinitionMessage(List<RecordDefinition> recordDefinitions) {
        this.recordDefinitions = recordDefinitions;
        this.garminMessage = GFDIMessage.GarminMessage.FIT_DEFINITION;
    }

    public static FitDefinitionMessage parseIncoming(GFDIMessage.MessageReader reader, GFDIMessage.GarminMessage garminMessage) {
        List<RecordDefinition> recordDefinitions = new ArrayList<>();
        while (reader.remaining() > 0) {
            RecordHeader recordHeader = new RecordHeader((byte) reader.readByte());
            recordDefinitions.add(RecordDefinition.parseIncoming(reader, recordHeader));
        }
        return new FitDefinitionMessage(recordDefinitions, garminMessage);
    }

    public List<RecordDefinition> getRecordDefinitions() {
        return this.recordDefinitions;
    }

    @Override // id.icapps.savera.service.devices.garmin.messages.GFDIMessage
    protected boolean generateOutgoing() {
        MessageWriter writer = new MessageWriter(this.response);
        writer.writeShort(0);
        writer.writeShort(this.garminMessage.getId());
        for (RecordDefinition recordDefinition : this.recordDefinitions) {
            recordDefinition.generateOutgoingPayload(writer);
        }
        return true;
    }
}
