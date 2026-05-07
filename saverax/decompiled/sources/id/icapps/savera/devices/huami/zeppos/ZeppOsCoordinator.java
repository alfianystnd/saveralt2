package id.icapps.savera.devices.huami.zeppos;

import android.app.Activity;
import android.content.Context;
import android.net.Uri;
import de.greenrobot.dao.query.WhereCondition;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBException;
import id.icapps.savera.activities.appmanager.AppManagerActivity;
import id.icapps.savera.activities.devicesettings.DeviceSpecificSettings;
import id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsCustomizer;
import id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsScreen;
import id.icapps.savera.capabilities.HeartRateCapability;
import id.icapps.savera.capabilities.password.PasswordCapabilityImpl;
import id.icapps.savera.devices.InstallHandler;
import id.icapps.savera.devices.SampleProvider;
import id.icapps.savera.devices.SleepAsAndroidFeature;
import id.icapps.savera.devices.Vo2MaxSampleProvider;
import id.icapps.savera.devices.WorkoutVo2MaxSampleProvider;
import id.icapps.savera.devices.huami.HuamiCoordinator;
import id.icapps.savera.devices.huami.HuamiExtendedSampleProvider;
import id.icapps.savera.devices.miband.MiBandConst;
import id.icapps.savera.entities.AbstractActivitySample;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.Device;
import id.icapps.savera.entities.HuamiExtendedActivitySampleDao;
import id.icapps.savera.entities.HuamiHeartRateManualSampleDao;
import id.icapps.savera.entities.HuamiHeartRateMaxSampleDao;
import id.icapps.savera.entities.HuamiHeartRateRestingSampleDao;
import id.icapps.savera.entities.HuamiPaiSampleDao;
import id.icapps.savera.entities.HuamiSleepRespiratoryRateSampleDao;
import id.icapps.savera.entities.HuamiSpo2SampleDao;
import id.icapps.savera.entities.HuamiStressSampleDao;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivitySummaryParser;
import id.icapps.savera.model.Vo2MaxSample;
import id.icapps.savera.service.DeviceSupport;
import id.icapps.savera.service.devices.huami.HuamiLanguageType;
import id.icapps.savera.service.devices.huami.HuamiVibrationPatternNotificationType;
import id.icapps.savera.service.devices.huami.zeppos.ZeppOsFwInstallHandler;
import id.icapps.savera.service.devices.huami.zeppos.ZeppOsSupport;
import id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsAlexaService;
import id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsConfigService;
import id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsContactsService;
import id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsLogsService;
import id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsLoyaltyCardService;
import id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsPhoneService;
import id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsRemindersService;
import id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsShortcutCardsService;
import id.icapps.savera.util.FileUtils;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/* loaded from: classes9.dex */
public abstract class ZeppOsCoordinator extends HuamiCoordinator {
    public abstract String getDeviceBluetoothName();

    public abstract Set<Integer> getDeviceSources();

    protected Map<Integer, String> getCrcMap() {
        return Collections.emptyMap();
    }

