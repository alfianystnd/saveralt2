package id.icapps.savera.activities;

import android.content.Intent;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import androidx.preference.Preference;
import androidx.preference.PreferenceCategory;
import androidx.preference.PreferenceFragmentCompat;
import id.icapps.savera.GBApplication;
import id.icapps.savera.R;
import id.icapps.savera.activities.NotificationManagementActivity;
import id.icapps.savera.util.GBPrefs;
import id.icapps.savera.util.Prefs;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes5.dex */
public class NotificationManagementActivity extends AbstractSettingsActivityV2 {
    private static final String DEFAULT_RINGTONE_URI = RingtoneManager.getDefaultUri(1).toString();
    private static final int RINGTONE_REQUEST_CODE = 4712;

    @Override // id.icapps.savera.activities.AbstractSettingsActivityV2
    protected String fragmentTag() {
        return "NOTIFICATION_PREFERENCES_FRAGMENT";
    }

    @Override // id.icapps.savera.activities.AbstractSettingsActivityV2
    protected PreferenceFragmentCompat newFragment() {
        return new NotificationPreferencesFragment();
    }

    /* loaded from: classes5.dex */
    public static class NotificationPreferencesFragment extends AbstractPreferenceFragment {
        static final String FRAGMENT_TAG = "NOTIFICATION_PREFERENCES_FRAGMENT";
        private static final Logger LOG = LoggerFactory.getLogger((Class<?>) NotificationPreferencesFragment.class);

        @Override // id.icapps.savera.activities.AbstractPreferenceFragment
        protected void onSharedPreferenceChanged(Preference preference) {
            if (GBPrefs.PING_TONE.equals(preference.getKey())) {
                try {
                    Prefs prefs = GBApplication.getPrefs();
                    preference.setSummary(RingtoneManager.getRingtone(requireContext(), Uri.parse(prefs.getString(GBPrefs.PING_TONE, NotificationManagementActivity.DEFAULT_RINGTONE_URI))).getTitle(requireContext()));
                } catch (Exception e) {
                    LOG.error("Failed to find the configured ping ringtone", (Throwable) e);
                    preference.setSummary("-");
                }
            }
        }

        @Override // androidx.preference.PreferenceFragmentCompat
        public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
            setPreferencesFromResource(R.xml.notifications_preferences, rootKey);
            Preference pref = findPreference("notifications_generic");
            pref.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: id.icapps.savera.activities.NotificationManagementActivity$NotificationPreferencesFragment$$ExternalSyntheticLambda0
                @Override // androidx.preference.Preference.OnPreferenceClickListener
                public final boolean onPreferenceClick(Preference preference) {
                    return NotificationManagementActivity.NotificationPreferencesFragment.this.m542xdcc935fc(preference);
                }
            });
            Preference pref2 = findPreference(GBPrefs.PING_TONE);
            pref2.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: id.icapps.savera.activities.NotificationManagementActivity$NotificationPreferencesFragment$$ExternalSyntheticLambda1
                @Override // androidx.preference.Preference.OnPreferenceClickListener
                public final boolean onPreferenceClick(Preference preference) {
                    return NotificationManagementActivity.NotificationPreferencesFragment.this.m543xdbefc55b(preference);
                }
            });
            Preference pref3 = findPreference("pref_key_blacklist");
            pref3.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: id.icapps.savera.activities.NotificationManagementActivity$NotificationPreferencesFragment$$ExternalSyntheticLambda2
                @Override // androidx.preference.Preference.OnPreferenceClickListener
                public final boolean onPreferenceClick(Preference preference) {
                    return NotificationManagementActivity.NotificationPreferencesFragment.this.m544xdb1654ba(preference);
                }
            });
            Preference pref4 = findPreference("notifications_settings");
            pref4.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: id.icapps.savera.activities.NotificationManagementActivity$NotificationPreferencesFragment$$ExternalSyntheticLambda3
                @Override // androidx.preference.Preference.OnPreferenceClickListener
                public final boolean onPreferenceClick(Preference preference) {
                    return NotificationManagementActivity.NotificationPreferencesFragment.this.m545xda3ce419(preference);
                }
            });
            PreferenceCategory notificationsCategory = (PreferenceCategory) findPreference("pref_key_notifications");
            if (!GBApplication.isRunningMarshmallowOrLater()) {
                Preference pref5 = findPreference("notification_filter");
                notificationsCategory.removePreference(pref5);
            }
            if (GBApplication.isRunningTenOrLater()) {
                Preference pref6 = findPreference("minimize_priority");
                notificationsCategory.removePreference(pref6);
            }
            if (!GBApplication.isRunningOreoOrLater()) {
                Preference pref7 = findPreference("notifications_settings");
                notificationsCategory.removePreference(pref7);
            }
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* renamed from: lambda$onCreatePreferences$0$id-icapps-savera-activities-NotificationManagementActivity$NotificationPreferencesFragment, reason: not valid java name */
        public /* synthetic */ boolean m542xdcc935fc(Preference preference) {
            Intent enableIntent = new Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS");
            startActivity(enableIntent);
            return true;
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* renamed from: lambda$onCreatePreferences$1$id-icapps-savera-activities-NotificationManagementActivity$NotificationPreferencesFragment, reason: not valid java name */
        public /* synthetic */ boolean m543xdbefc55b(Preference preference) {
            Intent intent = new Intent("android.intent.action.RINGTONE_PICKER");
            intent.putExtra("android.intent.extra.ringtone.TITLE", "Set Ping tone");
            intent.putExtra("android.intent.extra.ringtone.SHOW_SILENT", false);
            intent.putExtra("android.intent.extra.ringtone.SHOW_DEFAULT", true);
            intent.putExtra("android.intent.extra.ringtone.TYPE", 7);
            startActivityForResult(intent, NotificationManagementActivity.RINGTONE_REQUEST_CODE);
            return true;
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* renamed from: lambda$onCreatePreferences$2$id-icapps-savera-activities-NotificationManagementActivity$NotificationPreferencesFragment, reason: not valid java name */
        public /* synthetic */ boolean m544xdb1654ba(Preference preference) {
            Intent enableIntent = new Intent(requireContext(), (Class<?>) AppBlacklistActivity.class);
            startActivity(enableIntent);
            return true;
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* renamed from: lambda$onCreatePreferences$3$id-icapps-savera-activities-NotificationManagementActivity$NotificationPreferencesFragment, reason: not valid java name */
        public /* synthetic */ boolean m545xda3ce419(Preference preference) {
            if (Build.VERSION.SDK_INT < 26) {
                LOG.warn("This preference should not be displayed in Android < O");
                return true;
            }
            Intent intent = new Intent("android.settings.APP_NOTIFICATION_SETTINGS");
            intent.addFlags(268435456);
            intent.putExtra("android.provider.extra.APP_PACKAGE", requireActivity().getPackageName());
            startActivity(intent);
            return true;
        }

        @Override // androidx.fragment.app.Fragment
        public void onActivityResult(int requestCode, int resultCode, Intent intent) {
            if (requestCode == NotificationManagementActivity.RINGTONE_REQUEST_CODE && intent != null && intent.getExtras().getParcelable("android.intent.extra.ringtone.PICKED_URI") != null) {
                Uri uri = (Uri) intent.getExtras().getParcelable("android.intent.extra.ringtone.PICKED_URI");
                GBApplication.getPrefs().getPreferences().edit().putString(GBPrefs.PING_TONE, uri.toString()).apply();
            }
        }
    }
}
