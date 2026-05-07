package id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.notification;

import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import id.icapps.savera.service.devices.qhybrid.encoder.RLEEncoder;
import id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.file.AssetFile;
import id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.image.ImageConverter;
import id.icapps.savera.util.BitmapUtil;

/* loaded from: classes16.dex */
public class NotificationImage extends AssetFile {
    public static final int MAX_ICON_HEIGHT = 24;
    public static final int MAX_ICON_WIDTH = 24;
    private int height;
    private int width;

    public NotificationImage(String fileName, byte[] imageData, int width, int height) {
        super(fileName, imageData);
        this.width = width;
        this.height = height;
    }

    public NotificationImage(String fileName, Bitmap iconBitmap) {
        super(fileName, RLEEncoder.RLEEncode(ImageConverter.get2BitsRLEImageBytes(BitmapUtil.scaleWithMax(iconBitmap, 24, 24))));
        this.width = Math.min(iconBitmap.getWidth(), 24);
        this.height = Math.min(iconBitmap.getHeight(), 24);
    }

    public byte[] getImageData() {
        return getFileData();
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.file.AssetFile
    public String getFileName() {
        return super.getFileName();
    }

    public int getWidth() {
        return this.width;
    }

    public int getHeight() {
        return this.height;
    }

    public static byte[] getEncodedIconFromDrawable(Drawable drawable) {
        Bitmap iconBitmap = BitmapUtil.scaleWithMax(BitmapUtil.convertDrawableToBitmap(drawable), 24, 24);
        return RLEEncoder.RLEEncode(ImageConverter.get2BitsRLEImageBytes(iconBitmap));
    }
}
