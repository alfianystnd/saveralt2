package id.icapps.savera.util;

import android.media.AudioManager;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes3.dex */
public class SilentMode {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) SilentMode.class);

    /* loaded from: classes3.dex */
    public enum RingerMode {
        NORMAL(2),
        VIBRATE(1),
        SILENT(0),
        UNKNOWN(-1);

        private final int code;

        RingerMode(int code) {
            this.code = code;
        }

        public int getCode() {
            return this.code;
        }

        public static RingerMode fromCode(int code) {
            for (RingerMode ringerMode : values()) {
                if (ringerMode.code == code) {
                    return ringerMode;
                }
            }
            return UNKNOWN;
        }
    }

    public static void setPhoneSilentMode(String str, boolean z) {
        RingerMode ringerMode = getPhoneSilentMode(str)[z ? 1 : 0];
        LOG.debug("Set phone silent mode = {} ({})", Boolean.valueOf(z), ringerMode);
        setRingerMode(ringerMode);
    }

    public static boolean isPhoneInSilenceMode(String deviceAddress) {
        AudioManager audioManager = (AudioManager) GBApplication.getContext().getSystemService("audio");
        RingerMode currentRingerMode = RingerMode.fromCode(audioManager.getRingerMode());
        RingerMode[] phoneSilentMode = getPhoneSilentMode(deviceAddress);
        return currentRingerMode.getCode() < phoneSilentMode[0].getCode();
    }

    public static RingerMode[] getPhoneSilentMode(String deviceAddress) {
        Prefs prefs = new Prefs(GBApplication.getDeviceSpecificSharedPrefs(deviceAddress));
        String phoneSilentModePref = prefs.getString(DeviceSettingsPreferenceConst.PREF_PHONE_SILENT_MODE, "normal_silent").toUpperCase(Locale.ROOT);
        String[] prefSplit = phoneSilentModePref.split("_");
        return new RingerMode[]{RingerMode.valueOf(prefSplit[0]), RingerMode.valueOf(prefSplit[1])};
    }

    public static void setRingerMode(RingerMode mode) {
        if (mode == RingerMode.UNKNOWN) {
            LOG.warn("Unable to set unknown ringer mode");
        } else {
            AudioManager audioManager = (AudioManager) GBApplication.getContext().getSystemService("audio");
            audioManager.setRingerMode(mode.getCode());
        }
    }
}
