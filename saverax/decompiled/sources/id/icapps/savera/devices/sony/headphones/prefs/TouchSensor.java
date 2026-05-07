package id.icapps.savera.devices.sony.headphones.prefs;

import android.content.SharedPreferences;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import java.util.HashMap;
import java.util.Map;

/* loaded from: classes11.dex */
public class TouchSensor {
    private final boolean enabled;

    public TouchSensor(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isEnabled() {
        return this.enabled;
    }

    public Map<String, Object> toPreferences() {
        return new HashMap<String, Object>() { // from class: id.icapps.savera.devices.sony.headphones.prefs.TouchSensor.1
            {
                put(DeviceSettingsPreferenceConst.PREF_SONY_TOUCH_SENSOR, Boolean.valueOf(TouchSensor.this.enabled));
            }
        };
    }

    public static TouchSensor fromPreferences(SharedPreferences prefs) {
        return new TouchSensor(prefs.getBoolean(DeviceSettingsPreferenceConst.PREF_SONY_TOUCH_SENSOR, true));
    }
}
