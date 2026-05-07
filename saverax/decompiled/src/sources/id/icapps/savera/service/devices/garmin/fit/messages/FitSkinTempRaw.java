package id.icapps.savera.service.devices.garmin.fit.messages;

import id.icapps.savera.service.devices.garmin.fit.RecordData;
import id.icapps.savera.service.devices.garmin.fit.RecordDefinition;
import id.icapps.savera.service.devices.garmin.fit.RecordHeader;

/* loaded from: classes10.dex */
public class FitSkinTempRaw extends RecordData {
    public FitSkinTempRaw(RecordDefinition recordDefinition, RecordHeader recordHeader) {
        super(recordDefinition, recordHeader);
        int globalNumber = recordDefinition.getGlobalFITMessage().getNumber();
        if (globalNumber != 397) {
            throw new IllegalArgumentException("FitSkinTempRaw expects global messages of 397, got " + globalNumber);
        }
    }

    public Float getDeviation() {
        return (Float) getFieldByNumber(1);
    }

    public Long getTimestamp() {
        return (Long) getFieldByNumber(253);
    }
}
