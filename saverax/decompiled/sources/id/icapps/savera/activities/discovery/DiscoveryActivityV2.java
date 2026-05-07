package id.icapps.savera.activities.discovery;

import android.R;
import android.app.Activity;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothManager;
import android.bluetooth.le.BluetoothLeScanner;
import android.bluetooth.le.ScanCallback;
import android.bluetooth.le.ScanFilter;
import android.bluetooth.le.ScanRecord;
import android.bluetooth.le.ScanResult;
import android.bluetooth.le.ScanSettings;
import android.content.BroadcastReceiver;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.location.LocationManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.os.ParcelUuid;
import android.os.Parcelable;
import android.text.TextUtils;
import android.util.Pair;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.SpinnerAdapter;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.MenuProvider;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.AbstractGBActivity;
import id.icapps.savera.activities.DebugActivity;
import id.icapps.savera.activities.devicesettings.DeviceSettingsActivity;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.activities.discovery.GBScanEventProcessor;
import id.icapps.savera.adapter.DeviceCandidateAdapter;
import id.icapps.savera.adapter.SpinnerWithIconAdapter;
import id.icapps.savera.adapter.SpinnerWithIconItem;
import id.icapps.savera.devices.DeviceCoordinator;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.impl.GBDeviceCandidate;
import id.icapps.savera.model.DeviceType;
import id.icapps.savera.util.AndroidUtils;
import id.icapps.savera.util.BondingInterface;
import id.icapps.savera.util.BondingUtil;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.DeviceHelper;
import id.icapps.savera.util.Prefs;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.util.Objects;

