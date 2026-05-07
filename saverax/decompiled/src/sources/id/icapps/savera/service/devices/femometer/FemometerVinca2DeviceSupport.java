package id.icapps.savera.service.devices.femometer;

import android.bluetooth.BluetoothGattCharacteristic;
import android.content.Intent;
import android.content.SharedPreferences;
import cyanogenmod.profiles.RingModeSettings;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.deviceevents.GBDeviceEventBatteryInfo;
import id.icapps.savera.deviceevents.GBDeviceEventVersionInfo;
import id.icapps.savera.devices.femometer.FemometerVinca2SampleProvider;
import id.icapps.savera.entities.FemometerVinca2TemperatureSample;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.Alarm;
import id.icapps.savera.model.BatteryState;
import id.icapps.savera.service.btle.AbstractBTLEDeviceSupport;
import id.icapps.savera.service.btle.BLETypeConversions;
import id.icapps.savera.service.btle.GattCharacteristic;
import id.icapps.savera.service.btle.GattService;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.btle.actions.SetDeviceStateAction;
import id.icapps.savera.service.btle.profiles.IntentListener;
import id.icapps.savera.service.btle.profiles.battery.BatteryInfo;
import id.icapps.savera.service.btle.profiles.battery.BatteryInfoProfile;
import id.icapps.savera.service.btle.profiles.deviceinfo.DeviceInfo;
import id.icapps.savera.service.btle.profiles.deviceinfo.DeviceInfoProfile;
import id.icapps.savera.service.btle.profiles.healthThermometer.HealthThermometerProfile;
import id.icapps.savera.service.btle.profiles.healthThermometer.TemperatureInfo;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes13.dex */
public class FemometerVinca2DeviceSupport extends AbstractBTLEDeviceSupport {
    private final BatteryInfoProfile<FemometerVinca2DeviceSupport> batteryInfoProfile;
    private final DeviceInfoProfile<FemometerVinca2DeviceSupport> deviceInfoProfile;
    private final HealthThermometerProfile<FemometerVinca2DeviceSupport> healthThermometerProfile;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) FemometerVinca2DeviceSupport.class);
    public static final UUID UNKNOWN_SERVICE_UUID = UUID.fromString(String.format(AbstractBTLEDeviceSupport.BASE_UUID, "fef5"));
    public static final UUID CONFIGURATION_SERVICE_UUID = UUID.fromString("0f0e0d0c-0b0a-0908-0706-050403020100");
    public static final UUID CONFIGURATION_SERVICE_ALARM_CHARACTERISTIC = UUID.fromString("1f1e1d1c-1b1a-1918-1716-151413121110");
    public static final UUID CONFIGURATION_SERVICE_SETTING_CHARACTERISTIC = UUID.fromString("2f2e2d2c-2b2a-2928-2726-252423222120");
    public static final UUID CONFIGURATION_SERVICE_INDICATION_CHARACTERISTIC = UUID.fromString("3f3e3d3c-3b3a-3938-3736-353433323130");

    public FemometerVinca2DeviceSupport() {
        super(LOG);
        addSupportedService(GattService.UUID_SERVICE_GENERIC_ACCESS);
        addSupportedService(GattService.UUID_SERVICE_GENERIC_ATTRIBUTE);
        addSupportedService(GattService.UUID_SERVICE_BATTERY_SERVICE);
        addSupportedService(GattService.UUID_SERVICE_DEVICE_INFORMATION);
        addSupportedService(GattService.UUID_SERVICE_HEALTH_THERMOMETER);
        addSupportedService(GattService.UUID_SERVICE_CURRENT_TIME);
        addSupportedService(GattService.UUID_SERVICE_REFERENCE_TIME_UPDATE);
        addSupportedService(UNKNOWN_SERVICE_UUID);
        addSupportedService(CONFIGURATION_SERVICE_UUID);
        IntentListener deviceInfoListener = new IntentListener() { // from class: id.icapps.savera.service.devices.femometer.FemometerVinca2DeviceSupport$$ExternalSyntheticLambda0
            @Override // id.icapps.savera.service.btle.profiles.IntentListener
            public final void notify(Intent intent) {
                FemometerVinca2DeviceSupport.this.m691xf7fda402(intent);
            }
        };
        this.deviceInfoProfile = new DeviceInfoProfile<>(this);
        this.deviceInfoProfile.addListener(deviceInfoListener);
        addSupportedProfile(this.deviceInfoProfile);
        IntentListener batteryListener = new IntentListener() { // from class: id.icapps.savera.service.devices.femometer.FemometerVinca2DeviceSupport$$ExternalSyntheticLambda1
            @Override // id.icapps.savera.service.btle.profiles.IntentListener
            public final void notify(Intent intent) {
                FemometerVinca2DeviceSupport.this.m692xbf098b03(intent);
            }
        };
        this.batteryInfoProfile = new BatteryInfoProfile<>(this);
        this.batteryInfoProfile.addListener(batteryListener);
        addSupportedProfile(this.batteryInfoProfile);
        IntentListener temperatureListener = new IntentListener() { // from class: id.icapps.savera.service.devices.femometer.FemometerVinca2DeviceSupport$$ExternalSyntheticLambda2
            @Override // id.icapps.savera.service.btle.profiles.IntentListener
            public final void notify(Intent intent) {
                FemometerVinca2DeviceSupport.this.m693x86157204(intent);
            }
        };
        this.healthThermometerProfile = new HealthThermometerProfile<>(this);
        this.healthThermometerProfile.addListener(temperatureListener);
        addSupportedProfile(this.healthThermometerProfile);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$new$0$id-icapps-savera-service-devices-femometer-FemometerVinca2DeviceSupport, reason: not valid java name */
    public /* synthetic */ void m691xf7fda402(Intent intent) {
        DeviceInfo info;
        String action = intent.getAction();
        if (!DeviceInfoProfile.ACTION_DEVICE_INFO.equals(action) || (info = (DeviceInfo) intent.getParcelableExtra(DeviceInfoProfile.EXTRA_DEVICE_INFO)) == null) {
            return;
        }
        GBDeviceEventVersionInfo versionCmd = new GBDeviceEventVersionInfo();
        versionCmd.hwVersion = info.getHardwareRevision();
        versionCmd.fwVersion = info.getSoftwareRevision();
        handleGBDeviceEvent(versionCmd);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$new$1$id-icapps-savera-service-devices-femometer-FemometerVinca2DeviceSupport, reason: not valid java name */
    public /* synthetic */ void m692xbf098b03(Intent intent) {
        BatteryInfo info = (BatteryInfo) intent.getParcelableExtra(BatteryInfoProfile.EXTRA_BATTERY_INFO);
        if (info == null) {
            return;
        }
        GBDeviceEventBatteryInfo batteryEvent = new GBDeviceEventBatteryInfo();
        batteryEvent.state = BatteryState.BATTERY_NORMAL;
        batteryEvent.level = info.getPercentCharged();
        evaluateGBDeviceEvent(batteryEvent);
        handleGBDeviceEvent(batteryEvent);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$new$2$id-icapps-savera-service-devices-femometer-FemometerVinca2DeviceSupport, reason: not valid java name */
    public /* synthetic */ void m693x86157204(Intent intent) {
        TemperatureInfo info = (TemperatureInfo) intent.getParcelableExtra(HealthThermometerProfile.EXTRA_TEMPERATURE_INFO);
        if (info == null) {
            return;
        }
        handleMeasurement(info);
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public boolean useAutoConnect() {
        return false;
    }

    private byte[] byteArray(int data) {
        return new byte[]{(byte) data};
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport
    protected TransactionBuilder initializeDevice(TransactionBuilder builder) {
        builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.INITIALIZING, getContext()));
        this.batteryInfoProfile.requestBatteryInfo(builder);
        this.batteryInfoProfile.enableNotify(builder, true);
        getDevice().setFirmwareVersion("N/A");
        getDevice().setFirmwareVersion2("N/A");
        this.deviceInfoProfile.requestDeviceInfo(builder);
        BluetoothGattCharacteristic c2 = getCharacteristic(CONFIGURATION_SERVICE_SETTING_CHARACTERISTIC);
        builder.write(c2, byteArray(33));
        builder.write(c2, byteArray(2));
        builder.write(c2, byteArray(3));
        builder.write(c2, byteArray(5));
        setCurrentTime(builder);
        builder.notify(getCharacteristic(CONFIGURATION_SERVICE_INDICATION_CHARACTERISTIC), true);
        this.healthThermometerProfile.enableNotify(builder, true);
        this.healthThermometerProfile.setMeasurementInterval(builder, new byte[]{1, 0});
        builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.INITIALIZED, getContext()));
        return builder;
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetTime() {
        TransactionBuilder builder = new TransactionBuilder("set time");
        setCurrentTime(builder);
        builder.queue(getQueue());
    }

    private void setCurrentTime(TransactionBuilder builder) {
        GregorianCalendar now = BLETypeConversions.createCalendar();
        byte[] bytesCurrentTime = BLETypeConversions.calendarToCurrentTime(now, 0);
        builder.write(getCharacteristic(GattCharacteristic.UUID_CHARACTERISTIC_CURRENT_TIME), bytesCurrentTime);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetAlarms(ArrayList<? extends Alarm> alarms) {
        try {
            TransactionBuilder builder = performInitialized("applyThermometerSetting");
            Alarm alarm = alarms.get(0);
            byte[] alarm_bytes = {(byte) (alarm.getEnabled() ? 1 : 0), (byte) alarm.getHour(), (byte) alarm.getMinute()};
            builder.write(getCharacteristic(CONFIGURATION_SERVICE_ALARM_CHARACTERISTIC), alarm_bytes);
            builder.write(getCharacteristic(CONFIGURATION_SERVICE_SETTING_CHARACTERISTIC), byteArray(1));
            builder.queue(getQueue());
        } catch (IOException e) {
            LOG.warn(" Unable to apply setting ", (Throwable) e);
        }
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSendConfiguration(String config) {
        char c;
        SharedPreferences sharedPreferences = GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress());
        LOG.info(" onSendConfiguration: " + config);
        try {
            TransactionBuilder builder = performInitialized("sendConfig: " + config);
            switch (config.hashCode()) {
                case -1008420381:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_TEMPERATURE_SCALE_CF)) {
                        c = 2;
                        break;
                    }
                    c = 65535;
                    break;
                case -810883302:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_VOLUME)) {
                        c = 1;
                        break;
                    }
                    c = 65535;
                    break;
                case 998436381:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_FEMOMETER_MEASUREMENT_MODE)) {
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
                    setMeasurementMode(sharedPreferences);
                    break;
                case 1:
                    setVolume(sharedPreferences);
                    break;
                case 2:
                    String scale = sharedPreferences.getString(DeviceSettingsPreferenceConst.PREF_TEMPERATURE_SCALE_CF, "c");
                    int value = "c".equals(scale) ? 10 : 11;
                    applySetting(byteArray(value), null);
                    break;
            }
            builder.queue(getQueue());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    private void setMeasurementMode(SharedPreferences sharedPreferences) {
        char c;
        String measurementMode = sharedPreferences.getString(DeviceSettingsPreferenceConst.PREF_FEMOMETER_MEASUREMENT_MODE, RingModeSettings.RING_MODE_NORMAL);
        byte[] confirmation = byteArray(30);
        switch (measurementMode.hashCode()) {
            case -1039745817:
                if (measurementMode.equals(RingModeSettings.RING_MODE_NORMAL)) {
                    c = 1;
                    break;
                }
                c = 65535;
                break;
            case -318750117:
                if (measurementMode.equals("precise")) {
                    c = 2;
                    break;
                }
                c = 65535;
                break;
            case 107947501:
                if (measurementMode.equals("quick")) {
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
                applySetting(byteArray(26), confirmation);
                return;
            case 1:
                applySetting(byteArray(28), confirmation);
                return;
            case 2:
                applySetting(byteArray(29), confirmation);
                return;
            default:
                return;
        }
    }

    private void setVolume(SharedPreferences sharedPreferences) {
        int volume = sharedPreferences.getInt(DeviceSettingsPreferenceConst.PREF_VOLUME, 50);
        byte[] confirmation = byteArray(253);
        if (volume < 11) {
            applySetting(byteArray(9), confirmation);
        } else if (volume < 21) {
            applySetting(byteArray(20), confirmation);
        } else {
            applySetting(byteArray(22), confirmation);
        }
    }

    private void applySetting(byte[] value, byte[] confirmation) {
        try {
            TransactionBuilder builder = performInitialized("applyThermometerSetting");
            builder.write(getCharacteristic(CONFIGURATION_SERVICE_SETTING_CHARACTERISTIC), value);
            if (confirmation != null) {
                builder.write(getCharacteristic(CONFIGURATION_SERVICE_SETTING_CHARACTERISTIC), confirmation);
            }
            builder.queue(getQueue());
        } catch (IOException e) {
            LOG.warn(" Unable to apply setting ", (Throwable) e);
        }
    }

    private void handleMeasurement(TemperatureInfo info) {
        Date timestamp = info.getTimestamp();
        float temperature = info.getTemperature();
        int temperatureType = info.getTemperatureType();
        try {
            DBHandler db = GBApplication.acquireDB();
            try {
                Long userId = DBHelper.getUser(db.getDaoSession()).getId();
                Long deviceId = DBHelper.getDevice(getDevice(), db.getDaoSession()).getId();
                long time = timestamp.getTime();
                FemometerVinca2SampleProvider sampleProvider = new FemometerVinca2SampleProvider(getDevice(), db.getDaoSession());
                FemometerVinca2TemperatureSample temperatureSample = new FemometerVinca2TemperatureSample(time, deviceId.longValue(), userId.longValue(), temperature, temperatureType);
                sampleProvider.addSample((FemometerVinca2SampleProvider) temperatureSample);
                if (db != null) {
                    db.close();
                }
            } finally {
            }
        } catch (Exception e) {
            LOG.error("Error acquiring database", (Throwable) e);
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
