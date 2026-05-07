package id.icapps.savera.service.devices.garmin.fit.messages;

import id.icapps.savera.service.devices.garmin.fit.RecordData;
import id.icapps.savera.service.devices.garmin.fit.RecordDefinition;
import id.icapps.savera.service.devices.garmin.fit.RecordHeader;

/* loaded from: classes10.dex */
public class FitHrvValue extends RecordData {
    public FitHrvValue(RecordDefinition recordDefinition, RecordHeader recordHeader) {
        super(recordDefinition, recordHeader);
        int globalNumber = recordDefinition.getGlobalFITMessage().getNumber();
        if (globalNumber != 371) {
            throw new IllegalArgumentException("FitHrvValue expects global messages of 371, got " + globalNumber);
        }
    }

    public Float getValue() {
        return (Float) getFieldByNumber(0);
    }

    public Long getTimestamp() {
        return (Long) getFieldByNumber(253);
    }
}
