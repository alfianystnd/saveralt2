package id.icapps.savera.service.devices.garmin.fit.messages;

import id.icapps.savera.service.devices.garmin.fit.RecordData;
import id.icapps.savera.service.devices.garmin.fit.RecordDefinition;
import id.icapps.savera.service.devices.garmin.fit.RecordHeader;

/* loaded from: classes10.dex */
public class FitTimestampCorrelation extends RecordData {
    public FitTimestampCorrelation(RecordDefinition recordDefinition, RecordHeader recordHeader) {
        super(recordDefinition, recordHeader);
        int globalNumber = recordDefinition.getGlobalFITMessage().getNumber();
        if (globalNumber != 162) {
            throw new IllegalArgumentException("FitTimestampCorrelation expects global messages of 162, got " + globalNumber);
        }
    }

    public Long getLocalTimestamp() {
        return (Long) getFieldByNumber(3);
    }

    public Long getTimestamp() {
        return (Long) getFieldByNumber(253);
    }
}
