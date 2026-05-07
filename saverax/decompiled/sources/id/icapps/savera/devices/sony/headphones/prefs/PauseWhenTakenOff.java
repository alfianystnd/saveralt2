package id.icapps.savera.devices.sony.headphones.prefs;

import android.content.SharedPreferences;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import java.util.HashMap;
import java.util.Map;

/* loaded from: classes11.dex */
public class PauseWhenTakenOff {
    private final boolean enabled;

    public PauseWhenTakenOff(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isEnabled() {
        return this.enabled;
    }

    public Map<String, Object> toPreferences() {
        return new HashMap<String, Object>() { // from class: id.icapps.savera.devices.sony.headphones.prefs.PauseWhenTakenOff.1
            {
                put(DeviceSettingsPreferenceConst.PREF_SONY_PAUSE_WHEN_TAKEN_OFF, Boolean.valueOf(PauseWhenTakenOff.this.enabled));
            }
        };
    }

    public static PauseWhenTakenOff fromPreferences(SharedPreferences prefs) {
        return new PauseWhenTakenOff(prefs.getBoolean(DeviceSettingsPreferenceConst.PREF_SONY_PAUSE_WHEN_TAKEN_OFF, false));
    }
}
