package id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.file;

import id.icapps.savera.util.StringUtils;
import java.nio.ByteBuffer;
import java.util.zip.CRC32;

/* loaded from: classes13.dex */
public class AssetFile {
    private byte[] fileData;
    private String fileName;

    /* JADX INFO: Access modifiers changed from: protected */
    public AssetFile(String fileName, byte[] fileData) {
        this.fileName = fileName;
        this.fileData = fileData;
    }

    public AssetFile(byte[] fileData) {
        CRC32 crc = new CRC32();
        crc.update(fileData);
        this.fileName = StringUtils.bytesToHex(ByteBuffer.allocate(4).putInt((int) crc.getValue()).array());
        this.fileData = fileData;
    }

    public String getFileName() {
        return this.fileName;
    }

    public byte[] getFileData() {
        return this.fileData;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }
}
