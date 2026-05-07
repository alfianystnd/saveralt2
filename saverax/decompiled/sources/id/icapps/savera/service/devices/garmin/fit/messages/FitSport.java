package id.icapps.savera.service.devices.garmin.fit.messages;

import id.icapps.savera.service.devices.garmin.fit.RecordData;
import id.icapps.savera.service.devices.garmin.fit.RecordDefinition;
import id.icapps.savera.service.devices.garmin.fit.RecordHeader;

/* loaded from: classes10.dex */
public class FitSport extends RecordData {
    public FitSport(RecordDefinition recordDefinition, RecordHeader recordHeader) {
        super(recordDefinition, recordHeader);
        int globalNumber = recordDefinition.getGlobalFITMessage().getNumber();
        if (globalNumber != 12) {
            throw new IllegalArgumentException("FitSport expects global messages of 12, got " + globalNumber);
        }
    }

    public Integer getSport() {
        return (Integer) getFieldByNumber(0);
    }

    public Integer getSubSport() {
        return (Integer) getFieldByNumber(1);
    }

    public String getName() {
        return (String) getFieldByNumber(3);
    }
}
