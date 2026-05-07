package id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.image;

import android.graphics.Bitmap;
import java.io.IOException;

/* loaded from: classes6.dex */
public class AssetImageFactory {
    public static AssetImage createAssetImage(byte[] fileData, int angle, int distance, int indexZ) {
        return new AssetImage(fileData, angle, distance, indexZ);
    }

    public static AssetImage createAssetImage(Bitmap fileData, boolean RLEencode, int angle, int distance, int indexZ) throws IOException {
        if (RLEencode == (distance == 0)) {
            throw new RuntimeException("when RLEencoding distance must be 0, image must be at center of screen");
        }
        if (RLEencode) {
            return new AssetImage(ImageConverter.encodeToRLEImage(ImageConverter.get2BitsRLEImageBytes(fileData), fileData.getHeight(), fileData.getWidth()), angle, distance, indexZ);
        }
        return new AssetImage(ImageConverter.encodeToRawImage(ImageConverter.get2BitsRAWImageBytes(fileData)), angle, distance, indexZ);
    }
}
