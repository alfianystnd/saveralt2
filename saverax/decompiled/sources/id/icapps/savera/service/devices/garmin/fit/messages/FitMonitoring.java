package id.icapps.savera.service.devices.garmin.fit.messages;

import id.icapps.savera.service.devices.garmin.GarminTimeUtils;
import id.icapps.savera.service.devices.garmin.fit.RecordData;
import id.icapps.savera.service.devices.garmin.fit.RecordDefinition;
import id.icapps.savera.service.devices.garmin.fit.RecordHeader;
import p010j$.util.Optional;

/* loaded from: classes10.dex */
public class FitMonitoring extends RecordData {
    public FitMonitoring(RecordDefinition recordDefinition, RecordHeader recordHeader) {
        super(recordDefinition, recordHeader);
        int globalNumber = recordDefinition.getGlobalFITMessage().getNumber();
        if (globalNumber != 55) {
            throw new IllegalArgumentException("FitMonitoring expects global messages of 55, got " + globalNumber);
        }
    }

    public Long getDistance() {
        return (Long) getFieldByNumber(2);
    }

    public Long getCycles() {
        return (Long) getFieldByNumber(3);
    }

    public Long getActiveTime() {
        return (Long) getFieldByNumber(4);
    }

    public Integer getActivityType() {
        return (Integer) getFieldByNumber(5);
    }

    public Integer getActiveCalories() {
        return (Integer) getFieldByNumber(19);
    }

    public Integer getDurationMin() {
        return (Integer) getFieldByNumber(29);
    }

    public Integer getCurrentActivityTypeIntensity() {
        return (Integer) getFieldByNumber(24);
    }

    public Integer getTimestamp16() {
        return (Integer) getFieldByNumber(26);
    }

    public Integer getHeartRate() {
        return (Integer) getFieldByNumber(27);
    }

    public Long getTimestamp() {
        return (Long) getFieldByNumber(253);
    }

    public Long computeTimestamp(Long lastMonitoringTimestamp) {
        Integer timestamp16 = getTimestamp16();
        if (timestamp16 != null && lastMonitoringTimestamp != null) {
            int referenceGarminTs = GarminTimeUtils.unixTimeToGarminTimestamp(lastMonitoringTimestamp.intValue());
            return Long.valueOf(lastMonitoringTimestamp.intValue() + ((timestamp16.intValue() - (referenceGarminTs & 65535)) & 65535));
        }
        return getComputedTimestamp();
    }

    public Optional<Integer> getComputedActivityType() {
        Integer activityType = getActivityType();
        if (activityType != null) {
            return Optional.m816of(activityType);
        }
        Integer currentActivityTypeIntensity = getCurrentActivityTypeIntensity();
        if (currentActivityTypeIntensity != null) {
            return Optional.m816of(Integer.valueOf(currentActivityTypeIntensity.intValue() & 31));
        }
        return Optional.empty();
    }

    public Integer getComputedIntensity() {
        Integer currentActivityTypeIntensity = getCurrentActivityTypeIntensity();
        if (currentActivityTypeIntensity != null) {
            return Integer.valueOf((currentActivityTypeIntensity.intValue() >> 5) & 7);
        }
        return null;
    }
}
