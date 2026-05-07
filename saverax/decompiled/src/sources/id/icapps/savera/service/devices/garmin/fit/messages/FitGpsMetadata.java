package id.icapps.savera.service.devices.garmin.fit.messages;

import id.icapps.savera.service.devices.garmin.fit.RecordData;
import id.icapps.savera.service.devices.garmin.fit.RecordDefinition;
import id.icapps.savera.service.devices.garmin.fit.RecordHeader;

/* loaded from: classes10.dex */
public class FitGpsMetadata extends RecordData {
    public FitGpsMetadata(RecordDefinition recordDefinition, RecordHeader recordHeader) {
        super(recordDefinition, recordHeader);
        int globalNumber = recordDefinition.getGlobalFITMessage().getNumber();
        if (globalNumber != 160) {
            throw new IllegalArgumentException("FitGpsMetadata expects global messages of 160, got " + globalNumber);
        }
    }

    public Long getEnhancedAltitude() {
        return (Long) getFieldByNumber(3);
    }

    public Long getEnhancedSpeed() {
        return (Long) getFieldByNumber(4);
    }
}
