package id.icapps.savera.service.btle.profiles.battery;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.content.Intent;
import id.icapps.savera.service.btle.AbstractBTLEDeviceSupport;
import id.icapps.savera.service.btle.GattCharacteristic;
import id.icapps.savera.service.btle.GattService;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.btle.profiles.AbstractBleProfile;
import id.icapps.savera.service.btle.profiles.ValueDecoder;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes16.dex */
public class BatteryInfoProfile<T extends AbstractBTLEDeviceSupport> extends AbstractBleProfile {
    private final BatteryInfo batteryInfo;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) BatteryInfoProfile.class);
    private static final String ACTION_PREFIX = BatteryInfoProfile.class.getName() + "_";
    public static final String EXTRA_BATTERY_INFO = "BATTERY_INFO";
    public static final String ACTION_BATTERY_INFO = ACTION_PREFIX + EXTRA_BATTERY_INFO;
    public static final UUID SERVICE_UUID = GattService.UUID_SERVICE_BATTERY_SERVICE;
    public static final UUID UUID_CHARACTERISTIC_BATTERY_LEVEL = GattCharacteristic.UUID_CHARACTERISTIC_BATTERY_LEVEL;

    public BatteryInfoProfile(T support) {
        super(support);
        this.batteryInfo = new BatteryInfo();
    }

    public void requestBatteryInfo(TransactionBuilder builder) {
        builder.read(getCharacteristic(UUID_CHARACTERISTIC_BATTERY_LEVEL));
    }

    @Override // id.icapps.savera.service.btle.profiles.AbstractBleProfile
    public void enableNotify(TransactionBuilder builder, boolean enable) {
        builder.notify(getCharacteristic(UUID_CHARACTERISTIC_BATTERY_LEVEL), enable);
    }

    @Override // id.icapps.savera.service.btle.AbstractGattCallback, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicRead(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, int status) {
        if (status == 0) {
            UUID charUuid = characteristic.getUuid();
            if (charUuid.equals(UUID_CHARACTERISTIC_BATTERY_LEVEL)) {
                handleBatteryLevel(gatt, characteristic);
                return true;
            }
            LOG.info("Unexpected onCharacteristicRead: " + GattCharacteristic.toString(characteristic));
            return false;
        }
        LOG.warn("error reading from characteristic:" + GattCharacteristic.toString(characteristic));
        return false;
    }

    @Override // id.icapps.savera.service.btle.AbstractGattCallback, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
        return onCharacteristicRead(gatt, characteristic, 0);
    }

    private void handleBatteryLevel(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
        int percent = ValueDecoder.decodePercent(characteristic);
        this.batteryInfo.setPercentCharged(percent);
        notify(createIntent(this.batteryInfo));
    }

    private Intent createIntent(BatteryInfo batteryInfo) {
        Intent intent = new Intent(ACTION_BATTERY_INFO);
        intent.putExtra(EXTRA_BATTERY_INFO, batteryInfo);
        return intent;
    }
}
