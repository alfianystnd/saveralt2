package id.icapps.savera.devices.huami.amazfitbipu;

import android.content.Context;
import android.net.Uri;
import id.icapps.savera.C1661R;
import id.icapps.savera.activities.devicesettings.DeviceSpecificSettings;
import id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsScreen;
import id.icapps.savera.devices.InstallHandler;
import id.icapps.savera.devices.huami.HuamiCoordinator;
import id.icapps.savera.devices.miband.MiBandConst;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.service.DeviceSupport;
import id.icapps.savera.service.devices.huami.amazfitbipu.AmazfitBipUSupport;
import java.util.List;
import java.util.regex.Pattern;

/* loaded from: classes5.dex */
public class AmazfitBipUCoordinator extends HuamiCoordinator {
    @Override // id.icapps.savera.devices.huami.HuamiCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public String getManufacturer() {
        return MiBandConst.MI_AMAZFIT;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator
    protected Pattern getSupportedDeviceName() {
        return Pattern.compile("Amazfit Bip U", 2);
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public InstallHandler findInstallHandler(Uri uri, Context context) {
        AmazfitBipUFWInstallHandler handler = new AmazfitBipUFWInstallHandler(uri, context);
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
    public boolean supportsActivityTracks() {
        return true;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsWeather() {
        return true;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsMusicInfo() {
        return true;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsUnicodeEmojis() {
        return true;
    }

    @Override // id.icapps.savera.devices.huami.HuamiCoordinator, id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsAlarmSnoozing() {
        return false;
    }

    @Override // id.icapps.savera.devices.huami.HuamiCoordinator, id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getReminderSlotCount(GBDevice device) {
        return 0;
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
    public DeviceSpecificSettings getDeviceSpecificSettings(GBDevice device) {
        DeviceSpecificSettings deviceSpecificSettings = new DeviceSpecificSettings();
        List<Integer> generic = deviceSpecificSettings.addRootScreen(DeviceSpecificSettingsScreen.GENERIC);
        generic.add(Integer.valueOf(C1661R.xml.devicesettings_wearlocation));
        generic.add(Integer.valueOf(C1661R.xml.devicesettings_device_actions));
        List<Integer> dateTime = deviceSpecificSettings.addRootScreen(DeviceSpecificSettingsScreen.DATE_TIME);
        dateTime.add(Integer.valueOf(C1661R.xml.devicesettings_timeformat));
        dateTime.add(Integer.valueOf(C1661R.xml.devicesettings_world_clocks));
        List<Integer> display = deviceSpecificSettings.addRootScreen(DeviceSpecificSettingsScreen.DISPLAY);
        display.add(Integer.valueOf(C1661R.xml.devicesettings_amazfitbipu));
        display.add(Integer.valueOf(C1661R.xml.devicesettings_liftwrist_display_sensitivity));
        List<Integer> health = deviceSpecificSettings.addRootScreen(DeviceSpecificSettingsScreen.HEALTH);
        health.add(Integer.valueOf(C1661R.xml.devicesettings_heartrate_sleep_alert_activity_stress));
        health.add(Integer.valueOf(C1661R.xml.devicesettings_inactivity_dnd));
        health.add(Integer.valueOf(C1661R.xml.devicesettings_goal_notification));
        List<Integer> workout = deviceSpecificSettings.addRootScreen(DeviceSpecificSettingsScreen.WORKOUT);
        workout.add(Integer.valueOf(C1661R.xml.devicesettings_workout_start_on_phone));
        workout.add(Integer.valueOf(C1661R.xml.devicesettings_workout_send_gps_to_band));
        List<Integer> notifications = deviceSpecificSettings.addRootScreen(DeviceSpecificSettingsScreen.NOTIFICATIONS);
        notifications.add(Integer.valueOf(C1661R.xml.devicesettings_custom_emoji_font));
        notifications.add(Integer.valueOf(C1661R.xml.devicesettings_vibrationpatterns));
        notifications.add(Integer.valueOf(C1661R.xml.devicesettings_phone_silent_mode));
        notifications.add(Integer.valueOf(C1661R.xml.devicesettings_transliteration));
        List<Integer> calendar = deviceSpecificSettings.addRootScreen(DeviceSpecificSettingsScreen.CALENDAR);
        calendar.add(Integer.valueOf(C1661R.xml.devicesettings_sync_calendar));
        calendar.add(Integer.valueOf(C1661R.xml.devicesettings_reserve_reminders_calendar));
        List<Integer> connection = deviceSpecificSettings.addRootScreen(DeviceSpecificSettingsScreen.CONNECTION);
        connection.add(Integer.valueOf(C1661R.xml.devicesettings_expose_hr_thirdparty));
        connection.add(Integer.valueOf(C1661R.xml.devicesettings_bt_connected_advertisement));
        connection.add(Integer.valueOf(C1661R.xml.devicesettings_high_mtu));
        connection.add(Integer.valueOf(C1661R.xml.devicesettings_overwrite_settings_on_connection));
        List<Integer> developer = deviceSpecificSettings.addRootScreen(DeviceSpecificSettingsScreen.DEVELOPER);
        developer.add(Integer.valueOf(C1661R.xml.devicesettings_huami2021_fetch_operation_time_unit));
        return deviceSpecificSettings;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public String[] getSupportedLanguageSettings(GBDevice device) {
        return new String[]{"auto", "cs_CZ", "de_DE", "el_GR", "en_US", "es_ES", "fr_FR", "id_ID", "it_IT", "ja_JP", "ko_KO", "nl_NL", "pl_PL", "pt_BR", "ru_RU", "th_TH", "tr_TR", "uk_UA", "vi_VN", "zh_CH", "zh_TW"};
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public Class<? extends DeviceSupport> getDeviceSupportClass() {
        return AmazfitBipUSupport.class;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getBondingStyle() {
        return 3;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public int getDeviceNameResource() {
        return C1661R.string.devicetype_amazfit_bipu;
    }

    @Override // id.icapps.savera.devices.huami.HuamiCoordinator, id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getDefaultIconResource() {
        return C1661R.drawable.ic_device_amazfit_bip;
    }

    @Override // id.icapps.savera.devices.huami.HuamiCoordinator, id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getDisabledIconResource() {
        return C1661R.drawable.ic_device_amazfit_bip_disabled;
    }
}
