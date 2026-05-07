package id.icapps.savera.devices.watch9;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.NumberPicker;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import ch.qos.logback.core.spi.AbstractComponentTracker;
import id.icapps.savera.C1661R;
import id.icapps.savera.activities.AbstractGBActivity;
import id.icapps.savera.impl.GBDevice;

/* loaded from: classes6.dex */
public class Watch9CalibrationActivity extends AbstractGBActivity {
    private static final String STATE_DEVICE = "stateDevice";
    GBDevice device;
    Handler handler;
    Runnable holdCalibration;
    NumberPicker pickerHour;
    NumberPicker pickerMinute;
    NumberPicker pickerSecond;

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(C1661R.layout.activity_watch9_calibration);
        this.pickerHour = (NumberPicker) findViewById(C1661R.id.np_hour);
        this.pickerMinute = (NumberPicker) findViewById(C1661R.id.np_minute);
        this.pickerSecond = (NumberPicker) findViewById(C1661R.id.np_second);
        this.pickerHour.setMinValue(1);
        this.pickerHour.setMaxValue(12);
        this.pickerHour.setValue(12);
        this.pickerMinute.setMinValue(0);
        this.pickerMinute.setMaxValue(59);
        this.pickerMinute.setValue(0);
        this.pickerSecond.setMinValue(0);
        this.pickerSecond.setMaxValue(59);
        this.pickerSecond.setValue(0);
        this.handler = new Handler();
        this.holdCalibration = new Runnable() { // from class: id.icapps.savera.devices.watch9.Watch9CalibrationActivity.1
            @Override // java.lang.Runnable
            public void run() {
                LocalBroadcastManager.getInstance(Watch9CalibrationActivity.this.getApplicationContext()).sendBroadcast(new Intent(Watch9Constants.ACTION_CALIBRATION_HOLD));
                Watch9CalibrationActivity.this.handler.postDelayed(this, AbstractComponentTracker.LINGERING_TIMEOUT);
            }
        };
        Intent intent = getIntent();
        this.device = (GBDevice) intent.getParcelableExtra(GBDevice.EXTRA_DEVICE);
        if (this.device == null && savedInstanceState != null) {
            this.device = (GBDevice) savedInstanceState.getParcelable(STATE_DEVICE);
        }
        if (this.device == null) {
            finish();
        }
        final Button btCalibrate = (Button) findViewById(C1661R.id.watch9_bt_calibrate);
        btCalibrate.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.devices.watch9.Watch9CalibrationActivity.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                btCalibrate.setEnabled(false);
                Watch9CalibrationActivity.this.handler.removeCallbacks(Watch9CalibrationActivity.this.holdCalibration);
                Intent calibrationData = new Intent(Watch9Constants.ACTION_CALIBRATION_SEND);
                calibrationData.putExtra(Watch9Constants.VALUE_CALIBRATION_HOUR, Watch9CalibrationActivity.this.pickerHour.getValue());
                calibrationData.putExtra(Watch9Constants.VALUE_CALIBRATION_MINUTE, Watch9CalibrationActivity.this.pickerMinute.getValue());
                calibrationData.putExtra(Watch9Constants.VALUE_CALIBRATION_SECOND, Watch9CalibrationActivity.this.pickerSecond.getValue());
                LocalBroadcastManager.getInstance(Watch9CalibrationActivity.this.getApplicationContext()).sendBroadcast(calibrationData);
                Watch9CalibrationActivity.this.finish();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putParcelable(STATE_DEVICE, this.device);
    }

    @Override // android.app.Activity
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        this.device = (GBDevice) savedInstanceState.getParcelable(STATE_DEVICE);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onStart() {
        super.onStart();
        Intent calibration = new Intent(Watch9Constants.ACTION_CALIBRATION);
        calibration.putExtra("action.watch9.enable", true);
        LocalBroadcastManager.getInstance(getApplicationContext()).sendBroadcast(calibration);
        this.handler.postDelayed(this.holdCalibration, 1000L);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onStop() {
        super.onStop();
        Intent calibration = new Intent(Watch9Constants.ACTION_CALIBRATION);
        calibration.putExtra("action.watch9.enable", false);
        LocalBroadcastManager.getInstance(getApplicationContext()).sendBroadcast(calibration);
        this.handler.removeCallbacks(this.holdCalibration);
    }
}
