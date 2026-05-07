package id.icapps.savera.activities;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.fragment.app.Fragment;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.activities.discovery.DiscoveryActivityV2;
import id.icapps.savera.adapter.GBDeviceAdapterv2;
import id.icapps.savera.database.DBAccess;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.devices.DeviceCoordinator;
import id.icapps.savera.devices.DeviceManager;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivitySample;
import id.icapps.savera.model.DailyTotals;
import id.icapps.savera.model.DeviceService;
import id.icapps.savera.util.C2505GB;
import java.io.Serializable;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.List;
import p010j$.util.Objects;

/* loaded from: classes5.dex */
public class DevicesFragment extends Fragment {
    List<GBDevice> deviceList;
    private RecyclerView deviceListView;
    private DeviceManager deviceManager;
    private FloatingActionButton fab;
    private GBDeviceAdapterv2 mGBDeviceAdapter;
    private HashMap<String, DailyTotals> deviceActivityHashMap = new HashMap<>();
    private final BroadcastReceiver mReceiver = new BroadcastReceiver() { // from class: id.icapps.savera.activities.DevicesFragment.1
        /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            char c;
            String action = intent.getAction();
            GBDevice device = (GBDevice) intent.getParcelableExtra(GBDevice.EXTRA_DEVICE);
            String str = (String) Objects.requireNonNull(action);
            switch (str.hashCode()) {
                case -109055442:
                    if (str.equals(GBApplication.ACTION_NEW_DATA)) {
                        c = 1;
                        break;
                    }
                    c = 65535;
                    break;
                case 186726357:
                    if (str.equals(DeviceManager.ACTION_DEVICES_CHANGED)) {
                        c = 0;
                        break;
                    }
                    c = 65535;
                    break;
                case 1030670441:
                    if (str.equals(DeviceService.ACTION_REALTIME_SAMPLES)) {
                        c = 2;
                        break;
                    }
                    c = 65535;
                    break;
                default:
                    c = 65535;
                    break;
            }
            switch (c) {
                case 0:
                case 1:
                    if (action.equals(GBApplication.ACTION_NEW_DATA)) {
                        DevicesFragment.this.createRefreshTask("get activity data", DevicesFragment.this.requireContext(), device).execute(new Object[0]);
                    }
                    if (device != null) {
                        DevicesFragment.this.refreshSingleDevice(device);
                        return;
                    } else {
                        DevicesFragment.this.refreshPairedDevices();
                        return;
                    }
                case 2:
                    DevicesFragment.this.handleRealtimeSample(device, intent.getSerializableExtra(DeviceService.EXTRA_REALTIME_SAMPLE));
                    return;
                default:
                    return;
            }
        }
    };

    /* JADX INFO: Access modifiers changed from: private */
    public void handleRealtimeSample(GBDevice device, Serializable extra) {
        if (extra instanceof ActivitySample) {
            ActivitySample sample = (ActivitySample) extra;
            if (HeartRateUtils.getInstance().isValidHeartRateValue(sample.getHeartRate())) {
                if (device != null) {
                    refreshSingleDevice(device);
                } else {
                    refreshPairedDevices();
                }
            }
        }
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View currentView = inflater.inflate(C1661R.layout.fragment_devices, container, false);
        this.deviceManager = ((GBApplication) getActivity().getApplication()).getDeviceManager();
        this.deviceListView = (RecyclerView) currentView.findViewById(C1661R.id.deviceListView);
        this.deviceListView.setHasFixedSize(true);
        this.deviceListView.setLayoutManager(new LinearLayoutManager(currentView.getContext()));
        this.deviceList = this.deviceManager.getDevices();
        this.mGBDeviceAdapter = new GBDeviceAdapterv2(currentView.getContext(), this.deviceList, this.deviceActivityHashMap);
        this.mGBDeviceAdapter.setHasStableIds(true);
        this.deviceListView.setAdapter(this.mGBDeviceAdapter);
        this.deviceListView.post(new Runnable() { // from class: id.icapps.savera.activities.DevicesFragment.2
            @Override // java.lang.Runnable
            public void run() {
                if (DevicesFragment.this.getContext() != null) {
                    DevicesFragment.this.createRefreshTask("get activity data", DevicesFragment.this.getContext(), null).execute(new Object[0]);
                }
            }
        });
        this.fab = (FloatingActionButton) currentView.findViewById(C1661R.id.fab);
        this.fab.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.DevicesFragment.3
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                DevicesFragment.this.launchDiscoveryActivity();
            }
        });
        showFabIfNeccessary();
        registerForContextMenu(this.deviceListView);
        IntentFilter filterLocal = new IntentFilter();
        filterLocal.addAction(GBApplication.ACTION_NEW_DATA);
        filterLocal.addAction(DeviceManager.ACTION_DEVICES_CHANGED);
        filterLocal.addAction(DeviceService.ACTION_REALTIME_SAMPLES);
        LocalBroadcastManager.getInstance(requireContext()).registerReceiver(this.mReceiver, filterLocal);
        refreshPairedDevices();
        if (C2505GB.isBluetoothEnabled() && this.deviceList.isEmpty() && Build.VERSION.SDK_INT < 23) {
            startActivity(new Intent(getActivity(), (Class<?>) DiscoveryActivityV2.class));
        }
        return currentView;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void launchDiscoveryActivity() {
        startActivity(new Intent(getActivity(), (Class<?>) DiscoveryActivityV2.class));
    }

    private void showFabIfNeccessary() {
        if (GBApplication.getPrefs().getBoolean("display_add_device_fab", true)) {
            this.fab.show();
        } else if (this.deviceManager.getDevices().size() < 1) {
            this.fab.show();
        } else {
            this.fab.hide();
        }
    }

    @Override // androidx.fragment.app.Fragment
    public void onDestroy() {
        if (this.deviceListView != null) {
            unregisterForContextMenu(this.deviceListView);
        }
        LocalBroadcastManager.getInstance(requireContext()).unregisterReceiver(this.mReceiver);
        super.onDestroy();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public DailyTotals getSteps(GBDevice device, DBHandler db) {
        Calendar day = GregorianCalendar.getInstance();
        return DailyTotals.getDailyTotalsForDevice(device, day, db);
    }

    public void refreshPairedDevices() {
        if (this.mGBDeviceAdapter != null) {
            this.mGBDeviceAdapter.rebuildFolders();
            this.mGBDeviceAdapter.notifyDataSetChanged();
        }
    }

    public void refreshSingleDevice(GBDevice device) {
        if (this.mGBDeviceAdapter != null) {
            this.mGBDeviceAdapter.refreshSingleDevice(device);
        }
    }

    public RefreshTask createRefreshTask(String task, Context context, GBDevice device) {
        return new RefreshTask(task, context, device);
    }

    /* loaded from: classes5.dex */
    public class RefreshTask extends DBAccess {
        private final GBDevice device;

        public RefreshTask(String task, Context context, GBDevice device) {
            super(task, context);
            this.device = device;
        }

        @Override // id.icapps.savera.database.DBAccess
        protected void doInBackground(DBHandler db) {
            if (this.device != null) {
                updateDevice(db, this.device);
                return;
            }
            for (GBDevice gbDevice : DevicesFragment.this.deviceList) {
                updateDevice(db, gbDevice);
            }
        }

        private void updateDevice(DBHandler db, GBDevice gbDevice) {
            DeviceCoordinator coordinator = gbDevice.getDeviceCoordinator();
            boolean showActivityCard = GBApplication.getDevicePrefs(gbDevice).getBoolean(DeviceSettingsPreferenceConst.PREFS_ACTIVITY_IN_DEVICE_CARD, true);
            if (coordinator.supportsActivityTracking() && showActivityCard) {
                DailyTotals stepsAndSleepData = DevicesFragment.this.getSteps(gbDevice, db);
                DevicesFragment.this.deviceActivityHashMap.put(gbDevice.getAddress(), stepsAndSleepData);
            }
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // id.icapps.savera.database.DBAccess, android.os.AsyncTask
        public void onPostExecute(Object o) {
            if (this.device != null) {
                DevicesFragment.this.refreshSingleDevice(this.device);
            } else {
                DevicesFragment.this.refreshPairedDevices();
            }
        }
    }
}
