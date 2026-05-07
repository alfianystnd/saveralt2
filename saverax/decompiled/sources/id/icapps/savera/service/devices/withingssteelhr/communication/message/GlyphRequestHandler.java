package id.icapps.savera.service.devices.withingssteelhr.communication.message;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import id.icapps.savera.service.devices.withingssteelhr.IconHelper;
import id.icapps.savera.service.devices.withingssteelhr.WithingsSteelHRDeviceSupport;
import id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.GlyphId;
import id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.ImageData;
import id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.ImageMetaData;
import id.icapps.savera.service.devices.withingssteelhr.communication.message.incoming.IncomingMessageHandler;
import id.icapps.savera.util.C2505GB;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes6.dex */
public class GlyphRequestHandler implements IncomingMessageHandler {
    private static final Logger logger = LoggerFactory.getLogger((Class<?>) GlyphRequestHandler.class);
    private final WithingsSteelHRDeviceSupport support;

    public GlyphRequestHandler(WithingsSteelHRDeviceSupport support) {
        this.support = support;
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.message.incoming.IncomingMessageHandler
    public void handleMessage(Message message) {
        try {
            GlyphId glyphId = (GlyphId) message.getStructureByType(GlyphId.class);
            ImageMetaData imageMetaData = (ImageMetaData) message.getStructureByType(ImageMetaData.class);
            Message reply = new WithingsMessage(WithingsMessageType.GET_UNICODE_GLYPH);
            reply.addDataStructure(glyphId);
            reply.addDataStructure(imageMetaData);
            ImageData imageData = new ImageData();
            imageData.setImageData(createUnicodeImage(glyphId.getUnicode(), imageMetaData));
            reply.addDataStructure(imageData);
            logger.info("Sending reply to glyph request: " + reply);
            this.support.sendToDevice(reply);
        } catch (Exception e) {
            logger.error("Failed to respond to glyph request.", (Throwable) e);
            C2505GB.toast("Failed to respond to glyph request:" + e.getMessage(), 1, 2);
        }
    }

    private byte[] createUnicodeImage(long unicode, ImageMetaData metaData) {
        String str = new String(Character.toChars((int) unicode));
        Paint paint = new Paint();
        paint.setTypeface(null);
        Rect rect = new Rect();
        paint.setTextSize(calculateTextsize(paint, metaData.getHeight()));
        paint.setAntiAlias(true);
        paint.getTextBounds(str, 0, str.length(), rect);
        paint.setColor(-1);
        Paint.FontMetricsInt fontMetricsInt = paint.getFontMetricsInt();
        int width = rect.width();
        if (width <= 0) {
            return new byte[0];
        }
        Bitmap createBitmap = Bitmap.createBitmap(width, metaData.getHeight(), Bitmap.Config.ARGB_8888);
        new Canvas(createBitmap).drawText(str, -rect.left, -fontMetricsInt.top, paint);
        return IconHelper.toByteArray(createBitmap);
    }

    private int calculateTextsize(Paint paint, int height) {
        Paint.FontMetricsInt fontMetricsInt;
        int textsize = 0;
        do {
            textsize++;
            paint.setTextSize(textsize);
            fontMetricsInt = paint.getFontMetricsInt();
        } while (fontMetricsInt.bottom - fontMetricsInt.top < height);
        return textsize - 1;
    }
}
