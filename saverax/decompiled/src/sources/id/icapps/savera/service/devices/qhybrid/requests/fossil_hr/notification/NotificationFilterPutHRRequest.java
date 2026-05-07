package id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.notification;

import androidx.core.app.NotificationCompat;
import id.icapps.savera.devices.pebble.PebbleColor;
import id.icapps.savera.devices.qhybrid.NotificationHRConfiguration;
import id.icapps.savera.service.devices.qhybrid.adapter.fossil.FossilWatchAdapter;
import id.icapps.savera.service.devices.qhybrid.file.FileHandle;
import id.icapps.savera.service.devices.qhybrid.requests.fossil.file.FilePutRequest;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;

/* loaded from: classes16.dex */
public class NotificationFilterPutHRRequest extends FilePutRequest {
    public NotificationFilterPutHRRequest(NotificationHRConfiguration[] configs, FossilWatchAdapter adapter) {
        super(FileHandle.NOTIFICATION_FILTER, createFile(configs), adapter);
    }

    public NotificationFilterPutHRRequest(ArrayList<NotificationHRConfiguration> configs, FossilWatchAdapter adapter) {
        super(FileHandle.NOTIFICATION_FILTER, createFile((NotificationHRConfiguration[]) configs.toArray(new NotificationHRConfiguration[0])), adapter);
    }

    private static byte[] createFile(NotificationHRConfiguration[] configs) {
        int payloadLength;
        int payloadLength2 = 0;
        for (NotificationHRConfiguration config : configs) {
            if (config.getIconName().equals("")) {
                payloadLength2 += 14;
            } else {
                payloadLength2 += config.getIconName().length() + 20;
            }
            if (config.getPackageName().equals(NotificationCompat.CATEGORY_CALL)) {
                payloadLength2 += 44;
            }
        }
        ByteBuffer buffer = ByteBuffer.allocate(payloadLength2);
        buffer.order(ByteOrder.LITTLE_ENDIAN);
        for (NotificationHRConfiguration config2 : configs) {
            if (config2.getIconName().equals("")) {
                payloadLength = 12;
            } else {
                payloadLength = config2.getIconName().length() + 18;
            }
            if (config2.getPackageName().equals(NotificationCompat.CATEGORY_CALL)) {
                payloadLength += 44;
            }
            buffer.putShort((short) payloadLength);
            buffer.put(PacketID.PACKAGE_NAME_CRC.f212id).put((byte) 4).put(config2.getPackageCrc());
            buffer.put(PacketID.GROUP_ID.f212id).put((byte) 1).put((byte) 0);
            buffer.put(PacketID.PRIORITY.f212id).put((byte) 1).put((byte) -1);
            if (config2.getPackageName().equals(NotificationCompat.CATEGORY_CALL)) {
                buffer.put(PacketID.ICON.f212id).put((byte) ("icIncomingCall.icon".length() + 4)).put((byte) 2).put((byte) 0).put((byte) ("icIncomingCall.icon".length() + 1)).put("icIncomingCall.icon".getBytes()).put((byte) 0).put((byte) 64).put((byte) 0).put((byte) ("icMissedCall.icon".length() + 1)).put("icMissedCall.icon".getBytes()).put((byte) 0).put((byte) -67).put((byte) 0).put((byte) ("icIncomingCall.icon".length() + 1)).put("icIncomingCall.icon".getBytes()).put((byte) 0);
            } else if (!config2.getIconName().equals("")) {
                buffer.put(PacketID.ICON.f212id).put((byte) (config2.getIconName().length() + 4)).put((byte) -1).put((byte) 0).put((byte) (config2.getIconName().length() + 1)).put(config2.getIconName().getBytes()).put((byte) 0);
            }
        }
        return buffer.array();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes16.dex */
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
        byte f212id;

        PacketID(byte id2) {
            this.f212id = id2;
        }
    }

    /* loaded from: classes16.dex */
    enum VibrationType {
        SINGLE_SHORT((byte) 5),
        DOUBLE_SHORT((byte) 6),
        TRIPLE_SHORT((byte) 7),
        SINGLE_LONG((byte) 8),
        SILENT((byte) 9);


        /* renamed from: id, reason: collision with root package name */
        byte f213id;

        VibrationType(byte id2) {
            this.f213id = id2;
        }
    }
}
