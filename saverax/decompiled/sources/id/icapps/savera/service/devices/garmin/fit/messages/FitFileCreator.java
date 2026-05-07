package id.icapps.savera.service.devices.garmin.fit.messages;

import id.icapps.savera.service.devices.garmin.fit.RecordData;
import id.icapps.savera.service.devices.garmin.fit.RecordDefinition;
import id.icapps.savera.service.devices.garmin.fit.RecordHeader;

/* loaded from: classes10.dex */
public class FitFileCreator extends RecordData {
    public FitFileCreator(RecordDefinition recordDefinition, RecordHeader recordHeader) {
        super(recordDefinition, recordHeader);
        int globalNumber = recordDefinition.getGlobalFITMessage().getNumber();
        if (globalNumber != 49) {
            throw new IllegalArgumentException("FitFileCreator expects global messages of 49, got " + globalNumber);
        }
    }

    public Integer getSoftwareVersion() {
        return (Integer) getFieldByNumber(0);
    }

    public Integer getHardwareVersion() {
        return (Integer) getFieldByNumber(1);
    }
}
