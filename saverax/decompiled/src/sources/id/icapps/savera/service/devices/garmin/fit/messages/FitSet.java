package id.icapps.savera.service.devices.garmin.fit.messages;

import id.icapps.savera.devices.lefun.commands.NotificationCommand;
import id.icapps.savera.service.devices.garmin.fit.RecordData;
import id.icapps.savera.service.devices.garmin.fit.RecordDefinition;
import id.icapps.savera.service.devices.garmin.fit.RecordHeader;

/* loaded from: classes10.dex */
public class FitSet extends RecordData {
    public FitSet(RecordDefinition recordDefinition, RecordHeader recordHeader) {
        super(recordDefinition, recordHeader);
        int globalNumber = recordDefinition.getGlobalFITMessage().getNumber();
        if (globalNumber != 225) {
            throw new IllegalArgumentException("FitSet expects global messages of 225, got " + globalNumber);
        }
    }

    public Double getDuration() {
        return (Double) getFieldByNumber(0);
    }

    public Integer getRepetitions() {
        return (Integer) getFieldByNumber(3);
    }

    public Float getWeight() {
        return (Float) getFieldByNumber(4);
    }

    public Integer getSetType() {
        return (Integer) getFieldByNumber(5);
    }

    public Long getStartTime() {
        return (Long) getFieldByNumber(6);
    }

    public Integer getCategory() {
        return (Integer) getFieldByNumber(7);
    }

    public Integer getMessageIndex() {
        return (Integer) getFieldByNumber(10);
    }

    public Long getTimestamp() {
        return (Long) getFieldByNumber(NotificationCommand.MAX_MESSAGE_LENGTH);
    }
}
