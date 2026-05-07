package id.icapps.savera.activities;

import static id.icapps.savera.util.GB.toast;

import android.Manifest;
import android.app.Activity;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothManager;
import android.bluetooth.le.BluetoothLeScanner;
import android.bluetooth.le.ScanCallback;
import android.bluetooth.le.ScanRecord;
import android.bluetooth.le.ScanResult;
import android.bluetooth.le.ScanSettings;
import android.content.BroadcastReceiver;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.location.LocationManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.os.ParcelUuid;
import android.os.Parcelable;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.Pair;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.annotation.RequiresPermission;
import androidx.annotation.StringRes;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.WindowCompat;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import org.json.JSONException;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import id.icapps.savera.GBApplication;
import id.icapps.savera.Http;
import id.icapps.savera.LocalStorage;
import id.icapps.savera.R;
import id.icapps.savera.ApiRouteManager;
import id.icapps.savera.activities.discovery.GBScanEvent;
import id.icapps.savera.activities.discovery.GBScanEventProcessor;
import id.icapps.savera.adapter.ScanBluetoothAdapter;
import id.icapps.savera.adapter.SpinnerWithIconAdapter;
import id.icapps.savera.adapter.SpinnerWithIconItem;
import id.icapps.savera.devices.DeviceCoordinator;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.impl.GBDeviceCandidate;
import id.icapps.savera.model.DeviceType;
import id.icapps.savera.util.AndroidUtils;
import id.icapps.savera.util.BondingInterface;
import id.icapps.savera.util.BondingUtil;
import id.icapps.savera.util.DeviceHelper;
import id.icapps.savera.util.GB;
import id.icapps.savera.util.Prefs;

