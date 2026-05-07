package id.icapps.savera.service.devices.sony.wena3;

import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.text.TextUtils;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.database.AppSpecificNotificationSettingsRepository;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.deviceevents.GBDeviceEventFindPhone;
import id.icapps.savera.devices.sony.wena3.SonyWena3Constants;
import id.icapps.savera.devices.sony.wena3.SonyWena3SettingKeys;
import id.icapps.savera.entities.AppSpecificNotificationSetting;
import id.icapps.savera.externalevents.CalendarReceiver;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivityUser;
import id.icapps.savera.model.Alarm;
import id.icapps.savera.model.CalendarEventSpec;
import id.icapps.savera.model.CallSpec;
import id.icapps.savera.model.MusicSpec;
import id.icapps.savera.model.MusicStateSpec;
import id.icapps.savera.model.NotificationSpec;
import id.icapps.savera.model.WeatherSpec;
import id.icapps.savera.service.btle.AbstractBTLEDeviceSupport;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.btle.actions.SetDeviceStateAction;
import id.icapps.savera.service.devices.sony.wena3.protocol.logic.ActivitySyncPacketProcessor;
import id.icapps.savera.service.devices.sony.wena3.protocol.logic.parsers.BehaviorPacketParser;
import id.icapps.savera.service.devices.sony.wena3.protocol.logic.parsers.CaloriesPacketParser;
import id.icapps.savera.service.devices.sony.wena3.protocol.logic.parsers.EnergyPacketParser;
import id.icapps.savera.service.devices.sony.wena3.protocol.logic.parsers.HeartRatePacketParser;
import id.icapps.savera.service.devices.sony.wena3.protocol.logic.parsers.StepsPacketParser;
import id.icapps.savera.service.devices.sony.wena3.protocol.logic.parsers.StressPacketParser;
import id.icapps.savera.service.devices.sony.wena3.protocol.logic.parsers.Vo2MaxPacketParser;
import id.icapps.savera.service.devices.sony.wena3.protocol.packets.activity.ActivitySyncDataPacket;
import id.icapps.savera.service.devices.sony.wena3.protocol.packets.notification.NotificationArrival;
import id.icapps.savera.service.devices.sony.wena3.protocol.packets.notification.NotificationRemoval;
import id.icapps.savera.service.devices.sony.wena3.protocol.packets.notification.defines.LedColor;
import id.icapps.savera.service.devices.sony.wena3.protocol.packets.notification.defines.NotificationFlags;
import id.icapps.savera.service.devices.sony.wena3.protocol.packets.notification.defines.NotificationKind;
import id.icapps.savera.service.devices.sony.wena3.protocol.packets.notification.defines.VibrationKind;
import id.icapps.savera.service.devices.sony.wena3.protocol.packets.notification.defines.VibrationOptions;
import id.icapps.savera.service.devices.sony.wena3.protocol.packets.settings.AlarmListSettings;
import id.icapps.savera.service.devices.sony.wena3.protocol.packets.settings.AutoPowerOffSettings;
import id.icapps.savera.service.devices.sony.wena3.protocol.packets.settings.BodyPropertiesSetting;
import id.icapps.savera.service.devices.sony.wena3.protocol.packets.settings.CalendarNotificationEnableSetting;
import id.icapps.savera.service.devices.sony.wena3.protocol.packets.settings.CameraAppTypeSetting;
import id.icapps.savera.service.devices.sony.wena3.protocol.packets.settings.DayStartHourSetting;
import id.icapps.savera.service.devices.sony.wena3.protocol.packets.settings.DeviceButtonActionSetting;
import id.icapps.savera.service.devices.sony.wena3.protocol.packets.settings.DisplaySetting;
import id.icapps.savera.service.devices.sony.wena3.protocol.packets.settings.DoNotDisturbSettings;
import id.icapps.savera.service.devices.sony.wena3.protocol.packets.settings.GoalStepsSetting;
import id.icapps.savera.service.devices.sony.wena3.protocol.packets.settings.HomeIconOrderSetting;
import id.icapps.savera.service.devices.sony.wena3.protocol.packets.settings.MenuIconSetting;
import id.icapps.savera.service.devices.sony.wena3.protocol.packets.settings.SingleAlarmSetting;
import id.icapps.savera.service.devices.sony.wena3.protocol.packets.settings.StatusPageOrderSetting;
import id.icapps.savera.service.devices.sony.wena3.protocol.packets.settings.TimeSetting;
import id.icapps.savera.service.devices.sony.wena3.protocol.packets.settings.TimeZoneSetting;
import id.icapps.savera.service.devices.sony.wena3.protocol.packets.settings.VibrationSetting;
import id.icapps.savera.service.devices.sony.wena3.protocol.packets.settings.defines.DeviceButtonActionId;
import id.icapps.savera.service.devices.sony.wena3.protocol.packets.settings.defines.DisplayDesign;
import id.icapps.savera.service.devices.sony.wena3.protocol.packets.settings.defines.DisplayOrientation;
import id.icapps.savera.service.devices.sony.wena3.protocol.packets.settings.defines.FontSize;
import id.icapps.savera.service.devices.sony.wena3.protocol.packets.settings.defines.GenderSetting;
import id.icapps.savera.service.devices.sony.wena3.protocol.packets.settings.defines.HomeIconId;
import id.icapps.savera.service.devices.sony.wena3.protocol.packets.settings.defines.Language;
import id.icapps.savera.service.devices.sony.wena3.protocol.packets.settings.defines.MenuIconId;
import id.icapps.savera.service.devices.sony.wena3.protocol.packets.settings.defines.StatusPageId;
import id.icapps.savera.service.devices.sony.wena3.protocol.packets.settings.defines.VibrationStrength;
import id.icapps.savera.service.devices.sony.wena3.protocol.packets.status.BatteryLevelInfo;
import id.icapps.savera.service.devices.sony.wena3.protocol.packets.status.DeviceInfo;
import id.icapps.savera.service.devices.sony.wena3.protocol.packets.status.MusicInfo;
import id.icapps.savera.service.devices.sony.wena3.protocol.packets.status.NotificationServiceStatusRequest;
import id.icapps.savera.service.devices.sony.wena3.protocol.packets.status.StatusRequestType;
import id.icapps.savera.service.devices.sony.wena3.protocol.packets.status.Weather;
import id.icapps.savera.service.devices.sony.wena3.protocol.packets.status.WeatherDay;
import id.icapps.savera.service.devices.sony.wena3.protocol.packets.status.WeatherReport;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.Prefs;
import java.io.IOException;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;
import org.apache.commons.lang3.CharUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.time.LocalDate;

