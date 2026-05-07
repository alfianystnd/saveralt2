package id.icapps.savera.service.devices.miscale;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.content.Intent;
import android.content.SharedPreferences;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.deviceevents.GBDeviceEventVersionInfo;
import id.icapps.savera.devices.miband.MiBandService;
import id.icapps.savera.devices.miscale.MiScaleSampleProvider;
import id.icapps.savera.entities.MiScaleWeightSample;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.DeviceService;
import id.icapps.savera.service.btle.AbstractBTLEDeviceSupport;
import id.icapps.savera.service.btle.BLETypeConversions;
import id.icapps.savera.service.btle.GattCharacteristic;
import id.icapps.savera.service.btle.GattService;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.btle.actions.SetDeviceStateAction;
import id.icapps.savera.service.btle.profiles.IntentListener;
import id.icapps.savera.service.btle.profiles.deviceinfo.DeviceInfo;
import id.icapps.savera.service.btle.profiles.deviceinfo.DeviceInfoProfile;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes5.dex */
public class MiSmartScaleDeviceSupport extends AbstractBTLEDeviceSupport {
    private static final byte CFG_RESET_HISTORY = 18;
    private static final byte CFG_SMALL_OBJECTS = 16;
    private static final byte CFG_WEIGHT_UNIT = 4;
    private static final byte CMD_HISTORY_COMPLETE = 3;
    private static final byte CMD_HISTORY_END = 4;
    private static final byte CMD_HISTORY_QUERY = 2;
    private static final byte CMD_HISTORY_START = 1;
    private static final int SMALL_OBJECT_MAX_WEIGHT = 10;
    private final DeviceInfoProfile<MiSmartScaleDeviceSupport> deviceInfoProfile;
    private long userId;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) MiSmartScaleDeviceSupport.class);
    private static final UUID UUID_CHARACTERISTIC_CONFIG = UUID.fromString("00001542-0000-3512-2118-0009af100700");
    private static final UUID UUID_CHARACTERISTIC_WEIGHT_HISTORY = UUID.fromString("00002a2f-0000-3512-2118-0009af100700");

    public MiSmartScaleDeviceSupport() {
        super(LOG);
        this.userId = -1L;
        try {
            DBHandler db = GBApplication.acquireDB();
            try {
                this.userId = DBHelper.getUser(db.getDaoSession()).getId().longValue();
                if (db != null) {
                    db.close();
                }
            } finally {
            }
        } catch (Exception e) {
            LOG.error("Error acquiring database", (Throwable) e);
        }
        this.deviceInfoProfile = new DeviceInfoProfile<>(this);
        this.deviceInfoProfile.addListener(new IntentListener() { // from class: id.icapps.savera.service.devices.miscale.MiSmartScaleDeviceSupport$$ExternalSyntheticLambda0
            @Override // id.icapps.savera.service.btle.profiles.IntentListener
            public final void notify(Intent intent) {
                MiSmartScaleDeviceSupport.this.m704xda5297d8(intent);
            }
        });
        addSupportedService(GattService.UUID_SERVICE_GENERIC_ACCESS);
        addSupportedService(GattService.UUID_SERVICE_GENERIC_ATTRIBUTE);
        addSupportedService(GattService.UUID_SERVICE_DEVICE_INFORMATION);
        addSupportedService(GattService.UUID_SERVICE_WEIGHT_SCALE);
        addSupportedService(UUID.fromString(MiBandService.UUID_SERVICE_WEIGHT_SERVICE));
        addSupportedProfile(this.deviceInfoProfile);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$new$0$id-icapps-savera-service-devices-miscale-MiSmartScaleDeviceSupport, reason: not valid java name */
    public /* synthetic */ void m704xda5297d8(Intent intent) {
        DeviceInfo info;
        if (!DeviceInfoProfile.ACTION_DEVICE_INFO.equals(intent.getAction()) || (info = (DeviceInfo) intent.getParcelableExtra(DeviceInfoProfile.EXTRA_DEVICE_INFO)) == null) {
            return;
        }
        GBDeviceEventVersionInfo event = new GBDeviceEventVersionInfo();
        event.fwVersion = info.getSoftwareRevision();
        event.hwVersion = info.getHardwareRevision();
        handleGBDeviceEvent(event);
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport
    protected TransactionBuilder initializeDevice(TransactionBuilder builder) {
        builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.INITIALIZING, getContext()));
        this.deviceInfoProfile.requestDeviceInfo(builder);
        if (GBApplication.getPrefs().getBoolean("datetime_synconconnect", true)) {
            setTime(builder);
        }
        builder.notify(getCharacteristic(GattCharacteristic.UUID_CHARACTERISTIC_WEIGHT_MEASUREMENT), true);
        builder.notify(getCharacteristic(UUID_CHARACTERISTIC_WEIGHT_HISTORY), true);
        sendHistoryCommand(builder, (byte) 1, true);
        sendHistoryCommand(builder, (byte) 2, false);
        builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.INITIALIZED, getContext()));
        return builder;
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
        if (super.onCharacteristicChanged(gatt, characteristic)) {
            return true;
        }
        UUID uuid = characteristic.getUuid();
        if (!uuid.equals(GattCharacteristic.UUID_CHARACTERISTIC_WEIGHT_MEASUREMENT) && !uuid.equals(UUID_CHARACTERISTIC_WEIGHT_HISTORY)) {
            return false;
        }
        byte[] data = characteristic.getValue();
        if (data.length == 1 && data[0] == 3) {
            TransactionBuilder builder = createTransactionBuilder("ack");
            sendHistoryCommand(builder, (byte) 3, false);
            sendHistoryCommand(builder, (byte) 4, true);
            builder.notify(getCharacteristic(UUID_CHARACTERISTIC_WEIGHT_HISTORY), false);
            builder.queue(getQueue());
        } else {
            ByteBuffer buf = ByteBuffer.wrap(characteristic.getValue());
            List<WeightMeasurement> measurements = new ArrayList<>();
            for (WeightMeasurement measurement = WeightMeasurement.decode(buf); measurement != null; measurement = WeightMeasurement.decode(buf)) {
                measurements.add(measurement);
            }
            saveMeasurements(measurements);
        }
        return true;
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onReset(int flags) {
        if ((flags & 2) == 0) {
            return;
        }
        try {
            TransactionBuilder builder = performInitialized("reset");
            setConfigValue(builder, (byte) 18, (byte) 0);
            builder.queue(getQueue());
        } catch (IOException e) {
            LOG.error("Error", (Throwable) e);
        }
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSendConfiguration(String config) {
        SharedPreferences prefs = GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress());
        try {
            TransactionBuilder builder = performInitialized(DeviceService.EXTRA_CONFIG);
            if (config.equals(DeviceSettingsPreferenceConst.PREF_MISCALE_WEIGHT_UNIT)) {
                int unit = Integer.parseInt(prefs.getString(DeviceSettingsPreferenceConst.PREF_MISCALE_WEIGHT_UNIT, "0"));
                setConfigValue(builder, (byte) 4, (byte) unit);
            } else if (config.equals(DeviceSettingsPreferenceConst.PREF_MISCALE_SMALL_OBJECTS)) {
                boolean enabled = prefs.getBoolean(DeviceSettingsPreferenceConst.PREF_MISCALE_SMALL_OBJECTS, false);
                setConfigValue(builder, (byte) 16, enabled ? (byte) 1 : (byte) 0);
            }
            builder.queue(getQueue());
        } catch (IOException e) {
            LOG.error("Error", (Throwable) e);
        }
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public boolean useAutoConnect() {
        return false;
    }

    private void setTime(TransactionBuilder builder) {
        GregorianCalendar now = BLETypeConversions.createCalendar();
        byte[] time = BLETypeConversions.calendarToCurrentTime(now, 0);
        builder.write(getCharacteristic(GattCharacteristic.UUID_CHARACTERISTIC_CURRENT_TIME), time);
    }

    private void setConfigValue(TransactionBuilder builder, byte config, byte value) {
        byte[] data = {6, config, 0, value};
        builder.write(getCharacteristic(UUID_CHARACTERISTIC_CONFIG), data);
    }

    private void sendHistoryCommand(TransactionBuilder builder, byte cmd, boolean includeUserId) {
        ByteBuffer buf = ByteBuffer.allocate(includeUserId ? 5 : 1);
        buf.put(cmd);
        if (includeUserId) {
            buf.putInt((int) this.userId);
        }
        builder.write(getCharacteristic(UUID_CHARACTERISTIC_WEIGHT_HISTORY), buf.array());
    }

    private void saveMeasurements(List<WeightMeasurement> measurements) {
        SharedPreferences prefs = GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress());
        boolean allowSmallObjects = prefs.getBoolean(DeviceSettingsPreferenceConst.PREF_MISCALE_SMALL_OBJECTS, false);
        try {
            DBHandler db = GBApplication.acquireDB();
            try {
                MiScaleSampleProvider provider = new MiScaleSampleProvider(getDevice(), db.getDaoSession());
                ArrayList arrayList = new ArrayList();
                Long userId = DBHelper.getUser(db.getDaoSession()).getId();
                Long deviceId = DBHelper.getDevice(getDevice(), db.getDaoSession()).getId();
                for (WeightMeasurement measurement : measurements) {
                    if (allowSmallObjects || measurement.getWeightKg() >= 10.0f) {
                        arrayList.add(new MiScaleWeightSample(measurement.getTimestamp().getTime(), deviceId.longValue(), userId.longValue(), measurement.getWeightKg()));
                    }
                }
                provider.addSamples(arrayList);
                if (db != null) {
                    db.close();
                }
            } finally {
            }
        } catch (Exception e) {
            LOG.error("Error acquiring database", (Throwable) e);
        }
    }
}
