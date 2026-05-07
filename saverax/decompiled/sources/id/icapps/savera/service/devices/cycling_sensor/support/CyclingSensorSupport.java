package id.icapps.savera.service.devices.cycling_sensor.support;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.content.Intent;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.deviceevents.GBDeviceEventBatteryInfo;
import id.icapps.savera.devices.cycling_sensor.p003db.CyclingSampleProvider;
import id.icapps.savera.entities.CyclingSample;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.Device;
import id.icapps.savera.entities.User;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.DeviceService;
import id.icapps.savera.service.btle.BLEScanService;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.btle.actions.NotifyAction;
import id.icapps.savera.service.btle.actions.ReadAction;
import id.icapps.savera.service.btle.actions.SetDeviceStateAction;
import id.icapps.savera.service.btle.profiles.battery.BatteryInfoProfile;
import id.icapps.savera.util.Prefs;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes12.dex */
public class CyclingSensorSupport extends CyclingSensorBaseSupport {
    private BluetoothGattCharacteristic batteryCharacteristic;
    private long lastMeasurementTime;
    private CyclingSpeedCadenceMeasurement lastReportedMeasurement;
    private long nextPersistenceTimestamp;
    private long persistenceInterval;
    private float wheelCircumferenceMeters;
    public static final UUID UUID_CYCLING_SENSOR_SERVICE = UUID.fromString("00001816-0000-1000-8000-00805f9b34fb");
    public static final UUID UUID_CYCLING_SENSOR_CSC_MEASUREMENT = UUID.fromString("00002a5b-0000-1000-8000-00805f9b34fb");
    private static final Logger logger = LoggerFactory.getLogger((Class<?>) CyclingSensorSupport.class);

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes12.dex */
    public static class CyclingSpeedCadenceMeasurement {
        private static final int FLAG_CADENCE_DATA_PRESENT = 2;
        private static final int FLAG_REVOLUTION_DATA_PRESENT = 1;
        private int crankRevolutionCount;
        private int lastCrankRevolutionTimeTicks;
        public int lastRevolutionTimeTicks;
        public int revolutionCount;
        public boolean revolutionDataPresent = false;
        public boolean cadenceDataPresent = false;

        CyclingSpeedCadenceMeasurement() {
        }

        public static CyclingSpeedCadenceMeasurement fromPayload(byte[] payload) throws RuntimeException {
            if (payload.length < 7) {
                throw new RuntimeException("wrong payload length");
            }
            ByteBuffer buffer = ByteBuffer.wrap(payload).order(ByteOrder.LITTLE_ENDIAN);
            byte flags = buffer.get();
            boolean revolutionDataPresent = (flags | 1) == 1;
            boolean cadenceDataPresent = (flags | 2) == 2;
            CyclingSpeedCadenceMeasurement result = new CyclingSpeedCadenceMeasurement();
            if (revolutionDataPresent) {
                result.revolutionDataPresent = true;
                result.revolutionCount = buffer.getInt() & (-1);
                result.lastRevolutionTimeTicks = buffer.getShort() & 65535;
            }
            if (cadenceDataPresent) {
                result.cadenceDataPresent = true;
                result.crankRevolutionCount = buffer.getInt();
                result.lastCrankRevolutionTimeTicks = buffer.getShort();
            }
            return result;
        }

        public String toString() {
            return String.format("Measurement revolutions: %d, time ticks %d", Integer.valueOf(this.revolutionCount), Integer.valueOf(this.lastRevolutionTimeTicks));
        }
    }

