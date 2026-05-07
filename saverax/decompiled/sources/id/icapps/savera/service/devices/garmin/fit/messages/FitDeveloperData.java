package id.icapps.savera.service.devices.garmin.fit.messages;

import id.icapps.savera.service.devices.garmin.fit.RecordData;
import id.icapps.savera.service.devices.garmin.fit.RecordDefinition;
import id.icapps.savera.service.devices.garmin.fit.RecordHeader;

/* loaded from: classes10.dex */
public class FitDeveloperData extends RecordData {
    public FitDeveloperData(RecordDefinition recordDefinition, RecordHeader recordHeader) {
        super(recordDefinition, recordHeader);
        int globalNumber = recordDefinition.getGlobalFITMessage().getNumber();
        if (globalNumber != 207) {
            throw new IllegalArgumentException("FitDeveloperData expects global messages of 207, got " + globalNumber);
        }
    }

    public Integer getApplicationId() {
        return (Integer) getFieldByNumber(1);
    }

    public Integer getDeveloperDataIndex() {
        return (Integer) getFieldByNumber(3);
    }
}
