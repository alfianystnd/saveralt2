package id.icapps.savera.activities;

import android.content.Intent;
import android.os.Bundle;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.preference.MultiSelectListPreference;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import id.icapps.savera.GBApplication;
import id.icapps.savera.R;
import id.icapps.savera.activities.DashboardPreferencesActivity;
import id.icapps.savera.impl.GBDevice;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/* loaded from: classes5.dex */
public class DashboardPreferencesActivity extends AbstractSettingsActivityV2 {
    @Override // id.icapps.savera.activities.AbstractSettingsActivityV2
    protected String fragmentTag() {
        return "DASHBOARD_PREFERENCES_FRAGMENT";
    }

    @Override // id.icapps.savera.activities.AbstractSettingsActivityV2
    protected PreferenceFragmentCompat newFragment() {
        return new DashboardPreferencesFragment();
    }

    /* loaded from: classes5.dex */
    public static class DashboardPreferencesFragment extends AbstractPreferenceFragment {
        static final String FRAGMENT_TAG = "DASHBOARD_PREFERENCES_FRAGMENT";

        @Override // androidx.preference.PreferenceFragmentCompat
        public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
            setPreferencesFromResource(R.xml.dashboard_preferences, rootKey);
            setInputTypeFor("dashboard_widget_today_hr_interval", 2);
            MultiSelectListPreference dashboardDevices = (MultiSelectListPreference) findPreference("dashboard_devices_multiselect");
            if (dashboardDevices != null) {
                List<GBDevice> devices = GBApplication.app().getDeviceManager().getDevices();
                List<String> deviceMACs = new ArrayList<>();
                List<String> deviceNames = new ArrayList<>();
                for (GBDevice dev : devices) {
                    deviceMACs.add(dev.getAddress());
                    deviceNames.add(dev.getAliasOrName());
                }
                dashboardDevices.setEntryValues((CharSequence[]) deviceMACs.toArray(new String[0]));
                dashboardDevices.setEntries((CharSequence[]) deviceNames.toArray(new String[0]));
            }
            List<String> dashboardPrefs = Arrays.asList("dashboard_cards_enabled", "pref_dashboard_widgets_order", "dashboard_widget_today_24h", "dashboard_widget_today_24h_upside_down", "dashboard_widget_today_show_yesterday", "dashboard_widget_today_time_indicator", "dashboard_widget_today_2columns", "dashboard_widget_today_legend", "dashboard_widget_today_hr_interval", "dashboard_widget_goals_2columns", "dashboard_widget_goals_legend", "dashboard_devices_all", "dashboard_devices_multiselect");
            for (String dashboardPref : dashboardPrefs) {
                Preference pref = findPreference(dashboardPref);
                if (pref != null) {
                    pref.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: id.icapps.savera.activities.DashboardPreferencesActivity$DashboardPreferencesFragment$$ExternalSyntheticLambda0
                        @Override // androidx.preference.Preference.OnPreferenceChangeListener
                        public final boolean onPreferenceChange(Preference preference, Object obj) {
                            return DashboardPreferencesActivity.DashboardPreferencesFragment.this.m461xa95acf1f(preference, obj);
                        }
                    });
                }
            }
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* renamed from: lambda$onCreatePreferences$0$id-icapps-savera-activities-DashboardPreferencesActivity$DashboardPreferencesFragment, reason: not valid java name */
        public /* synthetic */ boolean m461xa95acf1f(Preference preference, Object autoExportEnabled) {
            sendDashboardConfigChangedIntent();
            return true;
        }

        private void sendDashboardConfigChangedIntent() {
            Intent intent = new Intent();
            intent.setAction("id.icapps.savera.activities.dashboardfragment.action.config_change");
            LocalBroadcastManager.getInstance(requireContext()).sendBroadcast(intent);
        }
    }
}
