package id.icapps.savera.devices.withingssteelhr;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import androidx.core.internal.view.SupportMenu;
import id.icapps.savera.C1661R;

/* loaded from: classes10.dex */
public class RotaryControl extends View {
    private double angle;
    private Path circlePath;
    private int controlCenterX;
    private int controlCenterY;
    private int controlPointColor;
    private Paint controlPointPaint;
    private int controlPointSize;
    private int controlPointX;
    private int controlPointY;
    private int controlRadius;
    private boolean isControlPointSelected;
    private int lineColor;
    private int lineThickness;
    private int padding;
    private Paint paint;
    private RotationListener rotationListener;
    private double startAngle;

    /* loaded from: classes10.dex */
    public interface RotationListener {
        void onRotation(short s);
    }

    public RotaryControl(Context context) {
        this(context, null);
    }

    public RotaryControl(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public RotaryControl(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        this.isControlPointSelected = false;
        this.paint = new Paint();
        this.controlPointPaint = new Paint();
        init(context, attrs, defStyleAttr);
    }

    private void init(Context context, AttributeSet attrs, int defStyleAttr) {
        TypedArray a = context.obtainStyledAttributes(attrs, C1661R.styleable.RotaryControl, defStyleAttr, 0);
        this.startAngle = a.getFloat(C1661R.styleable.RotaryControl_start_angle, 1.5707964f);
        this.angle = this.startAngle;
        this.controlPointSize = a.getDimensionPixelSize(C1661R.styleable.RotaryControl_controlpoint_size, 50);
        this.controlPointColor = a.getColor(C1661R.styleable.RotaryControl_controlpoint_color, -7829368);
        this.lineThickness = a.getDimensionPixelSize(C1661R.styleable.RotaryControl_line_thickness, 20);
        this.lineColor = a.getColor(C1661R.styleable.RotaryControl_line_color, SupportMenu.CATEGORY_MASK);
        calculateAndSetPadding();
        a.recycle();
    }

    private void calculateAndSetPadding() {
        int totalPadding = getPaddingLeft() + getPaddingRight() + getPaddingBottom() + getPaddingTop() + getPaddingEnd() + getPaddingStart();
        this.padding = totalPadding / 6;
    }

    @Override // android.view.View
    protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        int smallerDim = width > height ? height : width;
        int largestCenteredSquareLeft = (width - smallerDim) / 2;
        int largestCenteredSquareTop = (height - smallerDim) / 2;
        int largestCenteredSquareRight = largestCenteredSquareLeft + smallerDim;
        int largestCenteredSquareBottom = largestCenteredSquareTop + smallerDim;
        this.controlCenterX = (largestCenteredSquareRight / 2) + ((width - largestCenteredSquareRight) / 2);
        this.controlCenterY = (largestCenteredSquareBottom / 2) + ((height - largestCenteredSquareBottom) / 2);
        this.controlRadius = ((smallerDim / 2) - (this.lineThickness / 2)) - this.padding;
        super.onSizeChanged(width, height, oldWidth, oldHeight);
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        drawRotationCircle(canvas);
        drawControlPoint(canvas);
    }

    private void drawControlPoint(Canvas canvas) {
        this.controlPointX = (int) (this.controlCenterX + (this.controlRadius * Math.cos(this.angle)));
        this.controlPointY = (int) (this.controlCenterY - (this.controlRadius * Math.sin(this.angle)));
        this.controlPointPaint.setColor(this.controlPointColor);
        this.controlPointPaint.setStyle(Paint.Style.FILL);
        this.controlPointPaint.setAlpha(128);
        Path controlPointPath = new Path();
        controlPointPath.addCircle(this.controlPointX, this.controlPointY, this.controlPointSize, Path.Direction.CW);
        canvas.drawPath(controlPointPath, this.controlPointPaint);
    }

    private void drawRotationCircle(Canvas canvas) {
        DashPathEffect dashPath = new DashPathEffect(new float[]{8.0f, 22.0f}, 1.0f);
        this.paint.setPathEffect(dashPath);
        this.paint.setStyle(Paint.Style.STROKE);
        this.paint.setStrokeWidth(this.lineThickness);
        this.paint.setAntiAlias(true);
        this.paint.setColor(this.lineColor);
        this.circlePath = new Path();
        this.circlePath.addCircle(this.controlCenterX, this.controlCenterY, this.controlRadius, Path.Direction.CW);
        canvas.drawPath(this.circlePath, this.paint);
    }

    private void updateRotationPosition(double touchX, double touchY) {
        double distanceX = touchX - this.controlCenterX;
        double distanceY = this.controlCenterY - touchY;
        double c = Math.sqrt(Math.pow(distanceX, 2.0d) + Math.pow(distanceY, 2.0d));
        double currentAngle = Math.acos(distanceX / c);
        if (distanceY < 0.0d) {
            currentAngle = -currentAngle;
        }
        int movementAmount = (int) ((currentAngle - this.angle) * 100.0d);
        if (movementAmount != 0) {
            if (Math.abs(movementAmount) > 15) {
                movementAmount /= movementAmount;
            }
            this.rotationListener.onRotation((short) (-movementAmount));
        }
        this.angle = currentAngle;
    }

    public void setRotationListener(RotationListener listener) {
        this.rotationListener = listener;
    }

    public void reset() {
        this.angle = this.startAngle;
        invalidate();
    }

    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent ev) {
        switch (ev.getAction()) {
            case 0:
                double x = ev.getX();
                double y = ev.getY();
                if (x < this.controlPointX + this.controlPointSize && x > this.controlPointX - this.controlPointSize && y < this.controlPointY + this.controlPointSize && y > this.controlPointY - this.controlPointSize) {
                    getParent().requestDisallowInterceptTouchEvent(true);
                    this.isControlPointSelected = true;
                    updateRotationPosition(x, y);
                    break;
                }
                break;
            case 1:
                getParent().requestDisallowInterceptTouchEvent(false);
                this.isControlPointSelected = false;
                break;
            case 2:
                if (this.isControlPointSelected) {
                    updateRotationPosition(ev.getX(), ev.getY());
                    break;
                }
                break;
        }
        invalidate();
        return true;
    }
}