    public CyclingSensorSupport() {
        super(logger);
        this.nextPersistenceTimestamp = 0L;
        this.lastReportedMeasurement = null;
        this.lastMeasurementTime = 0L;
        this.batteryCharacteristic = null;
        addSupportedService(UUID_CYCLING_SENSOR_SERVICE);
        addSupportedService(BatteryInfoProfile.SERVICE_UUID);
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSendConfiguration(String config) {
        char c;
        switch (config.hashCode()) {
            case 1262829981:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_CYCLING_SENSOR_PERSISTENCE_INTERVAL)) {
                    c = 0;
                    break;
                }
                c = 65535;
                break;
            case 1675384361:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_CYCLING_SENSOR_WHEEL_DIAMETER)) {
                    c = 1;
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
            case 1:
                loadConfiguration();
                return;
            default:
                return;
        }
    }

    private void loadConfiguration() {
        Prefs deviceSpecificPrefs = new Prefs(GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress()));
        this.persistenceInterval = deviceSpecificPrefs.getInt(DeviceSettingsPreferenceConst.PREF_CYCLING_SENSOR_PERSISTENCE_INTERVAL, 60) * 1000;
        this.nextPersistenceTimestamp = 0L;
        float wheelDiameter = deviceSpecificPrefs.getFloat(DeviceSettingsPreferenceConst.PREF_CYCLING_SENSOR_WHEEL_DIAMETER, 29.0f);
        this.wheelCircumferenceMeters = ((float) ((wheelDiameter * 2.54d) * 3.141592653589793d)) / 100.0f;
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport
    protected TransactionBuilder initializeDevice(TransactionBuilder builder) {
        builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.INITIALIZING, getContext()));
        BluetoothGattCharacteristic measurementCharacteristic = getCharacteristic(UUID_CYCLING_SENSOR_CSC_MEASUREMENT);
        builder.add(new NotifyAction(measurementCharacteristic, true));
        builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.INITIALIZED, getContext()));
        this.batteryCharacteristic = getCharacteristic(BatteryInfoProfile.UUID_CHARACTERISTIC_BATTERY_LEVEL);
        if (this.batteryCharacteristic != null) {
            builder.add(new ReadAction(this.batteryCharacteristic));
        }
        loadConfiguration();
        this.gbDevice.setFirmwareVersion("1.0.0");
        return builder;
    }

    private void handleMeasurementCharacteristic(BluetoothGattCharacteristic characteristic) {
        byte[] value = characteristic.getValue();
        if (value == null || value.length < 7) {
            logger.error("Measurement characteristic value length smaller than 7");
            return;
        }
        CyclingSpeedCadenceMeasurement measurement = null;
        try {
            measurement = CyclingSpeedCadenceMeasurement.fromPayload(value);
        } catch (RuntimeException e) {
        }
        if (measurement == null || !measurement.revolutionDataPresent) {
            return;
        }
        handleCyclingSpeedMeasurement(measurement);
    }

    private void handleCyclingSpeedMeasurement(CyclingSpeedCadenceMeasurement currentMeasurement) {
        logger.debug("Measurement " + currentMeasurement);
        long now = System.currentTimeMillis();
        Float speed = null;
        long lastMeasurementDelta = now - this.lastMeasurementTime;
        if (lastMeasurementDelta <= 30000) {
            int ticksPassed = currentMeasurement.lastRevolutionTimeTicks - this.lastReportedMeasurement.lastRevolutionTimeTicks;
            int millisDelta = (int) (ticksPassed * 0.9765625f);
            if (millisDelta > 0) {
                int revolutionsDelta = currentMeasurement.revolutionCount - this.lastReportedMeasurement.revolutionCount;
                float revolutionsPerSecond = revolutionsDelta * (1000.0f / millisDelta);
                speed = Float.valueOf(this.wheelCircumferenceMeters * revolutionsPerSecond);
            }
        }
        this.lastReportedMeasurement = currentMeasurement;
        this.lastMeasurementTime = now;
        CyclingSample sample = new CyclingSample();
        if (currentMeasurement.revolutionDataPresent) {
            sample.setRevolutionCount(Integer.valueOf(currentMeasurement.revolutionCount));
            sample.setSpeed(speed);
            sample.setDistance(Float.valueOf(currentMeasurement.revolutionCount * this.wheelCircumferenceMeters));
        }
        sample.setTimestamp(now);
        Intent liveIntent = new Intent(DeviceService.ACTION_REALTIME_SAMPLES);
        liveIntent.putExtra(GBDevice.EXTRA_DEVICE, getDevice());
        liveIntent.putExtra(DeviceService.EXTRA_REALTIME_SAMPLE, sample);
        liveIntent.putExtra(BLEScanService.EXTRA_DEVICE_ADDRESS, getDevice().getAddress());
        LocalBroadcastManager.getInstance(getContext()).sendBroadcast(liveIntent);
        if (now < this.nextPersistenceTimestamp) {
            return;
        }
        this.nextPersistenceTimestamp = this.persistenceInterval + now;
        try {
            DBHandler handler = GBApplication.acquireDB();
            try {
                DaoSession session = handler.getDaoSession();
                CyclingSampleProvider sampleProvider = new CyclingSampleProvider(getDevice(), session);
                Device databaseDevice = DBHelper.getDevice(getDevice(), session);
                User databaseUser = DBHelper.getUser(session);
                sample.setDevice(databaseDevice);
                sample.setUser(databaseUser);
                sampleProvider.addSample((CyclingSampleProvider) sample);
                if (handler != null) {
                    handler.close();
                }
            } finally {
            }
        } catch (Exception e) {
            logger.error("failed adding DB cycling sample");
        }
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicRead(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, int status) {
        byte[] value = characteristic.getValue();
        if (characteristic.equals(this.batteryCharacteristic) && value != null && value.length == 1) {
            GBDeviceEventBatteryInfo info = new GBDeviceEventBatteryInfo();
            info.level = characteristic.getValue()[0];
            handleGBDeviceEvent(info);
        }
        return true;
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
        if (characteristic.getUuid().equals(UUID_CYCLING_SENSOR_CSC_MEASUREMENT)) {
            handleMeasurementCharacteristic(characteristic);
            return true;
        }
        return false;
    }
}
