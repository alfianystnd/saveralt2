package id.icapps.savera.service.devices.garmin.fit.messages;

import id.icapps.savera.service.devices.garmin.fit.RecordData;
import id.icapps.savera.service.devices.garmin.fit.RecordDefinition;
import id.icapps.savera.service.devices.garmin.fit.RecordHeader;

/* loaded from: classes10.dex */
public class FitSleepDataRaw extends RecordData {
    public FitSleepDataRaw(RecordDefinition recordDefinition, RecordHeader recordHeader) {
        super(recordDefinition, recordHeader);
        int globalNumber = recordDefinition.getGlobalFITMessage().getNumber();
        if (globalNumber != 274) {
            throw new IllegalArgumentException("FitSleepDataRaw expects global messages of 274, got " + globalNumber);
        }
    }

    public Integer getBytes() {
        return (Integer) getFieldByNumber(0);
    }
}