/* loaded from: classes9.dex */
public class DiscoveryActivityV2 extends AbstractGBActivity implements AdapterView.OnItemClickListener, AdapterView.OnItemLongClickListener, BondingInterface, GBScanEventProcessor.Callback, MenuProvider {
    private static final long LIST_REFRESH_THRESHOLD_MS = 1000;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) DiscoveryActivityV2.class);
    private static final long SCAN_DURATION = 30000;
    private BluetoothAdapter adapter;
    private final ScanCallback bleScanCallback;
    private ProgressBar bluetoothProgress;
    private final BroadcastReceiver bluetoothReceiver;
    private DeviceCandidateAdapter deviceCandidateAdapter;
    private GBDeviceCandidate deviceTarget;
    private boolean scanning;
    private Button startButton;
    private final Handler handler = new Handler();
    private long lastListRefresh = System.currentTimeMillis();
    private long selectedUnsupportedDeviceKey = -1;
    private final Runnable stopRunnable = new Runnable() { // from class: id.icapps.savera.activities.discovery.DiscoveryActivityV2$$ExternalSyntheticLambda6
        @Override // java.lang.Runnable
        public final void run() {
            DiscoveryActivityV2.this.m531xf376b0bb();
        }
    };
    private final GBScanEventProcessor deviceFoundProcessor = new GBScanEventProcessor(this);
    private final ArrayList<GBDeviceCandidate> deviceCandidates = new ArrayList<>();

    @Override // androidx.core.view.MenuProvider
    public /* synthetic */ void onMenuClosed(Menu menu) {
        MenuProvider.CC.$default$onMenuClosed(this, menu);
    }

    @Override // androidx.core.view.MenuProvider
    public /* synthetic */ void onPrepareMenu(Menu menu) {
        MenuProvider.CC.$default$onPrepareMenu(this, menu);
    }

    public DiscoveryActivityV2() {
        this.bleScanCallback = new BleScanCallback();
        this.bluetoothReceiver = new BluetoothReceiver();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$new$0$id-icapps-savera-activities-discovery-DiscoveryActivityV2 */
    public /* synthetic */ void m531xf376b0bb() {
        stopDiscovery();
        LOG.info("Discovery stopped by thread timeout.");
    }

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, android.app.Activity
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        BondingUtil.handleActivityResult(this, requestCode, resultCode, data);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public GBDeviceCandidate getCandidateFromMAC(BluetoothDevice device) {
        Iterator<GBDeviceCandidate> it = this.deviceCandidates.iterator();
        while (it.hasNext()) {
            GBDeviceCandidate candidate = it.next();
            if (candidate.getMacAddress().equals(device.getAddress())) {
                return candidate;
            }
        }
        LOG.warn("This shouldn't happen unless the list somehow emptied itself, device MAC: {}", device.getAddress());
        return null;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        loadSettings();
        setContentView(C1661R.layout.activity_discovery);
        addMenuProvider(this);
        this.startButton = (Button) findViewById(C1661R.id.discovery_start);
        this.startButton.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.discovery.DiscoveryActivityV2$$ExternalSyntheticLambda5
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                DiscoveryActivityV2.this.m532x8d5de8b1(view);
            }
        });
        this.bluetoothProgress = (ProgressBar) findViewById(C1661R.id.discovery_progressbar);
        this.bluetoothProgress.setProgress(0);
        this.bluetoothProgress.setIndeterminate(true);
        this.bluetoothProgress.setVisibility(8);
        this.deviceCandidateAdapter = new DeviceCandidateAdapter(this, this.deviceCandidates);
        ListView deviceCandidatesView = (ListView) findViewById(C1661R.id.discovery_device_candidates_list);
        deviceCandidatesView.setAdapter((ListAdapter) this.deviceCandidateAdapter);
        deviceCandidatesView.setOnItemClickListener(this);
        deviceCandidatesView.setOnItemLongClickListener(this);
        registerBroadcastReceivers();
        checkAndRequestLocationPermission();
        if (!startDiscovery()) {
            finish();
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$1$id-icapps-savera-activities-discovery-DiscoveryActivityV2 */
    public /* synthetic */ void m532x8d5de8b1(View v) {
        toggleDiscovery();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putParcelableArrayList("deviceCandidates", this.deviceCandidates);
    }

    @Override // android.app.Activity
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        List<Parcelable> restoredCandidates = savedInstanceState.getParcelableArrayList("deviceCandidates");
        if (restoredCandidates != null) {
            this.deviceCandidates.clear();
            for (Parcelable p : restoredCandidates) {
                GBDeviceCandidate candidate = (GBDeviceCandidate) p;
                this.deviceCandidates.add(candidate);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        unregisterBroadcastReceivers();
        stopDiscovery();
        super.onDestroy();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onStop() {
        unregisterBroadcastReceivers();
        stopDiscovery();
        super.onStop();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onPause() {
        unregisterBroadcastReceivers();
        stopDiscovery();
        super.onPause();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onResume() {
        loadSettings();
        registerBroadcastReceivers();
        super.onResume();
    }

    private void refreshDeviceList(final boolean throttle) {
        this.handler.post(new Runnable() { // from class: id.icapps.savera.activities.discovery.DiscoveryActivityV2$$ExternalSyntheticLambda7
            @Override // java.lang.Runnable
            public final void run() {
                DiscoveryActivityV2.this.m534xe8ab202c(throttle);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$refreshDeviceList$2$id-icapps-savera-activities-discovery-DiscoveryActivityV2 */
    public /* synthetic */ void m534xe8ab202c(boolean throttle) {
        if (throttle && System.currentTimeMillis() - this.lastListRefresh < 1000) {
            return;
        }
        LOG.debug("Refreshing device list");
        this.deviceCandidates.clear();
        this.deviceCandidates.addAll(this.deviceFoundProcessor.getDevices());
        this.deviceCandidateAdapter.notifyDataSetChanged();
        this.lastListRefresh = System.currentTimeMillis();
    }

    private void toggleDiscovery() {
        if (this.scanning) {
            stopDiscovery();
        } else {
            startDiscovery();
        }
    }

    private boolean startDiscovery() {
        if (this.scanning) {
            LOG.warn("Not starting discovery, because already scanning.");
            return false;
        }
        LOG.info("Starting discovery");
        this.startButton.setText(getString(C1661R.string.discovery_stop_scanning));
        this.deviceFoundProcessor.clear();
        this.deviceFoundProcessor.start();
        refreshDeviceList(false);
        try {
            Set<BluetoothDevice> pairedDevices = BluetoothAdapter.getDefaultAdapter().getBondedDevices();
            for (BluetoothDevice device : pairedDevices) {
                try {
                    Method isConnectedMethod = device.getClass().getMethod("isConnected", new Class[0]);
                    Boolean isConnected = (Boolean) isConnectedMethod.invoke(device, new Object[0]);
                    if (isConnected != null && isConnected.booleanValue()) {
                        LOG.debug("Pre-adding already bonded device {}", device.getAddress());
                        this.deviceFoundProcessor.scheduleProcessing(new GBScanEvent(device, (short) -1, null));
                    }
                } catch (Exception e) {
                    LOG.error("Failed to check whether {} is connected", device.getAddress());
                }
            }
        } catch (SecurityException e2) {
            LOG.error("Failed to pre-add paired devices", (Throwable) e2);
        }
        try {
            if (!ensureBluetoothReady()) {
                C2505GB.toast(this, getString(C1661R.string.discovery_enable_bluetooth), 0, 3);
                return false;
            }
            if (C2505GB.supportsBluetoothLE()) {
                startBTLEDiscovery();
            }
            startBTDiscovery();
            this.bluetoothProgress.setVisibility(0);
            setScanning(true);
            return true;
        } catch (SecurityException e3) {
            LOG.error("SecurityException on startDiscovery");
            this.deviceFoundProcessor.stop();
            return false;
        }
    }

    private void stopDiscovery() {
        LOG.info("Stopping discovery");
        try {
            stopBTDiscovery();
            stopBLEDiscovery();
        } catch (SecurityException e) {
            LOG.error("SecurityException on stopDiscovery");
        }
        setScanning(false);
        this.deviceFoundProcessor.stop();
        this.handler.removeMessages(0, this.stopRunnable);
        refreshDeviceList(false);
    }

    public void setScanning(boolean scanning) {
        this.scanning = scanning;
        if (scanning) {
            this.startButton.setText(getString(C1661R.string.discovery_stop_scanning));
        } else {
            this.startButton.setText(getString(C1661R.string.discovery_start_scanning));
            this.bluetoothProgress.setVisibility(8);
        }
    }

    private void startBTLEDiscovery() {
        LOG.info("Starting BLE discovery");
        this.handler.removeMessages(0, this.stopRunnable);
        this.handler.sendMessageDelayed(getPostMessage(this.stopRunnable), SCAN_DURATION);
        this.adapter.getBluetoothLeScanner().startScan((List<ScanFilter>) null, getScanSettings(), this.bleScanCallback);
        LOG.debug("Bluetooth LE discovery started successfully");
    }

    private void stopBLEDiscovery() {
        if (this.adapter == null) {
            return;
        }
        BluetoothLeScanner bluetoothLeScanner = this.adapter.getBluetoothLeScanner();
        if (bluetoothLeScanner == null) {
            LOG.warn("Could not get BluetoothLeScanner()!");
            return;
        }
        if (this.bleScanCallback == null) {
            LOG.warn("newLeScanCallback == null!");
            return;
        }
        try {
            bluetoothLeScanner.stopScan(this.bleScanCallback);
            LOG.debug("Stopped BLE discovery");
        } catch (NullPointerException e) {
            LOG.warn("Internal NullPointerException when stopping the scan!");
        }
    }

    private void startBTDiscovery() {
        LOG.info("Starting BT discovery");
        try {
            stopBTDiscovery();
        } catch (Exception e) {
        }
        this.handler.removeMessages(0, this.stopRunnable);
        this.handler.sendMessageDelayed(getPostMessage(this.stopRunnable), SCAN_DURATION);
        if (this.adapter.startDiscovery()) {
            LOG.debug("Discovery started successfully");
        } else {
            LOG.error("Discovery starting failed");
        }
    }

    private void stopBTDiscovery() {
        if (this.adapter == null) {
            return;
        }
        this.adapter.cancelDiscovery();
        LOG.info("Stopped BT discovery");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void bluetoothStateChanged(int newState) {
        if (newState == 12) {
            this.adapter = BluetoothAdapter.getDefaultAdapter();
            this.startButton.setEnabled(true);
        } else {
            this.adapter = null;
            this.startButton.setEnabled(false);
            this.bluetoothProgress.setVisibility(8);
        }
    }

    private boolean checkBluetoothAvailable() {
        if (Build.VERSION.SDK_INT >= 31) {
            if (ActivityCompat.checkSelfPermission(getApplicationContext(), "android.permission.BLUETOOTH_SCAN") != 0) {
                LOG.warn("No BLUETOOTH_SCAN permission");
                this.adapter = null;
                return false;
            }
            if (ActivityCompat.checkSelfPermission(getApplicationContext(), "android.permission.BLUETOOTH_CONNECT") != 0) {
                LOG.warn("No BLUETOOTH_CONNECT permission");
                this.adapter = null;
                return false;
            }
        }
        BluetoothManager bluetoothService = (BluetoothManager) getSystemService("bluetooth");
        if (bluetoothService == null) {
            LOG.warn("No bluetooth service available");
            this.adapter = null;
            return false;
        }
        BluetoothAdapter adapter = bluetoothService.getAdapter();
        if (adapter == null) {
            LOG.warn("No bluetooth adapter available");
            this.adapter = null;
            return false;
        }
        if (!adapter.isEnabled()) {
            LOG.warn("Bluetooth not enabled");
            Intent enableBtIntent = new Intent("android.bluetooth.adapter.action.REQUEST_ENABLE");
            startActivity(enableBtIntent);
            this.adapter = null;
            return false;
        }
        this.adapter = adapter;
        return true;
    }

    private boolean ensureBluetoothReady() {
        boolean available = checkBluetoothAvailable();
        this.startButton.setEnabled(available);
        if (available) {
            this.adapter.cancelDiscovery();
            return true;
        }
        return false;
    }

    private static ScanSettings getScanSettings() {
        ScanSettings.Builder builder = new ScanSettings.Builder().setScanMode(2);
        if (Build.VERSION.SDK_INT >= 23) {
            builder.setCallbackType(1);
            builder.setMatchMode(1);
            builder.setNumOfMatches(1);
        }
        if (Build.VERSION.SDK_INT >= 26) {
            builder.setPhy(255);
        }
        return builder.build();
    }

    private List<ScanFilter> getScanFilters() {
        List<ScanFilter> allFilters = new ArrayList<>();
        for (DeviceType deviceType : DeviceType.values()) {
            allFilters.addAll(deviceType.getDeviceCoordinator().createBLEScanFilters());
        }
        return allFilters;
    }

    private Message getPostMessage(Runnable runnable) {
        Message message = Message.obtain(this.handler, runnable);
        message.obj = runnable;
        return message;
    }

    private void showWarnDialog(int message) {
        new MaterialAlertDialogBuilder(getContext()).setMessage(message).setPositiveButton(C1661R.string.f362ok, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.activities.discovery.DiscoveryActivityV2$$ExternalSyntheticLambda4
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                DiscoveryActivityV2.lambda$showWarnDialog$3(dialogInterface, i);
            }
        }).show();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ void lambda$showWarnDialog$3(DialogInterface dialog, int whichButton) {
    }

    private void checkAndRequestLocationPermission() {
        List<String> wantedPermissions = new ArrayList<>();
        if (ActivityCompat.checkSelfPermission(getApplicationContext(), "android.permission.ACCESS_COARSE_LOCATION") != 0) {
            LOG.error("No permission to access coarse location!");
            wantedPermissions.add("android.permission.ACCESS_COARSE_LOCATION");
        }
        if (ActivityCompat.checkSelfPermission(getApplicationContext(), "android.permission.ACCESS_FINE_LOCATION") != 0) {
            LOG.error("No permission to access fine location!");
            wantedPermissions.add("android.permission.ACCESS_FINE_LOCATION");
        }
        if (wantedPermissions.size() > 0) {
            C2505GB.toast(this, getString(C1661R.string.error_no_location_access), 0, 3);
            ActivityCompat.requestPermissions(this, (String[]) wantedPermissions.toArray(new String[0]), 0);
            wantedPermissions.clear();
        }
        if (Build.VERSION.SDK_INT >= 29 && ActivityCompat.checkSelfPermission(getApplicationContext(), "android.permission.ACCESS_BACKGROUND_LOCATION") != 0) {
            LOG.error("No permission to access background location!");
            C2505GB.toast(this, getString(C1661R.string.error_no_location_access), 0, 3);
            ActivityCompat.requestPermissions(this, new String[]{"android.permission.ACCESS_BACKGROUND_LOCATION"}, 0);
        }
        if (Build.VERSION.SDK_INT >= 31) {
            if (ActivityCompat.checkSelfPermission(getApplicationContext(), "android.permission.BLUETOOTH_SCAN") != 0) {
                LOG.error("No permission to access Bluetooth scanning!");
                C2505GB.toast(this, getString(C1661R.string.error_no_bluetooth_scan), 0, 3);
                wantedPermissions.add("android.permission.BLUETOOTH_SCAN");
            }
            if (ActivityCompat.checkSelfPermission(getApplicationContext(), "android.permission.BLUETOOTH_CONNECT") != 0) {
                LOG.error("No permission to access Bluetooth connection!");
                C2505GB.toast(this, getString(C1661R.string.error_no_bluetooth_connect), 0, 3);
                wantedPermissions.add("android.permission.BLUETOOTH_CONNECT");
            }
        }
        if (wantedPermissions.size() > 0) {
            C2505GB.toast(this, getString(C1661R.string.permission_granting_mandatory), 1, 3);
            if (Build.VERSION.SDK_INT < 31) {
                ActivityCompat.requestPermissions(this, (String[]) wantedPermissions.toArray(new String[0]), 0);
            } else {
                ActivityResultLauncher<String[]> requestMultiplePermissionsLauncher = registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), new ActivityResultCallback() { // from class: id.icapps.savera.activities.discovery.DiscoveryActivityV2$$ExternalSyntheticLambda2
                    @Override // androidx.activity.result.ActivityResultCallback
                    public final void onActivityResult(Object obj) {
                        DiscoveryActivityV2.this.m530x1e3cdc43((Map) obj);
                    }
                });
                requestMultiplePermissionsLauncher.launch((String[]) wantedPermissions.toArray(new String[0]));
            }
        }
        LocationManager locationManager = (LocationManager) getSystemService("location");
        try {
            if (!locationManager.isProviderEnabled(C2505GB.NOTIFICATION_CHANNEL_ID_GPS) && !locationManager.isProviderEnabled("network")) {
                C2505GB.toast(this, getString(C1661R.string.require_location_provider), 1, 3);
                startActivity(new Intent("android.settings.LOCATION_SOURCE_SETTINGS"));
                C2505GB.toast(this, getString(C1661R.string.error_location_enabled_mandatory), 0, 3);
                return;
            }
            LOG.debug("Some location provider is enabled, assuming location is enabled");
        } catch (Exception ex) {
            LOG.error("Exception when checking location status", (Throwable) ex);
        }
        LOG.info("Permissions seems to be fine for scanning");
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$checkAndRequestLocationPermission$4$id-icapps-savera-activities-discovery-DiscoveryActivityV2 */
    public /* synthetic */ void m530x1e3cdc43(Map isGranted) {
        if (isGranted.containsValue(false)) {
            C2505GB.toast(this, getString(C1661R.string.permission_granting_mandatory), 1, 3);
        }
    }

    @Override // android.widget.AdapterView.OnItemClickListener
    public void onItemClick(AdapterView<?> parent, View view, int position, long id2) {
        final GBDeviceCandidate deviceCandidate = this.deviceCandidates.get(position);
        if (deviceCandidate == null) {
            LOG.error("Device candidate clicked, but item not found");
            return;
        }
        DeviceType deviceType = DeviceHelper.getInstance().resolveDeviceType(deviceCandidate);
        if (!deviceType.isSupported()) {
            LOG.warn("Unsupported device candidate {}", deviceCandidate);
            copyDetailsToClipboard(deviceCandidate);
            return;
        }
        stopDiscovery();
        final DeviceCoordinator coordinator = deviceType.getDeviceCoordinator();
        LOG.info("Using device candidate {} with coordinator {}", deviceCandidate, coordinator.getClass());
        if (coordinator.getBondingStyle() == 3) {
            SharedPreferences sharedPrefs = GBApplication.getDeviceSpecificSharedPrefs(deviceCandidate.getMacAddress());
            String authKey = sharedPrefs.getString(DeviceSettingsPreferenceConst.PREF_AUTH_KEY, null);
            if (authKey == null || authKey.isEmpty()) {
                showWarnDialog(C1661R.string.discovery_need_to_enter_authkey);
                return;
            } else if (!coordinator.validateAuthKey(authKey)) {
                showWarnDialog(C1661R.string.discovery_entered_invalid_authkey);
                return;
            }
        }
        if (coordinator.suggestUnbindBeforePair() && deviceCandidate.isBonded()) {
            new MaterialAlertDialogBuilder(getContext()).setTitle(C1661R.string.unbind_before_pair_title).setMessage(C1661R.string.unbind_before_pair_message).setIcon(C1661R.drawable.ic_warning_gray).setPositiveButton(C1661R.string.f362ok, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.activities.discovery.DiscoveryActivityV2$$ExternalSyntheticLambda3
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i) {
                    DiscoveryActivityV2.this.m533xcf8b39f6(deviceCandidate, coordinator, dialogInterface, i);
                }
            }).setNegativeButton(R.string.cancel, (DialogInterface.OnClickListener) null).show();
        } else {
            startPair(deviceCandidate, coordinator);
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onItemClick$5$id-icapps-savera-activities-discovery-DiscoveryActivityV2 */
    public /* synthetic */ void m533xcf8b39f6(GBDeviceCandidate deviceCandidate, DeviceCoordinator coordinator, DialogInterface dialog, int whichButton) {
        startPair(deviceCandidate, coordinator);
    }

    private void startPair(GBDeviceCandidate deviceCandidate, DeviceCoordinator coordinator) {
        Class<? extends Activity> pairingActivity = coordinator.getPairingActivity();
        if (pairingActivity != null) {
            Intent intent = new Intent(this, pairingActivity);
            intent.putExtra(DeviceCoordinator.EXTRA_DEVICE_CANDIDATE, deviceCandidate);
            startActivity(intent);
        } else {
            if (coordinator.getBondingStyle() == 0 || coordinator.getBondingStyle() == 4) {
                LOG.info("No bonding needed, according to coordinator, so connecting right away");
                BondingUtil.connectThenComplete(this, deviceCandidate);
                return;
            }
            try {
                this.deviceTarget = deviceCandidate;
                BondingUtil.initiateCorrectBonding(this, deviceCandidate, coordinator);
            } catch (Exception e) {
                LOG.error("Error pairing device {}", deviceCandidate.getMacAddress(), e);
            }
        }
    }

    private void copyDetailsToClipboard(GBDeviceCandidate deviceCandidate) {
        List<String> deviceDetails = new ArrayList<>();
        deviceDetails.add(deviceCandidate.getName());
        deviceDetails.add(deviceCandidate.getMacAddress());
        try {
            for (ParcelUuid uuid : deviceCandidate.getServiceUuids()) {
                deviceDetails.add(uuid.getUuid().toString());
            }
        } catch (Exception e) {
            LOG.error("Error collecting device uuids", (Throwable) e);
        }
        String clipboardData = TextUtils.join(", ", deviceDetails);
        ClipboardManager clipboard = (ClipboardManager) getSystemService("clipboard");
        ClipData clip = ClipData.newPlainText(deviceCandidate.getName(), clipboardData);
        clipboard.setPrimaryClip(clip);
        C2505GB.toast(this, "Device details copied to clipboard", 0, 1);
    }

    @Override // android.widget.AdapterView.OnItemLongClickListener
    public boolean onItemLongClick(AdapterView<?> adapterView, View view, int position, long id2) {
        stopDiscovery();
        GBDeviceCandidate deviceCandidate = this.deviceCandidates.get(position);
        if (deviceCandidate == null) {
            LOG.error("Device candidate clicked, but item not found");
            return true;
        }
        DeviceType deviceType = DeviceHelper.getInstance().resolveDeviceType(deviceCandidate);
        if (!deviceType.isSupported()) {
            showUnsupportedDeviceDialog(deviceCandidate);
            return true;
        }
        DeviceCoordinator coordinator = deviceType.getDeviceCoordinator();
        GBDevice device = DeviceHelper.getInstance().toSupportedDevice(deviceCandidate);
        if (coordinator.getSupportedDeviceSpecificSettings(device) == null) {
            return true;
        }
        Intent startIntent = new Intent(this, (Class<?>) DeviceSettingsActivity.class);
        startIntent.putExtra(GBDevice.EXTRA_DEVICE, device);
        if (coordinator.getBondingStyle() == 3) {
            startIntent.putExtra(DeviceSettingsActivity.MENU_ENTRY_POINT, DeviceSettingsActivity.MENU_ENTRY_POINTS.AUTH_SETTINGS);
        } else {
            startIntent.putExtra(DeviceSettingsActivity.MENU_ENTRY_POINT, DeviceSettingsActivity.MENU_ENTRY_POINTS.DEVICE_SETTINGS);
        }
        startActivity(startIntent);
        return true;
    }

    private void showUnsupportedDeviceDialog(final GBDeviceCandidate deviceCandidate) {
        LOG.info("Unsupported device candidate selected: {}", deviceCandidate);
        Map<String, Pair<Long, Integer>> allDevices = DebugActivity.getAllSupportedDevices(getApplicationContext());
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        ArrayList<SpinnerWithIconItem> deviceListArray = new ArrayList<>();
        for (Map.Entry<String, Pair<Long, Integer>> item : allDevices.entrySet()) {
            deviceListArray.add(new SpinnerWithIconItem(item.getKey(), (Long) item.getValue().first, ((Integer) item.getValue().second).intValue()));
        }
        SpinnerWithIconAdapter deviceListAdapter = new SpinnerWithIconAdapter(this, C1661R.layout.spinner_with_image_layout, C1661R.id.spinner_item_text, deviceListArray);
        Spinner deviceListSpinner = new Spinner(this);
        deviceListSpinner.setAdapter((SpinnerAdapter) deviceListAdapter);
        deviceListSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() { // from class: id.icapps.savera.activities.discovery.DiscoveryActivityV2.1
            @Override // android.widget.AdapterView.OnItemSelectedListener
            public void onItemSelected(AdapterView<?> parent, View view, int pos, long id2) {
                SpinnerWithIconItem selectedItem = (SpinnerWithIconItem) parent.getItemAtPosition(pos);
                DiscoveryActivityV2.this.selectedUnsupportedDeviceKey = selectedItem.getId().longValue();
            }

            @Override // android.widget.AdapterView.OnItemSelectedListener
            public void onNothingSelected(AdapterView<?> arg0) {
            }
        });
        linearLayout.addView(deviceListSpinner);
        LinearLayout macLayout = new LinearLayout(this);
        macLayout.setOrientation(0);
        macLayout.setPadding(20, 0, 20, 0);
        linearLayout.addView(macLayout);
        new MaterialAlertDialogBuilder(this).setCancelable(true).setTitle(C1661R.string.add_test_device).setView((View) linearLayout).setPositiveButton(C1661R.string.f362ok, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.activities.discovery.DiscoveryActivityV2$$ExternalSyntheticLambda0
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                DiscoveryActivityV2.this.m535x3bda3f7(deviceCandidate, dialogInterface, i);
            }
        }).setNegativeButton(C1661R.string.Cancel, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.activities.discovery.DiscoveryActivityV2$$ExternalSyntheticLambda1
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                DiscoveryActivityV2.lambda$showUnsupportedDeviceDialog$7(dialogInterface, i);
            }
        }).show();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$showUnsupportedDeviceDialog$6$id-icapps-savera-activities-discovery-DiscoveryActivityV2 */
    public /* synthetic */ void m535x3bda3f7(GBDeviceCandidate deviceCandidate, DialogInterface dialog, int which) {
        if (this.selectedUnsupportedDeviceKey != -1) {
            DebugActivity.createTestDevice(this, this.selectedUnsupportedDeviceKey, deviceCandidate.getMacAddress(), deviceCandidate.getName());
            finish();
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ void lambda$showUnsupportedDeviceDialog$7(DialogInterface dialog, int which) {
    }

    @Override // id.icapps.savera.util.BondingInterface
    public void onBondingComplete(boolean success) {
        finish();
    }

    @Override // id.icapps.savera.util.BondingInterface
    public GBDeviceCandidate getCurrentTarget() {
        return this.deviceTarget;
    }

    @Override // id.icapps.savera.util.BondingInterface
    public String getMacAddress() {
        return this.deviceTarget.getDevice().getAddress();
    }

    @Override // id.icapps.savera.util.BondingInterface
    public boolean getAttemptToConnect() {
        return true;
    }

    @Override // id.icapps.savera.util.BondingInterface
    public void registerBroadcastReceivers() {
        IntentFilter bluetoothIntents = new IntentFilter();
        bluetoothIntents.addAction("android.bluetooth.device.action.FOUND");
        bluetoothIntents.addAction("android.bluetooth.device.action.UUID");
        bluetoothIntents.addAction("android.bluetooth.device.action.BOND_STATE_CHANGED");
        bluetoothIntents.addAction("android.bluetooth.adapter.action.DISCOVERY_STARTED");
        bluetoothIntents.addAction("android.bluetooth.adapter.action.STATE_CHANGED");
        ContextCompat.registerReceiver(this, this.bluetoothReceiver, bluetoothIntents, 2);
    }

    @Override // id.icapps.savera.util.BondingInterface
    public void unregisterBroadcastReceivers() {
        AndroidUtils.safeUnregisterBroadcastReceiver(this, this.bluetoothReceiver);
    }

    @Override // id.icapps.savera.util.BondingInterface
    public Context getContext() {
        return this;
    }

    private void loadSettings() {
        Prefs prefs = GBApplication.getPrefs();
        this.deviceFoundProcessor.setDiscoverUnsupported(prefs.getBoolean("discover_unsupported_devices", false));
    }

    @Override // id.icapps.savera.activities.discovery.GBScanEventProcessor.Callback
    public void onDeviceChanged() {
        refreshDeviceList(true);
    }

    @Override // androidx.core.view.MenuProvider
    public void onCreateMenu(Menu menu, MenuInflater menuInflater) {
        menuInflater.inflate(C1661R.menu.menu_discovery, menu);
    }

    @Override // androidx.core.view.MenuProvider
    public boolean onMenuItemSelected(MenuItem menuItem) {
        int itemId = menuItem.getItemId();
        if (itemId == C1661R.id.prefs_discovery_pairing) {
            Intent intent = new Intent(this, (Class<?>) DiscoveryPairingPreferenceActivity.class);
            startActivity(intent);
            return true;
        }
        return false;
    }

    /* loaded from: classes9.dex */
    private final class BluetoothReceiver extends BroadcastReceiver {
        private BluetoothReceiver() {
        }

        /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
        /* JADX WARN: Multi-variable type inference failed */
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            char c;
            String str = (String) Objects.requireNonNull(intent.getAction());
            switch (str.hashCode()) {
                case -1530327060:
                    if (str.equals("android.bluetooth.adapter.action.STATE_CHANGED")) {
                        c = 1;
                        break;
                    }
                    c = 65535;
                    break;
                case -377527494:
                    if (str.equals("android.bluetooth.device.action.UUID")) {
                        c = 3;
                        break;
                    }
                    c = 65535;
                    break;
                case 6759640:
                    if (str.equals("android.bluetooth.adapter.action.DISCOVERY_STARTED")) {
                        c = 0;
                        break;
                    }
                    c = 65535;
                    break;
                case 1167529923:
                    if (str.equals("android.bluetooth.device.action.FOUND")) {
                        c = 2;
                        break;
                    }
                    c = 65535;
                    break;
                case 2116862345:
                    if (str.equals("android.bluetooth.device.action.BOND_STATE_CHANGED")) {
                        c = 4;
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
                    DiscoveryActivityV2.LOG.debug("ACTION_DISCOVERY_STARTED");
                    return;
                case 1:
                    DiscoveryActivityV2.LOG.debug("ACTION_STATE_CHANGED ");
                    DiscoveryActivityV2.this.bluetoothStateChanged(intent.getIntExtra("android.bluetooth.adapter.extra.STATE", 10));
                    return;
                case 2:
                    BluetoothDevice device = (BluetoothDevice) intent.getParcelableExtra("android.bluetooth.device.extra.DEVICE");
                    if (device == null) {
                        DiscoveryActivityV2.LOG.warn("ACTION_FOUND with null device");
                        return;
                    }
                    DiscoveryActivityV2.LOG.debug("ACTION_FOUND {}", device.getAddress());
                    short rssi = intent.getShortExtra("android.bluetooth.device.extra.RSSI", (short) 0);
                    DiscoveryActivityV2.this.deviceFoundProcessor.scheduleProcessing(new GBScanEvent(device, rssi, null));
                    return;
                case 3:
                    BluetoothDevice device2 = (BluetoothDevice) intent.getParcelableExtra("android.bluetooth.device.extra.DEVICE");
                    if (device2 == null) {
                        DiscoveryActivityV2.LOG.warn("ACTION_UUID with null device");
                        return;
                    }
                    DiscoveryActivityV2.LOG.debug("ACTION_UUID {}", device2.getAddress());
                    short rssi2 = intent.getShortExtra("android.bluetooth.device.extra.RSSI", (short) 0);
                    Parcelable[] uuids = intent.getParcelableArrayExtra("android.bluetooth.device.extra.UUID");
                    ParcelUuid[] uuids2 = AndroidUtils.toParcelUuids(uuids);
                    DiscoveryActivityV2.this.deviceFoundProcessor.scheduleProcessing(new GBScanEvent(device2, rssi2, uuids2));
                    return;
                case 4:
                    DiscoveryActivityV2.LOG.debug("ACTION_BOND_STATE_CHANGED");
                    BluetoothDevice device3 = (BluetoothDevice) intent.getParcelableExtra("android.bluetooth.device.extra.DEVICE");
                    if (device3 != null) {
                        int bondState = intent.getIntExtra("android.bluetooth.device.extra.BOND_STATE", 10);
                        DiscoveryActivityV2.LOG.debug("Bond state: {}", Integer.valueOf(bondState));
                        if (bondState == 12) {
                            BondingUtil.handleDeviceBonded((BondingInterface) context, DiscoveryActivityV2.this.getCandidateFromMAC(device3));
                            return;
                        }
                        return;
                    }
                    return;
                default:
                    return;
            }
        }
    }

    /* loaded from: classes9.dex */
    private final class BleScanCallback extends ScanCallback {
        private BleScanCallback() {
        }

        @Override // android.bluetooth.le.ScanCallback
        public void onScanResult(int callbackType, ScanResult result) {
            List<ParcelUuid> serviceUuids;
            super.onScanResult(callbackType, result);
            try {
                ScanRecord scanRecord = result.getScanRecord();
                ParcelUuid[] uuids = null;
                if (scanRecord != null && (serviceUuids = scanRecord.getServiceUuids()) != null) {
                    uuids = (ParcelUuid[]) serviceUuids.toArray(new ParcelUuid[0]);
                }
                BluetoothDevice device = result.getDevice();
                short rssi = (short) result.getRssi();
                DiscoveryActivityV2.LOG.debug("BLE result: {}, {}, {}", device.getAddress(), Integer.valueOf(scanRecord != null ? scanRecord.getBytes().length : -1), Short.valueOf(rssi));
                DiscoveryActivityV2.this.deviceFoundProcessor.scheduleProcessing(new GBScanEvent(device, rssi, uuids));
            } catch (Exception e) {
                DiscoveryActivityV2.LOG.warn("Error handling BLE scan result", (Throwable) e);
            }
        }
    }
}
