package id.icapps.savera.activities;

import android.content.Intent;
import android.os.Bundle;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import id.icapps.savera.GBApplication;
import id.icapps.savera.R;
import id.icapps.savera.activities.AboutUserPreferencesActivity;
import id.icapps.savera.devices.DeviceManager;
import id.icapps.savera.model.ActivityUser;

/* loaded from: classes5.dex */
public class AboutUserPreferencesActivity extends AbstractSettingsActivityV2 {
    @Override // id.icapps.savera.activities.AbstractSettingsActivityV2
    protected String fragmentTag() {
        return "ABOUT_USER_PREFERENCES_FRAGMENT";
    }

    @Override // id.icapps.savera.activities.AbstractSettingsActivityV2
    protected PreferenceFragmentCompat newFragment() {
        return new AboutUserPreferencesFragment();
    }

    /* loaded from: classes5.dex */
    public static class AboutUserPreferencesFragment extends AbstractPreferenceFragment {
        static final String FRAGMENT_TAG = "ABOUT_USER_PREFERENCES_FRAGMENT";

        @Override // androidx.preference.PreferenceFragmentCompat
        public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
            setPreferencesFromResource(R.xml.about_user, rootKey);
            addPreferenceHandlerFor("mi_user_alias", true, false);
            addPreferenceHandlerFor(ActivityUser.PREF_USER_DATE_OF_BIRTH, true, false);
            addPreferenceHandlerFor(ActivityUser.PREF_USER_HEIGHT_CM, true, true);
            addPreferenceHandlerFor(ActivityUser.PREF_USER_WEIGHT_KG, true, false);
            addPreferenceHandlerFor(ActivityUser.PREF_USER_GENDER, true, false);
            addPreferenceHandlerFor("fitness_goal", true, true);
            addPreferenceHandlerFor(ActivityUser.PREF_USER_GOAL_WEIGHT_KG, true, true);
            addPreferenceHandlerFor(ActivityUser.PREF_USER_GOAL_STANDING_TIME_HOURS, true, true);
            addPreferenceHandlerFor(ActivityUser.PREF_USER_GOAL_FAT_BURN_TIME_MINUTES, true, true);
            addPreferenceHandlerFor(ActivityUser.PREF_USER_SLEEP_DURATION, false, true);
            addPreferenceHandlerFor(ActivityUser.PREF_USER_STEP_LENGTH_CM, false, true);
            addPreferenceHandlerFor(ActivityUser.PREF_USER_DISTANCE_METERS, false, true);
            setInputTypeFor(ActivityUser.PREF_USER_HEIGHT_CM, 2);
            setInputTypeFor(ActivityUser.PREF_USER_WEIGHT_KG, 2);
            setInputTypeFor("fitness_goal", 2);
            setInputTypeFor(ActivityUser.PREF_USER_GOAL_WEIGHT_KG, 2);
            setInputTypeFor(ActivityUser.PREF_USER_GOAL_STANDING_TIME_HOURS, 2);
            setInputTypeFor(ActivityUser.PREF_USER_GOAL_FAT_BURN_TIME_MINUTES, 2);
            setInputTypeFor(ActivityUser.PREF_USER_SLEEP_DURATION, 2);
            setInputTypeFor(ActivityUser.PREF_USER_CALORIES_BURNT, 2);
            setInputTypeFor(ActivityUser.PREF_USER_ACTIVETIME_MINUTES, 2);
            setInputTypeFor(ActivityUser.PREF_USER_STEP_LENGTH_CM, 2);
            setInputTypeFor(ActivityUser.PREF_USER_DISTANCE_METERS, 2);
        }

        private void addPreferenceHandlerFor(final String prefKey, final boolean sendToDevice, final boolean refreshDeviceList) {
            Preference pref = findPreference(prefKey);
            if (pref == null) {
                LOG.warn("Could not find preference {}", prefKey);
            } else {
                pref.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: id.icapps.savera.activities.AboutUserPreferencesActivity$AboutUserPreferencesFragment$$ExternalSyntheticLambda0
                    @Override // androidx.preference.Preference.OnPreferenceChangeListener
                    public final boolean onPreferenceChange(Preference preference, Object obj) {
                        return AboutUserPreferencesActivity.AboutUserPreferencesFragment.this.m437x9f78db7d(sendToDevice, prefKey, refreshDeviceList, preference, obj);
                    }
                });
            }
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* renamed from: lambda$addPreferenceHandlerFor$0$id-icapps-savera-activities-AboutUserPreferencesActivity$AboutUserPreferencesFragment, reason: not valid java name */
        public /* synthetic */ boolean m437x9f78db7d(boolean sendToDevice, String prefKey, boolean refreshDeviceList, Preference preference, Object newVal) {
            if (sendToDevice) {
                GBApplication.deviceService().onSendConfiguration(prefKey);
            }
            if (!refreshDeviceList) {
                return true;
            }
            Intent refreshIntent = new Intent(DeviceManager.ACTION_REFRESH_DEVICELIST);
            LocalBroadcastManager.getInstance(requireActivity().getApplicationContext()).sendBroadcast(refreshIntent);
            return true;
        }
    }
}
