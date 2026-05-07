package id.icapps.savera.activities;

import android.R;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextWatcher;
import android.text.format.DateFormat;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ListAdapter;
import android.widget.TextView;
import android.widget.TimePicker;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.devices.DeviceCoordinator;
import id.icapps.savera.entities.Reminder;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.util.C2505GB;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Locale;
import p010j$.util.DesugarTimeZone;

/* loaded from: classes5.dex */
public class ReminderDetails extends AbstractGBActivity implements TimePickerDialog.OnTimeSetListener, DatePickerDialog.OnDateSetListener {
    private GBDevice device;
    private Reminder reminder;
    TextView reminderDate;
    TextView reminderRepeat;
    EditText reminderText;
    TextView reminderTime;
    ArrayAdapter<String> repeatAdapter;
    SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
    SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(C1661R.layout.activity_reminder_details);
        this.reminder = (Reminder) getIntent().getSerializableExtra("reminder");
        if (this.reminder == null) {
            C2505GB.toast("No reminder provided to ReminderDetails Activity", 1, 3);
            finish();
            return;
        }
        this.reminderRepeat = (TextView) findViewById(C1661R.id.reminder_repeat);
        this.reminderDate = (TextView) findViewById(C1661R.id.reminder_date);
        this.reminderTime = (TextView) findViewById(C1661R.id.reminder_time);
        this.reminderText = (EditText) findViewById(C1661R.id.reminder_message);
        this.device = (GBDevice) getIntent().getParcelableExtra(GBDevice.EXTRA_DEVICE);
        DeviceCoordinator coordinator = this.device.getDeviceCoordinator();
        String[] repeatStrings = getResources().getStringArray(C1661R.array.reminder_repeat);
        this.repeatAdapter = new ArrayAdapter<>(this, R.layout.simple_list_item_1, repeatStrings);
        View cardRepeat = findViewById(C1661R.id.card_repeat);
        cardRepeat.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.ReminderDetails.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                new MaterialAlertDialogBuilder(ReminderDetails.this).setAdapter((ListAdapter) ReminderDetails.this.repeatAdapter, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.activities.ReminderDetails.1.1
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialogInterface, int i) {
                        ReminderDetails.this.reminder.setRepetition(i);
                        ReminderDetails.this.updateUiFromReminder();
                    }
                }).create().show();
            }
        });
        View cardDate = findViewById(C1661R.id.card_date);
        cardDate.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.ReminderDetails.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                Calendar date = new GregorianCalendar();
                date.setTime(ReminderDetails.this.reminder.getDate());
                new DatePickerDialog(ReminderDetails.this, ReminderDetails.this, date.get(1), date.get(2), date.get(5)).show();
            }
        });
        View cardTime = findViewById(C1661R.id.card_time);
        if (coordinator.getRemindersHaveTime()) {
            cardTime.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.ReminderDetails.3
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    new TimePickerDialog(ReminderDetails.this, ReminderDetails.this, ReminderDetails.this.reminder.getDate().getHours(), ReminderDetails.this.reminder.getDate().getMinutes(), DateFormat.is24HourFormat(GBApplication.getContext())).show();
                }
            });
        } else {
            cardTime.setVisibility(8);
        }
        this.reminderText.setFilters(new InputFilter[]{new InputFilter.LengthFilter(coordinator.getMaximumReminderMessageLength())});
        this.reminderText.addTextChangedListener(new TextWatcher() { // from class: id.icapps.savera.activities.ReminderDetails.4
            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable s) {
                ReminderDetails.this.reminder.setMessage(s.toString());
            }
        });
        FloatingActionButton fab = (FloatingActionButton) findViewById(C1661R.id.fab_save);
        fab.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.ReminderDetails.5
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                ReminderDetails.this.updateReminder();
                ReminderDetails.this.setResult(1);
                ReminderDetails.this.finish();
            }
        });
        updateUiFromReminder();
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
    public void updateReminder() {
        DBHelper.store(this.reminder);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putSerializable("reminder", this.reminder);
    }

    @Override // android.app.Activity
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        this.reminder = (Reminder) savedInstanceState.getSerializable("reminder");
        updateUiFromReminder();
    }

    @Override // android.app.TimePickerDialog.OnTimeSetListener
    public void onTimeSet(TimePicker timePicker, int hour, int minute) {
        this.reminder.getDate().setHours(hour);
        this.reminder.getDate().setMinutes(minute);
        updateUiFromReminder();
    }

    @Override // android.app.DatePickerDialog.OnDateSetListener
    public void onDateSet(DatePicker datePicker, int year, int month, int dayOfMonth) {
        DeviceCoordinator coordinator = this.device.getDeviceCoordinator();
        if (coordinator.getRemindersHaveTime()) {
            Calendar date = new GregorianCalendar(year, month, dayOfMonth);
            this.reminder.setDate(new Date(date.getTimeInMillis()));
        } else {
            Calendar noonUTC = Calendar.getInstance(DesugarTimeZone.getTimeZone("UTC"));
            noonUTC.set(year, month, dayOfMonth, 12, 0);
            this.reminder.setDate(noonUTC.getTime());
        }
        updateUiFromReminder();
    }

    public void updateUiFromReminder() {
        this.reminderRepeat.setText(this.repeatAdapter.getItem(this.reminder.getRepetition()));
        this.reminderText.setText(this.reminder.getMessage());
        if (this.reminder.getDate() != null) {
            this.reminderDate.setText(this.dateFormat.format(this.reminder.getDate()));
            this.reminderTime.setText(this.timeFormat.format(this.reminder.getDate()));
        }
    }
}
