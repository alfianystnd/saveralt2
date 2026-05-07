package id.icapps.savera.devices.qhybrid;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import androidx.preference.EditTextPreference;
import androidx.preference.ListPreference;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.SwitchPreferenceCompat;
import id.icapps.savera.C1661R;
import id.icapps.savera.activities.AbstractPreferenceFragment;
import id.icapps.savera.activities.AbstractSettingsActivityV2;

/* loaded from: classes13.dex */
public class HybridHRWatchfaceSettingsActivity extends AbstractSettingsActivityV2 {
    static HybridHRWatchfaceSettings settings;

    @Override // id.icapps.savera.activities.AbstractSettingsActivityV2
    protected String fragmentTag() {
        return "HYBRID_HR_WATCHFACE_SETTINGS_FRAGMENT";
    }

    @Override // id.icapps.savera.activities.AbstractSettingsActivityV2
    protected PreferenceFragmentCompat newFragment() {
        return new HybridHRWatchfaceSettingsFragment();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractSettingsActivityV2, id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        Intent intent = getIntent();
        Bundle bundle = intent.getExtras();
        if (bundle != null) {
            settings = (HybridHRWatchfaceSettings) bundle.getSerializable("watchfaceSettings");
            super.onCreate(savedInstanceState);
            return;
        }
        throw new IllegalArgumentException("Must provide a settings object when invoking this activity");
    }

    @Override // androidx.activity.ComponentActivity, android.app.Activity
    public void onBackPressed() {
        Intent output = new Intent();
        output.putExtra("watchfaceSettings", settings);
        setResult(-1, output);
        finish();
        super.onBackPressed();
    }

