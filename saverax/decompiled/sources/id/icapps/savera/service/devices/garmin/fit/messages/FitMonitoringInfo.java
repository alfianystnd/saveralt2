package id.icapps.savera.service.devices.garmin.fit.messages;

import id.icapps.savera.service.devices.garmin.fit.RecordData;
import id.icapps.savera.service.devices.garmin.fit.RecordDefinition;
import id.icapps.savera.service.devices.garmin.fit.RecordHeader;

/* loaded from: classes10.dex */
public class FitMonitoringInfo extends RecordData {
    public FitMonitoringInfo(RecordDefinition recordDefinition, RecordHeader recordHeader) {
        super(recordDefinition, recordHeader);
        int globalNumber = recordDefinition.getGlobalFITMessage().getNumber();
        if (globalNumber != 103) {
            throw new IllegalArgumentException("FitMonitoringInfo expects global messages of 103, got " + globalNumber);
        }
    }

    public Long getLocalTimestamp() {
        return (Long) getFieldByNumber(0);
    }

    public Number[] getActivityType() {
        Object[] objectsArray = (Object[]) getFieldByNumber(1);
        Number[] ret = new Number[objectsArray.length];
        for (int i = 0; i < objectsArray.length; i++) {
            ret[i] = (Number) objectsArray[i];
        }
        return ret;
    }

    public Number[] getStepsToDistance() {
        Object[] objectsArray = (Object[]) getFieldByNumber(3);
        Number[] ret = new Number[objectsArray.length];
        for (int i = 0; i < objectsArray.length; i++) {
            ret[i] = (Number) objectsArray[i];
        }
        return ret;
    }

    public Number[] getStepsToCalories() {
        Object[] objectsArray = (Object[]) getFieldByNumber(4);
        Number[] ret = new Number[objectsArray.length];
        for (int i = 0; i < objectsArray.length; i++) {
            ret[i] = (Number) objectsArray[i];
        }
        return ret;
    }

    public Integer getRestingMetabolicRate() {
        return (Integer) getFieldByNumber(5);
    }

    public Long getTimestamp() {
        return (Long) getFieldByNumber(253);
    }
}
