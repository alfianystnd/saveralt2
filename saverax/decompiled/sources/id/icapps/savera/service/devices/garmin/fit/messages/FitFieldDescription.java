package id.icapps.savera.service.devices.garmin.fit.messages;

import id.icapps.savera.service.devices.garmin.fit.RecordData;
import id.icapps.savera.service.devices.garmin.fit.RecordDefinition;
import id.icapps.savera.service.devices.garmin.fit.RecordHeader;

/* loaded from: classes10.dex */
public class FitFieldDescription extends RecordData {
    public FitFieldDescription(RecordDefinition recordDefinition, RecordHeader recordHeader) {
        super(recordDefinition, recordHeader);
        int globalNumber = recordDefinition.getGlobalFITMessage().getNumber();
        if (globalNumber != 206) {
            throw new IllegalArgumentException("FitFieldDescription expects global messages of 206, got " + globalNumber);
        }
    }

    public Integer getDeveloperDataIndex() {
        return (Integer) getFieldByNumber(0);
    }

    public Integer getFieldDefinitionNumber() {
        return (Integer) getFieldByNumber(1);
    }

    public Integer getFitBaseTypeId() {
        return (Integer) getFieldByNumber(2);
    }

    public String getFieldName() {
        return (String) getFieldByNumber(3);
    }

    public String getUnits() {
        return (String) getFieldByNumber(8);
    }
}
