package id.icapps.savera.service.devices.garmin.fit.messages;

import id.icapps.savera.service.devices.garmin.fit.RecordData;
import id.icapps.savera.service.devices.garmin.fit.RecordDefinition;
import id.icapps.savera.service.devices.garmin.fit.RecordHeader;

/* loaded from: classes10.dex */
public class FitConnectivity extends RecordData {
    public FitConnectivity(RecordDefinition recordDefinition, RecordHeader recordHeader) {
        super(recordDefinition, recordHeader);
        int globalNumber = recordDefinition.getGlobalFITMessage().getNumber();
        if (globalNumber != 127) {
            throw new IllegalArgumentException("FitConnectivity expects global messages of 127, got " + globalNumber);
        }
    }

    public Integer getBluetoothEnabled() {
        return (Integer) getFieldByNumber(0);
    }

    public String getName() {
        return (String) getFieldByNumber(3);
    }

    public Integer getLiveTrackingEnabled() {
        return (Integer) getFieldByNumber(4);
    }

    public Integer getWeatherConditionsEnabled() {
        return (Integer) getFieldByNumber(5);
    }

    public Integer getWeatherAlertsEnabled() {
        return (Integer) getFieldByNumber(6);
    }

    public Integer getAutoActivityUploadEnabled() {
        return (Integer) getFieldByNumber(7);
    }

    public Integer getCourseDownloadEnabled() {
        return (Integer) getFieldByNumber(8);
    }

    public Integer getWorkoutDownloadEnabled() {
        return (Integer) getFieldByNumber(9);
    }

    public Integer getGpsEphemerisDownloadEnabled() {
        return (Integer) getFieldByNumber(10);
    }
}
