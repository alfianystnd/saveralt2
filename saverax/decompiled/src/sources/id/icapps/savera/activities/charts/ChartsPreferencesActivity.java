package id.icapps.savera.activities.charts;

import android.content.Intent;
import android.os.Bundle;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import id.icapps.savera.R;
import id.icapps.savera.activities.AboutUserPreferencesActivity;
import id.icapps.savera.activities.AbstractPreferenceFragment;
import id.icapps.savera.activities.AbstractSettingsActivityV2;
import id.icapps.savera.activities.charts.ChartsPreferencesActivity;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.util.GBPrefs;

/* loaded from: classes15.dex */
public class ChartsPreferencesActivity extends AbstractSettingsActivityV2 {
    private GBDevice device;

    @Override // id.icapps.savera.activities.AbstractSettingsActivityV2
    protected String fragmentTag() {
        return "CHARTS_PREFERENCES_FRAGMENT";
    }

    @Override // id.icapps.savera.activities.AbstractSettingsActivityV2
    protected PreferenceFragmentCompat newFragment() {
        return ChartsPreferencesFragment.newInstance(this.device);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractSettingsActivityV2, id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        this.device = (GBDevice) getIntent().getParcelableExtra(GBDevice.EXTRA_DEVICE);
        super.onCreate(savedInstanceState);
    }

    /* loaded from: classes15.dex */
    public static class ChartsPreferencesFragment extends AbstractPreferenceFragment {
        static final String FRAGMENT_TAG = "CHARTS_PREFERENCES_FRAGMENT";
        private GBDevice device;

        static ChartsPreferencesFragment newInstance(GBDevice device) {
            ChartsPreferencesFragment fragment = new ChartsPreferencesFragment();
            fragment.setDevice(device);
            return fragment;
        }

        private void setDevice(GBDevice device) {
            Bundle args = getArguments() != null ? getArguments() : new Bundle();
            args.putParcelable(GBDevice.EXTRA_DEVICE, device);
            setArguments(args);
        }

        @Override // androidx.preference.PreferenceFragmentCompat
        public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
            Bundle arguments = getArguments();
            if (arguments != null) {
                this.device = (GBDevice) arguments.getParcelable(GBDevice.EXTRA_DEVICE);
            }
            setPreferencesFromResource(R.xml.charts_preferences, rootKey);
            setInputTypeFor(GBPrefs.CHART_MAX_HEART_RATE, 2);
            setInputTypeFor(GBPrefs.CHART_MIN_HEART_RATE, 2);
            setInputTypeFor("chart_sleep_lines_limit", 2);
            setInputTypeFor("chart_list_min_session_length", 2);
            setInputTypeFor("chart_list_max_idle_phase_length", 2);
            setInputTypeFor("chart_list_min_steps_per_minute", 2);
            setInputTypeFor("chart_list_min_steps_per_minute_for_run", 2);
            Preference aboutUserPref = findPreference("pref_category_activity_personal");
            if (aboutUserPref != null) {
                if (this.device != null) {
                    aboutUserPref.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: id.icapps.savera.activities.charts.ChartsPreferencesActivity$ChartsPreferencesFragment$$ExternalSyntheticLambda0
                        @Override // androidx.preference.Preference.OnPreferenceClickListener
                        public final boolean onPreferenceClick(Preference preference) {
                            return ChartsPreferencesActivity.ChartsPreferencesFragment.this.m597x3c74e4ef(preference);
                        }
                    });
                    return;
                }
                Preference aboutUserHeader = findPreference("pref_category_activity_personal_title");
                if (aboutUserHeader != null) {
                    aboutUserHeader.setVisible(false);
                }
            }
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* renamed from: lambda$onCreatePreferences$0$id-icapps-savera-activities-charts-ChartsPreferencesActivity$ChartsPreferencesFragment, reason: not valid java name */
        public /* synthetic */ boolean m597x3c74e4ef(Preference preference) {
            Intent enableIntent = new Intent(getActivity(), (Class<?>) AboutUserPreferencesActivity.class);
            startActivity(enableIntent);
            return true;
        }
    }
}
