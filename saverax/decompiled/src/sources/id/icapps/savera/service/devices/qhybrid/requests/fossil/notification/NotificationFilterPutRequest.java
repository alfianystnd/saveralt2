package id.icapps.savera.service.devices.qhybrid.requests.fossil.notification;

import id.icapps.savera.devices.pebble.PebbleColor;
import id.icapps.savera.devices.qhybrid.NotificationConfiguration;
import id.icapps.savera.service.devices.qhybrid.adapter.fossil.FossilWatchAdapter;
import id.icapps.savera.service.devices.qhybrid.file.FileHandle;
import id.icapps.savera.service.devices.qhybrid.requests.fossil.file.FilePutRequest;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.zip.CRC32;

/* loaded from: classes8.dex */
public class NotificationFilterPutRequest extends FilePutRequest {
    public NotificationFilterPutRequest(NotificationConfiguration[] configs, FossilWatchAdapter adapter) {
        super(FileHandle.NOTIFICATION_FILTER, createFile(configs), adapter);
    }

    public NotificationFilterPutRequest(ArrayList<NotificationConfiguration> configs, FossilWatchAdapter adapter) {
        super(FileHandle.NOTIFICATION_FILTER, createFile((NotificationConfiguration[]) configs.toArray(new NotificationConfiguration[0])), adapter);
    }

    private static byte[] createFile(NotificationConfiguration[] configs) {
        ByteBuffer buffer = ByteBuffer.allocate(configs.length * 27);
        buffer.order(ByteOrder.LITTLE_ENDIAN);
        for (NotificationConfiguration config : configs) {
            buffer.putShort((short) 25);
            CRC32 crc = new CRC32();
            crc.update(config.getPackageName().getBytes());
            buffer.put(PacketID.PACKAGE_NAME_CRC.f210id);
            buffer.put((byte) 4);
            buffer.putInt((int) crc.getValue());
            buffer.put(PacketID.GROUP_ID.f210id);
            buffer.put((byte) 1);
            buffer.put((byte) 2);
            buffer.put(PacketID.PRIORITY.f210id);
            buffer.put((byte) 1);
            buffer.put((byte) -1);
            buffer.put(PacketID.MOVEMENT.f210id);
            buffer.put((byte) 8);
            buffer.putShort(config.getHour()).putShort(config.getMin()).putShort(config.getSubEye()).putShort((short) 5000);
            buffer.put(PacketID.VIBRATION.f210id);
            buffer.put((byte) 1);
            buffer.put(config.getVibration().getValue());
        }
        return buffer.array();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes8.dex */
    public enum PacketID {
        PACKAGE_NAME((byte) 1),
        SENDER_NAME((byte) 2),
        PACKAGE_NAME_CRC((byte) 4),
        GROUP_ID(Byte.MIN_VALUE),
        APP_DISPLAY_NAME((byte) -127),
        ICON((byte) -126),
        PRIORITY((byte) -63),
        MOVEMENT(PebbleColor.DukeBlue),
        VIBRATION((byte) -61);


        /* renamed from: id, reason: collision with root package name */
        byte f210id;

        PacketID(byte id2) {
            this.f210id = id2;
        }
    }

    /* loaded from: classes8.dex */
    enum VibrationType {
        SINGLE_SHORT((byte) 5),
        DOUBLE_SHORT((byte) 6),
        TRIPLE_SHORT((byte) 7),
        SINGLE_LONG((byte) 8),
        SILENT((byte) 9);


        /* renamed from: id, reason: collision with root package name */
        byte f211id;

        VibrationType(byte id2) {
            this.f211id = id2;
        }
    }
}
