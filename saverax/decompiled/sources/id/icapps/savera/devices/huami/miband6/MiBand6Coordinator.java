package id.icapps.savera.devices.huami.miband6;

import android.content.Context;
import android.net.Uri;
import id.icapps.savera.C1661R;
import id.icapps.savera.activities.devicesettings.DeviceSpecificSettings;
import id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsScreen;
import id.icapps.savera.capabilities.HeartRateCapability;
import id.icapps.savera.capabilities.password.PasswordCapabilityImpl;
import id.icapps.savera.devices.InstallHandler;
import id.icapps.savera.devices.huami.HuamiConst;
import id.icapps.savera.devices.huami.HuamiCoordinator;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.service.DeviceSupport;
import id.icapps.savera.service.devices.huami.miband6.MiBand6Support;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

/* loaded from: classes16.dex */
public class MiBand6Coordinator extends HuamiCoordinator {
    @Override // id.icapps.savera.devices.huami.HuamiCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public String getManufacturer() {
        return "Xiaomi";
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator
    protected Pattern getSupportedDeviceName() {
        return Pattern.compile(HuamiConst.MI_BAND6_NAME, 2);
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public InstallHandler findInstallHandler(Uri uri, Context context) {
        MiBand6FWInstallHandler handler = new MiBand6FWInstallHandler(uri, context);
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
    public boolean supportsUnicodeEmojis() {
        return true;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsActivityTracks() {
        return true;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsMusicInfo() {
        return true;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsPai() {
        return true;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsStressMeasurement() {
        return true;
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
        List<Integer> dateTime = deviceSpecificSettings.addRootScreen(DeviceSpecificSettingsScreen.DATE_TIME);
        dateTime.add(Integer.valueOf(C1661R.xml.devicesettings_timeformat));
        dateTime.add(Integer.valueOf(C1661R.xml.devicesettings_dateformat));
        dateTime.add(Integer.valueOf(C1661R.xml.devicesettings_world_clocks));
        List<Integer> display = deviceSpecificSettings.addRootScreen(DeviceSpecificSettingsScreen.DISPLAY);
        display.add(Integer.valueOf(C1661R.xml.devicesettings_miband6));
        display.add(Integer.valueOf(C1661R.xml.devicesettings_nightmode));
        display.add(Integer.valueOf(C1661R.xml.devicesettings_liftwrist_display_sensitivity));
        display.add(Integer.valueOf(C1661R.xml.devicesettings_swipeunlock));
        display.add(Integer.valueOf(C1661R.xml.devicesettings_password));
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

    @Override // id.icapps.savera.devices.huami.HuamiCoordinator, id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int[] getSupportedDeviceSpecificAuthenticationSettings() {
        return new int[]{C1661R.xml.devicesettings_pairingkey, C1661R.xml.devicesettings_miband6_new_protocol, C1661R.xml.devicesettings_miband6_new_auth_protocol_explanation};
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public String[] getSupportedLanguageSettings(GBDevice device) {
        return new String[]{"auto", "ar_SA", "cs_CZ", "de_DE", "el_GR", "en_US", "es_ES", "fr_FR", "he_IL", "id_ID", "it_IT", "nl_NL", "pt_PT", "pl_PL", "ro_RO", "ru_RU", "th_TH", "tr_TR", "uk_UA", "vi_VN", "zh_CN", "zh_TW"};
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getBondingStyle() {
        return 3;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public PasswordCapabilityImpl.Mode getPasswordCapability() {
        return PasswordCapabilityImpl.Mode.NUMBERS_6;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public List<HeartRateCapability.MeasurementInterval> getHeartRateMeasurementIntervals() {
        return Arrays.asList(HeartRateCapability.MeasurementInterval.OFF, HeartRateCapability.MeasurementInterval.MINUTES_1, HeartRateCapability.MeasurementInterval.MINUTES_5, HeartRateCapability.MeasurementInterval.MINUTES_10, HeartRateCapability.MeasurementInterval.MINUTES_30);
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public Class<? extends DeviceSupport> getDeviceSupportClass() {
        return MiBand6Support.class;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public int getDeviceNameResource() {
        return C1661R.string.devicetype_miband6;
    }

    @Override // id.icapps.savera.devices.huami.HuamiCoordinator, id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getDefaultIconResource() {
        return C1661R.drawable.ic_device_miband6;
    }

    @Override // id.icapps.savera.devices.huami.HuamiCoordinator, id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getDisabledIconResource() {
        return C1661R.drawable.ic_device_miband6_disabled;
    }
}
