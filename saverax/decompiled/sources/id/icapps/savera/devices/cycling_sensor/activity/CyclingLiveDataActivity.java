package id.icapps.savera.devices.cycling_sensor.activity;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.AbstractGBActivity;
import id.icapps.savera.activities.SettingsActivity;
import id.icapps.savera.entities.CyclingSample;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.DeviceService;
import id.icapps.savera.model.DeviceType;
import id.icapps.savera.service.btle.BLEScanService;
import id.icapps.savera.util.C2505GB;
import java.util.List;

/* loaded from: classes9.dex */
public class CyclingLiveDataActivity extends AbstractGBActivity {
    private static final String PREFS_KEY_TRIP_START = "CYCLING_TRIP_START";
    private GBDevice selectedDevice;
    private TextView speedView;
    private TextView totalDistanceView;
    private TextView tripDistanceView;
    private float tripStartDistance = 0.0f;
    private float tripCurrentDistance = 0.0f;
    private float toUnitFactor = 1.0f;
    private int speedStringResource = C1661R.string.km_h;
    private int tripStringResource = C1661R.string.label_distance_trip;
    private int totalStringResource = C1661R.string.label_distance_total;
    private BroadcastReceiver cyclingDataReceiver = new BroadcastReceiver() { // from class: id.icapps.savera.devices.cycling_sensor.activity.CyclingLiveDataActivity.2
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            CyclingSample sample;
            String deviceAddress = intent.getStringExtra(BLEScanService.EXTRA_DEVICE_ADDRESS);
            if (deviceAddress == null || !deviceAddress.equals(CyclingLiveDataActivity.this.selectedDevice.getAddress()) || (sample = (CyclingSample) intent.getSerializableExtra(DeviceService.EXTRA_REALTIME_SAMPLE)) == null) {
                return;
            }
            Float metersPerSecond = sample.getSpeed();
            if (metersPerSecond != null) {
                float kmh = metersPerSecond.floatValue() * 3.6f * CyclingLiveDataActivity.this.toUnitFactor;
                CyclingLiveDataActivity.this.speedView.setText(String.format("%.1f %s", Float.valueOf(kmh), CyclingLiveDataActivity.this.getString(CyclingLiveDataActivity.this.speedStringResource)));
            } else {
                CyclingLiveDataActivity.this.speedView.setText(String.format("%.1f %s", Float.valueOf(0.0f), CyclingLiveDataActivity.this.getString(CyclingLiveDataActivity.this.speedStringResource)));
            }
            CyclingLiveDataActivity.this.tripCurrentDistance = sample.getDistance().floatValue();
            CyclingLiveDataActivity.this.tripDistanceView.setText(CyclingLiveDataActivity.this.getString(CyclingLiveDataActivity.this.tripStringResource, new Object[]{Float.valueOf(((CyclingLiveDataActivity.this.tripCurrentDistance - CyclingLiveDataActivity.this.tripStartDistance) * CyclingLiveDataActivity.this.toUnitFactor) / 1000.0f)}));
            CyclingLiveDataActivity.this.totalDistanceView.setText(CyclingLiveDataActivity.this.getString(CyclingLiveDataActivity.this.totalStringResource, new Object[]{Float.valueOf((CyclingLiveDataActivity.this.tripCurrentDistance * CyclingLiveDataActivity.this.toUnitFactor) / 1000.0f)}));
        }
    };

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getIntent() == null) {
            this.selectedDevice = getStoredCyclingSensor();
        } else if (getIntent().getExtras() == null) {
            this.selectedDevice = getStoredCyclingSensor();
        } else {
            GBDevice gBDevice = (GBDevice) getIntent().getExtras().getParcelable(GBDevice.EXTRA_DEVICE);
            this.selectedDevice = gBDevice;
            if (gBDevice == null) {
                this.selectedDevice = getStoredCyclingSensor();
            }
        }
        if (this.selectedDevice == null) {
            C2505GB.toast(getString(C1661R.string.error_no_cycling_sensor_found), 0, 3);
            finish();
            return;
        }
        setContentView(C1661R.layout.activity_cycling_live_data);
        this.speedView = (TextView) findViewById(C1661R.id.cycling_data_speed);
        this.tripDistanceView = (TextView) findViewById(C1661R.id.cycling_data_trip_distance);
        this.totalDistanceView = (TextView) findViewById(C1661R.id.cycling_data_total_distance);
        this.tripStartDistance = GBApplication.getDevicePrefs(this.selectedDevice).getFloat(PREFS_KEY_TRIP_START, 0.0f);
        this.tripDistanceView.setOnLongClickListener(new View.OnLongClickListener() { // from class: id.icapps.savera.devices.cycling_sensor.activity.CyclingLiveDataActivity.1
            @Override // android.view.View.OnLongClickListener
            public boolean onLongClick(View view) {
                if (CyclingLiveDataActivity.this.tripCurrentDistance == 0.0f) {
                    return true;
                }
                CyclingLiveDataActivity.this.tripStartDistance = CyclingLiveDataActivity.this.tripCurrentDistance;
                GBApplication.getDeviceSpecificSharedPrefs(CyclingLiveDataActivity.this.selectedDevice.getAddress()).edit().putFloat(CyclingLiveDataActivity.PREFS_KEY_TRIP_START, CyclingLiveDataActivity.this.tripStartDistance).apply();
                CyclingLiveDataActivity.this.tripDistanceView.setText(CyclingLiveDataActivity.this.getString(CyclingLiveDataActivity.this.tripStringResource, new Object[]{Float.valueOf(0.0f)}));
                return true;
            }
        });
        String measurementSystem = GBApplication.getPrefs().getString(SettingsActivity.PREF_MEASUREMENT_SYSTEM, "metric");
        if (!measurementSystem.equals("metric")) {
            this.toUnitFactor = 0.621371f;
            this.speedStringResource = C1661R.string.mi_h;
            this.tripStringResource = C1661R.string.label_distance_trip_mph;
            this.totalStringResource = C1661R.string.label_distance_total_mph;
        }
    }

    private GBDevice getStoredCyclingSensor() {
        List<GBDevice> devices = GBApplication.app().getDeviceManager().getDevices();
        for (GBDevice device : devices) {
            if (device.getState() == GBDevice.State.INITIALIZED && device.getType() == DeviceType.CYCLING_SENSOR) {
                return device;
            }
        }
        return null;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onResume() {
        super.onResume();
        LocalBroadcastManager.getInstance(this).registerReceiver(this.cyclingDataReceiver, new IntentFilter(DeviceService.ACTION_REALTIME_SAMPLES));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onPause() {
        super.onPause();
        LocalBroadcastManager.getInstance(this).unregisterReceiver(this.cyclingDataReceiver);
    }
}
