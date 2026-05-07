package id.icapps.savera.devices.sony.headphones.prefs;

import android.content.SharedPreferences;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import java.util.HashMap;
import java.util.Map;

/* loaded from: classes11.dex */
public class AdaptiveVolumeControl {
    private final boolean enabled;

    public AdaptiveVolumeControl(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isEnabled() {
        return this.enabled;
    }

    public Map<String, Object> toPreferences() {
        return new HashMap<String, Object>() { // from class: id.icapps.savera.devices.sony.headphones.prefs.AdaptiveVolumeControl.1
            {
                put(DeviceSettingsPreferenceConst.PREF_SONY_ADAPTIVE_VOLUME_CONTROL, Boolean.valueOf(AdaptiveVolumeControl.this.enabled));
            }
        };
    }

    public static AdaptiveVolumeControl fromPreferences(SharedPreferences prefs) {
        return new AdaptiveVolumeControl(prefs.getBoolean(DeviceSettingsPreferenceConst.PREF_SONY_ADAPTIVE_VOLUME_CONTROL, true));
    }
}
