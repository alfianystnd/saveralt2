package id.icapps.savera.service.devices.qhybrid.requests.fossil.notification;

import com.bumptech.glide.load.Key;
import id.icapps.savera.service.devices.qhybrid.adapter.fossil.FossilWatchAdapter;
import id.icapps.savera.service.devices.qhybrid.file.FileHandle;
import id.icapps.savera.service.devices.qhybrid.requests.fossil.file.FilePutRequest;
import id.icapps.savera.util.StringUtils;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.Charset;
import java.util.zip.CRC32;

/* loaded from: classes8.dex */
public abstract class PlayNotificationRequest extends FilePutRequest {
    public PlayNotificationRequest(NotificationType notificationType, int flags, String packageName, FossilWatchAdapter adapter) {
        super(FileHandle.NOTIFICATION_PLAY, createFile(notificationType, flags, packageName, packageName, packageName, getCurrentMessageId()), adapter);
    }

    public PlayNotificationRequest(NotificationType notificationType, int flags, String packageName, String sender, String message, int notificationId, FossilWatchAdapter adapter) {
        super(FileHandle.NOTIFICATION_PLAY, createFile(notificationType, flags, packageName, sender, message, notificationId), adapter);
    }

    public PlayNotificationRequest(NotificationType notificationType, int flags, int packageCRC, String sender, String message, int messageId, FossilWatchAdapter adapter) {
        super(FileHandle.NOTIFICATION_PLAY, createFile(notificationType, flags, "whatever", sender, message, packageCRC, messageId), adapter);
    }

    private static int getCurrentMessageId() {
        return (int) System.currentTimeMillis();
    }

    private static byte[] createFile(NotificationType notificationType, int flags, String packageName, String sender, String message, int messageId) {
        CRC32 crc = new CRC32();
        crc.update(packageName.getBytes());
        return createFile(notificationType, flags, packageName, sender, message, (int) crc.getValue(), messageId);
    }

    private static byte[] createFile(NotificationType notificationType, int flags, String title, String sender, String message, int packageCrc, int messageId) {
        String message2;
        Charset charsetUTF8 = Charset.forName(Key.STRING_CHARSET_NAME);
        String nullTerminatedTitle = StringUtils.terminateNull(title);
        byte[] titleBytes = nullTerminatedTitle.getBytes(charsetUTF8);
        String nullTerminatedSender = StringUtils.terminateNull(sender);
        byte[] senderBytes = nullTerminatedSender.getBytes(charsetUTF8);
        if (message.length() <= 475) {
            message2 = message;
        } else {
            message2 = message.substring(0, 475);
        }
        String nullTerminatedMessage = StringUtils.terminateNull(message2);
        byte[] messageBytes = nullTerminatedMessage.getBytes(charsetUTF8);
        short mainBufferLength = (short) (10 + 4 + 4 + titleBytes.length + senderBytes.length + messageBytes.length);
        ByteBuffer mainBuffer = ByteBuffer.allocate(mainBufferLength);
        mainBuffer.order(ByteOrder.LITTLE_ENDIAN);
        mainBuffer.putShort(mainBufferLength);
        mainBuffer.put((byte) 10);
        mainBuffer.put((byte) notificationType.getType());
        mainBuffer.put((byte) flags);
        mainBuffer.put((byte) 4);
        mainBuffer.put((byte) 4);
        mainBuffer.put((byte) titleBytes.length);
        mainBuffer.put((byte) senderBytes.length);
        mainBuffer.put((byte) messageBytes.length);
        mainBuffer.putInt(messageId);
        mainBuffer.putInt(packageCrc);
        mainBuffer.put(titleBytes);
        mainBuffer.put(senderBytes);
        mainBuffer.put(messageBytes);
        return mainBuffer.array();
    }
}
