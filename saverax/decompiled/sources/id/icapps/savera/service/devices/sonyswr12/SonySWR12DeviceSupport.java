package id.icapps.savera.service.devices.sonyswr12;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.content.Intent;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.deviceevents.GBDeviceEventBatteryInfo;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.Alarm;
import id.icapps.savera.service.btle.AbstractBTLEDeviceSupport;
import id.icapps.savera.service.btle.GattService;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.btle.profiles.IntentListener;
import id.icapps.savera.service.btle.profiles.battery.BatteryInfo;
import id.icapps.savera.service.btle.profiles.battery.BatteryInfoProfile;
import id.icapps.savera.service.devices.sonyswr12.entities.activity.EventBase;
import id.icapps.savera.service.devices.sonyswr12.entities.activity.EventFactory;
import id.icapps.savera.service.devices.sonyswr12.entities.alarm.BandAlarm;
import id.icapps.savera.service.devices.sonyswr12.entities.alarm.BandAlarms;
import id.icapps.savera.service.devices.sonyswr12.entities.control.CommandCode;
import id.icapps.savera.service.devices.sonyswr12.entities.control.ControlPointLowVibration;
import id.icapps.savera.service.devices.sonyswr12.entities.control.ControlPointWithValue;
import id.icapps.savera.service.devices.sonyswr12.entities.time.BandTime;
import id.icapps.savera.util.C2505GB;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Iterator;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes4.dex */
public class SonySWR12DeviceSupport extends AbstractBTLEDeviceSupport {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) SonySWR12DeviceSupport.class);
    private final BatteryInfoProfile<SonySWR12DeviceSupport> batteryInfoProfile;
    private final IntentListener mListener;
    private SonySWR12HandlerThread processor;

    public SonySWR12DeviceSupport() {
        super(LOG);
        this.processor = null;
        this.mListener = new IntentListener() { // from class: id.icapps.savera.service.devices.sonyswr12.SonySWR12DeviceSupport.1
            @Override // id.icapps.savera.service.btle.profiles.IntentListener
            public void notify(Intent intent) {
                if (intent.getAction().equals(BatteryInfoProfile.ACTION_BATTERY_INFO)) {
                    BatteryInfo info = (BatteryInfo) intent.getParcelableExtra(BatteryInfoProfile.EXTRA_BATTERY_INFO);
                    GBDeviceEventBatteryInfo gbInfo = new GBDeviceEventBatteryInfo();
                    gbInfo.level = (short) info.getPercentCharged();
                    SonySWR12DeviceSupport.this.handleGBDeviceEvent(gbInfo);
                }
            }
        };
        addSupportedService(GattService.UUID_SERVICE_BATTERY_SERVICE);
        addSupportedService(SonySWR12Constants.UUID_SERVICE_AHS);
        this.batteryInfoProfile = new BatteryInfoProfile<>(this);
        this.batteryInfoProfile.addListener(this.mListener);
        addSupportedProfile(this.batteryInfoProfile);
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport
    protected TransactionBuilder initializeDevice(TransactionBuilder builder) {
        initialize();
        setTime(builder);
        this.batteryInfoProfile.requestBatteryInfo(builder);
        return builder;
    }

    private SonySWR12HandlerThread getProcessor() {
        if (this.processor == null) {
            this.processor = new SonySWR12HandlerThread(getDevice(), getContext());
            this.processor.start();
        }
        return this.processor;
    }

    private void initialize() {
        if (this.gbDevice.getState() != GBDevice.State.INITIALIZED) {
            this.gbDevice.setFirmwareVersion("N/A");
            this.gbDevice.setFirmwareVersion2("N/A");
            this.gbDevice.setState(GBDevice.State.INITIALIZED);
            this.gbDevice.sendDeviceUpdateIntent(getContext());
        }
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public boolean useAutoConnect() {
        return false;
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetTime() {
        try {
            TransactionBuilder builder = performInitialized("setTime");
            setTime(builder);
            builder.queue(getQueue());
        } catch (Exception e) {
            C2505GB.toast(getContext(), "Error setting time: " + e.getLocalizedMessage(), 1, 3);
        }
    }

    private void setTime(TransactionBuilder builder) {
        BluetoothGattCharacteristic timeCharacteristic = getCharacteristic(SonySWR12Constants.UUID_CHARACTERISTIC_TIME);
        builder.write(timeCharacteristic, new BandTime(Calendar.getInstance()).toByteArray());
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetAlarms(ArrayList<? extends Alarm> alarms) {
        try {
            BluetoothGattCharacteristic alarmCharacteristic = getCharacteristic(SonySWR12Constants.UUID_CHARACTERISTIC_ALARM);
            TransactionBuilder builder = performInitialized("alarm");
            int prefInterval = Integer.valueOf(GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()).getString(DeviceSettingsPreferenceConst.PREF_SONYSWR12_SMART_INTERVAL, "0")).intValue();
            ArrayList<BandAlarm> bandAlarmList = new ArrayList<>();
            Iterator<? extends Alarm> it = alarms.iterator();
            while (it.hasNext()) {
                Alarm alarm = it.next();
                BandAlarm bandAlarm = BandAlarm.fromAppAlarm(alarm, bandAlarmList.size(), alarm.getSmartWakeup() ? prefInterval : 0);
                if (bandAlarm != null) {
                    bandAlarmList.add(bandAlarm);
                }
            }
            builder.write(alarmCharacteristic, new BandAlarms(bandAlarmList).toByteArray());
            builder.queue(getQueue());
        } catch (Exception e) {
            C2505GB.toast(getContext(), "Error setting alarms: " + e.getLocalizedMessage(), 1, 3);
        }
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicRead(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, int status) {
        return super.onCharacteristicRead(gatt, characteristic, status);
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
        if (super.onCharacteristicChanged(gatt, characteristic)) {
            return true;
        }
        UUID uuid = characteristic.getUuid();
        if (!uuid.equals(SonySWR12Constants.UUID_CHARACTERISTIC_EVENT)) {
            return false;
        }
        try {
            EventBase event = EventFactory.readEventFromByteArray(characteristic.getValue());
            getProcessor().process(event);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onFetchRecordedData(int dataTypes) {
        try {
            TransactionBuilder builder = performInitialized("fetchActivity");
            builder.notify(getCharacteristic(SonySWR12Constants.UUID_CHARACTERISTIC_EVENT), true);
            ControlPointWithValue flushControl = new ControlPointWithValue(CommandCode.FLUSH_ACTIVITY, 0);
            builder.write(getCharacteristic(SonySWR12Constants.UUID_CHARACTERISTIC_CONTROL_POINT), flushControl.toByteArray());
            builder.queue(getQueue());
        } catch (Exception e) {
            LOG.error("failed to fetch activity data", (Throwable) e);
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onEnableRealtimeHeartRateMeasurement(boolean enable) {
        try {
            TransactionBuilder builder = performInitialized("HeartRateTest");
            builder.notify(getCharacteristic(SonySWR12Constants.UUID_CHARACTERISTIC_EVENT), enable);
            ControlPointWithValue controlPointHeart = new ControlPointWithValue(CommandCode.HEARTRATE_REALTIME, enable ? 1 : 0);
            builder.write(getCharacteristic(SonySWR12Constants.UUID_CHARACTERISTIC_CONTROL_POINT), controlPointHeart.toByteArray());
            builder.queue(getQueue());
        } catch (IOException ex) {
            LOG.error("Unable to read heart rate from Sony device", (Throwable) ex);
        }
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSendConfiguration(String config) {
        char c;
        try {
            int i = 1;
            switch (config.hashCode()) {
                case -1985891157:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_SONYSWR12_STAMINA)) {
                        c = 0;
                        break;
                    }
                    c = 65535;
                    break;
                case -1046400856:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_SONYSWR12_LOW_VIBRATION)) {
                        c = 1;
                        break;
                    }
                    c = 65535;
                    break;
                case -37160271:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_SONYSWR12_SMART_INTERVAL)) {
                        c = 2;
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
                    if (!GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()).getBoolean(config, false)) {
                        i = 0;
                    }
                    int status = i;
                    TransactionBuilder builder = performInitialized(config);
                    ControlPointWithValue vibrationControl = new ControlPointWithValue(CommandCode.STAMINA_MODE, status);
                    builder.write(getCharacteristic(SonySWR12Constants.UUID_CHARACTERISTIC_CONTROL_POINT), vibrationControl.toByteArray());
                    builder.queue(getQueue());
                    return;
                case 1:
                    boolean isEnabled = GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()).getBoolean(config, false);
                    TransactionBuilder builder2 = performInitialized(config);
                    ControlPointLowVibration vibrationControl2 = new ControlPointLowVibration(isEnabled);
                    builder2.write(getCharacteristic(SonySWR12Constants.UUID_CHARACTERISTIC_CONTROL_POINT), vibrationControl2.toByteArray());
                    builder2.queue(getQueue());
                    return;
                case 2:
                    onSetAlarms(new ArrayList<>(DBHelper.getAlarms(this.gbDevice)));
                    return;
                default:
                    return;
            }
        } catch (Exception exc) {
            LOG.error("failed to send config " + config, (Throwable) exc);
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
