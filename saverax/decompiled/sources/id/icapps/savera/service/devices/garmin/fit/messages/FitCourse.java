package id.icapps.savera.service.devices.garmin.fit.messages;

import id.icapps.savera.service.devices.garmin.fit.RecordData;
import id.icapps.savera.service.devices.garmin.fit.RecordDefinition;
import id.icapps.savera.service.devices.garmin.fit.RecordHeader;

/* loaded from: classes10.dex */
public class FitCourse extends RecordData {
    public FitCourse(RecordDefinition recordDefinition, RecordHeader recordHeader) {
        super(recordDefinition, recordHeader);
        int globalNumber = recordDefinition.getGlobalFITMessage().getNumber();
        if (globalNumber != 31) {
            throw new IllegalArgumentException("FitCourse expects global messages of 31, got " + globalNumber);
        }
    }

    public Integer getSport() {
        return (Integer) getFieldByNumber(4);
    }

    public String getName() {
        return (String) getFieldByNumber(5);
    }
}
