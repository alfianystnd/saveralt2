package id.icapps.savera.devices.supercars;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.View;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;

/* loaded from: classes5.dex */
public class JoystickView extends SurfaceView implements SurfaceHolder.Callback, View.OnTouchListener {
    private float baseRadius;
    private float centerX;
    private float centerY;
    private float hatRadius;
    private JoystickListener joystickCallback;
    private final int ratio;

    /* loaded from: classes5.dex */
    public interface JoystickListener {
        void onJoystickMoved(float f, float f2, int i);
    }

    private void setupDimensions() {
        this.centerX = getWidth() / 2;
        this.centerY = getHeight() / 2;
        this.baseRadius = Math.min(getWidth(), getHeight()) / 3;
        this.hatRadius = Math.min(getWidth(), getHeight()) / 5;
    }

    /* JADX WARN: Multi-variable type inference failed */
    public JoystickView(Context context) {
        super(context);
        this.ratio = 5;
        getHolder().addCallback(this);
        setOnTouchListener(this);
        if (context instanceof JoystickListener) {
            this.joystickCallback = (JoystickListener) context;
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    public JoystickView(Context context, AttributeSet attributes, int style) {
        super(context, attributes, style);
        this.ratio = 5;
        getHolder().addCallback(this);
        setOnTouchListener(this);
        if (context instanceof JoystickListener) {
            this.joystickCallback = (JoystickListener) context;
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    public JoystickView(Context context, AttributeSet attributes) {
        super(context, attributes);
        this.ratio = 5;
        getHolder().addCallback(this);
        setOnTouchListener(this);
        if (context instanceof JoystickListener) {
            this.joystickCallback = (JoystickListener) context;
        }
    }

    private void drawJoystick(float newX, float newY) {
        if (getHolder().getSurface().isValid()) {
            Canvas myCanvas = getHolder().lockCanvas();
            Paint colors = new Paint();
            myCanvas.drawColor(GBApplication.getWindowBackgroundColor(getContext()));
            float hypotenuse = (float) Math.sqrt(Math.pow(newX - this.centerX, 2.0d) + Math.pow(newY - this.centerY, 2.0d));
            float sin = (newY - this.centerY) / hypotenuse;
            float cos = (newX - this.centerX) / hypotenuse;
            colors.setColor(getResources().getColor(C1661R.color.primarydark_light));
            myCanvas.drawCircle(this.centerX, this.centerY, this.baseRadius, colors);
            colors.setColor(getResources().getColor(C1661R.color.chart_deep_sleep_light));
            myCanvas.drawCircle(newX - (((cos * hypotenuse) * (5.0f / this.baseRadius)) * 30.0f), newY - (((sin * hypotenuse) * (5.0f / this.baseRadius)) * 30.0f), 100.0f, colors);
            colors.setColor(getResources().getColor(C1661R.color.accent));
            myCanvas.drawCircle(newX, newY, this.hatRadius, colors);
            getHolder().unlockCanvasAndPost(myCanvas);
        }
    }

    @Override // android.view.SurfaceHolder.Callback
    public void surfaceCreated(SurfaceHolder holder) {
        setupDimensions();
        drawJoystick(this.centerX, this.centerY);
    }

    @Override // android.view.SurfaceHolder.Callback
    public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {
    }

    @Override // android.view.SurfaceHolder.Callback
    public void surfaceDestroyed(SurfaceHolder holder) {
    }

    @Override // android.view.View.OnTouchListener
    public boolean onTouch(View v, MotionEvent e) {
        if (v.equals(this)) {
            if (e.getAction() != 1) {
                float displacement = (float) Math.sqrt(Math.pow(e.getX() - this.centerX, 2.0d) + Math.pow(e.getY() - this.centerY, 2.0d));
                if (displacement < this.baseRadius) {
                    drawJoystick(e.getX(), e.getY());
                    this.joystickCallback.onJoystickMoved((e.getX() - this.centerX) / this.baseRadius, (e.getY() - this.centerY) / this.baseRadius, getId());
                } else {
                    float ratio = this.baseRadius / displacement;
                    float constrainedX = this.centerX + ((e.getX() - this.centerX) * ratio);
                    float constrainedY = this.centerY + ((e.getY() - this.centerY) * ratio);
                    drawJoystick(constrainedX, constrainedY);
                    this.joystickCallback.onJoystickMoved((constrainedX - this.centerX) / this.baseRadius, (constrainedY - this.centerY) / this.baseRadius, getId());
                }
            } else if (e.getAction() == 1) {
                drawJoystick(this.centerX, this.centerY);
                this.joystickCallback.onJoystickMoved(0.0f, 0.0f, getId());
            } else {
                drawJoystick(this.centerX, this.centerY);
            }
        }
        return true;
    }
}
