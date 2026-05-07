package id.icapps.savera.devices.sony.headphones.prefs;

import android.content.SharedPreferences;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/* loaded from: classes11.dex */
public class QuickAccess {
    final Mode doubleTap;
    final Mode tripleTap;

    /* loaded from: classes11.dex */
    public enum Mode {
        OFF((byte) 0),
        SPOTIFY((byte) 1);

        private final byte code;

        Mode(byte code) {
            this.code = code;
        }

        public byte getCode() {
            return this.code;
        }

        public static Mode fromCode(byte code) {
            for (Mode value : values()) {
                if (value.getCode() == code) {
                    return value;
                }
            }
            return null;
        }
    }

    public QuickAccess(Mode doubleTap, Mode tripleTap) {
        this.doubleTap = doubleTap;
        this.tripleTap = tripleTap;
    }

    public Mode getModeDoubleTap() {
        return this.doubleTap;
    }

    public Mode getModeTripleTap() {
        return this.tripleTap;
    }

    public Map<String, Object> toPreferences() {
        return new HashMap<String, Object>() { // from class: id.icapps.savera.devices.sony.headphones.prefs.QuickAccess.1
            {
                put(DeviceSettingsPreferenceConst.PREF_SONY_QUICK_ACCESS_DOUBLE_TAP, QuickAccess.this.doubleTap.name().toLowerCase(Locale.getDefault()));
                put(DeviceSettingsPreferenceConst.PREF_SONY_QUICK_ACCESS_TRIPLE_TAP, QuickAccess.this.tripleTap.name().toLowerCase(Locale.getDefault()));
            }
        };
    }

    public static QuickAccess fromPreferences(SharedPreferences prefs) {
        return new QuickAccess(Mode.valueOf(prefs.getString(DeviceSettingsPreferenceConst.PREF_SONY_QUICK_ACCESS_DOUBLE_TAP, "off").toUpperCase()), Mode.valueOf(prefs.getString(DeviceSettingsPreferenceConst.PREF_SONY_QUICK_ACCESS_TRIPLE_TAP, "off").toUpperCase()));
    }
}
