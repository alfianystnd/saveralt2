package id.icapps.savera.service.devices.qhybrid.requests.fossil.file;

import id.icapps.savera.service.devices.qhybrid.adapter.fossil.FossilWatchAdapter;
import id.icapps.savera.service.devices.qhybrid.file.FileHandle;
import id.icapps.savera.util.CRC32C;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/* loaded from: classes9.dex */
public class FilePutRequest extends FilePutRawRequest {
    public FilePutRequest(FileHandle fileHandle, byte[] file, FossilWatchAdapter adapter) {
        super(fileHandle, createFilePayload(fileHandle, file, adapter.getSupportedFileVersion(fileHandle)), adapter);
    }

    private static byte[] createFilePayload(FileHandle fileHandle, byte[] file, short fileVersion) {
        ByteBuffer buffer = ByteBuffer.allocate(file.length + 12 + 4);
        buffer.order(ByteOrder.LITTLE_ENDIAN);
        buffer.putShort(fileHandle.getHandle());
        buffer.putShort(fileVersion);
        if (fileHandle == FileHandle.REPLY_MESSAGES) {
            buffer.put(new byte[]{0, 0, 13, 0});
        } else {
            buffer.putInt(0);
        }
        buffer.putInt(file.length);
        buffer.put(file);
        CRC32C crc = new CRC32C();
        crc.update(file, 0, file.length);
        buffer.putInt((int) crc.getValue());
        return buffer.array();
    }
}
