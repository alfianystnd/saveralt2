package id.icapps.savera.service.devices.sony.wena3.protocol.packets.settings;

import android.content.pm.PackageManager;
import id.icapps.savera.service.devices.sony.wena3.protocol.Wena3Packetable;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/* loaded from: classes9.dex */
public class CameraAppTypeSetting implements Wena3Packetable {
    private static final String PHOTOPRO_APP_ID = "com.sonymobile.photopro";
    public final boolean hasXperiaApp;

    public CameraAppTypeSetting(boolean isXperia) {
        this.hasXperiaApp = isXperia;
    }

    public static CameraAppTypeSetting findOut(PackageManager pm) {
        try {
            pm.getPackageInfo(PHOTOPRO_APP_ID, 0);
            return new CameraAppTypeSetting(true);
        } catch (PackageManager.NameNotFoundException e) {
            return new CameraAppTypeSetting(false);
        }
    }

    @Override // id.icapps.savera.service.devices.sony.wena3.protocol.Wena3Packetable
    public byte[] toByteArray() {
        return ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).put((byte) 33).put(this.hasXperiaApp ? (byte) 1 : (byte) 0).array();
    }
}
