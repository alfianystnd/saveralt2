package id.icapps.savera.service.devices.qhybrid.requests.fossil.alarm;

import id.icapps.savera.service.devices.qhybrid.adapter.fossil.FossilWatchAdapter;
import id.icapps.savera.service.devices.qhybrid.file.FileHandle;
import id.icapps.savera.service.devices.qhybrid.requests.fossil.file.FilePutRequest;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/* loaded from: classes16.dex */
public class AlarmsSetRequest extends FilePutRequest {
    public AlarmsSetRequest(Alarm[] alarms, FossilWatchAdapter adapter) {
        super(FileHandle.ALARMS, createFileFromAlarms(alarms, adapter.getSupportedFileVersion(FileHandle.ALARMS)), adapter);
    }

    public static byte[] createFileFromAlarms(Alarm[] alarms, short fileFormat) {
        ByteBuffer buffer;
        boolean newFormat = fileFormat == 3;
        if (!newFormat) {
            buffer = ByteBuffer.allocate(alarms.length * 3);
            for (Alarm alarm : alarms) {
                buffer.put(alarm.getData());
            }
        } else {
            int sizeWhole = alarms.length * 17;
            for (Alarm alarm2 : alarms) {
                String label = alarm2.getTitle();
                if (label == null || label.isEmpty()) {
                    label = "---";
                }
                String label2 = label.substring(0, Math.min(label.length(), 15));
                alarm2.setTitle(label2);
                String message = alarm2.getMessage();
                if (message == null || message.isEmpty()) {
                    message = "---";
                }
                String message2 = message.substring(0, Math.min(message.length(), 50));
                alarm2.setMessage(message2);
                sizeWhole += label2.getBytes().length + message2.getBytes().length;
            }
            ByteBuffer buffer2 = ByteBuffer.allocate(sizeWhole);
            buffer2.order(ByteOrder.LITTLE_ENDIAN);
            for (Alarm alarm3 : alarms) {
                String label3 = alarm3.getTitle();
                String message3 = alarm3.getMessage();
                int alarmSize = label3.getBytes().length + 17 + message3.getBytes().length;
                buffer2.put((byte) 0);
                buffer2.putShort((short) (alarmSize - 3));
                buffer2.put((byte) 0);
                buffer2.putShort((short) 3);
                buffer2.put(alarm3.getData());
                buffer2.put((byte) 1);
                buffer2.putShort((short) (label3.getBytes().length + 1));
                buffer2.put(label3.getBytes());
                buffer2.put((byte) 0);
                buffer2.put((byte) 2);
                buffer2.putShort((short) (message3.getBytes().length + 1));
                buffer2.put(message3.getBytes());
                buffer2.put((byte) 0);
            }
            buffer = buffer2;
        }
        return buffer.array();
    }
}
