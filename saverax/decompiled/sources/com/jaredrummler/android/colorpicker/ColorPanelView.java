package com.jaredrummler.android.colorpicker;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Parcelable;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.View;
import android.widget.Toast;
import androidx.constraintlayout.core.motion.utils.TypedValues;
import androidx.core.view.ViewCompat;
import java.util.Locale;

/* loaded from: classes19.dex */
public class ColorPanelView extends View {
    private static final int DEFAULT_BORDER_COLOR = -9539986;
    private Paint alphaPaint;
    private Drawable alphaPattern;
    private int borderColor;
    private Paint borderPaint;
    private int borderWidthPx;
    private RectF centerRect;
    private int color;
    private Paint colorPaint;
    private Rect colorRect;
    private Rect drawingRect;
    private Paint originalPaint;
    private int shape;
    private boolean showOldColor;

    public ColorPanelView(Context context) {
        this(context, null);
    }

    public ColorPanelView(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public ColorPanelView(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        this.centerRect = new RectF();
        this.borderColor = DEFAULT_BORDER_COLOR;
        this.color = ViewCompat.MEASURED_STATE_MASK;
        init(context, attrs);
    }

    @Override // android.view.View
    public Parcelable onSaveInstanceState() {
        Bundle state = new Bundle();
        state.putParcelable("instanceState", super.onSaveInstanceState());
        state.putInt(TypedValues.Custom.S_COLOR, this.color);
        return state;
    }

    @Override // android.view.View
    public void onRestoreInstanceState(Parcelable state) {
        if (state instanceof Bundle) {
            Bundle bundle = (Bundle) state;
            this.color = bundle.getInt(TypedValues.Custom.S_COLOR);
            state = bundle.getParcelable("instanceState");
        }
        super.onRestoreInstanceState(state);
    }

    private void init(Context context, AttributeSet attrs) {
        TypedArray a = getContext().obtainStyledAttributes(attrs, C1545R.styleable.ColorPanelView);
        this.shape = a.getInt(C1545R.styleable.ColorPanelView_cpv_colorShape, 1);
        this.showOldColor = a.getBoolean(C1545R.styleable.ColorPanelView_cpv_showOldColor, false);
        if (this.showOldColor && this.shape != 1) {
            throw new IllegalStateException("Color preview is only available in circle mode");
        }
        this.borderColor = a.getColor(C1545R.styleable.ColorPanelView_cpv_borderColor, DEFAULT_BORDER_COLOR);
        a.recycle();
        if (this.borderColor == DEFAULT_BORDER_COLOR) {
            TypedValue value = new TypedValue();
            TypedArray typedArray = context.obtainStyledAttributes(value.data, new int[]{android.R.attr.textColorSecondary});
            this.borderColor = typedArray.getColor(0, this.borderColor);
            typedArray.recycle();
        }
        this.borderWidthPx = DrawingUtils.dpToPx(context, 1.0f);
        this.borderPaint = new Paint();
        this.borderPaint.setAntiAlias(true);
        this.colorPaint = new Paint();
        this.colorPaint.setAntiAlias(true);
        if (this.showOldColor) {
            this.originalPaint = new Paint();
        }
        if (this.shape == 1) {
            Bitmap bitmap = ((BitmapDrawable) context.getResources().getDrawable(C1545R.drawable.cpv_alpha)).getBitmap();
            this.alphaPaint = new Paint();
            this.alphaPaint.setAntiAlias(true);
            BitmapShader shader = new BitmapShader(bitmap, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT);
            this.alphaPaint.setShader(shader);
        }
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        this.borderPaint.setColor(this.borderColor);
        this.colorPaint.setColor(this.color);
        if (this.shape == 0) {
            if (this.borderWidthPx > 0) {
                canvas.drawRect(this.drawingRect, this.borderPaint);
            }
            if (this.alphaPattern != null) {
                this.alphaPattern.draw(canvas);
            }
            canvas.drawRect(this.colorRect, this.colorPaint);
            return;
        }
        if (this.shape == 1) {
            int outerRadius = getMeasuredWidth() / 2;
            if (this.borderWidthPx > 0) {
                canvas.drawCircle(getMeasuredWidth() / 2, getMeasuredHeight() / 2, outerRadius, this.borderPaint);
            }
            if (Color.alpha(this.color) < 255) {
                canvas.drawCircle(getMeasuredWidth() / 2, getMeasuredHeight() / 2, outerRadius - this.borderWidthPx, this.alphaPaint);
            }
            if (this.showOldColor) {
                canvas.drawArc(this.centerRect, 90.0f, 180.0f, true, this.originalPaint);
                canvas.drawArc(this.centerRect, 270.0f, 180.0f, true, this.colorPaint);
            } else {
                canvas.drawCircle(getMeasuredWidth() / 2, getMeasuredHeight() / 2, outerRadius - this.borderWidthPx, this.colorPaint);
            }
        }
    }

    @Override // android.view.View
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        if (this.shape == 0) {
            int width = View.MeasureSpec.getSize(widthMeasureSpec);
            int height = View.MeasureSpec.getSize(heightMeasureSpec);
            setMeasuredDimension(width, height);
        } else if (this.shape == 1) {
            super.onMeasure(widthMeasureSpec, widthMeasureSpec);
            setMeasuredDimension(getMeasuredWidth(), getMeasuredWidth());
        } else {
            super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        }
    }