public class ScanBluetooth extends AbstractGBActivity implements AdapterView.OnItemClickListener,
        AdapterView.OnItemLongClickListener,
        BondingInterface,
        GBScanEventProcessor.Callback {
    private static final Logger LOG = LoggerFactory.getLogger(ScanBluetooth.class);

    private final Handler handler = new Handler();

    private static final long SCAN_DURATION = 30000; // 30s
    private static final long LIST_REFRESH_THRESHOLD_MS = 1000L;
    private static final long MANUAL_TAP_WINDOW_MS = 2000L;
    private static final int REQUEST_SCAN_PAIR_BARCODE = 8801;
    private static final String PREF_MANUAL_AUTHKEY_MODE = "manual_authkey_mode";
    private static final String PREF_AUTHKEY_INITIALIZED = "authkey_initialized";
    private static final String PREF_AUTHKEY_LAST = "authkey_last";
    private static final String PREF_AUTHKEY_LAST_FINGERPRINT = "authkey_last_fingerprint";
    private static final boolean FORCE_SERVER_AUTHKEY_ONLINE = false;
    private long lastListRefresh = System.currentTimeMillis();
    private int titleTapCount = 0;
    private long lastTitleTapTs = 0L;
    private boolean manualAuthkeyMode = false;
    private boolean offlineDeviceMode = false;
    private boolean authKeyFetchInProgress = false;
    private LocalStorage localStorage;

    private final ScanCallback bleScanCallback = new BleScanCallback();

    private ProgressBar bluetoothProgress;

    private ScanBluetoothAdapter deviceCandidateAdapter;
    private GBDeviceCandidate deviceTarget;
    private BluetoothAdapter adapter;

    private Button startButton;
    private Button barcodeButton;
    private boolean scanning;

    private long selectedUnsupportedDeviceKey = DebugActivity.SELECT_DEVICE;

    private final Runnable stopRunnable = () -> {
        stopDiscovery();
        LOG.info("Discovery stopped by thread timeout.");
    };

    private final BroadcastReceiver bluetoothReceiver = new BluetoothReceiver();

    private final GBScanEventProcessor deviceFoundProcessor = new GBScanEventProcessor(this);

    // Array to back the adapter for the UI
    private final ArrayList<GBDeviceCandidate> deviceCandidates = new ArrayList<>();

    @RequiresApi(Build.VERSION_CODES.O)
    @Override
    public void onActivityResult(final int requestCode, final int resultCode, final Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_SCAN_PAIR_BARCODE) {
            if (resultCode == RESULT_OK && data != null) {
                final String rawValue = data.getStringExtra(BarcodePairingScannerActivity.EXTRA_BARCODE_RESULT);
                handleScannedPairingCode(rawValue);
            }
            return;
        }
        BondingUtil.handleActivityResult(this, requestCode, resultCode, data);
    }

    @Nullable
    private GBDeviceCandidate getCandidateFromMAC(final BluetoothDevice device) {
        for (final GBDeviceCandidate candidate : deviceCandidates) {
            if (candidate.getMacAddress().equals(device.getAddress())) {
                return candidate;
            }
        }
        LOG.warn("This shouldn't happen unless the list somehow emptied itself, device MAC: {}", device.getAddress());
        return null;
    }

    @Override
    protected void onCreate(final Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.scan_bluetooth);
        Objects.requireNonNull(getSupportActionBar()).hide();
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView()).setAppearanceLightStatusBars(true);

        localStorage = new LocalStorage(this);
        loadSettings();
        loadManualAuthkeyMode();

        startButton = findViewById(R.id.discovery_start);
        startButton.setOnClickListener(v -> toggleDiscovery());
        barcodeButton = findViewById(R.id.btnScanBarcode);
        barcodeButton.setOnClickListener(v -> launchBarcodeScanner());

        bluetoothProgress = findViewById(R.id.discovery_progressbar);
        bluetoothProgress.setProgress(0);
        bluetoothProgress.setIndeterminate(true);
        bluetoothProgress.setVisibility(View.GONE);

        deviceCandidateAdapter = new ScanBluetoothAdapter(this, deviceCandidates);

        final ListView deviceCandidatesView = findViewById(R.id.discovery_device_candidates_list);
        deviceCandidatesView.setAdapter(deviceCandidateAdapter);
        deviceCandidatesView.setOnItemClickListener(this);
        deviceCandidatesView.setOnItemLongClickListener(this);

        registerBroadcastReceivers();

        checkAndRequestLocationPermission();

        ImageButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });

        View tvScanTitle = findViewById(R.id.tvScanTitle);
        tvScanTitle.setOnClickListener(v -> handleTitleTap());

        if (!startDiscovery()) {
            /* if we couldn't start scanning, go back to the main page.
            A toast will have been shown explaining what's wrong */
            finish();
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull final Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putParcelableArrayList("deviceCandidates", deviceCandidates);
    }

    @Override
    protected void onRestoreInstanceState(@NonNull final Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        final List<Parcelable> restoredCandidates = savedInstanceState.getParcelableArrayList("deviceCandidates");
        if (restoredCandidates != null) {
            deviceCandidates.clear();
            for (final Parcelable p : restoredCandidates) {
                final GBDeviceCandidate candidate = (GBDeviceCandidate) p;
                deviceCandidates.add(candidate);
            }
        }
    }

    @Override
    protected void onDestroy() {
        unregisterBroadcastReceivers();
        stopDiscovery();
        super.onDestroy();
    }

    @Override
    protected void onStop() {
        unregisterBroadcastReceivers();
        stopDiscovery();
        super.onStop();
    }

    @Override
    protected void onPause() {
        unregisterBroadcastReceivers();
        stopDiscovery();
        super.onPause();
    }

    @Override
    protected void onResume() {
        loadSettings();
        registerBroadcastReceivers();
        super.onResume();
    }

    private void refreshDeviceList(final boolean throttle) {
        handler.post(() -> {
            if (throttle && System.currentTimeMillis() - lastListRefresh < LIST_REFRESH_THRESHOLD_MS) {
                return;
            }

            LOG.debug("Refreshing device list");

            // Clear and re-populate the list. deviceFoundProcessor keeps insertion order, so newer devices
            // will still be at the end
            deviceCandidates.clear();
            deviceCandidates.addAll(deviceFoundProcessor.getDevices());

            deviceCandidateAdapter.notifyDataSetChanged();

            lastListRefresh = System.currentTimeMillis();
        });
    }

    private void toggleDiscovery() {
        if (scanning) {
            stopDiscovery();
        } else {
            startDiscovery();
        }
    }

    private boolean startDiscovery() {
        if (scanning) {
            LOG.warn("Not starting discovery, because already scanning.");
            return false;
        }

        LOG.info("Starting discovery");
        startButton.setText(getString(R.string.discovery_stop_scanning));

        deviceFoundProcessor.clear();
        deviceFoundProcessor.start();

        refreshDeviceList(false);

        // Pre-add currently connected devices, as those will not trigger discovery events
        // Paired devices that are not connected do not need to be added, as those will be discovered
        try {
            final Set<BluetoothDevice> pairedDevices = BluetoothAdapter.getDefaultAdapter().getBondedDevices();
            for (final BluetoothDevice device : pairedDevices) {
                try {
                    final Method isConnectedMethod = device.getClass().getMethod("isConnected");
                    final Boolean isConnected = (Boolean) isConnectedMethod.invoke(device);
                    if (isConnected != null && isConnected) {
                        LOG.debug("Pre-adding already bonded device {}", device.getAddress());
                        deviceFoundProcessor.scheduleProcessing(new GBScanEvent(device, (short) -1, null));
                    }
                } catch (final Exception e) {
                    LOG.error("Failed to check whether {} is connected", device.getAddress());
                }
            }
        } catch (final SecurityException e) {
            LOG.error("Failed to pre-add paired devices", e);
        }

        try {
            if (!ensureBluetoothReady()) {
                toast(ScanBluetooth.this, getString(R.string.discovery_enable_bluetooth), Toast.LENGTH_SHORT, GB.ERROR);
                return false;
            }

            if (GB.supportsBluetoothLE()) {
                startBTLEDiscovery();
            }
            startBTDiscovery();

            bluetoothProgress.setVisibility(View.VISIBLE);
        } catch (final SecurityException e) {
            LOG.error("SecurityException on startDiscovery");
            deviceFoundProcessor.stop();
            return false;
        }

        setScanning(true);

        return true;
    }

    private void stopDiscovery() {
        LOG.info("Stopping discovery");
        try {
            stopBTDiscovery();
            stopBLEDiscovery();
        } catch (final SecurityException e) {
            LOG.error("SecurityException on stopDiscovery");
        }
        setScanning(false);
        deviceFoundProcessor.stop();
        handler.removeMessages(0, stopRunnable);

        // Refresh the device list one last time when finishing
        refreshDeviceList(false);
    }

    public void setScanning(final boolean scanning) {
        this.scanning = scanning;
        if (scanning) {
            startButton.setText(getString(R.string.discovery_stop_scanning));
        } else {
            startButton.setText(getString(R.string.discovery_start_scanning));
            bluetoothProgress.setVisibility(View.GONE);
        }
    }

    @RequiresPermission("android.permission.BLUETOOTH_SCAN")
    private void startBTLEDiscovery() {
        LOG.info("Starting BLE discovery");

        handler.removeMessages(0, stopRunnable);
        handler.sendMessageDelayed(getPostMessage(stopRunnable), SCAN_DURATION);

        // Filters being non-null would be a very good idea with background scan, but in this case,
        // not really required.
        // TODO getScanFilters maybe
        adapter.getBluetoothLeScanner().startScan(null, getScanSettings(), bleScanCallback);

        LOG.debug("Bluetooth LE discovery started successfully");
    }

    @RequiresPermission("android.permission.BLUETOOTH_SCAN")
    private void stopBLEDiscovery() {
        if (adapter == null) {
            return;
        }

        final BluetoothLeScanner bluetoothLeScanner = adapter.getBluetoothLeScanner();
        if (bluetoothLeScanner == null) {
            LOG.warn("Could not get BluetoothLeScanner()!");
            return;
        }

        if (bleScanCallback == null) {
            LOG.warn("newLeScanCallback == null!");
            return;
        }

        try {
            bluetoothLeScanner.stopScan(bleScanCallback);
        } catch (final NullPointerException e) {
            LOG.warn("Internal NullPointerException when stopping the scan!");
            return;
        }

        LOG.debug("Stopped BLE discovery");
    }

    /**
     * Starts a regular Bluetooth scan
     */
    @RequiresPermission("android.permission.BLUETOOTH_SCAN")
    private void startBTDiscovery() {
        LOG.info("Starting BT discovery");
        try {
            // LineageOS quirk, can't stop scan properly,
            // if scan has been started by something else
            stopBTDiscovery();
        } catch (final Exception ignored) {
        }
        handler.removeMessages(0, stopRunnable);
        handler.sendMessageDelayed(getPostMessage(stopRunnable), SCAN_DURATION);

        if (adapter.startDiscovery()) {
            LOG.debug("Discovery started successfully");
        } else {
            LOG.error("Discovery starting failed");
        }
    }

    @RequiresPermission("android.permission.BLUETOOTH_SCAN")
    private void stopBTDiscovery() {
        if (adapter == null) return;
        adapter.cancelDiscovery();
        LOG.info("Stopped BT discovery");
    }

    private void bluetoothStateChanged(final int newState) {
        if (newState == BluetoothAdapter.STATE_ON) {
            this.adapter = BluetoothAdapter.getDefaultAdapter();
            startButton.setEnabled(true);
        } else {
            this.adapter = null;
            startButton.setEnabled(false);
            bluetoothProgress.setVisibility(View.GONE);
        }
    }

    private boolean checkBluetoothAvailable() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (ActivityCompat.checkSelfPermission(getApplicationContext(), Manifest.permission.BLUETOOTH_SCAN) != PackageManager.PERMISSION_GRANTED) {
                LOG.warn("No BLUETOOTH_SCAN permission");
                this.adapter = null;
                return false;
            }
            if (ActivityCompat.checkSelfPermission(getApplicationContext(), Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
                LOG.warn("No BLUETOOTH_CONNECT permission");
                this.adapter = null;
                return false;
            }
        }

        final BluetoothManager bluetoothService = (BluetoothManager) getSystemService(BLUETOOTH_SERVICE);
        if (bluetoothService == null) {
            LOG.warn("No bluetooth service available");
            this.adapter = null;
            return false;
        }

        final BluetoothAdapter adapter = bluetoothService.getAdapter();
        if (adapter == null) {
            LOG.warn("No bluetooth adapter available");
            this.adapter = null;
            return false;
        }

        if (!adapter.isEnabled()) {
            LOG.warn("Bluetooth not enabled");
            final Intent enableBtIntent = new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);
            startActivity(enableBtIntent);
            this.adapter = null;
            return false;
        }

        this.adapter = adapter;
        return true;
    }

    @RequiresPermission("android.permission.BLUETOOTH_SCAN")
    private boolean ensureBluetoothReady() {
        final boolean available = checkBluetoothAvailable();
        startButton.setEnabled(available);

        if (available) {
            adapter.cancelDiscovery();
            // must not return the result of cancelDiscovery()
            // appears to return false when currently not scanning
            return true;
        }
        return false;
    }

    private static ScanSettings getScanSettings() {
        final ScanSettings.Builder builder = new ScanSettings.Builder()
                .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            builder.setCallbackType(ScanSettings.CALLBACK_TYPE_ALL_MATCHES);
            builder.setMatchMode(ScanSettings.MATCH_MODE_AGGRESSIVE);
            builder.setNumOfMatches(ScanSettings.MATCH_NUM_ONE_ADVERTISEMENT);
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            builder.setPhy(ScanSettings.PHY_LE_ALL_SUPPORTED);
        }

        return builder.build();
    }

    private Message getPostMessage(final Runnable runnable) {
        final Message message = Message.obtain(handler, runnable);
        message.obj = runnable;
        return message;
    }

    private interface ManualAuthkeyCallback {
        void onSaved(GBDeviceCandidate deviceCandidate);
    }

    private interface ServerAuthkeyCallback {
        void onSuccess(GBDeviceCandidate deviceCandidate);
    }

    private String buildDeviceFingerprint(final GBDeviceCandidate deviceCandidate, final DeviceCoordinator coordinator) {
        final String name = deviceCandidate != null && deviceCandidate.getName() != null
                ? deviceCandidate.getName().trim().toLowerCase()
                : "unknown";
        final String type = coordinator != null ? coordinator.getClass().getSimpleName() : "unknown";
        return type + "|" + name;
    }

    private void persistAuthKeyLocally(final GBDeviceCandidate deviceCandidate,
                                       final DeviceCoordinator coordinator,
                                       final String authKey) {
        if (deviceCandidate == null || TextUtils.isEmpty(authKey)) {
            return;
        }

        final SharedPreferences sharedPrefs = GBApplication.getDeviceSpecificSharedPrefs(deviceCandidate.getMacAddress());
        if (sharedPrefs != null) {
            sharedPrefs.edit()
                    .putString("authkey", authKey)
                    .putBoolean(PREF_AUTHKEY_INITIALIZED, true)
                    .apply();
        }

        final SharedPreferences appPrefs = GBApplication.getPrefs().getPreferences();
        appPrefs.edit()
                .putString(PREF_AUTHKEY_LAST, authKey)
                .putString(PREF_AUTHKEY_LAST_FINGERPRINT, buildDeviceFingerprint(deviceCandidate, coordinator))
                .apply();
    }

    private String getEffectiveLocalAuthKey(final GBDeviceCandidate deviceCandidate, final DeviceCoordinator coordinator) {
        if (FORCE_SERVER_AUTHKEY_ONLINE && !offlineDeviceMode && !manualAuthkeyMode) {
            return null;
        }
        if (deviceCandidate == null) {
            return null;
        }

        final SharedPreferences sharedPrefs = GBApplication.getDeviceSpecificSharedPrefs(deviceCandidate.getMacAddress());
        String authKey = sharedPrefs != null ? sharedPrefs.getString("authkey", null) : null;
        if (!TextUtils.isEmpty(authKey)) {
            return authKey.trim();
        }

        final SharedPreferences appPrefs = GBApplication.getPrefs().getPreferences();
        final String cachedFingerprint = appPrefs.getString(PREF_AUTHKEY_LAST_FINGERPRINT, "");
        final String currentFingerprint = buildDeviceFingerprint(deviceCandidate, coordinator);
        final String cachedAuthKey = appPrefs.getString(PREF_AUTHKEY_LAST, "");
        if (!TextUtils.isEmpty(cachedAuthKey) && TextUtils.equals(cachedFingerprint, currentFingerprint)) {
            if (sharedPrefs != null) {
                sharedPrefs.edit().putString("authkey", cachedAuthKey).putBoolean(PREF_AUTHKEY_INITIALIZED, true).apply();
            }
            return cachedAuthKey.trim();
        }

        if (!TextUtils.isEmpty(cachedAuthKey) && prefersLocalAuthKeyForCoordinator(coordinator)) {
            if (sharedPrefs != null) {
                sharedPrefs.edit().putString("authkey", cachedAuthKey).putBoolean(PREF_AUTHKEY_INITIALIZED, true).apply();
            }
            return cachedAuthKey.trim();
        }

        return null;
    }

    private boolean prefersLocalAuthKeyForCoordinator(final DeviceCoordinator coordinator) {
        if (coordinator == null) {
            return false;
        }
        final String coordinatorName = coordinator.getClass().getName().toLowerCase(Locale.ROOT);
        return coordinatorName.contains(".xiaomi.") || coordinatorName.contains(".huami.");
    }

    private boolean canFetchAuthKeyFromServer(final SharedPreferences sharedPrefs) {
        if (offlineDeviceMode) {
            return false;
        }
        if (manualAuthkeyMode) {
            return false;
        }
        if (FORCE_SERVER_AUTHKEY_ONLINE) {
            return true;
        }
        if (sharedPrefs != null) {
            final String localAuthKey = sharedPrefs.getString("authkey", "");
            if (!TextUtils.isEmpty(localAuthKey)) {
                return false;
            }
        }
        final SharedPreferences appPrefs = GBApplication.getPrefs().getPreferences();
        final String lastAuthKey = appPrefs.getString(PREF_AUTHKEY_LAST, "");
        if (!TextUtils.isEmpty(lastAuthKey)) {
            return false;
        }
        if (sharedPrefs == null) {
            return true;
        }
        // Server fetch only for first initialization. Once initialized, we keep local-only flow.
        return !sharedPrefs.getBoolean(PREF_AUTHKEY_INITIALIZED, false);
    }

    private void showManualAuthkeyDialog(final GBDeviceCandidate deviceCandidate,
                                         final DeviceCoordinator coordinator,
                                         final ManualAuthkeyCallback callback) {
        final EditText input = new EditText(this);
        input.setHint("Masukkan authkey");
        input.setSingleLine(true);
        final SharedPreferences sharedPrefs = GBApplication.getDeviceSpecificSharedPrefs(deviceCandidate.getMacAddress());
        final String current = sharedPrefs.getString("authkey", "");
        if (!TextUtils.isEmpty(current)) {
            input.setText(current);
            input.setSelection(current.length());
        }

        new MaterialAlertDialogBuilder(this)
                .setTitle("Input Manual Authkey")
                .setMessage("Masukkan authkey untuk perangkat ini.")
                .setView(input)
                .setPositiveButton(R.string.ok, (dialog, which) -> {
                    String authKey = input.getText() == null ? "" : input.getText().toString().trim();
                    if (TextUtils.isEmpty(authKey)) {
                        toast(this, "Authkey tidak boleh kosong", Toast.LENGTH_SHORT, GB.ERROR);
                        return;
                    }
                    if (!coordinator.validateAuthKey(authKey)) {
                        toast(this, "Format authkey tidak valid", Toast.LENGTH_SHORT, GB.ERROR);
                        return;
                    }
                    persistAuthKeyLocally(deviceCandidate, coordinator, authKey);
                    toast(this, "Authkey manual tersimpan", Toast.LENGTH_SHORT, GB.INFO);
                    if (callback != null) {
                        callback.onSaved(deviceCandidate);
                    }
                })
                .setNegativeButton(R.string.Cancel, null)
                .show();
    }

    private void fetchAuthKeyFromServer(final GBDeviceCandidate deviceCandidate,
                                        final DeviceCoordinator coordinator,
                                        final ServerAuthkeyCallback callback) {
        if (manualAuthkeyMode) {
            toast(this, "Mode manual authkey aktif: server authkey dinonaktifkan.", Toast.LENGTH_SHORT, GB.INFO);
            return;
        }
        if (offlineDeviceMode) {
            toast(this, "Offline mode aktif: authkey tidak ditarik dari server. Gunakan authkey lokal/manual.", Toast.LENGTH_LONG, GB.ERROR);
            return;
        }
        if (authKeyFetchInProgress) {
            toast(this, "Sedang mengambil authkey...", Toast.LENGTH_SHORT, GB.INFO);
            return;
        }
        if (deviceCandidate == null || TextUtils.isEmpty(deviceCandidate.getMacAddress())) {
            toast(this, "MAC perangkat tidak tersedia, gunakan input authkey manual", Toast.LENGTH_SHORT, GB.ERROR);
            return;
        }
        authKeyFetchInProgress = true;
        bluetoothProgress.setVisibility(View.VISIBLE);

        final String url = ApiRouteManager.getPreferredApiUrl(this, "/device/" + deviceCandidate.getMacAddress() + "/auth-key");
        new Thread(() -> {
            Http http = new Http(ScanBluetooth.this, url);
            http.setMethod("get");
            http.setToken(true);
            http.send();

            runOnUiThread(() -> {
                authKeyFetchInProgress = false;
                if (!scanning) {
                    bluetoothProgress.setVisibility(View.GONE);
                }

                Integer code = http.getStatusCode();
                if (code == 200) {
                    try {
                        JSONObject response = new JSONObject(http.getResponse());
                        final String authKey = response.optString("auth_key", "");
                        if (TextUtils.isEmpty(authKey) || !coordinator.validateAuthKey(authKey)) {
                            toast(ScanBluetooth.this, "Authkey dari server tidak valid", Toast.LENGTH_SHORT, GB.ERROR);
                            return;
                        }

                        persistAuthKeyLocally(deviceCandidate, coordinator, authKey);
                        toast(ScanBluetooth.this, "Authkey didapat, lanjut pairing...", Toast.LENGTH_SHORT, GB.INFO);
                        if (callback != null) {
                            callback.onSuccess(deviceCandidate);
                        }
                    } catch (JSONException e) {
                        LOG.error("Failed parse authkey response", e);
                        toast(ScanBluetooth.this, "Gagal membaca authkey dari server", Toast.LENGTH_SHORT, GB.ERROR);
                    }
                } else if (code == 404) {
                    toast(ScanBluetooth.this, "Endpoint authkey tidak tersedia. Gunakan authkey manual/lokal.", Toast.LENGTH_SHORT, GB.ERROR);
                } else if (code == 422 || code == 401) {
                    try {
                        JSONObject response = new JSONObject(http.getResponse());
                        String msg = response.optString("message", "Gagal mendapatkan authkey");
                        if (msg.toLowerCase(Locale.ROOT).contains("route") && msg.toLowerCase(Locale.ROOT).contains("could not be found")) {
                            msg = "Endpoint authkey tidak tersedia. Gunakan authkey manual/lokal.";
                        }
                        toast(ScanBluetooth.this, msg, Toast.LENGTH_SHORT, GB.ERROR);
                    } catch (JSONException e) {
                        toast(ScanBluetooth.this, "Gagal mendapatkan authkey dari server", Toast.LENGTH_SHORT, GB.ERROR);
                    }
                } else {
                    toast(ScanBluetooth.this, "Error get device registration auth key", Toast.LENGTH_SHORT, GB.ERROR);
                }
            });
        }).start();
    }

    private void showWarnDialog(@StringRes final int message) {
        new MaterialAlertDialogBuilder(getContext())
                .setMessage(message)
                .setPositiveButton(R.string.ok, (dialog, whichButton) -> {
                })
                .show();
    }

    private void checkAndRequestLocationPermission() {
        /* This is more or less a copy of what's in ControlCenterv2, but
        we do this in case the permissions weren't requested since there
        is no way we can scan without this stuff */
        List<String> wantedPermissions = new ArrayList<>();
        if (ActivityCompat.checkSelfPermission(getApplicationContext(), Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            LOG.error("No permission to access coarse location!");
            wantedPermissions.add(Manifest.permission.ACCESS_COARSE_LOCATION);
        }
        if (ActivityCompat.checkSelfPermission(getApplicationContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            LOG.error("No permission to access fine location!");
            wantedPermissions.add(Manifest.permission.ACCESS_FINE_LOCATION);
        }
        // if we need location permissions, request both together to avoid a bunch of dialogs
        if (wantedPermissions.size() > 0) {
            toast(ScanBluetooth.this, getString(R.string.error_no_location_access), Toast.LENGTH_SHORT, GB.ERROR);
            ActivityCompat.requestPermissions(this, wantedPermissions.toArray(new String[0]), 0);
            wantedPermissions.clear();
        }
        // Now we have to request background location separately!
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            if (ActivityCompat.checkSelfPermission(getApplicationContext(), Manifest.permission.ACCESS_BACKGROUND_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                LOG.error("No permission to access background location!");
                toast(ScanBluetooth.this, getString(R.string.error_no_location_access), Toast.LENGTH_SHORT, GB.ERROR);
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_BACKGROUND_LOCATION}, 0);
            }
        }
        // Now, we can request Bluetooth permissions....
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (ActivityCompat.checkSelfPermission(getApplicationContext(), Manifest.permission.BLUETOOTH_SCAN) != PackageManager.PERMISSION_GRANTED) {
                LOG.error("No permission to access Bluetooth scanning!");
                toast(ScanBluetooth.this, getString(R.string.error_no_bluetooth_scan), Toast.LENGTH_SHORT, GB.ERROR);
                wantedPermissions.add(Manifest.permission.BLUETOOTH_SCAN);
            }
            if (ActivityCompat.checkSelfPermission(getApplicationContext(), Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
                LOG.error("No permission to access Bluetooth connection!");
                toast(ScanBluetooth.this, getString(R.string.error_no_bluetooth_connect), Toast.LENGTH_SHORT, GB.ERROR);
                wantedPermissions.add(Manifest.permission.BLUETOOTH_CONNECT);
            }
        }
        if (wantedPermissions.size() > 0) {
            GB.toast(this, getString(R.string.permission_granting_mandatory), Toast.LENGTH_LONG, GB.ERROR);
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
                ActivityCompat.requestPermissions(this, wantedPermissions.toArray(new String[0]), 0);
            } else {
                ActivityResultLauncher<String[]> requestMultiplePermissionsLauncher =
                        registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), isGranted -> {
                            if (!isGranted.containsValue(false)) {
                                // Permission is granted. Continue the action or workflow in your app.
                                // should we do startDiscovery here??
                            } else {
                                // Explain to the user that the feature is unavailable because the feature requires a permission that the user has denied.
                                GB.toast(this, getString(R.string.permission_granting_mandatory), Toast.LENGTH_LONG, GB.ERROR);
                            }
                        });
                requestMultiplePermissionsLauncher.launch(wantedPermissions.toArray(new String[0]));
            }
        }

        LocationManager locationManager = (LocationManager) ScanBluetooth.this.getSystemService(Context.LOCATION_SERVICE);
        try {
            if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) || locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                // Do nothing
                LOG.debug("Some location provider is enabled, assuming location is enabled");
            } else {
                toast(ScanBluetooth.this, getString(R.string.require_location_provider), Toast.LENGTH_LONG, GB.ERROR);
                ScanBluetooth.this.startActivity(new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS));
                // We can't be sure location was enabled, cancel scan start and wait for new user action
                toast(ScanBluetooth.this, getString(R.string.error_location_enabled_mandatory), Toast.LENGTH_SHORT, GB.ERROR);
                return;
            }
        } catch (final Exception ex) {
            LOG.error("Exception when checking location status", ex);
        }
        LOG.info("Permissions seems to be fine for scanning");
    }

    @Override
    public void onItemClick(final AdapterView<?> parent, final View view, final int position, final long id) {
        final GBDeviceCandidate deviceCandidate = deviceCandidates.get(position);
        startPairFlow(deviceCandidate, null, null);
    }

    private void startPairFlow(final GBDeviceCandidate deviceCandidate,
                               @Nullable final DeviceType forcedDeviceType,
                               @Nullable final String scannedAuthKey) {
        if (deviceCandidate == null) {
            LOG.error("Device candidate clicked, but item not found");
            return;
        }

        DeviceType deviceType = forcedDeviceType != null
                ? forcedDeviceType
                : DeviceHelper.getInstance().resolveDeviceType(deviceCandidate);

        if (!deviceType.isSupported()) {
            LOG.warn("Unsupported device candidate {}", deviceCandidate);
            copyDetailsToClipboard(deviceCandidate);
            return;
        }

        stopDiscovery();

        final DeviceCoordinator coordinator = deviceType.getDeviceCoordinator();
        LOG.info("Using device candidate {} with coordinator {}", deviceCandidate, coordinator.getClass());

        if (coordinator.getBondingStyle() == DeviceCoordinator.BONDING_STYLE_REQUIRE_KEY) {
            final SharedPreferences sharedPrefs = GBApplication.getDeviceSpecificSharedPrefs(deviceCandidate.getMacAddress());

            if (!TextUtils.isEmpty(scannedAuthKey) && coordinator.validateAuthKey(scannedAuthKey)) {
                persistAuthKeyLocally(deviceCandidate, coordinator, scannedAuthKey.trim());
            }

            if (manualAuthkeyMode) {
                final String manualAuthKey = getEffectiveLocalAuthKey(deviceCandidate, coordinator);
                if (!TextUtils.isEmpty(manualAuthKey) && coordinator.validateAuthKey(manualAuthKey)) {
                    startPair(deviceCandidate, coordinator);
                } else {
                    showManualAuthkeyDialog(deviceCandidate, coordinator, savedCandidate -> startPair(savedCandidate, coordinator));
                }
                return;
            }

            final String authKey = getEffectiveLocalAuthKey(deviceCandidate, coordinator);
            if (authKey == null || authKey.isEmpty()) {
                if (canFetchAuthKeyFromServer(sharedPrefs)) {
                    fetchAuthKeyFromServer(deviceCandidate, coordinator, this::refreshDeviceListAndPair);
                } else {
                    if (offlineDeviceMode) {
                        showManualAuthkeyDialog(deviceCandidate, coordinator, savedCandidate -> startPair(savedCandidate, coordinator));
                    } else {
                        toast(this, "Authkey lokal belum tersedia. Aktifkan mode manual authkey (tap judul 6x).", Toast.LENGTH_LONG, GB.ERROR);
                    }
                }
                return;
            } else if (!coordinator.validateAuthKey(authKey)) {
                if (canFetchAuthKeyFromServer(sharedPrefs)) {
                    fetchAuthKeyFromServer(deviceCandidate, coordinator, this::refreshDeviceListAndPair);
                } else {
                    if (offlineDeviceMode) {
                        showManualAuthkeyDialog(deviceCandidate, coordinator, savedCandidate -> startPair(savedCandidate, coordinator));
                    } else {
                        toast(this, "Authkey lokal tidak valid. Aktifkan mode manual authkey (tap judul 6x).", Toast.LENGTH_LONG, GB.ERROR);
                    }
                }
                return;
            }
        }

        if (coordinator.suggestUnbindBeforePair() && deviceCandidate.isBonded()) {
            new MaterialAlertDialogBuilder(getContext())
                    .setTitle(R.string.unbind_before_pair_title)
                    .setMessage(R.string.unbind_before_pair_message)
                    .setIcon(R.drawable.ic_warning_gray)
                    .setPositiveButton(R.string.ok, (dialog, whichButton) -> {
                        startPair(deviceCandidate, coordinator);
                    })
                    .setNegativeButton(android.R.string.cancel, null)
                    .show();
        } else {
            startPair(deviceCandidate, coordinator);
        }
    }

    private void refreshDeviceListAndPair(final GBDeviceCandidate deviceCandidate) {
        startPairFlow(deviceCandidate, null, null);
    }

    private void startPair(final GBDeviceCandidate deviceCandidate, final DeviceCoordinator coordinator) {
        final Class<? extends Activity> pairingActivity = coordinator.getPairingActivity();
        if (pairingActivity != null) {
            final Intent intent = new Intent(this, pairingActivity);
            intent.putExtra(DeviceCoordinator.EXTRA_DEVICE_CANDIDATE, deviceCandidate);
            startActivity(intent);
        } else {
            if (coordinator.getBondingStyle() == DeviceCoordinator.BONDING_STYLE_NONE ||
                    coordinator.getBondingStyle() == DeviceCoordinator.BONDING_STYLE_LAZY) {
                LOG.info("No bonding needed, according to coordinator, so connecting right away");
                BondingUtil.connectThenComplete(this, deviceCandidate);
                return;
            }

            try {
                this.deviceTarget = deviceCandidate;
                BondingUtil.initiateCorrectBonding(this, deviceCandidate, coordinator);
            } catch (final Exception e) {
                LOG.error("Error pairing device {}", deviceCandidate.getMacAddress(), e);
            }
        }
    }

    private void launchBarcodeScanner() {
        stopDiscovery();
        Intent intent = new Intent(this, BarcodePairingScannerActivity.class);
        startActivityForResult(intent, REQUEST_SCAN_PAIR_BARCODE);
    }

    private void handleScannedPairingCode(@Nullable final String rawValue) {
        if (TextUtils.isEmpty(rawValue)) {
            toast(this, "Barcode/QR kosong atau tidak valid", Toast.LENGTH_SHORT, GB.ERROR);
            return;
        }

        final BarcodePayload payload = parseBarcodePayload(rawValue);
        if (TextUtils.isEmpty(payload.macAddress)) {
            toast(this, "QR tidak berisi MAC perangkat", Toast.LENGTH_SHORT, GB.ERROR);
            return;
        }

        GBDeviceCandidate candidate = findCandidateByMac(payload.macAddress);
        if (candidate == null) {
            try {
                final BluetoothDevice remoteDevice = BluetoothAdapter.getDefaultAdapter().getRemoteDevice(payload.macAddress);
                candidate = new GBDeviceCandidate(remoteDevice, GBDevice.RSSI_UNKNOWN, null);
            } catch (final Exception e) {
                LOG.error("Failed creating candidate from QR MAC {}", payload.macAddress, e);
                toast(this, "Gagal membaca perangkat dari QR", Toast.LENGTH_SHORT, GB.ERROR);
                return;
            }
        }

        final DeviceType forcedType = inferDeviceTypeFromBarcode(rawValue, payload.deviceName);
        if (forcedType != null && forcedType.isSupported()) {
            startPairFlow(candidate, forcedType, payload.authKey);
            return;
        }

        startPairFlow(candidate, null, payload.authKey);
    }

    @Nullable
    private GBDeviceCandidate findCandidateByMac(@NonNull final String macAddress) {
        for (GBDeviceCandidate candidate : deviceCandidates) {
            if (macAddress.equalsIgnoreCase(candidate.getMacAddress())) {
                return candidate;
            }
        }
        return null;
    }

    @Nullable
    private DeviceType inferDeviceTypeFromBarcode(@NonNull final String raw, @Nullable final String deviceName) {
        final String haystack = (raw + " " + (deviceName == null ? "" : deviceName)).toLowerCase();
        if (haystack.contains("band 10")) {
            return DeviceType.MIBAND10;
        }
        if (haystack.contains("band 9 active")) {
            return DeviceType.MIBAND9ACTIVE;
        }
        if (haystack.contains("band 9")) {
            return DeviceType.MIBAND9;
        }
        if (haystack.contains("band 8 active")) {
            return DeviceType.MIBAND8ACTIVE;
        }
        if (haystack.contains("band 8 pro")) {
            return DeviceType.MIBAND8PRO;
        }
        if (haystack.contains("band 8")) {
            return DeviceType.MIBAND8;
        }
        return null;
    }

    @NonNull
    private BarcodePayload parseBarcodePayload(@NonNull final String rawValue) {
        final BarcodePayload payload = new BarcodePayload();
        String working = rawValue.trim();

        payload.macAddress = extractMacAddress(working);

        if (working.startsWith("{") && working.endsWith("}")) {
            try {
                JSONObject json = new JSONObject(working);
                payload.macAddress = firstNonEmpty(
                        normalizeMac(json.optString("mac", null)),
                        normalizeMac(json.optString("address", null)),
                        normalizeMac(json.optString("bt_mac", null)),
                        normalizeMac(json.optString("bluetooth_mac", null)),
                        payload.macAddress
                );
                payload.authKey = firstNonEmpty(
                        cleanAuthKey(json.optString("auth_key", null)),
                        cleanAuthKey(json.optString("authkey", null)),
                        cleanAuthKey(json.optString("key", null)),
                        cleanAuthKey(json.optString("token", null))
                );
                payload.deviceName = firstNonEmpty(
                        json.optString("name", null),
                        json.optString("device", null),
                        json.optString("model", null)
                );
            } catch (JSONException ignore) {
                // Fall back to regex parser
            }
        } else if (working.startsWith("http")) {
            try {
                android.net.Uri uri = android.net.Uri.parse(working);
                payload.macAddress = firstNonEmpty(
                        normalizeMac(uri.getQueryParameter("mac")),
                        normalizeMac(uri.getQueryParameter("address")),
                        normalizeMac(uri.getQueryParameter("bt_mac")),
                        payload.macAddress
                );
                payload.authKey = firstNonEmpty(
                        cleanAuthKey(uri.getQueryParameter("auth_key")),
                        cleanAuthKey(uri.getQueryParameter("authkey")),
                        cleanAuthKey(uri.getQueryParameter("key"))
                );
                payload.deviceName = firstNonEmpty(
                        uri.getQueryParameter("name"),
                        uri.getQueryParameter("model")
                );
            } catch (Exception ignore) {
                // Fall back to regex parser
            }
        }

        if (TextUtils.isEmpty(payload.macAddress)) {
            payload.macAddress = extractMacAddress(working);
        }
        if (TextUtils.isEmpty(payload.authKey)) {
            payload.authKey = extractAuthKey(working);
        }

        return payload;
    }

    @Nullable
    private String extractMacAddress(@NonNull final String raw) {
        Pattern withColon = Pattern.compile("([0-9A-Fa-f]{2}[:\\-]){5}[0-9A-Fa-f]{2}");
        Matcher withColonMatcher = withColon.matcher(raw);
        if (withColonMatcher.find()) {
            return normalizeMac(withColonMatcher.group());
        }

        Pattern plain = Pattern.compile("\\b[0-9A-Fa-f]{12}\\b");
        Matcher plainMatcher = plain.matcher(raw);
        if (plainMatcher.find()) {
            return normalizeMac(plainMatcher.group());
        }

        return null;
    }

    @Nullable
    private String extractAuthKey(@NonNull final String raw) {
        Pattern prefixed = Pattern.compile("0x[0-9A-Fa-f]{32}");
        Matcher prefixedMatcher = prefixed.matcher(raw);
        if (prefixedMatcher.find()) {
            return prefixedMatcher.group();
        }

        Pattern hex32 = Pattern.compile("\\b[0-9A-Fa-f]{32}\\b");
        Matcher hexMatcher = hex32.matcher(raw);
        if (hexMatcher.find()) {
            return hexMatcher.group();
        }

        return null;
    }

    @Nullable
    private String normalizeMac(@Nullable final String value) {
        if (TextUtils.isEmpty(value)) {
            return null;
        }
        String cleaned = value.replace("-", "").replace(":", "").trim();
        if (cleaned.length() != 12 || !cleaned.matches("[0-9A-Fa-f]{12}")) {
            return null;
        }

        StringBuilder mac = new StringBuilder(17);
        for (int i = 0; i < cleaned.length(); i += 2) {
            if (i > 0) {
                mac.append(':');
            }
            mac.append(cleaned, i, i + 2);
        }
        return mac.toString().toUpperCase();
    }

    @Nullable
    private String cleanAuthKey(@Nullable final String value) {
        if (TextUtils.isEmpty(value)) {
            return null;
        }
        final String trimmed = value.trim();
        if (trimmed.matches("0x[0-9A-Fa-f]{32}") || trimmed.matches("[0-9A-Fa-f]{32}") || trimmed.matches("[0-9]+")) {
            return trimmed;
        }
        return null;
    }

    @Nullable
    private String firstNonEmpty(@Nullable final String... values) {
        if (values == null) {
            return null;
        }
        for (String value : values) {
            if (!TextUtils.isEmpty(value)) {
                return value;
            }
        }
        return null;
    }

    private static final class BarcodePayload {
        private String macAddress;
        private String authKey;
        private String deviceName;
    }

    private void copyDetailsToClipboard(final GBDeviceCandidate deviceCandidate) {
        final List<String> deviceDetails = new ArrayList<>();
        deviceDetails.add(deviceCandidate.getName());
        deviceDetails.add(deviceCandidate.getMacAddress());
        try {
            for (final ParcelUuid uuid : deviceCandidate.getServiceUuids()) {
                deviceDetails.add(uuid.getUuid().toString());
            }
        } catch (final Exception e) {
            LOG.error("Error collecting device uuids", e);
        }
        final String clipboardData = TextUtils.join(", ", deviceDetails);
        final ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        final ClipData clip = ClipData.newPlainText(deviceCandidate.getName(), clipboardData);
        clipboard.setPrimaryClip(clip);
        toast(this, "Device details copied to clipboard", Toast.LENGTH_SHORT, GB.INFO);
    }

    @Override
    public boolean onItemLongClick(final AdapterView<?> adapterView, final View view, final int position, final long id) {
        stopDiscovery();

        final GBDeviceCandidate deviceCandidate = deviceCandidates.get(position);
        if (deviceCandidate == null) {
            LOG.error("Device candidate clicked, but item not found");
            return true;
        }

        DeviceType deviceType = DeviceHelper.getInstance().resolveDeviceType(deviceCandidate);

        if (!deviceType.isSupported()) {
            showUnsupportedDeviceDialog(deviceCandidate);
            return true;
        }

        final DeviceCoordinator coordinator = deviceType.getDeviceCoordinator();
        final GBDevice device = DeviceHelper.getInstance().toSupportedDevice(deviceCandidate);
        if (coordinator.getSupportedDeviceSpecificSettings(device) == null) {
            return true;
        }

        if (manualAuthkeyMode && coordinator.getBondingStyle() == DeviceCoordinator.BONDING_STYLE_REQUIRE_KEY) {
            showManualAuthkeyDialog(deviceCandidate, coordinator, savedCandidate -> startPair(savedCandidate, coordinator));
            return true;
        }

        if (coordinator.getBondingStyle() == DeviceCoordinator.BONDING_STYLE_REQUIRE_KEY) {
            final SharedPreferences sharedPrefs = GBApplication.getDeviceSpecificSharedPrefs(deviceCandidate.getMacAddress());
            if (FORCE_SERVER_AUTHKEY_ONLINE && !offlineDeviceMode) {
                fetchAuthKeyFromServer(deviceCandidate, coordinator, this::refreshDeviceListAndPair);
                return true;
            }
            final String authKey = getEffectiveLocalAuthKey(deviceCandidate, coordinator);
            if (!TextUtils.isEmpty(authKey) && coordinator.validateAuthKey(authKey)) {
                toast(this, "Authkey lokal sudah tersedia", Toast.LENGTH_SHORT, GB.INFO);
                refreshDeviceListAndPair(deviceCandidate);
            } else if (canFetchAuthKeyFromServer(sharedPrefs)) {
                fetchAuthKeyFromServer(deviceCandidate, coordinator, this::refreshDeviceListAndPair);
            } else {
                if (offlineDeviceMode) {
                    showManualAuthkeyDialog(deviceCandidate, coordinator, this::refreshDeviceListAndPair);
                } else {
                    toast(this, "Authkey lokal belum tersedia. Gunakan mode manual authkey.", Toast.LENGTH_LONG, GB.ERROR);
                }
            }
            return true;
        }

        return true;
    }

    private void showUnsupportedDeviceDialog(final GBDeviceCandidate deviceCandidate) {
        LOG.info("Unsupported device candidate selected: {}", deviceCandidate);

        final Map<String, Pair<Long, Integer>> allDevices = DebugActivity.getAllSupportedDevices(getApplicationContext());

        final LinearLayout linearLayout = new LinearLayout(ScanBluetooth.this);
        linearLayout.setOrientation(LinearLayout.VERTICAL);

        final ArrayList<SpinnerWithIconItem> deviceListArray = new ArrayList<>();
        for (Map.Entry<String, Pair<Long, Integer>> item : allDevices.entrySet()) {
            deviceListArray.add(new SpinnerWithIconItem(item.getKey(), item.getValue().first, item.getValue().second));
        }
        final SpinnerWithIconAdapter deviceListAdapter = new SpinnerWithIconAdapter(
                ScanBluetooth.this,
                R.layout.spinner_with_image_layout,
                R.id.spinner_item_text,
                deviceListArray
        );

        final Spinner deviceListSpinner = new Spinner(ScanBluetooth.this);
        deviceListSpinner.setAdapter(deviceListAdapter);
        deviceListSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(final AdapterView<?> parent, final View view, final int pos, final long id) {
                final SpinnerWithIconItem selectedItem = (SpinnerWithIconItem) parent.getItemAtPosition(pos);
                selectedUnsupportedDeviceKey = selectedItem.getId();
            }

            @Override
            public void onNothingSelected(final AdapterView<?> arg0) {
            }
        });
        linearLayout.addView(deviceListSpinner);

        final LinearLayout macLayout = new LinearLayout(ScanBluetooth.this);
        macLayout.setOrientation(LinearLayout.HORIZONTAL);
        macLayout.setPadding(20, 0, 20, 0);
        linearLayout.addView(macLayout);

        new MaterialAlertDialogBuilder(ScanBluetooth.this)
                .setCancelable(true)
                .setTitle(R.string.add_test_device)
                .setView(linearLayout)
                .setPositiveButton(R.string.ok, (dialog, which) -> {
                    if (selectedUnsupportedDeviceKey != DebugActivity.SELECT_DEVICE) {
                        DebugActivity.createTestDevice(ScanBluetooth.this, selectedUnsupportedDeviceKey, deviceCandidate.getMacAddress(), deviceCandidate.getName());
                        finish();
                    }
                })
                .setNegativeButton(R.string.Cancel, (dialog, which) -> {
                })
                .show();
    }

    @Override
    public void onBondingComplete(final boolean success) {
        finish();
    }

    @Override
    public GBDeviceCandidate getCurrentTarget() {
        return this.deviceTarget;
    }

    @Override
    public String getMacAddress() {
        return deviceTarget.getDevice().getAddress();
    }

    @Override
    public boolean getAttemptToConnect() {
        return true;
    }

    @Override
    public void registerBroadcastReceivers() {
        final IntentFilter bluetoothIntents = new IntentFilter();
        bluetoothIntents.addAction(BluetoothDevice.ACTION_FOUND);
        bluetoothIntents.addAction(BluetoothDevice.ACTION_UUID);
        bluetoothIntents.addAction(BluetoothDevice.ACTION_BOND_STATE_CHANGED);
        bluetoothIntents.addAction(BluetoothAdapter.ACTION_DISCOVERY_STARTED);
        bluetoothIntents.addAction(BluetoothAdapter.ACTION_STATE_CHANGED);

        ContextCompat.registerReceiver(this, bluetoothReceiver, bluetoothIntents, ContextCompat.RECEIVER_EXPORTED);
    }

    @Override
    public void unregisterBroadcastReceivers() {
        AndroidUtils.safeUnregisterBroadcastReceiver(this, bluetoothReceiver);
    }

    @Override
    public Context getContext() {
        return this;
    }

    private void loadSettings() {
        final Prefs prefs = GBApplication.getPrefs();
        deviceFoundProcessor.setDiscoverUnsupported(prefs.getBoolean("discover_unsupported_devices", false));
        loadOfflineDeviceMode();
        loadManualAuthkeyMode();
    }

    private void loadOfflineDeviceMode() {
        offlineDeviceMode = localStorage != null && localStorage.getOfflineDeviceMode();
        if (offlineDeviceMode) {
            manualAuthkeyMode = true;
            GBApplication.getPrefs().getPreferences().edit().putBoolean(PREF_MANUAL_AUTHKEY_MODE, true).apply();
        }
    }

    private void loadManualAuthkeyMode() {
        manualAuthkeyMode = GBApplication.getPrefs().getPreferences().getBoolean(PREF_MANUAL_AUTHKEY_MODE, false);
    }

    private void setManualAuthkeyMode(boolean enabled) {
        manualAuthkeyMode = enabled;
        GBApplication.getPrefs().getPreferences().edit().putBoolean(PREF_MANUAL_AUTHKEY_MODE, enabled).apply();
        String message = enabled
                ? "Mode manual authkey aktif. Long press device untuk input authkey."
                : "Mode manual authkey nonaktif. Kembali ambil authkey dari server.";
        toast(this, message, Toast.LENGTH_SHORT, GB.INFO);
    }

    private void handleTitleTap() {
        long now = System.currentTimeMillis();
        if (now - lastTitleTapTs > MANUAL_TAP_WINDOW_MS) {
            titleTapCount = 0;
        }
        lastTitleTapTs = now;
        titleTapCount++;

        if (titleTapCount >= 6) {
            titleTapCount = 0;
            setManualAuthkeyMode(!manualAuthkeyMode);
        }
    }

    @Override
    public void onDeviceChanged() {
        refreshDeviceList(true);
    }

    private final class BluetoothReceiver extends BroadcastReceiver {
        @Override
        public void onReceive(final Context context, final Intent intent) {
            switch (Objects.requireNonNull(intent.getAction())) {
                case BluetoothAdapter.ACTION_DISCOVERY_STARTED: {
                    LOG.debug("ACTION_DISCOVERY_STARTED");
                    break;
                }
                case BluetoothAdapter.ACTION_STATE_CHANGED: {
                    LOG.debug("ACTION_STATE_CHANGED ");
                    bluetoothStateChanged(intent.getIntExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.STATE_OFF));
                    break;
                }
                case BluetoothDevice.ACTION_FOUND: {
                    final BluetoothDevice device = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
                    if (device == null) {
                        LOG.warn("ACTION_FOUND with null device");
                        return;
                    }
                    LOG.debug("ACTION_FOUND {}", device.getAddress());
                    final short rssi = intent.getShortExtra(BluetoothDevice.EXTRA_RSSI, GBDevice.RSSI_UNKNOWN);
                    deviceFoundProcessor.scheduleProcessing(new GBScanEvent(device, rssi, null));
                    break;
                }
                case BluetoothDevice.ACTION_UUID: {
                    final BluetoothDevice device = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
                    if (device == null) {
                        LOG.warn("ACTION_UUID with null device");
                        return;
                    }
                    LOG.debug("ACTION_UUID {}", device.getAddress());
                    final short rssi = intent.getShortExtra(BluetoothDevice.EXTRA_RSSI, GBDevice.RSSI_UNKNOWN);
                    final Parcelable[] uuids = intent.getParcelableArrayExtra(BluetoothDevice.EXTRA_UUID);
                    final ParcelUuid[] uuids2 = AndroidUtils.toParcelUuids(uuids);
                    deviceFoundProcessor.scheduleProcessing(new GBScanEvent(device, rssi, uuids2));
                    break;
                }
                case BluetoothDevice.ACTION_BOND_STATE_CHANGED: {
                    LOG.debug("ACTION_BOND_STATE_CHANGED");
                    final BluetoothDevice device = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
                    if (device != null) {
                        final int bondState = intent.getIntExtra(BluetoothDevice.EXTRA_BOND_STATE, BluetoothDevice.BOND_NONE);
                        LOG.debug("Bond state: {}", bondState);

                        if (bondState == BluetoothDevice.BOND_BONDED) {
                            BondingUtil.handleDeviceBonded((BondingInterface) context, getCandidateFromMAC(device));
                        }
                    }
                    break;
                }
            }
        }
    }

    private final class BleScanCallback extends ScanCallback {
        @Override
        public void onScanResult(final int callbackType, final ScanResult result) {
            super.onScanResult(callbackType, result);
            try {
                final ScanRecord scanRecord = result.getScanRecord();
                ParcelUuid[] uuids = null;
                if (scanRecord != null) {
                    final List<ParcelUuid> serviceUuids = scanRecord.getServiceUuids();
                    if (serviceUuids != null) {
                        uuids = serviceUuids.toArray(new ParcelUuid[0]);
                    }
                }
                final BluetoothDevice device = result.getDevice();
                final short rssi = (short) result.getRssi();
                LOG.debug("BLE result: {}, {}, {}", device.getAddress(), ((scanRecord != null) ? scanRecord.getBytes().length : -1), rssi);
                deviceFoundProcessor.scheduleProcessing(new GBScanEvent(device, rssi, uuids));
            } catch (final Exception e) {
                LOG.warn("Error handling BLE scan result", e);
            }
        }
    }
}
