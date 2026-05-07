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
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.timepicker.TimeModel;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.adapter.GBWorldClockListAdapter;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.devices.DeviceCoordinator;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.Device;
import id.icapps.savera.entities.User;
import id.icapps.savera.entities.WorldClock;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.util.StringUtils;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes5.dex */
public class ConfigureWorldClocks extends AbstractGBActivity {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) ConfigureWorldClocks.class);
    private static final int REQ_CONFIGURE_WORLD_CLOCK = 1;
    private GBDevice gbDevice;
    private GBWorldClockListAdapter mGBWorldClockListAdapter;
    private BroadcastReceiver timeTickBroadcastReceiver;

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(C1661R.layout.activity_configure_world_clocks);
        this.gbDevice = (GBDevice) getIntent().getParcelableExtra(GBDevice.EXTRA_DEVICE);
        this.mGBWorldClockListAdapter = new GBWorldClockListAdapter(this);
        RecyclerView worldClocksRecyclerView = (RecyclerView) findViewById(C1661R.id.world_clock_list);
        worldClocksRecyclerView.setHasFixedSize(true);
        worldClocksRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        worldClocksRecyclerView.setAdapter(this.mGBWorldClockListAdapter);
        updateWorldClocksFromDB();
        FloatingActionButton fab = (FloatingActionButton) findViewById(C1661R.id.fab);
        fab.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.ConfigureWorldClocks.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                DeviceCoordinator coordinator = ConfigureWorldClocks.this.gbDevice.getDeviceCoordinator();
                int deviceSlots = coordinator.getWorldClocksSlotCount();
                if (ConfigureWorldClocks.this.mGBWorldClockListAdapter.getItemCount() >= deviceSlots) {
                    new MaterialAlertDialogBuilder(v.getContext()).setTitle(C1661R.string.world_clock_no_free_slots_title).setMessage((CharSequence) ConfigureWorldClocks.this.getBaseContext().getString(C1661R.string.world_clock_no_free_slots_description, String.format(Locale.getDefault(), TimeModel.NUMBER_FORMAT, Integer.valueOf(deviceSlots)))).setIcon(C1661R.drawable.ic_warning).setPositiveButton(R.string.ok, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.activities.ConfigureWorldClocks.1.1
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
                        Device device = DBHelper.getDevice(ConfigureWorldClocks.this.gbDevice, daoSession);
                        User user = DBHelper.getUser(daoSession);
                        WorldClock worldClock = ConfigureWorldClocks.this.createDefaultWorldClock(device, user);
                        if (db != null) {
                            db.close();
                        }
                        ConfigureWorldClocks.this.configureWorldClock(worldClock);
                    } finally {
                    }
                } catch (Exception e) {
                    ConfigureWorldClocks.LOG.error("Error accessing database", (Throwable) e);
                }
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onStart() {
        super.onStart();
        this.timeTickBroadcastReceiver = new BroadcastReceiver() { // from class: id.icapps.savera.activities.ConfigureWorldClocks.2
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context, Intent intent) {
                if ("android.intent.action.TIME_TICK".equals(intent.getAction())) {
                    ConfigureWorldClocks.this.mGBWorldClockListAdapter.notifyDataSetChanged();
                }
            }
        };
        ContextCompat.registerReceiver(this, this.timeTickBroadcastReceiver, new IntentFilter("android.intent.action.TIME_TICK"), 2);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onStop() {
        super.onStop();
        if (this.timeTickBroadcastReceiver != null) {
            unregisterReceiver(this.timeTickBroadcastReceiver);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onResume() {
        super.onResume();
        this.mGBWorldClockListAdapter.notifyDataSetChanged();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, android.app.Activity
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1 && resultCode == 1) {
            updateWorldClocksFromDB();
            sendWorldClocksToDevice();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public WorldClock createDefaultWorldClock(Device device, User user) {
        WorldClock worldClock = new WorldClock();
        String timezone = TimeZone.getDefault().getID();
        worldClock.setEnabled(true);
        worldClock.setTimeZoneId(timezone);
        String[] timezoneParts = timezone.split("/");
        worldClock.setLabel(timezoneParts[timezoneParts.length - 1]);
        worldClock.setCode(StringUtils.truncate(timezoneParts[timezoneParts.length - 1], 3).toUpperCase(Locale.getDefault()));
        worldClock.setDeviceId(device.getId().longValue());
        worldClock.setUserId(user.getId().longValue());
        worldClock.setWorldClockId(UUID.randomUUID().toString());
        return worldClock;
    }

    private void updateWorldClocksFromDB() {
        List<WorldClock> worldClocks = DBHelper.getWorldClocks(this.gbDevice);
        this.mGBWorldClockListAdapter.setWorldClockList(worldClocks);
        this.mGBWorldClockListAdapter.notifyDataSetChanged();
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

    public void configureWorldClock(WorldClock worldClock) {
        Intent startIntent = new Intent(getApplicationContext(), (Class<?>) WorldClockDetails.class);
        startIntent.putExtra(GBDevice.EXTRA_DEVICE, this.gbDevice);
        startIntent.putExtra(id.icapps.savera.model.WorldClock.EXTRA_WORLD_CLOCK, worldClock);
        startActivityForResult(startIntent, 1);
    }

    public void deleteWorldClock(WorldClock worldClock) {
        DBHelper.delete(worldClock);
        updateWorldClocksFromDB();
        sendWorldClocksToDevice();
    }

    private void sendWorldClocksToDevice() {
        if (this.gbDevice.isInitialized()) {
            GBApplication.deviceService(this.gbDevice).onSetWorldClocks(this.mGBWorldClockListAdapter.getWorldClockList());
        }
    }
}
