package id.icapps.savera.service.devices.garmin.fit.messages;

import id.icapps.savera.service.devices.garmin.fit.RecordData;
import id.icapps.savera.service.devices.garmin.fit.RecordDefinition;
import id.icapps.savera.service.devices.garmin.fit.RecordHeader;
import id.icapps.savera.service.devices.garmin.fit.fieldDefinitions.FieldDefinitionGoalSource;
import id.icapps.savera.service.devices.garmin.fit.fieldDefinitions.FieldDefinitionGoalType;

/* loaded from: classes10.dex */
public class FitGoals extends RecordData {
    public FitGoals(RecordDefinition recordDefinition, RecordHeader recordHeader) {
        super(recordDefinition, recordHeader);
        int globalNumber = recordDefinition.getGlobalFITMessage().getNumber();
        if (globalNumber != 15) {
            throw new IllegalArgumentException("FitGoals expects global messages of 15, got " + globalNumber);
        }
    }

    public FieldDefinitionGoalType.Type getType() {
        return (FieldDefinitionGoalType.Type) getFieldByNumber(4);
    }

    public Long getTargetValue() {
        return (Long) getFieldByNumber(7);
    }

    public FieldDefinitionGoalSource.Source getSource() {
        return (FieldDefinitionGoalSource.Source) getFieldByNumber(11);
    }
}
