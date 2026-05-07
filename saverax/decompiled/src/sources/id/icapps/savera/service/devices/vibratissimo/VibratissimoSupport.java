package id.icapps.savera.service.devices.vibratissimo;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.content.Intent;
import id.icapps.savera.deviceevents.GBDeviceEventBatteryInfo;
import id.icapps.savera.deviceevents.GBDeviceEventVersionInfo;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.service.btle.AbstractBTLEDeviceSupport;
import id.icapps.savera.service.btle.GattService;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.btle.actions.SetDeviceStateAction;
import id.icapps.savera.service.btle.profiles.IntentListener;
import id.icapps.savera.service.btle.profiles.battery.BatteryInfo;
import id.icapps.savera.service.btle.profiles.battery.BatteryInfoProfile;
import id.icapps.savera.service.btle.profiles.deviceinfo.DeviceInfo;
import id.icapps.savera.service.btle.profiles.deviceinfo.DeviceInfoProfile;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes6.dex */
public class VibratissimoSupport extends AbstractBTLEDeviceSupport {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) VibratissimoSupport.class);
    private final GBDeviceEventBatteryInfo batteryCmd;
    private final BatteryInfoProfile<VibratissimoSupport> batteryInfoProfile;
    private final DeviceInfoProfile<VibratissimoSupport> deviceInfoProfile;
    private final IntentListener mListener;
    private final GBDeviceEventVersionInfo versionCmd;

    public VibratissimoSupport() {
        super(LOG);
        this.versionCmd = new GBDeviceEventVersionInfo();
        this.batteryCmd = new GBDeviceEventBatteryInfo();
        this.mListener = new IntentListener() { // from class: id.icapps.savera.service.devices.vibratissimo.VibratissimoSupport.1
            @Override // id.icapps.savera.service.btle.profiles.IntentListener
            public void notify(Intent intent) {
                String s = intent.getAction();
                if (s.equals(DeviceInfoProfile.ACTION_DEVICE_INFO)) {
                    VibratissimoSupport.this.handleDeviceInfo((DeviceInfo) intent.getParcelableExtra(DeviceInfoProfile.EXTRA_DEVICE_INFO));
                } else if (s.equals(BatteryInfoProfile.ACTION_BATTERY_INFO)) {
                    VibratissimoSupport.this.handleBatteryInfo((BatteryInfo) intent.getParcelableExtra(BatteryInfoProfile.EXTRA_BATTERY_INFO));
                }
            }
        };
        addSupportedService(GattService.UUID_SERVICE_GENERIC_ACCESS);
        addSupportedService(GattService.UUID_SERVICE_GENERIC_ATTRIBUTE);
        addSupportedService(GattService.UUID_SERVICE_DEVICE_INFORMATION);
        addSupportedService(GattService.UUID_SERVICE_BATTERY_SERVICE);
        addSupportedService(UUID.fromString("00001523-1212-efde-1523-785feabcd123"));
        this.deviceInfoProfile = new DeviceInfoProfile<>(this);
        this.deviceInfoProfile.addListener(this.mListener);
        this.batteryInfoProfile = new BatteryInfoProfile<>(this);
        this.batteryInfoProfile.addListener(this.mListener);
        addSupportedProfile(this.deviceInfoProfile);
        addSupportedProfile(this.batteryInfoProfile);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleBatteryInfo(BatteryInfo info) {
        this.batteryCmd.level = (short) info.getPercentCharged();
        handleGBDeviceEvent(this.batteryCmd);
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport
    protected TransactionBuilder initializeDevice(TransactionBuilder builder) {
        builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.INITIALIZING, getContext()));
        requestDeviceInfo(builder);
        setInitialized(builder);
        this.batteryInfoProfile.requestBatteryInfo(builder);
        return builder;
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
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleDeviceInfo(DeviceInfo info) {
        LOG.warn("Device info: " + info);
        this.versionCmd.hwVersion = info.getHardwareRevision();
        this.versionCmd.fwVersion = info.getFirmwareRevision();
        handleGBDeviceEvent(this.versionCmd);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onFindDevice(boolean start) {
        onSetConstantVibration(start ? 255 : 0);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetConstantVibration(int intensity) {
        getQueue().clear();
        BluetoothGattCharacteristic characteristic2 = getCharacteristic(UUID.fromString("00001526-1212-efde-1523-785feabcd123"));
        BluetoothGattCharacteristic characteristic1 = getCharacteristic(UUID.fromString("00001524-1212-efde-1523-785feabcd123"));
        TransactionBuilder builder = new TransactionBuilder("vibration");
        builder.write(characteristic1, new byte[]{3, Byte.MIN_VALUE});
        builder.write(characteristic2, new byte[]{(byte) intensity, 0});
        builder.queue(getQueue());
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
        LOG.info("Unhandled characteristic read: " + characteristicUUID);
        return false;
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
