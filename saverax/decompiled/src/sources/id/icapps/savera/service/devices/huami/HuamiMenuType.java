package id.icapps.savera.service.devices.huami;

import androidx.constraintlayout.core.motion.utils.TypedValues;
import androidx.core.app.NotificationCompat;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.devices.miband.MiBandConst;
import id.icapps.savera.devices.qhybrid.PackageConfigHelper;
import id.icapps.savera.devices.sony.wena3.SonyWena3Constants;
import id.icapps.savera.model.DeviceService;
import java.util.HashMap;
import java.util.Map;

/* loaded from: classes9.dex */
class HuamiMenuType {
    public static final Map<String, Integer> idLookup = new HashMap<String, Integer>() { // from class: id.icapps.savera.service.devices.huami.HuamiMenuType.1
        {
            put("status", 1);
            put("hr", 2);
            put(NotificationCompat.CATEGORY_WORKOUT, 3);
            put(DeviceService.EXTRA_WEATHER, 4);
            put(PackageConfigHelper.DB_TABLE, 6);
            put("more", 7);
            put("dnd", 8);
            put("alarm", 9);
            put("takephoto", 10);
            put("music", 11);
            put(NotificationCompat.CATEGORY_STOPWATCH, 12);
            put("timer", 13);
            put("findphone", 14);
            put("mutephone", 15);
            put("nfc", 16);
            put("alipay", 17);
            put(DeviceSettingsPreferenceConst.PREF_WATCHFACE, 18);
            put("settings", 19);
            put("activity", 20);
            put("eventreminder", 21);
            put("compass", 22);
            put("pai", 25);
            put("worldclock", 26);
            put("timer_stopwatch", 27);
            put(SonyWena3Constants.DB_FIELD_STRESS, 28);
            put(TypedValues.CycleType.S_WAVE_PERIOD, 29);
            put("goal", 33);
            put("sleep", 35);
            put("spo2", 36);
            put("events", 38);
            put("widgets", 40);
            put("breathing", 51);
            put("steps", 52);
            put(MiBandConst.PREF_MI2_DISPLAY_ITEM_DISTANCE, 53);
            put("calories", 54);
            put("pomodoro", 56);
            put("alexa", 57);
            put(MiBandConst.PREF_MI2_DISPLAY_ITEM_BATTERY, 58);
            put("temperature", 64);
            put("barometer", 65);
            put("flashlight", 67);
        }
    };

    HuamiMenuType() {
    }
}
