package id.icapps.savera.devices.huami.miband3;

import android.content.Context;
import android.net.Uri;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.devicesettings.DeviceSpecificSettings;
import id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsScreen;
import id.icapps.savera.devices.InstallHandler;
import id.icapps.savera.devices.huami.HuamiCoordinator;
import id.icapps.savera.devices.miband.MiBandConst;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.service.DeviceSupport;
import id.icapps.savera.service.devices.huami.miband3.MiBand3Support;
import id.icapps.savera.util.Prefs;
import java.util.Date;
import java.util.List;
import java.util.regex.Pattern;

/* loaded from: classes4.dex */
public class MiBand3Coordinator extends HuamiCoordinator {
    @Override // id.icapps.savera.devices.huami.HuamiCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public String getManufacturer() {
        return "Xiaomi";
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator
    protected Pattern getSupportedDeviceName() {
        return Pattern.compile("Mi Band 3|Xiaomi Band 3", 2);
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public InstallHandler findInstallHandler(Uri uri, Context context) {
        MiBand3FWInstallHandler handler = new MiBand3FWInstallHandler(uri, context);
        if (handler.isValid()) {
            return handler;
        }
        return null;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsHeartRateMeasurement(GBDevice device) {
        return true;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsWeather() {
        return true;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsActivityTracks() {
        return true;
    }

    public static String getNightMode(String deviceAddress) {
        Prefs prefs = new Prefs(GBApplication.getDeviceSpecificSharedPrefs(deviceAddress));
        return prefs.getString(MiBandConst.PREF_NIGHT_MODE, "off");
    }

    public static Date getNightModeStart(String deviceAddress) {
        return getTimePreference(MiBandConst.PREF_NIGHT_MODE_START, "16:00", deviceAddress);
    }

    public static Date getNightModeEnd(String deviceAddress) {
        return getTimePreference(MiBandConst.PREF_NIGHT_MODE_END, "07:00", deviceAddress);
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public DeviceSpecificSettings getDeviceSpecificSettings(GBDevice device) {
        DeviceSpecificSettings deviceSpecificSettings = new DeviceSpecificSettings();
        List<Integer> generic = deviceSpecificSettings.addRootScreen(DeviceSpecificSettingsScreen.GENERIC);
        generic.add(Integer.valueOf(C1661R.xml.devicesettings_wearlocation));
        generic.add(Integer.valueOf(C1661R.xml.devicesettings_device_actions));
        List<Integer> dateTime = deviceSpecificSettings.addRootScreen(DeviceSpecificSettingsScreen.DATE_TIME);
        dateTime.add(Integer.valueOf(C1661R.xml.devicesettings_timeformat));
        dateTime.add(Integer.valueOf(C1661R.xml.devicesettings_dateformat));
        List<Integer> display = deviceSpecificSettings.addRootScreen(DeviceSpecificSettingsScreen.DISPLAY);
        display.add(Integer.valueOf(C1661R.xml.devicesettings_miband3));
        display.add(Integer.valueOf(C1661R.xml.devicesettings_nightmode));
        display.add(Integer.valueOf(C1661R.xml.devicesettings_liftwrist_display));
        display.add(Integer.valueOf(C1661R.xml.devicesettings_donotdisturb_lift_wrist));
        display.add(Integer.valueOf(C1661R.xml.devicesettings_swipeunlock));
        List<Integer> health = deviceSpecificSettings.addRootScreen(DeviceSpecificSettingsScreen.HEALTH);
        health.add(Integer.valueOf(C1661R.xml.devicesettings_heartrate_sleep));
        health.add(Integer.valueOf(C1661R.xml.devicesettings_inactivity_dnd));
        health.add(Integer.valueOf(C1661R.xml.devicesettings_goal_notification));
        List<Integer> notifications = deviceSpecificSettings.addRootScreen(DeviceSpecificSettingsScreen.NOTIFICATIONS);
        notifications.add(Integer.valueOf(C1661R.xml.devicesettings_donotdisturb_withauto));
        notifications.add(Integer.valueOf(C1661R.xml.devicesettings_phone_silent_mode));
        notifications.add(Integer.valueOf(C1661R.xml.devicesettings_transliteration));
        List<Integer> calendar = deviceSpecificSettings.addRootScreen(DeviceSpecificSettingsScreen.CALENDAR);
        calendar.add(Integer.valueOf(C1661R.xml.devicesettings_sync_calendar));
        calendar.add(Integer.valueOf(C1661R.xml.devicesettings_reserve_reminders_calendar));
        List<Integer> connection = deviceSpecificSettings.addRootScreen(DeviceSpecificSettingsScreen.CONNECTION);
        connection.add(Integer.valueOf(C1661R.xml.devicesettings_expose_hr_thirdparty));
        connection.add(Integer.valueOf(C1661R.xml.devicesettings_bt_connected_advertisement));
        connection.add(Integer.valueOf(C1661R.xml.devicesettings_overwrite_settings_on_connection));
        List<Integer> developer = deviceSpecificSettings.addRootScreen(DeviceSpecificSettingsScreen.DEVELOPER);
        developer.add(Integer.valueOf(C1661R.xml.devicesettings_huami2021_fetch_operation_time_unit));
        return deviceSpecificSettings;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public String[] getSupportedLanguageSettings(GBDevice device) {
        return new String[]{"auto", "ar_SA", "de_DE", "en_US", "es_ES", "fr_FR", "id_ID", "it_IT", "ja_JP", "ko_KO", "pt_PT", "nl_NL", "pl_PL", "ru_RU", "th_TH", "tr_TR", "uk_UA", "vi_VN", "zh_CN", "zh_TW"};
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public Class<? extends DeviceSupport> getDeviceSupportClass() {
        return MiBand3Support.class;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public int getDeviceNameResource() {
        return C1661R.string.devicetype_miband3;
    }

    @Override // id.icapps.savera.devices.huami.HuamiCoordinator, id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getDefaultIconResource() {
        return C1661R.drawable.ic_device_miband2;
    }

    @Override // id.icapps.savera.devices.huami.HuamiCoordinator, id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getDisabledIconResource() {
        return C1661R.drawable.ic_device_miband2_disabled;
    }
}
