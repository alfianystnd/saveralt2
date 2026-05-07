package id.icapps.savera.devices.qhybrid;

import android.content.Context;
import android.content.DialogInterface;
import android.content.pm.PackageInfo;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import androidx.appcompat.app.AlertDialog;
import androidx.core.view.ViewCompat;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import id.icapps.savera.service.devices.qhybrid.requests.misfit.PlayNotificationRequest;

/* loaded from: classes13.dex */
public class TimePicker extends MaterialAlertDialogBuilder {
    int controlledHand;
    AlertDialog dialog;
    OnFinishListener finishListener;
    int handRadius;
    OnHandsSetListener handsListener;
    int height;
    Bitmap pickerBitmap;
    Canvas pickerCanvas;
    ImageView pickerView;
    int radius;
    int radius1;
    int radius2;
    int radius3;
    NotificationConfiguration settings;
    OnVibrationSetListener vibrationListener;
    int width;

    /* loaded from: classes13.dex */
    interface OnFinishListener {
        void onFinish(boolean z, NotificationConfiguration notificationConfiguration);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes13.dex */
    public interface OnHandsSetListener {
        void onHandsSet(NotificationConfiguration notificationConfiguration);
    }

    /* loaded from: classes13.dex */
    interface OnVibrationSetListener {
        void onVibrationSet(NotificationConfiguration notificationConfiguration);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public TimePicker(Context context, PackageInfo info) {
        super(context);
        this.controlledHand = 0;
        this.settings = new NotificationConfiguration(info.packageName, context.getApplicationContext().getPackageManager().getApplicationLabel(info.applicationInfo).toString());
        initGraphics(context);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public TimePicker(Context context, NotificationConfiguration config) {
        super(context);
        this.controlledHand = 0;
        this.settings = config;
        initGraphics(context);
    }

    private void initGraphics(Context context) {
        int w = (int) (((WindowManager) context.getApplicationContext().getSystemService("window")).getDefaultDisplay().getWidth() * 0.8d);
        this.height = w;
        this.width = w;
        this.radius = (int) (w * 0.06d);
        this.radius1 = 0;
        this.radius2 = (int) (this.radius * 2.3d);
        this.radius3 = (int) (this.radius2 * 2.15d);
        int offset = (int) (w * 0.1d);
        this.radius1 += offset;
        this.radius2 += offset;
        this.radius3 += offset;
        this.pickerView = new ImageView(context);
        this.pickerBitmap = Bitmap.createBitmap(this.width, this.height, Bitmap.Config.ARGB_8888);
        this.pickerCanvas = new Canvas(this.pickerBitmap);
        drawClock();
        LinearLayout linearLayout = new LinearLayout(context);
        linearLayout.setOrientation(1);
        linearLayout.addView(this.pickerView);
        CheckBox box = new CheckBox(context);
        box.setText("Respect silent mode");
        box.setChecked(this.settings.getRespectSilentMode());
        box.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: id.icapps.savera.devices.qhybrid.TimePicker.1
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                TimePicker.this.settings.setRespectSilentMode(b);
            }
        });
        linearLayout.addView(box);
        RadioGroup group = new RadioGroup(context);
        for (PlayNotificationRequest.VibrationType vibe : PlayNotificationRequest.VibrationType.values()) {
            RadioButton button = new RadioButton(context);
            button.setText(vibe.toString());
            button.setId(vibe.getValue());
            group.addView(button);
        }
        group.check(this.settings.getVibration().getValue());
        group.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() { // from class: id.icapps.savera.devices.qhybrid.TimePicker.2
            @Override // android.widget.RadioGroup.OnCheckedChangeListener
            public void onCheckedChanged(RadioGroup radioGroup, int i) {
                TimePicker.this.settings.setVibration(PlayNotificationRequest.VibrationType.fromValue((byte) i));
                if (TimePicker.this.vibrationListener != null) {
                    TimePicker.this.vibrationListener.onVibrationSet(TimePicker.this.settings);
                }
            }
        });
        ScrollView scrollView = new ScrollView(context);
        scrollView.addView(group);
        linearLayout.addView(scrollView);
        setView((View) linearLayout);
        setNegativeButton("cancel", (DialogInterface.OnClickListener) null);
        setPositiveButton("ok", new DialogInterface.OnClickListener() { // from class: id.icapps.savera.devices.qhybrid.TimePicker.3
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                if (TimePicker.this.finishListener == null) {
                    return;
                }
                TimePicker.this.finishListener.onFinish(true, TimePicker.this.settings);
            }
        });
        setOnCancelListener(new DialogInterface.OnCancelListener() { // from class: id.icapps.savera.devices.qhybrid.TimePicker.4
            @Override // android.content.DialogInterface.OnCancelListener
            public void onCancel(DialogInterface dialogInterface) {
                if (TimePicker.this.finishListener == null) {
                    return;
                }
                TimePicker.this.finishListener.onFinish(false, TimePicker.this.settings);
            }
        });
        setOnDismissListener(new DialogInterface.OnDismissListener() { // from class: id.icapps.savera.devices.qhybrid.TimePicker.5
            @Override // android.content.DialogInterface.OnDismissListener
            public void onDismiss(DialogInterface dialogInterface) {
                if (TimePicker.this.finishListener == null) {
                    return;
                }
                TimePicker.this.finishListener.onFinish(false, TimePicker.this.settings);
            }
        });
        this.dialog = show();
        this.pickerView.setOnTouchListener(new View.OnTouchListener() { // from class: id.icapps.savera.devices.qhybrid.TimePicker.6
            @Override // android.view.View.OnTouchListener
            public boolean onTouch(View view, MotionEvent motionEvent) {
                TimePicker.this.handleTouch(TimePicker.this.dialog, motionEvent);
                return true;
            }
        });
    }

    public NotificationConfiguration getSettings() {
        return this.settings;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleTouch(AlertDialog dialog, MotionEvent event) {
        double degree;
        int centerX = this.width / 2;
        int centerY = this.height / 2;
        int difX = centerX - ((int) event.getX());
        int difY = ((int) event.getY()) - centerY;
        int dist = (int) Math.sqrt((Math.abs(difX) * Math.abs(difX)) + (Math.abs(difY) * Math.abs(difY)));
        switch (event.getAction()) {
            case 0:
                int radiusHalf = this.radius;
                if (dist < this.radius1 + radiusHalf && dist > this.radius1 - radiusHalf) {
                    Log.d("Settings", "hit sub");
                    this.handRadius = (int) ((this.height / 2.0f) - this.radius1);
                    this.controlledHand = 3;
                    break;
                } else if (dist < this.radius2 + radiusHalf && dist > this.radius2 - radiusHalf) {
                    Log.d("Settings", "hit hour");
                    this.controlledHand = 1;
                    this.handRadius = (int) ((this.height / 2.0f) - this.radius2);
                    break;
                } else if (dist < this.radius3 + radiusHalf && dist > this.radius3 - radiusHalf) {
                    Log.d("Settings", "hit minute");
                    this.controlledHand = 2;
                    this.handRadius = (int) ((this.height / 2.0f) - this.radius3);
                    break;
                } else {
                    Log.d("Settings", "hit nothing");
                    break;
                }
                break;
            case 1:
                dialog.getButton(-1).setClickable(true);
                dialog.getButton(-1).setAlpha(1.0f);
                if (this.handsListener != null) {
                    this.handsListener.onHandsSet(this.settings);
                    break;
                }
                break;
            case 2:
                if (this.controlledHand != 0) {
                    if (difY == 0) {
                        degree = difX < 0 ? 90 : 270;
                    } else {
                        degree = Math.toDegrees(Math.atan(difX / difY));
                    }
                    if (difY > 0) {
                        degree += 180.0d;
                    }
                    if (degree < 0.0d) {
                        degree += 360.0d;
                    }
                    switch (this.controlledHand) {
                        case 1:
                            this.settings.setHour((short) (((((int) (15.0d + degree)) / 30) * 30) % 360));
                            break;
                        case 2:
                            this.settings.setMin((short) (((((int) (15.0d + degree)) / 30) * 30) % 360));
                            break;
                    }
                } else {
                    return;
                }
        }
        drawClock();
    }

    private void drawClock() {
        int textShiftY;
        Paint white = new Paint();
        white.setColor(-1);
        white.setStyle(Paint.Style.FILL);
        this.pickerCanvas.drawCircle(this.width / 2, this.width / 2, this.width / 2, white);
        Paint paint = new Paint();
        paint.setStyle(Paint.Style.FILL_AND_STROKE);
        paint.setColor(-16776961);
        Paint text = new Paint();
        text.setStyle(Paint.Style.FILL);
        text.setTextSize(this.radius * 1.5f);
        text.setColor(ViewCompat.MEASURED_STATE_MASK);
        text.setTextAlign(Paint.Align.CENTER);
        int textShiftY2 = (int) ((text.descent() + text.ascent()) / 2.0f);
        Paint linePaint = new Paint();
        linePaint.setStrokeWidth(10.0f);
        linePaint.setStyle(Paint.Style.FILL_AND_STROKE);
        linePaint.setColor(ViewCompat.MEASURED_STATE_MASK);
        if (this.settings.getMin() == -1) {
            textShiftY = textShiftY2;
        } else {
            paint.setAlpha(255);
            float x = (float) ((this.width / 2.0f) + (Math.sin(Math.toRadians(this.settings.getMin())) * this.radius3));
            float y = (float) ((this.height / 2.0f) - (Math.cos(Math.toRadians(this.settings.getMin())) * this.radius3));
            linePaint.setAlpha(255);
            this.pickerCanvas.drawLine(this.width / 2, this.height / 2, x, y, linePaint);
            this.pickerCanvas.drawCircle(x, y, this.radius, paint);
            textShiftY = textShiftY2;
            this.pickerCanvas.drawText(String.valueOf(this.settings.getMin() / 6), x, y - textShiftY, text);
        }
        if (this.settings.getHour() != -1) {
            paint.setAlpha(255);
            float x2 = (float) ((this.width / 2.0f) + (Math.sin(Math.toRadians(this.settings.getHour())) * this.radius2));
            float y2 = (float) ((this.height / 2.0f) - (Math.cos(Math.toRadians(this.settings.getHour())) * this.radius2));
            linePaint.setAlpha(255);
            int textShiftY3 = textShiftY;
            this.pickerCanvas.drawLine(this.width / 2, this.height / 2, x2, y2, linePaint);
            this.pickerCanvas.drawCircle(x2, y2, this.radius, paint);
            this.pickerCanvas.drawText(this.settings.getHour() == 0 ? "12" : String.valueOf(this.settings.getHour() / 30), x2, y2 - textShiftY3, text);
        }
        Paint paint2 = new Paint();
        paint2.setColor(ViewCompat.MEASURED_STATE_MASK);
        paint2.setStyle(Paint.Style.FILL_AND_STROKE);
        this.pickerCanvas.drawCircle(this.width / 2, this.height / 2, 5.0f, paint2);
        this.pickerView.setImageBitmap(this.pickerBitmap);
    }
}
