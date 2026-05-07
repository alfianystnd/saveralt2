package id.icapps.savera.service.devices.xiaomi;

import id.icapps.savera.GBApplication;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.proto.xiaomi.XiaomiProto;
import id.icapps.savera.util.Prefs;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Locale;
import p010j$.util.DesugarTimeZone;

/* loaded from: classes12.dex */
public final class XiaomiPreferences {
    public static final String FEAT_CAMERA_REMOTE = "feat_camera_remote";
    public static final String FEAT_DEVICE_ACTIONS = "feat_device_actions";
    public static final String FEAT_DISPLAY_ITEMS = "feat_display_items";
    public static final String FEAT_GOAL_NOTIFICATION = "feat_goal_notification";
    public static final String FEAT_GOAL_SECONDARY = "feat_goal_secondary";
    public static final String FEAT_INACTIVITY = "feat_inactivity";
    public static final String FEAT_MULTIPLE_WEATHER_LOCATIONS = "feat_multiple_weather_locations";
    public static final String FEAT_PASSWORD = "feat_password";
    public static final String FEAT_SCREEN_ON_ON_NOTIFICATIONS = "feat_screen_on_on_notifications";
    public static final String FEAT_SLEEP_MODE_SCHEDULE = "feat_sleep_mode_schedule";
    public static final String FEAT_SPO2 = "feat_spo2";
    public static final String FEAT_STRESS = "feat_stress";
    public static final String FEAT_VITALITY_SCORE = "feat_vitality_score";
    public static final String FEAT_WEAR_MODE = "feat_wear_mode";
    public static final String FEAT_WIDGETS = "feat_widgets";
    public static final String PREF_ALARM_SLOTS = "alarm_slots";
    public static final String PREF_CANNED_MESSAGES_MAX = "canned_messages_max";
    public static final String PREF_CANNED_MESSAGES_MIN = "canned_messages_min";
    public static final String PREF_REMINDER_SLOTS = "reminder_slots";
    public static final String PREF_WIDGET_PARTS = "widget_parts";
    public static final String PREF_WIDGET_SCREENS = "widget_screens";
    public static final String PREF_WORKOUT_TYPES = "workout_types";

    private XiaomiPreferences() {
    }

    public static String prefFromHourMin(XiaomiProto.HourMinute hourMinute) {
        return String.format(Locale.ROOT, "%02d:%02d", Integer.valueOf(hourMinute.getHour()), Integer.valueOf(hourMinute.getMinute()));
    }

    public static XiaomiProto.HourMinute prefToHourMin(Date date) {
        Calendar calendar = GregorianCalendar.getInstance();
        calendar.setTime(date);
        return XiaomiProto.HourMinute.newBuilder().setHour(calendar.get(11)).setMinute(calendar.get(12)).build();
    }

    public static Date toDate(XiaomiProto.Date date, XiaomiProto.Time time) {
        Calendar calendar = GregorianCalendar.getInstance(DesugarTimeZone.getTimeZone("UTC"));
        calendar.set(date.getYear(), date.getMonth() - 1, date.getDay(), time.getHour(), time.getMinute(), time.getSecond());
        return calendar.getTime();
    }

    public static boolean keepActivityDataOnDevice(GBDevice gbDevice) {
        Prefs prefs = new Prefs(GBApplication.getDeviceSpecificSharedPrefs(gbDevice.getAddress()));
        return prefs.getBoolean("keep_activity_data_on_device", false);
    }
}
