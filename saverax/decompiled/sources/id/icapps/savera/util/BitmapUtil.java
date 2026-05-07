package id.icapps.savera.util;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import id.icapps.savera.devices.hplus.HPlusConstants;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes3.dex */
public class BitmapUtil {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) BitmapUtil.class);

    public static Bitmap scaleWithMax(Bitmap bitmap, int maxWidth, int maxHeight) {
        if (bitmap.getWidth() > maxWidth || bitmap.getHeight() > maxHeight) {
            return Bitmap.createScaledBitmap(bitmap, maxWidth, maxHeight, true);
        }
        return bitmap;
    }

    public static Bitmap convertDrawableToBitmap(Drawable drawable) {
        if (drawable instanceof BitmapDrawable) {
            return ((BitmapDrawable) drawable).getBitmap();
        }
        Bitmap bitmap = Bitmap.createBitmap(drawable.getIntrinsicWidth(), drawable.getIntrinsicHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        drawable.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
        drawable.draw(canvas);
        return bitmap;
    }

    public static Bitmap convertToGrayscale(Bitmap bitmap) {
        Canvas c = new Canvas(bitmap);
        Paint paint = new Paint();
        ColorMatrix cm = new ColorMatrix();
        cm.setSaturation(0.0f);
        ColorMatrixColorFilter f = new ColorMatrixColorFilter(cm);
        paint.setColorFilter(f);
        c.drawBitmap(bitmap, 0.0f, 0.0f, paint);
        return bitmap;
    }

    public static Bitmap changeBitmapContrastBrightness(Bitmap bmp, float contrast, float brightness) {
        ColorMatrix cm = new ColorMatrix(new float[]{contrast, 0.0f, 0.0f, 0.0f, brightness, 0.0f, contrast, 0.0f, 0.0f, brightness, 0.0f, 0.0f, contrast, 0.0f, brightness, 0.0f, 0.0f, 0.0f, 1.0f, 0.0f});
        Bitmap ret = Bitmap.createBitmap(bmp.getWidth(), bmp.getHeight(), bmp.getConfig());
        Canvas canvas = new Canvas(ret);
        Paint paint = new Paint();
        paint.setColorFilter(new ColorMatrixColorFilter(cm));
        canvas.drawBitmap(bmp, 0.0f, 0.0f, paint);
        return ret;
    }

    public static Bitmap invertBitmapColors(Bitmap bmp) {
        ColorMatrix colorMatrix_Inverted = new ColorMatrix(new float[]{-1.0f, 0.0f, 0.0f, 0.0f, 255.0f, 0.0f, -1.0f, 0.0f, 0.0f, 255.0f, 0.0f, 0.0f, -1.0f, 0.0f, 255.0f, 0.0f, 0.0f, 0.0f, 1.0f, 0.0f});
        Bitmap ret = Bitmap.createBitmap(bmp.getWidth(), bmp.getHeight(), bmp.getConfig());
        Canvas canvas = new Canvas(ret);
        Paint paint = new Paint();
        paint.setColorFilter(new ColorMatrixColorFilter(colorMatrix_Inverted));
        canvas.drawBitmap(bmp, 0.0f, 0.0f, paint);
        return ret;
    }

    public static Bitmap getCircularBitmap(Bitmap srcBitmap) {
        int squareBitmapWidth = Math.min(srcBitmap.getWidth(), srcBitmap.getHeight());
        Bitmap dstBitmap = Bitmap.createBitmap(squareBitmapWidth, squareBitmapWidth, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(dstBitmap);
        Paint paint = new Paint();
        paint.setAntiAlias(true);
        Rect rect = new Rect(0, 0, squareBitmapWidth, squareBitmapWidth);
        RectF rectF = new RectF(rect);
        canvas.drawOval(rectF, paint);
        paint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_IN));
        float left = (squareBitmapWidth - srcBitmap.getWidth()) / 2;
        float top = (squareBitmapWidth - srcBitmap.getHeight()) / 2;
        canvas.drawBitmap(srcBitmap, left, top, paint);
        return dstBitmap;
    }

    public static Bitmap rotateImage(Bitmap bitmap, int degree) {
        Matrix matrix = new Matrix();
        matrix.postRotate(degree);
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
    }

    public static Bitmap overlay(Bitmap bmp1, Bitmap bmp2) {
        Bitmap bmOverlay = Bitmap.createBitmap(bmp1.getWidth(), bmp1.getHeight(), bmp1.getConfig());
        Canvas canvas = new Canvas(bmOverlay);
        canvas.drawBitmap(bmp1, new Matrix(), null);
        canvas.drawBitmap(bmp2, new Matrix(), null);
        return bmOverlay;
    }

    public static Bitmap toBitmap(Drawable drawable) {
        if (drawable instanceof BitmapDrawable) {
            return ((BitmapDrawable) drawable).getBitmap();
        }
        Bitmap bitmap = Bitmap.createBitmap(drawable.getIntrinsicWidth(), drawable.getIntrinsicHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        drawable.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
        drawable.draw(canvas);
        return bitmap;
    }

    public static byte[] convertToTgaRGB565(Bitmap bmp, int width, int height, byte[] id2) {
        Bitmap bmp565;
        if (bmp.getConfig().equals(Bitmap.Config.RGB_565) && bmp.getWidth() == width && bmp.getHeight() == height) {
            bmp565 = bmp;
        } else {
            bmp565 = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565);
            Canvas canvas = new Canvas(bmp565);
            Rect rect = new Rect(0, 0, width, height);
            canvas.drawBitmap(bmp, (Rect) null, rect, (Paint) null);
        }
        int size = bmp565.getRowBytes() * bmp565.getHeight();
        ByteBuffer bmp565buf = ByteBuffer.allocate(size);
        bmp565.copyPixelsToBuffer(bmp565buf);
        byte[] header = {(byte) id2.length, 0, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, (byte) (width & 255), (byte) ((width >> 8) & 255), (byte) (height & 255), (byte) ((height >> 8) & 255), 16, 32};
        ByteBuffer tga565buf = ByteBuffer.allocate(header.length + id2.length + size);
        tga565buf.put(header);
        tga565buf.put(id2);
        tga565buf.put(bmp565buf.array());
        return tga565buf.array();
    }

    public static boolean isPng(byte[] data) {
        return ArrayUtils.equals(data, new byte[]{-119, 80, HPlusConstants.CMD_SET_BLOOD, 71, 13, 10, 26, 10}, 0);
    }

    public static Bitmap decodeTga(byte[] bytes) {
        int i;
        byte colorMapEntrySize;
        short xOrigin;
        ByteBuffer buf = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN);
        int i2 = buf.get();
        byte colorMapType = buf.get();
        byte imageType = buf.get();
        short colorMapFirstEntryIndex = buf.getShort();
        int i3 = buf.getShort();
        byte colorMapEntrySize2 = buf.get();
        short xOrigin2 = buf.getShort();
        buf.getShort();
        short width = buf.getShort();
        short height = buf.getShort();
        byte bitsPerPixel = buf.get();
        buf.get();
        byte[] id2 = new byte[i2];
        buf.get(id2);
        if (imageType == 2 && colorMapType == 0) {
            Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565);
            bitmap.copyPixelsFromBuffer(buf);
            return bitmap;
        }
        if (colorMapType != 1) {
            LOG.warn("Unknown color map type {}", Byte.valueOf(colorMapType));
            return null;
        }
        if (colorMapEntrySize2 != 32) {
            LOG.warn("Color map entry size {} not supported", Byte.valueOf(colorMapEntrySize2));
            return null;
        }
        int[] colorMap = new int[i3];
        for (int i4 = 0; i4 < i3; i4++) {
            colorMap[i4] = buf.getInt();
        }
        Bitmap bitmap2 = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        switch (imageType) {
            case 1:
                if (bitsPerPixel != 8) {
                    LOG.warn("Unsupported bits per pixel {} for imageType 1", Byte.valueOf(bitsPerPixel));
                    return null;
                }
                for (int y = 0; y < height; y++) {
                    for (int x = 0; x < width; x++) {
                        bitmap2.setPixel(x, y, colorMap[buf.get() & 255]);
                    }
                }
                break;
            case 9:
                int i5 = 0;
                while (true) {
                    byte colorMapType2 = colorMapType;
                    if (buf.position() >= buf.limit()) {
                        break;
                    } else {
                        byte b = buf.get();
                        int count = (b & Byte.MAX_VALUE) + 1;
                        short colorMapFirstEntryIndex2 = colorMapFirstEntryIndex;
                        if ((b & 128) != 0) {
                            int val = buf.get() & 255;
                            int j = 0;
                            while (j < count) {
                                int i6 = i3;
                                int y2 = i5 / width;
                                byte colorMapEntrySize3 = colorMapEntrySize2;
                                int x2 = i5 % width;
                                bitmap2.setPixel(x2, y2, colorMap[val]);
                                i5++;
                                j++;
                                i3 = i6;
                                colorMapEntrySize2 = colorMapEntrySize3;
                                xOrigin2 = xOrigin2;
                            }
                            i = i3;
                            colorMapEntrySize = colorMapEntrySize2;
                            xOrigin = xOrigin2;
                        } else {
                            i = i3;
                            colorMapEntrySize = colorMapEntrySize2;
                            xOrigin = xOrigin2;
                            for (int j2 = 0; j2 < count; j2++) {
                                int y3 = i5 / width;
                                int x3 = i5 % width;
                                bitmap2.setPixel(x3, y3, colorMap[buf.get() & 255]);
                                i5++;
                            }
                        }
                        colorMapType = colorMapType2;
                        colorMapFirstEntryIndex = colorMapFirstEntryIndex2;
                        i3 = i;
                        colorMapEntrySize2 = colorMapEntrySize;
                        xOrigin2 = xOrigin;
                    }
                }
            default:
                LOG.warn("Image type {} not supported", Byte.valueOf(imageType));
                return null;
        }
        int remainingBytes = buf.limit() - buf.position();
        if (remainingBytes != 0) {
            LOG.warn("There are {} bytes remaining in the buffer", Integer.valueOf(remainingBytes));
        }
        return bitmap2;
    }
}
