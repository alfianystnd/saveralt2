package id.icapps.savera.service.devices.garmin.fit.messages;

import id.icapps.savera.service.devices.garmin.fit.RecordData;
import id.icapps.savera.service.devices.garmin.fit.RecordDefinition;
import id.icapps.savera.service.devices.garmin.fit.RecordHeader;

/* loaded from: classes10.dex */
public class FitMonitoringHrData extends RecordData {
    public FitMonitoringHrData(RecordDefinition recordDefinition, RecordHeader recordHeader) {
        super(recordDefinition, recordHeader);
        int globalNumber = recordDefinition.getGlobalFITMessage().getNumber();
        if (globalNumber != 211) {
            throw new IllegalArgumentException("FitMonitoringHrData expects global messages of 211, got " + globalNumber);
        }
    }

    public Integer getRestingHeartRate() {
        return (Integer) getFieldByNumber(0);
    }

    public Integer getCurrentDayRestingHeartRate() {
        return (Integer) getFieldByNumber(1);
    }

    public Long getTimestamp() {
        return (Long) getFieldByNumber(253);
    }
}
