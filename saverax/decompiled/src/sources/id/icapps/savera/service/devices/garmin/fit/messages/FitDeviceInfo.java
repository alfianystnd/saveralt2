package id.icapps.savera.service.devices.garmin.fit.messages;

import id.icapps.savera.service.devices.garmin.fit.RecordData;
import id.icapps.savera.service.devices.garmin.fit.RecordDefinition;
import id.icapps.savera.service.devices.garmin.fit.RecordHeader;

/* loaded from: classes10.dex */
public class FitDeviceInfo extends RecordData {
    public FitDeviceInfo(RecordDefinition recordDefinition, RecordHeader recordHeader) {
        super(recordDefinition, recordHeader);
        int globalNumber = recordDefinition.getGlobalFITMessage().getNumber();
        if (globalNumber != 23) {
            throw new IllegalArgumentException("FitDeviceInfo expects global messages of 23, got " + globalNumber);
        }
    }

    public Integer getManufacturer() {
        return (Integer) getFieldByNumber(2);
    }

    public Long getSerialNumber() {
        return (Long) getFieldByNumber(3);
    }

    public Integer getProduct() {
        return (Integer) getFieldByNumber(4);
    }

    public Integer getSoftwareVersion() {
        return (Integer) getFieldByNumber(5);
    }

    public Long getTimestamp() {
        return (Long) getFieldByNumber(253);
    }
}
