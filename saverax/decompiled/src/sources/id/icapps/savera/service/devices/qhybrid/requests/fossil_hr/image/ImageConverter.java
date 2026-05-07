package id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.image;

import android.graphics.Bitmap;
import android.graphics.Color;
import id.icapps.savera.devices.miband.MiBandService;
import id.icapps.savera.service.devices.qhybrid.encoder.RLEEncoder;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.Marker;

/* loaded from: classes6.dex */
public class ImageConverter {
    static final /* synthetic */ boolean $assertionsDisabled = false;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) ImageConverter.class);

    public static byte[] get2BitsRLEImageBytes(Bitmap bitmap) {
        int[] pixels = new int[bitmap.getWidth() * bitmap.getHeight()];
        bitmap.getPixels(pixels, 0, bitmap.getWidth(), 0, 0, bitmap.getWidth(), bitmap.getHeight());
        byte[] b_pixels = new byte[pixels.length];
        for (int i = 0; i < pixels.length; i++) {
            int monochrome = convertToMonochrome(pixels[i]);
            int alpha = Color.alpha(pixels[i]);
            b_pixels[i] = (byte) ((monochrome >> 6) | ((~((alpha & 255) >> 4)) & 12));
        }
        return b_pixels;
    }

    public static byte[] get2BitsRAWImageBytes(Bitmap bitmap) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        byte[] pixelBytes = new byte[width * height];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int pixel = bitmap.getPixel(x, y);
                int monochrome = convertToMonochrome(pixel);
                pixelBytes[(pixelBytes.length - 1) - ((y * width) + x)] = (byte) monochrome;
            }
        }
        return pixelBytes;
    }

    public static byte[] encodeToRLEImage(byte[] monochromeImage, int height, int width) throws IOException {
        ByteArrayOutputStream bos = new ByteArrayOutputStream(monochromeImage.length * 2);
        bos.write((byte) height);
        bos.write((byte) width);
        bos.write(RLEEncoder.RLEEncode(monochromeImage));
        bos.write(-1);
        bos.write(-1);
        return bos.toByteArray();
    }

    public static byte[] encodeToRawImage(byte[] monochromeImage) {
        int imageSize = monochromeImage.length;
        byte[] result = new byte[imageSize / 4];
        for (int i = 0; i < imageSize; i++) {
            int resultPixelIndex = i / 4;
            int shiftIndex = 6 - ((i % 4) * 2);
            result[resultPixelIndex] = (byte) (result[resultPixelIndex] | ((byte) (((monochromeImage[i] & 255) >> 6) << shiftIndex)));
            if (!Boolean.TRUE.booleanValue()) {
                throw new AssertionError();
            }
        }
        return result;
    }

    public static int convertToMonochrome(int color) {
        int sum = Color.red(color) + Color.green(color) + Color.blue(color);
        return sum / 3;
    }

    public static int convertFromMonochrome(int color) {
        int result = 0;
        switch (color) {
            case 1:
                result = 85;
                break;
            case 2:
                result = 170;
                break;
            case 3:
                result = 255;
                break;
        }
        return Color.rgb(result, result, result);
    }

    public static Bitmap decodeFromRLEImage(byte[] rleImage) {
        ByteBuffer buf = ByteBuffer.wrap(rleImage);
        buf.order(ByteOrder.LITTLE_ENDIAN);
        int width = buf.get() & 255;
        int height = buf.get() & 255;
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        int posX = 0;
        int posY = 0;
        while (buf.remaining() > 2) {
            int repetitions = buf.get() & 255;
            int pixel = buf.get() & 255;
            int color = convertFromMonochrome(pixel & 3);
            for (int i = 0; i < repetitions; i++) {
                bitmap.setPixel(posX, posY, color);
                posX++;
                if (posX >= width) {
                    posX = 0;
                    posY++;
                }
            }
        }
        return bitmap;
    }

    public static Bitmap decodeFromRAWImage(byte[] rawImage, int width, int height) throws Exception {
        int imageSize = rawImage.length;
        if (imageSize * 4 != width * height) {
            throw new Exception("decodeFromRAWImage: provided pixels (" + (imageSize * 4) + ") not equal to resolution " + width + Marker.ANY_MARKER + height);
        }
        ByteBuffer buf = ByteBuffer.wrap(rawImage);
        buf.order(ByteOrder.LITTLE_ENDIAN);
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        int posX = MiBandService.NOTIFY_PAIR_CANCEL;
        int posY = MiBandService.NOTIFY_PAIR_CANCEL;
        while (buf.remaining() > 0) {
            int currentPixel = buf.get() & 255;
            for (int shift = 6; shift >= 0; shift -= 2) {
                int color = convertFromMonochrome((currentPixel >> shift) & 3);
                bitmap.setPixel(posX, posY, color);
                posX--;
                if (posX < 0) {
                    posX = MiBandService.NOTIFY_PAIR_CANCEL;
                    posY--;
                }
            }
        }
        return bitmap;
    }
}
