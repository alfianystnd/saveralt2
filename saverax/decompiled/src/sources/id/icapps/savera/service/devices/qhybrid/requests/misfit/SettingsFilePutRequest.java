package id.icapps.savera.service.devices.qhybrid.requests.misfit;

import id.icapps.savera.service.devices.qhybrid.requests.Request;
import java.nio.ByteBuffer;
import java.util.UUID;

/* loaded from: classes9.dex */
public class SettingsFilePutRequest extends Request {
    public byte[] file;
    public int fileLength;

    public SettingsFilePutRequest(byte[] file) {
        this.fileLength = file.length;
        this.file = file;
        ByteBuffer buffer = createBuffer();
        buffer.putShort(1, (short) 2048);
        buffer.putInt(3, 0);
        buffer.putInt(7, this.fileLength - 10);
        buffer.putInt(11, this.fileLength - 10);
        this.data = buffer.array();
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.Request
    public int getPayloadLength() {
        return 15;
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.Request
    public byte[] getStartSequence() {
        return new byte[]{17};
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.Request
    public UUID getRequestUUID() {
        return UUID.fromString("3dda0007-957f-7d4a-34a6-74696673696d");
    }
}
