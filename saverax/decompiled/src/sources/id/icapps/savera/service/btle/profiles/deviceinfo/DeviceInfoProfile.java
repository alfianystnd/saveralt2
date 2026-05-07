package id.icapps.savera.service.btle.profiles.deviceinfo;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.content.Intent;
import id.icapps.savera.service.btle.AbstractBTLEDeviceSupport;
import id.icapps.savera.service.btle.GattCharacteristic;
import id.icapps.savera.service.btle.GattService;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.btle.profiles.AbstractBleProfile;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes16.dex */
public class DeviceInfoProfile<T extends AbstractBTLEDeviceSupport> extends AbstractBleProfile<T> {
    private final DeviceInfo deviceInfo;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) DeviceInfoProfile.class);
    private static final String ACTION_PREFIX = DeviceInfoProfile.class.getName() + "_";
    public static final String EXTRA_DEVICE_INFO = "DEVICE_INFO";
    public static final String ACTION_DEVICE_INFO = ACTION_PREFIX + EXTRA_DEVICE_INFO;
    public static final UUID SERVICE_UUID = GattService.UUID_SERVICE_DEVICE_INFORMATION;
    public static final UUID UUID_CHARACTERISTIC_MANUFACTURER_NAME_STRING = GattCharacteristic.UUID_CHARACTERISTIC_MANUFACTURER_NAME_STRING;
    public static final UUID UUID_CHARACTERISTIC_MODEL_NUMBER_STRING = GattCharacteristic.UUID_CHARACTERISTIC_MODEL_NUMBER_STRING;
    public static final UUID UUID_CHARACTERISTIC_SERIAL_NUMBER_STRING = GattCharacteristic.UUID_CHARACTERISTIC_SERIAL_NUMBER_STRING;
    public static final UUID UUID_CHARACTERISTIC_HARDWARE_REVISION_STRING = GattCharacteristic.UUID_CHARACTERISTIC_HARDWARE_REVISION_STRING;
    public static final UUID UUID_CHARACTERISTIC_FIRMWARE_REVISION_STRING = GattCharacteristic.UUID_CHARACTERISTIC_FIRMWARE_REVISION_STRING;
    public static final UUID UUID_CHARACTERISTIC_SOFTWARE_REVISION_STRING = GattCharacteristic.UUID_CHARACTERISTIC_SOFTWARE_REVISION_STRING;
    public static final UUID UUID_CHARACTERISTIC_SYSTEM_ID = GattCharacteristic.UUID_CHARACTERISTIC_SYSTEM_ID;
    public static final UUID UUID_CHARACTERISTIC_IEEE_11073_20601_REGULATORY_CERTIFICATION_DATA_LIST = GattCharacteristic.UUID_CHARACTERISTIC_IEEE_11073_20601_REGULATORY_CERTIFICATION_DATA_LIST;
    public static final UUID UUID_CHARACTERISTIC_PNP_ID = GattCharacteristic.UUID_CHARACTERISTIC_PNP_ID;

    public DeviceInfoProfile(T support) {
        super(support);
        this.deviceInfo = new DeviceInfo();
    }

    public void requestDeviceInfo(TransactionBuilder builder) {
        builder.read(getCharacteristic(UUID_CHARACTERISTIC_MANUFACTURER_NAME_STRING)).read(getCharacteristic(UUID_CHARACTERISTIC_MODEL_NUMBER_STRING)).read(getCharacteristic(UUID_CHARACTERISTIC_SERIAL_NUMBER_STRING)).read(getCharacteristic(UUID_CHARACTERISTIC_HARDWARE_REVISION_STRING)).read(getCharacteristic(UUID_CHARACTERISTIC_FIRMWARE_REVISION_STRING)).read(getCharacteristic(UUID_CHARACTERISTIC_SOFTWARE_REVISION_STRING)).read(getCharacteristic(UUID_CHARACTERISTIC_SYSTEM_ID)).read(getCharacteristic(UUID_CHARACTERISTIC_IEEE_11073_20601_REGULATORY_CERTIFICATION_DATA_LIST)).read(getCharacteristic(UUID_CHARACTERISTIC_PNP_ID));
    }

    @Override // id.icapps.savera.service.btle.AbstractGattCallback, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicRead(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, int status) {
        UUID charUuid = characteristic.getUuid();
        if (status == 0) {
            if (charUuid.equals(UUID_CHARACTERISTIC_MANUFACTURER_NAME_STRING)) {
                handleManufacturerName(characteristic);
                return true;
            }
            if (charUuid.equals(UUID_CHARACTERISTIC_MODEL_NUMBER_STRING)) {
                handleModelNumber(characteristic);
                return true;
            }
            if (charUuid.equals(UUID_CHARACTERISTIC_SERIAL_NUMBER_STRING)) {
                handleSerialNumber(characteristic);
                return true;
            }
            if (charUuid.equals(UUID_CHARACTERISTIC_HARDWARE_REVISION_STRING)) {
                handleHardwareRevision(characteristic);
                return true;
            }
            if (charUuid.equals(UUID_CHARACTERISTIC_FIRMWARE_REVISION_STRING)) {
                handleFirmwareRevision(characteristic);
                return true;
            }
            if (charUuid.equals(UUID_CHARACTERISTIC_SOFTWARE_REVISION_STRING)) {
                handleSoftwareRevision(characteristic);
                return true;
            }
            if (charUuid.equals(UUID_CHARACTERISTIC_SYSTEM_ID)) {
                handleSystemId(characteristic);
                return true;
            }
            if (charUuid.equals(UUID_CHARACTERISTIC_IEEE_11073_20601_REGULATORY_CERTIFICATION_DATA_LIST)) {
                handleRegulatoryCertificationData(characteristic);
                return true;
            }
            if (charUuid.equals(UUID_CHARACTERISTIC_PNP_ID)) {
                handlePnpId(characteristic);
                return true;
            }
            return false;
        }
        if (charUuid.equals(UUID_CHARACTERISTIC_MANUFACTURER_NAME_STRING) || charUuid.equals(UUID_CHARACTERISTIC_MODEL_NUMBER_STRING) || charUuid.equals(UUID_CHARACTERISTIC_SERIAL_NUMBER_STRING) || charUuid.equals(UUID_CHARACTERISTIC_HARDWARE_REVISION_STRING) || charUuid.equals(UUID_CHARACTERISTIC_FIRMWARE_REVISION_STRING) || charUuid.equals(UUID_CHARACTERISTIC_SOFTWARE_REVISION_STRING) || charUuid.equals(UUID_CHARACTERISTIC_SYSTEM_ID) || charUuid.equals(UUID_CHARACTERISTIC_IEEE_11073_20601_REGULATORY_CERTIFICATION_DATA_LIST) || charUuid.equals(UUID_CHARACTERISTIC_PNP_ID)) {
            LOG.warn("error reading from characteristic: {}, status={}", GattCharacteristic.toString(characteristic), Integer.valueOf(status));
            return false;
        }
        return false;
    }

    private void handleManufacturerName(BluetoothGattCharacteristic characteristic) {
        String name = characteristic.getStringValue(0).trim();
        this.deviceInfo.setManufacturerName(name);
        notify(createIntent(this.deviceInfo));
    }

    private void handleModelNumber(BluetoothGattCharacteristic characteristic) {
        String modelNumber = characteristic.getStringValue(0).trim();
        this.deviceInfo.setModelNumber(modelNumber);
        notify(createIntent(this.deviceInfo));
    }

    private void handleSerialNumber(BluetoothGattCharacteristic characteristic) {
        String serialNumber = characteristic.getStringValue(0).trim();
        this.deviceInfo.setSerialNumber(serialNumber);
        notify(createIntent(this.deviceInfo));
    }

    private void handleHardwareRevision(BluetoothGattCharacteristic characteristic) {
        String hardwareRevision = characteristic.getStringValue(0).trim();
        this.deviceInfo.setHardwareRevision(hardwareRevision);
        notify(createIntent(this.deviceInfo));
    }

    private void handleFirmwareRevision(BluetoothGattCharacteristic characteristic) {
        String firmwareRevision = characteristic.getStringValue(0).trim();
        this.deviceInfo.setFirmwareRevision(firmwareRevision);
        notify(createIntent(this.deviceInfo));
    }

    private void handleSoftwareRevision(BluetoothGattCharacteristic characteristic) {
        String softwareRevision = characteristic.getStringValue(0).trim();
        this.deviceInfo.setSoftwareRevision(softwareRevision);
        notify(createIntent(this.deviceInfo));
    }

    private void handleSystemId(BluetoothGattCharacteristic characteristic) {
        String systemId = characteristic.getStringValue(0).trim();
        this.deviceInfo.setSystemId(systemId);
        notify(createIntent(this.deviceInfo));
    }

    private void handleRegulatoryCertificationData(BluetoothGattCharacteristic characteristic) {
    }

    private void handlePnpId(BluetoothGattCharacteristic characteristic) {
        byte[] value = characteristic.getValue();
        if (value.length == 7) {
            notify(createIntent(this.deviceInfo));
        }
    }

    private Intent createIntent(DeviceInfo deviceInfo) {
        Intent intent = new Intent(ACTION_DEVICE_INFO);
        intent.putExtra(EXTRA_DEVICE_INFO, deviceInfo);
        return intent;
    }
}
