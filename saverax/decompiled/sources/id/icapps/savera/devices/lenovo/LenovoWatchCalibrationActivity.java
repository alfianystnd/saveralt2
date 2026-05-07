package id.icapps.savera.devices.lenovo;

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

/* loaded from: classes14.dex */
public class LenovoWatchCalibrationActivity extends AbstractGBActivity {
    private static final String STATE_DEVICE = "stateDevice";
    private GBDevice device;
    private Handler handler;
    private Runnable holdCalibration;
    private NumberPicker pickerHour;
    private NumberPicker pickerMinute;
    private NumberPicker pickerSecond;

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(C1661R.layout.activity_watchxplus_calibration);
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
        this.holdCalibration = new Runnable() { // from class: id.icapps.savera.devices.lenovo.LenovoWatchCalibrationActivity.1
            @Override // java.lang.Runnable
            public void run() {
                LocalBroadcastManager.getInstance(LenovoWatchCalibrationActivity.this.getApplicationContext()).sendBroadcast(new Intent(LenovoWatchConstants.ACTION_CALIBRATION_HOLD));
                LenovoWatchCalibrationActivity.this.handler.postDelayed(this, AbstractComponentTracker.LINGERING_TIMEOUT);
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
        btCalibrate.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.devices.lenovo.LenovoWatchCalibrationActivity.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                btCalibrate.setEnabled(false);
                LenovoWatchCalibrationActivity.this.handler.removeCallbacks(LenovoWatchCalibrationActivity.this.holdCalibration);
                Intent calibrationData = new Intent(LenovoWatchConstants.ACTION_CALIBRATION_SEND);
                calibrationData.putExtra(LenovoWatchConstants.VALUE_CALIBRATION_HOUR, LenovoWatchCalibrationActivity.this.pickerHour.getValue());
                calibrationData.putExtra(LenovoWatchConstants.VALUE_CALIBRATION_MINUTE, LenovoWatchCalibrationActivity.this.pickerMinute.getValue());
                calibrationData.putExtra(LenovoWatchConstants.VALUE_CALIBRATION_SECOND, LenovoWatchCalibrationActivity.this.pickerSecond.getValue());
                LocalBroadcastManager.getInstance(LenovoWatchCalibrationActivity.this.getApplicationContext()).sendBroadcast(calibrationData);
                LenovoWatchCalibrationActivity.this.finish();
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
        Intent calibration = new Intent(LenovoWatchConstants.ACTION_CALIBRATION);
        calibration.putExtra("action.watch9.enable", true);
        LocalBroadcastManager.getInstance(getApplicationContext()).sendBroadcast(calibration);
        this.handler.postDelayed(this.holdCalibration, 1000L);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onStop() {
        super.onStop();
        Intent calibration = new Intent(LenovoWatchConstants.ACTION_CALIBRATION);
        calibration.putExtra("action.watch9.enable", false);
        LocalBroadcastManager.getInstance(getApplicationContext()).sendBroadcast(calibration);
        this.handler.removeCallbacks(this.holdCalibration);
    }
}
