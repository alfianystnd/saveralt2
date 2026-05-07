package id.icapps.savera.service.devices.xiaomi;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import androidx.core.view.ViewCompat;
import id.icapps.savera.devices.huami.HuamiConst;
import id.icapps.savera.devices.pebble.PebbleColor;
import id.icapps.savera.service.devices.cmfwatchpro.CmfWatchProSupport;
import id.icapps.savera.util.ArrayUtils;
import id.icapps.savera.util.C2505GB;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes12.dex */
public class XiaomiBitmapUtils {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) XiaomiBitmapUtils.class);
    private static final byte[] LVGL_RLE_HEADER = {PebbleColor.DarkCandyAppleRed, 33, CmfWatchProSupport.f655A5, 90};
    public static final int PIXEL_FORMAT_ABGR_8565_LE = 8;
    public static final int PIXEL_FORMAT_ARGB_8565_LE = 7;
    public static final int PIXEL_FORMAT_ARGB_8888_LE = 3;
    public static final int PIXEL_FORMAT_RGB_565_BE = 1;
    public static final int PIXEL_FORMAT_RGB_565_LE = 0;
    public static final int PIXEL_FORMAT_XRGB_8888_LE = 2;

    public static String getPixelFormatString(int pixelFormat) {
        switch (pixelFormat) {
            case 0:
                return "RGB_565_LE";
            case 1:
                return "RGB_565_BE";
            case 2:
                return "XRGB_8888_LE";
            case 3:
                return "ARGB_8888_LE";
            case 4:
            case 5:
            case 6:
            default:
                return HuamiConst.PREF_BUTTON_ACTION_SELECTION_OFF;
            case 7:
                return "ARGB_8565_LE";
            case 8:
                return "ABGR_8565_LE";
        }
    }

    private static Bitmap fit(Drawable drawable, int width, int height) {
        Rect originalBounds = drawable.copyBounds();
        Bitmap result = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(result);
        drawable.setBounds(0, 0, width, height);
        drawable.draw(canvas);
        drawable.setBounds(originalBounds);
        return result;
    }

    public static byte[] convertToRgb565(Bitmap bitmap, boolean littleEndian) {
        ByteBuffer buffer = ByteBuffer.allocate(bitmap.getWidth() * bitmap.getHeight() * 2);
        if (littleEndian) {
            buffer.order(ByteOrder.LITTLE_ENDIAN);
        }
        for (int y = 0; y < bitmap.getHeight(); y++) {
            for (int x = 0; x < bitmap.getWidth(); x++) {
                int pixel = bitmap.getPixel(x, y);
                int r = (pixel >> 19) & 31;
                int g = (pixel >> 10) & 63;
                int b = pixel & 31;
                buffer.putShort((short) ((r << 11) | (g << 5) | b));
            }
        }
        return buffer.array();
    }

    public static byte[] convertToRgb565L(Drawable drawable, int boundsWidth, int boundsHeight) {
        Bitmap bitmap = fit(drawable, boundsWidth, boundsHeight);
        byte[] rawBitmap = convertToRgb565(bitmap, true);
        bitmap.recycle();
        return rawBitmap;
    }

    public static byte[] convertToRgb565B(Drawable drawable, int boundsWidth, int boundsHeight) {
        Bitmap bitmap = fit(drawable, boundsWidth, boundsHeight);
        byte[] rawBitmap = convertToRgb565(bitmap, true);
        bitmap.recycle();
        return rawBitmap;
    }

    public static byte[] convertToArgb8565(Bitmap bitmap, boolean swapChannels) {
        ByteBuffer buffer = ByteBuffer.allocate(bitmap.getWidth() * bitmap.getHeight() * 3).order(ByteOrder.LITTLE_ENDIAN);
        for (int y = 0; y < bitmap.getHeight(); y++) {
            for (int x = 0; x < bitmap.getWidth(); x++) {
                int pixel = bitmap.getPixel(x, y);
                int a = (pixel >> 24) & 255;
                int r = (pixel >> 19) & 31;
                int g = (pixel >> 10) & 63;
                int b = (pixel >> 3) & 31;
                buffer.putShort((short) (((swapChannels ? b : r) << 11) | (g << 5) | (swapChannels ? r : b)));
                buffer.put((byte) a);
            }
        }
        return buffer.array();
    }

    public static byte[] convertToArgb8565(Drawable drawable, int boundsWidth, int boundsHeight) {
        Bitmap bitmap = fit(drawable, boundsWidth, boundsHeight);
        byte[] rawBitmap = convertToArgb8565(bitmap, false);
        bitmap.recycle();
        return rawBitmap;
    }

    public static byte[] convertToAbgr8565(Drawable drawable, int boundsWidth, int boundsHeight) {
        Bitmap bitmap = fit(drawable, boundsWidth, boundsHeight);
        byte[] rawBitmap = convertToArgb8565(bitmap, true);
        bitmap.recycle();
        return rawBitmap;
    }

    public static byte[] convertToArgb8888(Bitmap bitmap) {
        ByteBuffer buffer = ByteBuffer.allocate(bitmap.getWidth() * bitmap.getHeight() * 4).order(ByteOrder.LITTLE_ENDIAN);
        for (int y = 0; y < bitmap.getHeight(); y++) {
            for (int x = 0; x < bitmap.getWidth(); x++) {
                buffer.putInt(bitmap.getPixel(x, y));
            }
        }
        return buffer.array();
    }

    public static byte[] convertToArgb8888(Drawable drawable, int boundsWidth, int boundsHeight) {
        Bitmap bitmap = fit(drawable, boundsWidth, boundsHeight);
        byte[] rawBitmap = convertToArgb8888(bitmap);
        bitmap.recycle();
        return rawBitmap;
    }

    public static byte[] convertToPixelFormat(int pixelFormat, Drawable drawable, int boundsWidth, int boundsHeight) {
        switch (pixelFormat) {
            case 0:
                return convertToRgb565L(drawable, boundsWidth, boundsHeight);
            case 1:
                return convertToRgb565B(drawable, boundsWidth, boundsHeight);
            case 2:
            case 3:
                return convertToArgb8888(drawable, boundsWidth, boundsHeight);
            case 4:
            case 5:
            case 6:
            default:
                LOG.error("Unknown pixel format {}", Integer.valueOf(pixelFormat));
                return null;
            case 7:
                return convertToArgb8565(drawable, boundsWidth, boundsHeight);
            case 8:
                return convertToAbgr8565(drawable, boundsWidth, boundsHeight);
        }
    }

    public static byte[] decompressLvglRleV1(byte[] bitmapData) {
        if (!ArrayUtils.equals(bitmapData, LVGL_RLE_HEADER, 0)) {
            LOG.debug("Compressed data does not start with expected LVGL RLE header (found {})", C2505GB.hexdump(bitmapData, 0, 4));
            return null;
        }
        int chunkSize = bitmapData[4] & 15;
        if (chunkSize == 0) {
            chunkSize = 1;
        }
        ByteBuffer bb = ByteBuffer.wrap(bitmapData).order(ByteOrder.LITTLE_ENDIAN);
        bb.getInt();
        int decompressedSize = (bb.getInt() >> 4) & 268435455;
        byte[] out = new byte[decompressedSize];
        int outOff = 0;
        while (bb.hasRemaining()) {
            byte control = bb.get();
            int n = control & Byte.MAX_VALUE;
            if (((n + 1) * chunkSize) + outOff > out.length) {
                LOG.error("decompression overflow");
                return null;
            }
            if ((control & 128) != 0) {
                if (bb.remaining() < chunkSize) {
                    LOG.error("not enough data to decompress");
                    return null;
                }
                byte[] chunk = new byte[chunkSize];
                bb.get(chunk);
                for (int i = 0; i < n + 1; i++) {
                    System.arraycopy(chunk, 0, out, outOff, chunk.length);
                    outOff += chunk.length;
                }
            } else {
                if (bb.remaining() < (n + 1) * chunkSize) {
                    LOG.error("not enough data to decompress");
                    return null;
                }
                byte[] chunk2 = new byte[(n + 1) * chunkSize];
                bb.get(chunk2);
                System.arraycopy(chunk2, 0, out, outOff, chunk2.length);
                outOff += chunk2.length;
            }
        }
        return out;
    }

    public static byte[] decompressLvglRleV2(byte[] bitmapData) {
        if (!ArrayUtils.equals(bitmapData, LVGL_RLE_HEADER, 0)) {
            LOG.debug("Compressed data does not start with expected LVGL RLE header (found {})", C2505GB.hexdump(bitmapData, 0, 4));
            return null;
        }
        int chunkSize = bitmapData[4] & 15;
        if (chunkSize == 0) {
            chunkSize = 1;
        }
        LOG.debug("Chunk size: {}", Integer.valueOf(chunkSize));
        ByteBuffer bb = ByteBuffer.wrap(bitmapData).order(ByteOrder.LITTLE_ENDIAN);
        bb.getInt();
        int decompressedSize = (bb.getInt() >> 4) & 268435455;
        LOG.debug("Compressed size: {}, decompressed size: {}", Integer.valueOf(bb.remaining()), Integer.valueOf(decompressedSize));
        byte[] out = new byte[decompressedSize];
        int outOff = 0;
        while (bb.hasRemaining()) {
            byte control = bb.get();
            int n = control & Byte.MAX_VALUE;
            if ((chunkSize * n) + outOff > out.length) {
                LOG.error("decompression overflow");
                return null;
            }
            if ((control & 128) != 0) {
                if (bb.remaining() < chunkSize * n) {
                    LOG.error("not enough data to decompress");
                    return null;
                }
                byte[] chunk = new byte[chunkSize * n];
                bb.get(chunk);
                System.arraycopy(chunk, 0, out, outOff, chunk.length);
                outOff += chunk.length;
            } else {
                if (bb.remaining() < chunkSize) {
                    LOG.error("not enough data to decompress");
                    return null;
                }
                byte[] chunk2 = new byte[chunkSize];
                bb.get(chunk2);
                for (int i = 0; i < n; i++) {
                    System.arraycopy(chunk2, 0, out, outOff, chunk2.length);
                    outOff += chunk2.length;
                }
            }
        }
        return out;
    }

    public static Bitmap decodeWatchfaceImage(byte[] bitmapData, int bitmapFormat, boolean swapRedBlueChannel, int width, int height) {
        int expectedInputSize;
        switch (bitmapFormat) {
            case 0:
                int expectedInputSize2 = width * height;
                expectedInputSize = expectedInputSize2 * 4;
                break;
            case 1:
            case 4:
            case 7:
                int expectedInputSize3 = width * height;
                expectedInputSize = expectedInputSize3 * 2;
                break;
            case 16:
                expectedInputSize = (width * height) + 1024;
                break;
            default:
                LOG.warn("bitmap format {} unknown", Integer.valueOf(bitmapFormat));
                return null;
        }
        if (expectedInputSize > bitmapData.length) {
            LOG.error("Not enough pixel data (expected {} bytes, got {})", Integer.valueOf(expectedInputSize), Integer.valueOf(bitmapData.length));
            return null;
        }
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        ByteBuffer bb = ByteBuffer.wrap(bitmapData);
        bb.order(bitmapFormat == 7 ? ByteOrder.BIG_ENDIAN : ByteOrder.LITTLE_ENDIAN);
        int[] palette = new int[0];
        if (bitmapFormat == 16) {
            palette = new int[256];
            for (int i = 0; i < palette.length; i++) {
                palette[i] = bb.getInt();
            }
        }
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                switch (bitmapFormat) {
                    case 0:
                        bitmap.setPixel(x, y, bb.getInt());
                        break;
                    case 1:
                    case 4:
                    case 7:
                        int paletteId = bb.getShort();
                        int c565 = paletteId & 65535;
                        int pixel = ((63488 & c565) << 8) | ViewCompat.MEASURED_STATE_MASK | ((c565 & 2016) << 5) | ((c565 & 31) << 3);
                        bitmap.setPixel(x, y, pixel);
                        break;
                    case 16:
                        int paletteId2 = bb.get() & 255;
                        bitmap.setPixel(x, y, palette[paletteId2]);
                        break;
                }
            }
        }
        return bitmap;
    }
}
