package com.jaredrummler.android.colorpicker;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;

/* loaded from: classes19.dex */
class AlphaPatternDrawable extends Drawable {
    private Bitmap bitmap;
    private int numRectanglesHorizontal;
    private int numRectanglesVertical;
    private int rectangleSize;
    private Paint paint = new Paint();
    private Paint paintWhite = new Paint();
    private Paint paintGray = new Paint();

    /* JADX INFO: Access modifiers changed from: package-private */
    public AlphaPatternDrawable(int rectangleSize) {
        this.rectangleSize = 10;
        this.rectangleSize = rectangleSize;
        this.paintWhite.setColor(-1);
        this.paintGray.setColor(-3421237);
    }

    @Override // android.graphics.drawable.Drawable
    public void draw(Canvas canvas) {
        if (this.bitmap != null && !this.bitmap.isRecycled()) {
            canvas.drawBitmap(this.bitmap, (Rect) null, getBounds(), this.paint);
        }
    }

    @Override // android.graphics.drawable.Drawable
    public int getOpacity() {
        return 0;
    }

    @Override // android.graphics.drawable.Drawable
    public void setAlpha(int alpha) {
        throw new UnsupportedOperationException("Alpha is not supported by this drawable.");
    }

    @Override // android.graphics.drawable.Drawable
    public void setColorFilter(ColorFilter cf) {
        throw new UnsupportedOperationException("ColorFilter is not supported by this drawable.");
    }

    @Override // android.graphics.drawable.Drawable
    protected void onBoundsChange(Rect bounds) {
        super.onBoundsChange(bounds);
        int height = bounds.height();
        int width = bounds.width();
        this.numRectanglesHorizontal = (int) Math.ceil(width / this.rectangleSize);
        this.numRectanglesVertical = (int) Math.ceil(height / this.rectangleSize);
        generatePatternBitmap();
    }

    private void generatePatternBitmap() {
        boolean z;
        if (getBounds().width() <= 0 || getBounds().height() <= 0) {
            return;
        }
        this.bitmap = Bitmap.createBitmap(getBounds().width(), getBounds().height(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(this.bitmap);
        Rect r = new Rect();
        boolean verticalStartWhite = true;
        for (int i = 0; i <= this.numRectanglesVertical; i++) {
            boolean isWhite = verticalStartWhite;
            int j = 0;
            while (true) {
                z = false;
                if (j > this.numRectanglesHorizontal) {
                    break;
                }
                r.top = this.rectangleSize * i;
                r.left = this.rectangleSize * j;
                r.bottom = r.top + this.rectangleSize;
                r.right = r.left + this.rectangleSize;
                canvas.drawRect(r, isWhite ? this.paintWhite : this.paintGray);
                if (!isWhite) {
                    z = true;
                }
                isWhite = z;
                j++;
            }
            if (!verticalStartWhite) {
                z = true;
            }
            verticalStartWhite = z;
        }
    }
}
