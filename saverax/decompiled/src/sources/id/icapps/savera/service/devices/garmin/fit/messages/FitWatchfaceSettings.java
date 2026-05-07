package id.icapps.savera.service.devices.garmin.fit.messages;

import id.icapps.savera.service.devices.garmin.fit.RecordData;
import id.icapps.savera.service.devices.garmin.fit.RecordDefinition;
import id.icapps.savera.service.devices.garmin.fit.RecordHeader;

/* loaded from: classes10.dex */
public class FitWatchfaceSettings extends RecordData {
    public FitWatchfaceSettings(RecordDefinition recordDefinition, RecordHeader recordHeader) {
        super(recordDefinition, recordHeader);
        int globalNumber = recordDefinition.getGlobalFITMessage().getNumber();
        if (globalNumber != 159) {
            throw new IllegalArgumentException("FitWatchfaceSettings expects global messages of 159, got " + globalNumber);
        }
    }

    public Integer getMode() {
        return (Integer) getFieldByNumber(0);
    }

    public Integer getLayout() {
        return (Integer) getFieldByNumber(1);
    }
}