    @Override // id.icapps.savera.devices.huami.HuamiCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public String getManufacturer() {
        return MiBandConst.MI_AMAZFIT;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator
    protected final Pattern getSupportedDeviceName() {
        return Pattern.compile("^" + getDeviceBluetoothName() + "([- ][A-Z0-9]{4})?$");
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public final Class<? extends DeviceSupport> getDeviceSupportClass() {
        return ZeppOsSupport.class;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public InstallHandler findInstallHandler(Uri uri, Context context) {
        if (supportsAgpsUpdates()) {
            ZeppOsAgpsInstallHandler agpsInstallHandler = new ZeppOsAgpsInstallHandler(uri, context);
            if (agpsInstallHandler.isValid()) {
                return agpsInstallHandler;
            }
        }
        if (supportsGpxUploads()) {
            ZeppOsGpxRouteInstallHandler gpxRouteInstallHandler = new ZeppOsGpxRouteInstallHandler(uri, context);
            if (gpxRouteInstallHandler.isValid()) {
                return gpxRouteInstallHandler;
            }
        }
        ZeppOsFwInstallHandler handler = new ZeppOsFwInstallHandler(uri, context, getDeviceBluetoothName(), getDeviceSources());
        if (handler.isValid()) {
            return handler;
        }
        return null;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsScreenshots(GBDevice device) {
        return true;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsHeartRateMeasurement(GBDevice device) {
        return true;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsManualHeartRateMeasurement(GBDevice device) {
        return false;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsWeather() {
        return true;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsUnicodeEmojis() {
        return true;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsRemSleep() {
        return true;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsActivityTracks() {
        return true;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsStressMeasurement() {
        return true;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsSpo2(GBDevice device) {
        return true;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsVO2Max() {
        return true;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsVO2MaxRunning() {
        return true;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsHeartRateStats() {
        return true;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsPai() {
        return true;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsSleepRespiratoryRate() {
        return true;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsMusicInfo() {
        return true;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsSleepAsAndroid() {
        return true;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public Set<SleepAsAndroidFeature> getSleepAsAndroidFeatures() {
        return EnumSet.of(SleepAsAndroidFeature.ACCELEROMETER, SleepAsAndroidFeature.HEART_RATE, SleepAsAndroidFeature.ALARMS, SleepAsAndroidFeature.NOTIFICATIONS);
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getWorldClocksSlotCount() {
        return 20;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getWorldClocksLabelLength() {
        return 30;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsDisabledWorldClocks() {
        return true;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsAppsManagement(GBDevice device) {
        return experimentalFeatures(device);
    }

    @Override // id.icapps.savera.devices.huami.HuamiCoordinator, id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public Class<? extends Activity> getAppsManagementActivity() {
        return AppManagerActivity.class;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public File getAppCacheDir() throws IOException {
        return new File(FileUtils.getExternalFilesDir(), "zepp-os-app-cache");
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public String getAppCacheSortFilename() {
        return "zepp-os-app-cache-order.txt";
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public String getAppFileExtension() {
        return ".zip";
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsAppListFetching() {
        return true;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsCalendarEvents() {
        return true;
    }

    @Override // id.icapps.savera.devices.huami.HuamiCoordinator, id.icapps.savera.devices.AbstractDeviceCoordinator
    protected void deleteDevice(GBDevice gbDevice, Device device, DaoSession session) throws GBException {
        Long deviceId = device.getId();
        session.getHuamiExtendedActivitySampleDao().queryBuilder().where(HuamiExtendedActivitySampleDao.Properties.DeviceId.m411eq(deviceId), new WhereCondition[0]).buildDelete().executeDeleteWithoutDetachingEntities();
        session.getHuamiStressSampleDao().queryBuilder().where(HuamiStressSampleDao.Properties.DeviceId.m411eq(deviceId), new WhereCondition[0]).buildDelete().executeDeleteWithoutDetachingEntities();
        session.getHuamiSpo2SampleDao().queryBuilder().where(HuamiSpo2SampleDao.Properties.DeviceId.m411eq(deviceId), new WhereCondition[0]).buildDelete().executeDeleteWithoutDetachingEntities();
        session.getHuamiHeartRateManualSampleDao().queryBuilder().where(HuamiHeartRateManualSampleDao.Properties.DeviceId.m411eq(deviceId), new WhereCondition[0]).buildDelete().executeDeleteWithoutDetachingEntities();
        session.getHuamiHeartRateMaxSampleDao().queryBuilder().where(HuamiHeartRateMaxSampleDao.Properties.DeviceId.m411eq(deviceId), new WhereCondition[0]).buildDelete().executeDeleteWithoutDetachingEntities();
        session.getHuamiHeartRateRestingSampleDao().queryBuilder().where(HuamiHeartRateRestingSampleDao.Properties.DeviceId.m411eq(deviceId), new WhereCondition[0]).buildDelete().executeDeleteWithoutDetachingEntities();
        session.getHuamiPaiSampleDao().queryBuilder().where(HuamiPaiSampleDao.Properties.DeviceId.m411eq(deviceId), new WhereCondition[0]).buildDelete().executeDeleteWithoutDetachingEntities();
        session.getHuamiSleepRespiratoryRateSampleDao().queryBuilder().where(HuamiSleepRespiratoryRateSampleDao.Properties.DeviceId.m411eq(deviceId), new WhereCondition[0]).buildDelete().executeDeleteWithoutDetachingEntities();
    }

    @Override // id.icapps.savera.devices.huami.HuamiCoordinator, id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public SampleProvider<? extends AbstractActivitySample> getSampleProvider(GBDevice device, DaoSession session) {
        return new HuamiExtendedSampleProvider(device, session);
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public Vo2MaxSampleProvider<? extends Vo2MaxSample> getVo2MaxSampleProvider(GBDevice device, DaoSession session) {
        return new WorkoutVo2MaxSampleProvider(device, session);
    }

    @Override // id.icapps.savera.devices.huami.HuamiCoordinator, id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public ActivitySummaryParser getActivitySummaryParser(GBDevice device, Context context) {
        return new ZeppOsActivitySummaryParser();
    }

    @Override // id.icapps.savera.devices.huami.HuamiCoordinator, id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsAlarmSnoozing() {
        return false;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsSmartWakeup(GBDevice device, int position) {
        return true;
    }

    @Override // id.icapps.savera.devices.huami.HuamiCoordinator, id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getReminderSlotCount(GBDevice device) {
        return ZeppOsRemindersService.getSlotCount(getPrefs(device));
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getCannedRepliesSlotCount(GBDevice device) {
        return 16;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getContactsSlotCount(GBDevice device) {
        return getPrefs(device).getInt(ZeppOsContactsService.PREF_CONTACTS_SLOT_COUNT, 0);
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public String[] getSupportedLanguageSettings(GBDevice device) {
        List<String> allLanguages = new ArrayList<>(HuamiLanguageType.idLookup.keySet());
        allLanguages.add(0, "auto");
        return (String[]) allLanguages.toArray(new String[0]);
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public PasswordCapabilityImpl.Mode getPasswordCapability() {
        return PasswordCapabilityImpl.Mode.NUMBERS_6;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public List<HeartRateCapability.MeasurementInterval> getHeartRateMeasurementIntervals() {
        return Arrays.asList(HeartRateCapability.MeasurementInterval.values());
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public DeviceSpecificSettings getDeviceSpecificSettings(GBDevice device) {
        DeviceSpecificSettings deviceSpecificSettings = new DeviceSpecificSettings();
        if (ZeppOsLoyaltyCardService.isSupported(getPrefs(device))) {
            deviceSpecificSettings.addRootScreen(C1661R.xml.devicesettings_loyalty_cards);
        }
        List<Integer> dateTime = deviceSpecificSettings.addRootScreen(DeviceSpecificSettingsScreen.DATE_TIME);
        dateTime.add(Integer.valueOf(C1661R.xml.devicesettings_dateformat_2));
        if (getWorldClocksSlotCount() > 0) {
            dateTime.add(Integer.valueOf(C1661R.xml.devicesettings_world_clocks));
        }
        List<Integer> display = deviceSpecificSettings.addRootScreen(DeviceSpecificSettingsScreen.DISPLAY);
        display.add(Integer.valueOf(C1661R.xml.devicesettings_huami2021_displayitems));
        display.add(Integer.valueOf(C1661R.xml.devicesettings_huami2021_shortcuts));
        if (supportsControlCenter()) {
            display.add(Integer.valueOf(C1661R.xml.devicesettings_huami2021_control_center));
        }
        if (supportsShortcutCards(device)) {
            display.add(Integer.valueOf(C1661R.xml.devicesettings_huami2021_shortcut_cards));
        }
        display.add(Integer.valueOf(C1661R.xml.devicesettings_nightmode));
        display.add(Integer.valueOf(C1661R.xml.devicesettings_sleep_mode));
        display.add(Integer.valueOf(C1661R.xml.devicesettings_liftwrist_display_sensitivity_with_smart));
        display.add(Integer.valueOf(C1661R.xml.devicesettings_password));
        display.add(Integer.valueOf(C1661R.xml.devicesettings_huami2021_watchface));
        display.add(Integer.valueOf(C1661R.xml.devicesettings_always_on_display));
        display.add(Integer.valueOf(C1661R.xml.devicesettings_screen_timeout));
        if (supportsAutoBrightness(device)) {
            display.add(Integer.valueOf(C1661R.xml.devicesettings_screen_brightness_withauto));
        } else {
            display.add(Integer.valueOf(C1661R.xml.devicesettings_screen_brightness));
        }
        deviceSpecificSettings.addRootScreen(C1661R.xml.devicesettings_heartrate_sleep_alert_activity_stress_spo2);
        deviceSpecificSettings.addRootScreen(C1661R.xml.devicesettings_inactivity_dnd_no_threshold);
        deviceSpecificSettings.addRootScreen(C1661R.xml.devicesettings_goal_notification);
        List<Integer> workout = deviceSpecificSettings.addRootScreen(DeviceSpecificSettingsScreen.WORKOUT);
        if (hasGps(device)) {
            workout.add(Integer.valueOf(C1661R.xml.devicesettings_gps_agps));
        } else {
            workout.add(Integer.valueOf(C1661R.xml.devicesettings_workout_start_on_phone));
            workout.add(Integer.valueOf(C1661R.xml.devicesettings_workout_send_gps_to_band));
        }
        workout.add(Integer.valueOf(C1661R.xml.devicesettings_workout_keep_screen_on));
        workout.add(Integer.valueOf(C1661R.xml.devicesettings_workout_detection));
        List<Integer> notifications = deviceSpecificSettings.addRootScreen(DeviceSpecificSettingsScreen.CALLS_AND_NOTIFICATIONS);
        if (supportsBluetoothPhoneCalls(device)) {
            notifications.add(Integer.valueOf(C1661R.xml.devicesettings_phone_calls_watch_pair));
        } else {
            notifications.add(Integer.valueOf(C1661R.xml.devicesettings_display_caller));
        }
        notifications.add(Integer.valueOf(C1661R.xml.devicesettings_sound_and_vibration));
        notifications.add(Integer.valueOf(C1661R.xml.devicesettings_vibrationpatterns));
        notifications.add(Integer.valueOf(C1661R.xml.devicesettings_donotdisturb_withauto_and_always));
        notifications.add(Integer.valueOf(C1661R.xml.devicesettings_send_app_notifications));
        notifications.add(Integer.valueOf(C1661R.xml.devicesettings_screen_on_on_notifications));
        notifications.add(Integer.valueOf(C1661R.xml.devicesettings_autoremove_notifications));
        notifications.add(Integer.valueOf(C1661R.xml.devicesettings_canned_reply_16));
        notifications.add(Integer.valueOf(C1661R.xml.devicesettings_transliteration));
        deviceSpecificSettings.addRootScreen(DeviceSpecificSettingsScreen.CALENDAR, C1661R.xml.devicesettings_sync_calendar);
        if (getContactsSlotCount(device) > 0) {
            deviceSpecificSettings.addRootScreen(C1661R.xml.devicesettings_contacts);
        }
        deviceSpecificSettings.addRootScreen(C1661R.xml.devicesettings_offline_voice);
        deviceSpecificSettings.addRootScreen(C1661R.xml.devicesettings_device_actions_without_not_wear);
        deviceSpecificSettings.addRootScreen(C1661R.xml.devicesettings_phone_silent_mode);
        deviceSpecificSettings.addRootScreen(C1661R.xml.devicesettings_buttonactions_upper_long);
        deviceSpecificSettings.addRootScreen(C1661R.xml.devicesettings_buttonactions_lower_short);
        deviceSpecificSettings.addRootScreen(C1661R.xml.devicesettings_weardirection);
        deviceSpecificSettings.addRootScreen(C1661R.xml.devicesettings_camera_remote);
        deviceSpecificSettings.addRootScreen(C1661R.xml.devicesettings_morning_updates);
        List<Integer> connection = deviceSpecificSettings.addRootScreen(DeviceSpecificSettingsScreen.CONNECTION);
        connection.add(Integer.valueOf(C1661R.xml.devicesettings_expose_hr_thirdparty));
        connection.add(Integer.valueOf(C1661R.xml.devicesettings_bt_connected_advertisement));
        connection.add(Integer.valueOf(C1661R.xml.devicesettings_high_mtu));
        List<Integer> developer = deviceSpecificSettings.addRootScreen(DeviceSpecificSettingsScreen.DEVELOPER);
        if (ZeppOsLogsService.isSupported(getPrefs(device))) {
            developer.add(Integer.valueOf(C1661R.xml.devicesettings_app_logs_start_stop));
        }
        if (supportsAlexa(device)) {
            developer.add(Integer.valueOf(C1661R.xml.devicesettings_huami2021_alexa));
        }
        if (supportsWifiHotspot(device)) {
            developer.add(Integer.valueOf(C1661R.xml.devicesettings_wifi_hotspot));
        }
        if (supportsFtpServer(device)) {
            developer.add(Integer.valueOf(C1661R.xml.devicesettings_ftp_server));
        }
        developer.add(Integer.valueOf(C1661R.xml.devicesettings_keep_activity_data_on_device));
        developer.add(Integer.valueOf(C1661R.xml.devicesettings_huami2021_fetch_operation_time_unit));
        return deviceSpecificSettings;
    }

    @Override // id.icapps.savera.devices.huami.HuamiCoordinator
    public List<HuamiVibrationPatternNotificationType> getVibrationPatternNotificationTypes(GBDevice device) {
        List<HuamiVibrationPatternNotificationType> notificationTypes = new ArrayList<>(Arrays.asList(HuamiVibrationPatternNotificationType.APP_ALERTS, HuamiVibrationPatternNotificationType.INCOMING_CALL, HuamiVibrationPatternNotificationType.INCOMING_SMS, HuamiVibrationPatternNotificationType.GOAL_NOTIFICATION, HuamiVibrationPatternNotificationType.ALARM, HuamiVibrationPatternNotificationType.IDLE_ALERTS));
        if (getReminderSlotCount(device) > 0) {
            notificationTypes.add(HuamiVibrationPatternNotificationType.EVENT_REMINDER);
        }
        if (!supportsContinuousFindDevice()) {
            notificationTypes.add(HuamiVibrationPatternNotificationType.FIND_BAND);
        }
        if (supportsToDoList()) {
            notificationTypes.add(HuamiVibrationPatternNotificationType.SCHEDULE);
            notificationTypes.add(HuamiVibrationPatternNotificationType.TODO_LIST);
        }
        return notificationTypes;
    }

    @Override // id.icapps.savera.devices.huami.HuamiCoordinator, id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public DeviceSpecificSettingsCustomizer getDeviceSpecificSettingsCustomizer(GBDevice device) {
        return new ZeppOsSettingsCustomizer(device, getVibrationPatternNotificationTypes(device));
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getBondingStyle() {
        return 3;
    }

    public boolean supportsContinuousFindDevice() {
        return false;
    }

    public boolean supportsAgpsUpdates() {
        return true;
    }

    public boolean sendAgpsAsFileTransfer() {
        return true;
    }

    public boolean supportsGpxUploads() {
        return false;
    }

    public boolean supportsControlCenter() {
        return false;
    }

    public boolean supportsToDoList() {
        return false;
    }

    public boolean mainMenuHasMoreSection() {
        return !supportsControlCenter();
    }

    public boolean supportsWifiHotspot(GBDevice device) {
        return false;
    }

    public boolean supportsFtpServer(GBDevice device) {
        return false;
    }

    public boolean hasGps(GBDevice device) {
        return supportsConfig(device, ZeppOsConfigService.ConfigArg.WORKOUT_GPS_PRESET);
    }

    public boolean supportsAutoBrightness(GBDevice device) {
        return supportsConfig(device, ZeppOsConfigService.ConfigArg.SCREEN_AUTO_BRIGHTNESS);
    }

    public boolean supportsBluetoothPhoneCalls(GBDevice device) {
        return ZeppOsPhoneService.isSupported(getPrefs(device));
    }

    public boolean supportsShortcutCards(GBDevice device) {
        return ZeppOsShortcutCardsService.isSupported(getPrefs(device));
    }

    public boolean supportsAlexa(GBDevice device) {
        return experimentalFeatures(device) && ZeppOsAlexaService.isSupported(getPrefs(device));
    }

    private boolean supportsConfig(GBDevice device, ZeppOsConfigService.ConfigArg config) {
        return ZeppOsConfigService.deviceHasConfig(getPrefs(device), config);
    }

    public static boolean experimentalFeatures(GBDevice device) {
        return getPrefs(device).getBoolean("zepp_os_experimental_features", false);
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean validateAuthKey(String authKey) {
        byte[] authKeyBytes = authKey.trim().getBytes();
        return authKeyBytes.length == 32 || (authKey.trim().startsWith("0x") && authKeyBytes.length == 34);
    }
}
