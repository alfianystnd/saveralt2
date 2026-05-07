package id.icapps.savera.devices.nothing;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.preference.ListPreference;
import androidx.preference.Preference;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsCustomizer;
import id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsHandler;
import id.icapps.savera.util.Prefs;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

/* loaded from: classes3.dex */
public class EarSettingsCustomizer implements DeviceSpecificSettingsCustomizer {
    public static final Parcelable.Creator<EarSettingsCustomizer> CREATOR = new Parcelable.Creator<EarSettingsCustomizer>() { // from class: id.icapps.savera.devices.nothing.EarSettingsCustomizer.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public EarSettingsCustomizer createFromParcel(Parcel in) {
            return new EarSettingsCustomizer();
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public EarSettingsCustomizer[] newArray(int size) {
            return new EarSettingsCustomizer[size];
        }
    };

    @Override // id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsCustomizer
    public void onPreferenceChange(Preference preference, DeviceSpecificSettingsHandler handler) {
    }

    @Override // id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsCustomizer
    public void customizeSettings(DeviceSpecificSettingsHandler handler, Prefs prefs, String rootKey) {
        Preference audioModePref;
        AbstractEarCoordinator earCoordinator = (AbstractEarCoordinator) handler.getDevice().getDeviceCoordinator();
        if (!earCoordinator.supportsLightAncAndTransparency() && (audioModePref = handler.findPreference(DeviceSettingsPreferenceConst.PREF_NOTHING_EAR1_AUDIOMODE)) != null) {
            CharSequence[] originalEntries = ((ListPreference) audioModePref).getEntries();
            CharSequence[] originalEntryValues = ((ListPreference) audioModePref).getEntryValues();
            List<CharSequence> entries = new ArrayList<>();
            List<CharSequence> entryValues = new ArrayList<>();
            for (int i = 0; i < originalEntries.length; i++) {
                if ("anc".equals(originalEntryValues[i].toString()) || "off".equals(originalEntryValues[i].toString())) {
                    entries.add(originalEntries[i]);
                    entryValues.add(originalEntryValues[i]);
                }
            }
            ((ListPreference) audioModePref).setEntries((CharSequence[]) entries.toArray(new CharSequence[0]));
            ((ListPreference) audioModePref).setEntryValues((CharSequence[]) entryValues.toArray(new CharSequence[0]));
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
