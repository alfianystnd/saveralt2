package id.icapps.savera.service.devices.garmin.fit.messages;

import id.icapps.savera.service.devices.garmin.fit.RecordData;
import id.icapps.savera.service.devices.garmin.fit.RecordDefinition;
import id.icapps.savera.service.devices.garmin.fit.RecordHeader;
import id.icapps.savera.service.devices.garmin.fit.fieldDefinitions.FieldDefinitionSleepStage;

/* loaded from: classes10.dex */
public class FitSleepStage extends RecordData {
    public FitSleepStage(RecordDefinition recordDefinition, RecordHeader recordHeader) {
        super(recordDefinition, recordHeader);
        int globalNumber = recordDefinition.getGlobalFITMessage().getNumber();
        if (globalNumber != 275) {
            throw new IllegalArgumentException("FitSleepStage expects global messages of 275, got " + globalNumber);
        }
    }

    public FieldDefinitionSleepStage.SleepStage getSleepStage() {
        return (FieldDefinitionSleepStage.SleepStage) getFieldByNumber(0);
    }

    public Long getTimestamp() {
        return (Long) getFieldByNumber(253);
    }
}
