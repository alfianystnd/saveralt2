package id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.notification;

import id.icapps.savera.service.devices.qhybrid.adapter.fossil.FossilWatchAdapter;
import id.icapps.savera.service.devices.qhybrid.file.FileHandle;
import id.icapps.savera.service.devices.qhybrid.requests.fossil.file.FilePutRequest;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/* loaded from: classes16.dex */
public class NotificationImagePutRequest extends FilePutRequest {
    public NotificationImagePutRequest(NotificationImage[] images, FossilWatchAdapter adapter) throws IOException {
        super(FileHandle.ASSET_NOTIFICATION_IMAGES, prepareFileData(images), adapter);
    }

    public NotificationImagePutRequest(NotificationImage image, FossilWatchAdapter adapter) {
        super(FileHandle.ASSET_REPLY_IMAGES, prepareFileData(image), adapter);
    }

    private static byte[] prepareFileData(NotificationImage[] images) throws IOException {
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        for (NotificationImage image : images) {
            stream.write(prepareFileData(image));
        }
        return stream.toByteArray();
    }

    private static byte[] prepareFileData(NotificationImage image) {
        int size = image.getFileName().length() + 3 + image.getFileData().length + 2;
        ByteBuffer buffer = ByteBuffer.allocate(size + 2);
        buffer.order(ByteOrder.LITTLE_ENDIAN);
        buffer.putShort((short) size);
        buffer.put(image.getFileName().getBytes());
        buffer.put((byte) 0);
        buffer.put((byte) image.getWidth());
        buffer.put((byte) image.getHeight());
        buffer.put(image.getImageData());
        buffer.put((byte) -1);
        buffer.put((byte) -1);
        return buffer.array();
    }
}
