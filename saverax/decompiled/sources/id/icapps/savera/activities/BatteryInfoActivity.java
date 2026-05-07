package id.icapps.savera.activities;

import android.app.DatePickerDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.view.View;
import android.widget.DatePicker;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.devices.DeviceCoordinator;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.BatteryConfig;
import id.icapps.savera.util.DateTimeUtils;
import java.util.Calendar;
import java.util.Date;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes5.dex */
public class BatteryInfoActivity extends AbstractGBActivity {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) BatteryInfoActivity.class);
    TextView battery_status_battery_level_text;
    TextView battery_status_battery_voltage;
    GBDevice gbDevice;
    LocalBroadcastManager localBroadcastManager;
    private int timeFrom;
    private int timeTo;
    private int batteryIndex = 0;
    BroadcastReceiver commandReceiver = new BroadcastReceiver() { // from class: id.icapps.savera.activities.BatteryInfoActivity.3
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            BatteryInfoActivity.LOG.debug("device receiver received " + intent.getAction());
            if (intent.getAction().equals(GBDevice.ACTION_DEVICE_CHANGED)) {
                GBDevice newDevice = (GBDevice) intent.getParcelableExtra(GBDevice.EXTRA_DEVICE);
                if (newDevice.equals(BatteryInfoActivity.this.gbDevice)) {
                    BatteryInfoActivity.this.gbDevice = newDevice;
                    BatteryInfoActivity.this.setBatteryLabels();
                }
            }
        }
    };

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Context appContext = getApplicationContext();
        if (appContext instanceof GBApplication) {
            setContentView(C1661R.layout.activity_battery_info);
        }
        Intent intent = getIntent();
        Bundle bundle = intent.getExtras();
        if (bundle != null) {
            this.gbDevice = (GBDevice) bundle.getParcelable(GBDevice.EXTRA_DEVICE);
            this.batteryIndex = bundle.getInt(GBDevice.BATTERY_INDEX, 0);
            this.localBroadcastManager = LocalBroadcastManager.getInstance(this);
            IntentFilter filter = new IntentFilter();
            filter.addAction(GBDevice.ACTION_DEVICE_CHANGED);
            this.localBroadcastManager.registerReceiver(this.commandReceiver, filter);
            final BatteryInfoChartFragment batteryInfoChartFragment = new BatteryInfoChartFragment();
            getSupportFragmentManager().beginTransaction().replace(C1661R.id.batteryChartFragmentHolder, batteryInfoChartFragment).commit();
            this.timeTo = (int) (System.currentTimeMillis() / 1000);
            batteryInfoChartFragment.setDateAndGetData(this.gbDevice, this.batteryIndex, this.timeFrom, this.timeTo);
            TextView battery_status_device_name_text = (TextView) findViewById(C1661R.id.battery_status_device_name);
            this.battery_status_battery_voltage = (TextView) findViewById(C1661R.id.battery_status_battery_voltage);
            TextView battery_status_extra_name = (TextView) findViewById(C1661R.id.battery_status_extra_name);
            final TextView battery_status_date_from_text = (TextView) findViewById(C1661R.id.battery_status_date_from_text);
            final TextView battery_status_date_to_text = (TextView) findViewById(C1661R.id.battery_status_date_to_text);
            final SeekBar battery_status_time_span_seekbar = (SeekBar) findViewById(C1661R.id.battery_status_time_span_seekbar);
            final TextView battery_status_time_span_text = (TextView) findViewById(C1661R.id.battery_status_time_span_text);
            LinearLayout battery_status_date_to_layout = (LinearLayout) findViewById(C1661R.id.battery_status_date_to_layout);
            battery_status_time_span_seekbar.setMax(5);
            battery_status_time_span_seekbar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() { // from class: id.icapps.savera.activities.BatteryInfoActivity.1
                @Override // android.widget.SeekBar.OnSeekBarChangeListener
                public void onProgressChanged(SeekBar seekBar, int i, boolean b) {
                    String text;
                    switch (i) {
                        case 0:
                            text = BatteryInfoActivity.this.getString(C1661R.string.calendar_day);
                            BatteryInfoActivity.this.timeFrom = DateTimeUtils.shiftDays(BatteryInfoActivity.this.timeTo, -1);
                            break;
                        case 1:
                            text = BatteryInfoActivity.this.getString(C1661R.string.calendar_week);
                            BatteryInfoActivity.this.timeFrom = DateTimeUtils.shiftDays(BatteryInfoActivity.this.timeTo, -7);
                            break;
                        case 2:
                            String text2 = BatteryInfoActivity.this.getString(C1661R.string.calendar_two_weeks);
                            BatteryInfoActivity.this.timeFrom = DateTimeUtils.shiftDays(BatteryInfoActivity.this.timeTo, -14);
                            text = text2;
                            break;
                        case 3:
                            text = BatteryInfoActivity.this.getString(C1661R.string.calendar_month);
                            BatteryInfoActivity.this.timeFrom = DateTimeUtils.shiftMonths(BatteryInfoActivity.this.timeTo, -1);
                            break;
                        case 4:
                            text = BatteryInfoActivity.this.getString(C1661R.string.calendar_six_months);
                            BatteryInfoActivity.this.timeFrom = DateTimeUtils.shiftMonths(BatteryInfoActivity.this.timeTo, -6);
                            break;
                        case 5:
                            text = BatteryInfoActivity.this.getString(C1661R.string.calendar_year);
                            BatteryInfoActivity.this.timeFrom = DateTimeUtils.shiftMonths(BatteryInfoActivity.this.timeTo, -12);
                            break;
                        default:
                            String text3 = BatteryInfoActivity.this.getString(C1661R.string.calendar_two_weeks);
                            BatteryInfoActivity.this.timeFrom = DateTimeUtils.shiftDays(BatteryInfoActivity.this.timeTo, -14);
                            text = text3;
                            break;
                    }
                    battery_status_time_span_text.setText(text);
                    battery_status_date_from_text.setText(DateTimeUtils.formatDate(new Date(BatteryInfoActivity.this.timeFrom * 1000)));
                    battery_status_date_to_text.setText(DateTimeUtils.formatDate(new Date(BatteryInfoActivity.this.timeTo * 1000)));
                    batteryInfoChartFragment.setDateAndGetData(BatteryInfoActivity.this.gbDevice, BatteryInfoActivity.this.batteryIndex, BatteryInfoActivity.this.timeFrom, BatteryInfoActivity.this.timeTo);
                }

                @Override // android.widget.SeekBar.OnSeekBarChangeListener
                public void onStartTrackingTouch(SeekBar seekBar) {
                }

                @Override // android.widget.SeekBar.OnSeekBarChangeListener
                public void onStopTrackingTouch(SeekBar seekBar) {
                }
            });
            final BatteryInfoChartFragment batteryInfoChartFragment2 = batteryInfoChartFragment;
            battery_status_date_to_layout.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.BatteryInfoActivity.2
                @Override // android.view.View.OnClickListener
                public void onClick(View v) {
                    Calendar currentDate = Calendar.getInstance();
                    currentDate.setTimeInMillis(BatteryInfoActivity.this.timeTo * 1000);
                    Context context = BatteryInfoActivity.this.getApplicationContext();
                    if (context instanceof GBApplication) {
                        new DatePickerDialog(BatteryInfoActivity.this, new DatePickerDialog.OnDateSetListener() { // from class: id.icapps.savera.activities.BatteryInfoActivity.2.1
                            @Override // android.app.DatePickerDialog.OnDateSetListener
                            public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
                                Calendar date = Calendar.getInstance();
                                date.set(year, monthOfYear, dayOfMonth);
                                BatteryInfoActivity.this.timeTo = (int) (date.getTimeInMillis() / 1000);
                                battery_status_date_to_text.setText(DateTimeUtils.formatDate(new Date(BatteryInfoActivity.this.timeTo * 1000)));
                                battery_status_time_span_seekbar.setProgress(0);
                                battery_status_time_span_seekbar.setProgress(1);
                                batteryInfoChartFragment2.setDateAndGetData(BatteryInfoActivity.this.gbDevice, BatteryInfoActivity.this.batteryIndex, BatteryInfoActivity.this.timeFrom, BatteryInfoActivity.this.timeTo);
                            }
                        }, currentDate.get(1), currentDate.get(2), currentDate.get(5)).show();
                    }
                }
            });
            battery_status_time_span_seekbar.setProgress(2);
            DeviceCoordinator coordinator = this.gbDevice.getDeviceCoordinator();
            ImageView battery_status_device_icon = (ImageView) findViewById(C1661R.id.battery_status_device_icon);
            battery_status_device_icon.setImageResource(this.gbDevice.getEnabledDisabledIconResource());
            this.battery_status_battery_level_text = (TextView) findViewById(C1661R.id.battery_status_battery_level);
            battery_status_device_name_text.setText(this.gbDevice.getAliasOrName());
            setBatteryLabels();
            BatteryConfig[] batteryConfig = coordinator.getBatteryConfig(this.gbDevice);
            int length = batteryConfig.length;
            int i = 0;
            while (i < length) {
                BatteryConfig batteryConfig2 = batteryConfig[i];
                DeviceCoordinator coordinator2 = coordinator;
                BatteryInfoChartFragment batteryInfoChartFragment3 = batteryInfoChartFragment2;
                if (batteryConfig2.getBatteryIndex() == this.batteryIndex) {
                    if (batteryConfig2.getBatteryLabel() != -1) {
                        battery_status_extra_name.setText(batteryConfig2.getBatteryLabel());
                    }
                    if (batteryConfig2.getBatteryIcon() != -1) {
                        battery_status_device_icon.setImageResource(batteryConfig2.getBatteryIcon());
                        if (this.gbDevice.isInitialized()) {
                            battery_status_device_icon.setColorFilter(getResources().getColor(C1661R.color.accent));
                        }
                    }
                }
                i++;
                coordinator = coordinator2;
                batteryInfoChartFragment2 = batteryInfoChartFragment3;
            }
            return;
        }
        throw new IllegalArgumentException("Must provide a device when invoking this activity");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setBatteryLabels() {
        String level = this.gbDevice.getBatteryLevel(this.batteryIndex) > 0 ? String.format("%1s%%", Integer.valueOf(this.gbDevice.getBatteryLevel(this.batteryIndex))) : "";
        String voltage = this.gbDevice.getBatteryVoltage(this.batteryIndex) > 0.0f ? String.format("%1sV", Float.valueOf(this.gbDevice.getBatteryVoltage(this.batteryIndex))) : "";
        this.battery_status_battery_level_text.setText(level);
        this.battery_status_battery_voltage.setText(voltage);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        super.onDestroy();
        LocalBroadcastManager.getInstance(this).unregisterReceiver(this.commandReceiver);
    }
}
