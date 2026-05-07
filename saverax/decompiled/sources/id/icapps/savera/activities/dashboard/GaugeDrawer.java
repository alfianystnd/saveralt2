package id.icapps.savera.activities.dashboard;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.TypedValue;
import android.widget.ImageView;
import id.icapps.savera.GBApplication;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes12.dex */
public class GaugeDrawer {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) GaugeDrawer.class);
    protected int color_unknown = Color.argb(25, 128, 128, 128);

    public void drawSimpleGauge(ImageView gaugeBar, int color, float value) {
        int width = (int) TypedValue.applyDimension(1, 150.0f, GBApplication.getContext().getResources().getDisplayMetrics());
        gaugeBar.setImageBitmap(drawSimpleGaugeInternal(width, Math.round(width * 0.075f), color, value));
    }

    private Bitmap drawSimpleGaugeInternal(int width, int barWidth, int filledColor, float filledFactor) {
        int height = width / 2;
        int barMargin = (int) Math.ceil(barWidth / 2.0f);
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        Paint paint = new Paint();
        paint.setAntiAlias(true);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeWidth(barWidth * 0.75f);
        paint.setColor(this.color_unknown);
        canvas.drawArc(barMargin, barMargin, width - barMargin, width - barMargin, (filledFactor * 180.0f) + 180.0f, 180.0f - (filledFactor * 180.0f), false, paint);
        if (filledFactor >= 0.0f) {
            paint.setStrokeWidth(barWidth);
            paint.setColor(filledColor);
            canvas.drawArc(barMargin, barMargin, width - barMargin, width - barMargin, 180.0f, filledFactor * 180.0f, false, paint);
        }
        return bitmap;
    }

    /* JADX WARN: Removed duplicated region for block: B:30:0x010c  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public void drawSegmentedGauge(android.widget.ImageView r34, int[] r35, float[] r36, float r37, boolean r38, boolean r39) {
        /*
            Method dump skipped, instructions count: 482
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: id.icapps.savera.activities.dashboard.GaugeDrawer.drawSegmentedGauge(android.widget.ImageView, int[], float[], float, boolean, boolean):void");
    }

    public static double normalize(double value, double min, double max) {
        return normalize(value, min, max, 0.0d, 1.0d);
    }

    public static double normalize(double value, double minSource, double maxSource, double minTarget, double maxTarget) {
        return (((value - minSource) * (maxTarget - minTarget)) / (maxSource - minSource)) + minTarget;
    }
}
