package id.icapps.savera.devices.sony.headphones.prefs;

import android.content.SharedPreferences;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/* loaded from: classes11.dex */
public enum SoundPosition {
    OFF((byte) 0),
    FRONT((byte) 3),
    FRONT_LEFT((byte) 1),
    FRONT_RIGHT((byte) 2),
    REAR_LEFT((byte) 17),
    REAR_RIGHT((byte) 18);

    private final byte code;

    SoundPosition(byte code) {
        this.code = code;
    }

    public byte getCode() {
        return this.code;
    }

    public Map<String, Object> toPreferences() {
        return new HashMap<String, Object>() { // from class: id.icapps.savera.devices.sony.headphones.prefs.SoundPosition.1
            {
                put(DeviceSettingsPreferenceConst.PREF_SONY_SOUND_POSITION, SoundPosition.this.name().toLowerCase(Locale.getDefault()));
            }
        };
    }

    public static SoundPosition fromPreferences(SharedPreferences prefs) {
        return valueOf(prefs.getString(DeviceSettingsPreferenceConst.PREF_SONY_SOUND_POSITION, "off").toUpperCase());
    }
}
