package id.icapps.savera.devices.qhybrid;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import androidx.preference.EditTextPreference;
import androidx.preference.ListPreference;
import androidx.preference.Preference;
import androidx.preference.PreferenceCategory;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.SwitchPreferenceCompat;
import id.icapps.savera.C1661R;
import id.icapps.savera.activities.AbstractPreferenceFragment;
import id.icapps.savera.activities.AbstractSettingsActivityV2;
import id.icapps.savera.devices.miband.MiBandConst;
import java.util.LinkedHashMap;
import java.util.TimeZone;

/* loaded from: classes13.dex */
public class HybridHRWatchfaceWidgetActivity extends AbstractSettingsActivityV2 {
    private static final int WIDGET_2NDTZ_DEFAULT_TIMEOUT = 15;
    private static final String WIDGET_2NDTZ_DEFAULT_TZ = "Etc/UTC";
    private static final Boolean WIDGET_CUSTOM_DEFAULT_HIDE_TEXT = true;
    private static final Boolean WIDGET_CUSTOM_DEFAULT_SHOW_CIRCLE = true;
    private static final int WIDGET_CUSTOM_DEFAULT_TIMEOUT = 60;
    private static HybridHRWatchfaceWidget widget;
    private static String[] widgetColors;
    private static int widgetIndex;
    private static LinkedHashMap<String, String> widgetTypes;

    @Override // id.icapps.savera.activities.AbstractSettingsActivityV2
    protected String fragmentTag() {
        return "HYBRID_HR_WATCHFACE_WIDGET_FRAGMENT";
    }

    @Override // id.icapps.savera.activities.AbstractSettingsActivityV2
    protected PreferenceFragmentCompat newFragment() {
        return new HybridHRWatchfaceWidgetFragment();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractSettingsActivityV2, id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        Intent intent = getIntent();
        Bundle bundle = intent.getExtras();
        if (bundle != null) {
            widgetIndex = ((Integer) bundle.getSerializable("widgetIndex")).intValue();
            widget = (HybridHRWatchfaceWidget) bundle.getSerializable("widgetSettings");
            super.onCreate(savedInstanceState);
            return;
        }
        throw new IllegalArgumentException("Must provide a widget object when invoking this activity");
    }

    @Override // androidx.activity.ComponentActivity, android.app.Activity
    public void onBackPressed() {
        Intent output = new Intent();
        output.putExtra("widgetIndex", widgetIndex);
        output.putExtra("widgetSettings", widget);
        setResult(-1, output);
        finish();
        super.onBackPressed();
    }

