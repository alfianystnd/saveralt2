package id.icapps.savera.activities.devicesettings;

import android.text.InputFilter;
import android.text.Spanned;
import android.widget.EditText;
import androidx.preference.EditTextPreference;
import androidx.preference.ListPreference;
import androidx.preference.MultiSelectListPreference;
import androidx.preference.Preference;
import id.icapps.savera.C1661R;
import id.icapps.savera.util.Prefs;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes7.dex */
public final class DeviceSettingsUtils {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) DeviceSettingsUtils.class);

    private DeviceSettingsUtils() {
    }

    public static String getPrefPossibleValuesKey(String key) {
        return String.format(Locale.ROOT, "%s_possible_values", key);
    }

    public static String getPrefPossibleValueLabelsKey(String key) {
        return String.format(Locale.ROOT, "%s_possible_value_labels", key);
    }

    public static String getPrefKnownConfig(String key) {
        return String.format(Locale.ROOT, "%s_is_known", key);
    }

    public static void populateOrHideListPreference(String prefKey, DeviceSpecificSettingsHandler handler, Prefs prefs) {
        CharSequence[] originalEntries;
        CharSequence[] originalValues;
        Preference pref = handler.findPreference(prefKey);
        if (pref == null) {
            return;
        }
        List<String> possibleValues = prefs.getList(getPrefPossibleValuesKey(prefKey), null);
        if (possibleValues == null || possibleValues.isEmpty()) {
            pref.setVisible(false);
            return;
        }
        if (pref instanceof ListPreference) {
            originalEntries = ((ListPreference) pref).getEntries();
            originalValues = ((ListPreference) pref).getEntryValues();
        } else if (pref instanceof MultiSelectListPreference) {
            originalEntries = ((MultiSelectListPreference) pref).getEntries();
            originalValues = ((MultiSelectListPreference) pref).getEntryValues();
        } else {
            LOG.error("Unknown list pref class {}", pref.getClass().getName());
            return;
        }
        Map<CharSequence, CharSequence> entryNames = new HashMap<>();
        List<String> knownLabels = prefs.getList(getPrefPossibleValueLabelsKey(prefKey), null);
        if (knownLabels != null) {
            if (knownLabels.size() != possibleValues.size()) {
                LOG.warn("Number of possible values ({}) and labels ({}) for {} differs - this should never happen", Integer.valueOf(possibleValues.size()), Integer.valueOf(knownLabels.size()), prefKey);
                pref.setVisible(false);
                return;
            } else {
                for (int i = 0; i < knownLabels.size(); i++) {
                    entryNames.put(possibleValues.get(i), knownLabels.get(i));
                }
            }
        } else {
            for (int i2 = 0; i2 < originalEntries.length; i2++) {
                entryNames.put(originalValues[i2], originalEntries[i2]);
            }
        }
        int i3 = possibleValues.size();
        CharSequence[] entries = new CharSequence[i3];
        CharSequence[] values = new CharSequence[possibleValues.size()];
        for (int i4 = 0; i4 < possibleValues.size(); i4++) {
            String possibleValue = possibleValues.get(i4);
            CharSequence knownLabel = entryNames.get(possibleValue);
            if (knownLabel != null) {
                entries[i4] = knownLabel;
            } else {
                entries[i4] = handler.getContext().getString(C1661R.string.menuitem_unknown_app, possibleValue);
            }
            values[i4] = possibleValue;
        }
        if (pref instanceof ListPreference) {
            ((ListPreference) pref).setEntries(entries);
            ((ListPreference) pref).setEntryValues(values);
        } else if (pref instanceof MultiSelectListPreference) {
            ((MultiSelectListPreference) pref).setEntries(entries);
            ((MultiSelectListPreference) pref).setEntryValues(values);
        }
    }

    public static void hidePrefIfNoneVisible(DeviceSpecificSettingsHandler handler, String prefToHide, List<String> subPrefs) {
        Preference pref = handler.findPreference(prefToHide);
        if (pref == null) {
            return;
        }
        for (String subPrefKey : subPrefs) {
            Preference subPref = handler.findPreference(subPrefKey);
            if (subPref != null && subPref.isVisible()) {
                return;
            }
        }
        pref.setVisible(false);
    }

    public static void enforceMinMax(EditTextPreference pref, final int minValue, final int maxValue) {
        if (minValue >= maxValue) {
            LOG.warn("Invalid min/max values for {}: {}/{}", pref.getKey(), Integer.valueOf(minValue), Integer.valueOf(maxValue));
        } else {
            pref.setOnBindEditTextListener(new EditTextPreference.OnBindEditTextListener() { // from class: id.icapps.savera.activities.devicesettings.DeviceSettingsUtils$$ExternalSyntheticLambda0
                @Override // androidx.preference.EditTextPreference.OnBindEditTextListener
                public final void onBindEditText(EditText editText) {
                    DeviceSettingsUtils.lambda$enforceMinMax$0(minValue, maxValue, editText);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ void lambda$enforceMinMax$0(int minValue, int maxValue, EditText p) {
        p.setInputType(2);
        p.setFilters(new InputFilter[]{new MinMaxInputFilter(minValue, maxValue)});
        p.setSelection(p.getText().length());
    }

    /* loaded from: classes7.dex */
    public static final class MinMaxInputFilter implements InputFilter {
        private final int max;
        private final int min;

        public MinMaxInputFilter(int min, int max) {
            this.min = min;
            this.max = max;
        }

        @Override // android.text.InputFilter
        public CharSequence filter(CharSequence source, int start, int end, Spanned dest, int dstart, int dend) {
            try {
                int input = Integer.parseInt(dest.toString() + source.toString());
                if (input < this.min) {
                    return "";
                }
                if (input <= this.max) {
                    return null;
                }
                return "";
            } catch (NumberFormatException e) {
                return "";
            }
        }
    }
}