/* loaded from: classes3.dex */
public class SonyWena3DeviceSupport extends AbstractBTLEDeviceSupport {
    static final /* synthetic */ boolean $assertionsDisabled = false;
    private static final int INCOMING_CALL_ID = 3939;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) SonyWena3DeviceSupport.class);
    private final ActivitySyncPacketProcessor activitySyncHandler;
    private final List<CalendarEventSpec> calendarEvents;
    private String lastMusicInfo;
    private MusicStateSpec lastMusicState;
    private AppSpecificNotificationSettingsRepository perAppNotificationSettingsRepository;

    public SonyWena3DeviceSupport() {
        super(LoggerFactory.getLogger((Class<?>) SonyWena3DeviceSupport.class));
        this.lastMusicInfo = null;
        this.lastMusicState = null;
        this.calendarEvents = new ArrayList();
        this.activitySyncHandler = new ActivitySyncPacketProcessor();
        this.perAppNotificationSettingsRepository = null;
        addSupportedService(SonyWena3Constants.COMMON_SERVICE_UUID);
        addSupportedService(SonyWena3Constants.NOTIFICATION_SERVICE_UUID);
        addSupportedService(SonyWena3Constants.ACTIVITY_LOG_SERVICE_UUID);
        this.activitySyncHandler.registerParser(new StepsPacketParser());
        this.activitySyncHandler.registerParser(new HeartRatePacketParser());
        this.activitySyncHandler.registerParser(new StressPacketParser());
        this.activitySyncHandler.registerParser(new EnergyPacketParser());
        this.activitySyncHandler.registerParser(new BehaviorPacketParser());
        this.activitySyncHandler.registerParser(new CaloriesPacketParser());
        this.activitySyncHandler.registerParser(new Vo2MaxPacketParser());
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public boolean useAutoConnect() {
        return true;
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport
    protected TransactionBuilder initializeDevice(TransactionBuilder builder) {
        builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.INITIALIZING, getContext()));
        if (this.perAppNotificationSettingsRepository == null) {
            this.perAppNotificationSettingsRepository = new AppSpecificNotificationSettingsRepository(getDevice());
        }
        getDevice().setFirmwareVersion("...");
        getDevice().setFirmwareVersion2("...");
        sendAllSettings(builder);
        sendAllCalendarEvents(builder);
        builder.read(getCharacteristic(SonyWena3Constants.COMMON_SERVICE_CHARACTERISTIC_STATE_UUID));
        builder.notify(getCharacteristic(SonyWena3Constants.COMMON_SERVICE_CHARACTERISTIC_STATE_UUID), true);
        builder.notify(getCharacteristic(SonyWena3Constants.COMMON_SERVICE_CHARACTERISTIC_CONTROL_UUID), true);
        builder.notify(getCharacteristic(SonyWena3Constants.COMMON_SERVICE_CHARACTERISTIC_INFO_UUID), true);
        builder.notify(getCharacteristic(SonyWena3Constants.COMMON_SERVICE_CHARACTERISTIC_MODE_UUID), true);
        builder.notify(getCharacteristic(SonyWena3Constants.NOTIFICATION_SERVICE_CHARACTERISTIC_UUID), true);
        builder.notify(getCharacteristic(SonyWena3Constants.ACTIVITY_LOG_CHARACTERISTIC_UUID), true);
        builder.read(getCharacteristic(SonyWena3Constants.COMMON_SERVICE_CHARACTERISTIC_INFO_UUID));
        requestActivityDataDownload(builder, false);
        builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.INITIALIZED, getContext()));
        CalendarReceiver.forceSync();
        return builder;
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
        if (characteristic.getUuid().equals(SonyWena3Constants.COMMON_SERVICE_CHARACTERISTIC_STATE_UUID)) {
            BatteryLevelInfo stateInfo = new BatteryLevelInfo(characteristic.getValue());
            handleGBDeviceEvent(stateInfo.toDeviceEvent());
            return true;
        }
        if (characteristic.getUuid().equals(SonyWena3Constants.NOTIFICATION_SERVICE_CHARACTERISTIC_UUID)) {
            NotificationServiceStatusRequest request = new NotificationServiceStatusRequest(characteristic.getValue());
            if (request.requestType == StatusRequestType.MUSIC_INFO_FETCH.value) {
                LOG.debug("Request for music info received");
                if (this.lastMusicState != null && this.lastMusicState.state == 0 && this.lastMusicInfo != null) {
                    sendMusicInfo(this.lastMusicInfo);
                }
                return true;
            }
            if (request.requestType == StatusRequestType.LOCATE_PHONE.value) {
                LOG.debug("Request for find phone received");
                GBDeviceEventFindPhone findPhoneEvent = new GBDeviceEventFindPhone();
                findPhoneEvent.event = GBDeviceEventFindPhone.Event.START;
                evaluateGBDeviceEvent(findPhoneEvent);
                return true;
            }
            if (request.requestType == StatusRequestType.BACKGROUND_SYNC_REQUEST.value) {
                Prefs prefs = new Prefs(GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress()));
                boolean enableSync = prefs.getBoolean(SonyWena3SettingKeys.BACKGROUND_SYNC, true);
                if (enableSync) {
                    LOG.info("Request for background activity sync received");
                    requestActivityDataDownload(null, false);
                }
                return true;
            }
            if (request.requestType == StatusRequestType.GET_CALENDAR.value) {
                CalendarReceiver.forceSync();
                sendAllCalendarEvents(null);
            } else {
                LOG.warn("Unknown NotificationServiceStatusRequest " + request.requestType);
            }
        } else if (characteristic.getUuid().equals(SonyWena3Constants.ACTIVITY_LOG_CHARACTERISTIC_UUID)) {
            ActivitySyncDataPacket asdp = new ActivitySyncDataPacket(characteristic.getValue());
            this.activitySyncHandler.receivePacket(asdp, getDevice());
        }
        return false;
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicRead(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, int status) {
        if (characteristic.getUuid().equals(SonyWena3Constants.COMMON_SERVICE_CHARACTERISTIC_STATE_UUID)) {
            BatteryLevelInfo stateInfo = new BatteryLevelInfo(characteristic.getValue());
            handleGBDeviceEvent(stateInfo.toDeviceEvent());
            return true;
        }
        if (characteristic.getUuid().equals(SonyWena3Constants.COMMON_SERVICE_CHARACTERISTIC_INFO_UUID)) {
            DeviceInfo deviceInfo = new DeviceInfo(characteristic.getValue());
            handleGBDeviceEvent(deviceInfo.toDeviceEvent());
            return true;
        }
        return false;
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattServerCallback
    public boolean onCharacteristicWriteRequest(BluetoothDevice device, int requestId, BluetoothGattCharacteristic characteristic, boolean preparedWrite, boolean responseNeeded, int offset, byte[] value) {
        return super.onCharacteristicWriteRequest(device, requestId, characteristic, preparedWrite, responseNeeded, offset, value);
    }

    private void sendCurrentTime(TransactionBuilder b) {
        TransactionBuilder builder;
        if (b != null) {
            builder = b;
        } else {
            try {
                builder = performInitialized("updateDateTime");
            } catch (IOException e) {
                LOG.warn("Unable to send current time", (Throwable) e);
                return;
            }
        }
        TimeZone tz = TimeZone.getDefault();
        Date currentTime = new Date();
        builder.write(getCharacteristic(SonyWena3Constants.COMMON_SERVICE_CHARACTERISTIC_CONTROL_UUID), new TimeSetting(currentTime).toByteArray());
        builder.write(getCharacteristic(SonyWena3Constants.COMMON_SERVICE_CHARACTERISTIC_CONTROL_UUID), new TimeZoneSetting(tz, currentTime).toByteArray());
        if (b == null) {
            performImmediately(builder);
        }
    }

    private void sendMusicInfo(String musicInfo) {
        try {
            TransactionBuilder builder = performInitialized("updateMusic");
            builder.write(getCharacteristic(SonyWena3Constants.NOTIFICATION_SERVICE_CHARACTERISTIC_UUID), new MusicInfo(musicInfo != null ? musicInfo : "").toByteArray());
            performImmediately(builder);
        } catch (IOException e) {
            LOG.warn("Unable to send music info", (Throwable) e);
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onFetchRecordedData(int dataTypes) {
        requestActivityDataDownload(null, false);
    }

    /* JADX WARN: Removed duplicated region for block: B:10:0x0233 A[Catch: IOException -> 0x000b, TRY_LEAVE, TryCatch #8 {IOException -> 0x000b, blocks: (B:119:0x0004, B:4:0x0010, B:20:0x0022, B:56:0x01ab, B:8:0x020d, B:10:0x0233, B:60:0x01fe, B:73:0x01f3, B:72:0x01f0), top: B:118:0x0004 }] */
    /* JADX WARN: Removed duplicated region for block: B:18:? A[RETURN, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:65:0x01ea A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:76:? A[Catch: IOException -> 0x000b, Exception -> 0x01f4, SYNTHETIC, TRY_LEAVE, TryCatch #5 {Exception -> 0x01f4, blocks: (B:73:0x01f3, B:72:0x01f0), top: B:71:0x01f0 }] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private void requestActivityDataDownload(id.icapps.savera.service.btle.TransactionBuilder r24, boolean r25) {
        /*
            Method dump skipped, instructions count: 575
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: id.icapps.savera.service.devices.sony.wena3.SonyWena3DeviceSupport.requestActivityDataDownload(id.icapps.savera.service.btle.TransactionBuilder, boolean):void");
    }

    private void sendWeatherInfo(WeatherReport weather, TransactionBuilder b) {
        TransactionBuilder builder;
        if (b != null) {
            builder = b;
        } else {
            try {
                builder = performInitialized("updateWeather");
            } catch (IOException e) {
                LOG.warn("Unable to send current weather", (Throwable) e);
                return;
            }
        }
        builder.write(getCharacteristic(SonyWena3Constants.NOTIFICATION_SERVICE_CHARACTERISTIC_UUID), weather.toByteArray());
        if (b == null) {
            performImmediately(builder);
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetMusicInfo(MusicSpec musicSpec) {
        StringBuilder sb = new StringBuilder();
        boolean hasTrackName = musicSpec.track != null && musicSpec.track.trim().length() > 0;
        boolean hasArtistName = musicSpec.artist != null && musicSpec.artist.trim().length() > 0;
        if (hasTrackName) {
            sb.append(musicSpec.track.trim());
        }
        if (hasArtistName && hasTrackName) {
            sb.append(" / ");
        }
        if (hasArtistName) {
            sb.append(musicSpec.artist.trim());
        }
        this.lastMusicInfo = sb.toString();
        sendMusicInfo(this.lastMusicInfo);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetMusicState(MusicStateSpec stateSpec) {
        if (stateSpec.state == 0 && this.lastMusicInfo != null) {
            sendMusicInfo(this.lastMusicInfo);
        } else if (stateSpec.state == 2 || stateSpec.state == 1) {
            sendMusicInfo("");
        }
        this.lastMusicState = stateSpec;
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetCallState(CallSpec callSpec) {
        boolean vibraContinuous;
        Prefs prefs = new Prefs(GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress()));
        boolean enableNotifications = prefs.getBoolean(DeviceSettingsPreferenceConst.PREF_NOTIFICATION_ENABLE, false);
        boolean enableCalls = prefs.getBoolean(SonyWena3SettingKeys.RECEIVE_CALLS, true);
        if (enableCalls && enableNotifications) {
            try {
                TransactionBuilder builder = performInitialized("sendCall");
                if (callSpec.command == 2) {
                    LedColor led = LedColor.valueOf(prefs.getString(SonyWena3SettingKeys.DEFAULT_CALL_LED_COLOR, LedColor.WHITE.name()).toUpperCase());
                    VibrationKind vibra = VibrationKind.valueOf(prefs.getString(SonyWena3SettingKeys.DEFAULT_CALL_VIBRATION_PATTERN, VibrationKind.CONTINUOUS.name()).toUpperCase());
                    int vibraRepeats = prefs.getInt(SonyWena3SettingKeys.DEFAULT_CALL_VIBRATION_REPETITION, 0);
                    if (vibraRepeats != 0) {
                        vibraContinuous = false;
                    } else {
                        vibraContinuous = true;
                    }
                    builder.write(getCharacteristic(SonyWena3Constants.NOTIFICATION_SERVICE_CHARACTERISTIC_UUID), new NotificationArrival(NotificationKind.CALL, INCOMING_CALL_ID, callSpec.number, callSpec.name, "", new Date(), new VibrationOptions(vibra, vibraRepeats, vibraContinuous), led, NotificationFlags.NONE).toByteArray());
                } else {
                    builder.write(getCharacteristic(SonyWena3Constants.NOTIFICATION_SERVICE_CHARACTERISTIC_UUID), new NotificationRemoval(NotificationKind.CALL, INCOMING_CALL_ID).toByteArray());
                }
                performImmediately(builder);
                return;
            } catch (IOException e) {
                LOG.warn("Unable to send call", (Throwable) e);
                return;
            }
        }
        LOG.info("Calls are disabled, ignoring");
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onNotification(NotificationSpec notificationSpec) {
        TransactionBuilder builder;
        StringBuilder bodyBuilder;
        String actionLabel;
        NotificationFlags flags;
        LedColor led;
        int vibraRepeats;
        VibrationKind vibra;
        boolean vibraContinuous;
        AppSpecificNotificationSetting appSpecificSetting;
        Prefs prefs = new Prefs(GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress()));
        boolean enableNotifications = prefs.getBoolean(DeviceSettingsPreferenceConst.PREF_NOTIFICATION_ENABLE, false);
        if (enableNotifications) {
            try {
                builder = performInitialized("sendNotify");
                bodyBuilder = new StringBuilder();
                if (notificationSpec.sender != null) {
                    try {
                        if (notificationSpec.sender.length() > 0) {
                            bodyBuilder.append(notificationSpec.sender);
                            bodyBuilder.append(":");
                        }
                    } catch (IOException e) {
                        e = e;
                        LOG.warn("Unable to send notification", (Throwable) e);
                    }
                }
                if (notificationSpec.title != null && notificationSpec.title.length() > 0) {
                    if (bodyBuilder.length() > 0) {
                        bodyBuilder.append(StringUtils.f882LF);
                    }
                    bodyBuilder.append(notificationSpec.title);
                    bodyBuilder.append(":");
                }
                if (notificationSpec.subject != null && notificationSpec.subject.length() > 0) {
                    if (bodyBuilder.length() > 0) {
                        bodyBuilder.append(StringUtils.f882LF);
                    }
                    bodyBuilder.append("- ");
                    bodyBuilder.append(notificationSpec.subject);
                }
                if (notificationSpec.body != null) {
                    if (bodyBuilder.length() > 0) {
                        bodyBuilder.append(StringUtils.f882LF);
                    }
                    bodyBuilder.append(notificationSpec.body);
                }
                actionLabel = notificationSpec.attachedActions.isEmpty() ? "" : notificationSpec.attachedActions.get(0).title;
                boolean hasAction = notificationSpec.attachedActions.isEmpty() ? false : true;
                flags = NotificationFlags.NONE;
                led = LedColor.valueOf(prefs.getString(SonyWena3SettingKeys.DEFAULT_LED_COLOR, LedColor.BLUE.name()).toUpperCase());
                VibrationKind vibra2 = VibrationKind.valueOf(prefs.getString(SonyWena3SettingKeys.DEFAULT_VIBRATION_PATTERN, VibrationKind.BASIC.name()).toUpperCase());
                int vibraRepeats2 = prefs.getInt(SonyWena3SettingKeys.DEFAULT_VIBRATION_REPETITION, 1);
                if (notificationSpec.sourceAppId != null && (appSpecificSetting = this.perAppNotificationSettingsRepository.getSettingsForAppId(notificationSpec.sourceAppId)) != null) {
                    if (appSpecificSetting.getLedPattern() != null) {
                        led = LedColor.valueOf(appSpecificSetting.getLedPattern().toUpperCase());
                    }
                    if (appSpecificSetting.getVibrationPattern() != null) {
                        vibra2 = VibrationKind.valueOf(appSpecificSetting.getVibrationPattern().toUpperCase());
                    }
                    if (appSpecificSetting.getVibrationRepetition() == null) {
                        vibraRepeats = vibraRepeats2;
                        vibra = vibra2;
                    } else {
                        vibraRepeats = Integer.valueOf(appSpecificSetting.getVibrationRepetition()).intValue();
                        vibra = vibra2;
                    }
                } else {
                    vibraRepeats = vibraRepeats2;
                    vibra = vibra2;
                }
                if (vibraRepeats != 0) {
                    vibraContinuous = false;
                } else {
                    vibraContinuous = true;
                }
                try {
                } catch (IOException e2) {
                    e = e2;
                }
            } catch (IOException e3) {
                e = e3;
            }
            try {
                builder.write(getCharacteristic(SonyWena3Constants.NOTIFICATION_SERVICE_CHARACTERISTIC_UUID), new NotificationArrival(NotificationKind.APP, notificationSpec.getId(), notificationSpec.sourceName, bodyBuilder.toString(), actionLabel, new Date(notificationSpec.when), new VibrationOptions(vibra, vibraRepeats, vibraContinuous), led, flags).toByteArray());
                performImmediately(builder);
            } catch (IOException e4) {
                e = e4;
                LOG.warn("Unable to send notification", (Throwable) e);
            }
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onDeleteNotification(int id2) {
        Prefs prefs = new Prefs(GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress()));
        boolean enableNotifications = prefs.getBoolean(DeviceSettingsPreferenceConst.PREF_NOTIFICATION_ENABLE, false);
        if (enableNotifications) {
            try {
                TransactionBuilder builder = performInitialized("delNotify");
                builder.write(getCharacteristic(SonyWena3Constants.NOTIFICATION_SERVICE_CHARACTERISTIC_UUID), new NotificationRemoval(NotificationKind.APP, id2).toByteArray());
                performImmediately(builder);
            } catch (IOException e) {
                LOG.warn("Unable to send notification", (Throwable) e);
            }
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSendWeather(ArrayList<WeatherSpec> weatherSpecs) {
        WeatherSpec weatherSpec = weatherSpecs.get(0);
        if (weatherSpec.forecasts.size() < 4) {
            return;
        }
        ArrayList<WeatherDay> days = new ArrayList<>();
        days.add(new WeatherDay(Weather.fromOpenWeatherMap(weatherSpec.currentConditionCode), Weather.fromOpenWeatherMap(weatherSpec.currentConditionCode), weatherSpec.todayMaxTemp, weatherSpec.todayMinTemp));
        for (int i = 0; i < 4; i++) {
            days.add(WeatherDay.fromSpec(weatherSpec.forecasts.get(i)));
        }
        WeatherReport report = new WeatherReport(days);
        sendWeatherInfo(report, null);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetAlarms(ArrayList<? extends Alarm> alarms) {
        Prefs prefs;
        TransactionBuilder builder;
        try {
            prefs = new Prefs(GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress()));
            builder = performInitialized("alarmSetting");
        } catch (IOException e) {
            e = e;
        }
        try {
            if (alarms.size() > 9) {
                throw new AssertionError();
            }
            int wakeupMargin = prefs.getInt(SonyWena3SettingKeys.SMART_WAKEUP_MARGIN_MINUTES, 10);
            for (int i = 0; i < 9; i += 3) {
                AlarmListSettings pkt = new AlarmListSettings(new ArrayList(), i);
                for (int j = 0; j < 3; j++) {
                    if (i + j < alarms.size()) {
                        Alarm alarm = alarms.get(i + j);
                        SingleAlarmSetting sas = new SingleAlarmSetting(alarm.getEnabled(), (byte) alarm.getRepetition(), alarm.getSmartWakeup() ? wakeupMargin : 0, alarm.getHour(), alarm.getMinute());
                        pkt.alarms.add(sas);
                    }
                }
                builder.write(getCharacteristic(SonyWena3Constants.COMMON_SERVICE_CHARACTERISTIC_CONTROL_UUID), pkt.toByteArray());
            }
            performImmediately(builder);
        } catch (IOException e2) {
            e = e2;
            LOG.warn("Unable to send alarms", (Throwable) e);
            C2505GB.toast("Failed to save alarms", 0, 3);
        }
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    private void sendDisplaySettings(TransactionBuilder b) {
        char c;
        Prefs prefs = new Prefs(GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress()));
        String localeString = prefs.getString(DeviceSettingsPreferenceConst.PREF_LANGUAGE, "auto");
        if (localeString == null || localeString.equals("auto")) {
            String language = Locale.getDefault().getLanguage();
            String country = Locale.getDefault().getCountry();
            if (country == null) {
                country = language;
            }
            localeString = language + "_" + country.toUpperCase();
        }
        LOG.info("Setting device to locale: " + localeString);
        Language languageCode = Language.ENGLISH;
        String substring = localeString.substring(0, 2);
        switch (substring.hashCode()) {
            case 3241:
                if (substring.equals("en")) {
                    c = 0;
                    break;
                }
                c = 65535;
                break;
            case 3383:
                if (substring.equals("ja")) {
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
                languageCode = Language.ENGLISH;
                break;
            case 1:
                languageCode = Language.JAPANESE;
                break;
        }
        LOG.info("Resolved locale: " + languageCode.name());
        DisplaySetting pkt = new DisplaySetting(prefs.getBoolean(DeviceSettingsPreferenceConst.PREF_SCREEN_LIFT_WRIST, false), languageCode, prefs.getInt(DeviceSettingsPreferenceConst.PREF_SCREEN_TIMEOUT, 5), prefs.getString(DeviceSettingsPreferenceConst.PREF_WEARLOCATION, "left").equals("left") ? DisplayOrientation.LEFT_HAND : DisplayOrientation.RIGHT_HAND, prefs.getBoolean(SonyWena3SettingKeys.RICH_DESIGN_MODE, false) ? DisplayDesign.RICH : DisplayDesign.NORMAL, prefs.getBoolean(SonyWena3SettingKeys.LARGE_FONT_SIZE, false) ? FontSize.LARGE : FontSize.NORMAL, prefs.getBoolean(SonyWena3SettingKeys.WEATHER_IN_STATUSBAR, true));
        b.write(getCharacteristic(SonyWena3Constants.COMMON_SERVICE_CHARACTERISTIC_CONTROL_UUID), pkt.toByteArray());
    }

    private void sendDnDSettings(TransactionBuilder b) {
        Prefs prefs = new Prefs(GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress()));
        String dndMode = prefs.getString(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_NOAUTO, "off");
        boolean isDndOn = dndMode != null && dndMode.equals("scheduled");
        String start = prefs.getString(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_NOAUTO_START, "22:00");
        String end = prefs.getString(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_NOAUTO_END, "06:00");
        Calendar startCalendar = GregorianCalendar.getInstance();
        Calendar endCalendar = GregorianCalendar.getInstance();
        DateFormat df = new SimpleDateFormat("HH:mm");
        try {
            startCalendar.setTime(df.parse(start));
            endCalendar.setTime(df.parse(end));
        } catch (ParseException e) {
            LOG.error("settings error: " + e);
        }
        byte startH = (byte) startCalendar.get(11);
        byte startM = (byte) startCalendar.get(12);
        byte endH = (byte) endCalendar.get(11);
        byte endM = (byte) endCalendar.get(12);
        DoNotDisturbSettings dndPkt = new DoNotDisturbSettings(isDndOn, startH, startM, endH, endM);
        b.write(getCharacteristic(SonyWena3Constants.COMMON_SERVICE_CHARACTERISTIC_CONTROL_UUID), dndPkt.toByteArray());
    }

    private void sendAutoPowerSettings(TransactionBuilder b) {
        Prefs prefs = new Prefs(GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress()));
        String autoPowerMode = prefs.getString(SonyWena3SettingKeys.AUTO_POWER_SCHEDULE_KIND, "off");
        boolean isAutoPowerOffEnabled = autoPowerMode != null && autoPowerMode.equals("scheduled");
        String start = prefs.getString(SonyWena3SettingKeys.AUTO_POWER_SCHEDULE_START_HHMM, "22:00");
        String end = prefs.getString(SonyWena3SettingKeys.AUTO_POWER_SCHEDULE_END_HHMM, "06:00");
        Calendar startCalendar = GregorianCalendar.getInstance();
        Calendar endCalendar = GregorianCalendar.getInstance();
        DateFormat df = new SimpleDateFormat("HH:mm");
        try {
            startCalendar.setTime(df.parse(start));
            endCalendar.setTime(df.parse(end));
        } catch (ParseException e) {
            LOG.error("settings error: " + e);
        }
        byte startH = (byte) startCalendar.get(11);
        byte startM = (byte) startCalendar.get(12);
        byte endH = (byte) endCalendar.get(11);
        byte endM = (byte) endCalendar.get(12);
        AutoPowerOffSettings powerOffPkt = new AutoPowerOffSettings(isAutoPowerOffEnabled, startH, startM, endH, endM);
        b.write(getCharacteristic(SonyWena3Constants.COMMON_SERVICE_CHARACTERISTIC_CONTROL_UUID), powerOffPkt.toByteArray());
    }

    private void sendVibrationSettings(TransactionBuilder b) {
        Prefs prefs = new Prefs(GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress()));
        boolean smartVibration = prefs.getBoolean(SonyWena3SettingKeys.SMART_VIBRATION, true);
        VibrationStrength strength = VibrationStrength.valueOf(prefs.getString(SonyWena3SettingKeys.VIBRATION_STRENGTH, VibrationStrength.NORMAL.name()).toUpperCase());
        VibrationSetting pkt = new VibrationSetting(smartVibration, strength);
        b.write(getCharacteristic(SonyWena3Constants.COMMON_SERVICE_CHARACTERISTIC_CONTROL_UUID), pkt.toByteArray());
    }

    private void sendHomeScreenSettings(TransactionBuilder b) {
        Prefs prefs = new Prefs(GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress()));
        String leftIdName = prefs.getString(SonyWena3SettingKeys.LEFT_HOME_ICON, HomeIconId.MUSIC.name()).toUpperCase();
        String centerIdName = prefs.getString(SonyWena3SettingKeys.CENTER_HOME_ICON, HomeIconId.PEDOMETER.name()).toUpperCase();
        String rightIdName = prefs.getString(SonyWena3SettingKeys.RIGHT_HOME_ICON, HomeIconId.CALORIES.name()).toUpperCase();
        b.write(getCharacteristic(SonyWena3Constants.COMMON_SERVICE_CHARACTERISTIC_CONTROL_UUID), new HomeIconOrderSetting(HomeIconId.valueOf(leftIdName), HomeIconId.valueOf(centerIdName), HomeIconId.valueOf(rightIdName)).toByteArray());
    }

    private void sendMenuSettings(TransactionBuilder b) {
        Prefs prefs = new Prefs(GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress()));
        String[] csv = prefs.getString(SonyWena3SettingKeys.MENU_ICON_CSV_KEY, TextUtils.join(",", getContext().getResources().getStringArray(C1661R.array.prefs_wena3_menu_icons_default_list))).toUpperCase().split(",");
        MenuIconSetting menu = new MenuIconSetting();
        for (String iconIdName : csv) {
            if (!iconIdName.equals(MenuIconId.NONE.name())) {
                menu.iconList.add(MenuIconId.valueOf(iconIdName));
            }
        }
        b.write(getCharacteristic(SonyWena3Constants.COMMON_SERVICE_CHARACTERISTIC_CONTROL_UUID), menu.toByteArray());
    }

    private void sendStatusPageSettings(TransactionBuilder b) {
        Prefs prefs = new Prefs(GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress()));
        StatusPageOrderSetting pageOrderSetting = new StatusPageOrderSetting();
        String[] csv = prefs.getString(SonyWena3SettingKeys.STATUS_PAGE_CSV_KEY, TextUtils.join(",", getContext().getResources().getStringArray(C1661R.array.prefs_wena3_status_page_default_list))).toUpperCase().split(",");
        for (String idName : csv) {
            if (!idName.equals(StatusPageId.NONE.name())) {
                pageOrderSetting.pages.add(StatusPageId.valueOf(idName));
            }
        }
        b.write(getCharacteristic(SonyWena3Constants.COMMON_SERVICE_CHARACTERISTIC_CONTROL_UUID), pageOrderSetting.toByteArray());
    }

    private void sendActivityGoalSettings(TransactionBuilder b) {
        Prefs prefs = new Prefs(GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress()));
        ActivityUser user = new ActivityUser();
        LocalDate dateOfBirth = user.getDateOfBirth();
        if (dateOfBirth.getYear() < 1920) {
            LOG.error("Device does not support this year of birth");
            return;
        }
        boolean stepsNotification = prefs.getBoolean(DeviceSettingsPreferenceConst.PREF_USER_FITNESS_GOAL_NOTIFICATION, false);
        GenderSetting gender = user.getGender() == 0 ? GenderSetting.FEMALE : GenderSetting.MALE;
        BodyPropertiesSetting bodyPropertiesSetting = new BodyPropertiesSetting(gender, (short) dateOfBirth.getYear(), (short) dateOfBirth.getMonthValue(), (short) dateOfBirth.getDayOfMonth(), (short) user.getHeightCm(), (short) user.getWeightKg());
        GoalStepsSetting stepsSetting = new GoalStepsSetting(stepsNotification, user.getStepsGoal());
        b.write(getCharacteristic(SonyWena3Constants.COMMON_SERVICE_CHARACTERISTIC_CONTROL_UUID), bodyPropertiesSetting.toByteArray());
        b.write(getCharacteristic(SonyWena3Constants.COMMON_SERVICE_CHARACTERISTIC_CONTROL_UUID), stepsSetting.toByteArray());
    }

    private void sendDayStartHour(TransactionBuilder b) {
        Prefs prefs = new Prefs(GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress()));
        int hour = prefs.getInt(SonyWena3SettingKeys.DAY_START_HOUR, 6);
        DayStartHourSetting setting = new DayStartHourSetting(hour);
        b.write(getCharacteristic(SonyWena3Constants.COMMON_SERVICE_CHARACTERISTIC_CONTROL_UUID), setting.toByteArray());
    }

    private void sendButtonActions(TransactionBuilder b) {
        Prefs prefs = new Prefs(GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress()));
        String doubleIdName = prefs.getString(SonyWena3SettingKeys.BUTTON_DOUBLE_PRESS_ACTION, DeviceButtonActionId.NONE.name()).toUpperCase();
        String longIdName = prefs.getString(SonyWena3SettingKeys.BUTTON_LONG_PRESS_ACTION, DeviceButtonActionId.NONE.name()).toUpperCase();
        DeviceButtonActionSetting setting = new DeviceButtonActionSetting(DeviceButtonActionId.valueOf(longIdName), DeviceButtonActionId.valueOf(doubleIdName));
        b.write(getCharacteristic(SonyWena3Constants.COMMON_SERVICE_CHARACTERISTIC_CONTROL_UUID), setting.toByteArray());
    }

    private void sendCalendarNotificationToggles(TransactionBuilder b) {
        Prefs prefs = new Prefs(GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress()));
        boolean enableCalendar = prefs.getBoolean(DeviceSettingsPreferenceConst.PREF_SYNC_CALENDAR, false);
        boolean enableNotifications = prefs.getBoolean(DeviceSettingsPreferenceConst.PREF_NOTIFICATION_ENABLE, false);
        CalendarNotificationEnableSetting setting = new CalendarNotificationEnableSetting(enableCalendar, enableNotifications);
        b.write(getCharacteristic(SonyWena3Constants.COMMON_SERVICE_CHARACTERISTIC_CONTROL_UUID), setting.toByteArray());
    }

    private void sendAllSettings(TransactionBuilder builder) {
        sendCurrentTime(builder);
        builder.write(getCharacteristic(SonyWena3Constants.COMMON_SERVICE_CHARACTERISTIC_CONTROL_UUID), CameraAppTypeSetting.findOut(getContext().getPackageManager()).toByteArray());
        sendMenuSettings(builder);
        sendStatusPageSettings(builder);
        sendDisplaySettings(builder);
        sendDnDSettings(builder);
        sendAutoPowerSettings(builder);
        sendVibrationSettings(builder);
        sendHomeScreenSettings(builder);
        sendActivityGoalSettings(builder);
        sendDayStartHour(builder);
        sendButtonActions(builder);
        sendCalendarNotificationToggles(builder);
    }

    /* JADX WARN: Removed duplicated region for block: B:12:0x00cd A[Catch: IOException -> 0x00d5, TRY_LEAVE, TryCatch #0 {IOException -> 0x00d5, blocks: (B:3:0x0002, B:5:0x001c, B:10:0x00c0, B:12:0x00cd), top: B:2:0x0002 }] */
    /* JADX WARN: Removed duplicated region for block: B:16:? A[RETURN, SYNTHETIC] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private void sendAllCalendarEvents(id.icapps.savera.service.btle.TransactionBuilder r22) {
        /*
            Method dump skipped, instructions count: 222
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: id.icapps.savera.service.devices.sony.wena3.SonyWena3DeviceSupport.sendAllCalendarEvents(id.icapps.savera.service.btle.TransactionBuilder):void");
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetTime() {
        sendCurrentTime(null);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onAddCalendarEvent(CalendarEventSpec calendarEventSpec) {
        this.calendarEvents.add(calendarEventSpec);
        sendAllCalendarEvents(null);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onDeleteCalendarEvent(byte type, long id2) {
        for (CalendarEventSpec evt : this.calendarEvents) {
            if (evt.type == type && evt.f609id == id2) {
                this.calendarEvents.remove(evt);
            }
        }
        sendAllCalendarEvents(null);
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSendConfiguration(String config) {
        char c;
        try {
            TransactionBuilder builder = performInitialized("sendConfig");
            switch (config.hashCode()) {
                case -1942030748:
                    if (config.equals(SonyWena3SettingKeys.CENTER_HOME_ICON)) {
                        c = 19;
                        break;
                    }
                    c = 65535;
                    break;
                case -1735164461:
                    if (config.equals(SonyWena3SettingKeys.SMART_VIBRATION)) {
                        c = 17;
                        break;
                    }
                    c = 65535;
                    break;
                case -1613589672:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_LANGUAGE)) {
                        c = 3;
                        break;
                    }
                    c = 65535;
                    break;
                case -1295607251:
                    if (config.equals(SonyWena3SettingKeys.RIGHT_HOME_ICON)) {
                        c = 20;
                        break;
                    }
                    c = 65535;
                    break;
                case -971703746:
                    if (config.equals(ActivityUser.PREF_USER_HEIGHT_CM)) {
                        c = 23;
                        break;
                    }
                    c = 65535;
                    break;
                case -784516906:
                    if (config.equals(SonyWena3SettingKeys.AUTO_POWER_SCHEDULE_END_HHMM)) {
                        c = 15;
                        break;
                    }
                    c = 65535;
                    break;
                case -722264051:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_NOAUTO)) {
                        c = '\n';
                        break;
                    }
                    c = 65535;
                    break;
                case -641766067:
                    if (config.equals(SonyWena3SettingKeys.DAY_START_HOUR)) {
                        c = 27;
                        break;
                    }
                    c = 65535;
                    break;
                case -498632654:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_SCREEN_LIFT_WRIST)) {
                        c = 2;
                        break;
                    }
                    c = 65535;
                    break;
                case -414774871:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_NOAUTO_END)) {
                        c = 11;
                        break;
                    }
                    c = 65535;
                    break;
                case 39121911:
                    if (config.equals(SonyWena3SettingKeys.VIBRATION_STRENGTH)) {
                        c = 16;
                        break;
                    }
                    c = 65535;
                    break;
                case 72407527:
                    if (config.equals(SonyWena3SettingKeys.STATUS_PAGE_CSV_KEY)) {
                        c = 0;
                        break;
                    }
                    c = 65535;
                    break;
                case 135109749:
                    if (config.equals(SonyWena3SettingKeys.BUTTON_LONG_PRESS_ACTION)) {
                        c = 29;
                        break;
                    }
                    c = 65535;
                    break;
                case 140472111:
                    if (config.equals(SonyWena3SettingKeys.SMART_WAKEUP_MARGIN_MINUTES)) {
                        c = '\t';
                        break;
                    }
                    c = 65535;
                    break;
                case 233877504:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_USER_FITNESS_GOAL_NOTIFICATION)) {
                        c = 26;
                        break;
                    }
                    c = 65535;
                    break;
                case 305136394:
                    if (config.equals("fitness_goal")) {
                        c = 25;
                        break;
                    }
                    c = 65535;
                    break;
                case 441478277:
                    if (config.equals(ActivityUser.PREF_USER_GENDER)) {
                        c = 22;
                        break;
                    }
                    c = 65535;
                    break;
                case 779601179:
                    if (config.equals(SonyWena3SettingKeys.WEATHER_IN_STATUSBAR)) {
                        c = '\b';
                        break;
                    }
                    c = 65535;
                    break;
                case 785763159:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_NOTIFICATION_ENABLE)) {
                        c = 30;
                        break;
                    }
                    c = 65535;
                    break;
                case 846416304:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_NOAUTO_START)) {
                        c = '\f';
                        break;
                    }
                    c = 65535;
                    break;
                case 860063886:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_SCREEN_TIMEOUT)) {
                        c = 4;
                        break;
                    }
                    c = 65535;
                    break;
                case 874557316:
                    if (config.equals(ActivityUser.PREF_USER_DATE_OF_BIRTH)) {
                        c = 21;
                        break;
                    }
                    c = 65535;
                    break;
                case 893571170:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_SYNC_CALENDAR)) {
                        c = 31;
                        break;
                    }
                    c = 65535;
                    break;
                case 1024830346:
                    if (config.equals(SonyWena3SettingKeys.RICH_DESIGN_MODE)) {
                        c = 6;
                        break;
                    }
                    c = 65535;
                    break;
                case 1066402262:
                    if (config.equals(SonyWena3SettingKeys.LEFT_HOME_ICON)) {
                        c = 18;
                        break;
                    }
                    c = 65535;
                    break;
                case 1182324352:
                    if (config.equals(SonyWena3SettingKeys.BUTTON_DOUBLE_PRESS_ACTION)) {
                        c = 28;
                        break;
                    }
                    c = 65535;
                    break;
                case 1243567588:
                    if (config.equals(SonyWena3SettingKeys.LARGE_FONT_SIZE)) {
                        c = 7;
                        break;
                    }
                    c = 65535;
                    break;
                case 1449954041:
                    if (config.equals(SonyWena3SettingKeys.AUTO_POWER_SCHEDULE_KIND)) {
                        c = CharUtils.f879CR;
                        break;
                    }
                    c = 65535;
                    break;
                case 1500205108:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_WEARLOCATION)) {
                        c = 5;
                        break;
                    }
                    c = 65535;
                    break;
                case 1756600791:
                    if (config.equals(SonyWena3SettingKeys.MENU_ICON_CSV_KEY)) {
                        c = 1;
                        break;
                    }
                    c = 65535;
                    break;
                case 1981250623:
                    if (config.equals(ActivityUser.PREF_USER_WEIGHT_KG)) {
                        c = 24;
                        break;
                    }
                    c = 65535;
                    break;
                case 2006606237:
                    if (config.equals(SonyWena3SettingKeys.AUTO_POWER_SCHEDULE_START_HHMM)) {
                        c = 14;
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
                    sendStatusPageSettings(builder);
                    break;
                case 1:
                    sendMenuSettings(builder);
                    break;
                case 2:
                case 3:
                case 4:
                case 5:
                case 6:
                case 7:
                case '\b':
                    sendDisplaySettings(builder);
                    break;
                case '\t':
                    onSetAlarms(new ArrayList<>(DBHelper.getAlarms(this.gbDevice)));
                    break;
                case '\n':
                case 11:
                case '\f':
                    sendDnDSettings(builder);
                    break;
                case '\r':
                case 14:
                case 15:
                    sendAutoPowerSettings(builder);
                    break;
                case 16:
                case 17:
                    sendVibrationSettings(builder);
                    break;
                case 18:
                case 19:
                case 20:
                    sendHomeScreenSettings(builder);
                    break;
                case 21:
                case 22:
                case 23:
                case 24:
                case 25:
                case 26:
                    sendActivityGoalSettings(builder);
                    break;
                case 27:
                    sendDayStartHour(builder);
                    break;
                case 28:
                case 29:
                    sendButtonActions(builder);
                    break;
                case 30:
                case 31:
                    sendCalendarNotificationToggles(builder);
                    sendAllCalendarEvents(builder);
                    break;
                default:
                    LOG.warn("Unsupported setting %s", config);
                    return;
            }
            performImmediately(builder);
        } catch (Exception e) {
            C2505GB.toast("Failed to send settings update", 0, 3);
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
