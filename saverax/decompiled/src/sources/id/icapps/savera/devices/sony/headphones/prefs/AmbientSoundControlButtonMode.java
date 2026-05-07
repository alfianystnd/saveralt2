package id.icapps.savera.devices.sony.headphones.prefs;

import android.content.SharedPreferences;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/* loaded from: classes11.dex */
public enum AmbientSoundControlButtonMode {
    NC_AS_OFF((byte) 1),
    NC_AS((byte) 2),
    NC_OFF((byte) 3),
    AS_OFF((byte) 4);

    private final byte code;

    AmbientSoundControlButtonMode(byte code) {
        this.code = code;
    }

    public byte getCode() {
        return this.code;
    }

    public Map<String, Object> toPreferences() {
        return new HashMap<String, Object>() { // from class: id.icapps.savera.devices.sony.headphones.prefs.AmbientSoundControlButtonMode.1
            {
                put(DeviceSettingsPreferenceConst.PREF_SONY_AMBIENT_SOUND_CONTROL_BUTTON_MODE, AmbientSoundControlButtonMode.this.name().toLowerCase(Locale.getDefault()));
            }
        };
    }

    public static AmbientSoundControlButtonMode fromCode(byte code) {
        for (AmbientSoundControlButtonMode value : values()) {
            if (value.getCode() == code) {
                return value;
            }
        }
        return null;
    }

    public static AmbientSoundControlButtonMode fromPreferences(SharedPreferences prefs) {
        return valueOf(prefs.getString(DeviceSettingsPreferenceConst.PREF_SONY_AMBIENT_SOUND_CONTROL_BUTTON_MODE, "nc_as_off").toUpperCase());
    }
}
