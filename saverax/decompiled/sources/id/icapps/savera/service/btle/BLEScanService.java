package id.icapps.savera.service.btle;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.Service;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothManager;
import android.bluetooth.le.BluetoothLeScanner;
import android.bluetooth.le.ScanCallback;
import android.bluetooth.le.ScanFilter;
import android.bluetooth.le.ScanResult;
import android.bluetooth.le.ScanSettings;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.util.C2505GB;
import java.util.ArrayList;
import java.util.List;
import no.nordicsemi.android.dfu.DfuServiceInitiator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes11.dex */
public class BLEScanService extends Service {
    public static final String COMMAND_SCAN_DEVICE = "id.icapps.savera.service.ble.scan.command.START_SCAN_FOR_DEVICE";
    public static final String COMMAND_START_SCAN_ALL = "id.icapps.savera.service.ble.scan.command.START_SCAN_ALL";
    public static final String COMMAND_STOP_SCAN_ALL = "id.icapps.savera.service.ble.scan.command.STOP_SCAN_ALL";
    public static final String EVENT_DEVICE_FOUND = "id.icapps.savera.service.ble.scan.event.DEVICE_FOUND";
    public static final String EXTRA_DEVICE = "EXTRA_DEVICE";
    public static final String EXTRA_DEVICE_ADDRESS = "EXTRA_DEVICE_ADDRESS";
    public static final String EXTRA_RSSI = "EXTRA_RSSI";
    private BluetoothManager bluetoothManager;
    private LocalBroadcastManager localBroadcastManager;
    private NotificationManager notificationManager;
    private BluetoothLeScanner scanner;
    private final int DELAY_SCAN_RESTART = 300000;
    private Logger LOG = LoggerFactory.getLogger(getClass());
    private ScanningState currentState = ScanningState.NOT_SCANNING;
    private final ScanCallback scanCallback = new ScanCallback() { // from class: id.icapps.savera.service.btle.BLEScanService.1
        @Override // android.bluetooth.le.ScanCallback
        public void onScanResult(int callbackType, ScanResult result) {
            super.onScanResult(callbackType, result);
            BluetoothDevice device = result.getDevice();
            BLEScanService.this.LOG.debug("onScanResult: " + result);
            Intent intent = new Intent(BLEScanService.EVENT_DEVICE_FOUND);
            intent.putExtra(BLEScanService.EXTRA_DEVICE_ADDRESS, device.getAddress());
            intent.putExtra(BLEScanService.EXTRA_RSSI, result.getRssi());
            BLEScanService.this.localBroadcastManager.sendBroadcast(intent);
            BLEScanService.this.currentState.shouldDiscardAfterFirstMatch();
        }

        @Override // android.bluetooth.le.ScanCallback
        public void onScanFailed(int errorCode) {
            super.onScanFailed(errorCode);
            BLEScanService.this.LOG.error("onScanFailed: " + errorCode);
            BLEScanService.this.updateNotification(BLEScanService.this.getString(C1661R.string.error_scan_failed, new Object[]{Integer.valueOf(errorCode)}));
        }
    };
    BroadcastReceiver deviceStateUpdateReceiver = new BroadcastReceiver() { // from class: id.icapps.savera.service.btle.BLEScanService.2
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            if (GBDevice.ACTION_DEVICE_CHANGED.equals(intent.getAction())) {
                GBDevice.DeviceUpdateSubject subject = (GBDevice.DeviceUpdateSubject) intent.getSerializableExtra(GBDevice.EXTRA_UPDATE_SUBJECT);
                if (subject == GBDevice.DeviceUpdateSubject.CONNECTION_STATE) {
                    BLEScanService.this.restartScan(true);
                    return;
                }
                return;
            }
            if (GBApplication.ACTION_QUIT.equals(intent.getAction())) {
                BLEScanService.this.LOG.debug("stopping scan service...");
                if (BLEScanService.this.currentState.isDoingAnyScan()) {
                    if (ActivityCompat.checkSelfPermission(BLEScanService.this.getApplicationContext(), "android.permission.BLUETOOTH_SCAN") != 0) {
                        BLEScanService.this.LOG.error("No BLUETOOTH_SCAN permission");
                        return;
                    }
                    BLEScanService.this.scanner.stopScan(BLEScanService.this.scanCallback);
                }
                BLEScanService.this.stopSelf();
            }
        }
    };
    BroadcastReceiver bluetoothStateChangedReceiver = new BroadcastReceiver() { // from class: id.icapps.savera.service.btle.BLEScanService.3
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            if (intent == null) {
                return;
            }
            int state = intent.getIntExtra("android.bluetooth.adapter.extra.STATE", Integer.MIN_VALUE);
            switch (state) {
                case 10:
                case 13:
                    BLEScanService.this.updateNotification(BLEScanService.this.getString(C1661R.string.waiting_for_bluetooth));
                    return;
                case 11:
                default:
                    return;
                case 12:
                    BLEScanService.this.restartScan(true);
                    return;
            }
        }
    };

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes11.dex */
    public enum ScanningState {
        NOT_SCANNING,
        SCANNING_WITHOUT_FILTERS,
        SCANNING_WITH_FILTERS;

        public boolean isDoingAnyScan() {
            return ordinal() > NOT_SCANNING.ordinal();
        }

        public boolean shouldDiscardAfterFirstMatch() {
            return this == SCANNING_WITH_FILTERS;
        }
    }

    @Override // android.app.Service
    public void onCreate() {
        super.onCreate();
        this.bluetoothManager = (BluetoothManager) getSystemService("bluetooth");
        this.scanner = this.bluetoothManager.getAdapter().getBluetoothLeScanner();
        this.localBroadcastManager = LocalBroadcastManager.getInstance(this);
        this.notificationManager = (NotificationManager) getSystemService("notification");
        registerReceivers();
        startForeground();
        if (this.scanner == null) {
            updateNotification(getString(C1661R.string.waiting_for_bluetooth));
        } else {
            restartScan(true);
        }
        scheduleRestartScan(DfuServiceInitiator.DEFAULT_SCAN_TIMEOUT);
    }

    private void scheduleRestartScan() {
        scheduleRestartScan(300000L);
    }

    private void scheduleRestartScan(long millis) {
        Handler handler = new Handler();
        handler.postDelayed(new Runnable() { // from class: id.icapps.savera.service.btle.BLEScanService$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                BLEScanService.this.m593xa04f3e15();
            }
        }, millis);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$scheduleRestartScan$0$id-icapps-savera-service-btle-BLEScanService */
    public /* synthetic */ void m593xa04f3e15() {
        this.LOG.debug("restarting scan...");
        try {
            restartScan(true);
        } catch (Exception e) {
            this.LOG.error("error during scheduled scan restart", (Throwable) e);
        }
        scheduleRestartScan();
    }

    @Override // android.app.Service
    public void onDestroy() {
        super.onDestroy();
        unregisterReceivers();
    }

    private void updateNotification(boolean isScanning, int scannedDeviceCount) {
        this.notificationManager.notify(8, createNotification(isScanning, scannedDeviceCount));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateNotification(String content) {
        this.notificationManager.notify(8, createNotification(content, C1661R.drawable.ic_bluetooth));
    }

    private Notification createNotification(boolean isScanning, int scannedDevicesCount) {
        int icon = C1661R.drawable.ic_bluetooth;
        String content = getString(C1661R.string.scan_not_scanning);
        if (isScanning) {
            icon = C1661R.drawable.ic_bluetooth_searching;
            if (scannedDevicesCount == 1) {
                content = getString(C1661R.string.scan_scanning_single_device);
            } else if (scannedDevicesCount > 1) {
                content = getString(C1661R.string.scan_scanning_multiple_devices, new Object[]{Integer.valueOf(scannedDevicesCount)});
            } else {
                content = getString(C1661R.string.scan_scanning_all_devices);
            }
        }
        return createNotification(content, icon);
    }

    private Notification createNotification(String content, int icon) {
        return new NotificationCompat.Builder(this, C2505GB.NOTIFICATION_CHANNEL_ID_SCAN_SERVICE).setContentTitle(getString(C1661R.string.notification_channel_scan_service_name)).setContentText(content).setSmallIcon(icon).build();
    }

    private void startForeground() {
        Notification serviceNotification = createNotification(false, 0);
        if (Build.VERSION.SDK_INT >= 29) {
            super.startForeground(8, serviceNotification, 16);
        } else {
            super.startForeground(8, serviceNotification);
        }
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    @Override // android.app.Service
    public int onStartCommand(Intent intent, int flags, int startId) {
        String action;
        char c;
        if (intent == null || (action = intent.getAction()) == null) {
            return 1;
        }
        switch (action.hashCode()) {
            case -126381583:
                if (action.equals(COMMAND_START_SCAN_ALL)) {
                    c = 1;
                    break;
                }
                c = 65535;
                break;
            case 409979879:
                if (action.equals(COMMAND_STOP_SCAN_ALL)) {
                    c = 2;
                    break;
                }
                c = 65535;
                break;
            case 1140862012:
                if (action.equals(COMMAND_SCAN_DEVICE)) {
                    c = 0;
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
                handleScanDevice(intent);
                return 1;
            case 1:
                handleScanAll(intent);
                return 1;
            case 2:
                handleStopScanAll(intent);
                return 1;
            default:
                return 1;
        }
    }

    private void handleStopScanAll(Intent intent) {
        restartScan(true);
    }

    private void handleScanAll(Intent intent) {
        if (this.currentState != ScanningState.SCANNING_WITHOUT_FILTERS) {
            restartScan(false);
        }
    }

    private void handleScanDevice(Intent intent) {
        restartScan(true);
    }

    private void registerReceivers() {
        IntentFilter filter = new IntentFilter();
        filter.addAction(GBDevice.ACTION_DEVICE_CHANGED);
        filter.addAction(GBApplication.ACTION_QUIT);
        this.localBroadcastManager.registerReceiver(this.deviceStateUpdateReceiver, filter);
        ContextCompat.registerReceiver(this, this.bluetoothStateChangedReceiver, new IntentFilter("android.bluetooth.adapter.action.STATE_CHANGED"), 2);
    }

    private void unregisterReceivers() {
        this.localBroadcastManager.unregisterReceiver(this.deviceStateUpdateReceiver);
        unregisterReceiver(this.bluetoothStateChangedReceiver);
    }

    private boolean hasBluetoothPermission() {
        if (Build.VERSION.SDK_INT > 30) {
            return ActivityCompat.checkSelfPermission(getApplicationContext(), "android.permission.BLUETOOTH_SCAN") == 0;
        }
        this.LOG.warn("Running on android 11, skipping bluetooth permission check");
        return ActivityCompat.checkSelfPermission(getApplicationContext(), "android.permission.ACCESS_COARSE_LOCATION") == 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void restartScan(boolean applyFilters) {
        if (!hasBluetoothPermission()) {
            this.LOG.error("No BLUETOOTH_SCAN permission");
            updateNotification("Missing Bluetooth scan permissions");
            return;
        }
        if (this.scanner == null) {
            this.scanner = this.bluetoothManager.getAdapter().getBluetoothLeScanner();
        }
        if (this.scanner == null) {
            this.LOG.debug("cannot enable scan since bluetooth seems off (scanner == null)");
            return;
        }
        if (this.bluetoothManager.getAdapter().getState() != 12) {
            this.LOG.debug("Bluetooth adapter state off");
            return;
        }
        if (this.currentState.isDoingAnyScan() && hasBluetoothPermission()) {
            this.scanner.stopScan(this.scanCallback);
        }
        ArrayList<ScanFilter> scanFilters = null;
        if (applyFilters) {
            List<GBDevice> devices = GBApplication.app().getDeviceManager().getDevices();
            scanFilters = new ArrayList<>(devices.size());
            for (GBDevice device : devices) {
                if (device.getState() == GBDevice.State.WAITING_FOR_SCAN) {
                    scanFilters.add(new ScanFilter.Builder().setDeviceAddress(device.getAddress()).build());
                }
            }
            if (scanFilters.isEmpty()) {
                this.LOG.debug("restartScan: stopping BLE scan, no devices");
                this.currentState = ScanningState.NOT_SCANNING;
                updateNotification(false, 0);
                return;
            }
        }
        ScanSettings.Builder scanSettingsBuilder = new ScanSettings.Builder().setScanMode(0);
        if (Build.VERSION.SDK_INT >= 23) {
            scanSettingsBuilder.setCallbackType(1).setMatchMode(2);
        }
        if (Build.VERSION.SDK_INT >= 26) {
            scanSettingsBuilder.setLegacy(false);
        }
        this.scanner.startScan(scanFilters, scanSettingsBuilder.build(), this.scanCallback);
        if (applyFilters) {
            this.LOG.debug("restartScan: started scan for " + scanFilters.size() + " devices");
            updateNotification(true, scanFilters.size());
            this.currentState = ScanningState.SCANNING_WITH_FILTERS;
        } else {
            this.LOG.debug("restartScan: started scan for all devices");
            updateNotification(true, 0);
            this.currentState = ScanningState.SCANNING_WITHOUT_FILTERS;
        }
    }

    @Override // android.app.Service
    public IBinder onBind(Intent intent) {
        throw new UnsupportedOperationException("Not yet implemented");
    }
}
