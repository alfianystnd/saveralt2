package id.icapps.savera.devices.withingssteelhr;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.AbstractGBActivity;
import id.icapps.savera.devices.withingssteelhr.RotaryControl;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.DeviceType;
import id.icapps.savera.service.devices.withingssteelhr.WithingsSteelHRDeviceSupport;
import java.util.Iterator;
import java.util.List;

/* loaded from: classes10.dex */
public class WithingsCalibrationActivity extends AbstractGBActivity {
    private GBDevice device;
    private LocalBroadcastManager localBroadcastManager;
    private Button nextButton;
    private Button okButton;
    private Button previousButton;
    private final String[] calibrationAdvices = new String[3];
    private final Hands[] hands = {Hands.HOURS, Hands.MINUTES, Hands.ACTIVITY_TARGET};
    private short handIndex = 0;

    static /* synthetic */ short access$108(WithingsCalibrationActivity x0) {
        short s = x0.handIndex;
        x0.handIndex = (short) (s + 1);
        return s;
    }

    static /* synthetic */ short access$110(WithingsCalibrationActivity x0) {
        short s = x0.handIndex;
        x0.handIndex = (short) (s - 1);
        return s;
    }

    /* loaded from: classes10.dex */
    enum Hands {
        HOURS(1),
        MINUTES(0),
        ACTIVITY_TARGET(2);

        private final short code;

        Hands(short code) {
            this.code = code;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(C1661R.layout.activity_withings_calibration);
        List<GBDevice> devices = GBApplication.app().getDeviceManager().getSelectedDevices();
        Iterator<GBDevice> it = devices.iterator();
        while (true) {
            if (!it.hasNext()) {
                break;
            }
            GBDevice device = it.next();
            if (device.getType() == DeviceType.WITHINGS_STEEL_HR) {
                this.device = device;
                break;
            }
        }
        if (this.device == null) {
            Toast.makeText(this, C1661R.string.watch_not_connected, 1).show();
            finish();
        } else {
            initView();
            this.localBroadcastManager = LocalBroadcastManager.getInstance(this);
            this.localBroadcastManager.sendBroadcast(new Intent(WithingsSteelHRDeviceSupport.START_HANDS_CALIBRATION_CMD));
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        super.onDestroy();
        if (this.localBroadcastManager != null) {
            this.localBroadcastManager.sendBroadcast(new Intent(WithingsSteelHRDeviceSupport.STOP_HANDS_CALIBRATION_CMD));
        }
    }

    private void initView() {
        this.calibrationAdvices[0] = getString(C1661R.string.withings_calibration_text_hours);
        this.calibrationAdvices[1] = getString(C1661R.string.withings_calibration_text_minutes);
        this.calibrationAdvices[2] = getString(C1661R.string.withings_calibration_text_activity_target);
        final RotaryControl rotaryControl = (RotaryControl) findViewById(C1661R.id.rotary_control);
        rotaryControl.setRotationListener(new RotaryControl.RotationListener() { // from class: id.icapps.savera.devices.withingssteelhr.WithingsCalibrationActivity.1
            @Override // id.icapps.savera.devices.withingssteelhr.RotaryControl.RotationListener
            public void onRotation(short movementAmount) {
                Intent calibration = new Intent(WithingsSteelHRDeviceSupport.HANDS_CALIBRATION_CMD);
                calibration.putExtra("hand", WithingsCalibrationActivity.this.hands[WithingsCalibrationActivity.this.handIndex].code);
                calibration.putExtra("movementAmount", movementAmount);
                WithingsCalibrationActivity.this.localBroadcastManager.sendBroadcast(calibration);
            }
        });
        final TextView textView = (TextView) findViewById(C1661R.id.withings_calibration_textview);
        textView.setText(this.calibrationAdvices[0]);
        this.previousButton = (Button) findViewById(C1661R.id.withings_calibration_button_previous);
        this.previousButton.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.devices.withingssteelhr.WithingsCalibrationActivity.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                WithingsCalibrationActivity.access$110(WithingsCalibrationActivity.this);
                WithingsCalibrationActivity.this.enableButtons();
                textView.setText(WithingsCalibrationActivity.this.calibrationAdvices[WithingsCalibrationActivity.this.handIndex]);
                rotaryControl.reset();
            }
        });
        this.nextButton = (Button) findViewById(C1661R.id.withings_calibration_button_next);
        this.nextButton.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.devices.withingssteelhr.WithingsCalibrationActivity.3
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                WithingsCalibrationActivity.access$108(WithingsCalibrationActivity.this);
                WithingsCalibrationActivity.this.enableButtons();
                textView.setText(WithingsCalibrationActivity.this.calibrationAdvices[WithingsCalibrationActivity.this.handIndex]);
                rotaryControl.reset();
            }
        });
        this.okButton = (Button) findViewById(C1661R.id.withings_calibration_button_ok);
        this.okButton.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.devices.withingssteelhr.WithingsCalibrationActivity.4
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                WithingsCalibrationActivity.this.finish();
            }
        });
        enableButtons();
    }

    @Override // android.app.Activity
    public boolean onOptionsItemSelected(MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == 16908332) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void enableButtons() {
        this.nextButton.setEnabled(this.handIndex < 2);
        this.previousButton.setEnabled(this.handIndex > 0);
        this.okButton.setEnabled(this.handIndex == 2);
    }
}
