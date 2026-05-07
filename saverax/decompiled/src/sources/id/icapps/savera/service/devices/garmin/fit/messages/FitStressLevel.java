package id.icapps.savera.service.devices.garmin.fit.messages;

import id.icapps.savera.service.devices.garmin.fit.RecordData;
import id.icapps.savera.service.devices.garmin.fit.RecordDefinition;
import id.icapps.savera.service.devices.garmin.fit.RecordHeader;

/* loaded from: classes10.dex */
public class FitStressLevel extends RecordData {
    public FitStressLevel(RecordDefinition recordDefinition, RecordHeader recordHeader) {
        super(recordDefinition, recordHeader);
        int globalNumber = recordDefinition.getGlobalFITMessage().getNumber();
        if (globalNumber != 227) {
            throw new IllegalArgumentException("FitStressLevel expects global messages of 227, got " + globalNumber);
        }
    }

    public Integer getStressLevelValue() {
        return (Integer) getFieldByNumber(0);
    }

    public Long getStressLevelTime() {
        return (Long) getFieldByNumber(1);
    }

    public Integer getBodyEnergy() {
        return (Integer) getFieldByNumber(3);
    }

    @Override // id.icapps.savera.service.devices.garmin.fit.RecordData
    public Long getComputedTimestamp() {
        Long stressTime = getStressLevelTime();
        if (stressTime != null) {
            return stressTime;
        }
        return super.getComputedTimestamp();
    }
}
