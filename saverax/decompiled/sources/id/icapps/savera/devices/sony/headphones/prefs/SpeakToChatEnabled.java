package id.icapps.savera.devices.sony.headphones.prefs;

import android.content.SharedPreferences;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/* loaded from: classes11.dex */
public class SpeakToChatEnabled {
    private final boolean enabled;

    public SpeakToChatEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String toString() {
        return String.format(Locale.getDefault(), "SpeakToChatEnabled{enabled=%s}", Boolean.valueOf(this.enabled));
    }

    public boolean isEnabled() {
        return this.enabled;
    }

    public Map<String, Object> toPreferences() {
        return new HashMap<String, Object>() { // from class: id.icapps.savera.devices.sony.headphones.prefs.SpeakToChatEnabled.1
            {
                put(DeviceSettingsPreferenceConst.PREF_SONY_SPEAK_TO_CHAT, Boolean.valueOf(SpeakToChatEnabled.this.enabled));
            }
        };
    }

    public static SpeakToChatEnabled fromPreferences(SharedPreferences prefs) {
        boolean enabled = prefs.getBoolean(DeviceSettingsPreferenceConst.PREF_SONY_SPEAK_TO_CHAT, false);
        return new SpeakToChatEnabled(enabled);
    }
}
