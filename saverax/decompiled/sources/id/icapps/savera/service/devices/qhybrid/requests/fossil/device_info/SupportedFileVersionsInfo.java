package id.icapps.savera.service.devices.qhybrid.requests.fossil.device_info;

import id.icapps.savera.service.devices.qhybrid.file.FileHandle;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.HashMap;

/* loaded from: classes10.dex */
public class SupportedFileVersionsInfo implements DeviceInfo {
    private HashMap<Byte, Short> supportedFileVersions = new HashMap<>();

    @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.device_info.DeviceInfo
    public void parsePayload(byte[] payload) {
        ByteBuffer buffer = ByteBuffer.wrap(payload);
        buffer.order(ByteOrder.LITTLE_ENDIAN);
        while (buffer.remaining() > 0) {
            byte handle = buffer.get();
            short version = buffer.getShort();
            this.supportedFileVersions.put(Byte.valueOf(handle), Short.valueOf(version));
        }
        this.supportedFileVersions.put((byte) 19, (short) 2);
        this.supportedFileVersions.put((byte) 21, (short) 3);
    }

    public short getSupportedFileVersion(FileHandle fileHandle) {
        return getSupportedFileVersion(fileHandle.getMajorHandle());
    }

    public short getSupportedFileVersion(byte fileHandle) {
        return this.supportedFileVersions.get(Byte.valueOf(fileHandle)).shortValue();
    }
}
