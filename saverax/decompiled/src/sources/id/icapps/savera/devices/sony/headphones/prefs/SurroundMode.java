package id.icapps.savera.devices.sony.headphones.prefs;

import android.content.SharedPreferences;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/* loaded from: classes11.dex */
public enum SurroundMode {
    OFF((byte) 0),
    ARENA((byte) 2),
    CLUB((byte) 4),
    OUTDOOR_STAGE((byte) 1),
    CONCERT_HALL((byte) 3);

    private final byte code;

    SurroundMode(byte code) {
        this.code = code;
    }

    public byte getCode() {
        return this.code;
    }

    public Map<String, Object> toPreferences() {
        return new HashMap<String, Object>() { // from class: id.icapps.savera.devices.sony.headphones.prefs.SurroundMode.1
            {
                put(DeviceSettingsPreferenceConst.PREF_SONY_SURROUND_MODE, SurroundMode.this.name().toLowerCase(Locale.getDefault()));
            }
        };
    }

    public static SurroundMode fromPreferences(SharedPreferences prefs) {
        return valueOf(prefs.getString(DeviceSettingsPreferenceConst.PREF_SONY_SURROUND_MODE, "off").toUpperCase());
    }
}
