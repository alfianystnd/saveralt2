package id.icapps.savera.devices.qhybrid;

import android.R;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.SpinnerAdapter;
import android.widget.Toast;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.AbstractGBActivity;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.DeviceType;
import id.icapps.savera.service.devices.qhybrid.QHybridSupport;
import java.util.Iterator;
import java.util.List;

/* loaded from: classes13.dex */
public class CalibrationActivity extends AbstractGBActivity {
    LocalBroadcastManager localBroadcastManager;
    HAND selectedHand = HAND.MINUTE;

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes13.dex */
    public enum HAND {
        MINUTE,
        HOUR,
        SUB;

        public String getDisplayName() {
            return name().substring(0, 1).toUpperCase() + name().substring(1).toLowerCase();
        }

        public String getVariableName() {
            return name();
        }

        @Override // java.lang.Enum
        public String toString() {
            return getDisplayName();
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes13.dex */
    public enum MOVE_BUTTON {
        CLOCKWISE_ONE(C1661R.id.qhybrid_calibration_clockwise_1, 1),
        CLOCKWISE_TEN(C1661R.id.qhybrid_calibration_clockwise_10, 10),
        CLOCKWISE_HUNRED(C1661R.id.qhybrid_calibration_clockwise_100, 100),
        COUNTER_CLOCKWISE_ONE(C1661R.id.qhybrid_calibration_counter_clockwise_1, -1),
        COUNTER_CLOCKWISE_TEN(C1661R.id.qhybrid_calibration_counter_clockwise_10, -10),
        COUNTER_CLOCKWISE_HUNRED(C1661R.id.qhybrid_calibration_counter_clockwise_100, -100);

        int distance;
        int layoutId;

        MOVE_BUTTON(int layoutId, int distance) {
            this.layoutId = layoutId;
            this.distance = distance;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(C1661R.layout.activity_qhybrid_calibration);
        List<GBDevice> devices = GBApplication.app().getDeviceManager().getSelectedDevices();
        boolean atLeastOneConnected = false;
        Iterator<GBDevice> it = devices.iterator();
        while (true) {
            if (!it.hasNext()) {
                break;
            }
            GBDevice device = it.next();
            if (device.getType() == DeviceType.FOSSILQHYBRID) {
                atLeastOneConnected = true;
                break;
            }
        }
        if (!atLeastOneConnected) {
            Toast.makeText(this, C1661R.string.watch_not_connected, 1).show();
            finish();
        } else {
            this.localBroadcastManager = LocalBroadcastManager.getInstance(this);
            this.localBroadcastManager.sendBroadcast(new Intent(QHybridSupport.QHYBRID_COMMAND_CONTROL));
            initViews();
        }
    }

    private void initViews() {
        Spinner handSpinner = (Spinner) findViewById(C1661R.id.qhybrid_calibration_hand_spinner);
        handSpinner.setAdapter((SpinnerAdapter) new ArrayAdapter(this, R.layout.simple_spinner_dropdown_item, HAND.values()));
        handSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() { // from class: id.icapps.savera.devices.qhybrid.CalibrationActivity.1
            @Override // android.widget.AdapterView.OnItemSelectedListener
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id2) {
                CalibrationActivity.this.selectedHand = (HAND) parent.getSelectedItem();
            }

            @Override // android.widget.AdapterView.OnItemSelectedListener
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
        for (final MOVE_BUTTON buttonDeclaration : MOVE_BUTTON.values()) {
            Button button = (Button) findViewById(buttonDeclaration.layoutId);
            button.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.devices.qhybrid.CalibrationActivity.2
                @Override // android.view.View.OnClickListener
                public void onClick(View v) {
                    Intent intent = new Intent(QHybridSupport.QHYBRID_COMMAND_MOVE);
                    intent.putExtra("EXTRA_DISTANCE_" + CalibrationActivity.this.selectedHand.getVariableName(), (short) buttonDeclaration.distance);
                    CalibrationActivity.this.localBroadcastManager.sendBroadcast(intent);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onPause() {
        super.onPause();
        finish();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        super.onDestroy();
        if (this.localBroadcastManager != null) {
            this.localBroadcastManager.sendBroadcast(new Intent(QHybridSupport.QHYBRID_COMMAND_SAVE_CALIBRATION));
            this.localBroadcastManager.sendBroadcast(new Intent(QHybridSupport.QHYBRID_COMMAND_UNCONTROL));
        }
    }
}
