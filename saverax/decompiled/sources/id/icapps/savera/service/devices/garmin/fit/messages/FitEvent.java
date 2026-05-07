package id.icapps.savera.service.devices.garmin.fit.messages;

import id.icapps.savera.service.devices.garmin.fit.RecordData;
import id.icapps.savera.service.devices.garmin.fit.RecordDefinition;
import id.icapps.savera.service.devices.garmin.fit.RecordHeader;

/* loaded from: classes10.dex */
public class FitEvent extends RecordData {
    public FitEvent(RecordDefinition recordDefinition, RecordHeader recordHeader) {
        super(recordDefinition, recordHeader);
        int globalNumber = recordDefinition.getGlobalFITMessage().getNumber();
        if (globalNumber != 21) {
            throw new IllegalArgumentException("FitEvent expects global messages of 21, got " + globalNumber);
        }
    }

    public Integer getEvent() {
        return (Integer) getFieldByNumber(0);
    }

    public Integer getEventType() {
        return (Integer) getFieldByNumber(1);
    }

    public Long getData() {
        return (Long) getFieldByNumber(3);
    }

    public Integer getEventGroup() {
        return (Integer) getFieldByNumber(4);
    }

    public Long getTimestamp() {
        return (Long) getFieldByNumber(253);
    }
}
