package id.icapps.savera.service.devices.huami;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.location.Location;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import androidx.core.app.NotificationCompat;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.net.SyslogConstants;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.Logging;
import id.icapps.savera.activities.SettingsActivity;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.capabilities.password.PasswordCapabilityImpl;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.deviceevents.GBDeviceEvent;
import id.icapps.savera.deviceevents.GBDeviceEventBatteryInfo;
import id.icapps.savera.deviceevents.GBDeviceEventCallControl;
import id.icapps.savera.deviceevents.GBDeviceEventFindPhone;
import id.icapps.savera.deviceevents.GBDeviceEventMusicControl;
import id.icapps.savera.deviceevents.GBDeviceEventSilentMode;
import id.icapps.savera.deviceevents.GBDeviceEventSleepStateDetection;
import id.icapps.savera.deviceevents.GBDeviceEventVersionInfo;
import id.icapps.savera.deviceevents.GBDeviceEventWearState;
import id.icapps.savera.devices.DeviceCoordinator;
import id.icapps.savera.devices.SampleProvider;
import id.icapps.savera.devices.huami.ActivateDisplayOnLift;
import id.icapps.savera.devices.huami.ActivateDisplayOnLiftSensitivity;
import id.icapps.savera.devices.huami.Huami2021Service;
import id.icapps.savera.devices.huami.HuamiConst;
import id.icapps.savera.devices.huami.HuamiCoordinator;
import id.icapps.savera.devices.huami.HuamiFWHelper;
import id.icapps.savera.devices.huami.HuamiService;
import id.icapps.savera.devices.huami.amazfitbip.AmazfitBipService;
import id.icapps.savera.devices.huami.miband3.MiBand3Coordinator;
import id.icapps.savera.devices.huami.miband3.MiBand3Service;
import id.icapps.savera.devices.huami.zeppos.ZeppOsCoordinator;
import id.icapps.savera.devices.miband.DoNotDisturb;
import id.icapps.savera.devices.miband.MiBand2SampleProvider;
import id.icapps.savera.devices.miband.MiBandConst;
import id.icapps.savera.devices.miband.MiBandCoordinator;
import id.icapps.savera.devices.miband.MiBandService;
import id.icapps.savera.devices.miband.VibrationProfile;
import id.icapps.savera.devices.pebble.PebbleIconID;
import id.icapps.savera.devices.qhybrid.PackageConfigHelper;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.Device;
import id.icapps.savera.entities.MiBandActivitySample;
import id.icapps.savera.entities.User;
import id.icapps.savera.externalevents.gps.GBLocationProviderType;
import id.icapps.savera.externalevents.gps.GBLocationService;
import id.icapps.savera.externalevents.opentracks.OpenTracksController;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivityKind;
import id.icapps.savera.model.ActivityUser;
import id.icapps.savera.model.Alarm;
import id.icapps.savera.model.CallSpec;
import id.icapps.savera.model.CannedMessagesSpec;
import id.icapps.savera.model.DeviceService;
import id.icapps.savera.model.MusicSpec;
import id.icapps.savera.model.MusicStateSpec;
import id.icapps.savera.model.NotificationSpec;
import id.icapps.savera.model.NotificationType;
import id.icapps.savera.model.Reminder;
import id.icapps.savera.model.SleepState;
import id.icapps.savera.model.WearingState;
import id.icapps.savera.model.WeatherSpec;
import id.icapps.savera.model.WorldClock;
import id.icapps.savera.service.SleepAsAndroidSender;
import id.icapps.savera.service.btle.AbstractBTLEDeviceSupport;
import id.icapps.savera.service.btle.BLETypeConversions;
import id.icapps.savera.service.btle.BtLEAction;
import id.icapps.savera.service.btle.GattCharacteristic;
import id.icapps.savera.service.btle.GattService;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.btle.actions.AbortTransactionAction;
import id.icapps.savera.service.btle.actions.SetDeviceStateAction;
import id.icapps.savera.service.btle.profiles.IntentListener;
import id.icapps.savera.service.btle.profiles.alertnotification.AlertCategory;
import id.icapps.savera.service.btle.profiles.alertnotification.AlertNotificationProfile;
import id.icapps.savera.service.btle.profiles.alertnotification.NewAlert;
import id.icapps.savera.service.btle.profiles.deviceinfo.DeviceInfo;
import id.icapps.savera.service.btle.profiles.deviceinfo.DeviceInfoProfile;
import id.icapps.savera.service.devices.casio.Casio2C2DSupport;
import id.icapps.savera.service.devices.common.SimpleNotification;
import id.icapps.savera.service.devices.huami.actions.StopNotificationAction;
import id.icapps.savera.service.devices.huami.miband2.Mi2NotificationStrategy;
import id.icapps.savera.service.devices.huami.miband2.Mi2TextNotificationStrategy;
import id.icapps.savera.service.devices.huami.operations.fetch.AbstractFetchOperation;
import id.icapps.savera.service.devices.huami.operations.fetch.FetchActivityOperation;
import id.icapps.savera.service.devices.huami.operations.fetch.FetchDebugLogsOperation;
import id.icapps.savera.service.devices.huami.operations.fetch.FetchHeartRateManualOperation;
import id.icapps.savera.service.devices.huami.operations.fetch.FetchHeartRateMaxOperation;
import id.icapps.savera.service.devices.huami.operations.fetch.FetchHeartRateRestingOperation;
import id.icapps.savera.service.devices.huami.operations.fetch.FetchPaiOperation;
import id.icapps.savera.service.devices.huami.operations.fetch.FetchSleepRespiratoryRateOperation;
import id.icapps.savera.service.devices.huami.operations.fetch.FetchSpo2NormalOperation;
import id.icapps.savera.service.devices.huami.operations.fetch.FetchSportsSummaryOperation;
import id.icapps.savera.service.devices.huami.operations.fetch.FetchStatisticsOperation;
import id.icapps.savera.service.devices.huami.operations.fetch.FetchStressAutoOperation;
import id.icapps.savera.service.devices.huami.operations.fetch.FetchStressManualOperation;
import id.icapps.savera.service.devices.huami.operations.fetch.FetchTemperatureOperation;
import id.icapps.savera.service.devices.huami.operations.init.InitOperation;
import id.icapps.savera.service.devices.huami.operations.init.InitOperation2021;
import id.icapps.savera.service.devices.huami.operations.update.UpdateFirmwareOperation;
import id.icapps.savera.service.devices.miband.NotificationStrategy;
import id.icapps.savera.service.devices.miband.RealtimeSamplesSupport;
import id.icapps.savera.service.devices.sony.headphones.protocol.Message;
import id.icapps.savera.util.AlarmUtils;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.MediaManager;
import id.icapps.savera.util.NotificationUtils;
import id.icapps.savera.util.Prefs;
import id.icapps.savera.util.SilentMode;
import id.icapps.savera.util.StringUtils;
import id.icapps.savera.util.Version;
import id.icapps.savera.util.calendar.CalendarEvent;
import id.icapps.savera.util.calendar.CalendarManager;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TimeZone;
import java.util.Timer;
import java.util.TimerTask;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import kotlin.text.Typography;
import no.nordicsemi.android.dfu.DfuServiceInitiator;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.CharUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.time.Instant;
import p010j$.time.LocalDate;
import p010j$.time.ZoneId;
import p010j$.time.zone.ZoneOffsetTransition;
import p010j$.time.zone.ZoneRules;
import p010j$.util.DesugarTimeZone;

