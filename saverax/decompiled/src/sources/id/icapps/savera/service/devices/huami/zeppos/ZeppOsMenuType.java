package id.icapps.savera.service.devices.huami.zeppos;

import androidx.core.app.NotificationCompat;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.capabilities.loyaltycards.CatimaContentProvider;
import id.icapps.savera.devices.miband.MiBandConst;
import id.icapps.savera.devices.sony.wena3.SonyWena3Constants;
import id.icapps.savera.model.DeviceService;
import java.util.HashMap;
import java.util.Map;

/* loaded from: classes10.dex */
public class ZeppOsMenuType {
    public static final Map<String, String> displayItemNameLookup = new HashMap<String, String>() { // from class: id.icapps.savera.service.devices.huami.zeppos.ZeppOsMenuType.1
        {
            put("00000001", "personal_activity_intelligence");
            put("00000002", "hr");
            put("00000003", NotificationCompat.CATEGORY_WORKOUT);
            put("00000004", DeviceService.EXTRA_WEATHER);
            put("00000009", "alarm");
            put("0000000A", "takephoto");
            put("0000000B", "music");
            put("0000000C", NotificationCompat.CATEGORY_STOPWATCH);
            put("0000000D", "countdown");
            put("0000000E", "findphone");
            put("0000000F", "mutephone");
            put("00000010", CatimaContentProvider.LoyaltyCardDbIds.TABLE);
            put("00000011", "alipay");
            put("00000013", "settings");
            put("00000014", "workout_history");
            put("00000015", "eventreminder");
            put("00000016", "compass");
            put("00000019", "pai");
            put("0000001A", "worldclock");
            put("0000001C", SonyWena3Constants.DB_FIELD_STRESS);
            put("0000001D", "female_health");
            put("0000001E", "workout_status");
            put("00000020", "calendar");
            put("00000023", "sleep");
            put("00000024", "spo2");
            put("00000025", "phone");
            put("00000026", "events");
            put("00000031", "wechat_pay");
            put("00000033", "breathing");
            put("00000038", "pomodoro");
            put("00000039", "alexa2");
            put("0000003B", "thermometer");
            put("0000003E", "todo");
            put("0000003F", "mi_ai");
            put("00000041", "barometer");
            put("00000042", "voice_memos");
            put("00000044", "sun_moon");
            put("00000045", "one_tap_measuring");
            put("00000046", "zepp_coach");
            put("00000047", "membership_cards");
            put("00000049", "body_composition");
            put("0000004A", "readiness");
            put("0000004B", "map");
            put("0000004C", "zepp_pay");
            put("0000004D", "heart_rate_push");
            put("00000100", "alexa");
            put("00000101", "offline_voice");
            put("00000102", "flashlight");
        }
    };
    public static final Map<String, String> shortcutsNameLookup = new HashMap<String, String>() { // from class: id.icapps.savera.service.devices.huami.zeppos.ZeppOsMenuType.2
        {
            put("00000001", "hr");
            put("00000002", DeviceService.EXTRA_WEATHER);
            put("00000003", "pai");
            put("00000004", "music");
            put("00000005", "sleep");
            put("00000006", "alipay");
            put("00000008", "wechat_pay");
            put("00000009", CatimaContentProvider.LoyaltyCardDbIds.TABLE);
            put("0000000A", NotificationCompat.CATEGORY_WORKOUT);
            put("0000000B", "workout_history");
            put("0000000C", "workout_status");
            put("0000000E", "one_tap_measuring");
            put("0000000F", SonyWena3Constants.DB_FIELD_STRESS);
            put("00000011", "female_health");
            put("00000012", "breathing");
            put("00000013", "spo2");
            put("00000015", "thermometer");
            put("00000016", "alarm");
            put("00000017", "calendar");
            put("00000018", "events");
            put("00000019", "todo");
            put("0000001A", "worldclock");
            put("0000001B", "compass");
            put("0000001C", "barometer");
            put("0000001E", "voice_memos");
            put("00000020", "activity");
            put("00000021", "eventreminder");
            put("00000023", "mi_ai");
            put("00000025", "alexa");
            put("00000027", "workout_shortcuts");
            put("00000028", "apps_shortcuts");
            put("00000029", "body_composition");
            put("0000002A", "readiness");
            put("0000002B", "zepp_pay");
            put("000FFD39", "hrv");
        }
    };
    public static final Map<String, String> controlCenterNameLookup = new HashMap<String, String>() { // from class: id.icapps.savera.service.devices.huami.zeppos.ZeppOsMenuType.3
        {
            put("00000000", "flashlight");
            put("00000001", "brightness");
            put("00000002", "lockscreen");
            put("00000003", "dnd");
            put("00000004", "sleep");
            put("00000005", "findphone");
            put("00000006", DeviceSettingsPreferenceConst.PREF_VOLUME);
            put("00000007", MiBandConst.PREF_MI2_DISPLAY_ITEM_BATTERY);
            put("00000008", "theater_mode");
            put("00000009", "screen_always_lit");
            put("0000000A", "bluetooth");
            put("0000000B", "wifi");
            put("0000000D", "calendar");
            put("00000012", "alarm");
            put("00000013", "settings");
            put("00000014", "buzzer_intensity");
            put("00000015", "barometer");
            put("00000016", "compass");
            put("00000017", "countdown");
            put("00000018", NotificationCompat.CATEGORY_STOPWATCH);
            put("00000019", "eject_water");
            put("0000001A", "headphone");
            put("0000001B", "night_display");
        }
    };
}
