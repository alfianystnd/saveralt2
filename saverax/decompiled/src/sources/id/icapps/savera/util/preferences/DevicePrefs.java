package id.icapps.savera.util.preferences;

import android.content.SharedPreferences;
import android.text.format.DateFormat;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.BatteryConfig;
import id.icapps.savera.util.Prefs;
import java.util.Locale;

/* loaded from: classes11.dex */
public class DevicePrefs extends Prefs {
    private GBDevice gbDevice;

    public DevicePrefs(SharedPreferences preferences, GBDevice gbDevice) {
        super(preferences);
        this.gbDevice = gbDevice;
    }

    public boolean getBatteryShowInNotification(int batteryIndex) {
        return getBoolean(DeviceSettingsPreferenceConst.PREF_BATTERY_SHOW_IN_NOTIFICATION + batteryIndex, true);
    }

    public boolean getBatteryNotifyLowEnabled(BatteryConfig batteryConfig) {
        return getBoolean(DeviceSettingsPreferenceConst.PREF_BATTERY_NOTIFY_LOW_ENABLED + batteryConfig.getBatteryIndex(), true);
    }

    public int getBatteryNotifyLowThreshold(BatteryConfig batteryConfig) {
        return getInt(DeviceSettingsPreferenceConst.PREF_BATTERY_NOTIFY_LOW_THRESHOLD + batteryConfig.getBatteryIndex(), batteryConfig.getDefaultLowThreshold());
    }

    public boolean getBatteryNotifyFullEnabled(BatteryConfig batteryConfig) {
        return getBoolean(DeviceSettingsPreferenceConst.PREF_BATTERY_NOTIFY_FULL_ENABLED + batteryConfig.getBatteryIndex(), true);
    }

    public int getBatteryNotifyFullThreshold(BatteryConfig batteryConfig) {
        return getInt(DeviceSettingsPreferenceConst.PREF_BATTERY_NOTIFY_FULL_THRESHOLD + batteryConfig.getBatteryIndex(), batteryConfig.getDefaultFullThreshold());
    }

    public boolean getBatteryPollingEnabled() {
        return getBoolean(DeviceSettingsPreferenceConst.PREF_BATTERY_POLLING_ENABLE, true);
    }

    public int getBatteryPollingIntervalMinutes() {
        return getInt(DeviceSettingsPreferenceConst.PREF_BATTERY_POLLING_INTERVAL, 15);
    }

    public boolean getFetchUnknownFiles() {
        return getBoolean("fetch_unknown_files", false);
    }

    public String getTimeFormat() {
        String timeFormat = getString(DeviceSettingsPreferenceConst.PREF_TIMEFORMAT, "auto");
        if ("auto".equals(timeFormat)) {
            if (DateFormat.is24HourFormat(GBApplication.getContext())) {
                return DeviceSettingsPreferenceConst.PREF_TIMEFORMAT_24H;
            }
            return DeviceSettingsPreferenceConst.PREF_TIMEFORMAT_12H;
        }
        return timeFormat;
    }

    public String getDateFormatDayMonthOrder() {
        String dateFormat = getString(DeviceSettingsPreferenceConst.PREF_DATEFORMAT, "auto");
        if ("auto".equals(dateFormat)) {
            String pattern = DateFormat.getBestDateTimePattern(Locale.getDefault(), "dM");
            boolean quoted = false;
            for (char c : pattern.toCharArray()) {
                if (c == '\'') {
                    quoted = !quoted;
                } else if (quoted) {
                    continue;
                } else {
                    if (c == 'd') {
                        return DeviceSettingsPreferenceConst.PREF_DATEFORMAT_DAY_MONTH;
                    }
                    if (c == 'M' || c == 'L') {
                        return DeviceSettingsPreferenceConst.PREF_DATEFORMAT_MONTH_DAY;
                    }
                }
            }
            return DeviceSettingsPreferenceConst.PREF_DATEFORMAT_DAY_MONTH;
        }
        return dateFormat;
    }

    public int getReservedReminderCalendarSlots() {
        if (this.gbDevice.getDeviceCoordinator().getReserveReminderSlotsForCalendar() && getBoolean(DeviceSettingsPreferenceConst.PREF_SYNC_CALENDAR, false)) {
            return getInt(DeviceSettingsPreferenceConst.PREF_RESERVE_REMINDERS_CALENDAR, 9);
        }
        return 0;
    }
}
