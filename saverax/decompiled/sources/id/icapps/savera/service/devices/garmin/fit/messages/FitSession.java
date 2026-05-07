package id.icapps.savera.service.devices.garmin.fit.messages;

import id.icapps.savera.devices.huawei.HuaweiConstants;
import id.icapps.savera.devices.pebble.PebbleIconID;
import id.icapps.savera.service.devices.garmin.fit.RecordData;
import id.icapps.savera.service.devices.garmin.fit.RecordDefinition;
import id.icapps.savera.service.devices.garmin.fit.RecordHeader;

/* loaded from: classes10.dex */
public class FitSession extends RecordData {
    public FitSession(RecordDefinition recordDefinition, RecordHeader recordHeader) {
        super(recordDefinition, recordHeader);
        int globalNumber = recordDefinition.getGlobalFITMessage().getNumber();
        if (globalNumber != 18) {
            throw new IllegalArgumentException("FitSession expects global messages of 18, got " + globalNumber);
        }
    }

    public Integer getEvent() {
        return (Integer) getFieldByNumber(0);
    }

    public Integer getEventType() {
        return (Integer) getFieldByNumber(1);
    }

    public Long getStartTime() {
        return (Long) getFieldByNumber(2);
    }

    public Double getStartLatitude() {
        return (Double) getFieldByNumber(3);
    }

    public Double getStartLongitude() {
        return (Double) getFieldByNumber(4);
    }

    public Integer getSport() {
        return (Integer) getFieldByNumber(5);
    }

    public Integer getSubSport() {
        return (Integer) getFieldByNumber(6);
    }

    public Long getTotalElapsedTime() {
        return (Long) getFieldByNumber(7);
    }

    public Long getTotalTimerTime() {
        return (Long) getFieldByNumber(8);
    }

    public Long getTotalDistance() {
        return (Long) getFieldByNumber(9);
    }

    public Long getTotalSteps() {
        return (Long) getFieldByNumber(10);
    }

    public Integer getTotalCalories() {
        return (Integer) getFieldByNumber(11);
    }

    public Integer getAverageHeartRate() {
        return (Integer) getFieldByNumber(16);
    }

    public Integer getMaxHeartRate() {
        return (Integer) getFieldByNumber(17);
    }

    public Integer getAverageCadence() {
        return (Integer) getFieldByNumber(18);
    }

    public Integer getMaxCadence() {
        return (Integer) getFieldByNumber(19);
    }

    public Integer getTotalAscent() {
        return (Integer) getFieldByNumber(22);
    }

    public Integer getTotalDescent() {
        return (Integer) getFieldByNumber(23);
    }

    public Integer getFirstLapIndex() {
        return (Integer) getFieldByNumber(25);
    }

    public Integer getNumLaps() {
        return (Integer) getFieldByNumber(26);
    }

    public Double getNecLatitude() {
        return (Double) getFieldByNumber(29);
    }

    public Double getNecLongitude() {
        return (Double) getFieldByNumber(30);
    }

    public Double getSwcLatitude() {
        return (Double) getFieldByNumber(31);
    }

    public Double getSwcLongitude() {
        return (Double) getFieldByNumber(32);
    }

    public Double getEndLatitude() {
        return (Double) getFieldByNumber(38);
    }

    public Double getEndLongitude() {
        return (Double) getFieldByNumber(39);
    }

    public String getSportProfileName() {
        return (String) getFieldByNumber(PebbleIconID.NOTIFICATION_FACETIME);
    }

    public Double getEnhancedAvgSpeed() {
        return (Double) getFieldByNumber(124);
    }

    public Double getEnhancedMaxSpeed() {
        return (Double) getFieldByNumber(HuaweiConstants.CryptoTags.initVector);
    }

    public Float getEnhancedAvgRespirationRate() {
        return (Float) getFieldByNumber(169);
    }

    public Float getEnhancedMaxRespirationRate() {
        return (Float) getFieldByNumber(170);
    }

    public Integer getEstimatedSweatLoss() {
        return (Integer) getFieldByNumber(178);
    }

    public Float getEnhancedMinRespirationRate() {
        return (Float) getFieldByNumber(180);
    }

    public Integer getAvgSpo2() {
        return (Integer) getFieldByNumber(194);
    }

    public Integer getAvgStress() {
        return (Integer) getFieldByNumber(195);
    }

    public Integer getHrvSdrr() {
        return (Integer) getFieldByNumber(197);
    }

    public Integer getHrvRmssd() {
        return (Integer) getFieldByNumber(198);
    }

    public Long getTimestamp() {
        return (Long) getFieldByNumber(253);
    }
}
