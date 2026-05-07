package id.icapps.savera.devices.sony.headphones.prefs;

import android.content.SharedPreferences;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/* loaded from: classes11.dex */
public class SpeakToChatConfig {
    private final boolean focusOnVoice;
    private final Sensitivity sensitivity;
    private final Timeout timeout;

    /* loaded from: classes11.dex */
    public enum Sensitivity {
        AUTO(0),
        HIGH(1),
        LOW(2);

        private final byte code;

        Sensitivity(int code) {
            this.code = (byte) code;
        }

        public byte getCode() {
            return this.code;
        }

        public static Sensitivity fromCode(byte b) {
            for (Sensitivity value : values()) {
                if (value.getCode() == b) {
                    return value;
                }
            }
            return null;
        }
    }

    /* loaded from: classes11.dex */
    public enum Timeout {
        SHORT(0),
        STANDARD(1),
        LONG(2),
        OFF(3);

        private final byte code;

        Timeout(int code) {
            this.code = (byte) code;
        }

        public byte getCode() {
            return this.code;
        }

        public static Timeout fromCode(byte b) {
            for (Timeout value : values()) {
                if (value.getCode() == b) {
                    return value;
                }
            }
            return null;
        }
    }

    public SpeakToChatConfig(boolean focusOnVoice, Sensitivity sensitivity, Timeout timeout) {
        this.focusOnVoice = focusOnVoice;
        this.sensitivity = sensitivity;
        this.timeout = timeout;
    }

    public boolean isFocusOnVoice() {
        return this.focusOnVoice;
    }

    public Sensitivity getSensitivity() {
        return this.sensitivity;
    }

    public Timeout getTimeout() {
        return this.timeout;
    }

    public String toString() {
        return String.format(Locale.getDefault(), "SpeakToChatConfig{focusOnVoice=%s, sensitivity=%s, timeout=%s}", Boolean.valueOf(this.focusOnVoice), this.sensitivity, this.timeout);
    }

    public Map<String, Object> toPreferences() {
        return new HashMap<String, Object>() { // from class: id.icapps.savera.devices.sony.headphones.prefs.SpeakToChatConfig.1
            {
                put(DeviceSettingsPreferenceConst.PREF_SONY_SPEAK_TO_CHAT_FOCUS_ON_VOICE, Boolean.valueOf(SpeakToChatConfig.this.focusOnVoice));
                put(DeviceSettingsPreferenceConst.PREF_SONY_SPEAK_TO_CHAT_SENSITIVITY, SpeakToChatConfig.this.sensitivity.name().toLowerCase(Locale.getDefault()));
                put(DeviceSettingsPreferenceConst.PREF_SONY_SPEAK_TO_CHAT_TIMEOUT, SpeakToChatConfig.this.timeout.name().toLowerCase(Locale.getDefault()));
            }
        };
    }

    public static SpeakToChatConfig fromPreferences(SharedPreferences prefs) {
        boolean focusOnVoice = prefs.getBoolean(DeviceSettingsPreferenceConst.PREF_SONY_SPEAK_TO_CHAT_FOCUS_ON_VOICE, false);
        Sensitivity sensitivity = Sensitivity.valueOf(prefs.getString(DeviceSettingsPreferenceConst.PREF_SONY_SPEAK_TO_CHAT_SENSITIVITY, "auto").toUpperCase());
        Timeout timeout = Timeout.valueOf(prefs.getString(DeviceSettingsPreferenceConst.PREF_SONY_SPEAK_TO_CHAT_TIMEOUT, "standard").toUpperCase());
        return new SpeakToChatConfig(focusOnVoice, sensitivity, timeout);
    }
}
