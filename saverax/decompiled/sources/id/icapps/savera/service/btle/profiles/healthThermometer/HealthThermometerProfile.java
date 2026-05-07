package id.icapps.savera.service.btle.profiles.healthThermometer;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.content.Intent;
import id.icapps.savera.service.btle.AbstractBTLEDeviceSupport;
import id.icapps.savera.service.btle.GattCharacteristic;
import id.icapps.savera.service.btle.GattService;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.btle.profiles.AbstractBleProfile;
import id.icapps.savera.service.btle.profiles.ValueDecoder;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes10.dex */
public class HealthThermometerProfile<T extends AbstractBTLEDeviceSupport> extends AbstractBleProfile<T> {
    private final TemperatureInfo temperatureInfo;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) HealthThermometerProfile.class);
    private static final String ACTION_PREFIX = HealthThermometerProfile.class.getName() + "_";
    public static final String EXTRA_TEMPERATURE_INFO = "TEMPERATURE_INFO";
    public static final String ACTION_TEMPERATURE_INFO = ACTION_PREFIX + EXTRA_TEMPERATURE_INFO;
    public static final UUID SERVICE_UUID = GattService.UUID_SERVICE_HEALTH_THERMOMETER;
    public static final UUID UUID_CHARACTERISTIC_TEMPERATURE_MEASUREMENT = GattCharacteristic.UUID_CHARACTERISTIC_TEMPERATURE_MEASUREMENT;
    public static final UUID UUID_CHARACTERISTIC_MEASUREMENT_INTERVAL = GattCharacteristic.UUID_CHARACTERISTIC_MEASUREMENT_INTERVAL;

    public HealthThermometerProfile(T support) {
        super(support);
        this.temperatureInfo = new TemperatureInfo();
    }

    public void requestMeasurementInterval(TransactionBuilder builder) {
        builder.read(getCharacteristic(UUID_CHARACTERISTIC_MEASUREMENT_INTERVAL));
    }

    public void setMeasurementInterval(TransactionBuilder builder, byte[] value) {
        builder.write(getCharacteristic(GattCharacteristic.UUID_CHARACTERISTIC_MEASUREMENT_INTERVAL), value);
    }

    @Override // id.icapps.savera.service.btle.profiles.AbstractBleProfile
    public void enableNotify(TransactionBuilder builder, boolean enable) {
        builder.notify(getCharacteristic(UUID_CHARACTERISTIC_TEMPERATURE_MEASUREMENT), enable);
    }

    @Override // id.icapps.savera.service.btle.AbstractGattCallback, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicRead(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, int status) {
        if (status == 0) {
            UUID charUuid = characteristic.getUuid();
            if (charUuid.equals(UUID_CHARACTERISTIC_MEASUREMENT_INTERVAL)) {
                handleMeasurementInterval(gatt, characteristic);
                return true;
            }
            if (charUuid.equals(UUID_CHARACTERISTIC_TEMPERATURE_MEASUREMENT)) {
                handleTemperatureMeasurement(gatt, characteristic);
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

    private void handleMeasurementInterval(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
        LOG.debug("Health thermometer received Measurement Interval: " + ValueDecoder.decodeInt(characteristic));
    }

    private void handleTemperatureMeasurement(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
        byte metadata = characteristic.getValue()[0];
        int year = characteristic.getIntValue(18, 5).intValue();
        int month = characteristic.getIntValue(17, 7).intValue();
        int day = characteristic.getIntValue(17, 8).intValue();
        int hour = characteristic.getIntValue(17, 9).intValue();
        int minute = characteristic.getIntValue(17, 10).intValue();
        int second = characteristic.getIntValue(17, 11).intValue();
        Calendar c = GregorianCalendar.getInstance();
        c.set(year, month - 1, day, hour, minute, second);
        Date date = c.getTime();
        float temperature = characteristic.getFloatValue(52, 1).floatValue();
        int temperature_type = characteristic.getIntValue(17, 12).intValue();
        LOG.debug("Received measurement of " + temperature + "° with Timestamp " + date + ", metadata is " + Integer.toBinaryString((metadata & 255) + 256).substring(1));
        this.temperatureInfo.setTemperature(temperature);
        this.temperatureInfo.setTemperatureType(temperature_type);
        this.temperatureInfo.setTimestamp(date);
        notify(createIntent(this.temperatureInfo));
    }

    private Intent createIntent(TemperatureInfo temperatureInfo) {
        Intent intent = new Intent(ACTION_TEMPERATURE_INFO);
        intent.putExtra(EXTRA_TEMPERATURE_INFO, temperatureInfo);
        return intent;
    }
}
