package id.icapps.savera.activities.devicesettings;

import id.icapps.savera.C1661R;

/* loaded from: classes7.dex */
public enum DeviceSpecificSettingsScreen {
    ACTIVITY_INFO("pref_screen_activity_info", C1661R.xml.devicesettings_root_activity_info),
    AUDIO("pref_screen_audio", C1661R.xml.devicesettings_root_audio),
    AUTHENTICATION("pref_screen_authentication", C1661R.xml.devicesettings_root_authentication),
    BATTERY("pref_screen_battery", C1661R.xml.devicesettings_root_battery),
    CALENDAR("pref_screen_calendar", C1661R.xml.devicesettings_root_calendar),
    CALLS_AND_NOTIFICATIONS("pref_screen_calls_and_notifications", C1661R.xml.devicesettings_root_calls_and_notifications),
    CONNECTION("pref_screen_connection", C1661R.xml.devicesettings_root_connection),
    DEVELOPER("pref_screen_developer", C1661R.xml.devicesettings_root_developer),
    DISPLAY("pref_screen_display", C1661R.xml.devicesettings_root_display),
    GENERIC("pref_screen_generic", C1661R.xml.devicesettings_root_generic),
    LOCATION("pref_screen_location", C1661R.xml.devicesettings_root_location),
    NOTIFICATIONS("pref_screen_notifications", C1661R.xml.devicesettings_root_notifications),
    DATE_TIME("pref_screen_date_time", C1661R.xml.devicesettings_root_date_time),
    WORKOUT("pref_screen_workout", C1661R.xml.devicesettings_root_workout),
    HEALTH("pref_screen_health", C1661R.xml.devicesettings_root_health),
    TOUCH_OPTIONS("pref_screen_touch_options", C1661R.xml.devicesettings_root_touch_options),
    SOUND("pref_screen_sound", C1661R.xml.devicesettings_root_touch_options);

    private final String key;
    private final int xml;

    DeviceSpecificSettingsScreen(String key, int xml) {
        this.key = key;
        this.xml = xml;
    }

    public String getKey() {
        return this.key;
    }

    public int getXml() {
        return this.xml;
    }
}
