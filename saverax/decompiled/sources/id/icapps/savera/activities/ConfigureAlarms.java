package id.icapps.savera.activities;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.view.MenuItem;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.adapter.GBAlarmListAdapter;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.devices.DeviceCoordinator;
import id.icapps.savera.entities.Alarm;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.DeviceService;
import id.icapps.savera.util.AlarmUtils;
import java.util.Iterator;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes5.dex */
public class ConfigureAlarms extends AbstractGBActivity {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) ConfigureAlarms.class);
    private static final int REQ_CONFIGURE_ALARM = 1;
    private boolean avoidSendAlarmsToDevice;
    private GBDevice gbDevice;
    private GBAlarmListAdapter mGBAlarmListAdapter;
    private final BroadcastReceiver mReceiver = new BroadcastReceiver() { // from class: id.icapps.savera.activities.ConfigureAlarms.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            char c;
            String action = intent.getAction();
            switch (action.hashCode()) {
                case 1008162192:
                    if (action.equals(DeviceService.ACTION_SAVE_ALARMS)) {
                        c = 0;
                        break;
                    }
                default:
                    c = 65535;
                    break;
            }
            switch (c) {
                case 0:
                    ConfigureAlarms.this.updateAlarmsFromDB();
                    return;
                default:
                    return;
            }
        }
    };

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(C1661R.layout.activity_configure_alarms);
        IntentFilter filterLocal = new IntentFilter();
        filterLocal.addAction(DeviceService.ACTION_SAVE_ALARMS);
        LocalBroadcastManager.getInstance(this).registerReceiver(this.mReceiver, filterLocal);
        this.gbDevice = (GBDevice) getIntent().getParcelableExtra(GBDevice.EXTRA_DEVICE);
        this.mGBAlarmListAdapter = new GBAlarmListAdapter(this);
        RecyclerView alarmsRecyclerView = (RecyclerView) findViewById(C1661R.id.alarm_list);
        alarmsRecyclerView.setHasFixedSize(true);
        alarmsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        alarmsRecyclerView.setAdapter(this.mGBAlarmListAdapter);
        updateAlarmsFromDB();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onPause() {
        if (!this.avoidSendAlarmsToDevice && this.gbDevice.isInitialized()) {
            sendAlarmsToDevice();
        }
        super.onPause();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, android.app.Activity
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1) {
            this.avoidSendAlarmsToDevice = false;
            updateAlarmsFromDB();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateAlarmsFromDB() {
        List<Alarm> alarms = DBHelper.getAlarms(getGbDevice());
        if (alarms.isEmpty()) {
            alarms = AlarmUtils.readAlarmsFromPrefs(getGbDevice());
            storeMigratedAlarms(alarms);
        }
        addMissingAlarms(alarms);
        this.mGBAlarmListAdapter.setAlarmList(alarms);
        this.mGBAlarmListAdapter.notifyDataSetChanged();
    }

    private void storeMigratedAlarms(List<Alarm> alarms) {
        for (Alarm alarm : alarms) {
            DBHelper.store(alarm);
        }
    }

    private void addMissingAlarms(List<Alarm> alarms) {
        DeviceCoordinator coordinator = getGbDevice().getDeviceCoordinator();
        int supportedNumAlarms = coordinator.getAlarmSlotCount(getGbDevice());
        if (supportedNumAlarms > alarms.size()) {
            try {
                DBHandler db = GBApplication.acquireDB();
                try {
                    DaoSession daoSession = db.getDaoSession();
                    for (int position = 0; position < supportedNumAlarms; position++) {
                        boolean found = false;
                        Iterator<Alarm> it = alarms.iterator();
                        while (true) {
                            if (!it.hasNext()) {
                                break;
                            }
                            Alarm alarm = it.next();
                            if (alarm.getPosition() == position) {
                                found = true;
                                break;
                            }
                        }
                        if (!found) {
                            LOG.info("adding missing alarm at position " + position);
                            alarms.add(position, AlarmUtils.createDefaultAlarm(daoSession, getGbDevice(), position));
                        }
                    }
                    if (db != null) {
                        db.close();
                    }
                } finally {
                }
            } catch (Exception e) {
                LOG.error("Error accessing database", (Throwable) e);
            }
        }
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

    public void configureAlarm(Alarm alarm) {
        this.avoidSendAlarmsToDevice = true;
        Intent startIntent = new Intent(getApplicationContext(), (Class<?>) AlarmDetails.class);
        startIntent.putExtra("alarm", alarm);
        startIntent.putExtra(GBDevice.EXTRA_DEVICE, getGbDevice());
        startActivityForResult(startIntent, 1);
    }

    private GBDevice getGbDevice() {
        return this.gbDevice;
    }

    private void sendAlarmsToDevice() {
        GBApplication.deviceService(this.gbDevice).onSetAlarms(this.mGBAlarmListAdapter.getAlarmList());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        LocalBroadcastManager.getInstance(this).unregisterReceiver(this.mReceiver);
        super.onDestroy();
    }
}
