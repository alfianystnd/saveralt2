package id.icapps.savera.devices.test;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.preference.MultiSelectListPreference;
import androidx.preference.Preference;
import id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsCustomizer;
import id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsHandler;
import id.icapps.savera.util.Prefs;
import java.util.Collections;
import java.util.Set;

/* loaded from: classes14.dex */
public class TestDeviceSpecificSettingsCustomizer implements DeviceSpecificSettingsCustomizer {
    public static final Parcelable.Creator<TestDeviceSpecificSettingsCustomizer> CREATOR = new Parcelable.Creator<TestDeviceSpecificSettingsCustomizer>() { // from class: id.icapps.savera.devices.test.TestDeviceSpecificSettingsCustomizer.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public TestDeviceSpecificSettingsCustomizer createFromParcel(Parcel in) {
            return new TestDeviceSpecificSettingsCustomizer();
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public TestDeviceSpecificSettingsCustomizer[] newArray(int size) {
            return new TestDeviceSpecificSettingsCustomizer[size];
        }
    };

    @Override // id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsCustomizer
    public void onPreferenceChange(Preference preference, DeviceSpecificSettingsHandler handler) {
        if (TestDeviceConst.PREF_TEST_FEATURES.equals(preference.getKey())) {
            handler.getDevice().sendDeviceUpdateIntent(handler.getContext());
        }
    }

    @Override // id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsCustomizer
    public void customizeSettings(DeviceSpecificSettingsHandler handler, Prefs prefs, String rootKey) {
        Preference pref = handler.findPreference(TestDeviceConst.PREF_TEST_FEATURES);
        if (pref == null) {
            return;
        }
        CharSequence[] entries = new CharSequence[TestFeature.values().length];
        CharSequence[] values = new CharSequence[TestFeature.values().length];
        for (int i = 0; i < TestFeature.values().length; i++) {
            entries[i] = TestFeature.values()[i].name();
            values[i] = TestFeature.values()[i].name();
        }
        if (pref instanceof MultiSelectListPreference) {
            ((MultiSelectListPreference) pref).setEntries(entries);
            ((MultiSelectListPreference) pref).setEntryValues(values);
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
