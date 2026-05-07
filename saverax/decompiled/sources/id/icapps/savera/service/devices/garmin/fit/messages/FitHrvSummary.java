package id.icapps.savera.service.devices.garmin.fit.messages;

import id.icapps.savera.service.devices.garmin.fit.RecordData;
import id.icapps.savera.service.devices.garmin.fit.RecordDefinition;
import id.icapps.savera.service.devices.garmin.fit.RecordHeader;
import id.icapps.savera.service.devices.garmin.fit.fieldDefinitions.FieldDefinitionHrvStatus;

/* loaded from: classes10.dex */
public class FitHrvSummary extends RecordData {
    public FitHrvSummary(RecordDefinition recordDefinition, RecordHeader recordHeader) {
        super(recordDefinition, recordHeader);
        int globalNumber = recordDefinition.getGlobalFITMessage().getNumber();
        if (globalNumber != 370) {
            throw new IllegalArgumentException("FitHrvSummary expects global messages of 370, got " + globalNumber);
        }
    }

    public Float getWeeklyAverage() {
        return (Float) getFieldByNumber(0);
    }

    public Float getLastNightAverage() {
        return (Float) getFieldByNumber(1);
    }

    public Float getLastNight5MinHigh() {
        return (Float) getFieldByNumber(2);
    }

    public Float getBaselineLowUpper() {
        return (Float) getFieldByNumber(3);
    }

    public Float getBaselineBalancedLower() {
        return (Float) getFieldByNumber(4);
    }

    public Float getBaselineBalancedUpper() {
        return (Float) getFieldByNumber(5);
    }

    public FieldDefinitionHrvStatus.HrvStatus getStatus() {
        return (FieldDefinitionHrvStatus.HrvStatus) getFieldByNumber(6);
    }

    public Long getTimestamp() {
        return (Long) getFieldByNumber(253);
    }
}
