package id.icapps.savera.devices.huawei;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;
import androidx.appcompat.app.AppCompatDelegate;
import ch.qos.logback.core.net.SyslogConstants;
import de.greenrobot.dao.query.QueryBuilder;
import de.greenrobot.dao.query.WhereCondition;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.GBException;
import id.icapps.savera.activities.CameraActivity;
import id.icapps.savera.activities.appmanager.AppManagerActivity;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.activities.devicesettings.DeviceSpecificSettings;
import id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsScreen;
import id.icapps.savera.devices.InstallHandler;
import id.icapps.savera.devices.hplus.HPlusWeatherCode;
import id.icapps.savera.devices.huawei.packets.App;
import id.icapps.savera.devices.huawei.packets.Notifications;
import id.icapps.savera.devices.huawei.packets.Watchface;
import id.icapps.savera.entities.BaseActivitySummaryDao;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.Device;
import id.icapps.savera.entities.HuaweiActivitySampleDao;
import id.icapps.savera.entities.HuaweiWorkoutDataSampleDao;
import id.icapps.savera.entities.HuaweiWorkoutPaceSampleDao;
import id.icapps.savera.entities.HuaweiWorkoutSummarySample;
import id.icapps.savera.entities.HuaweiWorkoutSummarySampleDao;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.util.C2505GB;
import java.nio.ByteBuffer;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes15.dex */
public class HuaweiCoordinator {
    private App.AppDeviceParams appDeviceParams;
    byte[] expandCapabilities;
    private int maxContactsCount;
    byte notificationCapabilities;
    ByteBuffer notificationConstraints;
    private final HuaweiCoordinatorSupplier parent;
    private Watchface.WatchfaceDeviceParams watchfaceDeviceParams;
    Logger LOG = LoggerFactory.getLogger((Class<?>) HuaweiCoordinator.class);
    TreeMap<Integer, byte[]> commandsPerService = new TreeMap<>();
    private boolean supportsTruSleepNewSync = false;
    private boolean supportsGpsNewSync = false;
    private boolean transactionCrypted = true;

