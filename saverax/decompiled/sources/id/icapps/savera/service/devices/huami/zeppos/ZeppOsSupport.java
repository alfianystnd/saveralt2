package id.icapps.savera.service.devices.huami.zeppos;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.content.Context;
import android.location.Location;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import ch.qos.logback.core.spi.AbstractComponentTracker;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.capabilities.loyaltycards.LoyaltyCard;
import id.icapps.savera.deviceevents.GBDeviceEventAppInfo;
import id.icapps.savera.deviceevents.GBDeviceEventDisplayMessage;
import id.icapps.savera.deviceevents.GBDeviceEventFindPhone;
import id.icapps.savera.deviceevents.GBDeviceEventScreenshot;
import id.icapps.savera.deviceevents.GBDeviceEventSilentMode;
import id.icapps.savera.deviceevents.GBDeviceEventUpdatePreferences;
import id.icapps.savera.devices.huami.Huami2021Service;
import id.icapps.savera.devices.huami.HuamiConst;
import id.icapps.savera.devices.huami.HuamiCoordinator;
import id.icapps.savera.devices.huami.HuamiFWHelper;
import id.icapps.savera.devices.huami.HuamiService;
import id.icapps.savera.devices.huami.zeppos.ZeppOsAgpsInstallHandler;
import id.icapps.savera.devices.huami.zeppos.ZeppOsCoordinator;
import id.icapps.savera.devices.huami.zeppos.ZeppOsGpxRouteInstallHandler;
import id.icapps.savera.devices.miband.MiBandConst;
import id.icapps.savera.devices.miband.MiBandCoordinator;
import id.icapps.savera.devices.miband.VibrationProfile;
import id.icapps.savera.devices.pebble.PebbleIconID;
import id.icapps.savera.externalevents.CalendarReceiver;
import id.icapps.savera.externalevents.sleepasandroid.SleepAsAndroidAction;
import id.icapps.savera.impl.GBDeviceApp;
import id.icapps.savera.model.ActivityKind;
import id.icapps.savera.model.ActivityUser;
import id.icapps.savera.model.Alarm;
import id.icapps.savera.model.CalendarEventSpec;
import id.icapps.savera.model.CallSpec;
import id.icapps.savera.model.CannedMessagesSpec;
import id.icapps.savera.model.Contact;
import id.icapps.savera.model.MusicSpec;
import id.icapps.savera.model.MusicStateSpec;
import id.icapps.savera.model.NotificationSpec;
import id.icapps.savera.model.Reminder;
import id.icapps.savera.model.WeatherSpec;
import id.icapps.savera.service.SleepAsAndroidSender;
import id.icapps.savera.service.btle.BLETypeConversions;
import id.icapps.savera.service.btle.GattCharacteristic;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.huami.HuamiBatteryInfo;
import id.icapps.savera.service.devices.huami.HuamiPhoneGpsStatus;
import id.icapps.savera.service.devices.huami.HuamiSupport;
import id.icapps.savera.service.devices.huami.HuamiVibrationPatternNotificationType;
import id.icapps.savera.service.devices.huami.operations.update.UpdateFirmwareOperation;
import id.icapps.savera.service.devices.huami.zeppos.operations.ZeppOsAgpsUpdateOperation;
import id.icapps.savera.service.devices.huami.zeppos.operations.ZeppOsFirmwareUpdateOperation;
import id.icapps.savera.service.devices.huami.zeppos.operations.ZeppOsGpxRouteUploadOperation;
import id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsAgpsService;
import id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsAlarmsService;
import id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsAlexaService;
import id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsAppsService;
import id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsCalendarService;
import id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsCannedMessagesService;
import id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsConfigService;
import id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsContactsService;
import id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsDisplayItemsService;
import id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsFileTransferService;
import id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsFtpServerService;
import id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsHttpService;
import id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsLogsService;
import id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsLoyaltyCardService;
import id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsMorningUpdatesService;
import id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsMusicService;
import id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsNotificationService;
import id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsPhoneService;
import id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsRemindersService;
import id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsServicesService;
import id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsShortcutCardsService;
import id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsWatchfaceService;
import id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsWifiService;
import id.icapps.savera.util.AlarmUtils;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.FileUtils;
import id.icapps.savera.util.Prefs;
import id.icapps.savera.util.SilentMode;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import kotlinx.coroutines.debug.internal.DebugCoroutineInfoImplKt;
import org.apache.commons.lang3.ArrayUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.time.LocalDate;

