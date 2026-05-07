package id.icapps.savera.service.devices.nut;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.content.Intent;
import android.content.SharedPreferences;
import id.icapps.savera.GBApplication;
import id.icapps.savera.deviceevents.GBDeviceEventBatteryInfo;
import id.icapps.savera.deviceevents.GBDeviceEventVersionInfo;
import id.icapps.savera.devices.nut.NutConstants;
import id.icapps.savera.devices.nut.NutKey;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.service.btle.AbstractBTLEDeviceSupport;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.btle.actions.SetDeviceStateAction;
import id.icapps.savera.service.btle.profiles.IntentListener;
import id.icapps.savera.service.btle.profiles.battery.BatteryInfo;
import id.icapps.savera.service.btle.profiles.battery.BatteryInfoProfile;
import id.icapps.savera.service.btle.profiles.deviceinfo.DeviceInfo;
import id.icapps.savera.service.btle.profiles.deviceinfo.DeviceInfoProfile;
import id.icapps.savera.util.C2505GB;
import java.math.BigInteger;
import java.util.Arrays;
import java.util.Map;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes6.dex */
public class NutSupport extends AbstractBTLEDeviceSupport {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) NutSupport.class);
    private boolean authenticated;
    private final GBDeviceEventBatteryInfo batteryCmd;
    private final BatteryInfoProfile<NutSupport> batteryInfoProfile;
    private final DeviceInfoProfile<NutSupport> deviceInfoProfile;
    private BigInteger key1;
    private BigInteger key2;
    private final IntentListener listener;
    private SharedPreferences prefs;
    private boolean proprietary;

    public NutSupport() {
        super(LOG);
        this.batteryCmd = new GBDeviceEventBatteryInfo();
        this.listener = new IntentListener() { // from class: id.icapps.savera.service.devices.nut.NutSupport.1
            @Override // id.icapps.savera.service.btle.profiles.IntentListener
            public void notify(Intent intent) {
                String action = intent.getAction();
                if (action.equals(DeviceInfoProfile.ACTION_DEVICE_INFO)) {
                    NutSupport.this.handleDeviceInfo((DeviceInfo) intent.getParcelableExtra(DeviceInfoProfile.EXTRA_DEVICE_INFO));
                } else if (action.equals(BatteryInfoProfile.ACTION_BATTERY_INFO)) {
                    NutSupport.this.handleBatteryInfo((BatteryInfo) intent.getParcelableExtra(BatteryInfoProfile.EXTRA_BATTERY_INFO));
                } else {
                    NutSupport.LOG.warn("Unhandled intent given to listener");
                }
            }
        };
        this.prefs = null;
        this.proprietary = false;
        this.authenticated = true;
        addSupportedService(NutConstants.SERVICE_BATTERY);
        addSupportedService(NutConstants.SERVICE_DEVICE_INFO);
        addSupportedService(NutConstants.SERVICE_IMMEDIATE_ALERT);
        addSupportedService(NutConstants.SERVICE_LINK_LOSS);
        addSupportedService(NutConstants.SERVICE_PROPRIETARY_NUT);
        addSupportedService(NutConstants.SERVICE_UNKNOWN_2);
        this.deviceInfoProfile = new DeviceInfoProfile<>(this);
        this.deviceInfoProfile.addListener(this.listener);
        addSupportedProfile(this.deviceInfoProfile);
        this.batteryInfoProfile = new BatteryInfoProfile<>(this);
        this.batteryInfoProfile.addListener(this.listener);
        addSupportedProfile(this.batteryInfoProfile);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleBatteryInfo(BatteryInfo info) {
        LOG.info("Received Nut battery info");
        this.batteryCmd.level = (short) info.getPercentCharged();
        handleGBDeviceEvent(this.batteryCmd);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleDeviceInfo(DeviceInfo info) {
        LOG.info("Received Nut device info");
        LOG.info(String.valueOf(info));
        GBDeviceEventVersionInfo versionInfo = new GBDeviceEventVersionInfo();
        if (info.getHardwareRevision() != null) {
            versionInfo.hwVersion = info.getHardwareRevision();
        }
        if (info.getFirmwareRevision() != null) {
            versionInfo.fwVersion = info.getFirmwareRevision();
        }
        handleGBDeviceEvent(versionInfo);
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport
    protected TransactionBuilder initializeDevice(TransactionBuilder builder) {
        builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.INITIALIZING, getContext()));
        builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.INITIALIZED, getContext()));
        this.prefs = GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress());
        loadKeysFromPrefs();
        LOG.debug("Requesting device info!");
        this.deviceInfoProfile.requestDeviceInfo(builder);
        this.batteryInfoProfile.requestBatteryInfo(builder);
        this.proprietary = getCharacteristic(NutConstants.CHARAC_AUTH_STATUS) != null;
        if (this.proprietary) {
            this.authenticated = false;
            builder.notify(getCharacteristic(NutConstants.CHARAC_AUTH_STATUS), true);
            LOG.info("Enabled authentication status notify");
            builder.notify(getCharacteristic(NutConstants.CHARAC_UNKNOWN_2), true);
        } else {
            builder.notify(getCharacteristic(NutConstants.CHARAC_CHANGE_POWER), true);
        }
        readDeviceInfo();
        return builder;
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public boolean useAutoConnect() {
        return true;
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onFindDevice(boolean enable) {
        deviceImmediateAlert(enable);
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
        if (super.onCharacteristicChanged(gatt, characteristic)) {
            return true;
        }
        UUID characteristicUUID = characteristic.getUuid();
        if (characteristicUUID.equals(NutConstants.CHARAC_AUTH_STATUS)) {
            handleAuthResult(characteristic.getValue());
            return true;
        }
        LOG.info("Unhandled characteristic changed: " + characteristicUUID);
        return false;
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicRead(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, int status) {
        if (super.onCharacteristicRead(gatt, characteristic, status)) {
            return true;
        }
        UUID characteristicUUID = characteristic.getUuid();
        if (characteristicUUID.equals(NutConstants.CHARAC_SYSTEM_ID)) {
            return true;
        }
        LOG.info("Unhandled characteristic read: " + characteristicUUID);
        return false;
    }

    private void deviceLinkLossAlert(boolean z) {
        UUID uuid;
        if (this.proprietary) {
            uuid = NutConstants.CHARAC_CHANGE_POWER;
        } else {
            uuid = NutConstants.CHARAC_LINK_LOSS_ALERT_LEVEL;
        }
        byte[] bArr = {(byte) (!z ? 1 : 0)};
        if (z) {
            writeCharacteristic("Enable link loss alert", uuid, bArr);
        } else {
            writeCharacteristic("Disable link loss alert", uuid, bArr);
        }
    }

    private void deviceImmediateAlert(boolean enable) {
        UUID charac;
        if (this.proprietary) {
            charac = NutConstants.CHARAC_LINK_LOSS_ALERT_LEVEL;
            if (!this.authenticated) {
                LOG.warn("Not authenticated, can't alert");
                return;
            }
        } else {
            charac = NutConstants.CHARAC_CHANGE_POWER;
        }
        if (enable) {
            writeCharacteristic("Start alert", charac, new byte[]{4});
        } else {
            writeCharacteristic("Stop alert", charac, new byte[]{3});
        }
    }

    private void deviceWriteNewKey(byte[] key) {
        byte[] result_payload = new byte[key.length + 1];
        result_payload[0] = 4;
        System.arraycopy(key, 0, result_payload, 1, key.length);
        writeCharacteristic("Write new key", NutConstants.CHARAC_DFU_PW, result_payload);
    }

    private void deviceShutdown() {
        writeCharacteristic("Shutdown", NutConstants.CHARAC_CHANGE_POWER, new byte[]{6});
    }

    private void deviceDFU() {
        writeCharacteristic("Enable DFU mode", NutConstants.CHARAC_DFU_PW, new byte[]{20});
    }

    private void deviceWriteAlertDuration(int duration) {
        UUID charac;
        if (duration == 0) {
            duration = 15;
        }
        if (this.proprietary) {
            charac = NutConstants.CHARAC_DFU_PW;
        } else {
            charac = NutConstants.CHARAC_CHANGE_POWER;
        }
        writeCharacteristic("Write alert duration", charac, new byte[]{37, (byte) duration});
    }

    private void readHardwareInfo() {
        BluetoothGattCharacteristic characteristic = getCharacteristic(NutConstants.CHARAC_HARDWARE_VERSION);
        if (characteristic != null && (characteristic.getProperties() & 2) > 0) {
            readCharacteristic("Device read hardware", NutConstants.CHARAC_HARDWARE_VERSION);
        }
        BluetoothGattCharacteristic characteristic1 = getCharacteristic(NutConstants.CHARAC_MANUFACTURER_NAME);
        if (characteristic1 != null && (characteristic1.getProperties() & 2) > 0) {
            readCharacteristic("Read manufacturer", NutConstants.CHARAC_MANUFACTURER_NAME);
        }
    }

    private void readFirmwareInfo() {
        BluetoothGattCharacteristic characteristic = getCharacteristic(NutConstants.CHARAC_FIRMWARE_VERSION);
        if (characteristic != null && (characteristic.getProperties() & 2) > 0) {
            readCharacteristic("Read firmware version", NutConstants.CHARAC_FIRMWARE_VERSION);
        }
    }

    private void readBatteryInfo() {
        BluetoothGattCharacteristic characteristic = getCharacteristic(NutConstants.CHARAC_BATTERY_INFO);
        if (characteristic != null && (characteristic.getProperties() & 2) > 0) {
            readCharacteristic("Read battery info", NutConstants.CHARAC_BATTERY_INFO);
        }
    }

    private void loadKeysFromPrefs() {
        if (this.prefs != null) {
            LOG.info("Reading keys");
            this.key1 = new BigInteger(this.prefs.getString("nut_packet_key_1", "0"));
            this.key2 = new BigInteger(this.prefs.getString("nut_packet_key_2", "0"));
            if (this.key1.equals(BigInteger.ZERO) || this.key2.equals(BigInteger.ZERO)) {
                byte[] challenge = NutKey.hexStringToByteArrayNut(this.prefs.getString("nut_packet_challenge", "00"));
                byte[] response = NutKey.hexStringToByteArrayNut(this.prefs.getString("nut_response_challenge", "00"));
                if (Arrays.equals(challenge, new byte[]{0}) || Arrays.equals(response, new byte[]{0})) {
                    C2505GB.toast("No key available for the device", 1, 3);
                    return;
                }
                Map.Entry<BigInteger, BigInteger> key = NutKey.reversePasswordGeneration(challenge, response, this.gbDevice.getAddress());
                if (key == null) {
                    C2505GB.toast("No correct key available for the device", 1, 3);
                    return;
                }
                this.key1 = key.getKey();
                this.key2 = key.getValue();
                LOG.debug("Key was extracted from challenge-response packets");
                return;
            }
            LOG.debug("Key was preset");
        }
    }

    public final void handleAuthResult(byte[] received) {
        if (received != null && received.length != 0) {
            if (received[0] != 1) {
                if (received[0] == 3) {
                    if (received[1] == 85) {
                        LOG.debug("Successful password attempt or uninitialized");
                        this.authenticated = true;
                        initChara();
                        return;
                    }
                    LOG.debug("Error authenticating");
                    return;
                }
                if (received[0] == 5) {
                    LOG.debug("Password has been set");
                    return;
                } else {
                    LOG.debug("Invalid packet");
                    return;
                }
            }
            byte[] payload = new byte[17];
            payload[0] = 2;
            byte[] response = NutKey.passwordGeneration(this.gbDevice.getAddress(), received, this.key1, this.key2);
            System.arraycopy(response, 0, payload, 1, response.length);
            writeCharacteristic("Authentication", NutConstants.CHARAC_DFU_PW, payload);
            LOG.debug("Successfully sent auth");
        }
    }

    private void initChara() {
        if (this.proprietary) {
            writeCharacteristic("Init alert 1", NutConstants.CHARAC_LINK_LOSS_ALERT_LEVEL, new byte[]{0});
            writeCharacteristic("Init alert 2", NutConstants.CHARAC_LINK_LOSS_ALERT_LEVEL, new byte[]{0});
            writeCharacteristic("Init alert 3", NutConstants.CHARAC_LINK_LOSS_ALERT_LEVEL, new byte[]{0});
        }
    }

    private void readDeviceInfo() {
        readBatteryInfo();
        readHardwareInfo();
        readFirmwareInfo();
    }

    private void writeCharacteristic(String taskName, UUID charac, byte[] data) {
        BluetoothGattCharacteristic characteristic = getCharacteristic(charac);
        TransactionBuilder builder = new TransactionBuilder(taskName);
        builder.write(characteristic, data);
        builder.queue(getQueue());
    }

    private void readCharacteristic(String taskName, UUID charac) {
        BluetoothGattCharacteristic characteristic = getCharacteristic(charac);
        TransactionBuilder builder = new TransactionBuilder(taskName);
        builder.read(characteristic);
        builder.queue(getQueue());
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
