package id.icapps.savera.service.devices.miband;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.content.Intent;
import android.net.Uri;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.deviceevents.GBDeviceEventBatteryInfo;
import id.icapps.savera.deviceevents.GBDeviceEventVersionInfo;
import id.icapps.savera.devices.SampleProvider;
import id.icapps.savera.devices.miband.MiBandConst;
import id.icapps.savera.devices.miband.MiBandCoordinator;
import id.icapps.savera.devices.miband.MiBandDateConverter;
import id.icapps.savera.devices.miband.MiBandFWHelper;
import id.icapps.savera.devices.miband.MiBandSampleProvider;
import id.icapps.savera.devices.miband.MiBandService;
import id.icapps.savera.devices.miband.VibrationProfile;
import id.icapps.savera.devices.pebble.PebbleColor;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.Device;
import id.icapps.savera.entities.MiBandActivitySample;
import id.icapps.savera.entities.User;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivityUser;
import id.icapps.savera.model.Alarm;
import id.icapps.savera.model.CallSpec;
import id.icapps.savera.model.DeviceService;
import id.icapps.savera.model.NotificationSpec;
import id.icapps.savera.model.NotificationType;
import id.icapps.savera.service.btle.AbstractBTLEDeviceSupport;
import id.icapps.savera.service.btle.BLETypeConversions;
import id.icapps.savera.service.btle.BtLEAction;
import id.icapps.savera.service.btle.GattCharacteristic;
import id.icapps.savera.service.btle.GattService;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.btle.actions.AbortTransactionAction;
import id.icapps.savera.service.btle.actions.ConditionalWriteAction;
import id.icapps.savera.service.btle.actions.SetDeviceStateAction;
import id.icapps.savera.service.btle.actions.WriteAction;
import id.icapps.savera.service.btle.profiles.alertnotification.AlertCategory;
import id.icapps.savera.service.devices.common.SimpleNotification;
import id.icapps.savera.service.devices.miband.operations.FetchActivityOperation;
import id.icapps.savera.service.devices.miband.operations.UpdateFirmwareOperation;
import id.icapps.savera.util.AlarmUtils;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.DateTimeUtils;
import id.icapps.savera.util.NotificationUtils;
import id.icapps.savera.util.Prefs;
import id.icapps.savera.util.calendar.CalendarEvent;
import id.icapps.savera.util.calendar.CalendarManager;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes9.dex */
public class MiBandSupport extends AbstractBTLEDeviceSupport {
    public static final boolean MI_1A_HR_FW_UPDATE_TEST_MODE_ENABLED = false;
    private boolean alarmClockRinging;
    private boolean alarmClockRining;
    private final GBDeviceEventBatteryInfo batteryCmd;
    private volatile boolean isLocatingDevice;
    private volatile boolean isReadingSensorData;
    private DeviceInfo mDeviceInfo;
    private RealtimeSamplesSupport realtimeSamplesSupport;
    private volatile boolean telephoneRinging;
    private final GBDeviceEventVersionInfo versionCmd;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) MiBandSupport.class);
    static final byte[] reboot = {12};
    static final byte[] factoryReset = {9};
    static final byte[] startHeartMeasurementManual = {21, 2, 1};
    static final byte[] stopHeartMeasurementManual = {21, 2, 0};
    static final byte[] startHeartMeasurementContinuous = {21, 1, 1};
    static final byte[] stopHeartMeasurementContinuous = {21, 1, 0};
    static final byte[] startHeartMeasurementSleep = {21, 0, 1};
    static final byte[] stopHeartMeasurementSleep = {21, 0, 0};
    static final byte[] startRealTimeStepsNotifications = {3, 1};
    static final byte[] stopRealTimeStepsNotifications = {3, 0};
    private static final byte[] startSensorRead = {18, 1};
    private static final byte[] stopSensorRead = {18, 0};

    public MiBandSupport() {
        super(LOG);
        this.versionCmd = new GBDeviceEventVersionInfo();
        this.batteryCmd = new GBDeviceEventBatteryInfo();
        addSupportedService(GattService.UUID_SERVICE_GENERIC_ACCESS);
        addSupportedService(GattService.UUID_SERVICE_GENERIC_ATTRIBUTE);
        addSupportedService(MiBandService.UUID_SERVICE_MIBAND_SERVICE);
        addSupportedService(MiBandService.UUID_SERVICE_HEART_RATE);
        addSupportedService(GattService.UUID_SERVICE_IMMEDIATE_ALERT);
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport
    protected TransactionBuilder initializeDevice(TransactionBuilder builder) {
        builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.INITIALIZING, getContext()));
        enableNotifications(builder, true).setLowLatency(builder).readDate(builder).pair(builder).requestDeviceInfo(builder).sendUserInfo(builder).checkAuthenticationNeeded(builder, getDevice()).setWearLocation(builder).setHeartrateSleepSupport(builder).setFitnessGoal(builder).enableFurtherNotifications(builder, true).setCurrentTime(builder).requestBatteryInfo(builder).setHighLatency(builder).setInitialized(builder);
        return builder;
    }

    private MiBandSupport readDate(TransactionBuilder builder) {
        builder.read(getCharacteristic(MiBandService.UUID_CHARACTERISTIC_DATE_TIME));
        return this;
    }

    public MiBandSupport setLowLatency(TransactionBuilder builder) {
        builder.write(getCharacteristic(MiBandService.UUID_CHARACTERISTIC_LE_PARAMS), getLowLatency());
        return this;
    }

    public MiBandSupport setHighLatency(TransactionBuilder builder) {
        builder.write(getCharacteristic(MiBandService.UUID_CHARACTERISTIC_LE_PARAMS), getHighLatency());
        return this;
    }

    private MiBandSupport checkAuthenticationNeeded(TransactionBuilder builder, GBDevice device) {
        builder.add(new CheckAuthenticationNeededAction(device));
        return this;
    }

    private void setInitialized(TransactionBuilder builder) {
        builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.INITIALIZED, getContext()));
    }

    private MiBandSupport enableNotifications(TransactionBuilder builder, boolean enable) {
        builder.notify(getCharacteristic(MiBandService.UUID_CHARACTERISTIC_NOTIFICATION), enable);
        return this;
    }

    private MiBandSupport enableFurtherNotifications(TransactionBuilder builder, boolean enable) {
        builder.notify(getCharacteristic(MiBandService.UUID_CHARACTERISTIC_REALTIME_STEPS), enable).notify(getCharacteristic(MiBandService.UUID_CHARACTERISTIC_ACTIVITY_DATA), enable).notify(getCharacteristic(MiBandService.UUID_CHARACTERISTIC_BATTERY), enable).notify(getCharacteristic(MiBandService.UUID_CHARACTERISTIC_SENSOR_DATA), enable);
        BluetoothGattCharacteristic heartrateCharacteristic = getCharacteristic(MiBandService.UUID_CHARACTERISTIC_HEART_RATE_MEASUREMENT);
        if (heartrateCharacteristic != null) {
            builder.notify(heartrateCharacteristic, enable);
        }
        return this;
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public boolean useAutoConnect() {
        return true;
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.service.DeviceSupport
    public boolean connectFirstTime() {
        for (int i = 0; i < 5; i++) {
            if (connect()) {
                return true;
            }
        }
        return false;
    }

    public DeviceInfo getDeviceInfo() {
        return this.mDeviceInfo;
    }

    private MiBandSupport sendDefaultNotification(TransactionBuilder builder, SimpleNotification simpleNotification, short repeat, BtLEAction extraAction) {
        LOG.info("Sending notification to MiBand: (" + ((int) repeat) + " times)");
        NotificationStrategy strategy = getNotificationStrategy();
        for (short i = 0; i < repeat; i = (short) (i + 1)) {
            strategy.sendDefaultNotification(builder, simpleNotification, extraAction);
        }
        return this;
    }

    private MiBandSupport sendCustomNotification(VibrationProfile vibrationProfile, SimpleNotification simpleNotification, int flashTimes, int flashColour, int originalColour, long flashDuration, BtLEAction extraAction, TransactionBuilder builder) {
        getNotificationStrategy().sendCustomNotification(vibrationProfile, simpleNotification, flashTimes, flashColour, originalColour, flashDuration, extraAction, builder);
        LOG.info("Sending notification to MiBand");
        return this;
    }

    private NotificationStrategy getNotificationStrategy() {
        if (this.mDeviceInfo == null) {
            return new NoNotificationStrategy();
        }
        if (this.mDeviceInfo.getFirmwareVersion() < 16779790) {
            return new V1NotificationStrategy(this);
        }
        return new V2NotificationStrategy(this);
    }

    private MiBandSupport sendUserInfo(TransactionBuilder builder) {
        LOG.debug("Writing User Info!");
        builder.add(new BtLEAction(getCharacteristic(MiBandService.UUID_CHARACTERISTIC_USER_INFO)) { // from class: id.icapps.savera.service.devices.miband.MiBandSupport.1
            @Override // id.icapps.savera.service.btle.BtLEAction
            public boolean expectsResult() {
                return true;
            }

            @Override // id.icapps.savera.service.btle.BtLEAction
            public boolean run(BluetoothGatt gatt) {
                return new WriteAction(getCharacteristic(), MiBandCoordinator.getAnyUserInfo(MiBandSupport.this.getDevice().getAddress()).getData(MiBandSupport.this.mDeviceInfo)).run(gatt);
            }
        });
        return this;
    }

    private MiBandSupport requestBatteryInfo(TransactionBuilder builder) {
        LOG.debug("Requesting Battery Info!");
        BluetoothGattCharacteristic characteristic = getCharacteristic(MiBandService.UUID_CHARACTERISTIC_BATTERY);
        builder.read(characteristic);
        return this;
    }

    private MiBandSupport requestDeviceInfo(TransactionBuilder builder) {
        LOG.debug("Requesting Device Info!");
        BluetoothGattCharacteristic deviceInfo = getCharacteristic(MiBandService.UUID_CHARACTERISTIC_DEVICE_INFO);
        builder.read(deviceInfo);
        BluetoothGattCharacteristic deviceName = getCharacteristic(GattCharacteristic.UUID_CHARACTERISTIC_DEVICE_NAME);
        builder.read(deviceName);
        return this;
    }

    private MiBandSupport pair(TransactionBuilder transaction) {
        Prefs prefs = GBApplication.getDevicePrefs(this.gbDevice);
        if (prefs.getBoolean("keep_activity_data_on_device", false)) {
            LOG.info("Attempting to pair MI device...");
            BluetoothGattCharacteristic characteristic = getCharacteristic(MiBandService.UUID_CHARACTERISTIC_PAIR);
            if (characteristic != null) {
                transaction.write(characteristic, new byte[]{2});
            } else {
                LOG.info("Unable to pair MI device -- characteristic not available");
            }
        }
        return this;
    }

    private MiBandSupport setFitnessGoal(TransactionBuilder transaction) {
        LOG.info("Attempting to set Fitness Goal...");
        BluetoothGattCharacteristic characteristic = getCharacteristic(MiBandService.UUID_CHARACTERISTIC_CONTROL_POINT);
        if (characteristic != null) {
            int fitnessGoal = GBApplication.getPrefs().getInt("fitness_goal", ActivityUser.defaultUserStepsGoal);
            transaction.write(characteristic, new byte[]{5, 0, (byte) (fitnessGoal & 255), (byte) ((fitnessGoal >>> 8) & 255)});
        } else {
            LOG.info("Unable to set Fitness Goal");
        }
        return this;
    }

    private MiBandSupport setWearLocation(TransactionBuilder transaction) {
        LOG.info("Attempting to set wear location...");
        BluetoothGattCharacteristic characteristic = getCharacteristic(MiBandService.UUID_CHARACTERISTIC_CONTROL_POINT);
        if (characteristic != null) {
            transaction.add(new ConditionalWriteAction(characteristic) { // from class: id.icapps.savera.service.devices.miband.MiBandSupport.2
                @Override // id.icapps.savera.service.btle.actions.ConditionalWriteAction
                protected byte[] checkCondition() {
                    if (MiBandSupport.this.getDeviceInfo() != null && MiBandSupport.this.getDeviceInfo().isAmazFit()) {
                        return null;
                    }
                    int location = MiBandCoordinator.getWearLocation(MiBandSupport.this.getDevice().getAddress());
                    return new byte[]{15, (byte) location};
                }
            });
        } else {
            LOG.info("Unable to set Wear Location");
        }
        return this;
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onEnableHeartRateSleepSupport(boolean enable) {
        try {
            TransactionBuilder builder = performInitialized("enable heart rate sleep support: " + enable);
            setHeartrateSleepSupport(builder);
            builder.queue(getQueue());
        } catch (IOException e) {
            C2505GB.toast(getContext(), "Error toggling heart rate sleep support: " + e.getLocalizedMessage(), 1, 3);
        }
    }

    private MiBandSupport setHeartrateSleepSupport(TransactionBuilder builder) {
        BluetoothGattCharacteristic characteristic = getCharacteristic(MiBandService.UUID_CHARACTERISTIC_HEART_RATE_CONTROL_POINT);
        if (characteristic != null) {
            builder.add(new ConditionalWriteAction(characteristic) { // from class: id.icapps.savera.service.devices.miband.MiBandSupport.3
                @Override // id.icapps.savera.service.btle.actions.ConditionalWriteAction
                protected byte[] checkCondition() {
                    if (!MiBandSupport.this.supportsHeartRate()) {
                        return null;
                    }
                    if (MiBandCoordinator.getHeartrateSleepSupport(MiBandSupport.this.getDevice().getAddress())) {
                        MiBandSupport.LOG.info("Enabling heartrate sleep support...");
                        return MiBandSupport.startHeartMeasurementSleep;
                    }
                    MiBandSupport.LOG.info("Disabling heartrate sleep support...");
                    return MiBandSupport.stopHeartMeasurementSleep;
                }
            });
        }
        return this;
    }

    private void performDefaultNotification(String task, SimpleNotification simpleNotification, short repeat, BtLEAction extraAction) {
        try {
            TransactionBuilder builder = performInitialized(task);
            sendDefaultNotification(builder, simpleNotification, repeat, extraAction);
            builder.queue(getQueue());
        } catch (IOException ex) {
            LOG.error("Unable to send notification to MI device", (Throwable) ex);
        }
    }

    private void performPreferredNotification(String task, SimpleNotification simpleNotification, String notificationOrigin, BtLEAction extraAction) {
        try {
            TransactionBuilder builder = performInitialized(task);
            Prefs prefs = getDevicePrefs();
            getPreferredVibrateDuration(notificationOrigin, prefs);
            getPreferredVibratePause(notificationOrigin, prefs);
            short vibrateTimes = getPreferredVibrateCount(notificationOrigin, prefs);
            VibrationProfile profile = getPreferredVibrateProfile(notificationOrigin, prefs, vibrateTimes);
            int flashTimes = getPreferredFlashCount(notificationOrigin, prefs);
            int flashColour = getPreferredFlashColour(notificationOrigin, prefs);
            int originalColour = getPreferredOriginalColour(notificationOrigin, prefs);
            int flashDuration = getPreferredFlashDuration(notificationOrigin, prefs);
            sendCustomNotification(profile, simpleNotification, flashTimes, flashColour, originalColour, flashDuration, extraAction, builder);
            builder.queue(getQueue());
        } catch (IOException ex) {
            LOG.error("Unable to send notification to MI device", (Throwable) ex);
        }
    }

    private int getPreferredFlashDuration(String notificationOrigin, Prefs prefs) {
        return MiBandConst.getNotificationPrefIntValue(MiBandConst.FLASH_DURATION, notificationOrigin, prefs, 500);
    }

    private int getPreferredOriginalColour(String notificationOrigin, Prefs prefs) {
        return MiBandConst.getNotificationPrefIntValue(MiBandConst.FLASH_ORIGINAL_COLOUR, notificationOrigin, prefs, 1);
    }

    private int getPreferredFlashColour(String notificationOrigin, Prefs prefs) {
        return MiBandConst.getNotificationPrefIntValue(MiBandConst.FLASH_COLOUR, notificationOrigin, prefs, 1);
    }

    private int getPreferredFlashCount(String notificationOrigin, Prefs prefs) {
        return MiBandConst.getNotificationPrefIntValue(MiBandConst.FLASH_COUNT, notificationOrigin, prefs, 10);
    }

    private int getPreferredVibratePause(String notificationOrigin, Prefs prefs) {
        return MiBandConst.getNotificationPrefIntValue(MiBandConst.VIBRATION_PAUSE, notificationOrigin, prefs, 500);
    }

    private short getPreferredVibrateCount(String notificationOrigin, Prefs prefs) {
        return (short) Math.min(32767, MiBandConst.getNotificationPrefIntValue(MiBandConst.VIBRATION_COUNT, notificationOrigin, prefs, 3));
    }

    private int getPreferredVibrateDuration(String notificationOrigin, Prefs prefs) {
        return MiBandConst.getNotificationPrefIntValue(MiBandConst.VIBRATION_DURATION, notificationOrigin, prefs, 500);
    }

    private VibrationProfile getPreferredVibrateProfile(String notificationOrigin, Prefs prefs, short repeat) {
        String profileId = MiBandConst.getNotificationPrefStringValue(MiBandConst.VIBRATION_PROFILE, notificationOrigin, prefs, MiBandConst.DEFAULT_VALUE_VIBRATION_PROFILE);
        return VibrationProfile.getProfile(profileId, repeat);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetAlarms(ArrayList<? extends Alarm> alarms) {
        try {
            BluetoothGattCharacteristic characteristic = getCharacteristic(MiBandService.UUID_CHARACTERISTIC_CONTROL_POINT);
            TransactionBuilder builder = performInitialized("Set alarm");
            boolean anyAlarmEnabled = false;
            Iterator<? extends Alarm> it = alarms.iterator();
            while (it.hasNext()) {
                Alarm alarm = it.next();
                anyAlarmEnabled |= alarm.getEnabled();
                queueAlarm(alarm, builder, characteristic);
            }
            builder.queue(getQueue());
            if (anyAlarmEnabled) {
                C2505GB.toast(getContext(), getContext().getString(C1661R.string.user_feedback_miband_set_alarms_ok), 0, 1);
            } else {
                C2505GB.toast(getContext(), getContext().getString(C1661R.string.user_feedback_all_alarms_disabled), 0, 1);
            }
        } catch (IOException ex) {
            C2505GB.toast(getContext(), getContext().getString(C1661R.string.user_feedback_miband_set_alarms_failed), 1, 3, ex);
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onNotification(NotificationSpec notificationSpec) {
        if (notificationSpec.type == NotificationType.GENERIC_ALARM_CLOCK) {
            onAlarmClock(notificationSpec);
        } else {
            String origin = notificationSpec.type.getGenericType();
            performPreferredNotification(origin + " received", null, origin, null);
        }
    }

    private void onAlarmClock(NotificationSpec notificationSpec) {
        this.alarmClockRining = true;
        AbortTransactionAction abortAction = new AbortTransactionAction() { // from class: id.icapps.savera.service.devices.miband.MiBandSupport.4
            @Override // id.icapps.savera.service.btle.actions.AbortTransactionAction
            protected boolean shouldAbort() {
                return !MiBandSupport.this.isAlarmClockRinging();
            }
        };
        String message = NotificationUtils.getPreferredTextFor(notificationSpec, 40, 40, getContext());
        SimpleNotification simpleNotification = new SimpleNotification(message, AlertCategory.HighPriorityAlert, null);
        performPreferredNotification("alarm clock ringing", simpleNotification, MiBandConst.ORIGIN_ALARM_CLOCK, abortAction);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onDeleteNotification(int id2) {
        this.alarmClockRining = false;
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetTime() {
        try {
            TransactionBuilder builder = performInitialized("Set date and time");
            setCurrentTime(builder);
            builder.queue(getQueue());
        } catch (IOException ex) {
            LOG.error("Unable to set time on MI device", (Throwable) ex);
        }
        sendCalendarEvents();
    }

    private MiBandSupport setCurrentTime(TransactionBuilder builder) {
        Calendar now = GregorianCalendar.getInstance();
        Date date = now.getTime();
        LOG.info("Sending current time to Mi Band: " + DateTimeUtils.formatDate(date) + " (" + date.toGMTString() + ")");
        byte[] nowBytes = MiBandDateConverter.calendarToRawBytes(now, this.gbDevice.getAddress());
        byte[] time = {nowBytes[0], nowBytes[1], nowBytes[2], nowBytes[3], nowBytes[4], nowBytes[5], 15, 15, 15, 15, 15, 15};
        BluetoothGattCharacteristic characteristic = getCharacteristic(MiBandService.UUID_CHARACTERISTIC_DATE_TIME);
        if (characteristic != null) {
            builder.write(characteristic, time);
        } else {
            LOG.info("Unable to set time -- characteristic not available");
        }
        return this;
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetCallState(CallSpec callSpec) {
        if (callSpec.command != 2) {
            if (callSpec.command == 5 || callSpec.command == 6) {
                this.telephoneRinging = false;
                return;
            }
            return;
        }
        this.telephoneRinging = true;
        AbortTransactionAction abortAction = new AbortTransactionAction() { // from class: id.icapps.savera.service.devices.miband.MiBandSupport.5
            @Override // id.icapps.savera.service.btle.actions.AbortTransactionAction
            protected boolean shouldAbort() {
                return !MiBandSupport.this.isTelephoneRinging();
            }
        };
        String message = NotificationUtils.getPreferredTextFor(callSpec);
        SimpleNotification simpleNotification = new SimpleNotification(message, AlertCategory.IncomingCall, null);
        performPreferredNotification("incoming call", simpleNotification, MiBandConst.ORIGIN_INCOMING_CALL, abortAction);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isAlarmClockRinging() {
        return this.alarmClockRinging;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isTelephoneRinging() {
        return this.telephoneRinging;
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onReset(int flags) {
        try {
            TransactionBuilder builder = performInitialized("reset");
            if ((flags & 2) != 0) {
                builder.write(getCharacteristic(MiBandService.UUID_CHARACTERISTIC_CONTROL_POINT), factoryReset);
            } else {
                builder.write(getCharacteristic(MiBandService.UUID_CHARACTERISTIC_CONTROL_POINT), reboot);
            }
            builder.queue(getQueue());
        } catch (IOException ex) {
            LOG.error("Unable to reset", (Throwable) ex);
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onHeartRateTest() {
        if (supportsHeartRate()) {
            try {
                TransactionBuilder builder = performInitialized("HeartRateTest");
                builder.write(getCharacteristic(MiBandService.UUID_CHARACTERISTIC_HEART_RATE_CONTROL_POINT), stopHeartMeasurementContinuous);
                builder.write(getCharacteristic(MiBandService.UUID_CHARACTERISTIC_HEART_RATE_CONTROL_POINT), stopHeartMeasurementManual);
                builder.write(getCharacteristic(MiBandService.UUID_CHARACTERISTIC_HEART_RATE_CONTROL_POINT), startHeartMeasurementManual);
                builder.queue(getQueue());
                return;
            } catch (IOException ex) {
                LOG.error("Unable to read HearRate in  MI1S", (Throwable) ex);
                return;
            }
        }
        C2505GB.toast(getContext(), "Heart rate is not supported on this device", 1, 3);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onEnableRealtimeHeartRateMeasurement(boolean enable) {
        if (supportsHeartRate()) {
            try {
                TransactionBuilder builder = performInitialized("EnableRealtimeHeartRateMeasurement");
                if (enable) {
                    builder.write(getCharacteristic(MiBandService.UUID_CHARACTERISTIC_HEART_RATE_CONTROL_POINT), stopHeartMeasurementManual);
                    builder.write(getCharacteristic(MiBandService.UUID_CHARACTERISTIC_HEART_RATE_CONTROL_POINT), startHeartMeasurementContinuous);
                } else {
                    builder.write(getCharacteristic(MiBandService.UUID_CHARACTERISTIC_HEART_RATE_CONTROL_POINT), stopHeartMeasurementContinuous);
                }
                builder.queue(getQueue());
                enableRealtimeSamplesTimer(enable);
            } catch (IOException ex) {
                LOG.error("Unable to enable realtime heart rate measurement in  MI1S", (Throwable) ex);
            }
        }
    }

    public boolean supportsHeartRate() {
        return getDeviceInfo() != null && getDeviceInfo().supportsHeartrate();
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onFindDevice(boolean start) {
        this.isLocatingDevice = start;
        if (start) {
            AbortTransactionAction abortAction = new AbortTransactionAction() { // from class: id.icapps.savera.service.devices.miband.MiBandSupport.6
                @Override // id.icapps.savera.service.btle.actions.AbortTransactionAction
                protected boolean shouldAbort() {
                    return !MiBandSupport.this.isLocatingDevice;
                }
            };
            SimpleNotification simpleNotification = new SimpleNotification(getContext().getString(C1661R.string.find_device_you_found_it), AlertCategory.HighPriorityAlert, null);
            performDefaultNotification("locating device", simpleNotification, (short) 255, abortAction);
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onFetchRecordedData(int dataTypes) {
        try {
            new FetchActivityOperation(this).perform();
        } catch (IOException ex) {
            LOG.error("Unable to fetch MI activity data", (Throwable) ex);
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onEnableRealtimeSteps(boolean enable) {
        try {
            BluetoothGattCharacteristic controlPoint = getCharacteristic(MiBandService.UUID_CHARACTERISTIC_CONTROL_POINT);
            if (enable) {
                TransactionBuilder builder = performInitialized("Read realtime steps");
                builder.read(getCharacteristic(MiBandService.UUID_CHARACTERISTIC_REALTIME_STEPS)).queue(getQueue());
            }
            performInitialized(enable ? "Enabling realtime steps notifications" : "Disabling realtime steps notifications").write(getCharacteristic(MiBandService.UUID_CHARACTERISTIC_LE_PARAMS), enable ? getLowLatency() : getHighLatency()).write(controlPoint, enable ? startRealTimeStepsNotifications : stopRealTimeStepsNotifications).queue(getQueue());
            enableRealtimeSamplesTimer(enable);
        } catch (IOException e) {
            LOG.error("Unable to change realtime steps notification to: " + enable, (Throwable) e);
        }
    }

    private byte[] getHighLatency() {
        return getLatency(460, 500, 0, 500, 0);
    }

    private byte[] getLatency(int minConnectionInterval, int maxConnectionInterval, int latency, int timeout, int advertisementInterval) {
        byte[] result = {(byte) (minConnectionInterval & 255), (byte) ((minConnectionInterval >> 8) & 255), (byte) (maxConnectionInterval & 255), (byte) ((maxConnectionInterval >> 8) & 255), (byte) (latency & 255), (byte) ((latency >> 8) & 255), (byte) (timeout & 255), (byte) ((timeout >> 8) & 255), 0, 0, (byte) (advertisementInterval & 255), (byte) ((advertisementInterval >> 8) & 255)};
        return result;
    }

    private byte[] getLowLatency() {
        return getLatency(39, 49, 0, 500, 0);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onInstallApp(Uri uri) {
        try {
            new UpdateFirmwareOperation(uri, this).perform();
        } catch (IOException ex) {
            C2505GB.toast(getContext(), "Firmware cannot be installed: " + ex.getMessage(), 1, 3, ex);
        }
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
        super.onCharacteristicChanged(gatt, characteristic);
        UUID characteristicUUID = characteristic.getUuid();
        if (MiBandService.UUID_CHARACTERISTIC_BATTERY.equals(characteristicUUID)) {
            handleBatteryInfo(characteristic.getValue(), 0);
            return true;
        }
        if (MiBandService.UUID_CHARACTERISTIC_NOTIFICATION.equals(characteristicUUID)) {
            handleNotificationNotif(characteristic.getValue());
            return true;
        }
        if (MiBandService.UUID_CHARACTERISTIC_REALTIME_STEPS.equals(characteristicUUID)) {
            handleRealtimeSteps(characteristic.getValue());
            return true;
        }
        if (MiBandService.UUID_CHARACTERISTIC_HEART_RATE_MEASUREMENT.equals(characteristicUUID)) {
            handleHeartrate(characteristic.getValue());
            return true;
        }
        if (MiBandService.UUID_CHARACTERISTIC_SENSOR_DATA.equals(characteristicUUID)) {
            handleSensorData(characteristic.getValue());
        } else {
            LOG.info("Unhandled characteristic changed: " + characteristicUUID);
            logMessageContent(characteristic.getValue());
        }
        return false;
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicRead(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, int status) {
        super.onCharacteristicRead(gatt, characteristic, status);
        UUID characteristicUUID = characteristic.getUuid();
        if (MiBandService.UUID_CHARACTERISTIC_DEVICE_INFO.equals(characteristicUUID)) {
            handleDeviceInfo(characteristic.getValue(), status);
            return true;
        }
        if (GattCharacteristic.UUID_CHARACTERISTIC_DEVICE_NAME.equals(characteristicUUID)) {
            handleDeviceName(characteristic.getValue(), status);
            return true;
        }
        if (MiBandService.UUID_CHARACTERISTIC_BATTERY.equals(characteristicUUID)) {
            handleBatteryInfo(characteristic.getValue(), status);
            return true;
        }
        if (MiBandService.UUID_CHARACTERISTIC_HEART_RATE_MEASUREMENT.equals(characteristicUUID)) {
            logHeartrate(characteristic.getValue(), status);
            return true;
        }
        if (MiBandService.UUID_CHARACTERISTIC_DATE_TIME.equals(characteristicUUID)) {
            logDate(characteristic.getValue(), status);
            return true;
        }
        LOG.info("Unhandled characteristic read: " + characteristicUUID);
        logMessageContent(characteristic.getValue());
        return false;
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicWrite(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, int status) {
        UUID characteristicUUID = characteristic.getUuid();
        if (MiBandService.UUID_CHARACTERISTIC_PAIR.equals(characteristicUUID)) {
            handlePairResult(characteristic.getValue(), status);
            return true;
        }
        if (MiBandService.UUID_CHARACTERISTIC_USER_INFO.equals(characteristicUUID)) {
            handleUserInfoResult(characteristic.getValue(), status);
            return true;
        }
        if (MiBandService.UUID_CHARACTERISTIC_CONTROL_POINT.equals(characteristicUUID)) {
            handleControlPointResult(characteristic.getValue(), status);
            return true;
        }
        return false;
    }

    public void logDate(byte[] value, int status) {
        if (status == 0) {
            GregorianCalendar calendar = MiBandDateConverter.rawBytesToCalendar(value, this.gbDevice.getAddress());
            LOG.info("Got Mi Band Date: " + DateTimeUtils.formatDateTime(calendar.getTime()));
        } else {
            logMessageContent(value);
        }
    }

    public void logHeartrate(byte[] value, int status) {
        if (status == 0 && value != null) {
            LOG.info("Got heartrate:");
            if (value.length == 2 && value[0] == 6) {
                int hrValue = value[1] & 255;
                C2505GB.toast(getContext(), "Heart Rate measured: " + hrValue, 1, 1);
                return;
            }
            return;
        }
        logMessageContent(value);
    }

    private void handleHeartrate(byte[] value) {
        if (value.length == 2 && value[0] == 6) {
            int hrValue = value[1] & 255;
            if (LOG.isDebugEnabled()) {
                LOG.debug("heart rate: " + hrValue);
            }
            RealtimeSamplesSupport realtimeSamplesSupport = getRealtimeSamplesSupport();
            realtimeSamplesSupport.setHeartrateBpm(hrValue);
            if (!realtimeSamplesSupport.isRunning()) {
                realtimeSamplesSupport.triggerCurrentSample();
            }
        }
    }

    private void handleRealtimeSteps(byte[] value) {
        int steps = BLETypeConversions.toUint16(value);
        if (LOG.isDebugEnabled()) {
            LOG.debug("realtime steps: " + steps);
        }
        getRealtimeSamplesSupport().setSteps(steps);
    }

    private void enableRealtimeSamplesTimer(boolean enable) {
        if (enable) {
            getRealtimeSamplesSupport().start();
        } else if (this.realtimeSamplesSupport != null) {
            this.realtimeSamplesSupport.stop();
        }
    }

    public MiBandActivitySample createActivitySample(Device device, User user, int timestampInSeconds, SampleProvider provider) {
        MiBandActivitySample sample = new MiBandActivitySample();
        sample.setDevice(device);
        sample.setUser(user);
        sample.setTimestamp(timestampInSeconds);
        sample.setProvider(provider);
        return sample;
    }

    private RealtimeSamplesSupport getRealtimeSamplesSupport() {
        if (this.realtimeSamplesSupport == null) {
            this.realtimeSamplesSupport = new RealtimeSamplesSupport(1000L, 1000L) { // from class: id.icapps.savera.service.devices.miband.MiBandSupport.7
                @Override // id.icapps.savera.service.devices.miband.RealtimeSamplesSupport
                public void doCurrentSample() {
                    try {
                        DBHandler handler = GBApplication.acquireDB();
                        try {
                            DaoSession session = handler.getDaoSession();
                            Device device = DBHelper.getDevice(MiBandSupport.this.getDevice(), session);
                            User user = DBHelper.getUser(session);
                            int ts = (int) (System.currentTimeMillis() / 1000);
                            MiBandSampleProvider provider = new MiBandSampleProvider(MiBandSupport.this.gbDevice, session);
                            MiBandActivitySample sample = MiBandSupport.this.createActivitySample(device, user, ts, provider);
                            sample.setHeartRate(getHeartrateBpm());
                            sample.setRawIntensity(-1);
                            sample.setRawKind(-1);
                            provider.addGBActivitySample(sample);
                            sample.setSteps(getSteps());
                            if (MiBandSupport.LOG.isDebugEnabled()) {
                                MiBandSupport.LOG.debug("realtime sample: " + sample);
                            }
                            Intent intent = new Intent(DeviceService.ACTION_REALTIME_SAMPLES).putExtra(GBDevice.EXTRA_DEVICE, MiBandSupport.this.getDevice()).putExtra(DeviceService.EXTRA_REALTIME_SAMPLE, sample);
                            LocalBroadcastManager.getInstance(MiBandSupport.this.getContext()).sendBroadcast(intent);
                            if (handler != null) {
                                handler.close();
                            }
                        } finally {
                        }
                    } catch (Exception e) {
                        MiBandSupport.LOG.warn("Unable to acquire db for saving realtime samples", (Throwable) e);
                    }
                }
            };
        }
        return this.realtimeSamplesSupport;
    }

    private void handleNotificationNotif(byte[] value) {
        if (value.length != 1) {
            LOG.error("Notifications should be 1 byte long.");
            LOG.info("RECEIVED DATA WITH LENGTH: " + value.length);
            LOG.warn("DATA: " + C2505GB.hexdump(value, 0, value.length));
            return;
        }
        switch (value[0]) {
            case 5:
            case 10:
            case 21:
                LOG.info("Band successfully authenticated");
                doInitialize();
                return;
            case 6:
                getDevice().setState(GBDevice.State.AUTHENTICATION_REQUIRED);
                getDevice().sendDeviceUpdateIntent(getContext());
                C2505GB.toast(getContext(), "Band needs pairing", 1, 3);
                return;
            case 8:
                LOG.info("Setting latency succeeded.");
                return;
            case 19:
                LOG.info("Band needs authentication (MOTOR_AUTH)");
                getDevice().setState(GBDevice.State.AUTHENTICATING);
                getDevice().sendDeviceUpdateIntent(getContext());
                return;
            default:
                LOG.warn("DATA: " + C2505GB.hexdump(value, 0, value.length));
                return;
        }
    }

    private void doInitialize() {
        try {
            TransactionBuilder builder = performInitialized("just initializing after authentication");
            builder.queue(getQueue());
        } catch (IOException ex) {
            LOG.error("Unable to initialize device after authentication", (Throwable) ex);
        }
    }

    private void handleDeviceInfo(byte[] value, int status) {
        if (status == 0) {
            this.mDeviceInfo = new DeviceInfo(value);
            this.mDeviceInfo.setTest1AHRMode(false);
            if (getDeviceInfo().supportsHeartrate()) {
                getDevice().setFirmwareVersion2(MiBandFWHelper.formatFirmwareVersion(this.mDeviceInfo.getHeartrateFirmwareVersion()));
            }
            LOG.warn("Device info: " + this.mDeviceInfo);
            this.versionCmd.hwVersion = this.mDeviceInfo.getHwVersion();
            this.versionCmd.fwVersion = MiBandFWHelper.formatFirmwareVersion(this.mDeviceInfo.getFirmwareVersion());
            handleGBDeviceEvent(this.versionCmd);
        }
    }

    private void handleDeviceName(byte[] value, int status) {
    }

    private void queueAlarm(Alarm alarm, TransactionBuilder transactionBuilder, BluetoothGattCharacteristic bluetoothGattCharacteristic) {
        byte[] calendarToRawBytes = MiBandDateConverter.calendarToRawBytes(AlarmUtils.toCalendar(alarm), this.gbDevice.getAddress());
        transactionBuilder.write(bluetoothGattCharacteristic, new byte[]{4, (byte) alarm.getPosition(), alarm.getEnabled() ? (byte) 1 : (byte) 0, calendarToRawBytes[0], calendarToRawBytes[1], calendarToRawBytes[2], calendarToRawBytes[3], calendarToRawBytes[4], calendarToRawBytes[5], (byte) (alarm.getSmartWakeup() ? 30 : 0), (byte) alarm.getRepetition()});
    }

    private void handleControlPointResult(byte[] value, int status) {
        if (status != 0) {
            LOG.warn("Could not write to the control point.");
        }
        LOG.info("handleControlPoint write status:" + status + "; length: " + (value != null ? Integer.valueOf(value.length) : "(null)"));
        if (value != null) {
            for (byte b : value) {
                LOG.info("handleControlPoint WROTE DATA:" + String.format("0x%8x", Byte.valueOf(b)));
            }
            return;
        }
        LOG.warn("handleControlPoint WROTE null");
    }

    private void handleBatteryInfo(byte[] value, int status) {
        if (status == 0) {
            BatteryInfo info = new BatteryInfo(value);
            this.batteryCmd.level = (short) info.getLevelInPercent();
            this.batteryCmd.state = info.getState();
            this.batteryCmd.lastChargeTime = info.getLastChargeTime(this.gbDevice.getAddress());
            this.batteryCmd.numCharges = info.getNumCharges();
            handleGBDeviceEvent(this.batteryCmd);
        }
    }

    private void handleUserInfoResult(byte[] value, int status) {
    }

    private void setConnectionState(GBDevice.State newState) {
        getDevice().setState(newState);
        getDevice().sendDeviceUpdateIntent(getContext());
    }

    private void handlePairResult(byte[] pairResult, int status) {
        if (status != 0) {
            LOG.info("Pairing MI device failed: " + status);
            return;
        }
        String value = null;
        if (pairResult != null) {
            if (pairResult.length == 1) {
                try {
                    if (pairResult[0] == 2) {
                        LOG.info("Successfully paired  MI device");
                        return;
                    }
                } catch (Exception ex) {
                    LOG.warn("Error identifying pairing result", (Throwable) ex);
                    return;
                }
            }
            value = Arrays.toString(pairResult);
        }
        LOG.info("MI Band pairing result: " + value);
    }

    private void sendCalendarEvents() {
        try {
            TransactionBuilder builder = performInitialized("Send upcoming events");
            BluetoothGattCharacteristic characteristic = getCharacteristic(MiBandService.UUID_CHARACTERISTIC_CONTROL_POINT);
            Prefs prefs = new Prefs(GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()));
            int availableSlots = prefs.getInt(DeviceSettingsPreferenceConst.PREF_RESERVER_ALARMS_CALENDAR, 0);
            if (availableSlots > 3) {
                availableSlots = 3;
            }
            if (availableSlots > 0) {
                CalendarManager upcomingEvents = new CalendarManager(getContext(), getDevice().getAddress());
                List<CalendarEvent> mEvents = upcomingEvents.getCalendarEventList();
                int iteration = 0;
                for (CalendarEvent mEvt : mEvents) {
                    if (iteration >= availableSlots) {
                        break;
                    }
                    int slotToUse = 2 - iteration;
                    Calendar calendar = Calendar.getInstance();
                    calendar.setTimeInMillis(mEvt.getBegin());
                    Alarm alarm = AlarmUtils.createSingleShot(slotToUse, false, false, calendar);
                    queueAlarm(alarm, builder, characteristic);
                    iteration++;
                }
                builder.queue(getQueue());
            }
        } catch (IOException ex) {
            LOG.error("Unable to send Events to MI device", (Throwable) ex);
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onTestNewFunction() {
        try {
            TransactionBuilder builder = performInitialized("Toggle sensor reading");
            if (this.isReadingSensorData) {
                builder.write(getCharacteristic(MiBandService.UUID_CHARACTERISTIC_CONTROL_POINT), stopSensorRead);
                this.isReadingSensorData = false;
            } else {
                builder.write(getCharacteristic(MiBandService.UUID_CHARACTERISTIC_CONTROL_POINT), startSensorRead);
                this.isReadingSensorData = true;
            }
            builder.queue(getQueue());
        } catch (IOException ex) {
            LOG.error("Unable to toggle sensor reading MI", (Throwable) ex);
        }
    }

    private static void handleSensorData(byte[] value) {
        double xAxis;
        double yAxis;
        int idx;
        int i;
        byte[] bArr = value;
        double xAxis2 = 0.0d;
        double yAxis2 = 0.0d;
        double zAxis = 0.0d;
        if ((bArr.length - 2) % 6 != 0) {
            LOG.warn("GOT UNEXPECTED SENSOR DATA WITH LENGTH: " + bArr.length);
            LOG.warn("DATA: " + C2505GB.hexdump(bArr, 0, bArr.length));
            return;
        }
        int counter = (bArr[0] & 255) | ((bArr[1] & 255) << 8);
        int idx2 = 0;
        while (idx2 < (bArr.length - 2) / 6) {
            int step = idx2 * 6;
            int xAxisRawValue = ((bArr[step + 3] & 255) << 8) | (bArr[step + 2] & 255);
            int xAxisSign = (bArr[step + 3] & 48) >> 4;
            int i2 = (bArr[step + 3] & PebbleColor.Black) >> 6;
            if (xAxisSign == 0) {
                xAxis = xAxisRawValue & 4095;
            } else {
                int xAxisType = xAxisRawValue & 4095;
                xAxis = xAxisType - 4097;
            }
            double xAxis3 = ((1.0d * xAxis) / 1000.0d) * 9.81d;
            int yAxisRawValue = (bArr[step + 4] & 255) | ((bArr[step + 5] & 255) << 8);
            int yAxisSign = (bArr[step + 5] & 48) >> 4;
            int i3 = (bArr[step + 5] & PebbleColor.Black) >> 6;
            if (yAxisSign == 0) {
                yAxis = yAxisRawValue & 4095;
            } else {
                int yAxisSign2 = yAxisRawValue & 4095;
                yAxis = yAxisSign2 - 4097;
            }
            double yAxis3 = (yAxis / 1000.0d) * 9.81d;
            int zAxisRawValue = ((bArr[step + 7] & 255) << 8) | (bArr[step + 6] & 255);
            int zAxisSign = (bArr[step + 7] & 48) >> 4;
            int i4 = (bArr[step + 7] & 192) >> 6;
            if (zAxisSign == 0) {
                i = zAxisRawValue & 4095;
                idx = idx2;
            } else {
                idx = idx2;
                i = (zAxisRawValue & 4095) - 4097;
            }
            double zAxis2 = i;
            double zAxis3 = (zAxis2 / 1000.0d) * 9.81d;
            LOG.info("READ SENSOR DATA VALUES: counter:" + counter + " step:" + step + " x-axis:" + String.format("%.03f", Double.valueOf(xAxis3)) + " y-axis:" + String.format("%.03f", Double.valueOf(yAxis3)) + " z-axis:" + String.format("%.03f", Double.valueOf(zAxis3)) + ";");
            yAxis2 = yAxis3;
            zAxis = zAxis3;
            counter = counter;
            xAxis2 = xAxis3;
            idx2 = idx + 1;
            bArr = value;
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