/* loaded from: classes9.dex */
public abstract class HuamiSupport extends AbstractBTLEDeviceSupport implements Huami2021Handler {
    private static final int MIN_MTU = 23;
    private final GBDeviceEventBatteryInfo batteryCmd;
    private Timer buttonActionTimer;
    private BluetoothGattCharacteristic characteristicChunked;
    private BluetoothGattCharacteristic characteristicChunked2021Read;
    private BluetoothGattCharacteristic characteristicChunked2021Write;
    protected BluetoothGattCharacteristic characteristicHRControlPoint;
    private final DeviceInfoProfile<HuamiSupport> deviceInfoProfile;
    private final LinkedList<AbstractFetchOperation> fetchOperationQueue;
    private Timer findDeviceLoopTimer;
    private final GBDeviceEventFindPhone findPhoneEvent;
    private boolean heartRateNotifyEnabled;
    protected Huami2021ChunkedDecoder huami2021ChunkedDecoder;
    protected Huami2021ChunkedEncoder huami2021ChunkedEncoder;
    protected boolean isMusicAppStarted;
    private long lastPhoneGpsSent;
    protected int mActivitySampleSize;
    private final IntentListener mListener;
    private int mMTU;
    protected MediaManager mediaManager;
    private boolean needsAuth;
    private int previousMtu;
    private RealtimeSamplesSupport realtimeSamplesSupport;
    byte[] reassemblyBuffer;
    byte reassemblyType;
    protected SleepAsAndroidSender sleepAsAndroidSender;
    private volatile boolean telephoneRinging;
    private final GBDeviceEventVersionInfo versionCmd;
    private ActivityKind workoutActivityKind;
    private boolean workoutNeedsGps;
    private static int currentButtonActionId = 0;
    private static int currentButtonPressCount = 0;
    private static long currentButtonPressTime = 0;
    private static long currentButtonTimerActivationTime = 0;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) HuamiSupport.class);
    private static final byte[] startHeartMeasurementManual = {21, 2, 1};
    private static final byte[] stopHeartMeasurementManual = {21, 2, 0};
    private static final byte[] startHeartMeasurementContinuous = {21, 1, 1};
    private static final byte[] stopHeartMeasurementContinuous = {21, 1, 0};

    public abstract HuamiFWHelper createFWHelper(Uri uri, Context context) throws IOException;

    public HuamiSupport() {
        this(LOG);
    }

    public HuamiSupport(Logger logger) {
        super(logger);
        this.buttonActionTimer = null;
        this.findDeviceLoopTimer = null;
        this.mListener = new IntentListener() { // from class: id.icapps.savera.service.devices.huami.HuamiSupport.1
            @Override // id.icapps.savera.service.btle.profiles.IntentListener
            public void notify(Intent intent) {
                String s = intent.getAction();
                if (DeviceInfoProfile.ACTION_DEVICE_INFO.equals(s)) {
                    HuamiSupport.this.handleDeviceInfo((DeviceInfo) intent.getParcelableExtra(DeviceInfoProfile.EXTRA_DEVICE_INFO));
                }
            }
        };
        this.versionCmd = new GBDeviceEventVersionInfo();
        this.batteryCmd = new GBDeviceEventBatteryInfo();
        this.findPhoneEvent = new GBDeviceEventFindPhone();
        this.isMusicAppStarted = false;
        this.mMTU = 23;
        this.previousMtu = -1;
        this.mActivitySampleSize = 4;
        this.fetchOperationQueue = new LinkedList<>();
        this.workoutNeedsGps = false;
        this.workoutActivityKind = ActivityKind.UNKNOWN;
        this.lastPhoneGpsSent = 0L;
        this.reassemblyType = (byte) 0;
        addSupportedService(GattService.UUID_SERVICE_GENERIC_ACCESS);
        addSupportedService(GattService.UUID_SERVICE_GENERIC_ATTRIBUTE);
        addSupportedService(GattService.UUID_SERVICE_HEART_RATE);
        addSupportedService(GattService.UUID_SERVICE_IMMEDIATE_ALERT);
        addSupportedService(GattService.UUID_SERVICE_DEVICE_INFORMATION);
        addSupportedService(GattService.UUID_SERVICE_ALERT_NOTIFICATION);
        addSupportedService(MiBandService.UUID_SERVICE_MIBAND_SERVICE);
        addSupportedService(MiBandService.UUID_SERVICE_MIBAND2_SERVICE);
        addSupportedService(HuamiService.UUID_SERVICE_FIRMWARE_SERVICE);
        this.deviceInfoProfile = new DeviceInfoProfile<>(this);
        this.deviceInfoProfile.addListener(this.mListener);
        addSupportedProfile(this.deviceInfoProfile);
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.service.DeviceSupport
    public void setContext(GBDevice gbDevice, BluetoothAdapter btAdapter, Context context) {
        super.setContext(gbDevice, btAdapter, context);
        this.mediaManager = new MediaManager(context);
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport
    protected TransactionBuilder initializeDevice(TransactionBuilder builder) {
        if (getMTU() != 23) {
            this.previousMtu = getMTU();
            setMtu(23);
        }
        try {
            byte authFlags = getAuthFlags();
            byte cryptFlags = getCryptFlags();
            this.heartRateNotifyEnabled = false;
            boolean authenticate = this.needsAuth && cryptFlags == 0;
            this.needsAuth = false;
            this.characteristicChunked2021Read = getCharacteristic(HuamiService.UUID_CHARACTERISTIC_CHUNKEDTRANSFER_2021_READ);
            if (this.characteristicChunked2021Read != null && this.huami2021ChunkedDecoder == null) {
                this.huami2021ChunkedDecoder = new Huami2021ChunkedDecoder(this, force2021Protocol());
            }
            this.characteristicChunked2021Write = getCharacteristic(HuamiService.UUID_CHARACTERISTIC_CHUNKEDTRANSFER_2021_WRITE);
            if (this.characteristicChunked2021Write != null && this.huami2021ChunkedEncoder == null) {
                this.huami2021ChunkedEncoder = new Huami2021ChunkedEncoder(this.characteristicChunked2021Write, force2021Protocol(), this.mMTU);
            }
            if (force2021Protocol()) {
                if (this.characteristicChunked2021Write != null && this.characteristicChunked2021Read != null) {
                    new InitOperation2021(authenticate, authFlags, cryptFlags, this, builder, this.huami2021ChunkedEncoder, this.huami2021ChunkedDecoder).perform();
                } else {
                    LOG.warn("Chunked 2021 characteristics are null, will attempt to reconnect");
                    builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.WAITING_FOR_RECONNECT, getContext()));
                }
            } else {
                new InitOperation(authenticate, authFlags, cryptFlags, this, builder).perform();
            }
            if (this.sleepAsAndroidSender == null) {
                this.sleepAsAndroidSender = new SleepAsAndroidSender(this.gbDevice);
            }
            this.characteristicHRControlPoint = getCharacteristic(GattCharacteristic.UUID_CHARACTERISTIC_HEART_RATE_CONTROL_POINT);
            this.characteristicChunked = getCharacteristic(HuamiService.UUID_CHARACTERISTIC_CHUNKEDTRANSFER);
        } catch (IOException e) {
            C2505GB.toast(getContext(), "Initializing Huami device failed", 0, 3, e);
        }
        return builder;
    }

    protected byte getAuthFlags() {
        return (byte) 8;
    }

    public byte getCryptFlags() {
        return (byte) 0;
    }

    public boolean supportsSunriseSunsetWindHumidity() {
        return false;
    }

    public String windSpeedString(WeatherSpec weatherSpec) {
        return weatherSpec.windSpeedAsBeaufort() + "";
    }

    public byte[] getTimeBytes(Calendar calendar, TimeUnit precision) {
        byte[] bytes;
        if (precision == TimeUnit.MINUTES) {
            bytes = BLETypeConversions.shortCalendarToRawBytes(calendar);
        } else if (precision == TimeUnit.SECONDS) {
            bytes = calendarToRawBytes(calendar);
        } else {
            throw new IllegalArgumentException("Unsupported precision, only MINUTES and SECONDS are supported till now");
        }
        byte[] tail = {0, BLETypeConversions.mapTimeZone(calendar, 1)};
        byte[] all = BLETypeConversions.join(bytes, tail);
        return all;
    }

    public static byte[] calendarToRawBytes(Calendar timestamp) {
        byte[] year = BLETypeConversions.fromUint16(timestamp.get(1));
        return new byte[]{year[0], year[1], BLETypeConversions.fromUint8(timestamp.get(2) + 1), BLETypeConversions.fromUint8(timestamp.get(5)), BLETypeConversions.fromUint8(timestamp.get(11)), BLETypeConversions.fromUint8(timestamp.get(12)), BLETypeConversions.fromUint8(timestamp.get(13)), BLETypeConversions.dayOfWeekToRawBytes(timestamp), 0};
    }

    public Calendar fromTimeBytes(byte[] bytes) {
        GregorianCalendar timestamp = BLETypeConversions.rawBytesToCalendar(bytes);
        return timestamp;
    }

    public HuamiSupport setCurrentTimeWithService(TransactionBuilder builder) {
        Calendar now = createCalendar();
        byte[] bytes = getTimeBytes(now, TimeUnit.SECONDS);
        builder.write(getCharacteristic(GattCharacteristic.UUID_CHARACTERISTIC_CURRENT_TIME), bytes);
        return this;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public Calendar createCalendar() {
        return BLETypeConversions.createCalendar();
    }

    public void setInitialized(TransactionBuilder builder) {
        builder.add(new SetDeviceStateAction(this.gbDevice, GBDevice.State.INITIALIZED, getContext()));
    }

    public HuamiSupport enableNotifications(TransactionBuilder builder, boolean enable) {
        builder.notify(getCharacteristic(MiBandService.UUID_CHARACTERISTIC_NOTIFICATION), enable);
        builder.notify(getCharacteristic(HuamiService.UUID_CHARACTERISTIC_AUTH), enable);
        if (this.characteristicChunked2021Read != null) {
            builder.notify(this.characteristicChunked2021Read, enable);
        }
        return this;
    }

    public HuamiSupport enableFurtherNotifications(TransactionBuilder builder, boolean enable) {
        builder.notify(getCharacteristic(HuamiService.UUID_CHARACTERISTIC_3_CONFIGURATION), enable);
        builder.notify(getCharacteristic(HuamiService.UUID_CHARACTERISTIC_6_BATTERY_INFO), enable);
        builder.notify(getCharacteristic(HuamiService.UUID_CHARACTERISTIC_AUDIO), enable);
        builder.notify(getCharacteristic(HuamiService.UUID_CHARACTERISTIC_AUDIODATA), enable);
        builder.notify(getCharacteristic(HuamiService.UUID_CHARACTERISTIC_DEVICEEVENT), enable);
        builder.notify(getCharacteristic(HuamiService.UUID_CHARACTERISTIC_WORKOUT), enable);
        if (this.characteristicChunked2021Read != null) {
            builder.notify(this.characteristicChunked2021Read, enable);
        }
        return this;
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public boolean useAutoConnect() {
        return true;
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.service.DeviceSupport
    public boolean connectFirstTime() {
        this.needsAuth = true;
        return connect();
    }

    private HuamiSupport sendDefaultNotification(TransactionBuilder builder, SimpleNotification simpleNotification, short repeat, BtLEAction extraAction) {
        LOG.info("Sending notification to MiBand: (" + ((int) repeat) + " times)");
        NotificationStrategy strategy = getNotificationStrategy();
        for (short i = 0; i < repeat; i = (short) (i + 1)) {
            strategy.sendDefaultNotification(builder, simpleNotification, extraAction);
        }
        return this;
    }

    public NotificationStrategy getNotificationStrategy() {
        String firmwareVersion = this.gbDevice.getFirmwareVersion();
        if (firmwareVersion != null) {
            Version ver = new Version(firmwareVersion);
            if (MiBandConst.MI2_FW_VERSION_MIN_TEXT_NOTIFICATIONS.compareTo(ver) > 0) {
                return new Mi2NotificationStrategy(this);
            }
        }
        if (GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()).getBoolean(MiBandConst.PREF_MI2_ENABLE_TEXT_NOTIFICATIONS, true)) {
            return new Mi2TextNotificationStrategy(this);
        }
        return new Mi2NotificationStrategy(this);
    }

    protected HuamiSupport requestBatteryInfo(TransactionBuilder builder) {
        LOG.debug("Requesting Battery Info!");
        BluetoothGattCharacteristic characteristic = getCharacteristic(HuamiService.UUID_CHARACTERISTIC_6_BATTERY_INFO);
        builder.read(characteristic);
        return this;
    }

    public HuamiSupport requestDeviceInfo(TransactionBuilder builder) {
        LOG.debug("Requesting Device Info!");
        this.deviceInfoProfile.requestDeviceInfo(builder);
        return this;
    }

    protected HuamiSupport setFitnessGoal(TransactionBuilder transaction) {
        LOG.info("Attempting to set Fitness Goal...");
        BluetoothGattCharacteristic characteristic = getCharacteristic(HuamiService.UUID_CHARACTERISTIC_8_USER_SETTINGS);
        if (characteristic != null) {
            int fitnessGoal = GBApplication.getPrefs().getInt("fitness_goal", ActivityUser.defaultUserStepsGoal);
            byte[] bytes = ArrayUtils.addAll(HuamiService.COMMAND_SET_FITNESS_GOAL_START, BLETypeConversions.fromUint16(fitnessGoal));
            transaction.write(characteristic, ArrayUtils.addAll(bytes, HuamiService.COMMAND_SET_FITNESS_GOAL_END));
        } else {
            LOG.info("Unable to set Fitness Goal");
        }
        return this;
    }

    protected HuamiSupport setUserInfo(TransactionBuilder transaction) {
        BluetoothGattCharacteristic characteristic = getCharacteristic(HuamiService.UUID_CHARACTERISTIC_8_USER_SETTINGS);
        if (characteristic == null) {
            return this;
        }
        LOG.info("Attempting to set user info...");
        Prefs prefs = GBApplication.getPrefs();
        String alias = prefs.getString("mi_user_alias", null);
        ActivityUser activityUser = new ActivityUser();
        int height = activityUser.getHeightCm();
        int weight = activityUser.getWeightKg();
        LocalDate dateOfBirth = activityUser.getDateOfBirth();
        int birth_year = dateOfBirth.getYear();
        byte birth_month = (byte) dateOfBirth.getMonthValue();
        byte birth_day = (byte) dateOfBirth.getDayOfMonth();
        if (alias != null && weight != 0 && height != 0) {
            if (birth_year != 0) {
                byte sex = 2;
                switch (activityUser.getGender()) {
                    case 0:
                        sex = 1;
                        break;
                    case 1:
                        sex = 0;
                        break;
                }
                int userid = alias.hashCode();
                byte[] bytes = {79, 0, 0, (byte) (birth_year & 255), (byte) ((birth_year >> 8) & 255), birth_month, birth_day, sex, (byte) (height & 255), (byte) ((height >> 8) & 255), (byte) ((weight * 200) & 255), (byte) (((weight * 200) >> 8) & 255), (byte) (userid & 255), (byte) ((userid >> 8) & 255), (byte) ((userid >> 16) & 255), (byte) ((userid >> 24) & 255)};
                transaction.write(characteristic, bytes);
                return this;
            }
        }
        LOG.warn("Unable to set user info, make sure it is set up");
        return this;
    }

    protected HuamiSupport setWearLocation(TransactionBuilder builder) {
        LOG.info("Attempting to set wear location...");
        BluetoothGattCharacteristic characteristic = getCharacteristic(HuamiService.UUID_CHARACTERISTIC_8_USER_SETTINGS);
        if (characteristic != null) {
            builder.notify(characteristic, true);
            int location = MiBandCoordinator.getWearLocation(this.gbDevice.getAddress());
            switch (location) {
                case 0:
                    builder.write(characteristic, HuamiService.WEAR_LOCATION_LEFT_WRIST);
                    break;
                case 1:
                    builder.write(characteristic, HuamiService.WEAR_LOCATION_RIGHT_WRIST);
                    break;
            }
            builder.notify(characteristic, false);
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

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetHeartRateMeasurementInterval(int seconds) {
        try {
            int minuteInterval = Math.max(0, Math.min(seconds / 60, 120));
            TransactionBuilder builder = performInitialized("set heart rate interval to: " + minuteInterval + " minutes");
            setHeartrateMeasurementInterval(builder, minuteInterval);
            builder.queue(getQueue());
        } catch (IOException e) {
            C2505GB.toast(getContext(), "Error toggling heart rate sleep support: " + e.getLocalizedMessage(), 1, 3);
        }
    }

    protected HuamiSupport setPassword(TransactionBuilder builder) {
        boolean passwordEnabled = HuamiCoordinator.getPasswordEnabled(this.gbDevice.getAddress());
        String password = HuamiCoordinator.getPassword(this.gbDevice.getAddress());
        LOG.info("Setting password: {}, {}", Boolean.valueOf(passwordEnabled), password);
        if (password == null || password.isEmpty()) {
            LOG.warn("Invalid password: {}", password);
            return this;
        }
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try {
            baos.write(HuamiService.ENDPOINT_DISPLAY);
            baos.write(33);
            baos.write(0);
            baos.write((byte) (passwordEnabled ? 1 : 0));
            baos.write(password.getBytes());
            baos.write(0);
            writeToConfiguration(builder, baos.toByteArray());
            return this;
        } catch (IOException e) {
            LOG.error("Failed to build password command", (Throwable) e);
            return this;
        }
    }

    protected HuamiSupport setHeartrateSleepSupport(TransactionBuilder builder) {
        boolean enableHrSleepSupport = MiBandCoordinator.getHeartrateSleepSupport(this.gbDevice.getAddress());
        if (this.characteristicHRControlPoint != null) {
            builder.notify(this.characteristicHRControlPoint, true);
            if (enableHrSleepSupport) {
                LOG.info("Enabling heartrate sleep support...");
                builder.write(this.characteristicHRControlPoint, HuamiService.COMMAND_ENABLE_HR_SLEEP_MEASUREMENT);
            } else {
                LOG.info("Disabling heartrate sleep support...");
                builder.write(this.characteristicHRControlPoint, HuamiService.COMMAND_DISABLE_HR_SLEEP_MEASUREMENT);
            }
            builder.notify(this.characteristicHRControlPoint, false);
        }
        return this;
    }

    protected HuamiSupport setHeartrateActivityMonitoring(TransactionBuilder transactionBuilder) {
        writeToConfiguration(transactionBuilder, new byte[]{HuamiService.ENDPOINT_DISPLAY, 34, 0, HuamiCoordinator.getHeartrateActivityMonitoring(this.gbDevice.getAddress()) ? (byte) 1 : (byte) 0});
        return this;
    }

    protected HuamiSupport setHeartrateAlert(TransactionBuilder transactionBuilder) {
        writeToConfiguration(transactionBuilder, new byte[]{HuamiService.ENDPOINT_DISPLAY, 26, 0, HuamiCoordinator.getHeartrateAlert(this.gbDevice.getAddress()) ? (byte) 1 : (byte) 0, (byte) HuamiCoordinator.getHeartrateAlertHighThreshold(this.gbDevice.getAddress())});
        return this;
    }

    protected HuamiSupport setHeartrateStressMonitoring(TransactionBuilder transactionBuilder) {
        boolean heartrateStressMonitoring = HuamiCoordinator.getHeartrateStressMonitoring(this.gbDevice.getAddress());
        LOG.info("Setting heart rate stress monitoring to {}", Boolean.valueOf(heartrateStressMonitoring));
        writeToConfiguration(transactionBuilder, new byte[]{-2, 6, 0, heartrateStressMonitoring ? (byte) 1 : (byte) 0});
        return this;
    }

    protected HuamiSupport setHeartrateMeasurementInterval(TransactionBuilder builder, int minutes) {
        if (this.characteristicHRControlPoint != null) {
            builder.notify(this.characteristicHRControlPoint, true);
            LOG.info("Setting heart rate measurement interval to " + minutes + " minutes");
            builder.write(this.characteristicHRControlPoint, new byte[]{20, (byte) minutes});
            builder.notify(this.characteristicHRControlPoint, false);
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

    /* JADX INFO: Access modifiers changed from: protected */
    public void performPreferredNotification(String task, String notificationOrigin, SimpleNotification simpleNotification, int alertLevel, BtLEAction extraAction) {
        try {
            TransactionBuilder builder = performInitialized(task);
            Prefs prefs = getDevicePrefs();
            short vibrateTimes = getPreferredVibrateCount(notificationOrigin, prefs);
            VibrationProfile profile = getPreferredVibrateProfile(notificationOrigin, prefs, vibrateTimes);
            profile.setAlertLevel(alertLevel);
            getNotificationStrategy().sendCustomNotification(profile, simpleNotification, 0, 0, 0, 0L, extraAction, builder);
            builder.queue(getQueue());
        } catch (IOException ex) {
            LOG.error("Unable to send notification to device", (Throwable) ex);
        }
    }

    private short getPreferredVibrateCount(String notificationOrigin, Prefs prefs) {
        return (short) Math.min(32767, MiBandConst.getNotificationPrefIntValue(MiBandConst.VIBRATION_COUNT, notificationOrigin, prefs, 3));
    }

    private VibrationProfile getPreferredVibrateProfile(String notificationOrigin, Prefs prefs, short repeat) {
        String profileId = MiBandConst.getNotificationPrefStringValue(MiBandConst.VIBRATION_PROFILE, notificationOrigin, prefs, MiBandConst.DEFAULT_VALUE_VIBRATION_PROFILE);
        return VibrationProfile.getProfile(profileId, repeat);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetAlarms(ArrayList<? extends Alarm> alarms) {
        DeviceCoordinator coordinator = this.gbDevice.getDeviceCoordinator();
        int maxAlarms = coordinator.getAlarmSlotCount(this.gbDevice);
        try {
            TransactionBuilder builder = performInitialized("Set alarm");
            boolean anyAlarmEnabled = false;
            Iterator<? extends Alarm> it = alarms.iterator();
            while (true) {
                if (!it.hasNext()) {
                    break;
                }
                Alarm alarm = it.next();
                if (alarm.getPosition() >= maxAlarms) {
                    if (alarm.getEnabled()) {
                        C2505GB.toast(getContext(), "Only " + maxAlarms + " alarms are currently supported.", 1, 2);
                    }
                } else {
                    anyAlarmEnabled |= alarm.getEnabled();
                    queueAlarm(alarm, builder);
                }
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

    public String getNotificationBody(NotificationSpec notificationSpec) {
        String senderOrTitle = StringUtils.getFirstOf(notificationSpec.sender, notificationSpec.title);
        String message = StringUtils.truncate(senderOrTitle, 32) + "\u0000";
        if (notificationSpec.subject != null) {
            message = message + StringUtils.truncate(notificationSpec.subject, 128) + "\n\n";
        }
        if (notificationSpec.body != null) {
            message = message + StringUtils.truncate(notificationSpec.body, 512);
        }
        if (notificationSpec.body == null && notificationSpec.subject == null) {
            return message + org.apache.commons.lang3.StringUtils.SPACE;
        }
        return message;
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onNotification(NotificationSpec notificationSpec) {
        boolean hasExtraHeader = notificationHasExtraHeader();
        int maxLength = notificationMaxLength();
        String message = getNotificationBody(notificationSpec);
        try {
            TransactionBuilder builder = performInitialized("new notification");
            byte customIconId = HuamiIcon.mapToIconId(notificationSpec.type);
            AlertCategory alertCategory = AlertCategory.CustomHuami;
            if (notificationSpec.type == NotificationType.GENERIC_SMS) {
                alertCategory = AlertCategory.SMS;
            } else if (customIconId == 34) {
                alertCategory = AlertCategory.Email;
            }
            if (this.characteristicChunked == null) {
                AlertNotificationProfile<?> profile = new AlertNotificationProfile<>(this);
                NewAlert alert = new NewAlert(alertCategory, 1, message, customIconId);
                profile.setMaxLength(maxLength);
                profile.newAlert(builder, alert);
            } else {
                int prefixlength = 2;
                byte[] appSuffix = "\u0000 \u0000".getBytes();
                int suffixlength = appSuffix.length;
                if (alertCategory == AlertCategory.CustomHuami) {
                    String appName = "\u0000" + StringUtils.getFirstOf(notificationSpec.sourceName, HuamiConst.PREF_BUTTON_ACTION_SELECTION_OFF) + "\u0000";
                    prefixlength = 3;
                    appSuffix = appName.getBytes();
                    suffixlength = appSuffix.length;
                }
                if (hasExtraHeader) {
                    prefixlength += 4;
                }
                byte[] rawmessage = message.getBytes();
                int length = Math.min(rawmessage.length, maxLength - prefixlength);
                if (length < rawmessage.length) {
                    length = StringUtils.utf8ByteLength(message, length);
                }
                byte[] command = new byte[length + prefixlength + suffixlength];
                int pos = 0 + 1;
                command[0] = (byte) alertCategory.getId();
                if (hasExtraHeader) {
                    int pos2 = pos + 1;
                    command[pos] = 0;
                    int pos3 = pos2 + 1;
                    command[pos2] = 0;
                    int pos4 = pos3 + 1;
                    command[pos3] = 0;
                    pos = pos4 + 1;
                    command[pos4] = 0;
                }
                int pos5 = pos + 1;
                command[pos] = 1;
                if (alertCategory == AlertCategory.CustomHuami) {
                    command[pos5] = customIconId;
                }
                System.arraycopy(rawmessage, 0, command, prefixlength, length);
                System.arraycopy(appSuffix, 0, command, prefixlength + length, appSuffix.length);
                writeToChunked(builder, 0, command);
            }
            builder.queue(getQueue());
        } catch (IOException ex) {
            LOG.error("Unable to send notification to device", (Throwable) ex);
        }
    }

    protected boolean notificationHasExtraHeader() {
        return false;
    }

    protected int notificationMaxLength() {
        return 230;
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetReminders(ArrayList<? extends Reminder> reminders) {
        try {
            TransactionBuilder builder = performInitialized("onSetReminders");
            sendReminders(builder, reminders);
            builder.queue(getQueue());
        } catch (IOException e) {
            LOG.error("Unable to send reminders to device", (Throwable) e);
        }
    }

    private void sendReminders(TransactionBuilder builder) {
        List<? extends Reminder> reminders = DBHelper.getReminders(this.gbDevice);
        sendReminders(builder, reminders);
    }

    private void sendReminders(TransactionBuilder builder, List<? extends Reminder> reminders) {
        DeviceCoordinator coordinator = this.gbDevice.getDeviceCoordinator();
        int reservedSlots = GBApplication.getDevicePrefs(this.gbDevice).getReservedReminderCalendarSlots();
        LOG.info("On Set Reminders. Reminders: {}, Reserved slots: {}", Integer.valueOf(reminders.size()), Integer.valueOf(reservedSlots));
        for (int i = 0; i < reminders.size(); i++) {
            LOG.debug("Sending reminder at position {}", Integer.valueOf(i + reservedSlots));
            sendReminderToDevice(builder, i + reservedSlots, reminders.get(i));
        }
        int reminderSlotCount = coordinator.getReminderSlotCount(getDevice());
        for (int i2 = reminders.size() + reservedSlots; i2 < reminderSlotCount; i2++) {
            LOG.debug("Deleting reminder at position {}", Integer.valueOf(i2));
            sendReminderToDevice(builder, i2, null);
        }
    }

    private void sendReminderToDevice(TransactionBuilder builder, int position, Reminder reminder) {
        if (this.characteristicChunked == null) {
            LOG.warn("characteristicChunked is null, not sending reminder");
            return;
        }
        DeviceCoordinator coordinator = this.gbDevice.getDeviceCoordinator();
        int reminderSlotCount = coordinator.getReminderSlotCount(getDevice());
        if (position + 1 > reminderSlotCount) {
            LOG.error("Reminder for position {} is over the limit of {} reminders", Integer.valueOf(position), Integer.valueOf(reminderSlotCount));
            return;
        }
        if (reminder == null) {
            writeToChunked(builder, 2, new byte[]{11, (byte) (position & 255), 8, 0, 0, 0, 0});
            return;
        }
        byte[] reminderMessage = StringUtils.truncate(reminder.getMessage(), coordinator.getMaximumReminderMessageLength()).getBytes(StandardCharsets.UTF_8);
        ByteBuffer buf = ByteBuffer.allocate(reminderMessage.length + 14).order(ByteOrder.LITTLE_ENDIAN);
        buf.put((byte) 11);
        buf.put((byte) (position & 255));
        Calendar cal = Calendar.getInstance();
        cal.setTime(reminder.getDate());
        int eventConfig = 9;
        switch (reminder.getRepetition()) {
            case 0:
                break;
            case 1:
                eventConfig = 9 | 4064;
                break;
            case 2:
                int dayOfWeek = BLETypeConversions.dayOfWeekToRawBytes(cal) - 1;
                eventConfig = 9 | (32 << dayOfWeek);
                break;
            case 3:
                eventConfig = 9 | 4096;
                break;
            case 4:
                eventConfig = 9 | 8192;
                break;
            default:
                LOG.warn("Unknown repetition for reminder in position {}, defaulting to once", Integer.valueOf(position));
                break;
        }
        buf.putInt(eventConfig);
        buf.put(BLETypeConversions.shortCalendarToRawBytes(cal));
        buf.put((byte) 0);
        buf.put(reminderMessage);
        buf.put((byte) 0);
        writeToChunked(builder, 2, buf.array());
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetWorldClocks(ArrayList<? extends WorldClock> clocks) {
        try {
            TransactionBuilder builder = performInitialized("onSetWorldClocks");
            sendWorldClocks(builder, clocks);
            builder.queue(getQueue());
        } catch (IOException e) {
            LOG.error("Unable to send world clocks to device", (Throwable) e);
        }
    }

    private void setWorldClocks(TransactionBuilder builder) {
        List<? extends WorldClock> clocks = DBHelper.getWorldClocks(this.gbDevice);
        sendWorldClocks(builder, clocks);
    }

    protected void sendWorldClocks(TransactionBuilder builder, List<? extends WorldClock> clocks) {
        DeviceCoordinator coordinator = this.gbDevice.getDeviceCoordinator();
        if (coordinator.getWorldClocksSlotCount() == 0) {
            return;
        }
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try {
            baos.write(3);
            if (clocks.size() != 0) {
                baos.write(clocks.size());
                int i = 0;
                for (WorldClock clock : clocks) {
                    baos.write(i);
                    baos.write(encodeWorldClock(clock));
                    i++;
                }
            } else {
                baos.write(0);
            }
            writeToChunked2021(builder, (short) 8, baos.toByteArray(), isWorldClocksEncrypted());
        } catch (IOException e) {
            LOG.error("Unable to send world clocks to device", (Throwable) e);
        }
    }

    protected boolean isWorldClocksEncrypted() {
        return false;
    }

    private byte[] encodeWorldClock(WorldClock clock) {
        ZoneOffsetTransition transition;
        DeviceCoordinator coordinator = this.gbDevice.getDeviceCoordinator();
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            TimeZone timezone = DesugarTimeZone.getTimeZone(clock.getTimeZoneId());
            ZoneId zoneId = ZoneId.m731of(clock.getTimeZoneId());
            if (clock.getCode() != null) {
                baos.write(StringUtils.truncate(clock.getCode(), 3).toUpperCase().getBytes(StandardCharsets.UTF_8));
            } else {
                baos.write(StringUtils.truncate(clock.getLabel(), 3).toUpperCase().getBytes(StandardCharsets.UTF_8));
            }
            baos.write(0);
            baos.write(0);
            baos.write(StringUtils.truncate(clock.getLabel(), coordinator.getWorldClocksLabelLength()).getBytes(StandardCharsets.UTF_8));
            baos.write(0);
            baos.write((int) (timezone.getRawOffset() / 900000));
            boolean useDaylightTime = timezone.useDaylightTime();
            boolean inDaylightTime = timezone.inDaylightTime(new Date());
            byte daylightByte = 0;
            byte daylightOffsetMinutes = 0;
            ZoneRules zoneRules = zoneId.getRules();
            if (useDaylightTime) {
                if (inDaylightTime) {
                    daylightByte = 1;
                    transition = zoneRules.previousTransition(Instant.now());
                } else {
                    daylightByte = 2;
                    transition = zoneRules.nextTransition(Instant.now());
                }
                daylightOffsetMinutes = (byte) transition.getDuration().toMinutes();
            }
            baos.write(daylightByte);
            baos.write(daylightOffsetMinutes);
            ZoneOffsetTransition nextTransition = zoneRules.nextTransition(Instant.now());
            long nextTransitionTs = 0;
            if (nextTransition != null) {
                nextTransitionTs = nextTransition.getDateTimeBefore().atZone2(zoneId).toEpochSecond();
            }
            int i = 0;
            while (i < 4) {
                baos.write((byte) ((nextTransitionTs >> (i * 8)) & 255));
                i++;
                useDaylightTime = useDaylightTime;
            }
            if (coordinator.supportsDisabledWorldClocks()) {
                baos.write((byte) (clock.getEnabled().booleanValue() ? 1 : 0));
            }
            return baos.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException("This should never happen", e);
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetTime() {
        try {
            TransactionBuilder builder = performInitialized("Set date and time");
            setCurrentTimeWithService(builder);
            sendCalendarEvents(builder);
            builder.queue(getQueue());
        } catch (IOException ex) {
            LOG.error("Unable to set time on Huami device", (Throwable) ex);
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetCallState(CallSpec callSpec) {
        if (callSpec.command == 2) {
            this.telephoneRinging = true;
            AbortTransactionAction abortAction = new StopNotificationAction(getCharacteristic(GattCharacteristic.UUID_CHARACTERISTIC_ALERT_LEVEL)) { // from class: id.icapps.savera.service.devices.huami.HuamiSupport.2
                @Override // id.icapps.savera.service.btle.actions.AbortTransactionAction
                protected boolean shouldAbort() {
                    return !HuamiSupport.this.isTelephoneRinging();
                }
            };
            String message = NotificationUtils.getPreferredTextFor(callSpec);
            SimpleNotification simpleNotification = new SimpleNotification(message, AlertCategory.IncomingCall, null);
            performPreferredNotification("incoming call", MiBandConst.ORIGIN_INCOMING_CALL, simpleNotification, 2, abortAction);
            return;
        }
        if (callSpec.command == 5 || callSpec.command == 6) {
            this.telephoneRinging = false;
            stopCurrentCallNotification();
        }
    }

    public void onSetCallStateNew(CallSpec callSpec) {
        if (callSpec.command == 2) {
            byte[] message = NotificationUtils.getPreferredTextFor(callSpec).getBytes();
            int length = message.length + 10;
            ByteBuffer buf = ByteBuffer.allocate(length);
            buf.order(ByteOrder.LITTLE_ENDIAN);
            buf.put(new byte[]{3, 0, 0, 0, 0, 0});
            buf.put(message);
            buf.put(new byte[]{0, 0, 0, 2});
            try {
                TransactionBuilder builder = performInitialized("incoming call");
                writeToChunked(builder, 0, buf.array());
                builder.queue(getQueue());
                return;
            } catch (IOException e) {
                LOG.error("Unable to send incoming call");
                return;
            }
        }
        if (callSpec.command == 5 || callSpec.command == 6) {
            try {
                TransactionBuilder builder2 = performInitialized("end call");
                writeToChunked(builder2, 0, new byte[]{3, 3, 0, 0, 0, 0});
                builder2.queue(getQueue());
            } catch (IOException e2) {
                LOG.error("Unable to send end call");
            }
        }
    }

    private void stopCurrentCallNotification() {
        try {
            TransactionBuilder builder = performInitialized("stop notification");
            getNotificationStrategy().stopCurrentNotification(builder);
            builder.queue(getQueue());
        } catch (IOException e) {
            LOG.error("Error stopping call notification");
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetCannedMessages(CannedMessagesSpec cannedMessagesSpec) {
        if (cannedMessagesSpec.type == 1) {
            try {
                TransactionBuilder builder = performInitialized("Set canned messages");
                int handle = 305419896;
                for (int i = 0; i < 16; i++) {
                    byte[] delete_command = {7, (byte) (handle & 255), (byte) ((65280 & handle) >> 8), (byte) ((16711680 & handle) >> 16), (byte) (((-16777216) & handle) >> 24)};
                    writeToChunked2021(builder, (short) 19, delete_command, false);
                    handle++;
                }
                int handle2 = 305419896;
                String[] strArr = cannedMessagesSpec.cannedMessages;
                int length = strArr.length;
                int i2 = 0;
                while (i2 < length) {
                    String cannedMessage = strArr[i2];
                    int length2 = cannedMessage.getBytes().length + 6;
                    ByteBuffer buf = ByteBuffer.allocate(length2);
                    buf.order(ByteOrder.LITTLE_ENDIAN);
                    buf.put((byte) 5);
                    buf.putInt(handle2);
                    buf.put(cannedMessage.getBytes());
                    buf.put((byte) 0);
                    writeToChunked2021(builder, (short) 19, buf.array(), false);
                    i2++;
                    handle2++;
                }
                builder.queue(getQueue());
            } catch (IOException ex) {
                LOG.error("Unable to set canned messages on Huami device", (Throwable) ex);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isTelephoneRinging() {
        return this.telephoneRinging;
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetMusicState(MusicStateSpec stateSpec) {
        if (getCoordinator().supportsMusicInfo() && this.mediaManager.onSetMusicState(stateSpec) && this.isMusicAppStarted) {
            sendMusicStateToDevice(null, this.mediaManager.getBufferMusicStateSpec());
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetMusicInfo(MusicSpec musicSpec) {
        if (getCoordinator().supportsMusicInfo() && this.mediaManager.onSetMusicInfo(musicSpec) && this.isMusicAppStarted) {
            sendMusicStateToDevice(this.mediaManager.getBufferMusicSpec(), this.mediaManager.getBufferMusicStateSpec());
        }
    }

    public void onMusicAppOpen() {
        LOG.info("Music app started");
        this.isMusicAppStarted = true;
        sendMusicStateDelayed();
    }

    public void onMusicAppClosed() {
        LOG.info("Music app terminated");
        this.isMusicAppStarted = false;
    }

    private void sendMusicStateDelayed() {
        Looper mainLooper = Looper.getMainLooper();
        new Handler(mainLooper).postDelayed(new Runnable() { // from class: id.icapps.savera.service.devices.huami.HuamiSupport$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                HuamiSupport.this.m619xa8aac38f();
            }
        }, 100L);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$sendMusicStateDelayed$0$id-icapps-savera-service-devices-huami-HuamiSupport */
    public /* synthetic */ void m619xa8aac38f() {
        this.mediaManager.refresh();
        sendMusicStateToDevice(this.mediaManager.getBufferMusicSpec(), this.mediaManager.getBufferMusicStateSpec());
        onSetPhoneVolume(this.mediaManager.getPhoneVolume());
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetPhoneVolume(float volume) {
        if (this.characteristicChunked == null) {
            return;
        }
        byte[] volumeCommand = {64, (byte) Math.round(volume)};
        try {
            TransactionBuilder builder = performInitialized("send volume");
            writeToChunked(builder, 3, volumeCommand);
            builder.queue(getQueue());
        } catch (IOException e) {
            LOG.error("Unable to send volume", (Throwable) e);
        }
        LOG.info("sendVolumeStateToDevice: {}", Float.valueOf(volume));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void sendMusicStateToDevice(MusicSpec musicSpec, MusicStateSpec musicStateSpec) {
        if (this.characteristicChunked == null || musicStateSpec == null) {
            return;
        }
        try {
            TransactionBuilder builder = performInitialized("send playback info");
            writeToChunked(builder, 3, encodeMusicState(getContext(), musicSpec, musicStateSpec, false));
            builder.queue(getQueue());
        } catch (IOException e) {
            LOG.error("Unable to send playback state");
        }
        LOG.info("sendMusicStateToDevice: {}, {}", musicSpec, musicStateSpec);
    }

    public static byte[] encodeMusicState(Context context, MusicSpec musicSpec, MusicStateSpec musicStateSpec, boolean includeVolume) {
        byte state;
        String artist = "";
        String album = "";
        String track = "";
        byte flags = 0;
        int length = 1;
        if (musicStateSpec != null) {
            length = 1 + 4;
            flags = (byte) (0 | 1);
        }
        if (includeVolume) {
            length++;
            flags = (byte) (flags | 64);
        }
        if (musicSpec != null) {
            artist = StringUtils.truncate(musicSpec.artist, 80);
            album = StringUtils.truncate(musicSpec.album, 80);
            track = StringUtils.truncate(musicSpec.track, 80);
            if (artist.getBytes().length > 0) {
                length += artist.getBytes().length + 1;
                flags = (byte) (flags | 2);
            }
            if (album.getBytes().length > 0) {
                length += album.getBytes().length + 1;
                flags = (byte) (flags | 4);
            }
            if (track.getBytes().length > 0) {
                length += track.getBytes().length + 1;
                flags = (byte) (flags | 8);
            }
            if (musicSpec.duration != 0) {
                length += 2;
                flags = (byte) (flags | 16);
            }
        }
        ByteBuffer buf = ByteBuffer.allocate(length);
        buf.order(ByteOrder.LITTLE_ENDIAN);
        buf.put(flags);
        if (musicStateSpec != null) {
            switch (musicStateSpec.state) {
                case 0:
                    state = 1;
                    break;
                default:
                    state = 0;
                    break;
            }
            buf.put(state);
            buf.put((byte) 0);
            buf.putShort((short) musicStateSpec.position);
        }
        if (musicSpec != null) {
            if (artist.getBytes().length > 0) {
                buf.put(artist.getBytes());
                buf.put((byte) 0);
            }
            if (album.getBytes().length > 0) {
                buf.put(album.getBytes());
                buf.put((byte) 0);
            }
            if (track.getBytes().length > 0) {
                buf.put(track.getBytes());
                buf.put((byte) 0);
            }
            if (musicSpec.duration != 0) {
                buf.putShort((short) musicSpec.duration);
            }
        }
        if (includeVolume) {
            buf.put((byte) MediaManager.getPhoneVolume(context));
        }
        return buf.array();
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onReset(int flags) {
        try {
            TransactionBuilder builder = performInitialized("Reset");
            if ((flags & 2) != 0) {
                sendFactoryReset(builder);
            } else {
                sendReboot(builder);
            }
            builder.queue(getQueue());
        } catch (IOException ex) {
            LOG.error("Unable to reset", (Throwable) ex);
        }
    }

    public HuamiSupport sendReboot(TransactionBuilder builder) {
        builder.write(getCharacteristic(HuamiService.UUID_CHARACTERISTIC_FIRMWARE), new byte[]{5});
        return this;
    }

    public HuamiSupport sendFactoryReset(TransactionBuilder builder) {
        writeToConfiguration(builder, HuamiService.COMMAND_FACTORY_RESET);
        return this;
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onHeartRateTest() {
        if (this.characteristicHRControlPoint == null) {
            return;
        }
        try {
            TransactionBuilder builder = performInitialized("HeartRateTest");
            enableNotifyHeartRateMeasurements(true, builder);
            builder.write(this.characteristicHRControlPoint, stopHeartMeasurementContinuous);
            builder.write(this.characteristicHRControlPoint, stopHeartMeasurementManual);
            builder.write(this.characteristicHRControlPoint, startHeartMeasurementManual);
            builder.queue(getQueue());
        } catch (IOException ex) {
            LOG.error("Unable to read heart rate from Huami device", (Throwable) ex);
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onEnableRealtimeHeartRateMeasurement(boolean enable) {
        if (this.characteristicHRControlPoint == null) {
            return;
        }
        try {
            TransactionBuilder builder = performInitialized("Enable realtime heart rate measurement");
            enableNotifyHeartRateMeasurements(enable, builder);
            if (enable) {
                builder.write(this.characteristicHRControlPoint, stopHeartMeasurementManual);
                builder.write(this.characteristicHRControlPoint, startHeartMeasurementContinuous);
            } else {
                builder.write(this.characteristicHRControlPoint, stopHeartMeasurementContinuous);
            }
            builder.queue(getQueue());
            enableRealtimeSamplesTimer(enable);
        } catch (IOException ex) {
            LOG.error("Unable to enable realtime heart rate measurement", (Throwable) ex);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void enableNotifyHeartRateMeasurements(boolean enable, TransactionBuilder builder) {
        BluetoothGattCharacteristic heartrateCharacteristic;
        if (this.heartRateNotifyEnabled != enable && (heartrateCharacteristic = getCharacteristic(GattCharacteristic.UUID_CHARACTERISTIC_HEART_RATE_MEASUREMENT)) != null) {
            builder.notify(heartrateCharacteristic, enable);
            this.heartRateNotifyEnabled = enable;
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onFindDevice(boolean start) {
        if (this.findDeviceLoopTimer != null) {
            this.findDeviceLoopTimer.cancel();
        }
        if (start) {
            int loopInterval = getFindDeviceInterval();
            LOG.info("Sending find device, interval: " + loopInterval);
            this.findDeviceLoopTimer = new Timer("Huami Find Loop Timer");
            this.findDeviceLoopTimer.scheduleAtFixedRate(new TimerTask() { // from class: id.icapps.savera.service.devices.huami.HuamiSupport.3
                @Override // java.util.TimerTask, java.lang.Runnable
                public void run() {
                    HuamiSupport.this.sendFindDeviceCommand(true);
                }
            }, loopInterval, loopInterval);
        }
        sendFindDeviceCommand(start);
    }

    protected int getFindDeviceInterval() {
        VibrationProfile findBand = HuamiCoordinator.getVibrationProfile(getDevice().getAddress(), HuamiVibrationPatternNotificationType.FIND_BAND, supportsDeviceDefaultVibrationProfiles());
        int findDeviceInterval = 0;
        if (findBand != null) {
            for (int len : findBand.getOnOffSequence()) {
                findDeviceInterval += len;
            }
            if (findBand.getRepeat() > 0) {
                findDeviceInterval *= findBand.getRepeat();
            }
            if (findDeviceInterval > 10000) {
                return 10000;
            }
            return findDeviceInterval;
        }
        return 10000;
    }

    protected void sendFindDeviceCommand(boolean start) {
        BluetoothGattCharacteristic characteristic = getCharacteristic(GattCharacteristic.UUID_CHARACTERISTIC_ALERT_LEVEL);
        try {
            TransactionBuilder builder = performInitialized("find huami");
            builder.write(characteristic, start ? new byte[]{3} : new byte[]{0});
            builder.queue(getQueue());
        } catch (IOException e) {
            LOG.error("error while sending find Huami device command", (Throwable) e);
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onFetchRecordedData(int dataTypes) {
        HuamiCoordinator coordinator = getCoordinator();
        if ((dataTypes & 1) != 0) {
            this.fetchOperationQueue.add(new FetchActivityOperation(this));
        }
        if ((dataTypes & 4) != 0 && coordinator.supportsActivityTracks()) {
            this.fetchOperationQueue.add(new FetchSportsSummaryOperation(this, 1));
        }
        if ((dataTypes & 16) != 0 && coordinator.supportsDebugLogs()) {
            this.fetchOperationQueue.add(new FetchDebugLogsOperation(this));
        }
        if ((dataTypes & 64) != 0 && coordinator.supportsStressMeasurement()) {
            this.fetchOperationQueue.add(new FetchStressAutoOperation(this));
            this.fetchOperationQueue.add(new FetchStressManualOperation(this));
        }
        if ((dataTypes & 256) != 0 && coordinator.supportsPai()) {
            this.fetchOperationQueue.add(new FetchPaiOperation(this));
        }
        if ((dataTypes & 32) != 0 && coordinator.supportsSpo2(this.gbDevice)) {
            this.fetchOperationQueue.add(new FetchSpo2NormalOperation(this));
        }
        if (ZeppOsCoordinator.experimentalFeatures(getDevice())) {
            if ((dataTypes & 128) != 0 && coordinator.supportsHeartRateStats()) {
                this.fetchOperationQueue.add(new FetchHeartRateManualOperation(this));
                this.fetchOperationQueue.add(new FetchHeartRateMaxOperation(this));
                this.fetchOperationQueue.add(new FetchHeartRateRestingOperation(this));
            }
            if ((dataTypes & 512) != 0 && coordinator.supportsSleepRespiratoryRate()) {
                this.fetchOperationQueue.add(new FetchSleepRespiratoryRateOperation(this));
            }
            if ((dataTypes & 8) != 0) {
                this.fetchOperationQueue.add(new FetchTemperatureOperation(this));
            }
        }
        if ((dataTypes & 1024) != 0) {
            this.fetchOperationQueue.add(new FetchStatisticsOperation(this));
        }
        AbstractFetchOperation nextOperation = this.fetchOperationQueue.poll();
        if (nextOperation != null) {
            try {
                nextOperation.perform();
            } catch (IOException e) {
                LOG.error("Unable to fetch recorded data", (Throwable) e);
            }
        }
    }

    public AbstractFetchOperation getNextFetchOperation() {
        return this.fetchOperationQueue.poll();
    }

    public LinkedList<AbstractFetchOperation> getFetchOperationQueue() {
        return this.fetchOperationQueue;
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onEnableRealtimeSteps(boolean enable) {
        try {
            TransactionBuilder builder = performInitialized(enable ? "Enabling realtime steps notifications" : "Disabling realtime steps notifications");
            if (enable) {
                builder.read(getCharacteristic(HuamiService.UUID_CHARACTERISTIC_7_REALTIME_STEPS));
            }
            builder.notify(getCharacteristic(HuamiService.UUID_CHARACTERISTIC_7_REALTIME_STEPS), enable);
            builder.queue(getQueue());
            enableRealtimeSamplesTimer(enable);
        } catch (IOException e) {
            LOG.error("Unable to change realtime steps notification to: " + enable, (Throwable) e);
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onInstallApp(Uri uri) {
        try {
            createUpdateFirmwareOperation(uri).perform();
        } catch (IOException ex) {
            C2505GB.toast(getContext(), "Firmware cannot be installed: " + ex.getMessage(), 1, 3, ex);
        }
    }

    private void vibrateOnce() {
        BluetoothGattCharacteristic characteristic = getCharacteristic(GattCharacteristic.UUID_CHARACTERISTIC_ALERT_LEVEL);
        try {
            TransactionBuilder builder = performInitialized("Vibrate once");
            builder.write(characteristic, new byte[]{3});
            builder.queue(getQueue());
        } catch (IOException e) {
            LOG.error("error while sending simple vibrate command", (Throwable) e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void processButtonAction() {
        if (currentButtonTimerActivationTime != currentButtonPressTime) {
            return;
        }
        switch (currentButtonActionId) {
            case 0:
                executeButtonAction("button_long_press_action_selection");
                break;
            case 1:
                executeButtonAction("button_single_press_action_selection");
                break;
            case 2:
                executeButtonAction("button_double_press_action_selection");
                break;
            case 3:
                executeButtonAction("button_triple_press_action_selection");
                break;
        }
        currentButtonActionId = 0;
        currentButtonPressCount = 0;
        currentButtonPressTime = System.currentTimeMillis();
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Code restructure failed: missing block: B:11:0x002f, code lost:
    
        if (r0.equals("BROADCAST") != false) goto L24;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private void executeButtonAction(java.lang.String r5) {
        /*
            r4 = this;
            id.icapps.savera.util.preferences.DevicePrefs r0 = r4.getDevicePrefs()
            java.lang.String r1 = "UNKNOWN"
            java.lang.String r0 = r0.getString(r5, r1)
            boolean r1 = r0.equals(r1)
            if (r1 == 0) goto L11
            return
        L11:
            id.icapps.savera.util.preferences.DevicePrefs r1 = r4.getDevicePrefs()
            java.lang.String r2 = "button_action_vibrate"
            r3 = 0
            boolean r1 = r1.getBoolean(r2, r3)
            if (r1 == 0) goto L21
            r4.vibrateOnce()
        L21:
            int r1 = r0.hashCode()
            switch(r1) {
                case -1615544339: goto L46;
                case -426286373: goto L3c;
                case -329988983: goto L32;
                case 1167718561: goto L29;
                default: goto L28;
            }
        L28:
            goto L50
        L29:
            java.lang.String r1 = "BROADCAST"
            boolean r1 = r0.equals(r1)
            if (r1 == 0) goto L28
            goto L51
        L32:
            java.lang.String r1 = "FITNESS_CONTROL_START"
            boolean r1 = r0.equals(r1)
            if (r1 == 0) goto L28
            r3 = 1
            goto L51
        L3c:
            java.lang.String r1 = "FITNESS_CONTROL_STOP"
            boolean r1 = r0.equals(r1)
            if (r1 == 0) goto L28
            r3 = 2
            goto L51
        L46:
            java.lang.String r1 = "FITNESS_CONTROL_TOGGLE"
            boolean r1 = r0.equals(r1)
            if (r1 == 0) goto L28
            r3 = 3
            goto L51
        L50:
            r3 = -1
        L51:
            switch(r3) {
                case 0: goto L70;
                case 1: goto L68;
                case 2: goto L60;
                case 3: goto L58;
                default: goto L54;
            }
        L54:
            r4.handleMediaButton(r0)
            goto L74
        L58:
            android.content.Context r1 = r4.getContext()
            id.icapps.savera.externalevents.opentracks.OpenTracksController.toggleRecording(r1)
            goto L74
        L60:
            android.content.Context r1 = r4.getContext()
            id.icapps.savera.externalevents.opentracks.OpenTracksController.stopRecording(r1)
            goto L74
        L68:
            android.content.Context r1 = r4.getContext()
            id.icapps.savera.externalevents.opentracks.OpenTracksController.startRecording(r1)
            goto L74
        L70:
            r4.sendSystemBroadcastWithButtonId()
        L74:
            return
        */
        throw new UnsupportedOperationException("Method not decompiled: id.icapps.savera.service.devices.huami.HuamiSupport.executeButtonAction(java.lang.String):void");
    }

    private void sendSystemBroadcastWithButtonId() {
        Prefs prefs = new Prefs(GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()));
        String requiredButtonPressMessage = prefs.getString(HuamiConst.PREF_BUTTON_ACTION_BROADCAST, getContext().getString(C1661R.string.mi2_prefs_button_press_broadcast_default_value));
        Intent in = new Intent();
        in.setAction(requiredButtonPressMessage);
        in.putExtra("button_id", currentButtonActionId);
        LOG.info("Sending " + requiredButtonPressMessage + " with button_id " + currentButtonActionId);
        getContext().getApplicationContext().sendBroadcast(in);
    }

    private void handleMediaButton(String mediaAction) {
        if (mediaAction.equals(HuamiConst.PREF_BUTTON_ACTION_SELECTION_OFF)) {
            return;
        }
        GBDeviceEventMusicControl deviceEventMusicControl = new GBDeviceEventMusicControl();
        deviceEventMusicControl.event = GBDeviceEventMusicControl.Event.valueOf(mediaAction);
        evaluateGBDeviceEvent(deviceEventMusicControl);
    }

    private void handleDeviceEvent(byte[] value) {
        boolean needsGps;
        ActivityKind activityKind;
        if (value == null || value.length == 0) {
            return;
        }
        GBDeviceEventCallControl callCmd = new GBDeviceEventCallControl();
        switch (value[0]) {
            case -2:
                LOG.info("got music control");
                GBDeviceEventMusicControl deviceEventMusicControl = new GBDeviceEventMusicControl();
                switch (value[1]) {
                    case -32:
                        onMusicAppOpen();
                        break;
                    case -31:
                        onMusicAppClosed();
                        break;
                    case 0:
                        deviceEventMusicControl.event = GBDeviceEventMusicControl.Event.PLAY;
                        break;
                    case 1:
                        deviceEventMusicControl.event = GBDeviceEventMusicControl.Event.PAUSE;
                        break;
                    case 3:
                        deviceEventMusicControl.event = GBDeviceEventMusicControl.Event.NEXT;
                        break;
                    case 4:
                        deviceEventMusicControl.event = GBDeviceEventMusicControl.Event.PREVIOUS;
                        break;
                    case 5:
                        deviceEventMusicControl.event = GBDeviceEventMusicControl.Event.VOLUMEUP;
                        break;
                    case 6:
                        deviceEventMusicControl.event = GBDeviceEventMusicControl.Event.VOLUMEDOWN;
                        break;
                    default:
                        LOG.info("unhandled music control event " + ((int) value[1]));
                        return;
                }
                evaluateGBDeviceEvent(deviceEventMusicControl);
                return;
            case -1:
            case 0:
            case 5:
            case 12:
            case 13:
            case 17:
            case 18:
            case 19:
            case 21:
            case 23:
            case 24:
            case 25:
            default:
                LOG.warn("unhandled event {}", String.format("0x%02x", Byte.valueOf(value[0])));
                return;
            case 1:
                LOG.info("Fell asleep");
                processDeviceEvent(1);
                return;
            case 2:
                LOG.info("Woke up");
                processDeviceEvent(2);
                return;
            case 3:
                LOG.info("Steps goal reached");
                return;
            case 4:
                LOG.info("button pressed");
                handleButtonEvent();
                return;
            case 6:
                LOG.info("non-wear start detected");
                processDeviceEvent(6);
                return;
            case 7:
                LOG.info("call rejected");
                callCmd.event = GBDeviceEventCallControl.Event.REJECT;
                evaluateGBDeviceEvent(callCmd);
                return;
            case 8:
                LOG.info("find phone started");
                acknowledgeFindPhone();
                this.findPhoneEvent.event = GBDeviceEventFindPhone.Event.START;
                evaluateGBDeviceEvent(this.findPhoneEvent);
                return;
            case 9:
                LOG.info("call ignored");
                callCmd.event = GBDeviceEventCallControl.Event.IGNORE;
                evaluateGBDeviceEvent(callCmd);
                return;
            case 10:
            case 26:
                LOG.info("An alarm was toggled or changed");
                TransactionBuilder builder = new TransactionBuilder("requestAlarms");
                requestAlarms(builder);
                builder.queue(getQueue());
                return;
            case 11:
                LOG.info("button long-pressed ");
                handleLongButtonEvent();
                return;
            case 14:
                LOG.info("Tick 30 min (?)");
                return;
            case 15:
                LOG.info("find phone stopped");
                this.findPhoneEvent.event = GBDeviceEventFindPhone.Event.STOP;
                evaluateGBDeviceEvent(this.findPhoneEvent);
                return;
            case 16:
                needsGps = value[1] == 1;
                LOG.info("silent mode = {}", Boolean.valueOf(needsGps));
                sendPhoneSilentMode(needsGps);
                evaluateGBDeviceEvent(new GBDeviceEventSilentMode(needsGps));
                return;
            case 20:
                HuamiWorkoutTrackActivityType activityType = HuamiWorkoutTrackActivityType.fromCode(value[3]);
                if (activityType == null) {
                    LOG.warn("Unknown workout activity type {}", String.format("0x%02x", Byte.valueOf(value[3])));
                    activityKind = ActivityKind.UNKNOWN;
                } else {
                    activityKind = activityType.toActivityKind();
                }
                needsGps = value[2] == 1;
                LOG.info("Workout starting on band: {}, needs gps = {}", activityType, Boolean.valueOf(needsGps));
                onWorkoutOpen(needsGps, activityKind);
                return;
            case 22:
                int mtu = ((value[2] & 255) << 8) | (value[1] & 255);
                LOG.info("device announced MTU of " + mtu);
                setMtu(mtu);
                return;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void onWorkoutOpen(boolean needsGps, ActivityKind activityKind) {
        this.workoutNeedsGps = needsGps;
        this.workoutActivityKind = activityKind;
        boolean sendGpsToBand = HuamiCoordinator.getWorkoutSendGpsToBand(getDevice().getAddress());
        if (this.workoutNeedsGps) {
            if (!sendGpsToBand) {
                sendPhoneGps(HuamiPhoneGpsStatus.DISABLED, null);
                return;
            }
            this.lastPhoneGpsSent = 0L;
            sendPhoneGps(HuamiPhoneGpsStatus.SEARCHING, null);
            GBLocationService.start(getContext(), getDevice(), GBLocationProviderType.GPS, 1000);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void onWorkoutStart() {
        boolean startOnPhone = HuamiCoordinator.getWorkoutStartOnPhone(getDevice().getAddress());
        if (this.workoutNeedsGps && startOnPhone) {
            LOG.info("Starting OpenTracks recording");
            OpenTracksController.startRecording(getContext(), this.workoutActivityKind);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void onWorkoutEnd() {
        boolean startOnPhone = HuamiCoordinator.getWorkoutStartOnPhone(getDevice().getAddress());
        GBLocationService.stop(getContext(), getDevice());
        if (startOnPhone) {
            LOG.info("Stopping OpenTracks recording");
            OpenTracksController.stopRecording(getContext());
        }
    }

    private void handleDeviceWorkoutEvent(byte[] value) {
        if (value == null || value.length == 0) {
            return;
        }
        switch (value[0]) {
            case 17:
                HuamiWorkoutStatus status = HuamiWorkoutStatus.fromCode(value[1]);
                LOG.info("Got workout status {}", status);
                switch (status) {
                    case Start:
                        onWorkoutStart();
                        return;
                    case End:
                        onWorkoutEnd();
                        return;
                    default:
                        LOG.warn("Unknown workout status {}", String.format("0x%02x", Byte.valueOf(value[1])));
                        return;
                }
            default:
                LOG.warn("Unhandled workout event {}", String.format("0x%02x", Byte.valueOf(value[0])));
                return;
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetGpsLocation(Location location) {
        boolean sendGpsToBand = HuamiCoordinator.getWorkoutSendGpsToBand(getDevice().getAddress());
        if (!sendGpsToBand) {
            LOG.warn("Sending GPS to band is disabled, ignoring location update");
            return;
        }
        boolean newGpsLock = System.currentTimeMillis() - this.lastPhoneGpsSent > DfuServiceInitiator.DEFAULT_SCAN_TIMEOUT;
        this.lastPhoneGpsSent = System.currentTimeMillis();
        HuamiPhoneGpsStatus status = newGpsLock ? HuamiPhoneGpsStatus.ACQUIRED : null;
        sendPhoneGps(status, location);
    }

    protected void sendPhoneGps(HuamiPhoneGpsStatus status, Location location) {
        if (this.characteristicChunked == null || location == null) {
            return;
        }
        byte[] locationBytes = encodePhoneGpsPayload(status, location);
        ByteBuffer buf = ByteBuffer.allocate(locationBytes.length + 1);
        buf.order(ByteOrder.LITTLE_ENDIAN);
        buf.put((byte) 6);
        buf.put(locationBytes);
        try {
            TransactionBuilder builder = performInitialized("send phone gps location");
            writeToChunked(builder, 6, buf.array());
            builder.queue(getQueue());
        } catch (IOException e) {
            LOG.error("Unable to send location", (Throwable) e);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public byte[] encodePhoneGpsPayload(HuamiPhoneGpsStatus status, Location location) {
        int flags = 0;
        int length = 4;
        if (status != null) {
            flags = 0 | 1;
            length = 4 + 1;
        }
        if (location != null) {
            flags |= 262144;
            length += 31;
        }
        ByteBuffer buf = ByteBuffer.allocate(length);
        buf.order(ByteOrder.LITTLE_ENDIAN);
        buf.putInt(flags);
        if (status != null) {
            buf.put(status.getCode());
        }
        if (location != null) {
            buf.putInt((int) (location.getLongitude() * 3000000.0d));
            buf.putInt((int) (location.getLatitude() * 3000000.0d));
            buf.putInt(((int) location.getSpeed()) * 10);
            buf.putInt((int) (location.getAltitude() * 100.0d));
            buf.putLong(location.getTime());
            buf.putInt(-1);
            buf.putShort((short) 0);
            buf.put((byte) 0);
        }
        return buf.array();
    }

    protected void requestMTU(int mtu) {
        new TransactionBuilder("requestMtu").requestMtu(mtu).queue(getQueue());
        this.mMTU = mtu;
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattCallback
    public void onMtuChanged(BluetoothGatt gatt, int mtu, int status) {
        super.onMtuChanged(gatt, mtu, status);
        LOG.info("MTU changed to {}", Integer.valueOf(mtu));
        setMtu(mtu);
    }

    protected void acknowledgeFindPhone() {
        try {
            TransactionBuilder builder = performInitialized("acknowledge find phone");
            writeToConfiguration(builder, AmazfitBipService.COMMAND_ACK_FIND_PHONE_IN_PROGRESS);
            builder.queue(getQueue());
        } catch (Exception ex) {
            LOG.error("Error while ending acknowledge find phone", (Throwable) ex);
        }
    }

    private void sendPhoneSilentMode(TransactionBuilder builder) {
        boolean silentMode = SilentMode.isPhoneInSilenceMode(getDevice().getAddress());
        sendPhoneSilentMode(builder, silentMode);
    }

    private void sendPhoneSilentMode(boolean enabled) {
        try {
            TransactionBuilder builder = performInitialized("send phone silent mode");
            sendPhoneSilentMode(builder, enabled);
            builder.queue(getQueue());
        } catch (Exception ex) {
            LOG.error("Error while sending phone silent mode", (Throwable) ex);
        }
    }

    private void sendPhoneSilentMode(TransactionBuilder transactionBuilder, boolean z) {
        writeToConfiguration(transactionBuilder, new byte[]{HuamiService.ENDPOINT_DISPLAY, 25, 0, z ? (byte) 1 : (byte) 0});
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void processDeviceEvent(int deviceEvent) {
        GBDeviceEvent event;
        LOG.debug("Handling device event: " + deviceEvent);
        switch (deviceEvent) {
            case 1:
                event = new GBDeviceEventSleepStateDetection();
                ((GBDeviceEventSleepStateDetection) event).sleepState = SleepState.ASLEEP;
                break;
            case 2:
                event = new GBDeviceEventSleepStateDetection();
                ((GBDeviceEventSleepStateDetection) event).sleepState = SleepState.AWAKE;
                break;
            case 6:
                event = new GBDeviceEventWearState();
                ((GBDeviceEventWearState) event).wearingState = WearingState.NOT_WEARING;
                break;
            default:
                LOG.warn("Unhandled device event {}", Integer.valueOf(deviceEvent));
                return;
        }
        evaluateGBDeviceEvent(event);
    }

    private void handleLongButtonEvent() {
        Prefs prefs = new Prefs(GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()));
        if (!prefs.getBoolean(HuamiConst.PREF_BUTTON_ACTION_ENABLE, false)) {
            return;
        }
        currentButtonActionId = 0;
        currentButtonPressTime = System.currentTimeMillis();
        currentButtonTimerActivationTime = currentButtonPressTime;
        processButtonAction();
    }

    private void handleButtonEvent() {
        Prefs prefs = new Prefs(GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()));
        if (!prefs.getBoolean(HuamiConst.PREF_BUTTON_ACTION_ENABLE, false)) {
            return;
        }
        int buttonPressMaxDelay = prefs.getInt(HuamiConst.PREF_BUTTON_ACTION_PRESS_MAX_INTERVAL, ActivityUser.defaultUserCaloriesBurntGoal);
        int requiredButtonPressCount = prefs.getInt(HuamiConst.PREF_BUTTON_ACTION_PRESS_COUNT, 0);
        if (requiredButtonPressCount > 0) {
            long timeSinceLastPress = System.currentTimeMillis() - currentButtonPressTime;
            if (currentButtonPressTime == 0 || timeSinceLastPress < buttonPressMaxDelay) {
                currentButtonPressCount++;
            } else {
                currentButtonPressCount = 1;
                currentButtonActionId = 0;
            }
            if (this.buttonActionTimer != null) {
                this.buttonActionTimer.cancel();
            }
            currentButtonPressTime = System.currentTimeMillis();
            if (currentButtonPressCount == requiredButtonPressCount) {
                currentButtonTimerActivationTime = currentButtonPressTime;
                LOG.info("Activating button timer");
                this.buttonActionTimer = new Timer("Huami Button Action Timer");
                this.buttonActionTimer.scheduleAtFixedRate(new TimerTask() { // from class: id.icapps.savera.service.devices.huami.HuamiSupport.4
                    @Override // java.util.TimerTask, java.lang.Runnable
                    public void run() {
                        HuamiSupport.this.processButtonAction();
                        HuamiSupport.this.buttonActionTimer.cancel();
                    }
                }, buttonPressMaxDelay, buttonPressMaxDelay);
                currentButtonActionId++;
                currentButtonPressCount = 0;
            }
        }
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
        if (super.onCharacteristicChanged(gatt, characteristic)) {
            return true;
        }
        UUID characteristicUUID = characteristic.getUuid();
        if (HuamiService.UUID_CHARACTERISTIC_6_BATTERY_INFO.equals(characteristicUUID)) {
            handleBatteryInfo(characteristic.getValue(), 0);
            return true;
        }
        if (MiBandService.UUID_CHARACTERISTIC_REALTIME_STEPS.equals(characteristicUUID)) {
            handleRealtimeSteps(characteristic.getValue());
            return true;
        }
        if (GattCharacteristic.UUID_CHARACTERISTIC_HEART_RATE_MEASUREMENT.equals(characteristicUUID)) {
            handleHeartrate(characteristic.getValue());
            return true;
        }
        if (HuamiService.UUID_CHARACTERISTIC_AUTH.equals(characteristicUUID)) {
            LOG.info("AUTHENTICATION?? " + characteristicUUID);
            logMessageContent(characteristic.getValue());
            return true;
        }
        if (HuamiService.UUID_CHARACTERISTIC_DEVICEEVENT.equals(characteristicUUID)) {
            handleDeviceEvent(characteristic.getValue());
            return true;
        }
        if (HuamiService.UUID_CHARACTERISTIC_WORKOUT.equals(characteristicUUID)) {
            handleDeviceWorkoutEvent(characteristic.getValue());
            return true;
        }
        if (HuamiService.UUID_CHARACTERISTIC_7_REALTIME_STEPS.equals(characteristicUUID)) {
            handleRealtimeSteps(characteristic.getValue());
            return true;
        }
        if (HuamiService.UUID_CHARACTERISTIC_3_CONFIGURATION.equals(characteristicUUID)) {
            handleConfigurationInfo(characteristic.getValue());
            return true;
        }
        if (HuamiService.UUID_CHARACTERISTIC_CHUNKEDTRANSFER_2021_READ.equals(characteristicUUID)) {
            handleChunked(characteristic.getValue());
            return true;
        }
        if (HuamiService.UUID_CHARACTERISTIC_RAW_SENSOR_DATA.equals(characteristicUUID)) {
            handleRawSensorData(characteristic.getValue());
            return true;
        }
        LOG.info("Unhandled characteristic changed: " + characteristicUUID);
        logMessageContent(characteristic.getValue());
        return false;
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicRead(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, int status) {
        if (super.onCharacteristicRead(gatt, characteristic, status)) {
            return true;
        }
        UUID characteristicUUID = characteristic.getUuid();
        if (GattCharacteristic.UUID_CHARACTERISTIC_DEVICE_NAME.equals(characteristicUUID)) {
            handleDeviceName(characteristic.getValue(), status);
            return true;
        }
        if (HuamiService.UUID_CHARACTERISTIC_6_BATTERY_INFO.equals(characteristicUUID)) {
            handleBatteryInfo(characteristic.getValue(), status);
            return true;
        }
        if (GattCharacteristic.UUID_CHARACTERISTIC_HEART_RATE_MEASUREMENT.equals(characteristicUUID)) {
            logHeartrate(characteristic.getValue(), status);
            return true;
        }
        if (HuamiService.UUID_CHARACTERISTIC_7_REALTIME_STEPS.equals(characteristicUUID)) {
            handleRealtimeSteps(characteristic.getValue());
            return true;
        }
        if (HuamiService.UUID_CHARACTERISTIC_DEVICEEVENT.equals(characteristicUUID)) {
            handleDeviceEvent(characteristic.getValue());
            return true;
        }
        if (HuamiService.UUID_CHARACTERISTIC_WORKOUT.equals(characteristicUUID)) {
            handleDeviceWorkoutEvent(characteristic.getValue());
            return true;
        }
        LOG.info("Unhandled characteristic read: " + characteristicUUID);
        logMessageContent(characteristic.getValue());
        return false;
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicWrite(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, int status) {
        UUID characteristicUUID = characteristic.getUuid();
        if (HuamiService.UUID_CHARACTERISTIC_AUTH.equals(characteristicUUID)) {
            LOG.info("KEY AES SEND");
            logMessageContent(characteristic.getValue());
            return true;
        }
        return false;
    }

    public void logHeartrate(byte[] value, int status) {
        if (status == 0 && value != null) {
            LOG.info("Got heartrate:");
            if (value.length == 2 && value[0] == 0) {
                int hrValue = value[1] & 255;
                C2505GB.toast(getContext(), "Heart Rate measured: " + hrValue, 1, 1);
                return;
            }
            return;
        }
        logMessageContent(value);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void handleHeartrate(byte[] value) {
        if (value.length == 2 && value[0] == 0) {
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

    /* JADX INFO: Access modifiers changed from: protected */
    public void handleRealtimeSteps(byte[] value) {
        if (value == null) {
            LOG.error("realtime steps: value is null");
            return;
        }
        if (value.length == 13) {
            byte[] stepsValue = {value[1], value[2]};
            int steps = BLETypeConversions.toUint16(stepsValue);
            if (LOG.isDebugEnabled()) {
                LOG.debug("realtime steps: " + steps);
            }
            getRealtimeSamplesSupport().setSteps(steps);
            return;
        }
        LOG.warn("Unrecognized realtime steps value: " + Logging.formatBytes(value));
    }

    private void handleConfigurationInfo(byte[] value) {
        if (value == null || value.length < 4) {
            return;
        }
        if (value[0] == 16 && value[2] == 1) {
            if (value[1] == 14) {
                String gpsVersion = new String(value, 3, value.length - 3);
                LOG.info("got gps version = " + gpsVersion);
                this.gbDevice.setFirmwareVersion2(gpsVersion);
                return;
            } else if (value[1] == 13) {
                LOG.info("got alarms from watch");
                decodeAndUpdateAlarmStatus(value, false);
                return;
            } else {
                LOG.warn("got configuration info we do not handle yet " + C2505GB.hexdump(value, 3, -1));
                return;
            }
        }
        if (value[0] != Byte.MIN_VALUE || value[1] != 1) {
            LOG.warn("unknown response got from configuration request " + C2505GB.hexdump(value, 0, -1));
            return;
        }
        boolean done = false;
        if (value[2] == 0 || value[2] == -64) {
            this.reassemblyBuffer = new byte[value.length - 8];
            this.reassemblyType = value[4];
            System.arraycopy(value, 8, this.reassemblyBuffer, 0, this.reassemblyBuffer.length);
            if (value[2] == -64) {
                done = true;
            }
        } else if (this.reassemblyBuffer != null && (value[2] == 64 || value[2] == Byte.MIN_VALUE)) {
            byte[] payload = new byte[value.length - 4];
            System.arraycopy(value, 4, payload, 0, payload.length);
            this.reassemblyBuffer = ArrayUtils.addAll(this.reassemblyBuffer, payload);
            if (value[2] == Byte.MIN_VALUE) {
                done = true;
            }
        }
        if (!done) {
            LOG.info("got chunk of configuration data for {}", String.format("0x%02x", Byte.valueOf(this.reassemblyType)));
            return;
        }
        LOG.info("got full/reassembled configuration data");
        switch (this.reassemblyType) {
            case 1:
                decodeAndUpdateAlarmStatus(this.reassemblyBuffer, true);
                break;
            case 17:
                LOG.warn("got workout activity types, not handled");
                logMessageContent(this.reassemblyBuffer);
                break;
            default:
                LOG.warn("got unknown chunked configuration response for {}, not handled", String.format("0x%02x", Byte.valueOf(this.reassemblyType)));
                break;
        }
        this.reassemblyBuffer = null;
    }

    private void handleChunked(byte[] value) {
        switch (value[0]) {
            case 3:
                if (this.huami2021ChunkedDecoder != null) {
                    boolean needsAck = this.huami2021ChunkedDecoder.decode(value);
                    if (needsAck) {
                        sendChunkedAck();
                        return;
                    }
                    return;
                }
                LOG.warn("Got chunked payload, but decoder is null");
                return;
            case 4:
                byte handle = value[2];
                byte count = value[4];
                LOG.info("Got chunked ack, handle={}, count={}", Byte.valueOf(handle), Byte.valueOf(count));
                return;
            default:
                LOG.warn("Unhandled chunked payload of type {}", Byte.valueOf(value[0]));
                return;
        }
    }

    public void sendChunkedAck() {
        if (this.characteristicChunked2021Read == null) {
            LOG.error("Chunked read characteristic is null, can't send ack");
            return;
        }
        byte handle = this.huami2021ChunkedDecoder.getLastHandle();
        byte count = this.huami2021ChunkedDecoder.getLastCount();
        try {
            TransactionBuilder builder = createTransactionBuilder("send chunked ack");
            builder.write(this.characteristicChunked2021Read, new byte[]{4, 0, handle, 1, count});
            builder.queue(getQueue());
        } catch (Exception e) {
            LOG.error("Failed to send chunked ack", (Throwable) e);
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    private void decodeAndUpdateAlarmStatus(byte[] response, boolean withTimes) {
        int i;
        byte enable_flag;
        int offset;
        byte[] bArr = response;
        List<id.icapps.savera.entities.Alarm> alarms = DBHelper.getAlarms(this.gbDevice);
        int maxAlarms = 10;
        boolean[] alarmsInUse = new boolean[10];
        boolean[] alarmsEnabled = new boolean[10];
        byte[] bArr2 = new byte[10];
        byte[] bArr3 = new byte[10];
        byte[] bArr4 = new byte[10];
        int i2 = 1;
        if (withTimes) {
            i = (bArr.length - 1) / 4;
            enable_flag = Byte.MIN_VALUE;
        } else {
            i = bArr[8];
            enable_flag = 16;
        }
        int i3 = 0;
        while (i3 < i) {
            if (withTimes) {
                offset = (i3 * 4) + i2;
            } else {
                offset = i3 + 9;
            }
            char c = bArr[offset];
            int index = c & 15;
            if (index >= maxAlarms) {
                C2505GB.toast("Unexpected alarm index from device, ignoring: " + index, 0, 3);
                return;
            }
            int maxAlarms2 = maxAlarms;
            alarmsInUse[index] = true;
            boolean enabled = (c & enable_flag) == enable_flag;
            alarmsEnabled[index] = enabled;
            if (withTimes) {
                bArr3[index] = bArr[offset + 1];
                bArr2[index] = bArr[offset + 2];
                bArr4[index] = bArr[offset + 3];
            }
            LOG.info("alarm " + index + " is enabled:" + enabled);
            i3++;
            bArr = response;
            maxAlarms = maxAlarms2;
            i2 = 1;
        }
        for (id.icapps.savera.entities.Alarm alarm : alarms) {
            int pos = alarm.getPosition();
            boolean enabled2 = alarmsEnabled[pos];
            boolean unused = !alarmsInUse[pos];
            if (alarm.getEnabled() != enabled2 || alarm.getUnused() != unused || (withTimes && !unused && (alarm.getHour() != bArr3[pos] || alarm.getMinute() != bArr2[pos] || alarm.getRepetition() != bArr4[pos]))) {
                LOG.info("updating alarm index " + pos + " unused=" + unused + ", enabled=" + enabled2);
                alarm.setEnabled(enabled2);
                alarm.setUnused(unused);
                if (withTimes && !unused) {
                    alarm.setHour(bArr3[pos]);
                    alarm.setMinute(bArr2[pos]);
                    alarm.setRepetition(bArr4[pos]);
                }
                DBHelper.store(alarm);
                Intent intent = new Intent(DeviceService.ACTION_SAVE_ALARMS);
                LocalBroadcastManager.getInstance(getContext()).sendBroadcast(intent);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void enableRealtimeSamplesTimer(boolean enable) {
        if (enable) {
            getRealtimeSamplesSupport().start();
        } else if (this.realtimeSamplesSupport != null) {
            this.realtimeSamplesSupport.stop();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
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
            this.realtimeSamplesSupport = new RealtimeSamplesSupport(1000L, 1000L) { // from class: id.icapps.savera.service.devices.huami.HuamiSupport.5
                @Override // id.icapps.savera.service.devices.miband.RealtimeSamplesSupport
                public void doCurrentSample() {
                    try {
                        DBHandler handler = GBApplication.acquireDB();
                        try {
                            DaoSession session = handler.getDaoSession();
                            Device device = DBHelper.getDevice(HuamiSupport.this.gbDevice, session);
                            User user = DBHelper.getUser(session);
                            int ts = (int) (System.currentTimeMillis() / 1000);
                            MiBand2SampleProvider provider = new MiBand2SampleProvider(HuamiSupport.this.gbDevice, session);
                            MiBandActivitySample sample = HuamiSupport.this.createActivitySample(device, user, ts, provider);
                            sample.setHeartRate(getHeartrateBpm());
                            HuamiSupport.this.sleepAsAndroidSender.onHrChanged(sample.getHeartRate(), 0L);
                            sample.setRawIntensity(-1);
                            sample.setRawKind(1);
                            provider.addGBActivitySample(sample);
                            sample.setSteps(getSteps());
                            if (HuamiSupport.LOG.isDebugEnabled()) {
                                HuamiSupport.LOG.debug("realtime sample: " + sample);
                            }
                            Intent intent = new Intent(DeviceService.ACTION_REALTIME_SAMPLES).putExtra(GBDevice.EXTRA_DEVICE, HuamiSupport.this.getDevice()).putExtra(DeviceService.EXTRA_REALTIME_SAMPLE, sample);
                            LocalBroadcastManager.getInstance(HuamiSupport.this.getContext()).sendBroadcast(intent);
                            if (handler != null) {
                                handler.close();
                            }
                        } finally {
                        }
                    } catch (Exception e) {
                        HuamiSupport.LOG.warn("Unable to acquire db for saving realtime samples", (Throwable) e);
                    }
                }
            };
        }
        return this.realtimeSamplesSupport;
    }

    private void handleDeviceName(byte[] value, int status) {
    }

    protected void queueAlarm(Alarm alarm, TransactionBuilder builder) {
        DeviceCoordinator coordinator = this.gbDevice.getDeviceCoordinator();
        Calendar calendar = AlarmUtils.toCalendar(alarm);
        int actionMask = 0;
        int daysMask = 0;
        if (alarm.getEnabled() && !alarm.getUnused()) {
            actionMask = 128;
            if (coordinator.supportsAlarmSnoozing() && !alarm.getSnooze()) {
                actionMask = 128 | 64;
            }
        }
        if (!alarm.getUnused()) {
            daysMask = alarm.getRepetition();
            if (!alarm.isRepetitive()) {
                daysMask = 128;
            }
        }
        byte[] alarmMessage = {2, (byte) (alarm.getPosition() | actionMask), (byte) calendar.get(11), (byte) calendar.get(12), (byte) daysMask};
        writeToConfiguration(builder, alarmMessage);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void handleDeviceInfo(DeviceInfo info) {
        LOG.warn("Device info: " + info);
        this.versionCmd.hwVersion = info.getHardwareRevision();
        this.versionCmd.fwVersion = info.getFirmwareRevision();
        if (this.versionCmd.fwVersion == null) {
            this.versionCmd.fwVersion = info.getSoftwareRevision();
        }
        if (this.versionCmd.fwVersion != null && this.versionCmd.fwVersion.length() > 0 && this.versionCmd.fwVersion.charAt(0) == 'V') {
            this.versionCmd.fwVersion = this.versionCmd.fwVersion.substring(1);
        }
        handleGBDeviceEvent(this.versionCmd);
    }

    private void handleBatteryInfo(byte[] value, int status) {
        if (status == 0) {
            HuamiBatteryInfo info = new HuamiBatteryInfo(value);
            handleGBDeviceEvent(info.toDeviceEvent());
        }
    }

    protected HuamiSupport sendCalendarEvents(TransactionBuilder builder) {
        if (this.characteristicChunked == null) {
            sendCalendarEventsAsAlarms(builder);
        } else {
            sendCalendarEventsAsReminders(builder);
        }
        return this;
    }

    private HuamiSupport sendCalendarEventsAsAlarms(TransactionBuilder builder) {
        DeviceCoordinator coordinator = this.gbDevice.getDeviceCoordinator();
        Prefs prefs = new Prefs(GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()));
        int maxAlarms = coordinator.getAlarmSlotCount(this.gbDevice);
        int availableSlots = Math.min(prefs.getInt(DeviceSettingsPreferenceConst.PREF_RESERVER_ALARMS_CALENDAR, 0), maxAlarms);
        if (availableSlots <= 0) {
            return this;
        }
        CalendarManager upcomingEvents = new CalendarManager(getContext(), getDevice().getAddress());
        List<CalendarEvent> mEvents = upcomingEvents.getCalendarEventList();
        int iteration = 0;
        for (CalendarEvent mEvt : mEvents) {
            if (!mEvt.isAllDay()) {
                if (iteration >= availableSlots) {
                    break;
                }
                int slotToUse = 2 - iteration;
                Calendar calendar = Calendar.getInstance();
                calendar.setTimeInMillis(mEvt.getBegin());
                Alarm alarm = AlarmUtils.createSingleShot(slotToUse, false, true, calendar);
                queueAlarm(alarm, builder);
                iteration++;
            }
        }
        return this;
    }

    private HuamiSupport sendCalendarEventsAsReminders(TransactionBuilder builder) {
        byte[] title;
        int i = 0;
        boolean syncCalendar = GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()).getBoolean(DeviceSettingsPreferenceConst.PREF_SYNC_CALENDAR, false);
        if (!syncCalendar) {
            return this;
        }
        DeviceCoordinator coordinator = this.gbDevice.getDeviceCoordinator();
        int availableSlots = GBApplication.getDevicePrefs(this.gbDevice).getReservedReminderCalendarSlots();
        CalendarManager upcomingEvents = new CalendarManager(getContext(), getDevice().getAddress());
        List<CalendarEvent> calendarEvents = upcomingEvents.getCalendarEventList();
        Calendar calendar = Calendar.getInstance();
        int iteration = 0;
        for (CalendarEvent calendarEvent : calendarEvents) {
            if (!calendarEvent.isAllDay()) {
                if (iteration >= availableSlots) {
                    break;
                }
                calendar.setTimeInMillis(calendarEvent.getBegin());
                if (calendarEvent.getTitle() != null) {
                    title = calendarEvent.getTitle().getBytes();
                } else {
                    title = new byte[i];
                }
                int length = title.length + 19 + 1;
                ByteBuffer buf = ByteBuffer.allocate(length);
                buf.order(ByteOrder.LITTLE_ENDIAN);
                buf.put((byte) 11);
                buf.put((byte) iteration);
                buf.putInt(13);
                calendar.setTimeInMillis(calendarEvent.getBegin());
                buf.put(BLETypeConversions.shortCalendarToRawBytes(calendar));
                calendar.setTimeInMillis(calendarEvent.getEnd());
                buf.put(BLETypeConversions.shortCalendarToRawBytes(calendar));
                buf.put((byte) 0);
                buf.put(title);
                buf.put((byte) 0);
                writeToChunked(builder, 2, buf.array());
                iteration++;
                syncCalendar = syncCalendar;
                coordinator = coordinator;
                i = 0;
            }
        }
        while (iteration < availableSlots) {
            ByteBuffer buf2 = ByteBuffer.allocate(20);
            buf2.order(ByteOrder.LITTLE_ENDIAN);
            buf2.put((byte) 11);
            buf2.put((byte) iteration);
            buf2.putInt(8);
            buf2.put(new byte[14]);
            writeToChunked(builder, 2, buf2.array());
            iteration++;
        }
        return this;
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSendConfiguration(String config) {
        char c;
        try {
            TransactionBuilder builder = performInitialized("Sending configuration for option: " + config);
            switch (config.hashCode()) {
                case -2051748129:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB)) {
                        c = 24;
                        break;
                    }
                    c = 65535;
                    break;
                case -2048858662:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_HEARTRATE_STRESS_MONITORING)) {
                        c = 'V';
                        break;
                    }
                    c = 65535;
                    break;
                case -2044993353:
                    if (config.equals(HuamiConst.PREF_HUAMI_VIBRATION_TRY_SCHEDULE)) {
                        c = 'Q';
                        break;
                    }
                    c = 65535;
                    break;
                case -2027574035:
                    if (config.equals(HuamiConst.PREF_SHORTCUTS)) {
                        c = 11;
                        break;
                    }
                    c = 65535;
                    break;
                case -1920276955:
                    if (config.equals(HuamiConst.PREF_HUAMI_VIBRATION_PROFILE_INCOMING_CALL)) {
                        c = '5';
                        break;
                    }
                    c = 65535;
                    break;
                case -1822958588:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_HEARTRATE_ALERT_LOW_THRESHOLD)) {
                        c = 'U';
                        break;
                    }
                    c = 65535;
                    break;
                case -1819858017:
                    if (config.equals(HuamiConst.PREF_HUAMI_VIBRATION_PROFILE_ALARM)) {
                        c = '8';
                        break;
                    }
                    c = 65535;
                    break;
                case -1695397110:
                    if (config.equals(HuamiConst.PREF_SHORTCUTS_SORTABLE)) {
                        c = '\f';
                        break;
                    }
                    c = 65535;
                    break;
                case -1668246834:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_DISPLAY_ON_LIFT_SENSITIVITY)) {
                        c = 5;
                        break;
                    }
                    c = 65535;
                    break;
                case -1639438243:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_INACTIVITY_DND)) {
                        c = ' ';
                        break;
                    }
                    c = 65535;
                    break;
                case -1639437282:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_INACTIVITY_END)) {
                        c = 31;
                        break;
                    }
                    c = 65535;
                    break;
                case -1613589672:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_LANGUAGE)) {
                        c = '*';
                        break;
                    }
                    c = 65535;
                    break;
                case -1601435197:
                    if (config.equals(HuamiConst.PREF_HUAMI_VIBRATION_COUNT_EVENT_REMINDER)) {
                        c = 'D';
                        break;
                    }
                    c = 65535;
                    break;
                case -1579887104:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_INACTIVITY_DND_START)) {
                        c = '!';
                        break;
                    }
                    c = 65535;
                    break;
                case -1475982845:
                    if (config.equals(HuamiConst.PREF_DISPLAY_ITEMS)) {
                        c = '\t';
                        break;
                    }
                    c = 65535;
                    break;
                case -1413502774:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_DISCONNECT_NOTIFICATION_END)) {
                        c = '\b';
                        break;
                    }
                    c = 65535;
                    break;
                case -1389256736:
                    if (config.equals(HuamiConst.PREF_HUAMI_VIBRATION_TRY_INCOMING_SMS)) {
                        c = 'J';
                        break;
                    }
                    c = 65535;
                    break;
                case -1382035870:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_BT_CONNECTED_ADVERTISEMENT)) {
                        c = CoreConstants.COMMA_CHAR;
                        break;
                    }
                    c = 65535;
                    break;
                case -1342625982:
                    if (config.equals(HuamiConst.PREF_HUAMI_VIBRATION_TRY_IDLE_ALERTS)) {
                        c = 'M';
                        break;
                    }
                    c = 65535;
                    break;
                case -1336141777:
                    if (config.equals(HuamiConst.PREF_HUAMI_VIBRATION_COUNT_FIND_BAND)) {
                        c = 'E';
                        break;
                    }
                    c = 65535;
                    break;
                case -1334601915:
                    if (config.equals(HuamiConst.PREF_HUAMI_VIBRATION_PROFILE_TODO_LIST)) {
                        c = Typography.less;
                        break;
                    }
                    c = 65535;
                    break;
                case -1293726387:
                    if (config.equals(MiBandConst.PREF_NIGHT_MODE_START)) {
                        c = 22;
                        break;
                    }
                    c = 65535;
                    break;
                case -1230286312:
                    if (config.equals(ActivityUser.PREF_USER_GOAL_STANDING_TIME_HOURS)) {
                        c = 19;
                        break;
                    }
                    c = 65535;
                    break;
                case -1195476231:
                    if (config.equals(HuamiConst.PREF_EXPOSE_HR_THIRDPARTY)) {
                        c = '+';
                        break;
                    }
                    c = 65535;
                    break;
                case -1153391471:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_DISCONNECT_NOTIFICATION_START)) {
                        c = 7;
                        break;
                    }
                    c = 65535;
                    break;
                case -1136807191:
                    if (config.equals(HuamiConst.PREF_HUAMI_VIBRATION_PROFILE_EVENT_REMINDER)) {
                        c = CoreConstants.COLON_CHAR;
                        break;
                    }
                    c = 65535;
                    break;
                case -1121936374:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_DISPLAY_ON_LIFT_END)) {
                        c = 4;
                        break;
                    }
                    c = 65535;
                    break;
                case -1093795177:
                    if (config.equals(HuamiConst.PREF_HUAMI_VIBRATION_TRY_EVENT_REMINDER)) {
                        c = 'N';
                        break;
                    }
                    c = 65535;
                    break;
                case -990251883:
                    if (config.equals(HuamiConst.PREF_HUAMI_VIBRATION_TRY_APP_ALERTS)) {
                        c = 'H';
                        break;
                    }
                    c = 65535;
                    break;
                case -971703746:
                    if (config.equals(ActivityUser.PREF_USER_HEIGHT_CM)) {
                        c = '2';
                        break;
                    }
                    c = 65535;
                    break;
                case -896509628:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_SOUNDS)) {
                        c = '.';
                        break;
                    }
                    c = 65535;
                    break;
                case -820369390:
                    if (config.equals(SettingsActivity.PREF_MEASUREMENT_SYSTEM)) {
                        c = Typography.amp;
                        break;
                    }
                    c = 65535;
                    break;
                case -817028265:
                    if (config.equals(MiBandConst.PREF_MI2_ROTATE_WRIST_TO_SWITCH_INFO)) {
                        c = 14;
                        break;
                    }
                    c = 65535;
                    break;
                case -729419749:
                    if (config.equals(ActivityUser.PREF_USER_GOAL_WEIGHT_KG)) {
                        c = 18;
                        break;
                    }
                    c = 65535;
                    break;
                case -601793174:
                    if (config.equals(MiBandConst.PREF_NIGHT_MODE)) {
                        c = 21;
                        break;
                    }
                    c = 65535;
                    break;
                case -347832353:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_HEARTRATE_ACTIVITY_MONITORING)) {
                        c = 'R';
                        break;
                    }
                    c = 65535;
                    break;
                case -312495401:
                    if (config.equals(HuamiConst.PREF_HUAMI_VIBRATION_TRY_TODO_LIST)) {
                        c = 'P';
                        break;
                    }
                    c = 65535;
                    break;
                case -284098693:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_END)) {
                        c = 26;
                        break;
                    }
                    c = 65535;
                    break;
                case -200689437:
                    if (config.equals(HuamiConst.PREF_HUAMI_VIBRATION_COUNT_SCHEDULE)) {
                        c = 'G';
                        break;
                    }
                    c = 65535;
                    break;
                case -130955311:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_DISPLAY_ON_LIFT_START)) {
                        c = 3;
                        break;
                    }
                    c = 65535;
                    break;
                case -117774153:
                    if (config.equals(HuamiConst.PREF_HUAMI_VIBRATION_TRY_INCOMING_CALL)) {
                        c = 'I';
                        break;
                    }
                    c = 65535;
                    break;
                case -61999387:
                    if (config.equals(HuamiConst.PREF_HUAMI_VIBRATION_PROFILE_GOAL_NOTIFICATION)) {
                        c = '7';
                        break;
                    }
                    c = 65535;
                    break;
                case -39475152:
                    if (config.equals(HuamiConst.PREF_HUAMI_VIBRATION_PROFILE_IDLE_ALERTS)) {
                        c = '9';
                        break;
                    }
                    c = 65535;
                    break;
                case 10031854:
                    if (config.equals(MiBandConst.PREF_MI2_DATEFORMAT)) {
                        c = 0;
                        break;
                    }
                    c = 65535;
                    break;
                case 137187462:
                    if (config.equals(MiBandConst.PREF_NIGHT_MODE_END)) {
                        c = 23;
                        break;
                    }
                    c = 65535;
                    break;
                case 233877504:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_USER_FITNESS_GOAL_NOTIFICATION)) {
                        c = 1;
                        break;
                    }
                    c = 65535;
                    break;
                case 305136394:
                    if (config.equals("fitness_goal")) {
                        c = 15;
                        break;
                    }
                    c = 65535;
                    break;
                case 353713330:
                    if (config.equals(HuamiConst.PREF_HUAMI_VIBRATION_PROFILE_INCOMING_SMS)) {
                        c = '6';
                        break;
                    }
                    c = 65535;
                    break;
                case 420039691:
                    if (config.equals(HuamiConst.PREF_HUAMI_VIBRATION_COUNT_INCOMING_CALL)) {
                        c = '?';
                        break;
                    }
                    c = 65535;
                    break;
                case 441478277:
                    if (config.equals(ActivityUser.PREF_USER_GENDER)) {
                        c = '3';
                        break;
                    }
                    c = 65535;
                    break;
                case 597872457:
                    if (config.equals(HuamiConst.PREF_HUAMI_VIBRATION_PROFILE_FIND_BAND)) {
                        c = ';';
                        break;
                    }
                    c = 65535;
                    break;
                case 598378432:
                    if (config.equals(ActivityUser.PREF_USER_SLEEP_DURATION)) {
                        c = 17;
                        break;
                    }
                    c = 65535;
                    break;
                case 643491817:
                    if (config.equals(MiBandConst.PREF_SWIPE_UNLOCK)) {
                        c = CoreConstants.SINGLE_QUOTE_CHAR;
                        break;
                    }
                    c = 65535;
                    break;
                case 654166479:
                    if (config.equals(ActivityUser.PREF_USER_GOAL_FAT_BURN_TIME_MINUTES)) {
                        c = 20;
                        break;
                    }
                    c = 65535;
                    break;
                case 654989615:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_HEARTRATE_ALERT_HIGH_THRESHOLD)) {
                        c = 'T';
                        break;
                    }
                    c = 65535;
                    break;
                case 655550706:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_ACTIVATE_DISPLAY_ON_LIFT)) {
                        c = 2;
                        break;
                    }
                    c = 65535;
                    break;
                case 668664119:
                    if (config.equals(PasswordCapabilityImpl.PREF_PASSWORD)) {
                        c = 'W';
                        break;
                    }
                    c = 65535;
                    break;
                case 766878437:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_INACTIVITY_START)) {
                        c = 30;
                        break;
                    }
                    c = 65535;
                    break;
                case 874557316:
                    if (config.equals(ActivityUser.PREF_USER_DATE_OF_BIRTH)) {
                        c = '/';
                        break;
                    }
                    c = 65535;
                    break;
                case 884668875:
                    if (config.equals(HuamiConst.PREF_HUAMI_VIBRATION_COUNT_GOAL_NOTIFICATION)) {
                        c = 'A';
                        break;
                    }
                    c = 65535;
                    break;
                case 896243409:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_HOURLY_CHIME_START)) {
                        c = '$';
                        break;
                    }
                    c = 65535;
                    break;
                case 1026351147:
                    if (config.equals(HuamiConst.PREF_HUAMI_VIBRATION_COUNT_TODO_LIST)) {
                        c = 'F';
                        break;
                    }
                    c = 65535;
                    break;
                case 1071377701:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_DATEFORMAT)) {
                        c = CoreConstants.RIGHT_PARENTHESIS_CHAR;
                        break;
                    }
                    c = 65535;
                    break;
                case 1093685142:
                    if (config.equals(HuamiConst.PREF_HUAMI_VIBRATION_COUNT_IDLE_ALERTS)) {
                        c = 'C';
                        break;
                    }
                    c = 65535;
                    break;
                case 1121944076:
                    if (config.equals(HuamiConst.PREF_HUAMI_VIBRATION_COUNT_INCOMING_SMS)) {
                        c = '@';
                        break;
                    }
                    c = 65535;
                    break;
                case 1270118540:
                    if (config.equals(HuamiConst.PREF_WORKOUT_ACTIVITY_TYPES_SORTABLE)) {
                        c = CharUtils.f879CR;
                        break;
                    }
                    c = 65535;
                    break;
                case 1283599114:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_HOURLY_CHIME_END)) {
                        c = CoreConstants.PERCENT_CHAR;
                        break;
                    }
                    c = 65535;
                    break;
                case 1332624644:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_TIMEFORMAT)) {
                        c = CoreConstants.LEFT_PARENTHESIS_CHAR;
                        break;
                    }
                    c = 65535;
                    break;
                case 1408655479:
                    if (config.equals(HuamiConst.PREF_HUAMI_VIBRATION_TRY_GOAL_NOTIFICATION)) {
                        c = 'K';
                        break;
                    }
                    c = 65535;
                    break;
                case 1500205108:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_WEARLOCATION)) {
                        c = CoreConstants.DASH_CHAR;
                        break;
                    }
                    c = 65535;
                    break;
                case 1575858128:
                    if (config.equals(ActivityUser.PREF_USER_CALORIES_BURNT)) {
                        c = 16;
                        break;
                    }
                    c = 65535;
                    break;
                case 1607377140:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_HOURLY_CHIME_ENABLE)) {
                        c = '#';
                        break;
                    }
                    c = 65535;
                    break;
                case 1617221509:
                    if (config.equals(HuamiConst.PREF_HUAMI_VIBRATION_COUNT_ALARM)) {
                        c = 'B';
                        break;
                    }
                    c = 65535;
                    break;
                case 1619978971:
                    if (config.equals(HuamiConst.PREF_HUAMI_VIBRATION_TRY_FIND_BAND)) {
                        c = 'O';
                        break;
                    }
                    c = 65535;
                    break;
                case 1684184551:
                    if (config.equals(HuamiConst.PREF_HUAMI_VIBRATION_PROFILE_APP_ALERTS)) {
                        c = '4';
                        break;
                    }
                    c = 65535;
                    break;
                case 1705232750:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_INACTIVITY_THRESHOLD)) {
                        c = 29;
                        break;
                    }
                    c = 65535;
                    break;
                case 1755122745:
                    if (config.equals(PasswordCapabilityImpl.PREF_PASSWORD_ENABLED)) {
                        c = 'X';
                        break;
                    }
                    c = 65535;
                    break;
                case 1758891871:
                    if (config.equals("mi_user_alias")) {
                        c = '0';
                        break;
                    }
                    c = 65535;
                    break;
                case 1771462917:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_HEARTRATE_ALERT_ENABLED)) {
                        c = 'S';
                        break;
                    }
                    c = 65535;
                    break;
                case 1836223227:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_LIFT_WRIST)) {
                        c = 27;
                        break;
                    }
                    c = 65535;
                    break;
                case 1843650609:
                    if (config.equals(HuamiConst.PREF_HUAMI_VIBRATION_TRY_ALARM)) {
                        c = 'L';
                        break;
                    }
                    c = 65535;
                    break;
                case 1846704046:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_DISCONNECT_NOTIFICATION)) {
                        c = 6;
                        break;
                    }
                    c = 65535;
                    break;
                case 1859285441:
                    if (config.equals(HuamiConst.PREF_HUAMI_VIBRATION_COUNT_APP_ALERTS)) {
                        c = Typography.greater;
                        break;
                    }
                    c = 65535;
                    break;
                case 1872171778:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_START)) {
                        c = 25;
                        break;
                    }
                    c = 65535;
                    break;
                case 1892030304:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_INACTIVITY_ENABLE)) {
                        c = 28;
                        break;
                    }
                    c = 65535;
                    break;
                case 1933535737:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_INACTIVITY_DND_END)) {
                        c = '\"';
                        break;
                    }
                    c = 65535;
                    break;
                case 1981250623:
                    if (config.equals(ActivityUser.PREF_USER_WEIGHT_KG)) {
                        c = '1';
                        break;
                    }
                    c = 65535;
                    break;
                case 2078455433:
                    if (config.equals(HuamiConst.PREF_HUAMI_VIBRATION_PROFILE_SCHEDULE)) {
                        c = '=';
                        break;
                    }
                    c = 65535;
                    break;
                case 2126644916:
                    if (config.equals(HuamiConst.PREF_DISPLAY_ITEMS_SORTABLE)) {
                        c = '\n';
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
                    setDateDisplay(builder);
                    break;
                case 1:
                    setGoalNotification(builder);
                    break;
                case 2:
                case 3:
                case 4:
                    setActivateDisplayOnLiftWrist(builder);
                    break;
                case 5:
                    setActivateDisplayOnLiftWristSensitivity(builder);
                    break;
                case 6:
                case 7:
                case '\b':
                    setDisconnectNotification(builder);
                    break;
                case '\t':
                case '\n':
                    setDisplayItems(builder);
                    break;
                case 11:
                case '\f':
                    setShortcuts(builder);
                    break;
                case '\r':
                    setWorkoutActivityTypes(builder);
                    break;
                case 14:
                    setRotateWristToSwitchInfo(builder);
                    break;
                case 15:
                case 16:
                case 17:
                case 18:
                case 19:
                case 20:
                    setFitnessGoal(builder);
                    break;
                case 21:
                case 22:
                case 23:
                    setNightMode(builder);
                    break;
                case 24:
                case 25:
                case 26:
                case 27:
                    setDoNotDisturb(builder);
                    break;
                case 28:
                case 29:
                case 30:
                case 31:
                case ' ':
                case '!':
                case '\"':
                    setInactivityWarnings(builder);
                    break;
                case '#':
                case '$':
                case '%':
                    setHourlyChime(builder);
                    break;
                case '&':
                    setDistanceUnit(builder);
                    break;
                case '\'':
                    setBandScreenUnlock(builder);
                    break;
                case '(':
                    setTimeFormat(builder);
                    break;
                case ')':
                    setDateFormat(builder);
                    break;
                case '*':
                    setLanguage(builder);
                    break;
                case '+':
                    setExposeHRThirdParty(builder);
                    break;
                case ',':
                    setBtConnectedAdvertising(builder);
                    break;
                case '-':
                    setWearLocation(builder);
                    break;
                case '.':
                    setBeepSounds(builder);
                    break;
                case '/':
                case '0':
                case '1':
                case '2':
                case '3':
                    setUserInfo(builder);
                    break;
                case '4':
                case '5':
                case '6':
                case '7':
                case '8':
                case PebbleIconID.NO_EVENTS /* 57 */:
                case PebbleIconID.NOTIFICATION_BLACKBERRY_MESSENGER /* 58 */:
                case PebbleIconID.NOTIFICATION_INSTAGRAM /* 59 */:
                case '<':
                case '=':
                case '>':
                case '?':
                case '@':
                case 'A':
                case 'B':
                case 'C':
                case 'D':
                case PebbleIconID.NOTIFICATION_SNAPCHAT /* 69 */:
                case 'F':
                case PebbleIconID.NOTIFICATION_WECHAT /* 71 */:
                case 'H':
                case PebbleIconID.TV_SHOW /* 73 */:
                case PebbleIconID.BASKETBALL /* 74 */:
                case PebbleIconID.DISMISSED_PHONE_CALL /* 75 */:
                case 'L':
                case PebbleIconID.NOTIFICATION_HIPCHAT /* 77 */:
                case 'N':
                case 'O':
                case 'P':
                case PebbleIconID.NOTIFICATION_LIGHTHOUSE /* 81 */:
                    setVibrationPattern(builder, config);
                    break;
                case PebbleIconID.LOCATION /* 82 */:
                    setHeartrateActivityMonitoring(builder);
                    break;
                case PebbleIconID.SETTINGS /* 83 */:
                case 'T':
                case PebbleIconID.SUNSET /* 85 */:
                    setHeartrateAlert(builder);
                    break;
                case PebbleIconID.RESULT_UNMUTE /* 86 */:
                    setHeartrateStressMonitoring(builder);
                    break;
                case 'W':
                case SyslogConstants.LOG_FTP /* 88 */:
                    setPassword(builder);
                    break;
            }
            builder.queue(getQueue());
        } catch (IOException e) {
            C2505GB.toast("Error setting configuration", 1, 3, e);
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onTestNewFunction() {
        try {
            TransactionBuilder builder = performInitialized("test request");
            writeToConfiguration(builder, HuamiService.COMMAND_REQUEST_WORKOUT_ACTIVITY_TYPES);
            builder.queue(getQueue());
        } catch (Exception e) {
            LOG.error("onTestNewFunction failed", (Throwable) e);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public HuamiSupport setVibrationPattern(TransactionBuilder builder, String preferenceKey) {
        String notificationTypeName = preferenceKey.replace(HuamiConst.PREF_HUAMI_VIBRATION_COUNT_PREFIX, "").replace(HuamiConst.PREF_HUAMI_VIBRATION_PROFILE_PREFIX, "").replace(HuamiConst.PREF_HUAMI_VIBRATION_TRY_PREFIX, "").toUpperCase(Locale.ROOT);
        HuamiVibrationPatternNotificationType notificationType = HuamiVibrationPatternNotificationType.valueOf(notificationTypeName);
        boolean isTry = preferenceKey.startsWith(HuamiConst.PREF_HUAMI_VIBRATION_TRY_PREFIX);
        VibrationProfile vibrationProfile = HuamiCoordinator.getVibrationProfile(getDevice().getAddress(), notificationType, supportsDeviceDefaultVibrationProfiles());
        setVibrationPattern(builder, notificationType, isTry, vibrationProfile);
        return this;
    }

    protected boolean supportsDeviceDefaultVibrationProfiles() {
        return false;
    }

    protected void setVibrationPattern(TransactionBuilder builder, HuamiVibrationPatternNotificationType notificationType, boolean test, VibrationProfile profile) {
        if (profile == null) {
            LOG.error("Vibration profile is null for {}", notificationType);
            return;
        }
        List<Short> onOff = truncateVibrationsOnOff(profile, 10000);
        ByteBuffer buf = ByteBuffer.allocate((onOff.size() * 2) + 3);
        buf.order(ByteOrder.LITTLE_ENDIAN);
        buf.put((byte) 32);
        buf.put(notificationType.getCode());
        byte flag = (byte) (((byte) (onOff.size() / 2)) | 64);
        if (test) {
            flag = (byte) (flag | 128);
        }
        buf.put(flag);
        for (Short time : onOff) {
            buf.putShort(time.shortValue());
        }
        writeToChunked(builder, 2, buf.array());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public List<Short> truncateVibrationsOnOff(VibrationProfile profile, int limitMillis) {
        if (profile == null) {
            return Collections.emptyList();
        }
        int totalLengthMs = 0;
        List<Short> onOff = new ArrayList<>(profile.getOnOffSequence().length);
        for (int c = 0; c < profile.getRepeat(); c++) {
            int i = 0;
            while (true) {
                if (i < profile.getOnOffSequence().length) {
                    short on = (short) profile.getOnOffSequence()[i];
                    short off = (short) profile.getOnOffSequence()[i + 1];
                    if (totalLengthMs + on + off > limitMillis) {
                        LOG.warn("VibrationProfile {} too long, truncating to {} ms", profile.getId(), Integer.valueOf(limitMillis));
                        break;
                    }
                    onOff.add(Short.valueOf(on));
                    onOff.add(Short.valueOf(off));
                    totalLengthMs += on + off;
                    i += 2;
                }
            }
        }
        return onOff;
    }

    /* JADX WARN: Removed duplicated region for block: B:63:0x02df A[Catch: Exception -> 0x02fd, TryCatch #2 {Exception -> 0x02fd, blocks: (B:61:0x02b3, B:63:0x02df, B:64:0x02f5, B:93:0x02e8), top: B:60:0x02b3 }] */
    /* JADX WARN: Removed duplicated region for block: B:67:0x030b A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:91:? A[RETURN, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:93:0x02e8 A[Catch: Exception -> 0x02fd, TryCatch #2 {Exception -> 0x02fd, blocks: (B:61:0x02b3, B:63:0x02df, B:64:0x02f5, B:93:0x02e8), top: B:60:0x02b3 }] */
    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public void onSendWeather(java.util.ArrayList<id.icapps.savera.model.WeatherSpec> r25) {
        /*
            Method dump skipped, instructions count: 1066
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: id.icapps.savera.service.devices.huami.HuamiSupport.onSendWeather(java.util.ArrayList):void");
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Code restructure failed: missing block: B:5:0x003e, code lost:
    
        return r4;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    protected id.icapps.savera.service.devices.huami.HuamiSupport setDateDisplay(id.icapps.savera.service.btle.TransactionBuilder r5) {
        /*
            r4 = this;
            android.content.Context r0 = r4.getContext()
            id.icapps.savera.impl.GBDevice r1 = r4.gbDevice
            java.lang.String r1 = r1.getAddress()
            id.icapps.savera.devices.miband.DateTimeDisplay r0 = id.icapps.savera.devices.huami.HuamiCoordinator.getDateDisplay(r0, r1)
            org.slf4j.Logger r1 = id.icapps.savera.service.devices.huami.HuamiSupport.LOG
            java.lang.StringBuilder r2 = new java.lang.StringBuilder
            r2.<init>()
            java.lang.String r3 = "Setting date display to "
            java.lang.StringBuilder r2 = r2.append(r3)
            java.lang.StringBuilder r2 = r2.append(r0)
            java.lang.String r2 = r2.toString()
            r1.info(r2)
            int[] r1 = id.icapps.savera.service.devices.huami.HuamiSupport.C23177.$SwitchMap$id$icapps$savera$devices$miband$DateTimeDisplay
            int r2 = r0.ordinal()
            r1 = r1[r2]
            switch(r1) {
                case 1: goto L38;
                case 2: goto L32;
                default: goto L31;
            }
        L31:
            goto L3e
        L32:
            byte[] r1 = id.icapps.savera.devices.huami.HuamiService.DATEFORMAT_DATE_TIME
            r4.writeToConfiguration(r5, r1)
            goto L3e
        L38:
            byte[] r1 = id.icapps.savera.devices.huami.HuamiService.DATEFORMAT_TIME
            r4.writeToConfiguration(r5, r1)
        L3e:
            return r4
        */
        throw new UnsupportedOperationException("Method not decompiled: id.icapps.savera.service.devices.huami.HuamiSupport.setDateDisplay(id.icapps.savera.service.btle.TransactionBuilder):id.icapps.savera.service.devices.huami.HuamiSupport");
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    public HuamiSupport setDateFormat(TransactionBuilder builder) {
        char c;
        String dateFormat = GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()).getString(DeviceSettingsPreferenceConst.PREF_DATEFORMAT, "MM/dd/yyyy");
        if (dateFormat == null) {
            return this;
        }
        switch (dateFormat.hashCode()) {
            case -650712384:
                if (dateFormat.equals("dd/MM/yyyy")) {
                    c = 2;
                    break;
                }
                c = 65535;
                break;
            case 1900521056:
                if (dateFormat.equals("dd.MM.yyyy")) {
                    c = 1;
                    break;
                }
                c = 65535;
                break;
            case 2087096576:
                if (dateFormat.equals("MM/dd/yyyy")) {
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
            case 1:
            case 2:
                byte[] command = HuamiService.DATEFORMAT_DATE_MM_DD_YYYY;
                System.arraycopy(dateFormat.getBytes(), 0, command, 3, 10);
                writeToConfiguration(builder, command);
                return this;
            default:
                LOG.warn("unsupported date format " + dateFormat);
                return this;
        }
    }

    protected HuamiSupport setTimeFormat(TransactionBuilder builder) {
        String timeFormat = GBApplication.getDevicePrefs(this.gbDevice).getTimeFormat();
        LOG.info("Setting time format to " + timeFormat);
        if (timeFormat.equals(DeviceSettingsPreferenceConst.PREF_TIMEFORMAT_24H)) {
            writeToConfiguration(builder, HuamiService.DATEFORMAT_TIME_24_HOURS);
        } else {
            writeToConfiguration(builder, HuamiService.DATEFORMAT_TIME_12_HOURS);
        }
        return this;
    }

    protected HuamiSupport setGoalNotification(TransactionBuilder builder) {
        boolean enable = HuamiCoordinator.getGoalNotification(this.gbDevice.getAddress());
        LOG.info("Setting goal notification to " + enable);
        if (enable) {
            writeToConfiguration(builder, HuamiService.COMMAND_ENABLE_GOAL_NOTIFICATION);
        } else {
            writeToConfiguration(builder, HuamiService.COMMAND_DISABLE_GOAL_NOTIFICATION);
        }
        return this;
    }

    protected HuamiSupport setActivateDisplayOnLiftWrist(TransactionBuilder builder) {
        ActivateDisplayOnLift displayOnLift = HuamiCoordinator.getActivateDisplayOnLiftWrist(getContext(), this.gbDevice.getAddress());
        LOG.info("Setting activate display on lift wrist to " + displayOnLift);
        switch (displayOnLift) {
            case ON:
                writeToConfiguration(builder, HuamiService.COMMAND_ENABLE_DISPLAY_ON_LIFT_WRIST);
                return this;
            case OFF:
                writeToConfiguration(builder, HuamiService.COMMAND_DISABLE_DISPLAY_ON_LIFT_WRIST);
                return this;
            case SCHEDULED:
                byte[] cmd = (byte[]) HuamiService.COMMAND_SCHEDULE_DISPLAY_ON_LIFT_WRIST.clone();
                Calendar calendar = GregorianCalendar.getInstance();
                Date start = HuamiCoordinator.getDisplayOnLiftStart(this.gbDevice.getAddress());
                calendar.setTime(start);
                cmd[4] = (byte) calendar.get(11);
                cmd[5] = (byte) calendar.get(12);
                Date end = HuamiCoordinator.getDisplayOnLiftEnd(this.gbDevice.getAddress());
                calendar.setTime(end);
                cmd[6] = (byte) calendar.get(11);
                cmd[7] = (byte) calendar.get(12);
                writeToConfiguration(builder, cmd);
                return this;
            default:
                LOG.warn("Unknown display on lift mode {}", displayOnLift);
                return this;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public HuamiSupport setActivateDisplayOnLiftWristSensitivity(TransactionBuilder builder) {
        ActivateDisplayOnLiftSensitivity sensitivity = HuamiCoordinator.getDisplayOnLiftSensitivity(this.gbDevice.getAddress());
        LOG.info("Setting activate display on lift wrist sensitivity to " + sensitivity);
        switch (sensitivity) {
            case SENSITIVE:
                writeToConfiguration(builder, HuamiService.COMMAND_DISPLAY_ON_LIFT_WRIST_SPEED_SENSITIVE);
                return this;
            default:
                writeToConfiguration(builder, HuamiService.COMMAND_DISPLAY_ON_LIFT_WRIST_SPEED_NORMAL);
                return this;
        }
    }

    protected HuamiSupport setDisplayItems(TransactionBuilder builder) {
        SharedPreferences prefs = GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress());
        Set<String> pages = prefs.getStringSet(HuamiConst.PREF_DISPLAY_ITEMS, new HashSet(Arrays.asList(getContext().getResources().getStringArray(C1661R.array.pref_mi2_display_items_default))));
        LOG.info("Setting display items to " + (pages == null ? "none" : pages));
        byte[] data = (byte[]) HuamiService.COMMAND_CHANGE_SCREENS.clone();
        if (pages != null) {
            if (pages.contains("steps")) {
                int i = HuamiService.SCREEN_CHANGE_BYTE;
                data[i] = (byte) (data[i] | HuamiService.DISPLAY_ITEM_BIT_STEPS);
            }
            if (pages.contains(MiBandConst.PREF_MI2_DISPLAY_ITEM_DISTANCE)) {
                int i2 = HuamiService.SCREEN_CHANGE_BYTE;
                data[i2] = (byte) (data[i2] | HuamiService.DISPLAY_ITEM_BIT_DISTANCE);
            }
            if (pages.contains("calories")) {
                int i3 = HuamiService.SCREEN_CHANGE_BYTE;
                data[i3] = (byte) (data[i3] | HuamiService.DISPLAY_ITEM_BIT_CALORIES);
            }
            if (pages.contains(MiBandConst.PREF_MI2_DISPLAY_ITEM_HEART_RATE)) {
                int i4 = HuamiService.SCREEN_CHANGE_BYTE;
                data[i4] = (byte) (data[i4] | HuamiService.DISPLAY_ITEM_BIT_HEART_RATE);
            }
            if (pages.contains(MiBandConst.PREF_MI2_DISPLAY_ITEM_BATTERY)) {
                int i5 = HuamiService.SCREEN_CHANGE_BYTE;
                data[i5] = (byte) (data[i5] | HuamiService.DISPLAY_ITEM_BIT_BATTERY);
            }
            writeToConfiguration(builder, data);
        }
        return this;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public HuamiSupport setDisplayItemsOld(TransactionBuilder builder, boolean isShortcuts, int defaultSettings, Map<String, Integer> keyPosMap) {
        String pages;
        byte[] command;
        SharedPreferences prefs = GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress());
        if (isShortcuts) {
            pages = prefs.getString(HuamiConst.PREF_SHORTCUTS_SORTABLE, null);
            LOG.info("Setting shortcuts");
        } else {
            pages = prefs.getString(HuamiConst.PREF_DISPLAY_ITEMS_SORTABLE, null);
            LOG.info("Setting menu items");
        }
        List<String> enabledList = pages == null ? Arrays.asList(getContext().getResources().getStringArray(defaultSettings)) : Arrays.asList(pages.split(","));
        LOG.info("enabled items" + enabledList);
        if (isShortcuts) {
            command = new byte[(keyPosMap.size() * 2) + 1];
            command[0] = 16;
            int pos = 1;
            int index = 0;
            for (String key : enabledList) {
                Integer id2 = keyPosMap.get(key);
                if (id2 != null) {
                    int pos2 = pos + 1;
                    command[pos] = (byte) (index | 128);
                    pos = pos2 + 1;
                    command[pos2] = id2.byteValue();
                    index++;
                }
            }
            for (Map.Entry<String, Integer> entry : keyPosMap.entrySet()) {
                String key2 = entry.getKey();
                int id3 = entry.getValue().intValue();
                if (!enabledList.contains(key2)) {
                    int pos3 = pos + 1;
                    command[pos] = (byte) index;
                    pos = pos3 + 1;
                    command[pos3] = (byte) id3;
                    index++;
                }
            }
        } else {
            byte[] command2 = new byte[keyPosMap.size() + 4];
            command2[0] = HuamiService.ENDPOINT_DISPLAY_ITEMS;
            byte index2 = 1;
            int enabled_mask = HuamiService.DISPLAY_ITEM_BIT_CLOCK;
            for (String key3 : enabledList) {
                Integer id4 = keyPosMap.get(key3);
                if (id4 != null) {
                    enabled_mask |= 1 << id4.byteValue();
                    command2[id4.intValue() + 3] = index2;
                    index2 = (byte) (index2 + 1);
                }
            }
            for (Map.Entry<String, Integer> entry2 : keyPosMap.entrySet()) {
                String key4 = entry2.getKey();
                int id5 = entry2.getValue().intValue();
                if (!enabledList.contains(key4)) {
                    command2[id5 + 3] = index2;
                    index2 = (byte) (index2 + 1);
                }
            }
            command2[1] = (byte) (enabled_mask & 255);
            command2[2] = (byte) ((enabled_mask >> 8) & 255);
            command = command2;
        }
        writeToConfiguration(builder, command);
        return this;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public HuamiSupport setDisplayItemsNew(TransactionBuilder builder, boolean isShortcuts, boolean forceWatchface, int defaultSettings) {
        byte menuType;
        String pages;
        ArrayList<String> enabledList;
        SharedPreferences prefs = GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress());
        if (isShortcuts) {
            menuType = -3;
            pages = prefs.getString(HuamiConst.PREF_SHORTCUTS_SORTABLE, null);
            LOG.info("Setting shortcuts");
        } else {
            menuType = -1;
            pages = prefs.getString(HuamiConst.PREF_DISPLAY_ITEMS_SORTABLE, null);
            LOG.info("Setting menu items");
        }
        ArrayList<String> defaultPages = new ArrayList<>(Arrays.asList(getContext().getResources().getStringArray(defaultSettings)));
        if (pages == null) {
            enabledList = defaultPages;
        } else {
            enabledList = new ArrayList<>(Arrays.asList(pages.split(",")));
        }
        if (forceWatchface) {
            enabledList.add(0, DeviceSettingsPreferenceConst.PREF_WATCHFACE);
        }
        if (defaultPages.contains("more")) {
            int morePosition = enabledList.indexOf("more");
            if (morePosition == -1 && enabledList.size() > 16) {
                enabledList.add(16, "more");
            } else if (morePosition != -1 && enabledList.size() > 17) {
                enabledList.remove(morePosition);
                enabledList.add(16, "more");
            }
        }
        LOG.info("enabled items" + enabledList);
        byte[] command = new byte[(enabledList.size() * 4) + 1];
        command[0] = 30;
        int pos = 1;
        int index = 0;
        Iterator<String> it = enabledList.iterator();
        while (it.hasNext()) {
            String key = it.next();
            Integer id2 = HuamiMenuType.idLookup.get(key);
            if (id2 != null) {
                int pos2 = pos + 1;
                int index2 = index + 1;
                command[pos] = (byte) index;
                int pos3 = pos2 + 1;
                command[pos2] = 0;
                int pos4 = pos3 + 1;
                command[pos3] = menuType;
                pos = pos4 + 1;
                command[pos4] = id2.byteValue();
                index = index2;
            }
        }
        writeToChunked(builder, 2, command);
        return this;
    }

    protected HuamiSupport setShortcuts(TransactionBuilder builder) {
        return this;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public HuamiSupport setWorkoutActivityTypes(TransactionBuilder builder) {
        List<String> enabledActivityTypes;
        SharedPreferences prefs = GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress());
        List<String> defaultActivityTypes = Arrays.asList(HuamiWorkoutScreenActivityType.Freestyle.name().toLowerCase(Locale.ROOT));
        String activityTypesPref = prefs.getString(HuamiConst.PREF_WORKOUT_ACTIVITY_TYPES_SORTABLE, null);
        if (activityTypesPref == null || activityTypesPref.equals("") || activityTypesPref.equals("more")) {
            enabledActivityTypes = defaultActivityTypes;
        } else {
            enabledActivityTypes = Arrays.asList(activityTypesPref.split(","));
        }
        LOG.info("Setting workout types to {}", enabledActivityTypes);
        int workoutCount = enabledActivityTypes.size();
        if (enabledActivityTypes.contains("more")) {
            workoutCount--;
        }
        ByteBuffer command = ByteBuffer.allocate((workoutCount * 3) + 2);
        command.order(ByteOrder.LITTLE_ENDIAN);
        command.putShort((short) workoutCount);
        byte section = 1;
        for (String workoutType : enabledActivityTypes) {
            if (workoutType.equals("more")) {
                section = 0;
            } else {
                byte code = HuamiWorkoutScreenActivityType.fromPrefValue(workoutType).getCode();
                command.putShort(code);
                command.put(section);
            }
        }
        writeToChunked(builder, 9, command.array());
        return this;
    }

    protected HuamiSupport setBeepSounds(TransactionBuilder builder) {
        SharedPreferences prefs = GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress());
        Set<String> sounds = prefs.getStringSet(DeviceSettingsPreferenceConst.PREF_SOUNDS, new HashSet(Arrays.asList(getContext().getResources().getStringArray(C1661R.array.pref_amazfitneo_sounds_default))));
        LOG.info("Setting sounds to " + (sounds == null ? "none" : sounds));
        if (sounds != null) {
            String[] soundOrder = {"button", "calls", "alarm", PackageConfigHelper.DB_TABLE, "inactivity_warning", "sms", NotificationCompat.CATEGORY_EMAIL, "goal"};
            byte[] command = {Message.MESSAGE_TRAILER, 0, 0, 0, 1, 0, 0, 2, 0, 0, 3, 0, 0, 4, 0, 0, 5, 0, 0, 6, 0, 0, 7, 0, 0};
            int i = 3;
            for (String sound : soundOrder) {
                if (sounds.contains(sound)) {
                    command[i] = 1;
                }
                i += 3;
            }
            writeToChunked(builder, 2, command);
        }
        return this;
    }

    protected HuamiSupport setRotateWristToSwitchInfo(TransactionBuilder builder) {
        boolean enable = HuamiCoordinator.getRotateWristToSwitchInfo(this.gbDevice.getAddress());
        LOG.info("Setting rotate wrist to cycle info to " + enable);
        if (enable) {
            writeToConfiguration(builder, HuamiService.COMMAND_ENABLE_ROTATE_WRIST_TO_SWITCH_INFO);
        } else {
            writeToConfiguration(builder, HuamiService.COMMAND_DISABLE_ROTATE_WRIST_TO_SWITCH_INFO);
        }
        return this;
    }

    protected HuamiSupport setDisplayCaller(TransactionBuilder builder) {
        writeToConfiguration(builder, HuamiService.COMMAND_ENABLE_DISPLAY_CALLER);
        return this;
    }

    protected HuamiSupport setDoNotDisturb(TransactionBuilder builder) {
        DoNotDisturb doNotDisturb = HuamiCoordinator.getDoNotDisturb(this.gbDevice.getAddress());
        boolean doNotDisturbLiftWrist = HuamiCoordinator.getDoNotDisturbLiftWrist(this.gbDevice.getAddress());
        LOG.info("Setting do not disturb to {}, wake on lift wrist {}", doNotDisturb, Boolean.valueOf(doNotDisturbLiftWrist));
        byte[] data = null;
        switch (doNotDisturb) {
            case OFF:
                data = (byte[]) HuamiService.COMMAND_DO_NOT_DISTURB_OFF.clone();
                break;
            case AUTOMATIC:
                data = (byte[]) HuamiService.COMMAND_DO_NOT_DISTURB_AUTOMATIC.clone();
                break;
            case SCHEDULED:
                data = (byte[]) HuamiService.COMMAND_DO_NOT_DISTURB_SCHEDULED.clone();
                Calendar calendar = GregorianCalendar.getInstance();
                Date start = HuamiCoordinator.getDoNotDisturbStart(this.gbDevice.getAddress());
                calendar.setTime(start);
                data[HuamiService.DND_BYTE_START_HOURS] = (byte) calendar.get(11);
                data[HuamiService.DND_BYTE_START_MINUTES] = (byte) calendar.get(12);
                Date end = HuamiCoordinator.getDoNotDisturbEnd(this.gbDevice.getAddress());
                calendar.setTime(end);
                data[HuamiService.DND_BYTE_END_HOURS] = (byte) calendar.get(11);
                data[HuamiService.DND_BYTE_END_MINUTES] = (byte) calendar.get(12);
                break;
        }
        if (data != null) {
            if (doNotDisturbLiftWrist && doNotDisturb != DoNotDisturb.OFF) {
                data[1] = (byte) (data[1] & (-129));
            }
            writeToConfiguration(builder, data);
        }
        return this;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    public HuamiSupport setNightMode(TransactionBuilder builder) {
        char c;
        String nightMode = MiBand3Coordinator.getNightMode(this.gbDevice.getAddress());
        LOG.info("Setting night mode to " + nightMode);
        switch (nightMode.hashCode()) {
            case -891172202:
                if (nightMode.equals(MiBandConst.PREF_NIGHT_MODE_SUNSET)) {
                    c = 0;
                    break;
                }
                c = 65535;
                break;
            case -160710483:
                if (nightMode.equals("scheduled")) {
                    c = 2;
                    break;
                }
                c = 65535;
                break;
            case 109935:
                if (nightMode.equals("off")) {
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
                writeToConfiguration(builder, MiBand3Service.COMMAND_NIGHT_MODE_SUNSET);
                return this;
            case 1:
                writeToConfiguration(builder, MiBand3Service.COMMAND_NIGHT_MODE_OFF);
                return this;
            case 2:
                byte[] cmd = (byte[]) MiBand3Service.COMMAND_NIGHT_MODE_SCHEDULED.clone();
                Calendar calendar = GregorianCalendar.getInstance();
                Date start = MiBand3Coordinator.getNightModeStart(this.gbDevice.getAddress());
                calendar.setTime(start);
                cmd[2] = (byte) calendar.get(11);
                cmd[3] = (byte) calendar.get(12);
                Date end = MiBand3Coordinator.getNightModeEnd(this.gbDevice.getAddress());
                calendar.setTime(end);
                cmd[4] = (byte) calendar.get(11);
                cmd[5] = (byte) calendar.get(12);
                writeToConfiguration(builder, cmd);
                return this;
            default:
                LOG.error("Invalid night mode: " + nightMode);
                return this;
        }
    }

    protected HuamiSupport setInactivityWarnings(TransactionBuilder builder) {
        boolean enable = HuamiCoordinator.getInactivityWarnings(this.gbDevice.getAddress());
        LOG.info("Setting inactivity warnings to " + enable);
        if (enable) {
            byte[] data = (byte[]) HuamiService.COMMAND_ENABLE_INACTIVITY_WARNINGS.clone();
            int threshold = HuamiCoordinator.getInactivityWarningsThreshold(this.gbDevice.getAddress());
            data[HuamiService.INACTIVITY_WARNINGS_THRESHOLD] = (byte) threshold;
            Calendar calendar = GregorianCalendar.getInstance();
            boolean enableDnd = HuamiCoordinator.getInactivityWarningsDnd(this.gbDevice.getAddress());
            Date intervalStart = HuamiCoordinator.getInactivityWarningsStart(this.gbDevice.getAddress());
            Date intervalEnd = HuamiCoordinator.getInactivityWarningsEnd(this.gbDevice.getAddress());
            Date dndStart = HuamiCoordinator.getInactivityWarningsDndStart(this.gbDevice.getAddress());
            Date dndEnd = HuamiCoordinator.getInactivityWarningsDndEnd(this.gbDevice.getAddress());
            calendar.setTime(intervalStart);
            data[HuamiService.INACTIVITY_WARNINGS_INTERVAL_1_START_HOURS] = (byte) calendar.get(11);
            data[HuamiService.INACTIVITY_WARNINGS_INTERVAL_1_START_MINUTES] = (byte) calendar.get(12);
            if (enableDnd) {
                calendar.setTime(dndStart);
                data[HuamiService.INACTIVITY_WARNINGS_INTERVAL_1_END_HOURS] = (byte) calendar.get(11);
                data[HuamiService.INACTIVITY_WARNINGS_INTERVAL_1_END_MINUTES] = (byte) calendar.get(12);
                calendar.setTime(dndEnd);
                data[HuamiService.INACTIVITY_WARNINGS_INTERVAL_2_START_HOURS] = (byte) calendar.get(11);
                data[HuamiService.INACTIVITY_WARNINGS_INTERVAL_2_START_MINUTES] = (byte) calendar.get(12);
                calendar.setTime(intervalEnd);
                data[HuamiService.INACTIVITY_WARNINGS_INTERVAL_2_END_HOURS] = (byte) calendar.get(11);
                data[HuamiService.INACTIVITY_WARNINGS_INTERVAL_2_END_MINUTES] = (byte) calendar.get(12);
            } else {
                calendar.setTime(intervalEnd);
                data[HuamiService.INACTIVITY_WARNINGS_INTERVAL_1_END_HOURS] = (byte) calendar.get(11);
                data[HuamiService.INACTIVITY_WARNINGS_INTERVAL_1_END_MINUTES] = (byte) calendar.get(12);
            }
            writeToConfiguration(builder, data);
        } else {
            writeToConfiguration(builder, HuamiService.COMMAND_DISABLE_INACTIVITY_WARNINGS);
        }
        return this;
    }

    protected HuamiSupport setHourlyChime(TransactionBuilder builder) {
        if (!supportsHourlyChime()) {
            return this;
        }
        boolean enable = HuamiCoordinator.getHourlyChime(this.gbDevice.getAddress());
        LOG.info("Setting hourly chime to " + enable);
        if (enable) {
            byte[] data = (byte[]) HuamiService.COMMAND_ENABLE_HOURLY_CHIME.clone();
            Calendar calendar = GregorianCalendar.getInstance();
            Date intervalStart = HuamiCoordinator.getHourlyChimeStart(this.gbDevice.getAddress());
            Date intervalEnd = HuamiCoordinator.getHourlyChimeEnd(this.gbDevice.getAddress());
            calendar.setTime(intervalStart);
            data[HuamiService.INACTIVITY_WARNINGS_INTERVAL_1_START_HOURS] = (byte) calendar.get(11);
            data[HuamiService.INACTIVITY_WARNINGS_INTERVAL_1_START_MINUTES] = (byte) calendar.get(12);
            calendar.setTime(intervalEnd);
            data[HuamiService.INACTIVITY_WARNINGS_INTERVAL_1_END_HOURS] = (byte) calendar.get(11);
            data[HuamiService.INACTIVITY_WARNINGS_INTERVAL_1_END_MINUTES] = (byte) calendar.get(12);
            writeToConfiguration(builder, data);
        } else {
            writeToConfiguration(builder, HuamiService.COMMAND_DISABLE_HOURLY_CHIME);
        }
        return this;
    }

    public boolean supportsHourlyChime() {
        return false;
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Code restructure failed: missing block: B:6:0x008c, code lost:
    
        return r8;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    protected id.icapps.savera.service.devices.huami.HuamiSupport setDisconnectNotification(id.icapps.savera.service.btle.TransactionBuilder r9) {
        /*
            r8 = this;
            android.content.Context r0 = r8.getContext()
            id.icapps.savera.impl.GBDevice r1 = r8.gbDevice
            java.lang.String r1 = r1.getAddress()
            id.icapps.savera.devices.huami.DisconnectNotificationSetting r0 = id.icapps.savera.devices.huami.HuamiCoordinator.getDisconnectNotificationSetting(r0, r1)
            org.slf4j.Logger r1 = id.icapps.savera.service.devices.huami.HuamiSupport.LOG
            java.lang.StringBuilder r2 = new java.lang.StringBuilder
            r2.<init>()
            java.lang.String r3 = "Setting disconnect notification to "
            java.lang.StringBuilder r2 = r2.append(r3)
            java.lang.StringBuilder r2 = r2.append(r0)
            java.lang.String r2 = r2.toString()
            r1.info(r2)
            int[] r1 = id.icapps.savera.service.devices.huami.HuamiSupport.C23177.f674xead4ada5
            int r2 = r0.ordinal()
            r1 = r1[r2]
            switch(r1) {
                case 1: goto L86;
                case 2: goto L80;
                case 3: goto L32;
                default: goto L31;
            }
        L31:
            goto L8c
        L32:
            byte[] r1 = id.icapps.savera.devices.huami.HuamiService.COMMAND_ENABLE_DISCONNECT_NOTIFCATION
            java.lang.Object r1 = r1.clone()
            byte[] r1 = (byte[]) r1
            java.util.Calendar r2 = java.util.GregorianCalendar.getInstance()
            id.icapps.savera.impl.GBDevice r3 = r8.gbDevice
            java.lang.String r3 = r3.getAddress()
            java.util.Date r3 = id.icapps.savera.devices.huami.HuamiCoordinator.getDisconnectNotificationStart(r3)
            r2.setTime(r3)
            r4 = 11
            int r5 = r2.get(r4)
            byte r5 = (byte) r5
            r6 = 4
            r1[r6] = r5
            r5 = 12
            int r6 = r2.get(r5)
            byte r6 = (byte) r6
            r7 = 5
            r1[r7] = r6
            id.icapps.savera.impl.GBDevice r6 = r8.gbDevice
            java.lang.String r6 = r6.getAddress()
            java.util.Date r6 = id.icapps.savera.devices.huami.HuamiCoordinator.getDisconnectNotificationEnd(r6)
            r2.setTime(r6)
            int r4 = r2.get(r4)
            byte r4 = (byte) r4
            r7 = 6
            r1[r7] = r4
            int r4 = r2.get(r5)
            byte r4 = (byte) r4
            r5 = 7
            r1[r5] = r4
            r8.writeToConfiguration(r9, r1)
            goto L8c
        L80:
            byte[] r1 = id.icapps.savera.devices.huami.HuamiService.COMMAND_DISABLE_DISCONNECT_NOTIFCATION
            r8.writeToConfiguration(r9, r1)
            goto L8c
        L86:
            byte[] r1 = id.icapps.savera.devices.huami.HuamiService.COMMAND_ENABLE_DISCONNECT_NOTIFCATION
            r8.writeToConfiguration(r9, r1)
        L8c:
            return r8
        */
        throw new UnsupportedOperationException("Method not decompiled: id.icapps.savera.service.devices.huami.HuamiSupport.setDisconnectNotification(id.icapps.savera.service.btle.TransactionBuilder):id.icapps.savera.service.devices.huami.HuamiSupport");
    }

    protected HuamiSupport setDistanceUnit(TransactionBuilder builder) {
        MiBandConst.DistanceUnit unit = HuamiCoordinator.getDistanceUnit();
        LOG.info("Setting distance unit to " + unit);
        if (unit == MiBandConst.DistanceUnit.METRIC) {
            writeToConfiguration(builder, HuamiService.COMMAND_DISTANCE_UNIT_METRIC);
        } else {
            writeToConfiguration(builder, HuamiService.COMMAND_DISTANCE_UNIT_IMPERIAL);
        }
        return this;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public HuamiSupport setBandScreenUnlock(TransactionBuilder builder) {
        boolean enable = MiBand3Coordinator.getBandScreenUnlock(this.gbDevice.getAddress());
        LOG.info("Setting band screen unlock to " + enable);
        if (enable) {
            writeToConfiguration(builder, MiBand3Service.COMMAND_ENABLE_BAND_SCREEN_UNLOCK);
        } else {
            writeToConfiguration(builder, MiBand3Service.COMMAND_DISABLE_BAND_SCREEN_UNLOCK);
        }
        return this;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Code restructure failed: missing block: B:24:0x0093, code lost:
    
        if (r2.equals("es") != false) goto L20;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public id.icapps.savera.service.devices.huami.HuamiSupport setLanguage(id.icapps.savera.service.btle.TransactionBuilder r7) {
        /*
            r6 = this;
            id.icapps.savera.impl.GBDevice r0 = r6.gbDevice
            java.lang.String r0 = r0.getAddress()
            android.content.SharedPreferences r0 = id.icapps.savera.GBApplication.getDeviceSpecificSharedPrefs(r0)
            java.lang.String r1 = "language"
            java.lang.String r2 = "auto"
            java.lang.String r0 = r0.getString(r1, r2)
            if (r0 == 0) goto L1a
            boolean r1 = r0.equals(r2)
            if (r1 == 0) goto L48
        L1a:
            java.util.Locale r1 = java.util.Locale.getDefault()
            java.lang.String r1 = r1.getLanguage()
            java.util.Locale r2 = java.util.Locale.getDefault()
            java.lang.String r2 = r2.getCountry()
            if (r2 != 0) goto L2d
            r2 = r1
        L2d:
            java.lang.StringBuilder r3 = new java.lang.StringBuilder
            r3.<init>()
            java.lang.StringBuilder r3 = r3.append(r1)
            java.lang.String r4 = "_"
            java.lang.StringBuilder r3 = r3.append(r4)
            java.lang.String r4 = r2.toUpperCase()
            java.lang.StringBuilder r3 = r3.append(r4)
            java.lang.String r0 = r3.toString()
        L48:
            org.slf4j.Logger r1 = id.icapps.savera.service.devices.huami.HuamiSupport.LOG
            java.lang.StringBuilder r2 = new java.lang.StringBuilder
            r2.<init>()
            java.lang.String r3 = "Setting device to locale: "
            java.lang.StringBuilder r2 = r2.append(r3)
            java.lang.StringBuilder r2 = r2.append(r0)
            java.lang.String r2 = r2.toString()
            r1.info(r2)
            byte[] r1 = id.icapps.savera.devices.huami.HuamiService.COMMAND_SET_LANGUAGE_NEW_TEMPLATE
            java.lang.Object r1 = r1.clone()
            byte[] r1 = (byte[]) r1
            byte[] r2 = r0.getBytes()
            byte[] r3 = r0.getBytes()
            int r3 = r3.length
            r4 = 0
            r5 = 3
            java.lang.System.arraycopy(r2, r4, r1, r5, r3)
            r2 = 2
            java.lang.String r2 = r0.substring(r4, r2)
            int r3 = r2.hashCode()
            switch(r3) {
                case 3246: goto L8d;
                case 3886: goto L83;
                default: goto L82;
            }
        L82:
            goto L96
        L83:
            java.lang.String r3 = "zh"
            boolean r2 = r2.equals(r3)
            if (r2 == 0) goto L82
            r4 = 1
            goto L97
        L8d:
            java.lang.String r3 = "es"
            boolean r2 = r2.equals(r3)
            if (r2 == 0) goto L82
            goto L97
        L96:
            r4 = -1
        L97:
            switch(r4) {
                case 0: goto Lab;
                case 1: goto L9d;
                default: goto L9a;
            }
        L9a:
            byte[] r2 = id.icapps.savera.devices.huami.amazfitbip.AmazfitBipService.COMMAND_SET_LANGUAGE_ENGLISH
            goto Lae
        L9d:
            java.lang.String r2 = "zh_CN"
            boolean r2 = r0.equals(r2)
            if (r2 == 0) goto La8
            byte[] r2 = id.icapps.savera.devices.huami.amazfitbip.AmazfitBipService.COMMAND_SET_LANGUAGE_SIMPLIFIED_CHINESE
            goto Lae
        La8:
            byte[] r2 = id.icapps.savera.devices.huami.amazfitbip.AmazfitBipService.COMMAND_SET_LANGUAGE_TRADITIONAL_CHINESE
            goto Lae
        Lab:
            byte[] r2 = id.icapps.savera.devices.huami.amazfitbip.AmazfitBipService.COMMAND_SET_LANGUAGE_SPANISH
        Lae:
            boolean r3 = r6.force2021Protocol()
            if (r3 == 0) goto Lb8
            r6.writeToConfiguration(r7, r1)
            goto Lc7
        Lb8:
            r3 = r2
            id.icapps.savera.service.devices.huami.HuamiSupport$6 r4 = new id.icapps.savera.service.devices.huami.HuamiSupport$6
            java.util.UUID r5 = id.icapps.savera.devices.huami.HuamiService.UUID_CHARACTERISTIC_3_CONFIGURATION
            android.bluetooth.BluetoothGattCharacteristic r5 = r6.getCharacteristic(r5)
            r4.<init>(r5)
            r7.add(r4)
        Lc7:
            return r6
        */
        throw new UnsupportedOperationException("Method not decompiled: id.icapps.savera.service.devices.huami.HuamiSupport.setLanguage(id.icapps.savera.service.btle.TransactionBuilder):id.icapps.savera.service.devices.huami.HuamiSupport");
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public HuamiSupport setLanguageByIdNew(TransactionBuilder builder) {
        byte[] command = {6, Casio2C2DSupport.FEATURE_ADVERTISE_PARAMETER_MANAGER, 0, getLanguageId(), 3};
        writeToConfiguration(builder, command);
        return this;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public byte getLanguageId() {
        String localeString = GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()).getString(DeviceSettingsPreferenceConst.PREF_LANGUAGE, "auto");
        if (localeString == null || localeString.equals("auto")) {
            String language = Locale.getDefault().getLanguage();
            String country = Locale.getDefault().getCountry();
            localeString = language + "_" + country.toUpperCase();
        }
        Integer id2 = HuamiLanguageType.idLookup.get(localeString);
        if (id2 == null) {
            return (byte) 2;
        }
        byte language_code = id2.byteValue();
        return language_code;
    }

    protected HuamiSupport setExposeHRThirdParty(TransactionBuilder builder) {
        boolean enable = HuamiCoordinator.getExposeHRThirdParty(this.gbDevice.getAddress());
        LOG.info("Setting exposure of HR to third party apps to: " + enable);
        if (enable) {
            writeToConfiguration(builder, HuamiService.COMMAND_ENBALE_HR_CONNECTION);
        } else {
            writeToConfiguration(builder, HuamiService.COMMAND_DISABLE_HR_CONNECTION);
        }
        return this;
    }

    protected HuamiSupport setBtConnectedAdvertising(TransactionBuilder builder) {
        boolean enable = HuamiCoordinator.getBtConnectedAdvertising(this.gbDevice.getAddress());
        LOG.info("Setting connected advertisement to: " + enable);
        if (enable) {
            writeToConfiguration(builder, HuamiService.COMMAND_ENABLE_BT_CONNECTED_ADVERTISEMENT);
        } else {
            writeToConfiguration(builder, HuamiService.COMMAND_DISABLE_BT_CONNECTED_ADVERTISEMENT);
        }
        return this;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void writeToChunked(TransactionBuilder builder, int type, byte[] data) {
        if (force2021Protocol() && type > 0) {
            boolean encrypt = true;
            if (type == 1 && data[1] == 2) {
                encrypt = false;
            }
            byte[] command = ArrayUtils.addAll(new byte[]{0, 0, (byte) (type | 192), 0}, data);
            writeToChunked2021(builder, Huami2021Service.CHUNKED2021_ENDPOINT_COMPAT, command, encrypt);
            return;
        }
        writeToChunkedOld(builder, type, data);
    }

    protected void writeToChunkedOld(TransactionBuilder builder, int type, byte[] data) {
        int MAX_CHUNKLENGTH = this.mMTU - 6;
        int remaining = data.length;
        byte count = 0;
        while (remaining > 0) {
            int copybytes = Math.min(remaining, MAX_CHUNKLENGTH);
            byte[] chunk = new byte[copybytes + 3];
            byte flags = 0;
            if (remaining <= MAX_CHUNKLENGTH) {
                flags = (byte) (0 | 128);
                if (count == 0) {
                    flags = (byte) (flags | 64);
                }
            } else if (count > 0) {
                flags = (byte) (0 | 64);
            }
            chunk[0] = 0;
            chunk[1] = (byte) (flags | type);
            chunk[2] = (byte) (count & 255);
            System.arraycopy(data, count * MAX_CHUNKLENGTH, chunk, 3, copybytes);
            builder.write(this.characteristicChunked, chunk);
            remaining -= copybytes;
            count = (byte) (count + 1);
        }
    }

    public void writeToChunked2021(TransactionBuilder builder, short type, byte data, boolean encrypt) {
        writeToChunked2021(builder, type, new byte[]{data}, encrypt);
    }

    public void writeToChunked2021(TransactionBuilder builder, short type, byte[] data, boolean encrypt) {
        this.huami2021ChunkedEncoder.write(builder, type, data, force2021Protocol(), encrypt);
    }

    public void writeToChunked2021(String taskName, short type, byte data, boolean encrypt) {
        writeToChunked2021(taskName, type, new byte[]{data}, encrypt);
    }

    public void writeToChunked2021(String taskName, short type, byte[] data, boolean encrypt) {
        try {
            TransactionBuilder builder = performInitialized(taskName);
            writeToChunked2021(builder, type, data, encrypt);
            builder.queue(getQueue());
        } catch (Exception e) {
            LOG.error("Failed to " + taskName, (Throwable) e);
        }
    }

    public void writeToConfiguration(TransactionBuilder builder, byte[] data) {
        if (force2021Protocol()) {
            writeToChunked2021(builder, Huami2021Service.CHUNKED2021_ENDPOINT_COMPAT, ArrayUtils.insert(0, data, 1), true);
        } else {
            builder.write(getCharacteristic(HuamiService.UUID_CHARACTERISTIC_3_CONFIGURATION), data);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public HuamiSupport requestGPSVersion(TransactionBuilder builder) {
        LOG.info("Requesting GPS version");
        writeToConfiguration(builder, HuamiService.COMMAND_REQUEST_GPS_VERSION);
        return this;
    }

    protected HuamiSupport requestAlarms(TransactionBuilder builder) {
        LOG.info("Requesting alarms");
        writeToConfiguration(builder, HuamiService.COMMAND_REQUEST_ALARMS);
        writeToConfiguration(builder, HuamiService.COMMAND_REQUEST_ALARMS_WITH_TIMES);
        return this;
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.service.DeviceSupport
    public String customStringFilter(String inputString) {
        if (HuamiCoordinator.getUseCustomFont(this.gbDevice.getAddress())) {
            return convertEmojiToCustomFont(inputString);
        }
        return inputString;
    }

    private String convertEmojiToCustomFont(String str) {
        StringBuilder sb = new StringBuilder();
        int i = 0;
        while (i < str.length()) {
            char charAt = str.charAt(i);
            if (Character.isHighSurrogate(charAt)) {
                int i2 = i + 1;
                try {
                    int codePoint = Character.toCodePoint(charAt, str.charAt(i2));
                    if (codePoint >= 127744 && codePoint <= 129510) {
                        sb.append((char) (codePoint - 83712));
                        i = i2;
                    }
                    sb.append(charAt);
                } catch (StringIndexOutOfBoundsException e) {
                    LOG.warn("error while converting emoji to custom font", (Throwable) e);
                    sb.append(charAt);
                }
            } else {
                sb.append(charAt);
            }
            i++;
        }
        return sb.toString();
    }

    public void phase2Initialize(TransactionBuilder builder) {
        LOG.info("phase2Initialize...");
        if (this.previousMtu > 23) {
            builder.requestMtu(this.previousMtu);
            this.previousMtu = -1;
        }
        requestBatteryInfo(builder);
    }

    public void phase3Initialize(TransactionBuilder builder) {
        HuamiCoordinator coordinator = getCoordinator();
        LOG.info("phase3Initialize...");
        if (HuamiCoordinator.getOverwriteSettingsOnConnection(getDevice().getAddress())) {
            setDateDisplay(builder);
            setTimeFormat(builder);
            setUserInfo(builder);
            setDistanceUnit(builder);
            setWearLocation(builder);
            setFitnessGoal(builder);
            setDisplayItems(builder);
            setDoNotDisturb(builder);
            setRotateWristToSwitchInfo(builder);
            setActivateDisplayOnLiftWrist(builder);
            setDisplayCaller(builder);
            setGoalNotification(builder);
            setInactivityWarnings(builder);
            setHourlyChime(builder);
            setHeartrateSleepSupport(builder);
            setHeartrateActivityMonitoring(builder);
            setHeartrateAlert(builder);
            setHeartrateStressMonitoring(builder);
            setDisconnectNotification(builder);
            setExposeHRThirdParty(builder);
            setHeartrateMeasurementInterval(builder, HuamiCoordinator.getHeartRateMeasurementInterval(getDevice().getAddress()));
            sendReminders(builder);
            setWorldClocks(builder);
            for (HuamiVibrationPatternNotificationType type : coordinator.getVibrationPatternNotificationTypes(getDevice())) {
                String typeKey = type.name().toLowerCase(Locale.ROOT);
                setVibrationPattern(builder, HuamiConst.PREF_HUAMI_VIBRATION_PROFILE_PREFIX + typeKey);
            }
            if (!PasswordCapabilityImpl.Mode.NONE.equals(coordinator.getPasswordCapability())) {
                setPassword(builder);
            }
        }
        requestAlarms(builder);
        sendPhoneSilentMode(builder);
    }

    public UpdateFirmwareOperation createUpdateFirmwareOperation(Uri uri) {
        return new UpdateFirmwareOperation(uri, this);
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport
    public int getMTU() {
        return this.mMTU;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void setMtu(int mtu) {
        if (mtu > 23 && !allowHighMtu()) {
            LOG.warn("High MTU is not allowed, ignoring");
            return;
        }
        if (mtu < 23) {
            LOG.error("Device announced unreasonable low MTU of {}, ignoring", Integer.valueOf(mtu));
            return;
        }
        this.mMTU = mtu;
        if (this.huami2021ChunkedEncoder != null) {
            this.huami2021ChunkedEncoder.setMTU(mtu);
        }
    }

    protected boolean allowHighMtu() {
        return getDevicePrefs().getBoolean(DeviceSettingsPreferenceConst.PREF_ALLOW_HIGH_MTU, true);
    }

    public int getActivitySampleSize() {
        return this.mActivitySampleSize;
    }

    public TimeUnit getFetchOperationsTimeUnit() {
        Prefs devicePrefs = getDevicePrefs();
        boolean truncate = devicePrefs.getBoolean("huami_truncate_fetch_operation_timestamps", true);
        return truncate ? TimeUnit.MINUTES : TimeUnit.SECONDS;
    }

    public boolean force2021Protocol() {
        return GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()).getBoolean("force_new_protocol", false);
    }

    protected HuamiCoordinator getCoordinator() {
        return (HuamiCoordinator) this.gbDevice.getDeviceCoordinator();
    }

    @Override // id.icapps.savera.service.devices.huami.Huami2021Handler
    public void handle2021Payload(short type, byte[] payload) {
        if (type == 144) {
            LOG.info("got configuration data");
            handleConfigurationInfo(ArrayUtils.remove(payload, 0));
        }
    }

    protected void setRawSensor(boolean enable) {
        LOG.info("setRawSensor not implemented for HuamiSupport");
    }

    protected void handleRawSensorData(byte[] value) {
        LOG.warn("handleRawSensorData not implemented for HuamiSupport");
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
