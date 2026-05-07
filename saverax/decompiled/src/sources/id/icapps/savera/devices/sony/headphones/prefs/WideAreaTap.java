package id.icapps.savera.devices.sony.headphones.prefs;

import android.content.SharedPreferences;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import java.util.HashMap;
import java.util.Map;

/* loaded from: classes11.dex */
public class WideAreaTap {
    private final boolean enabled;

    public WideAreaTap(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isEnabled() {
        return this.enabled;
    }

    public Map<String, Object> toPreferences() {
        return new HashMap<String, Object>() { // from class: id.icapps.savera.devices.sony.headphones.prefs.WideAreaTap.1
            {
                put(DeviceSettingsPreferenceConst.PREF_SONY_WIDE_AREA_TAP, Boolean.valueOf(WideAreaTap.this.enabled));
            }
        };
    }

    public static WideAreaTap fromPreferences(SharedPreferences prefs) {
        return new WideAreaTap(prefs.getBoolean(DeviceSettingsPreferenceConst.PREF_SONY_WIDE_AREA_TAP, true));
    }
}
