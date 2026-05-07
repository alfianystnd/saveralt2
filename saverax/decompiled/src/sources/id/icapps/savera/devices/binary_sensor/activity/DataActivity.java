package id.icapps.savera.devices.binary_sensor.activity;

import android.R;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.widget.TextView;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import id.icapps.savera.activities.AbstractGBActivity;
import id.icapps.savera.service.devices.binary_sensor.BinarySensorSupport;

/* loaded from: classes8.dex */
public class DataActivity extends AbstractGBActivity {
    TextView countView;
    BroadcastReceiver stateReceiver = new BroadcastReceiver() { // from class: id.icapps.savera.devices.binary_sensor.activity.DataActivity.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            if (DataActivity.this.stateView == null || DataActivity.this.countView == null) {
                return;
            }
            boolean is_closed = intent.getBooleanExtra("EXTRA_SENSOR_CLOSED", false);
            int count = intent.getIntExtra("EXTRA_SENSOR_COUNT", -1);
            DataActivity.this.stateView.setText(is_closed ? "CLOSED" : "OPEN");
            DataActivity.this.stateView.setBackgroundResource(is_closed ? R.color.holo_green_light : R.color.holo_red_light);
            DataActivity.this.countView.setText("Count: " + count);
        }
    };
    TextView stateView;

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(id.icapps.savera.R.layout.activity_binary_sensor_data);
        this.stateView = (TextView) findViewById(id.icapps.savera.R.id.text_sensor_state);
        this.countView = (TextView) findViewById(id.icapps.savera.R.id.text_sensor_count);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onResume() {
        super.onResume();
        IntentFilter filter = new IntentFilter();
        filter.addAction(BinarySensorSupport.ACTION_SENSOR_STATE_CHANGED);
        LocalBroadcastManager.getInstance(getApplicationContext()).registerReceiver(this.stateReceiver, filter);
        LocalBroadcastManager.getInstance(getApplicationContext()).sendBroadcast(new Intent(BinarySensorSupport.ACTION_SENSOR_STATE_REQUEST));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onPause() {
        super.onPause();
        LocalBroadcastManager.getInstance(getApplicationContext()).unregisterReceiver(this.stateReceiver);
    }
}
