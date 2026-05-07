package id.icapps.savera.service.devices.garmin.fit.messages;

import id.icapps.savera.service.devices.garmin.fit.RecordData;
import id.icapps.savera.service.devices.garmin.fit.RecordDefinition;
import id.icapps.savera.service.devices.garmin.fit.RecordHeader;
import id.icapps.savera.service.devices.garmin.fit.fieldDefinitions.FieldDefinitionLanguage;
import id.icapps.savera.service.devices.garmin.fit.fieldDefinitions.FieldDefinitionMeasurementSystem;

/* loaded from: classes10.dex */
public class FitUserProfile extends RecordData {
    public FitUserProfile(RecordDefinition recordDefinition, RecordHeader recordHeader) {
        super(recordDefinition, recordHeader);
        int globalNumber = recordDefinition.getGlobalFITMessage().getNumber();
        if (globalNumber != 3) {
            throw new IllegalArgumentException("FitUserProfile expects global messages of 3, got " + globalNumber);
        }
    }

    public String getFriendlyName() {
        return (String) getFieldByNumber(0);
    }

    public Integer getGender() {
        return (Integer) getFieldByNumber(1);
    }

    public Integer getAge() {
        return (Integer) getFieldByNumber(2);
    }

    public Integer getHeight() {
        return (Integer) getFieldByNumber(3);
    }

    public Float getWeight() {
        return (Float) getFieldByNumber(4);
    }

    public FieldDefinitionLanguage.Language getLanguage() {
        return (FieldDefinitionLanguage.Language) getFieldByNumber(5);
    }

    public FieldDefinitionMeasurementSystem.Type getElevSetting() {
        return (FieldDefinitionMeasurementSystem.Type) getFieldByNumber(6);
    }

    public FieldDefinitionMeasurementSystem.Type getWeightSetting() {
        return (FieldDefinitionMeasurementSystem.Type) getFieldByNumber(7);
    }

    public Integer getRestingHeartRate() {
        return (Integer) getFieldByNumber(8);
    }

    public Integer getDefaultMaxBikingHeartRate() {
        return (Integer) getFieldByNumber(10);
    }

    public Integer getDefaultMaxHeartRate() {
        return (Integer) getFieldByNumber(11);
    }

    public Integer getHrSetting() {
        return (Integer) getFieldByNumber(12);
    }

    public FieldDefinitionMeasurementSystem.Type getSpeedSetting() {
        return (FieldDefinitionMeasurementSystem.Type) getFieldByNumber(13);
    }

    public FieldDefinitionMeasurementSystem.Type getDistSetting() {
        return (FieldDefinitionMeasurementSystem.Type) getFieldByNumber(14);
    }

    public Integer getPowerSetting() {
        return (Integer) getFieldByNumber(16);
    }

    public Integer getActivityClass() {
        return (Integer) getFieldByNumber(17);
    }

    public Integer getPositionSetting() {
        return (Integer) getFieldByNumber(18);
    }

    public FieldDefinitionMeasurementSystem.Type getTemperatureSetting() {
        return (FieldDefinitionMeasurementSystem.Type) getFieldByNumber(21);
    }

    public Long getWakeTime() {
        return (Long) getFieldByNumber(28);
    }

    public Long getSleepTime() {
        return (Long) getFieldByNumber(29);
    }

    public FieldDefinitionMeasurementSystem.Type getHeightSetting() {
        return (FieldDefinitionMeasurementSystem.Type) getFieldByNumber(30);
    }

    public Integer getUserRunningStepLength() {
        return (Integer) getFieldByNumber(31);
    }

    public Integer getUserWalkingStepLength() {
        return (Integer) getFieldByNumber(32);
    }
}
