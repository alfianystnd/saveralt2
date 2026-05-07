package id.icapps.savera.service.devices.garmin.fit.messages;

import id.icapps.savera.service.devices.garmin.fit.RecordData;
import id.icapps.savera.service.devices.garmin.fit.RecordDefinition;
import id.icapps.savera.service.devices.garmin.fit.RecordHeader;

/* loaded from: classes10.dex */
public class FitSpo2 extends RecordData {
    public FitSpo2(RecordDefinition recordDefinition, RecordHeader recordHeader) {
        super(recordDefinition, recordHeader);
        int globalNumber = recordDefinition.getGlobalFITMessage().getNumber();
        if (globalNumber != 269) {
            throw new IllegalArgumentException("FitSpo2 expects global messages of 269, got " + globalNumber);
        }
    }

    public Integer getReadingSpo2() {
        return (Integer) getFieldByNumber(0);
    }

    public Integer getReadingConfidence() {
        return (Integer) getFieldByNumber(1);
    }

    public Integer getMode() {
        return (Integer) getFieldByNumber(2);
    }

    public Long getTimestamp() {
        return (Long) getFieldByNumber(253);
    }
}
