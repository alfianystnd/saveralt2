package id.icapps.savera.activities;

import android.R;
import android.os.Bundle;
import android.text.InputFilter;
import android.text.Spanned;
import android.text.format.DateFormat;
import android.view.MenuItem;
import android.view.View;
import android.widget.CheckedTextView;
import android.widget.EditText;
import android.widget.TimePicker;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.devices.DeviceCoordinator;
import id.icapps.savera.entities.Alarm;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.util.AlarmUtils;
import java.text.NumberFormat;

/* loaded from: classes5.dex */
public class AlarmDetails extends AbstractGBActivity {
    private Alarm alarm;
    private CheckedTextView cbFriday;
    private CheckedTextView cbMonday;
    private CheckedTextView cbSaturday;
    private CheckedTextView cbSmartWakeup;
    private CheckedTextView cbSnooze;
    private CheckedTextView cbSunday;
    private CheckedTextView cbThursday;
    private CheckedTextView cbTuesday;
    private CheckedTextView cbWednesday;
    private EditText description;
    private GBDevice device;
    private EditText smartWakeupInterval;
    private TimePicker timePicker;
    private EditText title;

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(C1661R.layout.activity_alarm_details);
        this.alarm = (Alarm) getIntent().getSerializableExtra("alarm");
        this.device = (GBDevice) getIntent().getParcelableExtra(GBDevice.EXTRA_DEVICE);
        this.title = (EditText) findViewById(C1661R.id.alarm_title);
        this.description = (EditText) findViewById(C1661R.id.alarm_description);
        this.timePicker = (TimePicker) findViewById(C1661R.id.alarm_time_picker);
        this.cbSmartWakeup = (CheckedTextView) findViewById(C1661R.id.alarm_cb_smart_wakeup);
        this.smartWakeupInterval = (EditText) findViewById(C1661R.id.alarm_cb_smart_wakeup_interval);
        this.cbSnooze = (CheckedTextView) findViewById(C1661R.id.alarm_cb_snooze);
        this.cbMonday = (CheckedTextView) findViewById(C1661R.id.alarm_cb_monday);
        this.cbTuesday = (CheckedTextView) findViewById(C1661R.id.alarm_cb_tuesday);
        this.cbWednesday = (CheckedTextView) findViewById(C1661R.id.alarm_cb_wednesday);
        this.cbThursday = (CheckedTextView) findViewById(C1661R.id.alarm_cb_thursday);
        this.cbFriday = (CheckedTextView) findViewById(C1661R.id.alarm_cb_friday);
        this.cbSaturday = (CheckedTextView) findViewById(C1661R.id.alarm_cb_saturday);
        this.cbSunday = (CheckedTextView) findViewById(C1661R.id.alarm_cb_sunday);
        this.cbSmartWakeup.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.AlarmDetails.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                ((CheckedTextView) v).toggle();
                AlarmDetails.this.smartWakeupInterval.setEnabled(((CheckedTextView) v).isChecked());
            }
        });
        this.cbSnooze.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.AlarmDetails.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                ((CheckedTextView) v).toggle();
            }
        });
        this.cbMonday.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.AlarmDetails.3
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                ((CheckedTextView) v).toggle();
            }
        });
        this.cbTuesday.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.AlarmDetails.4
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                ((CheckedTextView) v).toggle();
            }
        });
        this.cbWednesday.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.AlarmDetails.5
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                ((CheckedTextView) v).toggle();
            }
        });
        this.cbThursday.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.AlarmDetails.6
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                ((CheckedTextView) v).toggle();
            }
        });
        this.cbFriday.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.AlarmDetails.7
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                ((CheckedTextView) v).toggle();
            }
        });
        this.cbSaturday.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.AlarmDetails.8
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                ((CheckedTextView) v).toggle();
            }
        });
        this.cbSunday.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.AlarmDetails.9
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                ((CheckedTextView) v).toggle();
            }
        });
        this.timePicker.setIs24HourView(Boolean.valueOf(DateFormat.is24HourFormat(GBApplication.getContext())));
        this.timePicker.setCurrentHour(Integer.valueOf(this.alarm.getHour()));
        this.timePicker.setCurrentMinute(Integer.valueOf(this.alarm.getMinute()));
        boolean smartAlarmSupported = supportsSmartWakeup(this.alarm.getPosition());
        boolean smartAlarmForced = forcedSmartWakeup(this.alarm.getPosition());
        boolean smartAlarmIntervalSupported = supportsSmartWakeupInterval(this.alarm.getPosition());
        this.cbSmartWakeup.setChecked(this.alarm.getSmartWakeup() || smartAlarmForced);
        this.cbSmartWakeup.setVisibility(smartAlarmSupported ? 0 : 8);
        if (smartAlarmForced) {
            this.cbSmartWakeup.setEnabled(false);
            if (GBApplication.isDarkThemeEnabled()) {
                this.cbSmartWakeup.setTextColor(getResources().getColor(R.color.secondary_text_dark));
            } else {
                this.cbSmartWakeup.setTextColor(getResources().getColor(R.color.secondary_text_light));
            }
        }
        if (smartAlarmIntervalSupported) {
            this.cbSmartWakeup.setText(C1661R.string.alarm_smart_wakeup_interval);
        }
        this.smartWakeupInterval.setVisibility((smartAlarmSupported && smartAlarmIntervalSupported) ? 0 : 8);
        this.smartWakeupInterval.setEnabled(this.alarm.getSmartWakeup() || smartAlarmForced);
        if (this.alarm.getSmartWakeupInterval() != null) {
            this.smartWakeupInterval.setText(NumberFormat.getInstance().format(this.alarm.getSmartWakeupInterval()));
        }
        this.smartWakeupInterval.setFilters(new InputFilter[]{new InputFilter() { // from class: id.icapps.savera.activities.AlarmDetails.10
            @Override // android.text.InputFilter
            public CharSequence filter(CharSequence source, int start, int end, Spanned dest, int dstart, int dend) {
                if (dend >= 3) {
                    return "";
                }
                String strValue = ((Object) dest.subSequence(0, dstart)) + source.subSequence(start, end).toString() + ((Object) dest.subSequence(dend, dest.length()));
                try {
                    int value = Integer.parseInt(strValue);
                    if (value > 255) {
                        AlarmDetails.this.smartWakeupInterval.setText("255");
                        AlarmDetails.this.smartWakeupInterval.setSelection(3);
                        return null;
                    }
                    return null;
                } catch (NumberFormatException e) {
                    return "";
                }
            }
        }});
        this.cbSnooze.setChecked(this.alarm.getSnooze());
        int snoozeVisibility = supportsSnoozing() ? 0 : 8;
        this.cbSnooze.setVisibility(snoozeVisibility);
        this.title.setVisibility(supportsTitle() ? 0 : 8);
        this.title.setText(this.alarm.getTitle());
        int titleLimit = getAlarmTitleLimit();
        if (titleLimit > 0) {
            this.title.setFilters(new InputFilter[]{new InputFilter.LengthFilter(titleLimit)});
        }
        this.description.setVisibility(supportsDescription() ? 0 : 8);
        this.description.setText(this.alarm.getDescription());
        this.cbMonday.setChecked(this.alarm.getRepetition(1));
        this.cbTuesday.setChecked(this.alarm.getRepetition(2));
        this.cbWednesday.setChecked(this.alarm.getRepetition(4));
        this.cbThursday.setChecked(this.alarm.getRepetition(8));
        this.cbFriday.setChecked(this.alarm.getRepetition(16));
        this.cbSaturday.setChecked(this.alarm.getRepetition(32));
        this.cbSunday.setChecked(this.alarm.getRepetition(64));
    }

    private boolean supportsSmartWakeup(int position) {
        if (this.device != null) {
            DeviceCoordinator coordinator = this.device.getDeviceCoordinator();
            return coordinator.supportsSmartWakeup(this.device, position);
        }
        return false;
    }

    private boolean supportsSmartWakeupInterval(int position) {
        if (this.device != null) {
            DeviceCoordinator coordinator = this.device.getDeviceCoordinator();
            return coordinator.supportsSmartWakeupInterval(this.device, position);
        }
        return false;
    }

    private boolean forcedSmartWakeup(int position) {
        if (this.device != null) {
            DeviceCoordinator coordinator = this.device.getDeviceCoordinator();
            return coordinator.forcedSmartWakeup(this.device, position);
        }
        return false;
    }

    private boolean supportsTitle() {
        if (this.device != null) {
            DeviceCoordinator coordinator = this.device.getDeviceCoordinator();
            return coordinator.supportsAlarmTitle(this.device);
        }
        return false;
    }

    private int getAlarmTitleLimit() {
        if (this.device != null) {
            DeviceCoordinator coordinator = this.device.getDeviceCoordinator();
            return coordinator.getAlarmTitleLimit(this.device);
        }
        return -1;
    }

    private boolean supportsDescription() {
        if (this.device != null) {
            DeviceCoordinator coordinator = this.device.getDeviceCoordinator();
            return coordinator.supportsAlarmDescription(this.device);
        }
        return false;
    }

    private boolean supportsSnoozing() {
        if (this.device != null) {
            DeviceCoordinator coordinator = this.device.getDeviceCoordinator();
            return coordinator.supportsAlarmSnoozing();
        }
        return false;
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

    private void updateAlarm() {
        if ((this.alarm.getUnused() && this.alarm.getHour() != this.timePicker.getCurrentHour().intValue()) || this.alarm.getMinute() != this.timePicker.getCurrentMinute().intValue()) {
            this.alarm.setUnused(false);
            this.alarm.setEnabled(true);
        }
        this.alarm.setSmartWakeup(supportsSmartWakeup(this.alarm.getPosition()) && this.cbSmartWakeup.isChecked());
        String interval = this.smartWakeupInterval.getText().toString();
        this.alarm.setSmartWakeupInterval(interval.equals("") ? null : Integer.valueOf(Integer.parseInt(interval)));
        this.alarm.setSnooze(supportsSnoozing() && this.cbSnooze.isChecked());
        int repetitionMask = AlarmUtils.createRepetitionMask(this.cbMonday.isChecked(), this.cbTuesday.isChecked(), this.cbWednesday.isChecked(), this.cbThursday.isChecked(), this.cbFriday.isChecked(), this.cbSaturday.isChecked(), this.cbSunday.isChecked());
        this.alarm.setRepetition(repetitionMask);
        this.alarm.setHour(this.timePicker.getCurrentHour().intValue());
        this.alarm.setMinute(this.timePicker.getCurrentMinute().intValue());
        this.alarm.setTitle(this.title.getText().toString());
        this.alarm.setDescription(this.description.getText().toString());
        DBHelper.store(this.alarm);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onPause() {
        updateAlarm();
        super.onPause();
    }
}
