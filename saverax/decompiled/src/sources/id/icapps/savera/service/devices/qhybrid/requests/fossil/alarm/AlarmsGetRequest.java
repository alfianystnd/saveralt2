package id.icapps.savera.service.devices.qhybrid.requests.fossil.alarm;

import id.icapps.savera.service.devices.qhybrid.adapter.fossil.FossilWatchAdapter;
import id.icapps.savera.service.devices.qhybrid.file.FileHandle;
import id.icapps.savera.service.devices.qhybrid.requests.fossil.file.FileGetRequest;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/* loaded from: classes16.dex */
public class AlarmsGetRequest extends FileGetRequest {
    public AlarmsGetRequest(FossilWatchAdapter adapter) {
        super(FileHandle.ALARMS, adapter);
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.file.FileGetRequest
    public void handleFileData(byte[] fileData) {
        ByteBuffer buffer = ByteBuffer.wrap(fileData);
        buffer.order(ByteOrder.LITTLE_ENDIAN);
        int length = fileData.length / 3;
        Alarm[] alarms = new Alarm[length];
        for (int i = 0; i < length; i++) {
            byte[] alarmBytes = {buffer.get(), buffer.get(), buffer.get()};
            alarms[i] = Alarm.fromBytes(alarmBytes);
        }
        handleAlarms(alarms);
    }

    public void handleAlarms(Alarm[] alarms) {
    }
}
