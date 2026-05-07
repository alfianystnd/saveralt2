package id.icapps.savera.service.devices.lefun;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.content.Intent;
import android.content.SharedPreferences;
import android.text.format.DateFormat;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import de.greenrobot.dao.query.Query;
import de.greenrobot.dao.query.WhereCondition;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.SettingsActivity;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.deviceevents.GBDeviceEventFindPhone;
import id.icapps.savera.devices.lefun.LefunConstants;
import id.icapps.savera.devices.lefun.commands.FeaturesCommand;
import id.icapps.savera.devices.lefun.commands.FindPhoneCommand;
import id.icapps.savera.devices.lefun.commands.GetActivityDataCommand;
import id.icapps.savera.devices.lefun.commands.GetPpgDataCommand;
import id.icapps.savera.devices.lefun.commands.GetSleepDataCommand;
import id.icapps.savera.devices.lefun.commands.GetStepsDataCommand;
import id.icapps.savera.devices.lefun.commands.PpgResultCommand;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.LefunActivitySample;
import id.icapps.savera.entities.LefunActivitySampleDao;
import id.icapps.savera.entities.LefunBiometricSample;
import id.icapps.savera.entities.LefunSleepSample;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivityUser;
import id.icapps.savera.model.Alarm;
import id.icapps.savera.model.CallSpec;
import id.icapps.savera.model.DeviceService;
import id.icapps.savera.model.NotificationSpec;
import id.icapps.savera.service.btle.AbstractBTLEDeviceSupport;
import id.icapps.savera.service.btle.GattService;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.btle.actions.SetDeviceStateAction;
import id.icapps.savera.service.devices.lefun.requests.FindDeviceRequest;
import id.icapps.savera.service.devices.lefun.requests.GetActivityDataRequest;
import id.icapps.savera.service.devices.lefun.requests.GetBatteryLevelRequest;
import id.icapps.savera.service.devices.lefun.requests.GetEnabledFeaturesRequest;
import id.icapps.savera.service.devices.lefun.requests.GetFirmwareInfoRequest;
import id.icapps.savera.service.devices.lefun.requests.GetGeneralSettingsRequest;
import id.icapps.savera.service.devices.lefun.requests.GetHydrationReminderIntervalRequest;
import id.icapps.savera.service.devices.lefun.requests.GetPpgDataRequest;
import id.icapps.savera.service.devices.lefun.requests.GetSedentaryReminderIntervalRequest;
import id.icapps.savera.service.devices.lefun.requests.GetSleepDataRequest;
import id.icapps.savera.service.devices.lefun.requests.Request;
import id.icapps.savera.service.devices.lefun.requests.SendCallNotificationRequest;
import id.icapps.savera.service.devices.lefun.requests.SendNotificationRequest;
import id.icapps.savera.service.devices.lefun.requests.SetAlarmRequest;
import id.icapps.savera.service.devices.lefun.requests.SetEnabledFeaturesRequest;
import id.icapps.savera.service.devices.lefun.requests.SetGeneralSettingsRequest;
import id.icapps.savera.service.devices.lefun.requests.SetHydrationReminderIntervalRequest;
import id.icapps.savera.service.devices.lefun.requests.SetLanguageRequest;
import id.icapps.savera.service.devices.lefun.requests.SetProfileRequest;
import id.icapps.savera.service.devices.lefun.requests.SetSedentaryReminderIntervalRequest;
import id.icapps.savera.service.devices.lefun.requests.SetTimeRequest;
import id.icapps.savera.service.devices.lefun.requests.StartPpgRequest;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.Prefs;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Iterator;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.util.DesugarCollections;

