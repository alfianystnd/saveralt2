package id.icapps.savera.service.btle;

import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattService;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import androidx.core.content.ContextCompat;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.Prefs;
import id.icapps.savera.util.StringUtils;
import java.util.HashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes11.dex */
public class BleIntentApi {
    public static final String BLE_API_COMMAND_READ = "id.icapps.savera.ble_api.commands.CHARACTERISTIC_READ";
    public static final String BLE_API_COMMAND_WRITE = "id.icapps.savera.ble_api.commands.CHARACTERISTIC_WRITE";
    public static final String BLE_API_EVENT_CHARACTERISTIC_CHANGED = "id.icapps.savera.ble_api.events.CHARACTERISTIC_CHANGED";
    private Context context;
    GBDevice device;
    BtLEQueue queue;
    private boolean intentApiEnabledDeviceState = false;
    private boolean intentApiEnabledReadWrite = false;
    private boolean intentApiEnabledNotifications = false;
    private String intentApiPackage = "";
    private boolean intentApiCharacteristicReceiverRegistered = false;
    private boolean intentApiDeviceStateReceiverRegistered = false;
    private String lastReportedState = null;
    private final HashMap<String, BluetoothGattCharacteristic> characteristics = new HashMap<>();
    BroadcastReceiver intentApiReceiver = new BroadcastReceiver() { // from class: id.icapps.savera.service.btle.BleIntentApi.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            boolean isWrite = BleIntentApi.BLE_API_COMMAND_WRITE.equals(action);
            boolean isRead = BleIntentApi.BLE_API_COMMAND_READ.equals(action);
            if ((!isWrite && !isRead) || !BleIntentApi.this.concernsThisDevice(intent)) {
                return;
            }
            if (!BleIntentApi.this.getDevice().getState().equalsOrHigherThan(GBDevice.State.INITIALIZED)) {
                BleIntentApi.this.logger.error(String.format("BLE API: Device %s not initialized.", BleIntentApi.this.getDevice()));
                return;
            }
            String uuid = intent.getStringExtra("EXTRA_CHARACTERISTIC_UUID");
            if (StringUtils.isNullOrEmpty(uuid)) {
                BleIntentApi.this.logger.error("BLE API: missing EXTRA_CHARACTERISTIC_UUID");
                return;
            }
            String hexData = intent.getStringExtra("EXTRA_PAYLOAD");
            if (!isWrite || hexData != null) {
                BluetoothGattCharacteristic characteristic = (BluetoothGattCharacteristic) BleIntentApi.this.characteristics.get(uuid);
                if (characteristic == null) {
                    BleIntentApi.this.logger.error("Characteristic {} not found", uuid);
                    return;
                } else if (isWrite) {
                    new TransactionBuilder("BLE API write").write(characteristic, StringUtils.hexToBytes(hexData)).queue(BleIntentApi.this.getQueue());
                    return;
                } else {
                    if (isRead) {
                        new TransactionBuilder("BLE API read").read(characteristic).queue(BleIntentApi.this.getQueue());
                        return;
                    }
                    return;
                }
            }
            BleIntentApi.this.logger.error("BLE API: missing EXTRA_PAYLOAD");
        }
    };
    Logger logger = LoggerFactory.getLogger((Class<?>) BleIntentApi.class);

    public static boolean isEnabled(GBDevice device) {
        Prefs devicePrefs = GBApplication.getDevicePrefs(device);
        boolean intentApiEnabledReadWrite = devicePrefs.getBoolean(DeviceSettingsPreferenceConst.PREFS_KEY_DEVICE_BLE_API_DEVICE_READ_WRITE, false);
        boolean intentApiEnabledNotifications = devicePrefs.getBoolean(DeviceSettingsPreferenceConst.PREFS_KEY_DEVICE_BLE_API_DEVICE_NOTIFY, false);
        boolean intentApiEnabledDeviceState = devicePrefs.getBoolean(DeviceSettingsPreferenceConst.PREFS_KEY_DEVICE_BLE_API_DEVICE_STATE, false);
        return intentApiEnabledReadWrite | intentApiEnabledNotifications | intentApiEnabledDeviceState;
    }

    public void onCharacteristicChanged(BluetoothGattCharacteristic characteristic) {
        if (!this.intentApiEnabledNotifications) {
            return;
        }
        Intent intent = getBleApiIntent(BLE_API_EVENT_CHARACTERISTIC_CHANGED);
        if (!StringUtils.isNullOrEmpty(this.intentApiPackage)) {
            intent.setPackage(this.intentApiPackage);
        }
        intent.putExtra("EXTRA_CHARACTERISTIC", characteristic.getUuid().toString());
        intent.putExtra("EXTRA_PAYLOAD", StringUtils.bytesToHex(characteristic.getValue()));
        getContext().sendBroadcast(intent);
    }

    public void initializeDevice(TransactionBuilder builder) {
        if (this.intentApiEnabledNotifications) {
            for (BluetoothGattCharacteristic characteristic : this.characteristics.values()) {
                builder.notify(characteristic, true);
            }
        }
    }

    public void dispose() {
        registerBleApiCharacteristicReceivers(false);
    }

    public void onSendConfiguration(String config) {
        if (!StringUtils.isNullOrEmpty(config) && config.startsWith("prefs_device_ble_api_")) {
            C2505GB.toast(getContext().getString(C1661R.string.toast_setting_requires_reconnect), 0, 1);
        }
    }

    public Context getContext() {
        return this.context;
    }

    public BtLEQueue getQueue() {
        return this.queue;
    }

    public void setQueue(BtLEQueue queue) {
        this.queue = queue;
    }

    private void registerBleApiCharacteristicReceivers(boolean enable) {
        if (enable == this.intentApiCharacteristicReceiverRegistered) {
            return;
        }
        if (enable) {
            IntentFilter filter = new IntentFilter();
            filter.addAction(BLE_API_COMMAND_READ);
            filter.addAction(BLE_API_COMMAND_WRITE);
            ContextCompat.registerReceiver(getContext(), this.intentApiReceiver, filter, 2);
        } else {
            getContext().unregisterReceiver(this.intentApiReceiver);
        }
        this.intentApiCharacteristicReceiverRegistered = this.intentApiEnabledReadWrite;
    }

    public void addService(BluetoothGattService service) {
        for (BluetoothGattCharacteristic characteristic : service.getCharacteristics()) {
            this.characteristics.put(characteristic.getUuid().toString(), characteristic);
        }
    }

    public void handleBLEApiPrefs() {
        Prefs devicePrefs = GBApplication.getDevicePrefs(getDevice());
        this.intentApiEnabledReadWrite = devicePrefs.getBoolean(DeviceSettingsPreferenceConst.PREFS_KEY_DEVICE_BLE_API_DEVICE_READ_WRITE, false);
        this.intentApiEnabledNotifications = devicePrefs.getBoolean(DeviceSettingsPreferenceConst.PREFS_KEY_DEVICE_BLE_API_DEVICE_NOTIFY, false);
        this.intentApiEnabledDeviceState = devicePrefs.getBoolean(DeviceSettingsPreferenceConst.PREFS_KEY_DEVICE_BLE_API_DEVICE_STATE, false);
        this.intentApiPackage = devicePrefs.getString(DeviceSettingsPreferenceConst.PREFS_KEY_DEVICE_BLE_API_PACKAGE, "");
        registerBleApiCharacteristicReceivers(this.intentApiEnabledReadWrite);
    }

    public static Intent getBleApiIntent(String deviceAddress, String action) {
        Intent updateIntent = new Intent(action);
        updateIntent.putExtra(BLEScanService.EXTRA_DEVICE_ADDRESS, deviceAddress);
        return updateIntent;
    }

    private Intent getBleApiIntent(String action) {
        return getBleApiIntent(getDevice().getAddress(), action);
    }

    public BleIntentApi(Context context, GBDevice device) {
        this.context = context;
        this.device = device;
    }

    public GBDevice getDevice() {
        return this.device;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean concernsThisDevice(Intent intent) {
        String deviceAddress = intent.getStringExtra(BLEScanService.EXTRA_DEVICE_ADDRESS);
        if (StringUtils.isNullOrEmpty(deviceAddress)) {
            this.logger.error("BLE API: missing EXTRA_DEVICE_ADDRESS");
            return false;
        }
        return deviceAddress.equalsIgnoreCase(getDevice().getAddress());
    }
}
