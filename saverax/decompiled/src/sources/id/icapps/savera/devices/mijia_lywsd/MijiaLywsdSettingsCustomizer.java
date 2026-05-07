package id.icapps.savera.devices.mijia_lywsd;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.preference.Preference;
import androidx.preference.SeekBarPreference;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsCustomizer;
import id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsHandler;
import id.icapps.savera.util.Prefs;
import java.util.Collections;
import java.util.Set;

/* loaded from: classes10.dex */
public class MijiaLywsdSettingsCustomizer implements DeviceSpecificSettingsCustomizer {
    public static final Parcelable.Creator<MijiaLywsdSettingsCustomizer> CREATOR = new Parcelable.Creator<MijiaLywsdSettingsCustomizer>() { // from class: id.icapps.savera.devices.mijia_lywsd.MijiaLywsdSettingsCustomizer.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public MijiaLywsdSettingsCustomizer createFromParcel(Parcel in) {
            return new MijiaLywsdSettingsCustomizer();
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public MijiaLywsdSettingsCustomizer[] newArray(int size) {
            return new MijiaLywsdSettingsCustomizer[size];
        }
    };

    @Override // id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsCustomizer
    public void onPreferenceChange(Preference preference, DeviceSpecificSettingsHandler handler) {
        String key = preference.getKey();
        if (!key.equals(DeviceSettingsPreferenceConst.PREF_MIJIA_LYWSD_COMFORT_TEMPERATURE_LOWER) && !key.equals(DeviceSettingsPreferenceConst.PREF_MIJIA_LYWSD_COMFORT_TEMPERATURE_UPPER) && !key.equals(DeviceSettingsPreferenceConst.PREF_MIJIA_LYWSD_COMFORT_HUMIDITY_LOWER) && !key.equals(DeviceSettingsPreferenceConst.PREF_MIJIA_LYWSD_COMFORT_HUMIDITY_UPPER)) {
            return;
        }
        SeekBarPreference temperatureLower = (SeekBarPreference) handler.findPreference(DeviceSettingsPreferenceConst.PREF_MIJIA_LYWSD_COMFORT_TEMPERATURE_LOWER);
        SeekBarPreference temperatureUpper = (SeekBarPreference) handler.findPreference(DeviceSettingsPreferenceConst.PREF_MIJIA_LYWSD_COMFORT_TEMPERATURE_UPPER);
        SeekBarPreference humidityLower = (SeekBarPreference) handler.findPreference(DeviceSettingsPreferenceConst.PREF_MIJIA_LYWSD_COMFORT_HUMIDITY_LOWER);
        SeekBarPreference humidityUpper = (SeekBarPreference) handler.findPreference(DeviceSettingsPreferenceConst.PREF_MIJIA_LYWSD_COMFORT_HUMIDITY_UPPER);
        if (temperatureLower == null || temperatureUpper == null || humidityLower == null || humidityUpper == null) {
            return;
        }
        if (temperatureLower.getValue() > temperatureUpper.getValue()) {
            temperatureUpper.setValue(temperatureLower.getValue());
        }
        if (humidityLower.getValue() > humidityUpper.getValue()) {
            humidityUpper.setValue(humidityLower.getValue());
        }
    }

    @Override // id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsCustomizer
    public void customizeSettings(DeviceSpecificSettingsHandler handler, Prefs prefs, String rootKey) {
        Preference comfortLevel = handler.findPreference(DeviceSettingsPreferenceConst.PREF_MIJIA_LYWSD_COMFORT_LEVEL);
        if (comfortLevel != null) {
            int length = prefs.getInt(DeviceSettingsPreferenceConst.PREF_MIJIA_LYWSD_COMFORT_CHARACTERISTIC_LENGTH, 0);
            comfortLevel.setVisible(length == 6 || length == 8);
        }
    }

    @Override // id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsCustomizer
    public Set<String> getPreferenceKeysWithSummary() {
        return Collections.emptySet();
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel dest, int flags) {
    }
}
