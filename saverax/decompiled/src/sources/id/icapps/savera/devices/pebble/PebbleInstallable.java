package id.icapps.savera.devices.pebble;

/* loaded from: classes10.dex */
public class PebbleInstallable {
    private final int crc;
    private final String fileName;
    private final int fileSize;
    private final byte type;

    public PebbleInstallable(String fileName, int fileSize, int crc, byte type) {
        this.fileName = fileName;
        this.fileSize = fileSize;
        this.crc = crc;
        this.type = type;
    }

    public String getFileName() {
        return this.fileName;
    }

    public int getFileSize() {
        return this.fileSize;
    }

    public byte getType() {
        return this.type;
    }

    public int getCRC() {
        return this.crc;
    }
}
