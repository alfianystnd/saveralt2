package id.icapps.savera.service.devices.mijia_lywsd;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.content.Intent;
import android.content.SharedPreferences;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.deviceevents.GBDeviceEventBatteryInfo;
import id.icapps.savera.deviceevents.GBDeviceEventVersionInfo;
import id.icapps.savera.devices.mijia_lywsd.AbstractMijiaLywsdCoordinator;
import id.icapps.savera.devices.pebble.PebbleColor;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.BatteryState;
import id.icapps.savera.service.btle.AbstractBTLEDeviceSupport;
import id.icapps.savera.service.btle.GattService;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.btle.actions.SetDeviceStateAction;
import id.icapps.savera.service.btle.profiles.IntentListener;
import id.icapps.savera.service.btle.profiles.deviceinfo.DeviceInfo;
import id.icapps.savera.service.btle.profiles.deviceinfo.DeviceInfoProfile;
import id.icapps.savera.util.C2505GB;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.SimpleTimeZone;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.util.Objects;

/* loaded from: classes6.dex */
public class MijiaLywsdSupport extends AbstractBTLEDeviceSupport {
    public static final int COMFORT_LEVEL_LENGTH_LYWSD03 = 6;
    public static final int COMFORT_LEVEL_LENGTH_XMWSDJ04 = 8;
    private final GBDeviceEventBatteryInfo batteryCmd;
    private final DeviceInfoProfile<MijiaLywsdSupport> deviceInfoProfile;
    private final IntentListener mListener;
    private final GBDeviceEventVersionInfo versionCmd;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) MijiaLywsdSupport.class);
    private static final UUID UUID_TIME = UUID.fromString("ebe0ccb7-7a0a-4b0c-8a1a-6ff2997da3a6");
    private static final UUID UUID_BATTERY = UUID.fromString("ebe0ccc4-7a0a-4b0c-8a1a-6ff2997da3a6");
    private static final UUID UUID_SCALE = UUID.fromString("ebe0ccbe-7a0a-4b0c-8a1a-6ff2997da3a6");
    private static final UUID UUID_COMFORT_LEVEL = UUID.fromString("ebe0ccd7-7a0a-4b0c-8a1a-6ff2997da3a6");
    private static final UUID UUID_CONN_INTERVAL = UUID.fromString("ebe0ccd8-7a0a-4b0c-8a1a-6ff2997da3a6");

    public MijiaLywsdSupport() {
        super(LOG);
        this.versionCmd = new GBDeviceEventVersionInfo();
        this.batteryCmd = new GBDeviceEventBatteryInfo();
        this.mListener = new IntentListener() { // from class: id.icapps.savera.service.devices.mijia_lywsd.MijiaLywsdSupport.1
            @Override // id.icapps.savera.service.btle.profiles.IntentListener
            public void notify(Intent intent) {
                String s = intent.getAction();
                if (Objects.equals(s, DeviceInfoProfile.ACTION_DEVICE_INFO)) {
                    MijiaLywsdSupport.this.handleDeviceInfo((DeviceInfo) intent.getParcelableExtra(DeviceInfoProfile.EXTRA_DEVICE_INFO));
                }
            }
        };
        addSupportedService(GattService.UUID_SERVICE_GENERIC_ACCESS);
        addSupportedService(GattService.UUID_SERVICE_GENERIC_ATTRIBUTE);
        addSupportedService(GattService.UUID_SERVICE_DEVICE_INFORMATION);
        addSupportedService(UUID.fromString("ebe0ccb0-7a0a-4b0c-8a1a-6ff2997da3a6"));
        this.deviceInfoProfile = new DeviceInfoProfile<>(this);
        this.deviceInfoProfile.addListener(this.mListener);
        addSupportedProfile(this.deviceInfoProfile);
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport
    protected TransactionBuilder initializeDevice(TransactionBuilder builder) {
        builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.INITIALIZING, getContext()));
        requestDeviceInfo(builder);
        boolean supportsSetTime = getCoordinator().supportsSetTime();
        if (supportsSetTime && GBApplication.getPrefs().getBoolean("datetime_synconconnect", true)) {
            setTime(builder);
        }
        getBatteryInfo(builder);
        getComfortLevel(builder);
        setConnectionInterval(builder);
        setInitialized(builder);
        return builder;
    }

    protected AbstractMijiaLywsdCoordinator getCoordinator() {
        return (AbstractMijiaLywsdCoordinator) this.gbDevice.getDeviceCoordinator();
    }

    private void setTime(TransactionBuilder builder) {
        BluetoothGattCharacteristic timeCharacteristc = getCharacteristic(UUID_TIME);
        long ts = System.currentTimeMillis();
        byte offsetHours = (byte) (SimpleTimeZone.getDefault().getOffset(ts) / 3600000);
        long ts2 = ((250 + ts) + 500) / 1000;
        builder.write(timeCharacteristc, new byte[]{(byte) (ts2 & 255), (byte) ((ts2 >> 8) & 255), (byte) ((ts2 >> 16) & 255), (byte) (255 & (ts2 >> 24)), offsetHours});
    }

    private void setConnectionInterval(TransactionBuilder builder) {
        BluetoothGattCharacteristic intervalCharacteristc = getCharacteristic(UUID_CONN_INTERVAL);
        builder.write(intervalCharacteristc, new byte[]{PebbleColor.Orange, 1});
    }

    private void getBatteryInfo(TransactionBuilder builder) {
        BluetoothGattCharacteristic batteryCharacteristc = getCharacteristic(UUID_BATTERY);
        builder.read(batteryCharacteristc);
    }

    private void getComfortLevel(TransactionBuilder builder) {
        BluetoothGattCharacteristic comfortCharacteristc = getCharacteristic(UUID_COMFORT_LEVEL);
        builder.read(comfortCharacteristc);
    }

    private void setTemperatureScale(TransactionBuilder builder, SharedPreferences prefs) {
        String scale = prefs.getString(DeviceSettingsPreferenceConst.PREF_TEMPERATURE_SCALE_CF, "");
        BluetoothGattCharacteristic scaleCharacteristc = getCharacteristic(UUID_SCALE);
        builder.write(scaleCharacteristc, new byte[]{(byte) ("f".equals(scale) ? 1 : 255)});
    }

    private void setComfortLevel(TransactionBuilder builder, SharedPreferences prefs) {
        int length = prefs.getInt(DeviceSettingsPreferenceConst.PREF_MIJIA_LYWSD_COMFORT_CHARACTERISTIC_LENGTH, 0);
        int temperatureLower = prefs.getInt(DeviceSettingsPreferenceConst.PREF_MIJIA_LYWSD_COMFORT_TEMPERATURE_LOWER, 19);
        int temperatureUpper = prefs.getInt(DeviceSettingsPreferenceConst.PREF_MIJIA_LYWSD_COMFORT_TEMPERATURE_UPPER, 27);
        int humidityLower = prefs.getInt(DeviceSettingsPreferenceConst.PREF_MIJIA_LYWSD_COMFORT_HUMIDITY_LOWER, 20);
        int humidityUpper = prefs.getInt(DeviceSettingsPreferenceConst.PREF_MIJIA_LYWSD_COMFORT_HUMIDITY_UPPER, 85);
        if (temperatureLower > temperatureUpper || humidityLower > humidityUpper) {
            return;
        }
        BluetoothGattCharacteristic comfortCharacteristc = getCharacteristic(UUID_COMFORT_LEVEL);
        ByteBuffer buf = ByteBuffer.allocate(length);
        buf.order(ByteOrder.LITTLE_ENDIAN);
        switch (length) {
            case 6:
                buf.putShort((short) (temperatureUpper * 100));
                buf.putShort((short) (temperatureLower * 100));
                buf.put((byte) humidityUpper);
                buf.put((byte) humidityLower);
                break;
            case 7:
            default:
                return;
            case 8:
                buf.putShort((short) (temperatureUpper * 10));
                buf.putShort((short) (temperatureLower * 10));
                buf.putShort((short) (humidityUpper * 10));
                buf.putShort((short) (humidityLower * 10));
                break;
        }
        builder.write(comfortCharacteristc, buf.array());
    }

    private void handleBatteryInfo(byte[] value, int status) {
        if (status == 0) {
            this.batteryCmd.level = value[0];
            this.batteryCmd.state = this.batteryCmd.level > 20 ? BatteryState.BATTERY_NORMAL : BatteryState.BATTERY_LOW;
            handleGBDeviceEvent(this.batteryCmd);
        }
    }

    private void handleComfortLevel(byte[] value, int status) {
        int temperatureUpper;
        int temperatureLower;
        int humidityUpper;
        int humidityLower;
        if (status != 0) {
            return;
        }
        ByteBuffer buf = ByteBuffer.wrap(value);
        buf.order(ByteOrder.LITTLE_ENDIAN);
        switch (value.length) {
            case 6:
                int temperatureUpper2 = buf.getShort();
                temperatureUpper = temperatureUpper2 / 100;
                temperatureLower = buf.getShort() / 100;
                humidityUpper = buf.get();
                humidityLower = buf.get();
                break;
            case 7:
            default:
                LOG.error("Unknown comfort level characteristic: {}", C2505GB.hexdump(value));
                return;
            case 8:
                temperatureUpper = buf.getShort() / 10;
                temperatureLower = buf.getShort() / 10;
                humidityUpper = buf.getShort() / 10;
                humidityLower = buf.getShort() / 10;
                break;
        }
        SharedPreferences prefs = GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress());
        prefs.edit().putInt(DeviceSettingsPreferenceConst.PREF_MIJIA_LYWSD_COMFORT_CHARACTERISTIC_LENGTH, value.length).putInt(DeviceSettingsPreferenceConst.PREF_MIJIA_LYWSD_COMFORT_TEMPERATURE_LOWER, temperatureLower).putInt(DeviceSettingsPreferenceConst.PREF_MIJIA_LYWSD_COMFORT_TEMPERATURE_UPPER, temperatureUpper).putInt(DeviceSettingsPreferenceConst.PREF_MIJIA_LYWSD_COMFORT_HUMIDITY_LOWER, humidityLower).putInt(DeviceSettingsPreferenceConst.PREF_MIJIA_LYWSD_COMFORT_HUMIDITY_UPPER, humidityUpper).apply();
    }

    private void requestDeviceInfo(TransactionBuilder builder) {
        LOG.debug("Requesting Device Info!");
        this.deviceInfoProfile.requestDeviceInfo(builder);
    }

    private void setInitialized(TransactionBuilder builder) {
        builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.INITIALIZED, getContext()));
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public boolean useAutoConnect() {
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleDeviceInfo(DeviceInfo info) {
        LOG.warn("Device info: " + info);
        this.versionCmd.hwVersion = info.getHardwareRevision();
        this.versionCmd.fwVersion = info.getFirmwareRevision();
        handleGBDeviceEvent(this.versionCmd);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetTime() {
        try {
            TransactionBuilder builder = performInitialized("Set time");
            setTime(builder);
            builder.queue(getQueue());
        } catch (IOException e) {
            LOG.error("Error setting time on LYWSD02", (Throwable) e);
            C2505GB.toast("Error setting time on LYWSD02", 1, 3, e);
        }
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
        if (super.onCharacteristicChanged(gatt, characteristic)) {
            return true;
        }
        UUID characteristicUUID = characteristic.getUuid();
        LOG.info("Unhandled characteristic changed: " + characteristicUUID);
        return false;
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicRead(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, int status) {
        if (super.onCharacteristicRead(gatt, characteristic, status)) {
            return true;
        }
        UUID characteristicUUID = characteristic.getUuid();
        if (UUID_BATTERY.equals(characteristicUUID)) {
            handleBatteryInfo(characteristic.getValue(), status);
            return true;
        }
        if (UUID_COMFORT_LEVEL.equals(characteristicUUID)) {
            handleComfortLevel(characteristic.getValue(), status);
            return true;
        }
        LOG.info("Unhandled characteristic read: " + characteristicUUID);
        return false;
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSendConfiguration(String config) {
        char c;
        SharedPreferences prefs = GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress());
        try {
            TransactionBuilder builder = performInitialized("Sending configuration for option: " + config);
            switch (config.hashCode()) {
                case -1008420381:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_TEMPERATURE_SCALE_CF)) {
                        c = 0;
                        break;
                    }
                    c = 65535;
                    break;
                case 373778538:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_MIJIA_LYWSD_COMFORT_TEMPERATURE_LOWER)) {
                        c = 1;
                        break;
                    }
                    c = 65535;
                    break;
                case 382113291:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_MIJIA_LYWSD_COMFORT_TEMPERATURE_UPPER)) {
                        c = 2;
                        break;
                    }
                    c = 65535;
                    break;
                case 1935466753:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_MIJIA_LYWSD_COMFORT_HUMIDITY_LOWER)) {
                        c = 3;
                        break;
                    }
                    c = 65535;
                    break;
                case 1943801506:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_MIJIA_LYWSD_COMFORT_HUMIDITY_UPPER)) {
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
                    setTemperatureScale(builder, prefs);
                    break;
                case 1:
                case 2:
                case 3:
                case 4:
                    setComfortLevel(builder, prefs);
                    break;
            }
            builder.queue(getQueue());
        } catch (IOException e) {
            LOG.error("Error setting configuration on LYWSD02", (Throwable) e);
            C2505GB.toast("Error setting configuration", 1, 3, e);
        }
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport
    public boolean getImplicitCallbackModify() {
        return true;
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport
    public boolean getSendWriteRequestResponse() {
        return false;
    }
}