    @Override // android.view.View
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (this.shape == 0 || this.showOldColor) {
            this.drawingRect = new Rect();
            this.drawingRect.left = getPaddingLeft();
            this.drawingRect.right = w - getPaddingRight();
            this.drawingRect.top = getPaddingTop();
            this.drawingRect.bottom = h - getPaddingBottom();
            if (this.showOldColor) {
                setUpCenterRect();
            } else {
                setUpColorRect();
            }
        }
    }

    private void setUpCenterRect() {
        Rect dRect = this.drawingRect;
        int left = dRect.left + this.borderWidthPx;
        int top = dRect.top + this.borderWidthPx;
        int bottom = dRect.bottom - this.borderWidthPx;
        int right = dRect.right - this.borderWidthPx;
        this.centerRect = new RectF(left, top, right, bottom);
    }

    private void setUpColorRect() {
        Rect dRect = this.drawingRect;
        int left = dRect.left + this.borderWidthPx;
        int top = dRect.top + this.borderWidthPx;
        int bottom = dRect.bottom - this.borderWidthPx;
        int right = dRect.right - this.borderWidthPx;
        this.colorRect = new Rect(left, top, right, bottom);
        this.alphaPattern = new AlphaPatternDrawable(DrawingUtils.dpToPx(getContext(), 4.0f));
        this.alphaPattern.setBounds(Math.round(this.colorRect.left), Math.round(this.colorRect.top), Math.round(this.colorRect.right), Math.round(this.colorRect.bottom));
    }

    public int getColor() {
        return this.color;
    }

    public void setColor(int color) {
        this.color = color;
        invalidate();
    }

    public void setOriginalColor(int color) {
        if (this.originalPaint != null) {
            this.originalPaint.setColor(color);
        }
    }

    public int getBorderColor() {
        return this.borderColor;
    }

    public void setBorderColor(int color) {
        this.borderColor = color;
        invalidate();
    }

    public int getShape() {
        return this.shape;
    }

    public void setShape(int shape) {
        this.shape = shape;
        invalidate();
    }

    public void showHint() {
        int[] screenPos = new int[2];
        Rect displayFrame = new Rect();
        getLocationOnScreen(screenPos);
        getWindowVisibleDisplayFrame(displayFrame);
        Context context = getContext();
        int width = getWidth();
        int height = getHeight();
        int midy = screenPos[1] + (height / 2);
        int referenceX = screenPos[0] + (width / 2);
        if (ViewCompat.getLayoutDirection(this) == 0) {
            int screenWidth = context.getResources().getDisplayMetrics().widthPixels;
            referenceX = screenWidth - referenceX;
        }
        StringBuilder hint = new StringBuilder("#");
        if (Color.alpha(this.color) != 255) {
            hint.append(Integer.toHexString(this.color).toUpperCase(Locale.ENGLISH));
        } else {
            hint.append(String.format("%06X", Integer.valueOf(16777215 & this.color)).toUpperCase(Locale.ENGLISH));
        }
        Toast cheatSheet = Toast.makeText(context, hint.toString(), 0);
        if (midy >= displayFrame.height()) {
            cheatSheet.setGravity(81, 0, height);
        } else {
            cheatSheet.setGravity(8388661, referenceX, (screenPos[1] + height) - displayFrame.top);
        }
        cheatSheet.show();
    }
}
