package id.icapps.savera.service.devices.garmin.fit.messages;

import ch.qos.logback.core.net.SyslogConstants;
import id.icapps.savera.model.ActivityPoint;
import id.icapps.savera.model.GPSCoordinate;
import id.icapps.savera.service.devices.garmin.fit.RecordData;
import id.icapps.savera.service.devices.garmin.fit.RecordDefinition;
import id.icapps.savera.service.devices.garmin.fit.RecordHeader;
import java.util.Date;

/* loaded from: classes10.dex */
public class FitRecord extends RecordData {
    public FitRecord(RecordDefinition recordDefinition, RecordHeader recordHeader) {
        super(recordDefinition, recordHeader);
        int globalNumber = recordDefinition.getGlobalFITMessage().getNumber();
        if (globalNumber != 20) {
            throw new IllegalArgumentException("FitRecord expects global messages of 20, got " + globalNumber);
        }
    }

    public Double getLatitude() {
        return (Double) getFieldByNumber(0);
    }

    public Double getLongitude() {
        return (Double) getFieldByNumber(1);
    }

    public Float getAltitude() {
        return (Float) getFieldByNumber(2);
    }

    public Integer getHeartRate() {
        return (Integer) getFieldByNumber(3);
    }

    public Integer getCadence() {
        return (Integer) getFieldByNumber(4);
    }

    public Double getDistance() {
        return (Double) getFieldByNumber(5);
    }

    public Float getSpeed() {
        return (Float) getFieldByNumber(6);
    }

    public Integer getPower() {
        return (Integer) getFieldByNumber(7);
    }

    public Long getAccumulatedPower() {
        return (Long) getFieldByNumber(29);
    }

    public Float getOscillation() {
        return (Float) getFieldByNumber(39);
    }

    public Integer getActivity() {
        return (Integer) getFieldByNumber(42);
    }

    public Float getFractionalCadence() {
        return (Float) getFieldByNumber(53);
    }

    public Double getEnhancedSpeed() {
        return (Double) getFieldByNumber(73);
    }

    public Double getEnhancedAltitude() {
        return (Double) getFieldByNumber(78);
    }

    public Float getVerticalRatio() {
        return (Float) getFieldByNumber(83);
    }

    public Float getStepLength() {
        return (Float) getFieldByNumber(85);
    }

    public Integer getWristHeartRate() {
        return (Integer) getFieldByNumber(SyslogConstants.LOG_LOCAL1);
    }

    public Integer getBodyBattery() {
        return (Integer) getFieldByNumber(143);
    }

    public Long getTimestamp() {
        return (Long) getFieldByNumber(253);
    }

    public ActivityPoint toActivityPoint() {
        ActivityPoint activityPoint = new ActivityPoint();
        activityPoint.setTime(new Date(getComputedTimestamp().longValue() * 1000));
        if (getLatitude() != null && getLongitude() != null) {
            activityPoint.setLocation(new GPSCoordinate(getLongitude().doubleValue(), getLatitude().doubleValue(), getEnhancedAltitude() != null ? getEnhancedAltitude().doubleValue() : -20000.0d));
        }
        if (getHeartRate() != null) {
            activityPoint.setHeartRate(getHeartRate().intValue());
        }
        if (getEnhancedSpeed() != null) {
            activityPoint.setSpeed(getEnhancedSpeed().floatValue());
        }
        if (getCadence() != null) {
            activityPoint.setCadence(getCadence().intValue());
        }
        return activityPoint;
    }
}