/* loaded from: classes3.dex */
public class LefunDeviceSupport extends AbstractBTLEDeviceSupport {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) LefunDeviceSupport.class);
    private final List<Request> inProgressRequests;
    private int lastStepsCount;
    private int lastStepsTimestamp;
    private final Queue<Request> queuedRequests;

    public LefunDeviceSupport() {
        super(LOG);
        this.inProgressRequests = DesugarCollections.synchronizedList(new ArrayList());
        this.queuedRequests = new ConcurrentLinkedQueue();
        this.lastStepsCount = -1;
        addSupportedService(GattService.UUID_SERVICE_GENERIC_ACCESS);
        addSupportedService(GattService.UUID_SERVICE_GENERIC_ATTRIBUTE);
        addSupportedService(GattService.UUID_SERVICE_DEVICE_INFORMATION);
        addSupportedService(LefunConstants.UUID_SERVICE_LEFUN);
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport
    protected TransactionBuilder initializeDevice(TransactionBuilder builder) {
        builder.setCallback(this);
        builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.INITIALIZING, getContext()));
        builder.notify(getCharacteristic(LefunConstants.UUID_CHARACTERISTIC_LEFUN_NOTIFY), true);
        try {
            GetFirmwareInfoRequest firmwareReq = new GetFirmwareInfoRequest(this, builder);
            firmwareReq.perform();
            this.inProgressRequests.add(firmwareReq);
            SetTimeRequest timeReq = new SetTimeRequest(this, builder);
            timeReq.perform();
            this.inProgressRequests.add(timeReq);
            GetBatteryLevelRequest batReq = new GetBatteryLevelRequest(this, builder);
            batReq.perform();
            this.inProgressRequests.add(batReq);
            sendAmPmSettingIfNecessary(builder);
            sendUnitsSetting(builder);
            sendUserProfile(builder);
        } catch (IOException e) {
            C2505GB.toast(getContext(), "Failed to initialize Lefun device", 0, 3, e);
        }
        return builder;
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public boolean useAutoConnect() {
        return true;
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onNotification(NotificationSpec notificationSpec) {
        try {
            TransactionBuilder builder = performInitialized(SetTimeRequest.class.getSimpleName());
            SendNotificationRequest request = new SendNotificationRequest(this, builder);
            request.setNotification(notificationSpec);
            request.perform();
            performConnected(builder.getTransaction());
        } catch (IOException e) {
            C2505GB.toast(getContext(), "Failed to send notification", 0, 3, e);
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetTime() {
        try {
            TransactionBuilder builder = performInitialized(SetTimeRequest.class.getSimpleName());
            SetTimeRequest request = new SetTimeRequest(this, builder);
            request.perform();
            this.inProgressRequests.add(request);
            performConnected(builder.getTransaction());
        } catch (IOException e) {
            C2505GB.toast(getContext(), "Failed to set time", 0, 3, e);
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetAlarms(ArrayList<? extends Alarm> alarms) {
        int i = 0;
        Iterator<? extends Alarm> it = alarms.iterator();
        while (it.hasNext()) {
            Alarm alarm = it.next();
            try {
                TransactionBuilder builder = performInitialized(SetAlarmRequest.class.getSimpleName());
                SetAlarmRequest request = new SetAlarmRequest(this, builder);
                request.setIndex(i);
                request.setEnabled(alarm.getEnabled());
                request.setDayOfWeek(alarm.getRepetition());
                request.setHour(alarm.getHour());
                request.setMinute(alarm.getMinute());
                request.perform();
                this.inProgressRequests.add(request);
                performConnected(builder.getTransaction());
            } catch (IOException e) {
                C2505GB.toast(getContext(), "Failed to set alarm", 0, 3, e);
            }
            i++;
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetCallState(CallSpec callSpec) {
        switch (callSpec.command) {
            case 2:
                try {
                    TransactionBuilder builder = performInitialized(SetTimeRequest.class.getSimpleName());
                    SendCallNotificationRequest request = new SendCallNotificationRequest(this, builder);
                    request.setCallNotification(callSpec);
                    request.perform();
                    performConnected(builder.getTransaction());
                    return;
                } catch (IOException e) {
                    C2505GB.toast(getContext(), "Failed to send call notification", 0, 3, e);
                    return;
                }
            default:
                return;
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onFetchRecordedData(int dataTypes) {
        if ((dataTypes & 1) != 0) {
            for (int i = 0; i < 7; i++) {
                GetActivityDataRequest req = new GetActivityDataRequest(this);
                req.setDaysAgo(i);
                this.queuedRequests.add(req);
            }
            for (int i2 = 0; i2 < 3; i2++) {
                GetPpgDataRequest req2 = new GetPpgDataRequest(this);
                req2.setPpgType(i2);
                this.queuedRequests.add(req2);
            }
            for (int i3 = 0; i3 < 7; i3++) {
                GetSleepDataRequest req3 = new GetSleepDataRequest(this);
                req3.setDaysAgo(i3);
                this.queuedRequests.add(req3);
            }
            runNextQueuedRequest();
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onHeartRateTest() {
        try {
            TransactionBuilder builder = performInitialized(StartPpgRequest.class.getSimpleName());
            StartPpgRequest request = new StartPpgRequest(this, builder);
            request.setPpgType(0);
            request.perform();
            this.inProgressRequests.add(request);
            performConnected(builder.getTransaction());
        } catch (IOException e) {
            C2505GB.toast(getContext(), "Failed to start heart rate test", 0, 3, e);
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onFindDevice(boolean start) {
        if (start) {
            try {
                TransactionBuilder builder = performInitialized(FindDeviceRequest.class.getSimpleName());
                FindDeviceRequest request = new FindDeviceRequest(this, builder);
                request.perform();
                this.inProgressRequests.add(request);
                performConnected(builder.getTransaction());
            } catch (IOException e) {
                C2505GB.toast(getContext(), "Failed to initiate find device", 0, 3, e);
            }
        }
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSendConfiguration(String config) {
        char c;
        SharedPreferences prefs = GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress());
        switch (config.hashCode()) {
            case -2111645754:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_HYDRATION_PERIOD)) {
                    c = 6;
                    break;
                }
                c = 65535;
                break;
            case -2009392839:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_HYDRATION_SWITCH)) {
                    c = 5;
                    break;
                }
                c = 65535;
                break;
            case -1613589672:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_LANGUAGE)) {
                    c = '\b';
                    break;
                }
                c = 65535;
                break;
            case -945053982:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_LIFTWRIST_NOSHED)) {
                    c = 1;
                    break;
                }
                c = 65535;
                break;
            case -820369390:
                if (config.equals(SettingsActivity.PREF_MEASUREMENT_SYSTEM)) {
                    c = 7;
                    break;
                }
                c = 65535;
                break;
            case 904085540:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_ANTILOST_ENABLED)) {
                    c = 2;
                    break;
                }
                c = 65535;
                break;
            case 1332624644:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_TIMEFORMAT)) {
                    c = 0;
                    break;
                }
                c = 65535;
                break;
            case 1705232750:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_INACTIVITY_THRESHOLD)) {
                    c = 4;
                    break;
                }
                c = 65535;
                break;
            case 1892030304:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_INACTIVITY_ENABLE)) {
                    c = 3;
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
                sendAmPmSetting(null);
                return;
            case 1:
                boolean enabled = prefs.getBoolean(DeviceSettingsPreferenceConst.PREF_LIFTWRIST_NOSHED, true);
                FeaturesCommand features = getCurrentEnabledFeatures();
                features.setFeature(0, enabled);
                sendEnabledFeaturesSetting(features);
                return;
            case 2:
                boolean enabled2 = prefs.getBoolean(DeviceSettingsPreferenceConst.PREF_ANTILOST_ENABLED, true);
                FeaturesCommand features2 = getCurrentEnabledFeatures();
                features2.setFeature(5, enabled2);
                sendEnabledFeaturesSetting(features2);
                return;
            case 3:
                boolean enabled3 = prefs.getBoolean(DeviceSettingsPreferenceConst.PREF_INACTIVITY_ENABLE, false);
                FeaturesCommand features3 = getCurrentEnabledFeatures();
                features3.setFeature(1, enabled3);
                sendEnabledFeaturesSetting(features3);
                return;
            case 4:
                String periodStr = prefs.getString(DeviceSettingsPreferenceConst.PREF_INACTIVITY_THRESHOLD, "60");
                try {
                    int period = Integer.parseInt(periodStr);
                    sendSedentaryReminderIntervalSetting(period);
                    return;
                } catch (NumberFormatException e) {
                    C2505GB.toast(getContext(), "Invalid sedentary reminder interval value", 0, 3, e);
                    return;
                }
            case 5:
                boolean enabled4 = prefs.getBoolean(DeviceSettingsPreferenceConst.PREF_HYDRATION_SWITCH, false);
                FeaturesCommand features4 = getCurrentEnabledFeatures();
                features4.setFeature(2, enabled4);
                sendEnabledFeaturesSetting(features4);
                return;
            case 6:
                String periodStr2 = prefs.getString(DeviceSettingsPreferenceConst.PREF_HYDRATION_PERIOD, "60");
                try {
                    int period2 = Integer.parseInt(periodStr2);
                    sendHydrationReminderIntervalSetting(period2);
                    return;
                } catch (NumberFormatException e2) {
                    C2505GB.toast(getContext(), "Invalid sedentary reminder interval value", 0, 3, e2);
                    return;
                }
            case 7:
                sendUnitsSetting(null);
                return;
            case '\b':
                String value = prefs.getString(DeviceSettingsPreferenceConst.PREF_LANGUAGE, "0");
                int intValue = Integer.parseInt(value);
                sendLanguageSetting((byte) intValue);
                return;
            default:
                return;
        }
    }

    private void sendUnitsSetting(TransactionBuilder builder) {
        byte lefunUnits;
        Prefs prefs = GBApplication.getPrefs();
        String units = prefs.getString(SettingsActivity.PREF_MEASUREMENT_SYSTEM, getContext().getString(C1661R.string.p_unit_metric));
        if (getContext().getString(C1661R.string.p_unit_metric).equals(units)) {
            lefunUnits = 0;
        } else {
            lefunUnits = 1;
        }
        sendGeneralSettings(builder, (byte) -1, lefunUnits);
    }

    private void sendAmPmSetting(TransactionBuilder builder) {
        SharedPreferences prefs = GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress());
        String ampmSetting = prefs.getString(DeviceSettingsPreferenceConst.PREF_TIMEFORMAT, getContext().getString(C1661R.string.p_timeformat_auto));
        byte ampmDeviceSetting = -1;
        if (getContext().getString(C1661R.string.p_timeformat_auto).equals(ampmSetting)) {
            if (DateFormat.is24HourFormat(getContext())) {
                ampmDeviceSetting = 0;
            } else {
                ampmDeviceSetting = 1;
            }
        } else if (getContext().getString(C1661R.string.p_timeformat_24h).equals(ampmSetting)) {
            ampmDeviceSetting = 0;
        } else if (getContext().getString(C1661R.string.p_timeformat_am_pm).equals(ampmSetting)) {
            ampmDeviceSetting = 1;
        }
        sendGeneralSettings(builder, ampmDeviceSetting, (byte) -1);
    }

    private void sendAmPmSettingIfNecessary(TransactionBuilder builder) {
        SharedPreferences prefs = GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress());
        String ampmSetting = prefs.getString(DeviceSettingsPreferenceConst.PREF_TIMEFORMAT, getContext().getString(C1661R.string.p_timeformat_auto));
        if (getContext().getString(C1661R.string.p_timeformat_auto).equals(ampmSetting)) {
            sendAmPmSetting(builder);
        }
    }

    private FeaturesCommand getCurrentEnabledFeatures() {
        SharedPreferences prefs = GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress());
        boolean raiseToWakeEnabled = prefs.getBoolean(DeviceSettingsPreferenceConst.PREF_LIFTWRIST_NOSHED, true);
        boolean antilostEnabled = prefs.getBoolean(DeviceSettingsPreferenceConst.PREF_ANTILOST_ENABLED, true);
        boolean sedentaryEnabled = prefs.getBoolean(DeviceSettingsPreferenceConst.PREF_INACTIVITY_ENABLE, false);
        boolean hydrationEnabled = prefs.getBoolean(DeviceSettingsPreferenceConst.PREF_HYDRATION_SWITCH, false);
        FeaturesCommand cmd = new FeaturesCommand();
        cmd.setFeature(0, raiseToWakeEnabled);
        cmd.setFeature(5, antilostEnabled);
        cmd.setFeature(1, sedentaryEnabled);
        cmd.setFeature(2, hydrationEnabled);
        return cmd;
    }

    private void sendGeneralSettings(TransactionBuilder builder, byte amPm, byte units) {
        boolean givenBuilder = builder != null;
        if (!givenBuilder) {
            try {
                builder = performInitialized(SetGeneralSettingsRequest.class.getSimpleName());
            } catch (IOException e) {
                C2505GB.toast(getContext(), "Failed to set settings", 0, 3, e);
                return;
            }
        }
        SetGeneralSettingsRequest request = new SetGeneralSettingsRequest(this, builder);
        request.setAmPm(amPm);
        request.setUnits(units);
        request.perform();
        this.inProgressRequests.add(request);
        if (!givenBuilder) {
            performConnected(builder.getTransaction());
        }
    }

    private void sendUserProfile(TransactionBuilder builder) {
        boolean givenBuilder = builder != null;
        if (!givenBuilder) {
            try {
                builder = performInitialized(SetProfileRequest.class.getSimpleName());
            } catch (IOException e) {
                C2505GB.toast(getContext(), "Failed to send profile", 0, 3, e);
                return;
            }
        }
        SetProfileRequest request = new SetProfileRequest(this, builder);
        ActivityUser user = new ActivityUser();
        request.setUser(user);
        request.perform();
        this.inProgressRequests.add(request);
        if (!givenBuilder) {
            performConnected(builder.getTransaction());
        }
    }

    private void sendEnabledFeaturesSetting(FeaturesCommand cmd) {
        try {
            TransactionBuilder builder = performInitialized(SetEnabledFeaturesRequest.class.getSimpleName());
            SetEnabledFeaturesRequest request = new SetEnabledFeaturesRequest(this, builder);
            request.setCmd(cmd);
            request.perform();
            this.inProgressRequests.add(request);
            performConnected(builder.getTransaction());
        } catch (IOException e) {
            C2505GB.toast(getContext(), "Failed to set enabled features", 0, 3, e);
        }
    }

    private void sendSedentaryReminderIntervalSetting(int period) {
        try {
            TransactionBuilder builder = performInitialized(SetSedentaryReminderIntervalRequest.class.getSimpleName());
            SetSedentaryReminderIntervalRequest request = new SetSedentaryReminderIntervalRequest(this, builder);
            request.setInterval(period);
            request.perform();
            this.inProgressRequests.add(request);
            performConnected(builder.getTransaction());
        } catch (IOException e) {
            C2505GB.toast(getContext(), "Failed to set sedentary reminder interval", 0, 3, e);
        }
    }

    private void sendHydrationReminderIntervalSetting(int period) {
        try {
            TransactionBuilder builder = performInitialized(SetHydrationReminderIntervalRequest.class.getSimpleName());
            SetHydrationReminderIntervalRequest request = new SetHydrationReminderIntervalRequest(this, builder);
            request.setInterval(period);
            request.perform();
            this.inProgressRequests.add(request);
            performConnected(builder.getTransaction());
        } catch (IOException e) {
            C2505GB.toast(getContext(), "Failed to set hydration reminder interval", 0, 3, e);
        }
    }

    private void sendLanguageSetting(byte language) {
        try {
            TransactionBuilder builder = performInitialized(SetLanguageRequest.class.getSimpleName());
            SetLanguageRequest request = new SetLanguageRequest(this, builder);
            request.setLanguage(language);
            request.perform();
            this.inProgressRequests.add(request);
            performConnected(builder.getTransaction());
        } catch (IOException e) {
            C2505GB.toast(getContext(), "Failed to set language", 0, 3, e);
        }
    }

    public void receiveGeneralSettings(int amPm, int units) {
        SharedPreferences prefs = GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress());
        boolean ampmEnabled = amPm == 1;
        String currAmpmSetting = prefs.getString(DeviceSettingsPreferenceConst.PREF_TIMEFORMAT, getContext().getString(C1661R.string.p_timeformat_auto));
        SharedPreferences.Editor editor = prefs.edit();
        if (!getContext().getString(C1661R.string.p_timeformat_auto).equals(currAmpmSetting)) {
            String ampmValue = getContext().getString(ampmEnabled ? C1661R.string.p_timeformat_am_pm : C1661R.string.p_timeformat_24h);
            editor.putString(DeviceSettingsPreferenceConst.PREF_TIMEFORMAT, ampmValue);
        }
        editor.apply();
    }

    public void receiveEnabledFeaturesSetting(FeaturesCommand cmd) {
        SharedPreferences prefs = GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress());
        prefs.edit().putBoolean(DeviceSettingsPreferenceConst.PREF_LIFTWRIST_NOSHED, cmd.getFeature(0)).putBoolean(DeviceSettingsPreferenceConst.PREF_INACTIVITY_ENABLE, cmd.getFeature(1)).putBoolean(DeviceSettingsPreferenceConst.PREF_HYDRATION_SWITCH, cmd.getFeature(2)).putBoolean(DeviceSettingsPreferenceConst.PREF_ANTILOST_ENABLED, cmd.getFeature(5)).apply();
    }

    public void receiveSedentaryReminderIntervalSetting(int period) {
        SharedPreferences prefs = GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress());
        prefs.edit().putString(DeviceSettingsPreferenceConst.PREF_INACTIVITY_THRESHOLD, String.valueOf(period)).apply();
    }

    public void receiveHydrationReminderIntervalSetting(int period) {
        SharedPreferences prefs = GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress());
        prefs.edit().putString(DeviceSettingsPreferenceConst.PREF_HYDRATION_PERIOD, String.valueOf(period)).apply();
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onReadConfiguration(String config) {
        try {
            TransactionBuilder builder = performInitialized("Read settings");
            GetGeneralSettingsRequest getGeneralSettingsRequest = new GetGeneralSettingsRequest(this, builder);
            getGeneralSettingsRequest.perform();
            this.inProgressRequests.add(getGeneralSettingsRequest);
            GetEnabledFeaturesRequest getEnabledFeaturesRequest = new GetEnabledFeaturesRequest(this, builder);
            getEnabledFeaturesRequest.perform();
            this.inProgressRequests.add(getEnabledFeaturesRequest);
            GetSedentaryReminderIntervalRequest getSedentaryReminderIntervalRequest = new GetSedentaryReminderIntervalRequest(this, builder);
            getSedentaryReminderIntervalRequest.perform();
            this.inProgressRequests.add(getSedentaryReminderIntervalRequest);
            GetHydrationReminderIntervalRequest getHydrationReminderIntervalRequest = new GetHydrationReminderIntervalRequest(this, builder);
            getHydrationReminderIntervalRequest.perform();
            this.inProgressRequests.add(getHydrationReminderIntervalRequest);
            performConnected(builder.getTransaction());
        } catch (IOException e) {
            C2505GB.toast(getContext(), "Failed to retrieve settings", 0, 3, e);
        }
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
        if (characteristic.getUuid().equals(LefunConstants.UUID_CHARACTERISTIC_LEFUN_NOTIFY)) {
            byte[] data = characteristic.getValue();
            if (data.length >= 4 && data[0] == 90) {
                byte commandId = data[2];
                synchronized (this.inProgressRequests) {
                    for (Request req : this.inProgressRequests) {
                        if (req.expectsResponse() && req.getCommandId() == commandId) {
                            try {
                                req.handleResponse(data);
                                if (req.shouldRemoveAfterHandling()) {
                                    this.inProgressRequests.remove(req);
                                }
                                return true;
                            } catch (IllegalArgumentException e) {
                                LOG.error("Failed to handle response", (Throwable) e);
                            }
                        }
                    }
                    if (handleAsynchronousResponse(commandId, data)) {
                        return true;
                    }
                    logMessageContent(data);
                    LOG.error(String.format("No handler for response 0x%02x", Byte.valueOf(commandId)));
                    return false;
                }
            }
            logMessageContent(data);
            LOG.error("Invalid response received");
            return false;
        }
        return super.onCharacteristicChanged(gatt, characteristic);
    }

    private boolean handleAsynchronousResponse(byte commandId, byte[] data) {
        switch (commandId) {
            case 10:
                return handleAntiLoss(data);
            case 16:
                return handleAsynchronousPpgResult(data);
            case 18:
                return handleAsynchronousActivity(data);
            default:
                return false;
        }
    }

    private boolean handleAsynchronousActivity(byte[] data) {
        try {
            GetStepsDataCommand cmd = new GetStepsDataCommand();
            cmd.deserialize(data);
            broadcastSample(cmd);
            return true;
        } catch (IllegalArgumentException e) {
            LOG.error("Failed to handle live activity update", (Throwable) e);
            return false;
        }
    }

    private void broadcastSample(GetStepsDataCommand command) {
        Calendar now = Calendar.getInstance();
        int timestamp = (int) (now.getTimeInMillis() / 1000);
        if (this.lastStepsTimestamp == timestamp) {
            return;
        }
        this.lastStepsTimestamp = timestamp;
        LefunActivitySample sample = new LefunActivitySample();
        sample.setTimestamp(timestamp);
        if (this.lastStepsCount == -1 || command.getSteps() < this.lastStepsCount) {
            this.lastStepsCount = command.getSteps();
        }
        int diff = command.getSteps() - this.lastStepsCount;
        sample.setSteps(diff);
        this.lastStepsCount = command.getSteps();
        Intent intent = new Intent(DeviceService.ACTION_REALTIME_SAMPLES).putExtra(GBDevice.EXTRA_DEVICE, getDevice()).putExtra(DeviceService.EXTRA_REALTIME_SAMPLE, sample).putExtra("timestamp", sample.getTimestamp());
        LocalBroadcastManager.getInstance(getContext()).sendBroadcast(intent);
    }

    private boolean handleAsynchronousPpgResult(byte[] data) {
        try {
            PpgResultCommand cmd = new PpgResultCommand();
            cmd.deserialize(data);
            handlePpgData(cmd);
            return true;
        } catch (IllegalArgumentException e) {
            LOG.error("Failed to PPG result", (Throwable) e);
            return false;
        }
    }

    private boolean handleAntiLoss(byte[] data) {
        try {
            FindPhoneCommand cmd = new FindPhoneCommand();
            cmd.deserialize(data);
            GBDeviceEventFindPhone event = new GBDeviceEventFindPhone();
            event.event = GBDeviceEventFindPhone.Event.START;
            evaluateGBDeviceEvent(event);
            return true;
        } catch (IllegalArgumentException e) {
            LOG.error("Failed to handle anti-loss", (Throwable) e);
            return false;
        }
    }

    public void completeInitialization() {
        this.gbDevice.setState(GBDevice.State.INITIALIZED);
        this.gbDevice.sendDeviceUpdateIntent(getContext());
        onReadConfiguration("");
    }

    private int dateToTimestamp(byte year, byte month, byte day, byte hour, byte minute, byte second) {
        Calendar calendar = Calendar.getInstance();
        calendar.set((year & 255) + ActivityUser.defaultUserCaloriesBurntGoal, (month & 255) - 1, day, hour, minute, second);
        return (int) (calendar.getTimeInMillis() / 1000);
    }

    private LefunActivitySample getActivitySample(DaoSession session, int timestamp) {
        LefunActivitySampleDao dao = session.getLefunActivitySampleDao();
        Long userId = DBHelper.getUser(session).getId();
        Long deviceId = DBHelper.getDevice(getDevice(), session).getId();
        Query<LefunActivitySample> q = dao.queryBuilder().where(LefunActivitySampleDao.Properties.Timestamp.m411eq(Integer.valueOf(timestamp)), new WhereCondition[0]).where(LefunActivitySampleDao.Properties.DeviceId.m411eq(deviceId), new WhereCondition[0]).where(LefunActivitySampleDao.Properties.UserId.m411eq(userId), new WhereCondition[0]).build();
        return q.unique();
    }

    public void handleActivityData(GetActivityDataCommand command) {
        try {
            DBHandler handler = GBApplication.acquireDB();
            try {
                DaoSession session = handler.getDaoSession();
                int timestamp = dateToTimestamp(command.getYear(), command.getMonth(), command.getDay(), command.getHour(), command.getMinute(), (byte) 0);
                LefunActivitySample sample = getActivitySample(session, timestamp);
                if (sample == null) {
                    sample = new LefunActivitySample(timestamp, DBHelper.getDevice(getDevice(), session).getId().longValue());
                    sample.setUserId(DBHelper.getUser(session).getId().longValue());
                    sample.setRawKind(1);
                }
                sample.setSteps(command.getSteps());
                sample.setDistance(command.getDistance());
                sample.setCalories(command.getCalories());
                sample.setRawIntensity(3);
                session.getLefunActivitySampleDao().insertOrReplace(sample);
                if (handler != null) {
                    handler.close();
                }
            } finally {
            }
        } catch (Exception e) {
            LOG.error("Error handling activity data", (Throwable) e);
        }
    }

    private void handlePpgData(int timestamp, int ppgType, byte[] ppgData) {
        int ppgData0 = ppgData[0] & 255;
        int ppgData1 = ppgData.length > 1 ? ppgData[1] & 255 : 0;
        try {
            DBHandler handler = GBApplication.acquireDB();
            try {
                DaoSession session = handler.getDaoSession();
                if (ppgType == 0) {
                    LefunActivitySample sample = getActivitySample(session, timestamp);
                    if (sample == null) {
                        sample = new LefunActivitySample(timestamp, DBHelper.getDevice(getDevice(), session).getId().longValue());
                        sample.setUserId(DBHelper.getUser(session).getId().longValue());
                        sample.setRawKind(2);
                    }
                    sample.setHeartRate(ppgData0);
                    session.getLefunActivitySampleDao().insertOrReplace(sample);
                    Intent intent = new Intent(DeviceService.ACTION_REALTIME_SAMPLES).putExtra(GBDevice.EXTRA_DEVICE, getDevice()).putExtra(DeviceService.EXTRA_REALTIME_SAMPLE, sample);
                    LocalBroadcastManager.getInstance(getContext()).sendBroadcast(intent);
                }
                LefunBiometricSample bioSample = new LefunBiometricSample(timestamp, DBHelper.getDevice(getDevice(), session).getId().longValue());
                bioSample.setUserId(DBHelper.getUser(session).getId().longValue());
                bioSample.setType(ppgType);
                bioSample.setValue1(ppgData0);
                bioSample.setValue2(Integer.valueOf(ppgData1));
                session.getLefunBiometricSampleDao().insertOrReplace(bioSample);
                if (handler != null) {
                    handler.close();
                }
            } finally {
            }
        } catch (Exception e) {
            LOG.error("Error handling PPG data", (Throwable) e);
        }
    }

    public void handlePpgData(GetPpgDataCommand command) {
        int timestamp = dateToTimestamp(command.getYear(), command.getMonth(), command.getDay(), command.getHour(), command.getMinute(), command.getSecond());
        int ppgType = command.getPpgType();
        byte[] ppgData = command.getPpgData();
        handlePpgData(timestamp, ppgType, ppgData);
    }

    public void handlePpgData(PpgResultCommand command) {
        int timestamp = (int) (Calendar.getInstance().getTimeInMillis() / 1000);
        int ppgType = command.getPpgType();
        byte[] ppgData = command.getPpgData();
        handlePpgData(timestamp, ppgType, ppgData);
    }

    public void handleSleepData(GetSleepDataCommand command) {
        int rawKind;
        int intensity;
        try {
            DBHandler handler = GBApplication.acquireDB();
            try {
                DaoSession session = handler.getDaoSession();
                int timestamp = dateToTimestamp(command.getYear(), command.getMonth(), command.getDay(), command.getHour(), command.getMinute(), (byte) 0);
                LefunActivitySample sample = getActivitySample(session, timestamp);
                if (sample == null) {
                    sample = new LefunActivitySample(timestamp, DBHelper.getDevice(getDevice(), session).getId().longValue());
                    sample.setUserId(DBHelper.getUser(session).getId().longValue());
                }
                switch (command.getSleepType()) {
                    case 1:
                        rawKind = 1;
                        intensity = 3;
                        break;
                    case 2:
                        rawKind = 3;
                        intensity = 2;
                        break;
                    case 3:
                        rawKind = 4;
                        intensity = 1;
                        break;
                    default:
                        rawKind = 0;
                        intensity = 3;
                        break;
                }
                sample.setRawKind(rawKind);
                sample.setRawIntensity(intensity);
                session.getLefunActivitySampleDao().insertOrReplace(sample);
                LefunSleepSample sleepSample = new LefunSleepSample(timestamp, DBHelper.getDevice(getDevice(), session).getId().longValue());
                sleepSample.setUserId(DBHelper.getUser(session).getId().longValue());
                sleepSample.setType(command.getSleepType());
                session.getLefunSleepSampleDao().insertOrReplace(sleepSample);
                if (handler != null) {
                    handler.close();
                }
            } finally {
            }
        } catch (Exception e) {
            LOG.error("Error handling sleep data", (Throwable) e);
        }
    }

    public void runNextQueuedRequest() {
        Request request = this.queuedRequests.poll();
        if (request != null) {
            try {
                request.perform();
                if (!request.isSelfQueue()) {
                    performConnected(request.getTransactionBuilder().getTransaction());
                }
            } catch (IOException e) {
                C2505GB.toast(getContext(), "Failed to run next queued request", 0, 3, e);
            }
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
