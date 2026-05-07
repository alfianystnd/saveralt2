package id.icapps.savera.service.devices.garmin.fit.messages;

import id.icapps.savera.service.devices.garmin.fit.RecordData;
import id.icapps.savera.service.devices.garmin.fit.RecordDefinition;
import id.icapps.savera.service.devices.garmin.fit.RecordHeader;

/* loaded from: classes10.dex */
public class FitPhysiologicalMetrics extends RecordData {
    public FitPhysiologicalMetrics(RecordDefinition recordDefinition, RecordHeader recordHeader) {
        super(recordDefinition, recordHeader);
        int globalNumber = recordDefinition.getGlobalFITMessage().getNumber();
        if (globalNumber != 140) {
            throw new IllegalArgumentException("FitPhysiologicalMetrics expects global messages of 140, got " + globalNumber);
        }
    }

    public Float getAerobicEffect() {
        return (Float) getFieldByNumber(4);
    }

    public Double getMetMax() {
        return (Double) getFieldByNumber(7);
    }

    public Integer getRecoveryTime() {
        return (Integer) getFieldByNumber(9);
    }

    public Integer getLactateThresholdHeartRate() {
        return (Integer) getFieldByNumber(14);
    }

    public Float getAnaerobicEffect() {
        return (Float) getFieldByNumber(20);
    }

    public Long getTimestamp() {
        return (Long) getFieldByNumber(253);
    }
}
