package id.icapps.savera.activities;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.EditText;
import androidx.fragment.app.DialogFragment;
import androidx.preference.EditTextPreference;
import androidx.preference.ListPreference;
import androidx.preference.MultiSelectListPreference;
import androidx.preference.Preference;
import androidx.preference.PreferenceCategory;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.PreferenceGroup;
import androidx.preference.PreferenceScreen;
import androidx.preference.SeekBarPreference;
import androidx.preference.SwitchPreferenceCompat;
import com.mobeta.android.dslv.DragSortListPreference;
import com.mobeta.android.dslv.DragSortListPreferenceFragment;
import id.icapps.savera.C1661R;
import id.icapps.savera.util.XDatePreference;
import id.icapps.savera.util.XDatePreferenceFragment;
import id.icapps.savera.util.XTimePreference;
import id.icapps.savera.util.XTimePreferenceFragment;
import id.icapps.savera.util.dialogs.MaterialEditTextPreferenceDialogFragment;
import id.icapps.savera.util.dialogs.MaterialListPreferenceDialogFragment;
import id.icapps.savera.util.dialogs.MaterialMultiSelectListPreferenceDialogFragment;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes5.dex */
public abstract class AbstractPreferenceFragment extends PreferenceFragmentCompat {
    protected static final Logger LOG = LoggerFactory.getLogger((Class<?>) AbstractPreferenceFragment.class);
    private final SharedPreferencesChangeHandler sharedPreferencesChangeHandler = new SharedPreferencesChangeHandler();

    @Override // androidx.preference.PreferenceFragmentCompat, androidx.fragment.app.Fragment
    public void onStart() {
        super.onStart();
        SharedPreferences sharedPreferences = getPreferenceManager().getSharedPreferences();
        reloadPreferences(sharedPreferences, getPreferenceScreen());
        sharedPreferences.registerOnSharedPreferenceChangeListener(this.sharedPreferencesChangeHandler);
    }

    @Override // androidx.fragment.app.Fragment
    public void onResume() {
        super.onResume();
        updateActionBarTitle();
    }

    private void updateActionBarTitle() {
        try {
            CharSequence title = getPreferenceScreen().getTitle();
            if (StringUtils.isBlank(title)) {
                title = requireActivity().getTitle();
            }
            ((AbstractSettingsActivityV2) requireActivity()).setActionBarTitle(title);
        } catch (Exception e) {
            LOG.error("Failed to update action bar title", (Throwable) e);
        }
    }

    @Override // androidx.preference.PreferenceFragmentCompat, androidx.fragment.app.Fragment
    public void onStop() {
        getPreferenceManager().getSharedPreferences().unregisterOnSharedPreferenceChangeListener(this.sharedPreferencesChangeHandler);
        super.onStop();
    }

    @Override // androidx.preference.PreferenceFragmentCompat, androidx.preference.PreferenceManager.OnDisplayPreferenceDialogListener
    public void onDisplayPreferenceDialog(Preference preference) {
        DialogFragment dialogFragment;
        if (preference instanceof XTimePreference) {
            dialogFragment = new XTimePreferenceFragment();
        } else if (preference instanceof XDatePreference) {
            dialogFragment = new XDatePreferenceFragment();
        } else if (preference instanceof DragSortListPreference) {
            dialogFragment = new DragSortListPreferenceFragment();
        } else if (preference instanceof EditTextPreference) {
            dialogFragment = MaterialEditTextPreferenceDialogFragment.newInstance(preference.getKey());
        } else if (preference instanceof ListPreference) {
            dialogFragment = MaterialListPreferenceDialogFragment.newInstance(preference.getKey());
        } else if (preference instanceof MultiSelectListPreference) {
            dialogFragment = MaterialMultiSelectListPreferenceDialogFragment.newInstance(preference.getKey());
        } else {
            super.onDisplayPreferenceDialog(preference);
            return;
        }
        Bundle bundle = new Bundle(1);
        bundle.putString("key", preference.getKey());
        dialogFragment.setArguments(bundle);
        dialogFragment.setTargetFragment(this, 0);
        if (getFragmentManager() != null) {
            dialogFragment.show(getFragmentManager(), "androidx.preference.PreferenceFragment.DIALOG");
        }
    }

    protected Set<String> getPreferenceKeysWithSummary() {
        return Collections.emptySet();
    }

    protected void onSharedPreferenceChanged(Preference preference) {
    }

