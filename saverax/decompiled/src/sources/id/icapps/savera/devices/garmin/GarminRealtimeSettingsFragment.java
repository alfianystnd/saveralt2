package id.icapps.savera.devices.garmin;

import android.content.ActivityNotFoundException;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.text.InputFilter;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListAdapter;
import android.widget.Toast;
import androidx.fragment.app.FragmentActivity;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.preference.DialogPreference;
import androidx.preference.EditTextPreference;
import androidx.preference.ListPreference;
import androidx.preference.Preference;
import androidx.preference.PreferenceCategory;
import androidx.preference.PreferenceScreen;
import androidx.preference.SwitchPreferenceCompat;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.protobuf.InvalidProtocolBufferException;
import id.icapps.savera.BuildConfig;
import id.icapps.savera.GBApplication;
import id.icapps.savera.R;
import id.icapps.savera.activities.AbstractPreferenceFragment;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.proto.garmin.GdiSettingsService;
import id.icapps.savera.proto.garmin.GdiSmartProto;
import id.icapps.savera.util.GB;
import id.icapps.savera.util.Prefs;
import id.icapps.savera.util.StringUtils;
import id.icapps.savera.util.XDatePreference;
import id.icapps.savera.util.XTimePreference;
import id.icapps.savera.util.preferences.MinMaxTextWatcher;
import j$.util.Objects;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes5.dex */
public class GarminRealtimeSettingsFragment extends AbstractPreferenceFragment {
    public static final String ACTION_CHANGE = "id.icapps.savera.garmin.realtime_settings.change";
    public static final String ACTION_SCREEN_DEFINITION = "id.icapps.savera.garmin.realtime_settings.screen_definition";
    public static final String ACTION_SCREEN_STATE = "id.icapps.savera.garmin.realtime_settings.screen_state";
    public static final String EXTRA_PROTOBUF = "protobuf";
    public static final String EXTRA_SCREEN_ID = "screenId";
    static final String FRAGMENT_TAG = "GARMIN_REALTIME_SETTINGS_FRAGMENT";
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) GarminRealtimeSettingsFragment.class);
    public static final String PREF_DEBUG = "garmin_rt_debug_mode";
    public static final int ROOT_SCREEN_ID = 36352;
    private GBDevice device;
    private GdiSettingsService.ScreenDefinition screenDefinition;
    private GdiSettingsService.ScreenState screenState;
    private int screenId = ROOT_SCREEN_ID;
    private final BroadcastReceiver mReceiver = new BroadcastReceiver() { // from class: id.icapps.savera.devices.garmin.GarminRealtimeSettingsFragment.1
        /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            char c;
            String action = intent.getAction();
            if (action == null) {
                GarminRealtimeSettingsFragment.LOG.error("Got null action");
                return;
            }
            switch (action.hashCode()) {
                case -613122936:
                    if (action.equals(GarminRealtimeSettingsFragment.ACTION_CHANGE)) {
                        c = 2;
                        break;
                    }
                    c = 65535;
                    break;
                case 1569672662:
                    if (action.equals(GarminRealtimeSettingsFragment.ACTION_SCREEN_STATE)) {
                        c = 1;
                        break;
                    }
                    c = 65535;
                    break;
                case 1823518510:
                    if (action.equals(GarminRealtimeSettingsFragment.ACTION_SCREEN_DEFINITION)) {
                        c = 0;
                        break;
                    }
                    c = 65535;
                    break;
                default:
                    c = 65535;
                    break;
            }
            switch (c) {
                case 0:
                    try {
                        GdiSettingsService.ScreenDefinition incomingScreen = GdiSettingsService.ScreenDefinition.parseFrom(intent.getByteArrayExtra(GarminRealtimeSettingsFragment.EXTRA_PROTOBUF));
                        if (incomingScreen.getScreenId() == GarminRealtimeSettingsFragment.this.screenId) {
                            GarminRealtimeSettingsFragment.LOG.debug("Got screen definition for screenId={}", Integer.valueOf(GarminRealtimeSettingsFragment.this.screenId));
                            GarminRealtimeSettingsFragment.this.screenDefinition = incomingScreen;
                            break;
                        } else {
                            return;
                        }
                    } catch (InvalidProtocolBufferException e) {
                        GarminRealtimeSettingsFragment.LOG.error("Failed to parse protobuf for screen definition on {}", Integer.valueOf(GarminRealtimeSettingsFragment.this.screenId), e);
                        return;
                    }
                case 1:
                    try {
                        GdiSettingsService.ScreenState incomingState = GdiSettingsService.ScreenState.parseFrom(intent.getByteArrayExtra(GarminRealtimeSettingsFragment.EXTRA_PROTOBUF));
                        if (incomingState.getScreenId() == GarminRealtimeSettingsFragment.this.screenId) {
                            GarminRealtimeSettingsFragment.LOG.debug("Got screen state for screenId={}", Integer.valueOf(GarminRealtimeSettingsFragment.this.screenId));
                            GarminRealtimeSettingsFragment.this.screenState = incomingState;
                            break;
                        } else {
                            return;
                        }
                    } catch (InvalidProtocolBufferException e2) {
                        GarminRealtimeSettingsFragment.LOG.error("Failed to parse protobuf for screen state on {}", Integer.valueOf(GarminRealtimeSettingsFragment.this.screenId), e2);
                        return;
                    }
                case 2:
                    try {
                        GdiSettingsService.ChangeResponse incomingChange = GdiSettingsService.ChangeResponse.parseFrom(intent.getByteArrayExtra(GarminRealtimeSettingsFragment.EXTRA_PROTOBUF));
                        if (incomingChange.getState().getScreenId() != GarminRealtimeSettingsFragment.this.screenId) {
                            return;
                        }
                        if (incomingChange.getShouldReturn()) {
                            GarminRealtimeSettingsFragment.LOG.debug("Returning from {}", Integer.valueOf(GarminRealtimeSettingsFragment.this.screenId));
                            GarminRealtimeSettingsFragment.this.requireActivity().finish();
                            return;
                        } else {
                            GarminRealtimeSettingsFragment.LOG.debug("Got screen change for screenId={}", Integer.valueOf(GarminRealtimeSettingsFragment.this.screenId));
                            GBApplication.deviceService(GarminRealtimeSettingsFragment.this.device).onReadConfiguration("screenId:" + GarminRealtimeSettingsFragment.this.screenId);
                            return;
                        }
                    } catch (InvalidProtocolBufferException e3) {
                        GarminRealtimeSettingsFragment.LOG.error("Failed to parse protobuf for change", (Throwable) e3);
                        return;
                    }
                default:
                    GarminRealtimeSettingsFragment.LOG.error("Unknown action {}", action);
                    return;
            }
            GarminRealtimeSettingsFragment.this.reload();
        }
    };

    private void setDevice(GBDevice device) {
        Bundle args = getArguments() != null ? getArguments() : new Bundle();
        args.putParcelable(GBDevice.EXTRA_DEVICE, device);
        setArguments(args);
    }

    private void setScreenId(int screenId) {
        Bundle args = getArguments() != null ? getArguments() : new Bundle();
        args.putInt("screenId", screenId);
        setArguments(args);
    }

    @Override // androidx.preference.PreferenceFragmentCompat
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        Bundle arguments = getArguments();
        if (arguments == null) {
            return;
        }
        this.device = (GBDevice) arguments.getParcelable(GBDevice.EXTRA_DEVICE);
        if (this.device == null) {
            return;
        }
        this.screenId = arguments.getInt("screenId", ROOT_SCREEN_ID);
        if (this.screenId == 0) {
            return;
        }
        LOG.info("Opened realtime preferences screen for {}", Integer.valueOf(this.screenId));
        getPreferenceManager().setSharedPreferencesName("garmin_rt_" + this.device.getAddress());
        setPreferencesFromResource(R.xml.garmin_realtime_settings, rootKey);
        IntentFilter filter = new IntentFilter();
        filter.addAction(ACTION_SCREEN_DEFINITION);
        filter.addAction(ACTION_SCREEN_STATE);
        filter.addAction(ACTION_CHANGE);
        LocalBroadcastManager.getInstance(requireContext()).registerReceiver(this.mReceiver, filter);
        GBApplication.deviceService(this.device).onReadConfiguration("screenId:" + this.screenId);
    }

    @Override // id.icapps.savera.activities.AbstractPreferenceFragment, androidx.fragment.app.Fragment
    public void onResume() {
        super.onResume();
        reload();
    }

    @Override // androidx.preference.PreferenceFragmentCompat, androidx.fragment.app.Fragment
    public void onDestroyView() {
        LocalBroadcastManager.getInstance(requireContext()).unregisterReceiver(this.mReceiver);
        super.onDestroyView();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static GarminRealtimeSettingsFragment newInstance(GBDevice device, int screenId) {
        GarminRealtimeSettingsFragment fragment = new GarminRealtimeSettingsFragment();
        fragment.setDevice(device);
        fragment.setScreenId(screenId);
        return fragment;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void refreshFromDevice() {
        this.screenDefinition = null;
        this.screenState = null;
        reload();
        GBApplication.deviceService(this.device).onReadConfiguration("screenId:" + this.screenId);
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    void reload() {
        final Preference pref;
        String str;
        String str2;
        GdiSettingsService.EntryState state;
        final GdiSettingsService.ScreenEntry entry;
        Map<Integer, GdiSettingsService.EntryState> stateById;
        final GarminRealtimeSettingsFragment garminRealtimeSettingsFragment;
        final GarminRealtimeSettingsFragment garminRealtimeSettingsFragment2 = this;
        boolean debug = GBApplication.getDevicePrefs(garminRealtimeSettingsFragment2.device).getBoolean(PREF_DEBUG, BuildConfig.DEBUG);
        final FragmentActivity activity = getActivity();
        if (activity == null) {
            LOG.error("Activity is null");
            return;
        }
        PreferenceScreen prefScreen = (PreferenceScreen) garminRealtimeSettingsFragment2.findPreference(GarminPreferences.PREF_GARMIN_REALTIME_SETTINGS);
        if (prefScreen == null) {
            LOG.error("Preference screen for {} is null", GarminPreferences.PREF_GARMIN_REALTIME_SETTINGS);
            activity.finish();
            return;
        }
        boolean z = false;
        if (garminRealtimeSettingsFragment2.screenDefinition != null && garminRealtimeSettingsFragment2.screenState != null) {
            prefScreen.removeAll();
            if (debug) {
                Preference pref2 = new PreferenceCategory(activity);
                pref2.setIconSpaceReserved(false);
                pref2.setTitle("Screen ID: " + garminRealtimeSettingsFragment2.screenId);
                pref2.setPersistent(false);
                pref2.setKey("rt_pref_header_" + garminRealtimeSettingsFragment2.screenId);
                prefScreen.addPreference(pref2);
            }
            if (garminRealtimeSettingsFragment2.screenDefinition.hasTitle()) {
                String title = garminRealtimeSettingsFragment2.screenDefinition.getTitle().getText();
                ((GarminRealtimeSettingsActivity) activity).setActionBarTitle(title);
            }
            Map<Integer, GdiSettingsService.EntryState> stateById2 = new HashMap<>();
            for (GdiSettingsService.EntryState state2 : garminRealtimeSettingsFragment2.screenState.getStateList()) {
                stateById2.put(Integer.valueOf(state2.getId()), state2);
            }
            Iterator<GdiSettingsService.ScreenEntry> it = garminRealtimeSettingsFragment2.screenDefinition.getEntryList().iterator();
            while (it.hasNext()) {
                final GdiSettingsService.ScreenEntry entry2 = it.next();
                final GdiSettingsService.EntryState state3 = stateById2.get(Integer.valueOf(entry2.getId()));
                boolean supported = true;
                String str3 = "_";
                String str4 = "rt_pref_";
                if (entry2.hasTarget()) {
                    switch (entry2.getTarget().getType()) {
                        case 0:
                        case 9:
                            pref = new Preference(activity);
                            pref.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: id.icapps.savera.devices.garmin.GarminRealtimeSettingsFragment$$ExternalSyntheticLambda5
                                @Override // androidx.preference.Preference.OnPreferenceClickListener
                                public final boolean onPreferenceClick(Preference preference) {
                                    return GarminRealtimeSettingsFragment.this.m654xfab0b8ab(entry2, activity, preference);
                                }
                            });
                            str = "rt_pref_";
                            str2 = "_";
                            state = state3;
                            entry = entry2;
                            stateById = stateById2;
                            garminRealtimeSettingsFragment = garminRealtimeSettingsFragment2;
                            break;
                        case 1:
                            pref = new ListPreference(activity);
                            final CharSequence[] entries = new String[entry2.getTarget().getOptions().getOptionList().size()];
                            int optionIndex = 0;
                            for (GdiSettingsService.TargetOptionEntry option : entry2.getTarget().getOptions().getOptionList()) {
                                entries[optionIndex] = option.getTitle().getText();
                                optionIndex++;
                            }
                            ListPreference listPreference = (ListPreference) pref;
                            listPreference.setEntries(entries);
                            listPreference.setEntryValues(entries);
                            listPreference.setValue(entries[((GdiSettingsService.EntryState) Objects.requireNonNull(state3)).getSummary().getValueList().getIndex()].toString());
                            listPreference.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: id.icapps.savera.devices.garmin.GarminRealtimeSettingsFragment$$ExternalSyntheticLambda9
                                @Override // androidx.preference.Preference.OnPreferenceChangeListener
                                public final boolean onPreferenceChange(Preference preference, Object obj) {
                                    return GarminRealtimeSettingsFragment.this.m655x7911bc8a(entries, pref, entry2, preference, obj);
                                }
                            });
                            str = "rt_pref_";
                            str2 = "_";
                            state = state3;
                            entry = entry2;
                            stateById = stateById2;
                            garminRealtimeSettingsFragment = garminRealtimeSettingsFragment2;
                            break;
                        case 2:
                        case 4:
                        case 8:
                        case 11:
                        default:
                            supported = false;
                            pref = new Preference(activity);
                            str = "rt_pref_";
                            str2 = "_";
                            state = state3;
                            entry = entry2;
                            stateById = stateById2;
                            garminRealtimeSettingsFragment = garminRealtimeSettingsFragment2;
                            break;
                        case 3:
                            pref = new XTimePreference(activity, null);
                            ((XTimePreference) pref).setValue(((GdiSettingsService.EntryState) Objects.requireNonNull(state3)).getSummary().getValueTime().getSeconds() / 3600, (((GdiSettingsService.EntryState) Objects.requireNonNull(state3)).getSummary().getValueTime().getSeconds() % 3600) / 60);
                            if (state3.getSummary().getValueTime().hasTimeFormat()) {
                                int timeFormat = state3.getSummary().getValueTime().getTimeFormat();
                                switch (timeFormat) {
                                    case 0:
                                        ((XTimePreference) pref).setFormat(XTimePreference.Format.FORMAT_12H);
                                        break;
                                    case 1:
                                        ((XTimePreference) pref).setFormat(XTimePreference.Format.FORMAT_24H);
                                        break;
                                }
                            }
                            pref.setSummary(state3.getSummary().getValueDate().getSubtitle().getText());
                            pref.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: id.icapps.savera.devices.garmin.GarminRealtimeSettingsFragment$$ExternalSyntheticLambda10
                                @Override // androidx.preference.Preference.OnPreferenceChangeListener
                                public final boolean onPreferenceChange(Preference preference, Object obj) {
                                    return GarminRealtimeSettingsFragment.this.m659xf772c069(pref, entry2, preference, obj);
                                }
                            });
                            str = "rt_pref_";
                            str2 = "_";
                            state = state3;
                            entry = entry2;
                            stateById = stateById2;
                            garminRealtimeSettingsFragment = garminRealtimeSettingsFragment2;
                            break;
                        case 5:
                            pref = new EditTextPreference(activity);
                            ((EditTextPreference) pref).setText(String.valueOf(state3.getSummary().getValueNumber().getValue()));
                            ((EditTextPreference) pref).setSummary(state3.getSummary().getValueNumber().getSubtitle().getText());
                            ((EditTextPreference) pref).setOnBindEditTextListener(new EditTextPreference.OnBindEditTextListener() { // from class: id.icapps.savera.devices.garmin.GarminRealtimeSettingsFragment$$ExternalSyntheticLambda11
                                @Override // androidx.preference.EditTextPreference.OnBindEditTextListener
                                public final void onBindEditText(EditText editText) {
                                    GarminRealtimeSettingsFragment.lambda$reload$3(GdiSettingsService.ScreenEntry.this, editText);
                                }
                            });
                            ((EditTextPreference) pref).setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: id.icapps.savera.devices.garmin.GarminRealtimeSettingsFragment$$ExternalSyntheticLambda12
                                @Override // androidx.preference.Preference.OnPreferenceChangeListener
                                public final boolean onPreferenceChange(Preference preference, Object obj) {
                                    return GarminRealtimeSettingsFragment.this.m660xf434c827(pref, entry2, preference, obj);
                                }
                            });
                            str = "rt_pref_";
                            str2 = "_";
                            state = state3;
                            entry = entry2;
                            stateById = stateById2;
                            garminRealtimeSettingsFragment = garminRealtimeSettingsFragment2;
                            break;
                        case 6:
                            switch (entry2.getTarget().getActivity()) {
                                case 2:
                                case 7:
                                case 8:
                                case 17:
                                case 29:
                                case 30:
                                    pref = new Preference(activity);
                                    pref.setVisible(debug);
                                    pref.setEnabled(z);
                                    str = "rt_pref_";
                                    str2 = "_";
                                    state = state3;
                                    entry = entry2;
                                    stateById = stateById2;
                                    garminRealtimeSettingsFragment = garminRealtimeSettingsFragment2;
                                    break;
                                default:
                                    supported = false;
                                    pref = new Preference(activity);
                                    str = "rt_pref_";
                                    str2 = "_";
                                    state = state3;
                                    entry = entry2;
                                    stateById = stateById2;
                                    garminRealtimeSettingsFragment = garminRealtimeSettingsFragment2;
                                    break;
                            }
                        case 7:
                            pref = new Preference(activity);
                            pref.setVisible(debug);
                            pref.setEnabled(z);
                            str = "rt_pref_";
                            str2 = "_";
                            state = state3;
                            entry = entry2;
                            stateById = stateById2;
                            garminRealtimeSettingsFragment = garminRealtimeSettingsFragment2;
                            break;
                        case 10:
                            pref = new XDatePreference(activity, null);
                            ((XDatePreference) pref).setValue(((GdiSettingsService.EntryState) Objects.requireNonNull(state3)).getSummary().getValueDate().getCurrentDate().getYear(), ((GdiSettingsService.EntryState) Objects.requireNonNull(state3)).getSummary().getValueDate().getCurrentDate().getMonth(), ((GdiSettingsService.EntryState) Objects.requireNonNull(state3)).getSummary().getValueDate().getCurrentDate().getDay());
                            if (state3.getSummary().getValueDate().hasMinDate()) {
                                Calendar calendar = GregorianCalendar.getInstance();
                                calendar.set(state3.getSummary().getValueDate().getMinDate().getYear(), state3.getSummary().getValueDate().getMinDate().getMonth() - 1, state3.getSummary().getValueDate().getMinDate().getDay());
                                ((XDatePreference) pref).setMinDate(calendar.getTimeInMillis());
                            }
                            if (state3.getSummary().getValueDate().hasMaxDate()) {
                                Calendar calendar2 = GregorianCalendar.getInstance();
                                calendar2.set(state3.getSummary().getValueDate().getMaxDate().getYear(), state3.getSummary().getValueDate().getMaxDate().getMonth() - 1, state3.getSummary().getValueDate().getMaxDate().getDay());
                                ((XDatePreference) pref).setMaxDate(calendar2.getTimeInMillis());
                            }
                            pref.setSummary(state3.getSummary().getValueDate().getSubtitle().getText());
                            pref.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: id.icapps.savera.devices.garmin.GarminRealtimeSettingsFragment$$ExternalSyntheticLambda13
                                @Override // androidx.preference.Preference.OnPreferenceChangeListener
                                public final boolean onPreferenceChange(Preference preference, Object obj) {
                                    return GarminRealtimeSettingsFragment.this.m661x7295cc06(pref, entry2, preference, obj);
                                }
                            });
                            str = "rt_pref_";
                            str2 = "_";
                            state = state3;
                            entry = entry2;
                            stateById = stateById2;
                            garminRealtimeSettingsFragment = garminRealtimeSettingsFragment2;
                            break;
                        case 12:
                            pref = new Preference(activity);
                            pref.setVisible(debug);
                            pref.setEnabled(z);
                            str = "rt_pref_";
                            str2 = "_";
                            state = state3;
                            entry = entry2;
                            stateById = stateById2;
                            garminRealtimeSettingsFragment = garminRealtimeSettingsFragment2;
                            break;
                        case 13:
                            pref = new EditTextPreference(activity);
                            ((EditTextPreference) pref).setText(String.valueOf(state3.getSummary().getValueHeight().getValue()));
                            ((EditTextPreference) pref).setSummary(state3.getSummary().getValueHeight().getSubtitle().getText());
                            if (state3.getSummary().getValueHeight().getUnit() == 0) {
                                ((EditTextPreference) pref).setDialogTitle(R.string.activity_prefs_height_cm);
                                ((EditTextPreference) pref).setTitle(R.string.activity_prefs_height_cm);
                            } else {
                                ((EditTextPreference) pref).setDialogTitle(R.string.activity_prefs_height_inches);
                                ((EditTextPreference) pref).setTitle(R.string.activity_prefs_height_inches);
                            }
                            ((EditTextPreference) pref).setOnBindEditTextListener(new EditTextPreference.OnBindEditTextListener() { // from class: id.icapps.savera.devices.garmin.GarminRealtimeSettingsFragment$$ExternalSyntheticLambda1
                                @Override // androidx.preference.EditTextPreference.OnBindEditTextListener
                                public final void onBindEditText(EditText editText) {
                                    GarminRealtimeSettingsFragment.lambda$reload$6(editText);
                                }
                            });
                            ((EditTextPreference) pref).setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: id.icapps.savera.devices.garmin.GarminRealtimeSettingsFragment$$ExternalSyntheticLambda2
                                @Override // androidx.preference.Preference.OnPreferenceChangeListener
                                public final boolean onPreferenceChange(Preference preference, Object obj) {
                                    return GarminRealtimeSettingsFragment.this.m662x6f57d3c4(pref, entry2, state3, preference, obj);
                                }
                            });
                            str = "rt_pref_";
                            str2 = "_";
                            state = state3;
                            entry = entry2;
                            stateById = stateById2;
                            garminRealtimeSettingsFragment = garminRealtimeSettingsFragment2;
                            break;
                    }
                } else {
                    switch (entry2.getType()) {
                        case 0:
                            str = "rt_pref_";
                            str2 = "_";
                            state = state3;
                            entry = entry2;
                            stateById = stateById2;
                            garminRealtimeSettingsFragment = garminRealtimeSettingsFragment2;
                            pref = new Preference(activity);
                            pref.setSummary(entry.getTitle().getText());
                            break;
                        case 1:
                            str = "rt_pref_";
                            str2 = "_";
                            state = state3;
                            entry = entry2;
                            stateById = stateById2;
                            garminRealtimeSettingsFragment = garminRealtimeSettingsFragment2;
                            pref = new PreferenceCategory(activity);
                            break;
                        case 2:
                            str = "rt_pref_";
                            str2 = "_";
                            state = state3;
                            entry = entry2;
                            stateById = stateById2;
                            garminRealtimeSettingsFragment = garminRealtimeSettingsFragment2;
                            pref = new PreferenceCategory(activity);
                            pref.setTitle("");
                            break;
                        case 3:
                            str = "rt_pref_";
                            str2 = "_";
                            state = state3;
                            entry = entry2;
                            stateById = stateById2;
                            garminRealtimeSettingsFragment = garminRealtimeSettingsFragment2;
                            pref = new SwitchPreferenceCompat(activity);
                            pref.setLayoutResource(R.layout.preference_checkbox);
                            ((SwitchPreferenceCompat) pref).setChecked(((GdiSettingsService.EntryState) Objects.requireNonNull(state)).getSwitch().getEnabled());
                            ((SwitchPreferenceCompat) pref).setSummary(((GdiSettingsService.EntryState) Objects.requireNonNull(state)).getSwitch().getTitle().getText());
                            pref.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: id.icapps.savera.devices.garmin.GarminRealtimeSettingsFragment$$ExternalSyntheticLambda3
                                @Override // androidx.preference.Preference.OnPreferenceChangeListener
                                public final boolean onPreferenceChange(Preference preference, Object obj) {
                                    return GarminRealtimeSettingsFragment.this.m663xedb8d7a3(pref, entry, preference, obj);
                                }
                            });
                            break;
                        case 4:
                        case 5:
                            str = "rt_pref_";
                            str2 = "_";
                            state = state3;
                            entry = entry2;
                            stateById = stateById2;
                            garminRealtimeSettingsFragment = garminRealtimeSettingsFragment2;
                            pref = new Preference(activity);
                            break;
                        case 6:
                        case 12:
                        case 14:
                        case 17:
                        case 19:
                        case 20:
                        case 21:
                        case 22:
                        case 23:
                        default:
                            str = "rt_pref_";
                            str2 = "_";
                            state = state3;
                            entry = entry2;
                            stateById = stateById2;
                            garminRealtimeSettingsFragment = garminRealtimeSettingsFragment2;
                            supported = false;
                            pref = new Preference(activity);
                            break;
                        case 7:
                        case 18:
                            str = "rt_pref_";
                            str2 = "_";
                            state = state3;
                            entry = entry2;
                            stateById = stateById2;
                            pref = new Preference(activity);
                            garminRealtimeSettingsFragment = this;
                            pref.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: id.icapps.savera.devices.garmin.GarminRealtimeSettingsFragment$$ExternalSyntheticLambda4
                                @Override // androidx.preference.Preference.OnPreferenceClickListener
                                public final boolean onPreferenceClick(Preference preference) {
                                    return GarminRealtimeSettingsFragment.this.m664x6c19db82(pref, entry, preference);
                                }
                            });
                            break;
                        case 8:
                        case 9:
                        case 10:
                        case 11:
                        case 13:
                        case 24:
                            str = "rt_pref_";
                            str2 = "_";
                            state = state3;
                            entry = entry2;
                            stateById = stateById2;
                            pref = new Preference(activity);
                            pref.setVisible(debug);
                            pref.setEnabled(false);
                            garminRealtimeSettingsFragment = this;
                            break;
                        case 15:
                            String moveUpStr = activity.getString(R.string.widget_move_up);
                            String moveDownStr = activity.getString(R.string.widget_move_down);
                            String deleteStr = activity.getString(R.string.appmananger_app_delete);
                            int i = 0;
                            while (i < entry2.getSortOptions().getEntriesCount()) {
                                final GdiSettingsService.SortEntry sortEntry = entry2.getSortOptions().getEntries(i);
                                final List<String> sortableOptions = new ArrayList<>(3);
                                if (i > 0) {
                                    sortableOptions.add(moveUpStr);
                                }
                                if (i < entry2.getSortOptions().getEntriesCount() - 1) {
                                    sortableOptions.add(moveDownStr);
                                }
                                sortableOptions.add(deleteStr);
                                final ArrayAdapter<String> sortOptionsAdapter = new ArrayAdapter<>(activity, android.R.layout.simple_list_item_1, sortableOptions);
                                final int iFinal = i;
                                int i2 = i;
                                final Preference sortPref = new Preference(activity);
                                final String deleteStr2 = deleteStr;
                                String deleteStr3 = sortEntry.getTitle().getText();
                                sortPref.setTitle(deleteStr3);
                                sortPref.setPersistent(false);
                                sortPref.setIconSpaceReserved(false);
                                final String moveDownStr2 = moveDownStr;
                                sortPref.setKey(str4 + garminRealtimeSettingsFragment2.screenId + str3 + entry2.getId() + "__" + sortEntry.getId());
                                GdiSettingsService.EntryState state4 = state3;
                                final String str5 = moveUpStr;
                                sortPref.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: id.icapps.savera.devices.garmin.GarminRealtimeSettingsFragment$$ExternalSyntheticLambda6
                                    @Override // androidx.preference.Preference.OnPreferenceClickListener
                                    public final boolean onPreferenceClick(Preference preference) {
                                        return GarminRealtimeSettingsFragment.this.m657x3fdf12df(activity, sortPref, sortOptionsAdapter, sortableOptions, str5, moveDownStr2, sortEntry, iFinal, deleteStr2, preference);
                                    }
                                });
                                prefScreen.addPreference(sortPref);
                                i = i2 + 1;
                                garminRealtimeSettingsFragment2 = this;
                                entry2 = entry2;
                                moveUpStr = moveUpStr;
                                moveDownStr = moveDownStr2;
                                deleteStr = deleteStr2;
                                str4 = str4;
                                str3 = str3;
                                state3 = state4;
                                stateById2 = stateById2;
                            }
                            z = false;
                            garminRealtimeSettingsFragment2 = this;
                            continue;
                        case 16:
                            pref = new EditTextPreference(activity);
                            ((EditTextPreference) pref).setOnBindEditTextListener(new EditTextPreference.OnBindEditTextListener() { // from class: id.icapps.savera.devices.garmin.GarminRealtimeSettingsFragment$$ExternalSyntheticLambda7
                                @Override // androidx.preference.EditTextPreference.OnBindEditTextListener
                                public final void onBindEditText(EditText editText) {
                                    GarminRealtimeSettingsFragment.lambda$reload$12(GdiSettingsService.ScreenEntry.this, editText);
                                }
                            });
                            ((EditTextPreference) pref).setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: id.icapps.savera.devices.garmin.GarminRealtimeSettingsFragment$$ExternalSyntheticLambda8
                                @Override // androidx.preference.Preference.OnPreferenceChangeListener
                                public final boolean onPreferenceChange(Preference preference, Object obj) {
                                    return GarminRealtimeSettingsFragment.this.m658x3ca11a9d(pref, entry2, preference, obj);
                                }
                            });
                            str = "rt_pref_";
                            str2 = "_";
                            state = state3;
                            entry = entry2;
                            stateById = stateById2;
                            garminRealtimeSettingsFragment = garminRealtimeSettingsFragment2;
                            break;
                    }
                }
                if (StringUtils.isNullOrEmpty(pref.getTitle()) && entry.getType() != 0 && entry.getType() != 2) {
                    pref.setTitle(!StringUtils.isEmpty(entry.getTitle().getText()) ? entry.getTitle().getText() : activity.getString(R.string.unknown));
                    if (pref instanceof DialogPreference) {
                        ((DialogPreference) pref).setDialogTitle(pref.getTitle());
                    }
                }
                int icon = garminRealtimeSettingsFragment.getIcon(entry);
                if (icon != 0) {
                    pref.setIcon(icon);
                } else {
                    pref.setIconSpaceReserved(false);
                }
                if (state != null && !StringUtils.isEmpty(state.getSummary().getTitle().getText())) {
                    pref.setSummary(state.getSummary().getTitle().getText());
                }
                if (state != null && state.hasState()) {
                    switch (state.getState()) {
                        case 1:
                            pref.setVisible(false);
                            break;
                        case 2:
                            pref.setEnabled(false);
                            break;
                        default:
                            LOG.warn("Unknown state value {}", Integer.valueOf(state.getState()));
                            break;
                    }
                }
                if (!supported) {
                    pref.setEnabled(false);
                    if (StringUtils.isNullOrEmpty(pref.getSummary())) {
                        pref.setSummary(R.string.unsupported);
                    } else {
                        pref.setSummary(activity.getString(R.string.menuitem_unsupported, new Object[]{pref.getSummary()}));
                    }
                }
                if (debug) {
                    StringBuilder sb = new StringBuilder();
                    if (pref.getSummary() != null && pref.getSummary().length() != 0) {
                        sb.append(pref.getSummary()).append(org.apache.commons.lang3.StringUtils.LF);
                    }
                    sb.append("id=").append(entry.getId());
                    sb.append(", type=").append(entry.getType());
                    if (icon == 0 && entry.hasIcon()) {
                        sb.append(", icon=").append(entry.getIcon());
                    }
                    if (entry.hasTarget()) {
                        sb.append(", targetType=").append(entry.getTarget().getType());
                        if (entry.getTarget().hasActivity()) {
                            sb.append(", targetActivity=").append(entry.getTarget().getActivity());
                        }
                    }
                    pref.setSummary(sb.toString());
                }
                pref.setPersistent(false);
                pref.setKey(str + garminRealtimeSettingsFragment.screenId + str2 + entry.getId());
                prefScreen.addPreference(pref);
                garminRealtimeSettingsFragment2 = garminRealtimeSettingsFragment;
                stateById2 = stateById;
                z = false;
            }
            boolean previousWasVisible = false;
            PreferenceCategory lastSeenCategory = null;
            for (int i3 = prefScreen.getPreferenceCount() - 1; i3 >= 0; i3--) {
                Preference pref3 = prefScreen.getPreference(i3);
                if (pref3 instanceof PreferenceCategory) {
                    lastSeenCategory = (PreferenceCategory) pref3;
                    if (!previousWasVisible) {
                        lastSeenCategory.setVisible(false);
                    }
                    previousWasVisible = false;
                } else {
                    previousWasVisible |= pref3.isVisible();
                }
            }
            if (!previousWasVisible && lastSeenCategory != null) {
                lastSeenCategory.setVisible(false);
                return;
            }
            return;
        }
        ((GarminRealtimeSettingsActivity) activity).setActionBarTitle(activity.getString(R.string.loading));
        for (int i4 = 0; i4 < prefScreen.getPreferenceCount(); i4++) {
            prefScreen.getPreference(i4).setEnabled(false);
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$reload$0$id-icapps-savera-devices-garmin-GarminRealtimeSettingsFragment, reason: not valid java name */
    public /* synthetic */ boolean m654xfab0b8ab(GdiSettingsService.ScreenEntry entry, FragmentActivity activity, Preference preference) {
        Intent newIntent = new Intent(requireContext(), (Class<?>) GarminRealtimeSettingsActivity.class);
        newIntent.putExtra(GBDevice.EXTRA_DEVICE, this.device);
        newIntent.putExtra("screenId", entry.getTarget().getSubscreen());
        activity.startActivityForResult(newIntent, 0);
        return true;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$reload$1$id-icapps-savera-devices-garmin-GarminRealtimeSettingsFragment, reason: not valid java name */
    public /* synthetic */ boolean m655x7911bc8a(CharSequence[] entries, Preference pref, GdiSettingsService.ScreenEntry entry, Preference preference, Object newValue) {
        int newValueIdx = -1;
        int i = 0;
        while (true) {
            if (i >= entries.length) {
                break;
            }
            if (!entries[i].equals(newValue.toString())) {
                i++;
            } else {
                newValueIdx = i;
                break;
            }
        }
        if (newValueIdx < 0) {
            LOG.error("Failed to find index for {}", newValue);
            return false;
        }
        pref.setEnabled(false);
        sendChangeRequest(GdiSettingsService.ChangeRequest.newBuilder().setScreenId(this.screenId).setEntryId(entry.getId()).setOption(GdiSettingsService.ChangeRequest.Option.newBuilder().setIndex(newValueIdx)));
        return true;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$reload$2$id-icapps-savera-devices-garmin-GarminRealtimeSettingsFragment, reason: not valid java name */
    public /* synthetic */ boolean m659xf772c069(Preference pref, GdiSettingsService.ScreenEntry entry, Preference preference, Object newValue) {
        String[] pieces = newValue.toString().split(":");
        int hour = Integer.parseInt(pieces[0]);
        int minute = Integer.parseInt(pieces[1]);
        pref.setEnabled(false);
        sendChangeRequest(GdiSettingsService.ChangeRequest.newBuilder().setScreenId(this.screenId).setEntryId(entry.getId()).setTime(GdiSettingsService.ChangeRequest.Time.newBuilder().setSeconds((hour * 3600) + (minute * 60))));
        return true;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ void lambda$reload$3(GdiSettingsService.ScreenEntry entry, EditText p) {
        p.setInputType(2);
        int minValue = Integer.MIN_VALUE;
        int maxValue = Integer.MAX_VALUE;
        if (entry.getTarget().getNumberPicker().hasMin()) {
            minValue = entry.getTarget().getNumberPicker().getMin();
        }
        if (entry.getTarget().getNumberPicker().hasMax()) {
            maxValue = entry.getTarget().getNumberPicker().getMax();
        }
        p.addTextChangedListener(new MinMaxTextWatcher(p, minValue, maxValue));
        p.setSelection(p.getText().length());
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$reload$4$id-icapps-savera-devices-garmin-GarminRealtimeSettingsFragment, reason: not valid java name */
    public /* synthetic */ boolean m660xf434c827(Preference pref, GdiSettingsService.ScreenEntry entry, Preference preference, Object newValue) {
        int newValueInt = Integer.parseInt(newValue.toString());
        pref.setEnabled(false);
        sendChangeRequest(GdiSettingsService.ChangeRequest.newBuilder().setScreenId(this.screenId).setEntryId(entry.getId()).setNumber(GdiSettingsService.ChangeRequest.Number.newBuilder().setValue(newValueInt)));
        return true;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$reload$5$id-icapps-savera-devices-garmin-GarminRealtimeSettingsFragment, reason: not valid java name */
    public /* synthetic */ boolean m661x7295cc06(Preference pref, GdiSettingsService.ScreenEntry entry, Preference preference, Object newValue) {
        String[] pieces = newValue.toString().split("-");
        int year = Integer.parseInt(pieces[0]);
        int month = Integer.parseInt(pieces[1]);
        int day = Integer.parseInt(pieces[2]);
        pref.setEnabled(false);
        sendChangeRequest(GdiSettingsService.ChangeRequest.newBuilder().setScreenId(this.screenId).setEntryId(entry.getId()).setNewDate(GdiSettingsService.ChangeRequest.NewDate.newBuilder().setValue(GdiSettingsService.Date.newBuilder().setYear(year).setMonth(month).setDay(day))));
        return true;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ void lambda$reload$6(EditText p) {
        p.setInputType(2);
        p.addTextChangedListener(new MinMaxTextWatcher(p, 0, 300));
        p.setSelection(p.getText().length());
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$reload$7$id-icapps-savera-devices-garmin-GarminRealtimeSettingsFragment, reason: not valid java name */
    public /* synthetic */ boolean m662x6f57d3c4(Preference pref, GdiSettingsService.ScreenEntry entry, GdiSettingsService.EntryState state, Preference preference, Object newValue) {
        int newValueInt = Integer.parseInt(newValue.toString());
        pref.setEnabled(false);
        sendChangeRequest(GdiSettingsService.ChangeRequest.newBuilder().setScreenId(this.screenId).setEntryId(entry.getId()).setHeight(GdiSettingsService.ChangeRequest.Height.newBuilder().setValue(newValueInt).setUnit(state.getSummary().getValueHeight().getUnit())));
        return true;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$reload$8$id-icapps-savera-devices-garmin-GarminRealtimeSettingsFragment, reason: not valid java name */
    public /* synthetic */ boolean m663xedb8d7a3(Preference pref, GdiSettingsService.ScreenEntry entry, Preference preference, Object newValue) {
        pref.setEnabled(false);
        sendChangeRequest(GdiSettingsService.ChangeRequest.newBuilder().setScreenId(this.screenId).setEntryId(entry.getId()).setSwitch(GdiSettingsService.ChangeRequest.Switch.newBuilder().setValue(((Boolean) newValue).booleanValue())));
        return true;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$reload$9$id-icapps-savera-devices-garmin-GarminRealtimeSettingsFragment, reason: not valid java name */
    public /* synthetic */ boolean m664x6c19db82(Preference pref, GdiSettingsService.ScreenEntry entry, Preference preference) {
        pref.setEnabled(false);
        sendChangeRequest(GdiSettingsService.ChangeRequest.newBuilder().setScreenId(this.screenId).setEntryId(entry.getId()));
        return true;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$reload$11$id-icapps-savera-devices-garmin-GarminRealtimeSettingsFragment, reason: not valid java name */
    public /* synthetic */ boolean m657x3fdf12df(FragmentActivity activity, final Preference sortPref, ArrayAdapter sortOptionsAdapter, final List sortableOptions, final String moveUpStr, final String moveDownStr, final GdiSettingsService.SortEntry sortEntry, final int iFinal, final String deleteStr, Preference preference) {
        new MaterialAlertDialogBuilder(activity).setTitle(sortPref.getTitle()).setAdapter((ListAdapter) sortOptionsAdapter, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.devices.garmin.GarminRealtimeSettingsFragment$$ExternalSyntheticLambda0
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                GarminRealtimeSettingsFragment.this.m656xc17e0f00(sortableOptions, moveUpStr, moveDownStr, sortPref, sortEntry, iFinal, deleteStr, dialogInterface, i);
            }
        }).setNegativeButton(android.R.string.cancel, (DialogInterface.OnClickListener) null).create().show();
        return true;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$reload$10$id-icapps-savera-devices-garmin-GarminRealtimeSettingsFragment, reason: not valid java name */
    public /* synthetic */ void m656xc17e0f00(List sortableOptions, String moveUpStr, String moveDownStr, Preference sortPref, GdiSettingsService.SortEntry sortEntry, int iFinal, String deleteStr, DialogInterface dialogInterface, int j) {
        String option = (String) sortableOptions.get(j);
        int moveOffset = 0;
        if (option.equals(moveUpStr)) {
            moveOffset = -1;
        } else if (option.equals(moveDownStr)) {
            moveOffset = 1;
        }
        if (moveOffset != 0) {
            sortPref.setEnabled(false);
            sendChangeRequest(GdiSettingsService.ChangeRequest.newBuilder().setScreenId(this.screenId).setEntryId(sortEntry.getId()).setPosition(GdiSettingsService.ChangeRequest.Position.newBuilder().setIndex(iFinal + moveOffset)));
        } else if (option.equals(deleteStr)) {
            sortPref.setEnabled(false);
            sendChangeRequest(GdiSettingsService.ChangeRequest.newBuilder().setScreenId(this.screenId).setEntryId(sortEntry.getId()).setPosition(GdiSettingsService.ChangeRequest.Position.newBuilder().setDelete(true)));
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ void lambda$reload$12(GdiSettingsService.ScreenEntry entry, EditText p) {
        if (entry.getTextOption().hasLimits() && entry.getTextOption().getLimits().hasMaxLength()) {
            p.setFilters(new InputFilter[]{new InputFilter.LengthFilter(entry.getTextOption().getLimits().getMaxLength())});
        }
        p.setSelection(p.getText().length());
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$reload$13$id-icapps-savera-devices-garmin-GarminRealtimeSettingsFragment, reason: not valid java name */
    public /* synthetic */ boolean m658x3ca11a9d(Preference pref, GdiSettingsService.ScreenEntry entry, Preference preference, Object newValue) {
        if (StringUtils.isNullOrEmpty(newValue.toString())) {
            return true;
        }
        pref.setEnabled(false);
        sendChangeRequest(GdiSettingsService.ChangeRequest.newBuilder().setScreenId(this.screenId).setEntryId(entry.getId()).setText(GdiSettingsService.ChangeRequest.Text.newBuilder().setValue(newValue.toString())));
        return true;
    }

    private int getIcon(GdiSettingsService.ScreenEntry entry) {
        if (entry.hasIcon()) {
            switch (entry.getIcon()) {
                case 1:
                    return R.drawable.ic_activity_unknown_small;
                case 2:
                    return R.drawable.ic_widgets;
                case 3:
                    return R.drawable.ic_menu;
                case 4:
                    return R.drawable.ic_access_time;
                case 5:
                case 46:
                    return R.drawable.ic_sensor_calibration;
                case 6:
                    return R.drawable.ic_map;
                case 7:
                    return R.drawable.ic_music_note;
                case 11:
                    return R.drawable.ic_bluetooth_searching;
                case 13:
                case 60:
                    return R.drawable.ic_volume_up;
                case 14:
                    return R.drawable.ic_person;
                case 15:
                    return R.drawable.ic_emergency;
                case 16:
                    return R.drawable.ic_activity_unknown_small;
                case 17:
                    return R.drawable.ic_navigation;
                case 18:
                    return R.drawable.ic_battery;
                case 19:
                    return R.drawable.ic_settings;
                case 20:
                    return 0;
                case 21:
                    return R.drawable.ic_reply;
                case 26:
                    return R.drawable.ic_paint;
                case 27:
                    return R.drawable.ic_notifications;
                case 30:
                    return R.drawable.ic_heartrate;
                case 33:
                    return R.drawable.ic_add_gray;
                case 38:
                    return R.drawable.ic_access_alarms;
                case 39:
                    return R.drawable.ic_shortcut;
                case 44:
                    return R.drawable.ic_health;
                case 47:
                    return R.drawable.ic_bluetooth_searching;
                case 61:
                    return R.drawable.ic_wb_sunny;
                case 62:
                    return R.drawable.ic_focus;
            }
        }
        return 0;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void toggleDebug() {
        Prefs prefs = GBApplication.getDevicePrefs(this.device);
        prefs.getPreferences().edit().putBoolean(PREF_DEBUG, !prefs.getBoolean(PREF_DEBUG, BuildConfig.DEBUG)).apply();
        reload();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void shareDebug() {
        Intent intent = new Intent("android.intent.action.SEND");
        intent.setType("text/plain");
        StringBuilder sb = new StringBuilder();
        sb.append("screenId: ").append(this.screenId);
        sb.append(org.apache.commons.lang3.StringUtils.LF);
        sb.append("settingsScreen: ");
        if (this.screenDefinition != null) {
            sb.append(GB.hexdump(this.screenDefinition.toByteArray()));
        } else {
            sb.append(BuildConfig.GIT_HASH_SHORT);
        }
        sb.append(org.apache.commons.lang3.StringUtils.LF);
        sb.append("settingsState: ");
        if (this.screenState != null) {
            sb.append(GB.hexdump(this.screenState.toByteArray()));
        } else {
            sb.append(BuildConfig.GIT_HASH_SHORT);
        }
        sb.append(org.apache.commons.lang3.StringUtils.LF);
        intent.putExtra("android.intent.extra.SUBJECT", "Garmin Settings Screen " + this.screenId);
        intent.putExtra("android.intent.extra.TEXT", sb.toString());
        try {
            startActivity(Intent.createChooser(intent, "Share debug info"));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(requireContext(), "Failed to share text", 1).show();
        }
    }

    private void sendChangeRequest(GdiSettingsService.ChangeRequest.Builder changeRequest) {
        this.screenDefinition = null;
        this.screenState = null;
        GdiSmartProto.Smart smart = GdiSmartProto.Smart.newBuilder().setSettingsService(GdiSettingsService.SettingsService.newBuilder().setChangeRequest(changeRequest)).build();
        GBApplication.deviceService(this.device).onSendConfiguration("protobuf:" + GB.hexdump(smart.toByteArray()));
    }
}
