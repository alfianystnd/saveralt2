package id.icapps.savera.devices.idasen;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.widget.TextView;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import id.icapps.savera.C1661R;
import id.icapps.savera.activities.AbstractGBActivity;
import id.icapps.savera.activities.workouts.WorkoutValueFormatter;
import id.icapps.savera.model.ActivitySummaryEntries;
import id.icapps.savera.service.devices.idasen.IdasenDeviceSupport;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.util.Objects;

/* loaded from: classes15.dex */
public class IdasenControlActivity extends AbstractGBActivity {
    LocalBroadcastManager localBroadcastManager;
    public TextView mDeskHeight;
    public TextView mDeskSpeed;
    private final Logger logger = LoggerFactory.getLogger(getClass());
    private final BroadcastReceiver mReceiver = new BroadcastReceiver() { // from class: id.icapps.savera.devices.idasen.IdasenControlActivity.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if (((String) Objects.requireNonNull(action)).equals(IdasenConstants.ACTION_REALTIME_DESK_VALUES)) {
                WorkoutValueFormatter formatter = new WorkoutValueFormatter();
                float height = ((Float) intent.getSerializableExtra(IdasenConstants.EXTRA_DESK_HEIGHT)).floatValue();
                float speed = ((Float) intent.getSerializableExtra(IdasenConstants.EXTRA_DESK_SPEED)).floatValue();
                IdasenControlActivity.this.logger.debug("Received desk values: {} {}", Float.valueOf(speed), Float.valueOf(height));
                IdasenControlActivity.this.mDeskHeight.setText(formatter.formatValue(Float.valueOf(100.0f * height), ActivitySummaryEntries.UNIT_CM));
                IdasenControlActivity.this.mDeskSpeed.setText(formatter.formatValue(Float.valueOf(1000.0f * speed), "mm/s"));
            }
        }
    };

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(C1661R.layout.activity_idasen_control);
        this.localBroadcastManager = LocalBroadcastManager.getInstance(this);
        this.mDeskHeight = (TextView) findViewById(C1661R.id.idasen_desk_height);
        this.mDeskSpeed = (TextView) findViewById(C1661R.id.idasen_desk_speed);
        IntentFilter filterLocal = new IntentFilter();
        filterLocal.addAction(IdasenConstants.ACTION_REALTIME_DESK_VALUES);
        LocalBroadcastManager.getInstance(getApplicationContext()).registerReceiver(this.mReceiver, filterLocal);
        Intent intent = new Intent(IdasenDeviceSupport.COMMAND_GET_DESK_VALUES);
        sendLocalBroadcast(intent);
        View.OnTouchListener controlTouchListener = new View.OnTouchListener() { // from class: id.icapps.savera.devices.idasen.IdasenControlActivity.2
            @Override // android.view.View.OnTouchListener
            public boolean onTouch(View v, MotionEvent event) {
                Intent intent2 = null;
                if (event.getAction() == 0) {
                    if (v.getId() == C1661R.id.idasen_control_button_up) {
                        intent2 = new Intent(IdasenDeviceSupport.COMMAND_UP);
                    } else if (v.getId() == C1661R.id.idasen_control_button_down) {
                        intent2 = new Intent(IdasenDeviceSupport.COMMAND_DOWN);
                    } else if (v.getId() == C1661R.id.idasen_control_button_sit) {
                        intent2 = new Intent(IdasenDeviceSupport.COMMAND_SET_HEIGHT);
                        intent2.putExtra(IdasenDeviceSupport.TARGET_HEIGHT, IdasenDeviceSupport.TARGET_POS_SIT);
                    } else if (v.getId() == C1661R.id.idasen_control_button_stand) {
                        intent2 = new Intent(IdasenDeviceSupport.COMMAND_SET_HEIGHT);
                        intent2.putExtra(IdasenDeviceSupport.TARGET_HEIGHT, IdasenDeviceSupport.TARGET_POS_STAND);
                    } else if (v.getId() == C1661R.id.idasen_control_button_mid) {
                        intent2 = new Intent(IdasenDeviceSupport.COMMAND_SET_HEIGHT);
                        intent2.putExtra(IdasenDeviceSupport.TARGET_HEIGHT, IdasenDeviceSupport.TARGET_POS_MID);
                    }
                    IdasenControlActivity.this.sendLocalBroadcast(intent2);
                    return true;
                }
                return false;
            }
        };
        findViewById(C1661R.id.idasen_control_button_up).setOnTouchListener(controlTouchListener);
        findViewById(C1661R.id.idasen_control_button_down).setOnTouchListener(controlTouchListener);
        findViewById(C1661R.id.idasen_control_button_sit).setOnTouchListener(controlTouchListener);
        findViewById(C1661R.id.idasen_control_button_mid).setOnTouchListener(controlTouchListener);
        findViewById(C1661R.id.idasen_control_button_stand).setOnTouchListener(controlTouchListener);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void sendLocalBroadcast(Intent intent) {
        this.localBroadcastManager.sendBroadcast(intent);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        super.onDestroy();
        this.localBroadcastManager.unregisterReceiver(this.mReceiver);
    }
}