    @Override // id.icapps.savera.activities.AbstractSettingsActivityV2, android.app.Activity
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == 16908332) {
            Intent output = new Intent();
            output.putExtra("widgetIndex", widgetIndex);
            output.putExtra("widgetSettings", widget);
            setResult(-1, output);
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /* loaded from: classes13.dex */
    public static class HybridHRWatchfaceWidgetFragment extends AbstractPreferenceFragment implements Preference.OnPreferenceChangeListener {
        static final String FRAGMENT_TAG = "HYBRID_HR_WATCHFACE_WIDGET_FRAGMENT";

        @Override // androidx.preference.PreferenceFragmentCompat
        public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
            setPreferencesFromResource(C1661R.xml.fossil_hr_widget_settings, rootKey);
            LinkedHashMap unused = HybridHRWatchfaceWidgetActivity.widgetTypes = HybridHRWatchfaceWidget.getAvailableWidgetTypes(requireActivity().getBaseContext());
            ListPreference widgetType = (ListPreference) findPreference("pref_hybridhr_widget_type");
            widgetType.setOnPreferenceChangeListener(this);
            widgetType.setEntries((CharSequence[]) HybridHRWatchfaceWidgetActivity.widgetTypes.values().toArray(new String[0]));
            widgetType.setEntryValues((CharSequence[]) HybridHRWatchfaceWidgetActivity.widgetTypes.keySet().toArray(new String[0]));
            widgetType.setValue(HybridHRWatchfaceWidgetActivity.widget.getWidgetType());
            widgetType.setSummary((CharSequence) HybridHRWatchfaceWidgetActivity.widgetTypes.get(HybridHRWatchfaceWidgetActivity.widget.getWidgetType()));
            updateEnabledCategories();
            String[] unused2 = HybridHRWatchfaceWidgetActivity.widgetColors = new String[]{getString(C1661R.string.watchface_dialog_widget_color_white), getString(C1661R.string.watchface_dialog_widget_color_black)};
            ListPreference widgetColor = (ListPreference) findPreference("pref_hybridhr_widget_color");
            widgetColor.setOnPreferenceChangeListener(this);
            widgetColor.setEntries(HybridHRWatchfaceWidgetActivity.widgetColors);
            widgetColor.setEntryValues(new String[]{"0", MiBandConst.MI_1});
            widgetColor.setValueIndex(HybridHRWatchfaceWidgetActivity.widget.getColor());
            widgetColor.setSummary(HybridHRWatchfaceWidgetActivity.widgetColors[HybridHRWatchfaceWidgetActivity.widget.getColor()]);
            ListPreference widgetBg = (ListPreference) findPreference("pref_hybridhr_widget_background");
            widgetBg.setOnPreferenceChangeListener(this);
            widgetBg.setValue(HybridHRWatchfaceWidgetActivity.widget.getBackground());
            widgetBg.setSummary(widgetBg.getEntry());
            EditTextPreference posX = (EditTextPreference) findPreference("pref_hybridhr_widget_pos_x");
            posX.setOnPreferenceChangeListener(this);
            posX.setText(Integer.toString(HybridHRWatchfaceWidgetActivity.widget.getPosX()));
            posX.setSummary(Integer.toString(HybridHRWatchfaceWidgetActivity.widget.getPosX()));
            setInputTypeFor("pref_hybridhr_widget_pos_x", 2);
            EditTextPreference posY = (EditTextPreference) findPreference("pref_hybridhr_widget_pos_y");
            posY.setOnPreferenceChangeListener(this);
            posY.setText(Integer.toString(HybridHRWatchfaceWidgetActivity.widget.getPosY()));
            posY.setSummary(Integer.toString(HybridHRWatchfaceWidgetActivity.widget.getPosY()));
            setInputTypeFor("pref_hybridhr_widget_pos_y", 2);
            LinkedHashMap<String, String> positionPresets = new LinkedHashMap<>();
            HybridHRWatchfaceWidget unused3 = HybridHRWatchfaceWidgetActivity.widget;
            for (HybridHRWidgetPosition position : HybridHRWatchfaceWidget.defaultPositions) {
                positionPresets.put(String.valueOf(position.hintStringResource), getString(position.hintStringResource));
            }
            ListPreference widgetPositionPreset = (ListPreference) findPreference("pref_hybridhr_widget_pos_preset");
            widgetPositionPreset.setOnPreferenceChangeListener(this);
            widgetPositionPreset.setEntries((CharSequence[]) positionPresets.values().toArray(new String[0]));
            widgetPositionPreset.setEntryValues((CharSequence[]) positionPresets.keySet().toArray(new String[0]));
            String[] timezonesList = TimeZone.getAvailableIDs();
            ListPreference widgetTimezone = (ListPreference) findPreference("pref_hybridhr_widget_timezone");
            widgetTimezone.setOnPreferenceChangeListener(this);
            widgetTimezone.setEntries(timezonesList);
            widgetTimezone.setEntryValues(timezonesList);
            widgetTimezone.setValue(HybridHRWatchfaceWidgetActivity.widget.getExtraConfigString("tzName", HybridHRWatchfaceWidgetActivity.WIDGET_2NDTZ_DEFAULT_TZ));
            widgetTimezone.setSummary(HybridHRWatchfaceWidgetActivity.widget.getExtraConfigString("tzName", HybridHRWatchfaceWidgetActivity.WIDGET_2NDTZ_DEFAULT_TZ));
            EditTextPreference timezoneDuration = (EditTextPreference) findPreference("pref_hybridhr_widget_timezone_timeout");
            timezoneDuration.setOnPreferenceChangeListener(this);
            timezoneDuration.setText(Integer.toString(HybridHRWatchfaceWidgetActivity.widget.getExtraConfigInt("timeout_secs", 15)));
            timezoneDuration.setSummary(Integer.toString(HybridHRWatchfaceWidgetActivity.widget.getExtraConfigInt("timeout_secs", 15)));
            setInputTypeFor("pref_hybridhr_widget_timezone_timeout", 2);
            EditTextPreference width = (EditTextPreference) findPreference("pref_hybridhr_widget_width");
            width.setOnPreferenceChangeListener(this);
            width.setText(Integer.toString(HybridHRWatchfaceWidgetActivity.widget.getWidth()));
            width.setSummary(Integer.toString(HybridHRWatchfaceWidgetActivity.widget.getWidth()));
            setInputTypeFor("pref_hybridhr_widget_width", 2);
            EditTextPreference customWidgetTimeout = (EditTextPreference) findPreference("pref_hybridhr_widget_custom_timeout");
            customWidgetTimeout.setOnPreferenceChangeListener(this);
            customWidgetTimeout.setText(Integer.toString(HybridHRWatchfaceWidgetActivity.widget.getExtraConfigInt("update_timeout", 60)));
            customWidgetTimeout.setSummary(Integer.toString(HybridHRWatchfaceWidgetActivity.widget.getExtraConfigInt("update_timeout", 60)));
            setInputTypeFor("pref_hybridhr_widget_custom_timeout", 2);
            SwitchPreferenceCompat customWidgetHideText = (SwitchPreferenceCompat) findPreference("pref_hybridhr_widget_custom_hide_text");
            customWidgetHideText.setOnPreferenceChangeListener(this);
            customWidgetHideText.setChecked(HybridHRWatchfaceWidgetActivity.widget.getExtraConfigBoolean("timeout_hide_text", HybridHRWatchfaceWidgetActivity.WIDGET_CUSTOM_DEFAULT_HIDE_TEXT).booleanValue());
            SwitchPreferenceCompat customWidgetShowCircle = (SwitchPreferenceCompat) findPreference("pref_hybridhr_widget_custom_show_circle");
            customWidgetShowCircle.setOnPreferenceChangeListener(this);
            customWidgetShowCircle.setChecked(HybridHRWatchfaceWidgetActivity.widget.getExtraConfigBoolean("timeout_show_circle", HybridHRWatchfaceWidgetActivity.WIDGET_CUSTOM_DEFAULT_SHOW_CIRCLE).booleanValue());
        }

        /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
        /* JADX WARN: Code restructure failed: missing block: B:33:0x027d, code lost:
        
            return true;
         */
        @Override // androidx.preference.Preference.OnPreferenceChangeListener
        /*
            Code decompiled incorrectly, please refer to instructions dump.
            To view partially-correct add '--show-bad-code' argument
        */
        public boolean onPreferenceChange(androidx.preference.Preference r12, java.lang.Object r13) {
            /*
                Method dump skipped, instructions count: 716
                To view this dump add '--comments-level debug' option
            */
            throw new UnsupportedOperationException("Method not decompiled: id.icapps.savera.devices.qhybrid.HybridHRWatchfaceWidgetActivity.HybridHRWatchfaceWidgetFragment.onPreferenceChange(androidx.preference.Preference, java.lang.Object):boolean");
        }

        private void updateEnabledCategories() {
            PreferenceCategory cat2ndTZ = (PreferenceCategory) findPreference("widget_pref_category_2nd_tz_widget");
            if (HybridHRWatchfaceWidgetActivity.widget.getWidgetType().equals("widget2ndTZ")) {
                cat2ndTZ.setEnabled(true);
            } else {
                cat2ndTZ.setEnabled(false);
            }
            PreferenceCategory catCustom = (PreferenceCategory) findPreference("widget_pref_category_custom_widget");
            if (HybridHRWatchfaceWidgetActivity.widget.getWidgetType().equals("widgetCustom")) {
                catCustom.setEnabled(true);
            } else {
                catCustom.setEnabled(false);
            }
        }
    }
}
