package id.icapps.savera.devices.sony.headphones.prefs;

import android.content.SharedPreferences;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/* loaded from: classes11.dex */
public enum AutomaticPowerOff {
    OFF(new byte[]{17, 0}),
    AFTER_5_MIN(new byte[]{0, 0}),
    AFTER_30_MIN(new byte[]{1, 1}),
    AFTER_1_HOUR(new byte[]{2, 2}),
    AFTER_3_HOUR(new byte[]{3, 3}),
    WHEN_TAKEN_OFF(new byte[]{16, 0});

    private final byte[] code;

    AutomaticPowerOff(byte[] code) {
        this.code = code;
    }

    public byte[] getCode() {
        return this.code;
    }

    public Map<String, Object> toPreferences() {
        return new HashMap<String, Object>() { // from class: id.icapps.savera.devices.sony.headphones.prefs.AutomaticPowerOff.1
            {
                put(DeviceSettingsPreferenceConst.PREF_SONY_AUTOMATIC_POWER_OFF, AutomaticPowerOff.this.name().toLowerCase(Locale.getDefault()));
            }
        };
    }

    public static AutomaticPowerOff fromCode(byte b1, byte b2) {
        for (AutomaticPowerOff value : values()) {
            if (value.getCode()[0] == b1 && value.getCode()[1] == b2) {
                return value;
            }
        }
        return null;
    }

    public static AutomaticPowerOff fromPreferences(SharedPreferences prefs) {
        return valueOf(prefs.getString(DeviceSettingsPreferenceConst.PREF_SONY_AUTOMATIC_POWER_OFF, "off").toUpperCase());
    }
}
