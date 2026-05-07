package id.icapps.savera.service.devices.garmin.fit.messages;

import id.icapps.savera.service.devices.garmin.fit.RecordData;
import id.icapps.savera.service.devices.garmin.fit.RecordDefinition;
import id.icapps.savera.service.devices.garmin.fit.RecordHeader;
import java.util.Calendar;

/* loaded from: classes10.dex */
public class FitAlarmSettings extends RecordData {
    public FitAlarmSettings(RecordDefinition recordDefinition, RecordHeader recordHeader) {
        super(recordDefinition, recordHeader);
        int globalNumber = recordDefinition.getGlobalFITMessage().getNumber();
        if (globalNumber != 222) {
            throw new IllegalArgumentException("FitAlarmSettings expects global messages of 222, got " + globalNumber);
        }
    }

    public Calendar getTime() {
        return (Calendar) getFieldByNumber(0);
    }
}
