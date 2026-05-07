package id.icapps.savera.service.devices.garmin.fit.messages;

import id.icapps.savera.service.devices.garmin.fit.RecordData;
import id.icapps.savera.service.devices.garmin.fit.RecordDefinition;
import id.icapps.savera.service.devices.garmin.fit.RecordHeader;

/* loaded from: classes10.dex */
public class FitLap extends RecordData {
    public FitLap(RecordDefinition recordDefinition, RecordHeader recordHeader) {
        super(recordDefinition, recordHeader);
        int globalNumber = recordDefinition.getGlobalFITMessage().getNumber();
        if (globalNumber != 19) {
            throw new IllegalArgumentException("FitLap expects global messages of 19, got " + globalNumber);
        }
    }

    public Double getStartLat() {
        return (Double) getFieldByNumber(3);
    }

    public Double getStartLong() {
        return (Double) getFieldByNumber(4);
    }

    public Double getEndLat() {
        return (Double) getFieldByNumber(5);
    }

    public Double getEndLong() {
        return (Double) getFieldByNumber(6);
    }

    public Double getTotalElapsedTime() {
        return (Double) getFieldByNumber(7);
    }

    public Double getTotalTimerTime() {
        return (Double) getFieldByNumber(8);
    }

    public Double getTotalDistance() {
        return (Double) getFieldByNumber(9);
    }

    public Integer getTotalAscent() {
        return (Integer) getFieldByNumber(21);
    }

    public Integer getTotalDescent() {
        return (Integer) getFieldByNumber(22);
    }

    public Long getTimestamp() {
        return (Long) getFieldByNumber(253);
    }
}
