package id.icapps.savera.devices.sony.headphones.prefs;

import android.content.SharedPreferences;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/* loaded from: classes11.dex */
public class AmbientSoundControl {
    private final int ambientSound;
    private final boolean focusOnVoice;
    private final Mode mode;

    /* loaded from: classes11.dex */
    public enum Mode {
        OFF,
        NOISE_CANCELLING,
        WIND_NOISE_REDUCTION,
        AMBIENT_SOUND
    }

    public AmbientSoundControl(Mode mode, boolean focusOnVoice, int ambientSound) {
        if (ambientSound < 0 || ambientSound > 20) {
            throw new IllegalArgumentException(String.format("Level must be between 0 and 20 (was %d)", Integer.valueOf(ambientSound)));
        }
        this.mode = mode;
        this.focusOnVoice = focusOnVoice;
        this.ambientSound = ambientSound;
    }

    public String toString() {
        return String.format(Locale.getDefault(), "AmbientSoundControl{mode=%s, focusOnVoice=%s, ambientSound=%d}", this.mode, Boolean.valueOf(this.focusOnVoice), Integer.valueOf(this.ambientSound));
    }

    public Mode getMode() {
        return this.mode;
    }

    public boolean isFocusOnVoice() {
        return this.focusOnVoice;
    }

    public int getAmbientSound() {
        return this.ambientSound;
    }

    public Map<String, Object> toPreferences() {
        return new HashMap<String, Object>() { // from class: id.icapps.savera.devices.sony.headphones.prefs.AmbientSoundControl.1
            {
                put(DeviceSettingsPreferenceConst.PREF_SONY_AMBIENT_SOUND_CONTROL, AmbientSoundControl.this.mode.name().toLowerCase(Locale.getDefault()));
                if (Mode.AMBIENT_SOUND.equals(AmbientSoundControl.this.mode)) {
                    put(DeviceSettingsPreferenceConst.PREF_SONY_FOCUS_VOICE, Boolean.valueOf(AmbientSoundControl.this.focusOnVoice));
                    put(DeviceSettingsPreferenceConst.PREF_SONY_AMBIENT_SOUND_LEVEL, Integer.valueOf(AmbientSoundControl.this.ambientSound - 1));
                }
            }
        };
    }

    public static AmbientSoundControl fromPreferences(SharedPreferences prefs) {
        String soundControl = prefs.getString(DeviceSettingsPreferenceConst.PREF_SONY_AMBIENT_SOUND_CONTROL, "noise_cancelling");
        boolean focusVoice = prefs.getBoolean(DeviceSettingsPreferenceConst.PREF_SONY_FOCUS_VOICE, false);
        int ambientSound = prefs.getInt(DeviceSettingsPreferenceConst.PREF_SONY_AMBIENT_SOUND_LEVEL, 0) + 1;
        return new AmbientSoundControl(Mode.valueOf(soundControl.toUpperCase()), focusVoice, ambientSound);
    }
}
