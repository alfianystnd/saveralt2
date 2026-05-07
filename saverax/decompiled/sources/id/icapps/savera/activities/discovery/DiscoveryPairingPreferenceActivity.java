package id.icapps.savera.activities.discovery;

import android.os.Bundle;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.AbstractPreferenceFragment;
import id.icapps.savera.activities.AbstractSettingsActivityV2;
import id.icapps.savera.activities.discovery.DiscoveryPairingPreferenceActivity;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.GBPrefs;

/* loaded from: classes9.dex */
public class DiscoveryPairingPreferenceActivity extends AbstractSettingsActivityV2 {
    @Override // id.icapps.savera.activities.AbstractSettingsActivityV2
    protected String fragmentTag() {
        return "DISCOVERY_PAIRING_PREFERENCES_FRAGMENT";
    }

    @Override // id.icapps.savera.activities.AbstractSettingsActivityV2
    protected PreferenceFragmentCompat newFragment() {
        return new DiscoveryPairingPreferenceFragment();
    }

    /* loaded from: classes9.dex */
    public static class DiscoveryPairingPreferenceFragment extends AbstractPreferenceFragment {
        static final String FRAGMENT_TAG = "DISCOVERY_PAIRING_PREFERENCES_FRAGMENT";

        @Override // androidx.preference.PreferenceFragmentCompat
        public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
            setPreferencesFromResource(C1661R.xml.discovery_pairing_preferences, rootKey);
            findPreference(GBPrefs.RECONNECT_SCAN_KEY).setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: id.icapps.savera.activities.discovery.DiscoveryPairingPreferenceActivity$DiscoveryPairingPreferenceFragment$$ExternalSyntheticLambda0
                @Override // androidx.preference.Preference.OnPreferenceChangeListener
                public final boolean onPreferenceChange(Preference preference, Object obj) {
                    return DiscoveryPairingPreferenceActivity.DiscoveryPairingPreferenceFragment.lambda$onCreatePreferences$0(preference, obj);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        public static /* synthetic */ boolean lambda$onCreatePreferences$0(Preference preference, Object newValue) {
            C2505GB.toast(GBApplication.getContext().getString(C1661R.string.prompt_restart_gadgetbridge), 1, 1);
            return true;
        }
    }
}
