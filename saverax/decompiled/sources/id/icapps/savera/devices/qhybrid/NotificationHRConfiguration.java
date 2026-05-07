package id.icapps.savera.devices.qhybrid;

import java.io.Serializable;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.zip.CRC32;

/* loaded from: classes13.dex */
public class NotificationHRConfiguration implements Serializable {
    private String iconName;
    private byte[] packageCrc;
    private String packageName;

    public NotificationHRConfiguration(String packageName, String iconName) {
        this.packageName = packageName;
        this.iconName = iconName;
        CRC32 crc = new CRC32();
        crc.update(packageName.getBytes());
        this.packageCrc = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putInt((int) crc.getValue()).array();
    }

    public NotificationHRConfiguration(String packageName, byte[] packageCrc, String iconName) {
        this.packageCrc = packageCrc;
        this.packageName = packageName;
        this.iconName = iconName;
    }

    public String getPackageName() {
        return this.packageName;
    }

    public String getIconName() {
        return this.iconName;
    }

    public byte[] getPackageCrc() {
        return this.packageCrc;
    }
}
