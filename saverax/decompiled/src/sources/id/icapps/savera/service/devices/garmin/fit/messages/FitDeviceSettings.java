package id.icapps.savera.service.devices.garmin.fit.messages;

import id.icapps.savera.service.devices.garmin.fit.RecordData;
import id.icapps.savera.service.devices.garmin.fit.RecordDefinition;
import id.icapps.savera.service.devices.garmin.fit.RecordHeader;

/* loaded from: classes10.dex */
public class FitDeviceSettings extends RecordData {
    public FitDeviceSettings(RecordDefinition recordDefinition, RecordHeader recordHeader) {
        super(recordDefinition, recordHeader);
        int globalNumber = recordDefinition.getGlobalFITMessage().getNumber();
        if (globalNumber != 2) {
            throw new IllegalArgumentException("FitDeviceSettings expects global messages of 2, got " + globalNumber);
        }
    }

    public Integer getActiveTimeZone() {
        return (Integer) getFieldByNumber(0);
    }

    public Long getUtcOffset() {
        return (Long) getFieldByNumber(1);
    }

    public Long getTimeOffset() {
        return (Long) getFieldByNumber(2);
    }

    public Integer getTimeMode() {
        return (Integer) getFieldByNumber(4);
    }

    public Integer getTimeZoneOffset() {
        return (Integer) getFieldByNumber(5);
    }

    public Integer getBacklightMode() {
        return (Integer) getFieldByNumber(12);
    }

    public Integer getActivityTrackerEnabled() {
        return (Integer) getFieldByNumber(36);
    }

    public Integer getMoveAlertEnabled() {
        return (Integer) getFieldByNumber(46);
    }

    public Integer getDateMode() {
        return (Integer) getFieldByNumber(47);
    }

    public Integer getDisplayOrientation() {
        return (Integer) getFieldByNumber(55);
    }

    public Integer getMountingSide() {
        return (Integer) getFieldByNumber(56);
    }

    public Integer getDefaultPage() {
        return (Integer) getFieldByNumber(57);
    }

    public Integer getAutosyncMinSteps() {
        return (Integer) getFieldByNumber(58);
    }

    public Integer getAutosyncMinTime() {
        return (Integer) getFieldByNumber(59);
    }

    public Integer getBleAutoUploadEnabled() {
        return (Integer) getFieldByNumber(86);
    }

    public Long getAutoActivityDetect() {
        return (Long) getFieldByNumber(90);
    }
}
