package id.icapps.savera.devices.sony.headphones.prefs;

import android.content.SharedPreferences;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/* loaded from: classes11.dex */
public class ButtonModes {
    final Mode left;
    final Mode right;

    /* loaded from: classes11.dex */
    public enum Mode {
        OFF,
        AMBIENT_SOUND_CONTROL,
        PLAYBACK_CONTROL,
        VOLUME_CONTROL
    }

    public ButtonModes(Mode left, Mode right) {
        this.left = left;
        this.right = right;
    }

    public Mode getModeLeft() {
        return this.left;
    }

    public Mode getModeRight() {
        return this.right;
    }

    public Map<String, Object> toPreferences() {
        return new HashMap<String, Object>() { // from class: id.icapps.savera.devices.sony.headphones.prefs.ButtonModes.1
            {
                put(DeviceSettingsPreferenceConst.PREF_SONY_BUTTON_MODE_LEFT, ButtonModes.this.left.name().toLowerCase(Locale.getDefault()));
                put(DeviceSettingsPreferenceConst.PREF_SONY_BUTTON_MODE_RIGHT, ButtonModes.this.right.name().toLowerCase(Locale.getDefault()));
            }
        };
    }

    public static ButtonModes fromPreferences(SharedPreferences prefs) {
        return new ButtonModes(Mode.valueOf(prefs.getString(DeviceSettingsPreferenceConst.PREF_SONY_BUTTON_MODE_LEFT, "off").toUpperCase()), Mode.valueOf(prefs.getString(DeviceSettingsPreferenceConst.PREF_SONY_BUTTON_MODE_RIGHT, "off").toUpperCase()));
    }
}
