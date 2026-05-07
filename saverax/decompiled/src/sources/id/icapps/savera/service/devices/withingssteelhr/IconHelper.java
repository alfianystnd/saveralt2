package id.icapps.savera.service.devices.withingssteelhr;

import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import id.icapps.savera.util.BitmapUtil;

/* loaded from: classes6.dex */
public class IconHelper {
    public static byte[] getIconBytesFromDrawable(Drawable drawable) {
        Bitmap bitmap = BitmapUtil.toBitmap(drawable);
        Bitmap scaledBitmap = Bitmap.createScaledBitmap(bitmap, 22, 24, true);
        int rowBytes = scaledBitmap.getRowBytes() * scaledBitmap.getHeight();
        return toByteArray(scaledBitmap);
    }

    public static byte[] toByteArray(Bitmap bitmap) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        int bytesPerColumn = getBytesPerColumn(height);
        byte[] rawData = new byte[bytesPerColumn * width];
        for (int col = 0; col < width; col++) {
            for (int row = 0; row < height; row++) {
                int pixel = bitmap.getPixel(col, row);
                if (shouldPixelbeAdded(pixel)) {
                    int bitIndex = (bytesPerColumn * col) + (row / 8);
                    rawData[bitIndex] = setBit(rawData[bitIndex], row);
                }
            }
        }
        return rawData;
    }

    private static boolean shouldPixelbeAdded(int pixel) {
        double luma = ((Color.red(pixel) * 0.2126d) + (Color.green(pixel) * 0.7152d) + (Color.blue(pixel) * 0.0722d)) * (Color.alpha(pixel) / 255.0f);
        return luma > 0.0d;
    }

    private static byte setBit(byte bits, int position) {
        return (byte) ((1 << (position % 8)) | bits);
    }

    private static int getBytesPerColumn(int rowCount) {
        int result = rowCount / 8;
        if (result * 8 < rowCount) {
            return result + 1;
        }
        return result;
    }
}
