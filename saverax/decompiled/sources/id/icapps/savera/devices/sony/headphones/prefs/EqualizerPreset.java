package id.icapps.savera.devices.sony.headphones.prefs;

import android.content.SharedPreferences;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/* loaded from: classes11.dex */
public enum EqualizerPreset {
    OFF((byte) 0),
    BRIGHT((byte) 16),
    EXCITED((byte) 17),
    MELLOW((byte) 18),
    RELAXED((byte) 19),
    VOCAL((byte) 20),
    TREBLE_BOOST((byte) 21),
    BASS_BOOST((byte) 22),
    SPEECH((byte) 23),
    MANUAL((byte) -96),
    CUSTOM_1((byte) -95),
    CUSTOM_2((byte) -94);

    private final byte code;

    EqualizerPreset(byte code) {
        this.code = code;
    }

    public byte getCode() {
        return this.code;
    }

    public Map<String, Object> toPreferences() {
        return new HashMap<String, Object>() { // from class: id.icapps.savera.devices.sony.headphones.prefs.EqualizerPreset.1
            {
                put(DeviceSettingsPreferenceConst.PREF_SONY_EQUALIZER_MODE, EqualizerPreset.this.name().toLowerCase(Locale.getDefault()));
            }
        };
    }

    public static EqualizerPreset fromCode(byte code) {
        for (EqualizerPreset value : values()) {
            if (value.getCode() == code) {
                return value;
            }
        }
        return null;
    }

    public static EqualizerPreset fromPreferences(SharedPreferences prefs) {
        return valueOf(prefs.getString(DeviceSettingsPreferenceConst.PREF_SONY_EQUALIZER_MODE, "off").toUpperCase());
    }
}
