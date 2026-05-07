package id.icapps.savera.activities;

import android.os.Bundle;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import id.icapps.savera.GBApplication;
import id.icapps.savera.R;
import id.icapps.savera.activities.GeneralSettings;

/* loaded from: classes5.dex */
public class GeneralSettings extends AbstractSettingsActivityV2 {
    @Override // id.icapps.savera.activities.AbstractSettingsActivityV2
    protected String fragmentTag() {
        return "SETTINGS_FRAGMENT";
    }

    @Override // id.icapps.savera.activities.AbstractSettingsActivityV2
    protected PreferenceFragmentCompat newFragment() {
        return new SettingsFragment();
    }

    /* loaded from: classes5.dex */
    public static class SettingsFragment extends AbstractPreferenceFragment {
        static final String FRAGMENT_TAG = "SETTINGS_FRAGMENT";

        @Override // androidx.preference.PreferenceFragmentCompat
        public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
            setPreferencesFromResource(R.xml.general_settings, rootKey);
            setInputTypeFor("location_latitude", 4098);
            setInputTypeFor("location_longitude", 4098);
            setInputTypeFor("auto_fetch_interval_limit", 2);
            Preference pref = findPreference("auto_fetch_interval_limit");
            if (pref != null) {
                pref.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: id.icapps.savera.activities.GeneralSettings$SettingsFragment$$ExternalSyntheticLambda0
                    @Override // androidx.preference.Preference.OnPreferenceChangeListener
                    public final boolean onPreferenceChange(Preference preference, Object obj) {
                        return GeneralSettings.SettingsFragment.this.m470x56cdb812(preference, obj);
                    }
                });
                int autoFetchInterval = GBApplication.getPrefs().getInt("auto_fetch_interval_limit", 0);
                String summary = String.format(requireContext().getApplicationContext().getString(R.string.pref_auto_fetch_limit_fetches_summary), Integer.valueOf(autoFetchInterval));
                pref.setSummary(summary);
            }
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* renamed from: lambda$onCreatePreferences$0$id-icapps-savera-activities-GeneralSettings$SettingsFragment, reason: not valid java name */
        public /* synthetic */ boolean m470x56cdb812(Preference preference, Object autoFetchInterval) {
            String summary = String.format(requireContext().getApplicationContext().getString(R.string.pref_auto_fetch_limit_fetches_summary), Integer.valueOf((String) autoFetchInterval));
            preference.setSummary(summary);
            return true;
        }
    }
}