    public HuaweiCoordinator(HuaweiCoordinatorSupplier parent) {
        this.expandCapabilities = null;
        this.notificationCapabilities = (byte) -1;
        this.notificationConstraints = null;
        this.maxContactsCount = 0;
        this.parent = parent;
        for (String key : getCapabilitiesSharedPreferences().getAll().keySet()) {
            try {
                int service = Integer.parseInt(key);
                byte[] commands = C2505GB.hexStringToByteArray(getCapabilitiesSharedPreferences().getString(key, "00"));
                this.commandsPerService.put(Integer.valueOf(service), commands);
            } catch (NumberFormatException e) {
                if (key.equals("expandCapabilities")) {
                    this.expandCapabilities = C2505GB.hexStringToByteArray(getCapabilitiesSharedPreferences().getString(key, "00"));
                }
                if (key.equals("notificationCapabilities")) {
                    this.notificationCapabilities = (byte) getCapabilitiesSharedPreferences().getInt(key, -1);
                }
                if (key.equals("notificationConstraints")) {
                    this.notificationConstraints = ByteBuffer.wrap(C2505GB.hexStringToByteArray(getCapabilitiesSharedPreferences().getString(key, C2505GB.hexdump(Notifications.defaultConstraints))));
                }
                if (key.equals("maxContactsCount")) {
                    this.maxContactsCount = getCapabilitiesSharedPreferences().getInt(key, 0);
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void deleteDevice(GBDevice gbDevice, Device device, DaoSession session) throws GBException {
        long deviceId = device.getId().longValue();
        QueryBuilder<?> qb = session.getHuaweiActivitySampleDao().queryBuilder();
        qb.where(HuaweiActivitySampleDao.Properties.DeviceId.m411eq(Long.valueOf(deviceId)), new WhereCondition[0]).buildDelete().executeDeleteWithoutDetachingEntities();
        QueryBuilder<HuaweiWorkoutSummarySample> qb2 = session.getHuaweiWorkoutSummarySampleDao().queryBuilder();
        List<HuaweiWorkoutSummarySample> workouts = qb2.where(HuaweiWorkoutSummarySampleDao.Properties.DeviceId.m411eq(Long.valueOf(deviceId)), new WhereCondition[0]).build().list();
        for (HuaweiWorkoutSummarySample sample : workouts) {
            session.getHuaweiWorkoutDataSampleDao().queryBuilder().where(HuaweiWorkoutDataSampleDao.Properties.WorkoutId.m411eq(sample.getWorkoutId()), new WhereCondition[0]).buildDelete().executeDeleteWithoutDetachingEntities();
            session.getHuaweiWorkoutPaceSampleDao().queryBuilder().where(HuaweiWorkoutPaceSampleDao.Properties.WorkoutId.m411eq(sample.getWorkoutId()), new WhereCondition[0]).buildDelete().executeDeleteWithoutDetachingEntities();
        }
        session.getHuaweiWorkoutSummarySampleDao().queryBuilder().where(HuaweiWorkoutSummarySampleDao.Properties.DeviceId.m411eq(Long.valueOf(deviceId)), new WhereCondition[0]).buildDelete().executeDeleteWithoutDetachingEntities();
        session.getBaseActivitySummaryDao().queryBuilder().where(BaseActivitySummaryDao.Properties.DeviceId.m411eq(Long.valueOf(deviceId)), new WhereCondition[0]).buildDelete().executeDeleteWithoutDetachingEntities();
    }

    private SharedPreferences getCapabilitiesSharedPreferences() {
        return GBApplication.getContext().getSharedPreferences("huawei_coordinator_capatilities" + this.parent.getDeviceType().name(), 0);
    }

    private SharedPreferences getDeviceSpecificSharedPreferences(GBDevice gbDevice) {
        return GBApplication.getDeviceSpecificSharedPrefs(gbDevice.getAddress());
    }

    public boolean getForceOption(GBDevice gbDevice, String option) {
        return getDeviceSpecificSharedPreferences(gbDevice).getBoolean(option, false);
    }

    private void saveCommandsForService(int service, byte[] commands) {
        this.commandsPerService.put(Integer.valueOf(service), commands);
        getCapabilitiesSharedPreferences().edit().putString(String.valueOf(service), C2505GB.hexdump(commands)).apply();
    }

    public void saveExpandCapabilities(byte[] capabilities) {
        this.expandCapabilities = capabilities;
        getCapabilitiesSharedPreferences().edit().putString("expandCapabilities", C2505GB.hexdump(capabilities)).apply();
    }

    public void saveNotificationCapabilities(byte capabilities) {
        this.notificationCapabilities = capabilities;
        getCapabilitiesSharedPreferences().edit().putInt("notificationCapabilities", capabilities).apply();
    }

    public void saveNotificationConstraints(ByteBuffer constraints) {
        this.notificationConstraints = constraints;
        getCapabilitiesSharedPreferences().edit().putString("notificationConstraints", C2505GB.hexdump(constraints.array())).apply();
    }

    public void saveMaxContactsCount(int maxContactsCount) {
        this.maxContactsCount = maxContactsCount;
        getCapabilitiesSharedPreferences().edit().putInt("maxContactsCount", maxContactsCount).apply();
    }

    public void addCommandsForService(int service, byte[] commands) {
        if (!this.commandsPerService.containsKey(Integer.valueOf(service))) {
            saveCommandsForService(service, commands);
            return;
        }
        byte[] saved = this.commandsPerService.get(Integer.valueOf(service));
        if (saved == null) {
            saveCommandsForService(service, commands);
            return;
        }
        if (saved.length != commands.length) {
            saveCommandsForService(service, commands);
            return;
        }
        boolean changed = false;
        int i = 0;
        while (true) {
            if (i >= saved.length) {
                break;
            }
            if (saved[i] == commands[i]) {
                i++;
            } else {
                changed = true;
                break;
            }
        }
        if (changed) {
            saveCommandsForService(service, commands);
        }
    }

    public byte[] getCommandsForService(int service) {
        return this.commandsPerService.get(Integer.valueOf(service));
    }

    public void printCommandsPerService() {
        StringBuilder msg = new StringBuilder();
        for (Map.Entry<Integer, byte[]> entry : this.commandsPerService.entrySet()) {
            msg.append("ServiceID: ").append(Integer.toHexString(entry.getKey().intValue())).append(" => Commands: ");
            for (byte b : entry.getValue()) {
                msg.append(Integer.toHexString(b)).append(StringUtils.SPACE);
            }
            msg.append(StringUtils.f882LF);
        }
        this.LOG.info(msg.toString());
    }

    private boolean supportsCommandForService(int service, int command) {
        byte[] commands = this.commandsPerService.get(Integer.valueOf(service));
        if (commands == null) {
            return false;
        }
        for (byte b : commands) {
            if (b == ((byte) command)) {
                return true;
            }
        }
        return false;
    }

    private boolean supportsExpandCapability(int which) {
        if (this.expandCapabilities == null) {
            this.LOG.debug("Expand capabilities is null");
            return false;
        }
        if (which >= this.expandCapabilities.length * 8) {
            this.LOG.debug("Capability is not supported");
            return false;
        }
        int capability = 1 << (which % 8);
        return (this.expandCapabilities[which / 8] & capability) == capability;
    }

    private boolean supportsNotificationConstraint(byte which) {
        return this.notificationConstraints.get(which) == 1;
    }

    private int getNotificationConstraint(byte which) {
        return this.notificationConstraints.getShort(which);
    }

    public DeviceSpecificSettings getDeviceSpecificSettings(GBDevice device) {
        DeviceSpecificSettings deviceSpecificSettings = new DeviceSpecificSettings();
        if (supportsInactivityWarnings()) {
            deviceSpecificSettings.addRootScreen(DeviceSpecificSettingsScreen.HEALTH, C1661R.xml.devicesettings_inactivity_sheduled);
        }
        if (supportsTruSleep()) {
            deviceSpecificSettings.addRootScreen(DeviceSpecificSettingsScreen.HEALTH, C1661R.xml.devicesettings_trusleep);
        }
        if (supportsHeartRate()) {
            deviceSpecificSettings.addRootScreen(DeviceSpecificSettingsScreen.HEALTH, C1661R.xml.devicesettings_heartrate_automatic_enable);
        }
        if (supportsSPo2()) {
            deviceSpecificSettings.addRootScreen(DeviceSpecificSettingsScreen.HEALTH, C1661R.xml.devicesettings_spo_automatic_enable);
        }
        if (supportsTemperature()) {
            deviceSpecificSettings.addRootScreen(DeviceSpecificSettingsScreen.HEALTH, C1661R.xml.devicesettings_temperature_automatic_enable);
        }
        List<Integer> notifications = deviceSpecificSettings.addRootScreen(DeviceSpecificSettingsScreen.NOTIFICATIONS);
        notifications.add(Integer.valueOf(C1661R.xml.devicesettings_notifications_enable));
        if (supportsNotificationOnBluetoothLoss()) {
            notifications.add(Integer.valueOf(C1661R.xml.devicesettings_disconnectnotification_noshed));
        }
        if (supportsDoNotDisturb(device)) {
            notifications.add(Integer.valueOf(C1661R.xml.devicesettings_donotdisturb_allday_liftwirst_notwear));
        }
        if (supportsSendingGps()) {
            deviceSpecificSettings.addRootScreen(DeviceSpecificSettingsScreen.WORKOUT, C1661R.xml.devicesettings_workout_send_gps_to_band);
        }
        deviceSpecificSettings.addRootScreen(C1661R.xml.devicesettings_find_phone);
        deviceSpecificSettings.addRootScreen(C1661R.xml.devicesettings_disable_find_phone_with_dnd);
        deviceSpecificSettings.addRootScreen(C1661R.xml.devicesettings_allow_accept_reject_calls);
        if (supportsCameraRemote()) {
            deviceSpecificSettings.addRootScreen(C1661R.xml.devicesettings_camera_remote);
        }
        if (getContactsSlotCount(device) > 0) {
            deviceSpecificSettings.addRootScreen(C1661R.xml.devicesettings_contacts);
        }
        if (supportsDateFormat()) {
            List<Integer> dateTime = deviceSpecificSettings.addRootScreen(DeviceSpecificSettingsScreen.DATE_TIME);
            dateTime.add(Integer.valueOf(C1661R.xml.devicesettings_dateformat));
            dateTime.add(Integer.valueOf(C1661R.xml.devicesettings_timeformat));
        }
        if (supportsP2PService() && supportsCalendar()) {
            deviceSpecificSettings.addRootScreen(DeviceSpecificSettingsScreen.CALENDAR, C1661R.xml.devicesettings_sync_calendar);
        }
        if (supportsWearLocation(device)) {
            deviceSpecificSettings.addRootScreen(DeviceSpecificSettingsScreen.DISPLAY, C1661R.xml.devicesettings_wearlocation);
        }
        if (supportsAutoWorkMode()) {
            deviceSpecificSettings.addRootScreen(DeviceSpecificSettingsScreen.DISPLAY, C1661R.xml.devicesettings_workmode);
        }
        if (supportsActivateOnLift()) {
            deviceSpecificSettings.addRootScreen(DeviceSpecificSettingsScreen.DISPLAY, C1661R.xml.devicesettings_liftwrist_display_noshed);
        }
        if (supportsRotateToCycleInfo()) {
            deviceSpecificSettings.addRootScreen(DeviceSpecificSettingsScreen.DISPLAY, C1661R.xml.devicesettings_rotatewrist_cycleinfo);
        }
        if (supportsTemperature()) {
            deviceSpecificSettings.addRootScreen(DeviceSpecificSettingsScreen.DISPLAY, C1661R.xml.devicesettings_temperature_scale_cf);
        }
        List<Integer> developer = deviceSpecificSettings.addRootScreen(DeviceSpecificSettingsScreen.DEVELOPER);
        developer.add(Integer.valueOf(C1661R.xml.devicesettings_huawei_debug));
        return deviceSpecificSettings;
    }

    public boolean supportsDateFormat() {
        return supportsCommandForService(1, 4);
    }

    public boolean supportsActivateOnLift() {
        return supportsCommandForService(1, 9);
    }

    public boolean supportsDoNotDisturb() {
        return supportsCommandForService(1, 10);
    }

    public boolean supportsDoNotDisturb(GBDevice gbDevice) {
        return supportsDoNotDisturb() || getForceOption(gbDevice, DeviceSettingsPreferenceConst.PREF_FORCE_DND_SUPPORT);
    }

    public boolean supportsActivityType() {
        return supportsCommandForService(1, 18);
    }

    public boolean supportsWearLocation() {
        return supportsCommandForService(1, 26);
    }

    public boolean supportsWearLocation(GBDevice gbDevice) {
        return supportsWearLocation() || getForceOption(gbDevice, DeviceSettingsPreferenceConst.PREF_FORCE_ENABLE_WEAR_LOCATION);
    }

    public boolean supportsRotateToCycleInfo() {
        return supportsCommandForService(1, 27);
    }

    public boolean supportsQueryDndLiftWristDisturbType() {
        return supportsCommandForService(1, 29);
    }

    public boolean supportsCameraRemote() {
        return supportsCommandForService(1, 41) && CameraActivity.supportsCamera();
    }

    public boolean supportsContacts() {
        return supportsCommandForService(3, 1);
    }

    public boolean supportsCalendarEvents() {
        return supportsP2PService() && supportsCalendar();
    }

    public boolean supportsAcceptAgreement() {
        return supportsCommandForService(1, 48);
    }

    public boolean supportsSettingRelated() {
        return supportsCommandForService(1, 49);
    }

    public boolean supportsTimeAndZoneId() {
        return supportsCommandForService(1, 50);
    }

    public boolean supportsConnectStatus() {
        return supportsCommandForService(1, 53);
    }

    public boolean supportsExpandCapability() {
        return supportsCommandForService(1, 55);
    }

    public boolean supportsNotificationAlert() {
        return supportsCommandForService(2, 1);
    }

    public boolean supportsNotification() {
        return supportsCommandForService(2, 4);
    }

    public boolean supportsWearMessagePush() {
        return supportsCommandForService(2, 8);
    }

    public boolean supportsMotionGoal() {
        return supportsCommandForService(7, 1);
    }

    public boolean supportsInactivityWarnings() {
        return supportsCommandForService(7, 6);
    }

    public boolean supportsActivityReminder() {
        return supportsCommandForService(7, 7);
    }

    public boolean supportsDeviceReportThreshold() {
        return supportsCommandForService(7, 14);
    }

    public boolean supportsTruSleep() {
        return supportsCommandForService(7, 22);
    }

    public boolean supportsHeartRate() {
        return supportsCommandForService(7, 23);
    }

    public boolean supportsHeartRate(GBDevice gbDevice) {
        return supportsHeartRate() || getForceOption(gbDevice, DeviceSettingsPreferenceConst.PREF_FORCE_ENABLE_HEARTRATE_SUPPORT);
    }

    public boolean supportsFitnessRestHeartRate() {
        return supportsCommandForService(7, 35);
    }

    public boolean supportsSPo2() {
        return supportsCommandForService(7, 36);
    }

    public boolean supportsSPo2(GBDevice gbDevice) {
        return supportsSPo2() || getForceOption(gbDevice, DeviceSettingsPreferenceConst.PREF_FORCE_ENABLE_SPO2_SUPPORT);
    }

    public boolean supportsRunPaceConfig() {
        return supportsCommandForService(7, 40);
    }

    public boolean supportsFitnessThresholdValue() {
        return supportsCommandForService(7, 41);
    }

    public boolean supportsFitnessThresholdValueV2() {
        return supportsExpandCapability(HPlusWeatherCode.OVERCAST_NIGHT) || supportsExpandCapability(156);
    }

    public boolean supportsTemperature() {
        return supportsExpandCapability(29);
    }

    public boolean supportsEventAlarm() {
        return supportsCommandForService(8, 1);
    }

    public boolean supportsSmartAlarm() {
        return supportsCommandForService(8, 2);
    }

    public boolean supportsSmartAlarm(GBDevice gbDevice) {
        return supportsSmartAlarm() || getForceOption(gbDevice, DeviceSettingsPreferenceConst.PREF_FORCE_ENABLE_SMART_ALARM);
    }

    public boolean supportsSmartAlarm(GBDevice gbDevice, int alarmPosition) {
        return supportsSmartAlarm(gbDevice) && alarmPosition == 0;
    }

    public boolean forcedSmartWakeup(GBDevice device, int alarmPosition) {
        return supportsSmartAlarm(device, alarmPosition) && alarmPosition == 0;
    }

    public boolean supportsChangingAlarm() {
        return supportsCommandForService(8, 3);
    }

    public boolean supportsNotificationOnBluetoothLoss() {
        return supportsCommandForService(11, 3);
    }

    public boolean supportsLanguageSetting() {
        return supportsCommandForService(12, 1);
    }

    public boolean supportsWatchfaceParams() {
        return supportsCommandForService(39, 1);
    }

    public boolean supportsAppParams() {
        return supportsCommandForService(42, 6);
    }

    public boolean supportsWeather() {
        return supportsCommandForService(15, 1);
    }

    public boolean supportsWeatherUnit() {
        return supportsCommandForService(15, 5);
    }

    public boolean supportsWeatherExtended() {
        return supportsCommandForService(15, 6);
    }

    public boolean supportsWeatherForecasts() {
        return supportsCommandForService(15, 8);
    }

    public boolean supportsWeatherMoonRiseSet() {
        return supportsCommandForService(15, 10);
    }

    public boolean supportsWeatherTides() {
        return supportsCommandForService(15, 11);
    }

    public boolean supportsWeatherUvIndex() {
        return supportsExpandCapability(47);
    }

    public boolean supportsWorkouts() {
        return supportsCommandForService(23, 1);
    }

    public boolean supportsWorkoutsTrustHeartRate() {
        return supportsCommandForService(23, 23);
    }

    public boolean supportsSendingGps() {
        return supportsCommandForService(24, 2);
    }

    public boolean supportsAccount() {
        return supportsCommandForService(26, 1);
    }

    public boolean supportsAccountJudgment() {
        return supportsCommandForService(26, 5);
    }

    public boolean supportsAccountSwitch() {
        return supportsCommandForService(26, 6);
    }

    public boolean supportsDiffAccountPairingOptimization() {
        if (supportsExpandCapability()) {
            return supportsExpandCapability(172);
        }
        return false;
    }

    public boolean supportsMusic() {
        return supportsCommandForService(37, 2);
    }

    public boolean supportsAutoWorkMode() {
        return supportsCommandForService(38, 2);
    }

    public boolean supportsMenstrual() {
        return supportsCommandForService(50, 1);
    }

    public boolean supportsP2PService() {
        return supportsCommandForService(52, 1);
    }

    public boolean supportsExternalCalendarService() {
        if (supportsExpandCapability()) {
            return supportsExpandCapability(SyslogConstants.LOG_LOCAL7);
        }
        return false;
    }

    public boolean supportsCalendar() {
        if (supportsExpandCapability()) {
            return supportsExpandCapability(171) || supportsExpandCapability(SyslogConstants.LOG_LOCAL7);
        }
        return false;
    }

    public boolean supportsMultiDevice() {
        if (supportsExpandCapability()) {
            return supportsExpandCapability(AppCompatDelegate.FEATURE_SUPPORT_ACTION_BAR_OVERLAY);
        }
        return false;
    }

    public boolean supportsPromptPushMessage() {
        return ((this.notificationCapabilities >> 1) & 1) == 0;
    }

    public boolean supportsOutgoingCall() {
        return ((this.notificationCapabilities >> 2) & 1) == 0;
    }

    public boolean supportsYellowPages() {
        return supportsNotificationConstraint((byte) 4);
    }

    public boolean supportsContentSIgn() {
        return supportsNotificationConstraint((byte) 10);
    }

    public boolean supportsIncomingNumber() {
        return supportsNotificationConstraint((byte) 16);
    }

    public int getContentFormat() {
        return getNotificationConstraint((byte) 0);
    }

    public int getYellowPagesFormat() {
        return getNotificationConstraint((byte) 6);
    }

    public int getContentSignFormat() {
        return getNotificationConstraint((byte) 12);
    }

    public int getIncomingFormatFormat() {
        return getNotificationConstraint((byte) 18);
    }

    public int getContentLength() {
        return getNotificationConstraint((byte) 2);
    }

    public int getYellowPagesLength() {
        return getNotificationConstraint((byte) 8);
    }

    public int getContentSignLength() {
        return getNotificationConstraint((byte) 14);
    }

    public int getIncomingNumberLength() {
        return getNotificationConstraint((byte) 20);
    }

    public int getAlarmSlotCount(GBDevice gbDevice) {
        int alarmCount = 0;
        if (supportsEventAlarm()) {
            alarmCount = 0 + 5;
        }
        if (supportsSmartAlarm(gbDevice)) {
            return alarmCount + 1;
        }
        return alarmCount;
    }

    public int getContactsSlotCount(GBDevice device) {
        if (supportsContacts()) {
            return this.maxContactsCount;
        }
        return 0;
    }

    public void setTransactionCrypted(boolean crypted) {
        this.transactionCrypted = crypted;
    }

    public boolean isTransactionCrypted() {
        return this.transactionCrypted;
    }

    public String[] getSupportedLanguageSettings(GBDevice device) {
        return new String[]{"auto", "cs_CZ", "de_DE", "en_US", "es_ES", "fr_FR", "it_IT", "pt_BR", "ru_RU", "tr_TR", "zh_CN", "zh_TW"};
    }

    public short getWidth() {
        return (short) this.watchfaceDeviceParams.width;
    }

    public short getHeight() {
        return (short) this.watchfaceDeviceParams.height;
    }

    public void setWatchfaceDeviceParams(Watchface.WatchfaceDeviceParams watchfaceDeviceParams) {
        this.watchfaceDeviceParams = watchfaceDeviceParams;
    }

    public void setAppDeviceParams(App.AppDeviceParams appDeviceParams) {
        this.appDeviceParams = appDeviceParams;
    }

    public App.AppDeviceParams getAppDeviceParams() {
        return this.appDeviceParams;
    }

    public Class<? extends Activity> getAppManagerActivity() {
        return AppManagerActivity.class;
    }

    public boolean getSupportsAppListFetching() {
        return true;
    }

    public boolean getSupportsAppsManagement(GBDevice device) {
        return true;
    }

    public boolean getSupportsInstalledAppManagement(GBDevice device) {
        return supportsAppParams();
    }

    public boolean getSupportsCachedAppManagement(GBDevice device) {
        return false;
    }

    public InstallHandler getInstallHandler(Uri uri, Context context) {
        HuaweiInstallHandler handler = new HuaweiInstallHandler(uri, context);
        if (handler.isValid()) {
            return handler;
        }
        return null;
    }

    public boolean getSupportsTruSleepNewSync() {
        return this.supportsTruSleepNewSync;
    }

    public void setSupportsTruSleepNewSync(boolean supportsTruSleepNewSync) {
        this.supportsTruSleepNewSync = supportsTruSleepNewSync;
    }

    public boolean isSupportsGpsNewSync() {
        return this.supportsGpsNewSync;
    }

    public void setSupportsGpsNewSync(boolean supportsGpsNewSync) {
        this.supportsGpsNewSync = supportsGpsNewSync;
    }
}
