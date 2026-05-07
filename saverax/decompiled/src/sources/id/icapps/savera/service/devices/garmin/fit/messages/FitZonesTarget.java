package id.icapps.savera.service.devices.garmin.fit.messages;

import id.icapps.savera.service.devices.garmin.fit.RecordData;
import id.icapps.savera.service.devices.garmin.fit.RecordDefinition;
import id.icapps.savera.service.devices.garmin.fit.RecordHeader;

/* loaded from: classes10.dex */
public class FitZonesTarget extends RecordData {
    public FitZonesTarget(RecordDefinition recordDefinition, RecordHeader recordHeader) {
        super(recordDefinition, recordHeader);
        int globalNumber = recordDefinition.getGlobalFITMessage().getNumber();
        if (globalNumber != 7) {
            throw new IllegalArgumentException("FitZonesTarget expects global messages of 7, got " + globalNumber);
        }
    }

    public Integer getFunctionalThresholdPower() {
        return (Integer) getFieldByNumber(3);
    }

    public Integer getMaxHeartRate() {
        return (Integer) getFieldByNumber(1);
    }

    public Integer getThresholdHeartRate() {
        return (Integer) getFieldByNumber(2);
    }

    public Integer getHrCalcType() {
        return (Integer) getFieldByNumber(5);
    }

    public Integer getPwrCalcType() {
        return (Integer) getFieldByNumber(7);
    }
}
