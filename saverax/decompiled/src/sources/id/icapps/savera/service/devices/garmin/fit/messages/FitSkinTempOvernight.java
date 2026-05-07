package id.icapps.savera.service.devices.garmin.fit.messages;

import id.icapps.savera.service.devices.garmin.fit.RecordData;
import id.icapps.savera.service.devices.garmin.fit.RecordDefinition;
import id.icapps.savera.service.devices.garmin.fit.RecordHeader;

/* loaded from: classes10.dex */
public class FitSkinTempOvernight extends RecordData {
    public FitSkinTempOvernight(RecordDefinition recordDefinition, RecordHeader recordHeader) {
        super(recordDefinition, recordHeader);
        int globalNumber = recordDefinition.getGlobalFITMessage().getNumber();
        if (globalNumber != 398) {
            throw new IllegalArgumentException("FitSkinTempOvernight expects global messages of 398, got " + globalNumber);
        }
    }

    public Long getLocalTimestamp() {
        return (Long) getFieldByNumber(0);
    }

    public Float getAverageDeviation() {
        return (Float) getFieldByNumber(1);
    }

    public Float getAverage7DayDeviation() {
        return (Float) getFieldByNumber(2);
    }

    public Integer getUnk3() {
        return (Integer) getFieldByNumber(3);
    }

    public Long getTimestamp() {
        return (Long) getFieldByNumber(253);
    }
}