/* loaded from: classes10.dex */
public class ZeppOsSupport extends HuamiSupport implements ZeppOsFileTransferService.Callback {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) ZeppOsSupport.class);
    private final ZeppOsAgpsService agpsService;
    private final ZeppOsAlarmsService alarmsService;
    private final ZeppOsAlexaService alexaService;
    private final ZeppOsAppsService appsService;
    private final ZeppOsCalendarService calendarService;
    private final ZeppOsCannedMessagesService cannedMessagesService;
    private final ZeppOsConfigService configService;
    private final ZeppOsContactsService contactsService;
    private final ZeppOsDisplayItemsService displayItemsService;
    private final ZeppOsFileTransferService fileTransferService;
    private final Handler findPhoneHandler;
    private boolean findPhoneStarted;
    private final ZeppOsFtpServerService ftpServerService;
    private ScheduledExecutorService heartRateRealtimeScheduler;
    private boolean heartRateRealtimeStarted;
    private final ZeppOsHttpService httpService;
    private final ZeppOsLogsService logsService;
    private final ZeppOsLoyaltyCardService loyaltyCardService;
    private final Set<Short> mIsEncrypted;
    private final Map<Short, AbstractZeppOsService> mServiceMap;
    private final Set<Short> mSupportedServices;
    private final ZeppOsMorningUpdatesService morningUpdatesService;
    private final ZeppOsMusicService musicService;
    private final ZeppOsNotificationService notificationService;
    private final ZeppOsPhoneService phoneService;
    private boolean rawSensor;
    private ScheduledExecutorService rawSensorScheduler;
    private final ZeppOsRemindersService remindersService;
    private final ZeppOsServicesService servicesService;
    private final ZeppOsShortcutCardsService shortcutCardsService;
    private final ZeppOsWatchfaceService watchfaceService;
    private final ZeppOsWifiService wifiService;

    public ZeppOsSupport() {
        this(LOG);
    }

    public ZeppOsSupport(Logger logger) {
        super(logger);
        this.rawSensor = false;
        this.servicesService = new ZeppOsServicesService(this);
        this.fileTransferService = new ZeppOsFileTransferService(this);
        this.configService = new ZeppOsConfigService(this);
        this.agpsService = new ZeppOsAgpsService(this);
        this.wifiService = new ZeppOsWifiService(this);
        this.ftpServerService = new ZeppOsFtpServerService(this);
        this.contactsService = new ZeppOsContactsService(this);
        this.morningUpdatesService = new ZeppOsMorningUpdatesService(this);
        this.phoneService = new ZeppOsPhoneService(this);
        this.shortcutCardsService = new ZeppOsShortcutCardsService(this);
        this.watchfaceService = new ZeppOsWatchfaceService(this);
        this.alarmsService = new ZeppOsAlarmsService(this);
        this.calendarService = new ZeppOsCalendarService(this);
        this.cannedMessagesService = new ZeppOsCannedMessagesService(this);
        this.notificationService = new ZeppOsNotificationService(this, this.fileTransferService);
        this.alexaService = new ZeppOsAlexaService(this);
        this.appsService = new ZeppOsAppsService(this);
        this.logsService = new ZeppOsLogsService(this);
        this.displayItemsService = new ZeppOsDisplayItemsService(this);
        this.httpService = new ZeppOsHttpService(this);
        this.remindersService = new ZeppOsRemindersService(this);
        this.loyaltyCardService = new ZeppOsLoyaltyCardService(this);
        this.musicService = new ZeppOsMusicService(this);
        this.mSupportedServices = new HashSet();
        this.mIsEncrypted = new HashSet();
        this.mServiceMap = new LinkedHashMap<Short, AbstractZeppOsService>() { // from class: id.icapps.savera.service.devices.huami.zeppos.ZeppOsSupport.1
            {
                put(Short.valueOf(ZeppOsSupport.this.servicesService.getEndpoint()), ZeppOsSupport.this.servicesService);
                put(Short.valueOf(ZeppOsSupport.this.fileTransferService.getEndpoint()), ZeppOsSupport.this.fileTransferService);
                put(Short.valueOf(ZeppOsSupport.this.configService.getEndpoint()), ZeppOsSupport.this.configService);
                put(Short.valueOf(ZeppOsSupport.this.agpsService.getEndpoint()), ZeppOsSupport.this.agpsService);
                put(Short.valueOf(ZeppOsSupport.this.wifiService.getEndpoint()), ZeppOsSupport.this.wifiService);
                put(Short.valueOf(ZeppOsSupport.this.ftpServerService.getEndpoint()), ZeppOsSupport.this.ftpServerService);
                put(Short.valueOf(ZeppOsSupport.this.contactsService.getEndpoint()), ZeppOsSupport.this.contactsService);
                put(Short.valueOf(ZeppOsSupport.this.morningUpdatesService.getEndpoint()), ZeppOsSupport.this.morningUpdatesService);
                put(Short.valueOf(ZeppOsSupport.this.phoneService.getEndpoint()), ZeppOsSupport.this.phoneService);
                put(Short.valueOf(ZeppOsSupport.this.shortcutCardsService.getEndpoint()), ZeppOsSupport.this.shortcutCardsService);
                put(Short.valueOf(ZeppOsSupport.this.watchfaceService.getEndpoint()), ZeppOsSupport.this.watchfaceService);
                put(Short.valueOf(ZeppOsSupport.this.alarmsService.getEndpoint()), ZeppOsSupport.this.alarmsService);
                put(Short.valueOf(ZeppOsSupport.this.calendarService.getEndpoint()), ZeppOsSupport.this.calendarService);
                put(Short.valueOf(ZeppOsSupport.this.cannedMessagesService.getEndpoint()), ZeppOsSupport.this.cannedMessagesService);
                put(Short.valueOf(ZeppOsSupport.this.notificationService.getEndpoint()), ZeppOsSupport.this.notificationService);
                put(Short.valueOf(ZeppOsSupport.this.alexaService.getEndpoint()), ZeppOsSupport.this.alexaService);
                put(Short.valueOf(ZeppOsSupport.this.appsService.getEndpoint()), ZeppOsSupport.this.appsService);
                put(Short.valueOf(ZeppOsSupport.this.logsService.getEndpoint()), ZeppOsSupport.this.logsService);
                put(Short.valueOf(ZeppOsSupport.this.displayItemsService.getEndpoint()), ZeppOsSupport.this.displayItemsService);
                put(Short.valueOf(ZeppOsSupport.this.httpService.getEndpoint()), ZeppOsSupport.this.httpService);
                put(Short.valueOf(ZeppOsSupport.this.remindersService.getEndpoint()), ZeppOsSupport.this.remindersService);
                put(Short.valueOf(ZeppOsSupport.this.loyaltyCardService.getEndpoint()), ZeppOsSupport.this.loyaltyCardService);
                put(Short.valueOf(ZeppOsSupport.this.musicService.getEndpoint()), ZeppOsSupport.this.musicService);
            }
        };
        this.findPhoneHandler = new Handler();
    }

    @Override // id.icapps.savera.service.devices.huami.HuamiSupport
    protected byte getAuthFlags() {
        return (byte) 0;
    }

    @Override // id.icapps.savera.service.devices.huami.HuamiSupport
    public byte getCryptFlags() {
        return Byte.MIN_VALUE;
    }

    @Override // id.icapps.savera.service.devices.huami.HuamiSupport, id.icapps.savera.service.btle.AbstractBTLEDeviceSupport
    public boolean getImplicitCallbackModify() {
        return false;
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    @Override // id.icapps.savera.service.devices.huami.HuamiSupport, id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSendConfiguration(String config) {
        char c;
        Prefs prefs = getDevicePrefs();
        switch (config.hashCode()) {
            case -1230286312:
                if (config.equals(ActivityUser.PREF_USER_GOAL_STANDING_TIME_HOURS)) {
                    c = 4;
                    break;
                }
                c = 65535;
                break;
            case -729419749:
                if (config.equals(ActivityUser.PREF_USER_GOAL_WEIGHT_KG)) {
                    c = 3;
                    break;
                }
                c = 65535;
                break;
            case 305136394:
                if (config.equals("fitness_goal")) {
                    c = 0;
                    break;
                }
                c = 65535;
                break;
            case 598378432:
                if (config.equals(ActivityUser.PREF_USER_SLEEP_DURATION)) {
                    c = 2;
                    break;
                }
                c = 65535;
                break;
            case 654166479:
                if (config.equals(ActivityUser.PREF_USER_GOAL_FAT_BURN_TIME_MINUTES)) {
                    c = 5;
                    break;
                }
                c = 65535;
                break;
            case 1575858128:
                if (config.equals(ActivityUser.PREF_USER_CALORIES_BURNT)) {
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
            case 2:
            case 3:
            case 4:
            case 5:
                TransactionBuilder builder = createTransactionBuilder("set fitness goal");
                setFitnessGoal(builder);
                builder.queue(getQueue());
                return;
            default:
                for (AbstractZeppOsService service : this.mServiceMap.values()) {
                    if (service.onSendConfiguration(config, prefs)) {
                        return;
                    }
                }
                LOG.warn("Unhandled config {}, will pass to HuamiSupport", config);
                super.onSendConfiguration(config);
                return;
        }
    }

    @Override // id.icapps.savera.service.devices.huami.HuamiSupport, id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onTestNewFunction() {
        setRawSensor(!this.rawSensor);
    }

    @Override // id.icapps.savera.service.devices.huami.HuamiSupport
    protected void acknowledgeFindPhone() {
        LOG.info("Acknowledging find phone");
        byte[] cmd = {18, 1};
        writeToChunked2021("ack find phone", (short) 26, cmd, true);
    }

    protected void stopFindPhone() {
        LOG.info("Stopping find phone");
        writeToChunked2021("found phone", (short) 26, (byte) 20, true);
    }

    @Override // id.icapps.savera.service.devices.huami.HuamiSupport, id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onFindDevice(boolean start) {
        if (getCoordinator().supportsContinuousFindDevice()) {
            sendFindDeviceCommand(start);
        } else {
            super.onFindDevice(start);
        }
    }

    @Override // id.icapps.savera.service.devices.huami.HuamiSupport
    protected void sendFindDeviceCommand(boolean start) {
        byte findBandCommand = start ? (byte) 3 : (byte) 6;
        LOG.info("Sending find band {}", Boolean.valueOf(start));
        try {
            TransactionBuilder builder = performInitialized("find huami 2021");
            writeToChunked2021(builder, (short) 26, findBandCommand, true);
            builder.queue(getQueue());
        } catch (IOException e) {
            LOG.error("error while sending find Huami 2021 device command", (Throwable) e);
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onFindPhone(boolean start) {
        LOG.info("Find phone: {}", Boolean.valueOf(start));
        this.findPhoneStarted = start;
        if (!start) {
            stopFindPhone();
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onScreenshotReq() {
        this.appsService.requestScreenshot();
    }

    @Override // id.icapps.savera.service.devices.huami.HuamiSupport, id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetHeartRateMeasurementInterval(int seconds) {
        int minuteInterval;
        if (seconds == -1) {
            minuteInterval = -1;
        } else {
            try {
                int minuteInterval2 = seconds / 60;
                minuteInterval = Math.max(0, Math.min(minuteInterval2, 120));
            } catch (IOException e) {
                C2505GB.toast(getContext(), "Error toggling heart measurement interval: " + e.getLocalizedMessage(), 1, 3);
                return;
            }
        }
        TransactionBuilder builder = performInitialized(String.format("set heart rate interval to: %d minutes", Integer.valueOf(minuteInterval)));
        setHeartrateMeasurementInterval(builder, minuteInterval);
        builder.queue(getQueue());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.service.devices.huami.HuamiSupport
    public ZeppOsSupport sendCalendarEvents(TransactionBuilder builder) {
        CalendarReceiver.forceSync();
        return this;
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onAddCalendarEvent(CalendarEventSpec calendarEventSpec) {
        this.calendarService.addEvent(calendarEventSpec);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onDeleteCalendarEvent(byte type, long id2) {
        this.calendarService.deleteEvent(type, id2);
    }

    @Override // id.icapps.savera.service.devices.huami.HuamiSupport, id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onHeartRateTest() {
        try {
            TransactionBuilder builder = performInitialized("HeartRateTest");
            enableNotifyHeartRateMeasurements(true, builder);
            builder.queue(getQueue());
        } catch (IOException e) {
            LOG.error("Unable to read heart rate from Huami 2021 device", (Throwable) e);
        }
    }

    @Override // id.icapps.savera.service.devices.huami.HuamiSupport, id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onEnableRealtimeHeartRateMeasurement(boolean enable) {
        byte hrcmd;
        if (!enable) {
            hrcmd = 0;
        } else if (this.heartRateRealtimeStarted == enable) {
            hrcmd = 2;
        } else {
            hrcmd = 1;
        }
        this.heartRateRealtimeStarted = enable;
        try {
            TransactionBuilder builder = performInitialized("Set realtime heart rate measurement = " + enable);
            enableNotifyHeartRateMeasurements(enable, builder);
            writeToChunked2021(builder, (short) 29, new byte[]{4, hrcmd}, false);
            builder.queue(getQueue());
            enableRealtimeSamplesTimer(enable);
        } catch (IOException e) {
            LOG.error("Unable to set realtime heart rate measurement", (Throwable) e);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.service.devices.huami.HuamiSupport
    public ZeppOsSupport requestBatteryInfo(TransactionBuilder builder) {
        LOG.debug("Requesting Battery Info");
        writeToChunked2021(builder, (short) 41, (byte) 3, false);
        return this;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.service.devices.huami.HuamiSupport
    public ZeppOsSupport setFitnessGoal(TransactionBuilder builder) {
        int goalSteps = GBApplication.getPrefs().getInt("fitness_goal", ActivityUser.defaultUserStepsGoal);
        int goalCalories = GBApplication.getPrefs().getInt(ActivityUser.PREF_USER_CALORIES_BURNT, ActivityUser.defaultUserCaloriesBurntGoal);
        int goalSleep = GBApplication.getPrefs().getInt(ActivityUser.PREF_USER_SLEEP_DURATION, 7);
        int goalWeight = GBApplication.getPrefs().getInt(ActivityUser.PREF_USER_GOAL_WEIGHT_KG, 70);
        int goalStandingTime = GBApplication.getPrefs().getInt(ActivityUser.PREF_USER_GOAL_STANDING_TIME_HOURS, 12);
        int goalFatBurnTime = GBApplication.getPrefs().getInt(ActivityUser.PREF_USER_GOAL_FAT_BURN_TIME_MINUTES, 30);
        LOG.info("Setting Fitness Goals to steps={}, calories={}, sleep={}, weight={}, standingTime={}, fatBurn={}", Integer.valueOf(goalSteps), Integer.valueOf(goalCalories), Integer.valueOf(goalSleep), Integer.valueOf(goalWeight), Integer.valueOf(goalStandingTime), Integer.valueOf(goalFatBurnTime));
        this.configService.newSetter().setInt(ZeppOsConfigService.ConfigArg.FITNESS_GOAL_STEPS, goalSteps).setShort(ZeppOsConfigService.ConfigArg.FITNESS_GOAL_CALORIES, (short) goalCalories).setShort(ZeppOsConfigService.ConfigArg.FITNESS_GOAL_SLEEP, (short) (goalSleep * 60)).setShort(ZeppOsConfigService.ConfigArg.FITNESS_GOAL_WEIGHT, (short) goalWeight).setShort(ZeppOsConfigService.ConfigArg.FITNESS_GOAL_STANDING_TIME, (short) goalStandingTime).setShort(ZeppOsConfigService.ConfigArg.FITNESS_GOAL_FAT_BURN_TIME, (short) goalFatBurnTime).write(builder);
        return this;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.service.devices.huami.HuamiSupport
    public ZeppOsSupport setUserInfo(TransactionBuilder builder) {
        byte genderByte;
        LOG.info("Attempting to set user info...");
        Prefs prefs = GBApplication.getPrefs();
        Prefs devicePrefs = getDevicePrefs();
        String alias = prefs.getString("mi_user_alias", null);
        ActivityUser activityUser = new ActivityUser();
        int height = activityUser.getHeightCm();
        int weight = activityUser.getWeightKg();
        LocalDate dateOfBirth = activityUser.getDateOfBirth();
        int birthYear = dateOfBirth.getYear();
        byte birthMonth = (byte) dateOfBirth.getMonthValue();
        byte birthDay = (byte) dateOfBirth.getDayOfMonth();
        String region = devicePrefs.getString(DeviceSettingsPreferenceConst.PREF_DEVICE_REGION, "unknown");
        if (alias != null && weight != 0 && height != 0) {
            if (birthYear != 0) {
                switch (activityUser.getGender()) {
                    case 0:
                        genderByte = 1;
                        break;
                    case 1:
                        genderByte = 0;
                        break;
                    default:
                        genderByte = 2;
                        break;
                }
                int userid = alias.hashCode();
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                try {
                    baos.write(1);
                    baos.write(new byte[]{79, 7, 0, 0});
                    baos.write(BLETypeConversions.fromUint16(birthYear));
                    baos.write(birthMonth);
                    baos.write(birthDay);
                    baos.write(genderByte);
                    baos.write(BLETypeConversions.fromUint16(height));
                    baos.write(BLETypeConversions.fromUint16(weight * 200));
                    try {
                        baos.write(BLETypeConversions.fromUint64(userid));
                        baos.write(region.getBytes(StandardCharsets.UTF_8));
                        baos.write(0);
                        baos.write(9);
                        baos.write(alias.getBytes(StandardCharsets.UTF_8));
                        baos.write(0);
                    } catch (Exception e) {
                        e = e;
                    }
                } catch (Exception e2) {
                    e = e2;
                }
                try {
                    writeToChunked2021(builder, (short) 23, baos.toByteArray(), true);
                } catch (Exception e3) {
                    e = e3;
                    LOG.error("Failed to send user info", (Throwable) e);
                    return this;
                }
                return this;
            }
        }
        LOG.warn("Unable to set user info, make sure it is set up");
        return this;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.service.devices.huami.HuamiSupport
    public ZeppOsSupport setPassword(TransactionBuilder builder) {
        boolean passwordEnabled = HuamiCoordinator.getPasswordEnabled(this.gbDevice.getAddress());
        String password = HuamiCoordinator.getPassword(this.gbDevice.getAddress());
        LOG.info("Setting password: {}, {}", Boolean.valueOf(passwordEnabled), password);
        if (password == null || password.isEmpty()) {
            LOG.warn("Invalid password: {}", password);
            return this;
        }
        this.configService.newSetter().setBoolean(ZeppOsConfigService.ConfigArg.PASSWORD_ENABLED, passwordEnabled).setString(ZeppOsConfigService.ConfigArg.PASSWORD_TEXT, password).write(builder);
        return this;
    }

    @Override // id.icapps.savera.service.devices.huami.HuamiSupport
    protected void queueAlarm(Alarm alarm, TransactionBuilder builder) {
        this.alarmsService.sendAlarm(alarm, builder);
    }

    @Override // id.icapps.savera.service.devices.huami.HuamiSupport, id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetCallState(CallSpec callSpec) {
        this.notificationService.setCallState(callSpec);
    }

    @Override // id.icapps.savera.service.devices.huami.HuamiSupport, id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onNotification(NotificationSpec notificationSpec) {
        this.notificationService.sendNotification(notificationSpec);
    }

    @Override // id.icapps.savera.service.devices.huami.HuamiSupport, id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetReminders(ArrayList<? extends Reminder> reminders) {
        try {
            TransactionBuilder builder = performInitialized("onSetReminders");
            this.remindersService.sendReminders(builder, reminders);
            builder.queue(getQueue());
        } catch (IOException e) {
            LOG.error("Unable to send reminders to device", (Throwable) e);
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetLoyaltyCards(ArrayList<LoyaltyCard> cards) {
        this.loyaltyCardService.setCards(cards);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetContacts(ArrayList<? extends Contact> contacts) {
        this.contactsService.setContacts(contacts);
    }

    @Override // id.icapps.savera.service.devices.huami.HuamiSupport
    protected boolean isWorldClocksEncrypted() {
        return true;
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onDeleteNotification(int id2) {
        this.notificationService.deleteNotification(id2);
    }

    @Override // id.icapps.savera.service.devices.huami.HuamiSupport
    protected void sendPhoneGps(HuamiPhoneGpsStatus status, Location location) {
        byte[] locationBytes = encodePhoneGpsPayload(status, location);
        ByteBuffer buf = ByteBuffer.allocate(locationBytes.length + 2);
        buf.order(ByteOrder.LITTLE_ENDIAN);
        buf.put((byte) 4);
        buf.put((byte) 0);
        buf.put(locationBytes);
        writeToChunked2021("send phone gps", (short) 25, buf.array(), true);
    }

    @Override // id.icapps.savera.service.devices.huami.HuamiSupport, id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetCannedMessages(CannedMessagesSpec cannedMessagesSpec) {
        this.cannedMessagesService.setCannedMessages(cannedMessagesSpec);
    }

    @Override // id.icapps.savera.service.devices.huami.HuamiSupport, id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetPhoneVolume(float volume) {
        this.musicService.sendVolume(volume);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.service.devices.huami.HuamiSupport
    public void sendMusicStateToDevice(MusicSpec musicSpec, MusicStateSpec musicStateSpec) {
        this.musicService.sendMusicState(musicSpec, musicStateSpec);
    }

    @Override // id.icapps.savera.service.devices.huami.HuamiSupport, id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onEnableRealtimeSteps(boolean enable) {
        byte[] cmd = {5, bool(enable)};
        writeToChunked2021("toggle realtime steps", (short) 22, cmd, false);
    }

    @Override // id.icapps.savera.service.devices.huami.HuamiSupport
    public UpdateFirmwareOperation createUpdateFirmwareOperation(Uri uri) {
        throw new UnsupportedOperationException("this method should not be used");
    }

    @Override // id.icapps.savera.service.devices.huami.HuamiSupport, id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onInstallApp(Uri uri) {
        ZeppOsAgpsInstallHandler agpsHandler = new ZeppOsAgpsInstallHandler(uri, getContext());
        if (agpsHandler.isValid()) {
            try {
                if (getCoordinator().sendAgpsAsFileTransfer()) {
                    LOG.info("Sending AGPS as file transfer");
                    if (getMTU() == 23) {
                        LOG.warn("MTU of {} is too low for AGPS file transfer", Integer.valueOf(getMTU()));
                        handleGBDeviceEvent(new GBDeviceEventDisplayMessage(getContext().getString(C1661R.string.updatefirmwareoperation_failed_low_mtu, Integer.valueOf(getMTU())), 1, 2));
                        return;
                    } else {
                        new ZeppOsAgpsUpdateOperation(this, agpsHandler.getFile(), this.agpsService, this.fileTransferService, this.configService).perform();
                        return;
                    }
                }
                LOG.info("Sending AGPS as firmware update");
                File cacheDir = getContext().getCacheDir();
                File agpsCacheDir = new File(cacheDir, "zepp-os-agps");
                agpsCacheDir.mkdir();
                File uihhFile = new File(agpsCacheDir, "epo-agps.uihh");
                try {
                    FileOutputStream outputStream = new FileOutputStream(uihhFile);
                    try {
                        outputStream.write(agpsHandler.getFile().getUihhBytes());
                        outputStream.close();
                        new ZeppOsFirmwareUpdateOperation(Uri.parse(uihhFile.toURI().toString()), this).perform();
                        return;
                    } catch (Throwable th) {
                        try {
                            outputStream.close();
                        } catch (Throwable th2) {
                            th.addSuppressed(th2);
                        }
                        throw th;
                    }
                } catch (IOException e) {
                    LOG.error("Failed to write agps bytes to temporary uihhFile", (Throwable) e);
                    return;
                }
            } catch (Exception e2) {
                C2505GB.toast(getContext(), "AGPS install error: " + e2.getMessage(), 1, 3, e2);
                return;
            }
        }
        ZeppOsGpxRouteInstallHandler gpxRouteHandler = new ZeppOsGpxRouteInstallHandler(uri, getContext());
        if (gpxRouteHandler.isValid()) {
            try {
                new ZeppOsGpxRouteUploadOperation(this, gpxRouteHandler.getFile(), this.fileTransferService).perform();
                return;
            } catch (Exception e3) {
                C2505GB.toast(getContext(), "Gpx install error: " + e3.getMessage(), 1, 3, e3);
                return;
            }
        }
        try {
            new ZeppOsFirmwareUpdateOperation(uri, this).perform();
        } catch (IOException ex) {
            C2505GB.toast(getContext(), "Firmware install error: " + ex.getMessage(), 1, 3, ex);
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onAppInfoReq() {
        GBDeviceEventAppInfo appInfoCmd = new GBDeviceEventAppInfo();
        List<GBDeviceApp> appsFull = new ArrayList<>();
        Map<UUID, GBDeviceApp> watchfacesById = new HashMap<>();
        List<GBDeviceApp> watchfaces = this.watchfaceService.getWatchfaces();
        for (GBDeviceApp watchface : watchfaces) {
            watchfacesById.put(watchface.getUUID(), watchface);
        }
        List<GBDeviceApp> apps = this.appsService.getApps();
        for (GBDeviceApp app : apps) {
            GBDeviceApp watchface2 = watchfacesById.get(app.getUUID());
            if (watchface2 != null) {
                appsFull.add(new GBDeviceApp(watchface2.getUUID(), watchface2.getName(), watchface2.getCreator(), app.getVersion(), GBDeviceApp.Type.WATCHFACE));
            } else {
                appsFull.add(new GBDeviceApp(app.getUUID(), app.getName(), app.getCreator(), app.getVersion(), GBDeviceApp.Type.APP_GENERIC));
            }
        }
        appInfoCmd.apps = (GBDeviceApp[]) appsFull.toArray(new GBDeviceApp[0]);
        evaluateGBDeviceEvent(appInfoCmd);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onAppStart(UUID uuid, boolean start) {
        if (start) {
            this.watchfaceService.setWatchface(uuid);
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onAppDelete(UUID uuid) {
        this.appsService.deleteApp(uuid);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.service.devices.huami.HuamiSupport
    public ZeppOsSupport setHeartrateSleepSupport(TransactionBuilder builder) {
        boolean enableHrSleepSupport = MiBandCoordinator.getHeartrateSleepSupport(this.gbDevice.getAddress());
        this.configService.newSetter().setBoolean(ZeppOsConfigService.ConfigArg.SLEEP_HIGH_ACCURACY_MONITORING, enableHrSleepSupport).write(builder);
        return this;
    }

    @Override // id.icapps.savera.service.devices.huami.HuamiSupport
    public byte[] getTimeBytes(Calendar calendar, TimeUnit precision) {
        byte[] bytes = BLETypeConversions.shortCalendarToRawBytes(calendar);
        if (precision != TimeUnit.MINUTES && precision != TimeUnit.SECONDS) {
            throw new IllegalArgumentException("Unsupported precision, only MINUTES and SECONDS are supported");
        }
        byte seconds = precision == TimeUnit.SECONDS ? BLETypeConversions.fromUint8(calendar.get(13)) : (byte) 0;
        byte tz = BLETypeConversions.mapTimeZone(calendar, 1);
        return BLETypeConversions.join(bytes, new byte[]{seconds, tz});
    }

    @Override // id.icapps.savera.service.devices.huami.HuamiSupport
    public ZeppOsSupport setCurrentTimeWithService(TransactionBuilder builder) {
        Calendar timestamp = createCalendar();
        byte[] year = BLETypeConversions.fromUint16(timestamp.get(1));
        byte[] cmd = {year[0], year[1], BLETypeConversions.fromUint8(timestamp.get(2) + 1), BLETypeConversions.fromUint8(timestamp.get(5)), BLETypeConversions.fromUint8(timestamp.get(11)), BLETypeConversions.fromUint8(timestamp.get(12)), BLETypeConversions.fromUint8(timestamp.get(13)), BLETypeConversions.fromUint8(timestamp.get(7) - 1), 0, 8, BLETypeConversions.mapTimeZone(timestamp, 1)};
        builder.write(getCharacteristic(GattCharacteristic.UUID_CHARACTERISTIC_CURRENT_TIME), cmd);
        return this;
    }

    @Override // id.icapps.savera.service.devices.huami.HuamiSupport
    public HuamiSupport enableNotifications(TransactionBuilder builder, boolean enable) {
        builder.notify(getCharacteristic(HuamiService.UUID_CHARACTERISTIC_CHUNKEDTRANSFER_2021_READ), enable);
        return this;
    }

    @Override // id.icapps.savera.service.devices.huami.HuamiSupport
    public ZeppOsSupport enableFurtherNotifications(TransactionBuilder builder, boolean enable) {
        return this;
    }

    @Override // id.icapps.savera.service.devices.huami.HuamiSupport
    protected HuamiSupport setHeartrateMeasurementInterval(TransactionBuilder builder, int minutes) {
        this.configService.newSetter().setByte(ZeppOsConfigService.ConfigArg.HEART_RATE_ALL_DAY_MONITORING, (byte) minutes).write(builder);
        return this;
    }

    @Override // id.icapps.savera.service.devices.huami.HuamiSupport
    protected boolean supportsDeviceDefaultVibrationProfiles() {
        return true;
    }

    @Override // id.icapps.savera.service.devices.huami.HuamiSupport
    protected void setVibrationPattern(TransactionBuilder transactionBuilder, HuamiVibrationPatternNotificationType huamiVibrationPatternNotificationType, boolean z, VibrationProfile vibrationProfile) {
        List<Short> truncateVibrationsOnOff = truncateVibrationsOnOff(vibrationProfile, 10000);
        ByteBuffer allocate = ByteBuffer.allocate((truncateVibrationsOnOff.size() * 2) + 5);
        allocate.order(ByteOrder.LITTLE_ENDIAN);
        allocate.put((byte) 3);
        allocate.put(huamiVibrationPatternNotificationType.getCode());
        allocate.put((byte) (vibrationProfile != null ? 1 : 0));
        allocate.put(z ? (byte) 1 : (byte) 0);
        allocate.put((byte) (truncateVibrationsOnOff.size() / 2));
        Iterator<Short> it = truncateVibrationsOnOff.iterator();
        while (it.hasNext()) {
            allocate.putShort(it.next().shortValue());
        }
        writeToChunked2021(transactionBuilder, (short) 24, allocate.array(), true);
    }

    @Override // id.icapps.savera.service.devices.huami.HuamiSupport, id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSendWeather(ArrayList<WeatherSpec> weatherSpecs) {
        WeatherSpec weatherSpec = weatherSpecs.get(0);
        String locationKey = "1.234,-5.678,xiaomi_accu:" + System.currentTimeMillis();
        String locationName = weatherSpec.location;
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            baos.write(9);
            baos.write(2);
            baos.write(0);
            baos.write(0);
            baos.write(0);
            baos.write(locationKey.getBytes(StandardCharsets.UTF_8));
            baos.write(0);
            baos.write(locationName.getBytes(StandardCharsets.UTF_8));
            baos.write(0);
            TransactionBuilder builder = performInitialized("set weather location");
            writeToChunked2021(builder, (short) 14, baos.toByteArray(), false);
            builder.queue(getQueue());
        } catch (Exception e) {
            LOG.error("Failed to set weather location", (Throwable) e);
        }
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSleepAsAndroidAction(String action, Bundle extras) {
        char c;
        try {
            this.sleepAsAndroidSender.validateAction(action);
            switch (action.hashCode()) {
                case -2054624687:
                    if (action.equals(SleepAsAndroidAction.SET_SUSPENDED)) {
                        c = 3;
                        break;
                    }
                    c = 65535;
                    break;
                case -1934775263:
                    if (action.equals(SleepAsAndroidAction.START_TRACKING)) {
                        c = 1;
                        break;
                    }
                    c = 65535;
                    break;
                case -1921058751:
                    if (action.equals(SleepAsAndroidAction.STOP_ALARM)) {
                        c = '\b';
                        break;
                    }
                    c = 65535;
                    break;
                case -1854596123:
                    if (action.equals(SleepAsAndroidAction.CHECK_CONNECTED)) {
                        c = 0;
                        break;
                    }
                    c = 65535;
                    break;
                case -1021645561:
                    if (action.equals(SleepAsAndroidAction.START_ALARM)) {
                        c = '\t';
                        break;
                    }
                    c = 65535;
                    break;
                case -923916864:
                    if (action.equals(SleepAsAndroidAction.SHOW_NOTIFICATION)) {
                        c = 6;
                        break;
                    }
                    c = 65535;
                    break;
                case -52158809:
                    if (action.equals(SleepAsAndroidAction.STOP_TRACKING)) {
                        c = 2;
                        break;
                    }
                    c = 65535;
                    break;
                case -34004780:
                    if (action.equals(SleepAsAndroidAction.HINT)) {
                        c = 5;
                        break;
                    }
                    c = 65535;
                    break;
                case 463493168:
                    if (action.equals(SleepAsAndroidAction.SET_BATCH_SIZE)) {
                        c = 4;
                        break;
                    }
                    c = 65535;
                    break;
                case 865944712:
                    if (action.equals(SleepAsAndroidAction.UPDATE_ALARM)) {
                        c = 7;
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
                    this.sleepAsAndroidSender.confirmConnected();
                    return;
                case 1:
                    enableRealtimeHeartRateMeasurement(true);
                    enableRawSensor(true);
                    this.sleepAsAndroidSender.startTracking();
                    return;
                case 2:
                    enableRealtimeHeartRateMeasurement(false);
                    enableRawSensor(false);
                    this.sleepAsAndroidSender.stopTracking();
                    return;
                case 3:
                    boolean suspended = extras.getBoolean(DebugCoroutineInfoImplKt.SUSPENDED, false);
                    setRawSensor(!suspended);
                    enableRealtimeSamplesTimer(!suspended);
                    this.sleepAsAndroidSender.pauseTracking(suspended);
                    return;
                case 4:
                    long batchSize = extras.getLong("SIZE", 12L);
                    this.sleepAsAndroidSender.setBatchSize(batchSize);
                    return;
                case 5:
                    int repeat = extras.getInt("REPEAT");
                    for (int i = 0; i < repeat; i++) {
                        sendFindDeviceCommand(true);
                        try {
                            Thread.sleep(500L);
                            sendFindDeviceCommand(false);
                        } catch (InterruptedException e) {
                            throw new RuntimeException(e);
                        }
                    }
                    return;
                case 6:
                    NotificationSpec notificationSpec = new NotificationSpec();
                    notificationSpec.title = extras.getString("TITLE");
                    notificationSpec.body = extras.getString("BODY");
                    this.notificationService.sendNotification(notificationSpec);
                    return;
                case 7:
                    long alarmTimestamp = extras.getLong("TIMESTAMP");
                    setSleepAsAndroidAlarm(alarmTimestamp);
                    return;
                case '\b':
                case '\t':
                    return;
                default:
                    LOG.warn("Received unsupported " + action);
                    return;
            }
        } catch (UnsupportedOperationException e2) {
        }
    }

    private void setSleepAsAndroidAlarm(long alarmTimestamp) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(new Timestamp(alarmTimestamp).getTime());
        Alarm alarm = AlarmUtils.createSingleShot(SleepAsAndroidSender.getAlarmSlot(), false, false, calendar);
        ArrayList<Alarm> alarms = new ArrayList<>(1);
        alarms.add(alarm);
        GBApplication.deviceService(this.gbDevice).onSetAlarms(alarms);
    }

    private ScheduledExecutorService startRealtimeHeartRateMeasurement() {
        ScheduledExecutorService service = Executors.newSingleThreadScheduledExecutor();
        service.scheduleAtFixedRate(new Runnable() { // from class: id.icapps.savera.service.devices.huami.zeppos.ZeppOsSupport.2
            @Override // java.lang.Runnable
            public void run() {
                if (ZeppOsSupport.this.heartRateRealtimeStarted) {
                    ZeppOsSupport.this.onEnableRealtimeHeartRateMeasurement(true);
                }
            }
        }, 0L, 1000L, TimeUnit.MILLISECONDS);
        return service;
    }

    private void stopRealtimeHeartRateMeasurement() {
        if (this.heartRateRealtimeScheduler != null) {
            this.heartRateRealtimeScheduler.shutdown();
            this.heartRateRealtimeScheduler = null;
        }
    }

    private void enableRealtimeHeartRateMeasurement(boolean enable) {
        onEnableRealtimeHeartRateMeasurement(enable);
        if (enable) {
            this.heartRateRealtimeScheduler = startRealtimeHeartRateMeasurement();
        } else {
            stopRealtimeHeartRateMeasurement();
        }
    }

    private void stopRawSensors() {
        if (this.rawSensorScheduler != null) {
            this.rawSensorScheduler.shutdown();
            this.rawSensorScheduler = null;
        }
    }

    private ScheduledExecutorService startRawSensors() {
        ScheduledExecutorService service = Executors.newSingleThreadScheduledExecutor();
        service.scheduleAtFixedRate(new Runnable() { // from class: id.icapps.savera.service.devices.huami.zeppos.ZeppOsSupport.3
            @Override // java.lang.Runnable
            public void run() {
                if (ZeppOsSupport.this.rawSensor) {
                    ZeppOsSupport.this.setRawSensor(true);
                }
            }
        }, 0L, AbstractComponentTracker.LINGERING_TIMEOUT, TimeUnit.MILLISECONDS);
        return service;
    }

    private void enableRawSensor(boolean enable) {
        setRawSensor(enable);
        if (enable) {
            this.rawSensorScheduler = startRawSensors();
        } else {
            stopRawSensors();
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.service.devices.huami.HuamiSupport
    public ZeppOsSupport setTimeFormat(TransactionBuilder builder) {
        getDevicePrefs().getTimeFormat();
        LOG.warn("setDateTime is disabled");
        return this;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.service.devices.huami.HuamiSupport
    public ZeppOsSupport setDistanceUnit(TransactionBuilder builder) {
        byte unitByte;
        MiBandConst.DistanceUnit unit = HuamiCoordinator.getDistanceUnit();
        LOG.info("Setting distance unit to {}", unit);
        switch (unit) {
            case IMPERIAL:
                unitByte = 1;
                break;
            default:
                unitByte = 0;
                break;
        }
        this.configService.newSetter().setByte(ZeppOsConfigService.ConfigArg.TEMPERATURE_UNIT, unitByte).write(builder);
        return this;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.service.devices.huami.HuamiSupport
    public ZeppOsSupport setLanguage(TransactionBuilder builder) {
        String localeString = GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()).getString(DeviceSettingsPreferenceConst.PREF_LANGUAGE, "auto");
        LOG.info("Setting device language to {}", localeString);
        this.configService.newSetter().setByte(ZeppOsConfigService.ConfigArg.LANGUAGE, getLanguageId()).setBoolean(ZeppOsConfigService.ConfigArg.LANGUAGE_FOLLOW_PHONE, localeString.equals("auto")).write(builder);
        return this;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.service.devices.huami.HuamiSupport
    public void writeToChunked(TransactionBuilder builder, int type, byte[] data) {
        LOG.warn("writeToChunked is not supported");
    }

    @Override // id.icapps.savera.service.devices.huami.HuamiSupport
    protected void writeToChunkedOld(TransactionBuilder builder, int type, byte[] data) {
        LOG.warn("writeToChunkedOld is not supported");
    }

    @Override // id.icapps.savera.service.devices.huami.HuamiSupport
    public void writeToChunked2021(TransactionBuilder builder, short endpoint, byte[] data, boolean encryptIgnored) {
        this.huami2021ChunkedEncoder.write(builder, endpoint, data, force2021Protocol(), this.mIsEncrypted.contains(Short.valueOf(endpoint)));
    }

    @Override // id.icapps.savera.service.devices.huami.HuamiSupport
    public void writeToConfiguration(TransactionBuilder builder, byte[] data) {
        LOG.warn("writeToConfiguration is not supported");
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.service.devices.huami.HuamiSupport
    public ZeppOsSupport requestGPSVersion(TransactionBuilder builder) {
        LOG.warn("Request GPS version not implemented");
        return this;
    }

    public void requestDisplayItems(TransactionBuilder builder) {
        this.displayItemsService.requestItems(builder, (byte) 1);
    }

    public void requestApps(TransactionBuilder builder) {
        this.appsService.requestApps(builder);
    }

    public void requestWatchfaces(TransactionBuilder builder) {
        this.watchfaceService.requestWatchfaces(builder);
        this.watchfaceService.requestCurrentWatchface(builder);
    }

    protected void requestMTU(TransactionBuilder builder) {
        writeToChunked2021(builder, (short) 21, (byte) 1, false);
    }

    @Override // id.icapps.savera.service.devices.huami.HuamiSupport
    public void phase2Initialize(TransactionBuilder builder) {
        LOG.info("2021 phase2Initialize...");
        requestMTU(builder);
        requestBatteryInfo(builder);
        GBDeviceEventUpdatePreferences evt = new GBDeviceEventUpdatePreferences().withPreference(DeviceSettingsPreferenceConst.WIFI_HOTSPOT_STATUS, null).withPreference(DeviceSettingsPreferenceConst.FTP_SERVER_ADDRESS, null).withPreference(DeviceSettingsPreferenceConst.FTP_SERVER_USERNAME, null).withPreference(DeviceSettingsPreferenceConst.FTP_SERVER_STATUS, null);
        evaluateGBDeviceEvent(evt);
    }

    @Override // id.icapps.savera.service.devices.huami.HuamiSupport
    public void phase3Initialize(TransactionBuilder builder) {
        LOG.info("2021 phase3Initialize...");
        this.mSupportedServices.clear();
        this.mIsEncrypted.clear();
        this.servicesService.requestServices(builder);
    }

    @Override // id.icapps.savera.service.devices.huami.HuamiSupport
    @Deprecated
    public HuamiFWHelper createFWHelper(Uri uri, Context context) throws IOException {
        throw new UnsupportedOperationException("This function should not be used for Zepp OS devices");
    }

    public void addSupportedService(short endpoint, boolean encrypted) {
        this.mSupportedServices.add(Short.valueOf(endpoint));
        if (encrypted) {
            this.mIsEncrypted.add(Short.valueOf(endpoint));
        }
    }

    public void initializeServices() {
        LOG.info("2021 initializeServices...");
        try {
            TransactionBuilder builder = createTransactionBuilder("initialize services");
            ZeppOsCoordinator coordinator = getCoordinator();
            setUserInfo(builder);
            for (HuamiVibrationPatternNotificationType type : coordinator.getVibrationPatternNotificationTypes(this.gbDevice)) {
                String typeKey = type.name().toLowerCase(Locale.ROOT);
                setVibrationPattern(builder, HuamiConst.PREF_HUAMI_VIBRATION_PROFILE_PREFIX + typeKey);
            }
            this.cannedMessagesService.requestCannedMessages(builder);
            this.alarmsService.requestAlarms(builder);
            for (AbstractZeppOsService service : this.mServiceMap.values()) {
                if (this.mSupportedServices.contains(Short.valueOf(service.getEndpoint()))) {
                    service.initialize(builder);
                }
            }
            if (coordinator.supportsBluetoothPhoneCalls(this.gbDevice)) {
                this.phoneService.requestCapabilities(builder);
                this.phoneService.requestEnabled(builder);
            }
            builder.queue(getQueue());
        } catch (Exception e) {
            LOG.error("failed initializing device", (Throwable) e);
        }
    }

    public AbstractZeppOsService getService(short endpoint) {
        return this.mServiceMap.get(Short.valueOf(endpoint));
    }

    @Override // id.icapps.savera.service.devices.huami.HuamiSupport
    public int getActivitySampleSize() {
        return 8;
    }

    @Override // id.icapps.savera.service.devices.huami.HuamiSupport
    public boolean force2021Protocol() {
        return true;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.service.devices.huami.HuamiSupport
    public ZeppOsCoordinator getCoordinator() {
        return (ZeppOsCoordinator) this.gbDevice.getDeviceCoordinator();
    }

    @Override // id.icapps.savera.service.devices.huami.HuamiSupport
    protected void setRawSensor(boolean enable) {
        LOG.info("Set raw sensor to {}", Boolean.valueOf(enable));
        this.rawSensor = enable;
        try {
            TransactionBuilder builder = performInitialized("set raw sensor");
            if (enable) {
                builder.write(getCharacteristic(HuamiService.UUID_CHARACTERISTIC_RAW_SENSOR_CONTROL), Huami2021Service.CMD_RAW_SENSOR_START_1);
                builder.write(getCharacteristic(HuamiService.UUID_CHARACTERISTIC_RAW_SENSOR_CONTROL), Huami2021Service.CMD_RAW_SENSOR_START_2);
                builder.write(getCharacteristic(HuamiService.UUID_CHARACTERISTIC_RAW_SENSOR_CONTROL), Huami2021Service.CMD_RAW_SENSOR_START_3);
            } else {
                builder.write(getCharacteristic(HuamiService.UUID_CHARACTERISTIC_RAW_SENSOR_CONTROL), Huami2021Service.CMD_RAW_SENSOR_STOP);
            }
            builder.notify(getCharacteristic(HuamiService.UUID_CHARACTERISTIC_RAW_SENSOR_DATA), enable);
            builder.queue(getQueue());
        } catch (IOException e) {
            LOG.error("Unable to set raw sensor", (Throwable) e);
        }
    }

    @Override // id.icapps.savera.service.devices.huami.HuamiSupport
    protected void handleRawSensorData(byte[] value) {
        float scaleFactor = 4100.0f;
        ByteBuffer buf = ByteBuffer.wrap(value).order(ByteOrder.LITTLE_ENDIAN);
        byte type = buf.get();
        int index = buf.get() & 255;
        int i = 3;
        if (type != 0) {
            if (type == 1) {
                if ((value.length - 2) % 4 != 0) {
                    LOG.warn("Raw sensor value for type 1 not divisible by 4");
                    return;
                }
                for (int i2 = 2; i2 < value.length; i2 += 4) {
                    int val = BLETypeConversions.toUint32(value, i2);
                    LOG.info("Raw sensor 1: {}", Integer.valueOf(val));
                }
                return;
            }
            if (type == 7) {
                int targetType = buf.get() & 255;
                long tsMillis = buf.getLong();
                LOG.debug("Raw sensor timestamp for type={} index={}: {}", Integer.valueOf(targetType), Integer.valueOf(index), new Date(tsMillis));
                return;
            }
            LOG.warn("Unknown raw sensor type: {}", C2505GB.hexdump(value));
            return;
        }
        if ((value.length - 2) % 6 != 0) {
            LOG.warn("Raw sensor value for type 0 not divisible by 6");
            return;
        }
        int i3 = 2;
        while (i3 < value.length) {
            int x = (BLETypeConversions.toUint16(value, i3) << 16) >> 16;
            int y = (BLETypeConversions.toUint16(value, i3 + 2) << 16) >> 16;
            int z = (BLETypeConversions.toUint16(value, i3 + 4) << 16) >> 16;
            float gx = (x * (-9.81f)) / 4100.0f;
            float gy = (y * (-9.81f)) / 4100.0f;
            float gz = (z * (-9.81f)) / 4100.0f;
            this.sleepAsAndroidSender.onAccelChanged(gx, gy, gz);
            Logger logger = LOG;
            Float valueOf = Float.valueOf(gx);
            Float valueOf2 = Float.valueOf(gy);
            Float valueOf3 = Float.valueOf(gz);
            float scaleFactor2 = scaleFactor;
            Object[] objArr = new Object[i];
            objArr[0] = valueOf;
            objArr[1] = valueOf2;
            objArr[2] = valueOf3;
            logger.info("Raw sensor g: x={} y={} z={}", objArr);
            i3 += 6;
            scaleFactor = scaleFactor2;
            i = 3;
        }
    }

    @Override // id.icapps.savera.service.devices.huami.HuamiSupport, id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
        UUID characteristicUUID = characteristic.getUuid();
        if (HuamiService.UUID_CHARACTERISTIC_ZEPP_OS_FILE_TRANSFER_V3.equals(characteristicUUID)) {
            this.fileTransferService.onCharacteristicChanged(characteristic.getValue());
            return true;
        }
        return super.onCharacteristicChanged(gatt, characteristic);
    }

    @Override // id.icapps.savera.service.devices.huami.HuamiSupport, id.icapps.savera.service.devices.huami.Huami2021Handler
    public void handle2021Payload(short type, byte[] payload) {
        if (payload == null || payload.length == 0) {
            LOG.warn("Empty or null payload for {}", String.format("0x%04x", Short.valueOf(type)));
            return;
        }
        AbstractZeppOsService service = this.mServiceMap.get(Short.valueOf(type));
        if (service != null) {
            service.handlePayload(payload);
            return;
        }
        switch (type) {
            case 14:
                handle2021Weather(payload);
                return;
            case 21:
                handle2021Connection(payload);
                return;
            case 22:
                handle2021Steps(payload);
                return;
            case 23:
                handle2021UserInfo(payload);
                return;
            case 24:
                handle2021VibrationPatterns(payload);
                return;
            case 25:
                handle2021Workout(payload);
                return;
            case 26:
                handle2021FindDevice(payload);
                return;
            case 29:
                handle2021HeartRate(payload);
                return;
            case 41:
                handle2021Battery(payload);
                return;
            case PebbleIconID.NOTIFICATION_INSTAGRAM /* 59 */:
                handle2021SilentMode(payload);
                return;
            case 130:
                LOG.warn("Unexpected auth payload {}", C2505GB.hexdump(payload));
                return;
            case 144:
                LOG.warn("Unexpected compat payload {}", C2505GB.hexdump(payload));
                return;
            default:
                LOG.warn("Unhandled 2021 payload {}", String.format("0x%04x", Short.valueOf(type)));
                return;
        }
    }

    protected void handle2021Workout(byte[] payload) {
        ActivityKind activityKind;
        switch (payload[0]) {
            case 17:
                switch (payload[1]) {
                    case 1:
                        LOG.info("Workout Start");
                        onWorkoutStart();
                        return;
                    case 4:
                        LOG.info("Workout End");
                        onWorkoutEnd();
                        return;
                    default:
                        LOG.warn("Unexpected workout status {}", String.format("0x%02x", Byte.valueOf(payload[1])));
                        return;
                }
            case 32:
                ZeppOsActivityType activityType = ZeppOsActivityType.fromCode(payload[3]);
                boolean workoutNeedsGps = payload[2] == 1;
                if (activityType == null) {
                    LOG.warn("Unknown workout activity type {}", String.format("0x%x", Byte.valueOf(payload[3])));
                    activityKind = ActivityKind.UNKNOWN;
                } else {
                    activityKind = activityType.toActivityKind();
                }
                LOG.info("Workout starting on band: {}, needs gps = {}", activityType, Boolean.valueOf(workoutNeedsGps));
                onWorkoutOpen(workoutNeedsGps, activityKind);
                return;
            default:
                LOG.warn("Unexpected workout byte {}", String.format("0x%02x", Byte.valueOf(payload[0])));
                return;
        }
    }

    protected void handle2021FindDevice(byte[] payload) {
        final GBDeviceEventFindPhone findPhoneEvent = new GBDeviceEventFindPhone();
        switch (payload[0]) {
            case 4:
                LOG.info("Band acknowledged find band command");
                return;
            case 7:
                LOG.info("Find Band Stop from Band");
                return;
            case 17:
                LOG.info("Find Phone Start");
                acknowledgeFindPhone();
                this.findPhoneHandler.postDelayed(new Runnable() { // from class: id.icapps.savera.service.devices.huami.zeppos.ZeppOsSupport$$ExternalSyntheticLambda0
                    @Override // java.lang.Runnable
                    public final void run() {
                        ZeppOsSupport.this.m620xad299b32(findPhoneEvent);
                    }
                }, 1500L);
                return;
            case 19:
                LOG.info("Find Phone Stop");
                findPhoneEvent.event = GBDeviceEventFindPhone.Event.STOP;
                evaluateGBDeviceEvent(findPhoneEvent);
                return;
            case 21:
                this.findPhoneHandler.removeCallbacksAndMessages(null);
                int mode = payload[1] & 255;
                LOG.info("Find Phone Mode: {}", Integer.valueOf(mode));
                if (this.findPhoneStarted) {
                    findPhoneEvent.event = mode == 1 ? GBDeviceEventFindPhone.Event.RING : GBDeviceEventFindPhone.Event.VIBRATE;
                } else {
                    findPhoneEvent.event = mode == 1 ? GBDeviceEventFindPhone.Event.START : GBDeviceEventFindPhone.Event.START_VIBRATE;
                }
                evaluateGBDeviceEvent(findPhoneEvent);
                return;
            default:
                LOG.warn("Unexpected find phone byte {}", String.format("0x%02x", Byte.valueOf(payload[0])));
                return;
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$handle2021FindDevice$0$id-icapps-savera-service-devices-huami-zeppos-ZeppOsSupport */
    public /* synthetic */ void m620xad299b32(GBDeviceEventFindPhone findPhoneEvent) {
        findPhoneEvent.event = GBDeviceEventFindPhone.Event.START;
        evaluateGBDeviceEvent(findPhoneEvent);
    }

    protected void handle2021HeartRate(byte[] payload) {
        switch (payload[0]) {
            case 5:
                LOG.info("Band acknowledged heart rate command, status = {}", Byte.valueOf(payload[1]));
                return;
            case 6:
                switch (payload[1]) {
                    case 0:
                        LOG.info("Woke up");
                        processDeviceEvent(2);
                        return;
                    case 1:
                        LOG.info("Fell asleep");
                        processDeviceEvent(1);
                        return;
                    default:
                        LOG.warn("Unexpected sleep byte {}", String.format("0x%02x", Byte.valueOf(payload[1])));
                        return;
                }
            default:
                LOG.warn("Unexpected heart rate byte {}", String.format("0x%02x", Byte.valueOf(payload[0])));
                return;
        }
    }

    protected void handle2021Weather(byte[] payload) {
        switch (payload[0]) {
            case 10:
                LOG.info("Weather default location ACK, status = {}", Byte.valueOf(payload[1]));
                return;
            default:
                LOG.warn("Unexpected weather byte {}", String.format("0x%02x", Byte.valueOf(payload[0])));
                return;
        }
    }

    protected void handle2021Connection(byte[] payload) {
        switch (payload[0]) {
            case 2:
                int mtu = BLETypeConversions.toUint16(payload, 1) + 3;
                LOG.info("Device announced MTU change: {}", Integer.valueOf(mtu));
                setMtu(mtu);
                return;
            case 3:
                LOG.info("Got unknown 3, replying with unknown 4");
                writeToChunked2021("respond connection unknown 4", (short) 21, (byte) 4, false);
                return;
            default:
                LOG.warn("Unexpected connection payload byte {}", String.format("0x%02x", Byte.valueOf(payload[0])));
                return;
        }
    }

    protected void handle2021UserInfo(byte[] payload) {
        switch (payload[0]) {
            case 2:
                LOG.info("Got user info set ack, status = {}", Byte.valueOf(payload[1]));
                return;
            default:
                LOG.warn("Unexpected user info payload byte {}", String.format("0x%02x", Byte.valueOf(payload[0])));
                return;
        }
    }

    protected void handle2021Steps(byte[] payload) {
        switch (payload[0]) {
            case 4:
                LOG.info("Got steps reply, status = {}", Byte.valueOf(payload[1]));
                if (payload.length != 15) {
                    LOG.error("Unexpected steps reply payload length {}", Integer.valueOf(payload.length));
                    return;
                } else {
                    handleRealtimeSteps(ArrayUtils.subarray(payload, 2, 15));
                    return;
                }
            case 5:
            default:
                LOG.warn("Unexpected steps payload byte {}", String.format("0x%02x", Byte.valueOf(payload[0])));
                return;
            case 6:
                LOG.info("Band acknowledged realtime steps, status = {}, enabled = {}", Byte.valueOf(payload[1]), Byte.valueOf(payload[2]));
                return;
            case 7:
                LOG.info("Got steps notification");
                if (payload.length != 14) {
                    LOG.error("Unexpected realtime notification payload length {}", Integer.valueOf(payload.length));
                    return;
                } else {
                    handleRealtimeSteps(ArrayUtils.subarray(payload, 1, 14));
                    return;
                }
        }
    }

    protected void handle2021VibrationPatterns(byte[] payload) {
        switch (payload[0]) {
            case 4:
                LOG.info("Vibration Patterns ACK, status = {}", Byte.valueOf(payload[1]));
                return;
            default:
                LOG.warn("Unexpected Vibration Patterns payload byte {}", String.format("0x%02x", Byte.valueOf(payload[0])));
                return;
        }
    }

    protected void handle2021Battery(byte[] payload) {
        if (payload[0] != 4) {
            LOG.warn("Unexpected battery payload byte {}", String.format("0x%02x", Byte.valueOf(payload[0])));
            return;
        }
        if (payload.length != 21) {
            LOG.warn("Unexpected battery payload length: {}", Integer.valueOf(payload.length));
        }
        HuamiBatteryInfo batteryInfo = new HuamiBatteryInfo(ArrayUtils.subarray(payload, 1, payload.length));
        handleGBDeviceEvent(batteryInfo.toDeviceEvent());
    }

    protected void handle2021SilentMode(byte[] payload) {
        switch (payload[0]) {
            case 4:
                LOG.info("Band acknowledged current phone silent mode, status = {}", Byte.valueOf(payload[1]));
                return;
            case 5:
                LOG.info("Got silent mode query from band");
                sendPhoneSilentMode(SilentMode.isPhoneInSilenceMode(getDevice().getAddress()));
                return;
            case 6:
            default:
                LOG.warn("Unexpected silent mode payload byte {}", String.format("0x%02x", Byte.valueOf(payload[0])));
                return;
            case 7:
                LOG.info("Band setting silent mode = {}", Byte.valueOf(payload[1]));
                boolean silentModeEnabled = payload[1] == 1;
                ackSilentModeSet();
                sendPhoneSilentMode(silentModeEnabled);
                evaluateGBDeviceEvent(new GBDeviceEventSilentMode(silentModeEnabled));
                return;
        }
    }

    private void ackSilentModeSet() {
        writeToChunked2021("ack silent mode set", (short) 59, new byte[]{8, 1}, false);
    }

    private void sendPhoneSilentMode(boolean enabled) {
        writeToChunked2021("send phone silent mode to band", (short) 59, new byte[]{3, bool(enabled)}, false);
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsFileTransferService.Callback
    public void onFileUploadFinish(boolean success) {
        LOG.warn("Unexpected file upload finish: {}", Boolean.valueOf(success));
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsFileTransferService.Callback
    public void onFileUploadProgress(int progress) {
        LOG.warn("Unexpected file upload progress: {}", Integer.valueOf(progress));
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsFileTransferService.Callback
    public void onFileDownloadFinish(String url, String filename, byte[] data) {
        LOG.info("File received: url={} filename={} length={}", url, filename, Integer.valueOf(data.length));
        if (filename.startsWith("screenshot-")) {
            GBDeviceEventScreenshot gbDeviceEventScreenshot = new GBDeviceEventScreenshot(data);
            evaluateGBDeviceEvent(gbDeviceEventScreenshot);
            return;
        }
        try {
            String validFilename = FileUtils.makeValidFileName(filename);
            File targetFolder = new File(FileUtils.getExternalFilesDir(), "zepp-os-received-files");
            targetFolder.mkdirs();
            File targetFile = new File(targetFolder, validFilename);
            try {
                FileOutputStream outputStream = new FileOutputStream(targetFile);
                try {
                    new File(FileUtils.getExternalFilesDir(), "zepp-os-received-files").mkdirs();
                    outputStream.write(data);
                    outputStream.close();
                } finally {
                }
            } catch (IOException e) {
                LOG.error("Failed to save file bytes", (Throwable) e);
            }
        } catch (IOException e2) {
            LOG.error("Failed create folder to save file", (Throwable) e2);
        }
    }

    private byte bool(boolean z) {
        return z ? (byte) 1 : (byte) 0;
    }
}
