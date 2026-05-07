package id.icapps.savera.service.devices.garmin.fit.messages;

import id.icapps.savera.service.devices.garmin.fit.RecordData;
import id.icapps.savera.service.devices.garmin.fit.RecordDefinition;
import id.icapps.savera.service.devices.garmin.fit.RecordHeader;

/* loaded from: classes10.dex */
public class FitTimeInZone extends RecordData {
    public FitTimeInZone(RecordDefinition recordDefinition, RecordHeader recordHeader) {
        super(recordDefinition, recordHeader);
        int globalNumber = recordDefinition.getGlobalFITMessage().getNumber();
        if (globalNumber != 216) {
            throw new IllegalArgumentException("FitTimeInZone expects global messages of 216, got " + globalNumber);
        }
    }

    public Integer getReferenceMessage() {
        return (Integer) getFieldByNumber(0);
    }

    public Integer getReferenceIndex() {
        return (Integer) getFieldByNumber(1);
    }

    public Double[] getTimeInZone() {
        Object[] objectsArray = (Object[]) getFieldByNumber(2);
        Double[] ret = new Double[objectsArray.length];
        for (int i = 0; i < objectsArray.length; i++) {
            ret[i] = (Double) objectsArray[i];
        }
        return ret;
    }

    public Integer[] getHrZoneHighBoundary() {
        Object[] objectsArray = (Object[]) getFieldByNumber(6);
        Integer[] ret = new Integer[objectsArray.length];
        for (int i = 0; i < objectsArray.length; i++) {
            ret[i] = (Integer) objectsArray[i];
        }
        return ret;
    }

    public Integer getHrCalcType() {
        return (Integer) getFieldByNumber(10);
    }

    public Integer getMaxHeartRate() {
        return (Integer) getFieldByNumber(11);
    }

    public Integer getRestingHeartRate() {
        return (Integer) getFieldByNumber(12);
    }

    public Integer getThresholdHeartRate() {
        return (Integer) getFieldByNumber(13);
    }

    public Long getTimestamp() {
        return (Long) getFieldByNumber(253);
    }
}
