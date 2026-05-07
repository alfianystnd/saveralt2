package id.icapps.savera.service.devices.garmin.fit.messages;

import id.icapps.savera.service.devices.garmin.fit.RecordData;
import id.icapps.savera.service.devices.garmin.fit.RecordDefinition;
import id.icapps.savera.service.devices.garmin.fit.RecordHeader;

/* loaded from: classes10.dex */
public class FitSleepDataInfo extends RecordData {
    public FitSleepDataInfo(RecordDefinition recordDefinition, RecordHeader recordHeader) {
        super(recordDefinition, recordHeader);
        int globalNumber = recordDefinition.getGlobalFITMessage().getNumber();
        if (globalNumber != 273) {
            throw new IllegalArgumentException("FitSleepDataInfo expects global messages of 273, got " + globalNumber);
        }
    }

    public Integer getUnk0() {
        return (Integer) getFieldByNumber(0);
    }

    public Integer getSampleLength() {
        return (Integer) getFieldByNumber(1);
    }

    public Long getLocalTimestamp() {
        return (Long) getFieldByNumber(2);
    }

    public Integer getUnk3() {
        return (Integer) getFieldByNumber(3);
    }

    public String getVersion() {
        return (String) getFieldByNumber(4);
    }

    public Long getTimestamp() {
        return (Long) getFieldByNumber(253);
    }
}