    @Override // id.icapps.savera.activities.AbstractSettingsActivityV2, android.app.Activity
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == 16908332) {
            Intent output = new Intent();
            output.putExtra("watchfaceSettings", settings);
            setResult(-1, output);
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /* loaded from: classes13.dex */
    public static class HybridHRWatchfaceSettingsFragment extends AbstractPreferenceFragment implements Preference.OnPreferenceChangeListener {
        static final String FRAGMENT_TAG = "HYBRID_HR_WATCHFACE_SETTINGS_FRAGMENT";

        @Override // androidx.preference.PreferenceFragmentCompat
        public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
            setPreferencesFromResource(C1661R.xml.fossil_hr_watchface_settings, rootKey);
            EditTextPreference refresh_full = (EditTextPreference) findPreference("pref_hybridhr_watchface_refresh_full");
            refresh_full.setOnPreferenceChangeListener(this);
            refresh_full.setText(Integer.toString(HybridHRWatchfaceSettingsActivity.settings.getDisplayTimeoutFull()));
            refresh_full.setSummary(Integer.toString(HybridHRWatchfaceSettingsActivity.settings.getDisplayTimeoutFull()));
            setInputTypeFor("pref_hybridhr_watchface_refresh_full", 2);
            EditTextPreference refresh_partial = (EditTextPreference) findPreference("pref_hybridhr_watchface_refresh_partial");
            refresh_partial.setOnPreferenceChangeListener(this);
            refresh_partial.setText(Integer.toString(HybridHRWatchfaceSettingsActivity.settings.getDisplayTimeoutPartial()));
            refresh_partial.setSummary(Integer.toString(HybridHRWatchfaceSettingsActivity.settings.getDisplayTimeoutPartial()));
            setInputTypeFor("pref_hybridhr_watchface_refresh_partial", 2);
            SwitchPreferenceCompat wrist_flick_relative = (SwitchPreferenceCompat) findPreference("pref_hybridhr_watchface_wrist_flick_relative");
            wrist_flick_relative.setOnPreferenceChangeListener(this);
            wrist_flick_relative.setChecked(HybridHRWatchfaceSettingsActivity.settings.isWristFlickHandsMoveRelative());
            EditTextPreference wrist_flick_hour_hand = (EditTextPreference) findPreference("pref_hybridhr_watchface_wrist_flick_hour_hand");
            wrist_flick_hour_hand.setOnPreferenceChangeListener(this);
            wrist_flick_hour_hand.setText(Integer.toString(HybridHRWatchfaceSettingsActivity.settings.getWristFlickMoveHour()));
            wrist_flick_hour_hand.setSummary(Integer.toString(HybridHRWatchfaceSettingsActivity.settings.getWristFlickMoveHour()));
            setInputTypeFor("pref_hybridhr_watchface_wrist_flick_hour_hand", 2);
            EditTextPreference wrist_flick_minute_hand = (EditTextPreference) findPreference("pref_hybridhr_watchface_wrist_flick_minute_hand");
            wrist_flick_minute_hand.setOnPreferenceChangeListener(this);
            wrist_flick_minute_hand.setText(Integer.toString(HybridHRWatchfaceSettingsActivity.settings.getWristFlickMoveMinute()));
            wrist_flick_minute_hand.setSummary(Integer.toString(HybridHRWatchfaceSettingsActivity.settings.getWristFlickMoveMinute()));
            setInputTypeFor("pref_hybridhr_watchface_wrist_flick_minute_hand", 2);
            EditTextPreference wrist_flick_duration = (EditTextPreference) findPreference("pref_hybridhr_watchface_wrist_flick_duration");
            wrist_flick_duration.setOnPreferenceChangeListener(this);
            wrist_flick_duration.setText(Integer.toString(HybridHRWatchfaceSettingsActivity.settings.getWristFlickDuration()));
            wrist_flick_duration.setSummary(Integer.toString(HybridHRWatchfaceSettingsActivity.settings.getWristFlickDuration()));
            setInputTypeFor("pref_hybridhr_watchface_wrist_flick_duration", 2);
            ListPreference toggle_widgets = (ListPreference) findPreference("pref_hybridhr_watchface_toggle_widgets");
            toggle_widgets.setOnPreferenceChangeListener(this);
            toggle_widgets.setValue(HybridHRWatchfaceSettingsActivity.settings.getToggleWidgetsEvent());
            toggle_widgets.setSummary(toggle_widgets.getEntry());
            ListPreference toggle_backlight = (ListPreference) findPreference("pref_hybridhr_watchface_toggle_backlight");
            toggle_backlight.setOnPreferenceChangeListener(this);
            toggle_backlight.setValue(HybridHRWatchfaceSettingsActivity.settings.getToggleBacklightEvent());
            toggle_backlight.setSummary(toggle_backlight.getEntry());
            ListPreference move_hands = (ListPreference) findPreference("pref_hybridhr_watchface_move_hands");
            move_hands.setOnPreferenceChangeListener(this);
            move_hands.setValue(HybridHRWatchfaceSettingsActivity.settings.getMoveHandsEvent());
            move_hands.setSummary(move_hands.getEntry());
            SwitchPreferenceCompat power_saving_display = (SwitchPreferenceCompat) findPreference("pref_hybridhr_watchface_power_saving_display");
            power_saving_display.setOnPreferenceChangeListener(this);
            power_saving_display.setChecked(HybridHRWatchfaceSettingsActivity.settings.getPowersaveDisplay());
            SwitchPreferenceCompat power_saving_hands = (SwitchPreferenceCompat) findPreference("pref_hybridhr_watchface_power_saving_hands");
            power_saving_hands.setOnPreferenceChangeListener(this);
            power_saving_hands.setChecked(HybridHRWatchfaceSettingsActivity.settings.getPowersaveHands());
            SwitchPreferenceCompat light_up_on_notification = (SwitchPreferenceCompat) findPreference("pref_hybridhr_watchface_light_up_on_notification");
            light_up_on_notification.setOnPreferenceChangeListener(this);
            light_up_on_notification.setChecked(HybridHRWatchfaceSettingsActivity.settings.getLightUpOnNotification());
        }

        /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
        /* JADX WARN: Code restructure failed: missing block: B:19:0x018f, code lost:
        
            return true;
         */
        @Override // androidx.preference.Preference.OnPreferenceChangeListener
        /*
            Code decompiled incorrectly, please refer to instructions dump.
            To view partially-correct add '--show-bad-code' argument
        */
        public boolean onPreferenceChange(androidx.preference.Preference r4, java.lang.Object r5) {
            /*
                Method dump skipped, instructions count: 478
                To view this dump add '--comments-level debug' option
            */
            throw new UnsupportedOperationException("Method not decompiled: id.icapps.savera.devices.qhybrid.HybridHRWatchfaceSettingsActivity.HybridHRWatchfaceSettingsFragment.onPreferenceChange(androidx.preference.Preference, java.lang.Object):boolean");
        }
    }
}
