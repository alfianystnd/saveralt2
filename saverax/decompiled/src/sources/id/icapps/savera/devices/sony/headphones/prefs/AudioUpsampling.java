package id.icapps.savera.devices.sony.headphones.prefs;

import android.content.SharedPreferences;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import java.util.HashMap;
import java.util.Map;

/* loaded from: classes11.dex */
public class AudioUpsampling {
    private final boolean enabled;

    public AudioUpsampling(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isEnabled() {
        return this.enabled;
    }

    public Map<String, Object> toPreferences() {
        return new HashMap<String, Object>() { // from class: id.icapps.savera.devices.sony.headphones.prefs.AudioUpsampling.1
            {
                put(DeviceSettingsPreferenceConst.PREF_SONY_AUDIO_UPSAMPLING, Boolean.valueOf(AudioUpsampling.this.enabled));
            }
        };
    }

    public static AudioUpsampling fromPreferences(SharedPreferences prefs) {
        return new AudioUpsampling(prefs.getBoolean(DeviceSettingsPreferenceConst.PREF_SONY_AUDIO_UPSAMPLING, false));
    }
}
