package id.icapps.savera.devices.sony.headphones.prefs;

import android.content.SharedPreferences;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/* loaded from: classes11.dex */
public class EqualizerCustomBands {
    private final List<Integer> bands;
    private final int bass;

    public EqualizerCustomBands(List<Integer> bands, int bass) {
        if (bands.size() != 5) {
            throw new IllegalArgumentException("Equalizer needs exactly 5 bands");
        }
        for (Integer band : bands) {
            if (band.intValue() < -10 || band.intValue() > 10) {
                throw new IllegalArgumentException(String.format("Bands should be between -10 and 10, got %d", band));
            }
        }
        if (bass < -10 || bass > 10) {
            throw new IllegalArgumentException(String.format("Clear Bass value shoulud be between -10 and 10, got %d", Integer.valueOf(bass)));
        }
        this.bands = bands;
        this.bass = bass;
    }

    public List<Integer> getBands() {
        return this.bands;
    }

    public int getBass() {
        return this.bass;
    }

    public String toString() {
        return String.format(Locale.ROOT, "EqualizerCustomBands{clearBass=%d, bands=%s}", Integer.valueOf(this.bass), this.bands);
    }

    public Map<String, Object> toPreferences() {
        return new HashMap<String, Object>() { // from class: id.icapps.savera.devices.sony.headphones.prefs.EqualizerCustomBands.1
            {
                put(DeviceSettingsPreferenceConst.PREF_SONY_EQUALIZER_BAND_400, Integer.valueOf(((Integer) EqualizerCustomBands.this.bands.get(0)).intValue() + 10));
                put(DeviceSettingsPreferenceConst.PREF_SONY_EQUALIZER_BAND_1000, Integer.valueOf(((Integer) EqualizerCustomBands.this.bands.get(1)).intValue() + 10));
                put(DeviceSettingsPreferenceConst.PREF_SONY_EQUALIZER_BAND_2500, Integer.valueOf(((Integer) EqualizerCustomBands.this.bands.get(2)).intValue() + 10));
                put(DeviceSettingsPreferenceConst.PREF_SONY_EQUALIZER_BAND_6300, Integer.valueOf(((Integer) EqualizerCustomBands.this.bands.get(3)).intValue() + 10));
                put(DeviceSettingsPreferenceConst.PREF_SONY_EQUALIZER_BAND_16000, Integer.valueOf(((Integer) EqualizerCustomBands.this.bands.get(4)).intValue() + 10));
                put(DeviceSettingsPreferenceConst.PREF_SONY_EQUALIZER_BASS, Integer.valueOf(EqualizerCustomBands.this.bass + 10));
            }
        };
    }

    public static EqualizerCustomBands fromPreferences(SharedPreferences prefs) {
        int band1 = prefs.getInt(DeviceSettingsPreferenceConst.PREF_SONY_EQUALIZER_BAND_400, 10) - 10;
        int band2 = prefs.getInt(DeviceSettingsPreferenceConst.PREF_SONY_EQUALIZER_BAND_1000, 10) - 10;
        int band3 = prefs.getInt(DeviceSettingsPreferenceConst.PREF_SONY_EQUALIZER_BAND_2500, 10) - 10;
        int band4 = prefs.getInt(DeviceSettingsPreferenceConst.PREF_SONY_EQUALIZER_BAND_6300, 10) - 10;
        int band5 = prefs.getInt(DeviceSettingsPreferenceConst.PREF_SONY_EQUALIZER_BAND_16000, 10) - 10;
        int bass = prefs.getInt(DeviceSettingsPreferenceConst.PREF_SONY_EQUALIZER_BASS, 10) - 10;
        return new EqualizerCustomBands(Arrays.asList(Integer.valueOf(band1), Integer.valueOf(band2), Integer.valueOf(band3), Integer.valueOf(band4), Integer.valueOf(band5)), bass);
    }
}
