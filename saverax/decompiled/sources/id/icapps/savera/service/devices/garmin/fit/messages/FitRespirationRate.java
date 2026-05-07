package id.icapps.savera.service.devices.garmin.fit.messages;

import id.icapps.savera.service.devices.garmin.fit.RecordData;
import id.icapps.savera.service.devices.garmin.fit.RecordDefinition;
import id.icapps.savera.service.devices.garmin.fit.RecordHeader;

/* loaded from: classes10.dex */
public class FitRespirationRate extends RecordData {
    public FitRespirationRate(RecordDefinition recordDefinition, RecordHeader recordHeader) {
        super(recordDefinition, recordHeader);
        int globalNumber = recordDefinition.getGlobalFITMessage().getNumber();
        if (globalNumber != 297) {
            throw new IllegalArgumentException("FitRespirationRate expects global messages of 297, got " + globalNumber);
        }
    }

    public Float getRespirationRate() {
        return (Float) getFieldByNumber(0);
    }

    public Long getTimestamp() {
        return (Long) getFieldByNumber(253);
    }
}