    public void setInputTypeFor(String preferenceKey, final int editTypeFlags) {
        EditTextPreference textPreference = (EditTextPreference) findPreference(preferenceKey);
        if (textPreference != null) {
            textPreference.setOnBindEditTextListener(new EditTextPreference.OnBindEditTextListener() { // from class: id.icapps.savera.activities.AbstractPreferenceFragment$$ExternalSyntheticLambda0
                @Override // androidx.preference.EditTextPreference.OnBindEditTextListener
                public final void onBindEditText(EditText editText) {
                    editText.setInputType(editTypeFlags);
                }
            });
        }
    }

    private void reloadPreferences(SharedPreferences sharedPreferences, PreferenceGroup preferenceGroup) {
        if (preferenceGroup == null) {
            return;
        }
        for (int i = 0; i < preferenceGroup.getPreferenceCount(); i++) {
            Preference preference = preferenceGroup.getPreference(i);
            LOG.debug("Reloading {}", preference.getKey());
            if (preference instanceof PreferenceCategory) {
                reloadPreferences(sharedPreferences, (PreferenceCategory) preference);
            } else {
                this.sharedPreferencesChangeHandler.onSharedPreferenceChanged(sharedPreferences, preference.getKey());
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes5.dex */
    public class SharedPreferencesChangeHandler implements SharedPreferences.OnSharedPreferenceChangeListener {
        private SharedPreferencesChangeHandler() {
        }

        @Override // android.content.SharedPreferences.OnSharedPreferenceChangeListener
        public void onSharedPreferenceChanged(SharedPreferences prefs, String key) {
            String summary;
            AbstractPreferenceFragment.LOG.debug("Preference changed: {}", key);
            if (key == null) {
                AbstractPreferenceFragment.LOG.warn("Preference null, ignoring");
                return;
            }
            Preference preference = AbstractPreferenceFragment.this.findPreference(key);
            if (preference == null) {
                AbstractPreferenceFragment.LOG.warn("Preference {} not found", key);
                return;
            }
            if (preference instanceof SeekBarPreference) {
                SeekBarPreference seekBarPreference = (SeekBarPreference) preference;
                seekBarPreference.setValue(prefs.getInt(key, seekBarPreference.getValue()));
            } else if (preference instanceof SwitchPreferenceCompat) {
                SwitchPreferenceCompat switchPreference = (SwitchPreferenceCompat) preference;
                switchPreference.setChecked(prefs.getBoolean(key, switchPreference.isChecked()));
            } else if (preference instanceof ListPreference) {
                ListPreference listPreference = (ListPreference) preference;
                listPreference.setValue(prefs.getString(key, listPreference.getValue()));
            } else if (preference instanceof EditTextPreference) {
                EditTextPreference editTextPreference = (EditTextPreference) preference;
                editTextPreference.setText(prefs.getString(key, editTextPreference.getText()));
            } else if (!(preference instanceof PreferenceScreen)) {
                AbstractPreferenceFragment.LOG.warn("Unknown preference class {} for {}, ignoring", preference.getClass(), key);
            }
            if (AbstractPreferenceFragment.this.getPreferenceKeysWithSummary().contains(key)) {
                if (preference instanceof MultiSelectListPreference) {
                    Set<String> prefSetValue = prefs.getStringSet(key, Collections.emptySet());
                    if (prefSetValue.isEmpty()) {
                        summary = AbstractPreferenceFragment.this.requireContext().getString(C1661R.string.not_set);
                    } else {
                        MultiSelectListPreference multiSelectListPreference = (MultiSelectListPreference) preference;
                        CharSequence[] entries = multiSelectListPreference.getEntries();
                        CharSequence[] entryValues = multiSelectListPreference.getEntryValues();
                        List<String> translatedEntries = new ArrayList<>();
                        for (int i = 0; i < entryValues.length; i++) {
                            if (prefSetValue.contains(entryValues[i].toString())) {
                                translatedEntries.add(entries[i].toString());
                            }
                        }
                        summary = TextUtils.join(", ", translatedEntries);
                    }
                } else {
                    summary = prefs.getString(key, preference.getSummary() != null ? preference.getSummary().toString() : "");
                }
                if (preference.getSummaryProvider() != null) {
                    try {
                        preference.setSummary(summary);
                    } catch (IllegalStateException e) {
                        AbstractPreferenceFragment.LOG.error("Failed to set preference summary for {}", key, e);
                    }
                }
            }
            AbstractPreferenceFragment.this.onSharedPreferenceChanged(preference);
        }
    }
}
