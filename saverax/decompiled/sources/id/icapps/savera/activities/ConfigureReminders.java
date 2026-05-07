package id.icapps.savera.activities;

import android.R;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.timepicker.TimeModel;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.adapter.GBReminderListAdapter;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.devices.DeviceCoordinator;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.Device;
import id.icapps.savera.entities.Reminder;
import id.icapps.savera.entities.User;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.DeviceService;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.util.DesugarTimeZone;

/* loaded from: classes5.dex */
public class ConfigureReminders extends AbstractGBActivity {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) ConfigureReminders.class);
    private static final int REQ_CONFIGURE_REMINDER = 1;
    private GBDevice gbDevice;
    private GBReminderListAdapter mGBReminderListAdapter;
    private final BroadcastReceiver mReceiver = new BroadcastReceiver() { // from class: id.icapps.savera.activities.ConfigureReminders.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            if (DeviceService.ACTION_SAVE_REMINDERS.equals(intent.getAction())) {
                ConfigureReminders.this.updateRemindersFromDB();
            }
        }
    };

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(C1661R.layout.activity_configure_reminders);
        IntentFilter filterLocal = new IntentFilter();
        filterLocal.addAction(DeviceService.ACTION_SAVE_REMINDERS);
        LocalBroadcastManager.getInstance(this).registerReceiver(this.mReceiver, filterLocal);
        this.gbDevice = (GBDevice) getIntent().getParcelableExtra(GBDevice.EXTRA_DEVICE);
        this.mGBReminderListAdapter = new GBReminderListAdapter(this, this.gbDevice.getDeviceCoordinator().getRemindersHaveTime());
        RecyclerView remindersRecyclerView = (RecyclerView) findViewById(C1661R.id.reminder_list);
        remindersRecyclerView.setHasFixedSize(true);
        remindersRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        remindersRecyclerView.setAdapter(this.mGBReminderListAdapter);
        updateRemindersFromDB();
        FloatingActionButton fab = (FloatingActionButton) findViewById(C1661R.id.fab);
        fab.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.ConfigureReminders.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                DeviceCoordinator coordinator = ConfigureReminders.this.gbDevice.getDeviceCoordinator();
                int deviceSlots = coordinator.getReminderSlotCount(ConfigureReminders.this.gbDevice) - GBApplication.getDevicePrefs(ConfigureReminders.this.gbDevice).getReservedReminderCalendarSlots();
                if (ConfigureReminders.this.mGBReminderListAdapter.getItemCount() >= deviceSlots) {
                    new MaterialAlertDialogBuilder(v.getContext()).setTitle(C1661R.string.reminder_no_free_slots_title).setMessage((CharSequence) ConfigureReminders.this.getBaseContext().getString(C1661R.string.reminder_no_free_slots_description, String.format(Locale.getDefault(), TimeModel.NUMBER_FORMAT, Integer.valueOf(deviceSlots)))).setIcon(C1661R.drawable.ic_warning).setPositiveButton(R.string.ok, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.activities.ConfigureReminders.2.1
                        @Override // android.content.DialogInterface.OnClickListener
                        public void onClick(DialogInterface dialog, int whichButton) {
                        }
                    }).show();
                    return;
                }
                try {
                    DBHandler db = GBApplication.acquireDB();
                    try {
                        DaoSession daoSession = db.getDaoSession();
                        Device device = DBHelper.getDevice(ConfigureReminders.this.gbDevice, daoSession);
                        User user = DBHelper.getUser(daoSession);
                        Reminder reminder = ConfigureReminders.this.createDefaultReminder(device, user);
                        if (db != null) {
                            db.close();
                        }
                        ConfigureReminders.this.configureReminder(reminder);
                    } finally {
                    }
                } catch (Exception e) {
                    ConfigureReminders.LOG.error("Error accessing database", (Throwable) e);
                }
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        LocalBroadcastManager.getInstance(this).unregisterReceiver(this.mReceiver);
        super.onDestroy();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, android.app.Activity
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1 && resultCode == 1) {
            updateRemindersFromDB();
            sendRemindersToDevice();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public Reminder createDefaultReminder(Device device, User user) {
        Reminder reminder = new Reminder();
        reminder.setRepetition(0);
        if (this.gbDevice.getDeviceCoordinator().getRemindersHaveTime()) {
            reminder.setDate(Calendar.getInstance().getTime());
        } else {
            Calendar noonUTC = Calendar.getInstance(DesugarTimeZone.getTimeZone("UTC"));
            noonUTC.set(noonUTC.get(1), noonUTC.get(2), noonUTC.get(5), 12, 0);
            reminder.setDate(noonUTC.getTime());
        }
        reminder.setMessage("");
        reminder.setDeviceId(device.getId().longValue());
        reminder.setUserId(user.getId().longValue());
        reminder.setReminderId(UUID.randomUUID().toString());
        return reminder;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateRemindersFromDB() {
        List<Reminder> reminders = DBHelper.getReminders(this.gbDevice);
        this.mGBReminderListAdapter.setReminderList(reminders);
        this.mGBReminderListAdapter.notifyDataSetChanged();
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

    public void configureReminder(Reminder reminder) {
        Intent startIntent = new Intent(getApplicationContext(), (Class<?>) ReminderDetails.class);
        startIntent.putExtra(GBDevice.EXTRA_DEVICE, this.gbDevice);
        startIntent.putExtra("reminder", reminder);
        startActivityForResult(startIntent, 1);
    }

    public void deleteReminder(Reminder reminder) {
        DBHelper.delete(reminder);
        updateRemindersFromDB();
        sendRemindersToDevice();
    }

    private void sendRemindersToDevice() {
        if (this.gbDevice.isInitialized()) {
            GBApplication.deviceService(this.gbDevice).onSetReminders(this.mGBReminderListAdapter.getReminderList());
        }
    }
}
