package id.icapps.savera.devices.cmfwatchpro;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.preference.Preference;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsCustomizer;
import id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsHandler;
import id.icapps.savera.util.Prefs;
import java.util.Collections;
import java.util.Set;

/* loaded from: classes15.dex */
public class CmfWatchProSettingsCustomizer implements DeviceSpecificSettingsCustomizer {
    public static final Parcelable.Creator<CmfWatchProSettingsCustomizer> CREATOR = new Parcelable.Creator<CmfWatchProSettingsCustomizer>() { // from class: id.icapps.savera.devices.cmfwatchpro.CmfWatchProSettingsCustomizer.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public CmfWatchProSettingsCustomizer createFromParcel(Parcel in) {
            return new CmfWatchProSettingsCustomizer();
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public CmfWatchProSettingsCustomizer[] newArray(int size) {
            return new CmfWatchProSettingsCustomizer[size];
        }
    };

    @Override // id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsCustomizer
    public void onPreferenceChange(Preference preference, DeviceSpecificSettingsHandler handler) {
    }

    @Override // id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsCustomizer
    public void customizeSettings(DeviceSpecificSettingsHandler handler, Prefs prefs, String rootKey) {
        String[] prefsToHide = {"pref_key_header_heartrate_sleep", DeviceSettingsPreferenceConst.PREF_HEARTRATE_USE_FOR_SLEEP_DETECTION, DeviceSettingsPreferenceConst.PREF_HEARTRATE_SLEEP_BREATHING_QUALITY_MONITORING, DeviceSettingsPreferenceConst.PREF_HEARTRATE_ACTIVITY_MONITORING, DeviceSettingsPreferenceConst.PREF_HEARTRATE_STRESS_RELAXATION_REMINDER, DeviceSettingsPreferenceConst.PREF_INACTIVITY_START, DeviceSettingsPreferenceConst.PREF_INACTIVITY_END};
        for (String prefKey : prefsToHide) {
            Preference pref = handler.findPreference(prefKey);
            if (pref != null) {
                pref.setVisible(false);
            }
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
