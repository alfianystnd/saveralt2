package id.icapps.savera.activities.devicesettings;

import android.content.Intent;
import android.media.AudioManager;
import android.os.Bundle;
import android.widget.EditText;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.preference.EditTextPreference;
import androidx.preference.ListPreference;
import androidx.preference.Preference;
import androidx.preference.PreferenceCategory;
import androidx.preference.PreferenceScreen;
import androidx.preference.SwitchPreferenceCompat;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.AbstractPreferenceFragment;
import id.icapps.savera.activities.CalBlacklistActivity;
import id.icapps.savera.activities.ConfigureContacts;
import id.icapps.savera.activities.ConfigureWorldClocks;
import id.icapps.savera.activities.app_specific_notifications.AppSpecificNotificationSettingsActivity;
import id.icapps.savera.activities.devicesettings.DeviceSettingsActivity;
import id.icapps.savera.activities.loyaltycards.LoyaltyCardsSettingsActivity;
import id.icapps.savera.activities.loyaltycards.LoyaltyCardsSettingsConst;
import id.icapps.savera.activities.widgets.WidgetScreensListActivity;
import id.icapps.savera.capabilities.HeartRateCapability;
import id.icapps.savera.capabilities.password.PasswordCapabilityImpl;
import id.icapps.savera.devices.DeviceCoordinator;
import id.icapps.savera.devices.DeviceManager;
import id.icapps.savera.devices.hplus.HPlusConstants;
import id.icapps.savera.devices.huami.HuamiConst;
import id.icapps.savera.devices.miband.MiBandConst;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.BatteryConfig;
import id.icapps.savera.model.CannedMessagesSpec;
import id.icapps.savera.util.Prefs;
import id.icapps.savera.util.preferences.GBSimpleSummaryProvider;
import id.icapps.savera.util.preferences.MinMaxTextWatcher;
import id.icapps.savera.util.preferences.PreferenceCategoryMultiline;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import org.apache.commons.lang3.ArrayUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.util.Objects;

/* loaded from: classes7.dex */
public class DeviceSpecificSettingsFragment extends AbstractPreferenceFragment implements DeviceSpecificSettingsHandler {
    static final String FRAGMENT_TAG = "DEVICE_SPECIFIC_SETTINGS_FRAGMENT";
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) DeviceSpecificSettingsFragment.class);
    private GBDevice device;
    private DeviceSpecificSettingsCustomizer deviceSpecificSettingsCustomizer;

    private void setSettingsFileSuffix(String settingsFileSuffix) {
        Bundle args = new Bundle();
        args.putString("settingsFileSuffix", settingsFileSuffix);
        setArguments(args);
    }

    private void setDeviceSpecificSettings(DeviceSpecificSettings deviceSpecificSettings) {
        Bundle args = getArguments() != null ? getArguments() : new Bundle();
        args.putParcelable("deviceSpecificSettings", deviceSpecificSettings);
        setArguments(args);
    }

    private void setDeviceSpecificSettingsCustomizer(DeviceSpecificSettingsCustomizer customizer) {
        Bundle args = getArguments() != null ? getArguments() : new Bundle();
        args.putParcelable("deviceSpecificSettingsCustomizer", customizer);
        setArguments(args);
    }

    private void setDevice(GBDevice device) {
        Bundle args = getArguments() != null ? getArguments() : new Bundle();
        args.putParcelable(GBDevice.EXTRA_DEVICE, device);
        setArguments(args);
    }

    @Override // androidx.preference.PreferenceFragmentCompat
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        Bundle arguments = getArguments();
        if (arguments == null) {
            return;
        }
        String settingsFileSuffix = arguments.getString("settingsFileSuffix", null);
        DeviceSpecificSettings deviceSpecificSettings = (DeviceSpecificSettings) arguments.getParcelable("deviceSpecificSettings");
        this.deviceSpecificSettingsCustomizer = (DeviceSpecificSettingsCustomizer) arguments.getParcelable("deviceSpecificSettingsCustomizer");
        this.device = (GBDevice) arguments.getParcelable(GBDevice.EXTRA_DEVICE);
        if (settingsFileSuffix == null || deviceSpecificSettings == null) {
            return;
        }
        getPreferenceManager().setSharedPreferencesName("devicesettings_" + settingsFileSuffix);
        LOG.debug("onCreatePreferences: {}", rootKey);
        if (rootKey == null) {
            boolean first = true;
            Iterator<Integer> it = deviceSpecificSettings.getRootScreens().iterator();
            while (it.hasNext()) {
                int setting = it.next().intValue();
                if (first) {
                    setPreferencesFromResource(setting, null);
                    first = false;
                } else {
                    addPreferencesFromResource(setting);
                }
            }
        } else {
            List<Integer> screenSettings = deviceSpecificSettings.getScreen(rootKey);
            if (screenSettings != null) {
                boolean first2 = true;
                Iterator<Integer> it2 = screenSettings.iterator();
                while (it2.hasNext()) {
                    int setting2 = it2.next().intValue();
                    if (first2) {
                        setPreferencesFromResource(setting2, rootKey);
                        first2 = false;
                        addDynamicSettings(rootKey);
                    } else {
                        addPreferencesFromResource(setting2);
                    }
                }
            } else {
                List<Integer> allScreens = deviceSpecificSettings.getAllScreens();
                Iterator<Integer> it3 = allScreens.iterator();
                while (it3.hasNext()) {
                    try {
                        setPreferencesFromResource(it3.next().intValue(), rootKey);
                        break;
                    } catch (Exception e) {
                    }
                }
            }
        }
        for (DeviceSpecificSettingsScreen value : DeviceSpecificSettingsScreen.values()) {
            final PreferenceScreen prefScreen = (PreferenceScreen) findPreference(value.getKey());
            if (prefScreen != null) {
                prefScreen.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsFragment$$ExternalSyntheticLambda3
                    @Override // androidx.preference.Preference.OnPreferenceClickListener
                    public final boolean onPreferenceClick(Preference preference) {
                        return DeviceSpecificSettingsFragment.this.m525xf7e6bd29(prefScreen, preference);
                    }
                });
            }
        }
        setChangeListener(rootKey);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreatePreferences$0$id-icapps-savera-activities-devicesettings-DeviceSpecificSettingsFragment */
    public /* synthetic */ boolean m525xf7e6bd29(PreferenceScreen prefScreen, Preference p) {
        onNavigateToScreen(prefScreen);
        return true;
    }

    private void addDynamicSettings(String rootKey) {
        if (rootKey.equals(DeviceSpecificSettingsScreen.BATTERY.getKey())) {
            addBatterySettings();
        }
    }

    private void addBatterySettings() {
        DeviceCoordinator coordinator = this.device.getDeviceCoordinator();
        PreferenceScreen batteryScreen = getPreferenceScreen();
        if (batteryScreen == null) {
            return;
        }
        BatteryConfig[] batteryConfigs = coordinator.getBatteryConfig(this.device);
        int length = batteryConfigs.length;
        int i = 0;
        while (i < length) {
            BatteryConfig batteryConfig = batteryConfigs[i];
            if (batteryConfigs.length > 1 || coordinator.addBatteryPollingSettings()) {
                Preference prefHeader = new PreferenceCategory(requireContext());
                prefHeader.setKey("pref_battery_header_" + batteryConfig.getBatteryIndex());
                prefHeader.setIconSpaceReserved(false);
                if (batteryConfig.getBatteryLabel() != -1) {
                    prefHeader.setTitle(batteryConfig.getBatteryLabel());
                } else {
                    prefHeader.setTitle(requireContext().getString(C1661R.string.battery_i, Integer.valueOf(batteryConfig.getBatteryIndex())));
                }
                batteryScreen.addPreference(prefHeader);
            }
            SwitchPreferenceCompat showInNotification = new SwitchPreferenceCompat(requireContext());
            showInNotification.setLayoutResource(C1661R.layout.preference_checkbox);
            showInNotification.setKey(DeviceSettingsPreferenceConst.PREF_BATTERY_SHOW_IN_NOTIFICATION + batteryConfig.getBatteryIndex());
            showInNotification.setTitle(C1661R.string.show_in_notification);
            showInNotification.setIconSpaceReserved(false);
            showInNotification.setDefaultValue(true);
            batteryScreen.addPreference(showInNotification);
            SwitchPreferenceCompat notifyLowEnabled = new SwitchPreferenceCompat(requireContext());
            notifyLowEnabled.setLayoutResource(C1661R.layout.preference_checkbox);
            notifyLowEnabled.setKey(DeviceSettingsPreferenceConst.PREF_BATTERY_NOTIFY_LOW_ENABLED + batteryConfig.getBatteryIndex());
            notifyLowEnabled.setTitle(C1661R.string.battery_low_notify_enabled);
            notifyLowEnabled.setDefaultValue(true);
            notifyLowEnabled.setIconSpaceReserved(false);
            batteryScreen.addPreference(notifyLowEnabled);
            EditTextPreference notifyLowThreshold = new EditTextPreference(requireContext());
            notifyLowThreshold.setKey(DeviceSettingsPreferenceConst.PREF_BATTERY_NOTIFY_LOW_THRESHOLD + batteryConfig.getBatteryIndex());
            notifyLowThreshold.setTitle(C1661R.string.battery_low_threshold);
            notifyLowThreshold.setDialogTitle(C1661R.string.battery_low_threshold);
            notifyLowThreshold.setIconSpaceReserved(false);
            notifyLowThreshold.setOnBindEditTextListener(new EditTextPreference.OnBindEditTextListener() { // from class: id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsFragment$$ExternalSyntheticLambda0
                @Override // androidx.preference.EditTextPreference.OnBindEditTextListener
                public final void onBindEditText(EditText editText) {
                    DeviceSpecificSettingsFragment.lambda$addBatterySettings$1(editText);
                }
            });
            BatteryConfig[] batteryConfigs2 = batteryConfigs;
            notifyLowThreshold.setSummaryProvider(new GBSimpleSummaryProvider(requireContext().getString(C1661R.string.default_percentage, Integer.valueOf(batteryConfig.getDefaultLowThreshold())), C1661R.string.battery_percentage_str));
            batteryScreen.addPreference(notifyLowThreshold);
            SwitchPreferenceCompat notifyFullEnabled = new SwitchPreferenceCompat(requireContext());
            notifyFullEnabled.setLayoutResource(C1661R.layout.preference_checkbox);
            notifyFullEnabled.setKey(DeviceSettingsPreferenceConst.PREF_BATTERY_NOTIFY_FULL_ENABLED + batteryConfig.getBatteryIndex());
            notifyFullEnabled.setTitle(C1661R.string.battery_full_notify_enabled);
            notifyFullEnabled.setDefaultValue(true);
            notifyFullEnabled.setIconSpaceReserved(false);
            batteryScreen.addPreference(notifyFullEnabled);
            EditTextPreference notifyFullThreshold = new EditTextPreference(requireContext());
            notifyFullThreshold.setKey(DeviceSettingsPreferenceConst.PREF_BATTERY_NOTIFY_FULL_THRESHOLD + batteryConfig.getBatteryIndex());
            notifyFullThreshold.setTitle(C1661R.string.battery_full_threshold);
            notifyFullThreshold.setDialogTitle(C1661R.string.battery_full_threshold);
            notifyFullThreshold.setIconSpaceReserved(false);
            notifyFullThreshold.setOnBindEditTextListener(new EditTextPreference.OnBindEditTextListener() { // from class: id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsFragment$$ExternalSyntheticLambda1
                @Override // androidx.preference.EditTextPreference.OnBindEditTextListener
                public final void onBindEditText(EditText editText) {
                    DeviceSpecificSettingsFragment.lambda$addBatterySettings$2(editText);
                }
            });
            notifyFullThreshold.setSummaryProvider(new GBSimpleSummaryProvider(requireContext().getString(C1661R.string.default_percentage, Integer.valueOf(batteryConfig.getDefaultFullThreshold())), C1661R.string.battery_percentage_str));
            batteryScreen.addPreference(notifyFullThreshold);
            i++;
            batteryConfigs = batteryConfigs2;
        }
        if (coordinator.addBatteryPollingSettings()) {
            Preference prefHeader2 = new PreferenceCategoryMultiline(requireContext());
            prefHeader2.setKey("pref_battery_polling_header");
            prefHeader2.setIconSpaceReserved(false);
            prefHeader2.setTitle(C1661R.string.pref_battery_polling_configuration);
            prefHeader2.setSummary(C1661R.string.pref_battery_polling_summary);
            batteryScreen.addPreference(prefHeader2);
            SwitchPreferenceCompat pollingToggle = new SwitchPreferenceCompat(requireContext());
            pollingToggle.setLayoutResource(C1661R.layout.preference_checkbox);
            pollingToggle.setKey(DeviceSettingsPreferenceConst.PREF_BATTERY_POLLING_ENABLE);
            pollingToggle.setTitle(C1661R.string.pref_battery_polling_enable);
            pollingToggle.setDefaultValue(true);
            pollingToggle.setIconSpaceReserved(false);
            batteryScreen.addPreference(pollingToggle);
            EditTextPreference pollingInterval = new EditTextPreference(requireContext());
            pollingInterval.setKey(DeviceSettingsPreferenceConst.PREF_BATTERY_POLLING_INTERVAL);
            pollingInterval.setTitle(C1661R.string.pref_battery_polling_interval);
            pollingInterval.setDialogTitle(C1661R.string.pref_battery_polling_interval);
            pollingInterval.setIconSpaceReserved(false);
            pollingInterval.setOnBindEditTextListener(new EditTextPreference.OnBindEditTextListener() { // from class: id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsFragment$$ExternalSyntheticLambda2
                @Override // androidx.preference.EditTextPreference.OnBindEditTextListener
                public final void onBindEditText(EditText editText) {
                    DeviceSpecificSettingsFragment.lambda$addBatterySettings$3(editText);
                }
            });
            pollingInterval.setSummaryProvider(new GBSimpleSummaryProvider(getString(C1661R.string.interval_fifteen_minutes), C1661R.string.pref_battery_polling_interval_format));
            batteryScreen.addPreference(pollingInterval);
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ void lambda$addBatterySettings$1(EditText editText) {
        editText.setInputType(2);
        editText.addTextChangedListener(new MinMaxTextWatcher(editText, 0, 100, true));
        editText.setSelection(editText.getText().length());
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ void lambda$addBatterySettings$2(EditText editText) {
        editText.setInputType(2);
        editText.addTextChangedListener(new MinMaxTextWatcher(editText, 0, 100, true));
        editText.setSelection(editText.getText().length());
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ void lambda$addBatterySettings$3(EditText editText) {
        editText.setInputType(2);
        editText.addTextChangedListener(new MinMaxTextWatcher(editText, 0, 11520, true));
        editText.setSelection(editText.getText().length());
    }

    private void invokeLater(Runnable runnable) {
        getListView().post(runnable);
    }

    @Override // id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsHandler
    public void notifyPreferenceChanged(final String preferenceKey) {
        invokeLater(new Runnable() { // from class: id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsFragment.1
            @Override // java.lang.Runnable
            public void run() {
                GBApplication.deviceService(DeviceSpecificSettingsFragment.this.device).onSendConfiguration(preferenceKey);
            }
        });
    }

    private void setChangeListener(String rootKey) {
        String str;
        String str2;
        Preference sleepTimeEnd;
        Preference rotateWristCycleInfo;
        Preference phoneSilentMode;
        Preference displayOnLiftStart;
        Preference displayOnLiftEnd;
        String str3;
        String str4;
        Preference displayOnLift;
        DeviceCoordinator coordinator = this.device.getDeviceCoordinator();
        final Prefs prefs = new Prefs(getPreferenceManager().getSharedPreferences());
        ListPreference languageListPreference = (ListPreference) findPreference(DeviceSettingsPreferenceConst.PREF_LANGUAGE);
        if (languageListPreference != null) {
            String[] supportedLanguages = coordinator.getSupportedLanguageSettings(this.device);
            CharSequence[] entries = languageListPreference.getEntries();
            CharSequence[] values = languageListPreference.getEntryValues();
            for (int i = entries.length - 1; i >= 0; i--) {
                if (!ArrayUtils.contains(supportedLanguages, values[i])) {
                    entries = (CharSequence[]) ArrayUtils.remove((Object[]) entries, i);
                    values = (CharSequence[]) ArrayUtils.remove((Object[]) values, i);
                }
            }
            languageListPreference.setEntries(entries);
            languageListPreference.setEntryValues(values);
        }
        String disconnectNotificationState = prefs.getString(DeviceSettingsPreferenceConst.PREF_DISCONNECT_NOTIFICATION, "off");
        boolean disconnectNotificationScheduled = disconnectNotificationState.equals("scheduled");
        final Preference disconnectNotificationStart = findPreference(DeviceSettingsPreferenceConst.PREF_DISCONNECT_NOTIFICATION_START);
        if (disconnectNotificationStart != null) {
            disconnectNotificationStart.setEnabled(disconnectNotificationScheduled);
            disconnectNotificationStart.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsFragment.2
                @Override // androidx.preference.Preference.OnPreferenceChangeListener
                public boolean onPreferenceChange(Preference preference, Object newVal) {
                    DeviceSpecificSettingsFragment.this.notifyPreferenceChanged(DeviceSettingsPreferenceConst.PREF_DISCONNECT_NOTIFICATION_START);
                    return true;
                }
            });
        }
        final Preference disconnectNotificationEnd = findPreference(DeviceSettingsPreferenceConst.PREF_DISCONNECT_NOTIFICATION_END);
        if (disconnectNotificationEnd != null) {
            disconnectNotificationEnd.setEnabled(disconnectNotificationScheduled);
            disconnectNotificationEnd.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsFragment.3
                @Override // androidx.preference.Preference.OnPreferenceChangeListener
                public boolean onPreferenceChange(Preference preference, Object newVal) {
                    DeviceSpecificSettingsFragment.this.notifyPreferenceChanged(DeviceSettingsPreferenceConst.PREF_DISCONNECT_NOTIFICATION_END);
                    return true;
                }
            });
        }
        Preference disconnectNotification = findPreference(DeviceSettingsPreferenceConst.PREF_DISCONNECT_NOTIFICATION);
        if (disconnectNotification != null) {
            disconnectNotification.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsFragment.4
                @Override // androidx.preference.Preference.OnPreferenceChangeListener
                public boolean onPreferenceChange(Preference preference, Object newVal) {
                    boolean scheduled = "scheduled".equals(newVal.toString());
                    ((Preference) Objects.requireNonNull(disconnectNotificationStart)).setEnabled(scheduled);
                    ((Preference) Objects.requireNonNull(disconnectNotificationEnd)).setEnabled(scheduled);
                    DeviceSpecificSettingsFragment.this.notifyPreferenceChanged(DeviceSettingsPreferenceConst.PREF_DISCONNECT_NOTIFICATION);
                    return true;
                }
            });
        }
        String nightModeState = prefs.getString(MiBandConst.PREF_NIGHT_MODE, "off");
        boolean nightModeScheduled = nightModeState.equals("scheduled");
        final Preference nightModeStart = findPreference(MiBandConst.PREF_NIGHT_MODE_START);
        if (nightModeStart != null) {
            nightModeStart.setEnabled(nightModeScheduled);
            nightModeStart.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsFragment.5
                @Override // androidx.preference.Preference.OnPreferenceChangeListener
                public boolean onPreferenceChange(Preference preference, Object newVal) {
                    DeviceSpecificSettingsFragment.this.notifyPreferenceChanged(MiBandConst.PREF_NIGHT_MODE_START);
                    return true;
                }
            });
        }
        final Preference nightModeEnd = findPreference(MiBandConst.PREF_NIGHT_MODE_END);
        if (nightModeEnd != null) {
            nightModeEnd.setEnabled(nightModeScheduled);
            nightModeEnd.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsFragment.6
                @Override // androidx.preference.Preference.OnPreferenceChangeListener
                public boolean onPreferenceChange(Preference preference, Object newVal) {
                    DeviceSpecificSettingsFragment.this.notifyPreferenceChanged(MiBandConst.PREF_NIGHT_MODE_END);
                    return true;
                }
            });
        }
        Preference nightMode = findPreference(MiBandConst.PREF_NIGHT_MODE);
        if (nightMode != null) {
            nightMode.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsFragment.7
                @Override // androidx.preference.Preference.OnPreferenceChangeListener
                public boolean onPreferenceChange(Preference preference, Object newVal) {
                    boolean scheduled = "scheduled".equals(newVal.toString());
                    ((Preference) Objects.requireNonNull(nightModeStart)).setEnabled(scheduled);
                    ((Preference) Objects.requireNonNull(nightModeEnd)).setEnabled(scheduled);
                    DeviceSpecificSettingsFragment.this.notifyPreferenceChanged(MiBandConst.PREF_NIGHT_MODE);
                    return true;
                }
            });
        }
        String doNotDisturbState = prefs.getString(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB, "off");
        boolean doNotDisturbScheduled = doNotDisturbState.equals("scheduled");
        final Preference doNotDisturbStart = findPreference(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_START);
        if (doNotDisturbStart != null) {
            doNotDisturbStart.setEnabled(doNotDisturbScheduled);
            doNotDisturbStart.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsFragment.8
                @Override // androidx.preference.Preference.OnPreferenceChangeListener
                public boolean onPreferenceChange(Preference preference, Object newVal) {
                    DeviceSpecificSettingsFragment.this.notifyPreferenceChanged(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_START);
                    return true;
                }
            });
        }
        final Preference doNotDisturbEnd = findPreference(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_END);
        if (doNotDisturbEnd != null) {
            doNotDisturbEnd.setEnabled(doNotDisturbScheduled);
            doNotDisturbEnd.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsFragment.9
                @Override // androidx.preference.Preference.OnPreferenceChangeListener
                public boolean onPreferenceChange(Preference preference, Object newVal) {
                    DeviceSpecificSettingsFragment.this.notifyPreferenceChanged(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_END);
                    return true;
                }
            });
        }
        Preference doNotDisturb = findPreference(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB);
        if (doNotDisturb != null) {
            doNotDisturb.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsFragment.10
                @Override // androidx.preference.Preference.OnPreferenceChangeListener
                public boolean onPreferenceChange(Preference preference, Object newVal) {
                    boolean scheduled = "scheduled".equals(newVal.toString());
                    ((Preference) Objects.requireNonNull(doNotDisturbStart)).setEnabled(scheduled);
                    ((Preference) Objects.requireNonNull(doNotDisturbEnd)).setEnabled(scheduled);
                    DeviceSpecificSettingsFragment.this.notifyPreferenceChanged(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB);
                    return true;
                }
            });
        }
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SEND_APP_NOTIFICATIONS);
        addPreferenceHandlerFor(MiBandConst.PREF_SWIPE_UNLOCK);
        addPreferenceHandlerFor(MiBandConst.PREF_MI2_DATEFORMAT);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_DATEFORMAT);
        addPreferenceHandlerFor(HuamiConst.PREF_DISPLAY_ITEMS);
        addPreferenceHandlerFor(HuamiConst.PREF_DISPLAY_ITEMS_SORTABLE);
        addPreferenceHandlerFor(HuamiConst.PREF_WORKOUT_ACTIVITY_TYPES_SORTABLE);
        addPreferenceHandlerFor(HuamiConst.PREF_SHORTCUTS);
        addPreferenceHandlerFor(HuamiConst.PREF_SHORTCUTS_SORTABLE);
        addPreferenceHandlerFor(HuamiConst.PREF_CONTROL_CENTER_SORTABLE);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_LANGUAGE);
        addPreferenceHandlerFor(HuamiConst.PREF_EXPOSE_HR_THIRDPARTY);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_BT_CONNECTED_ADVERTISEMENT);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_WEARLOCATION);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_VIBRATION_ENABLE);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_NOTIFICATION_ENABLE);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_DEVICE_NAME);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SCREEN_BRIGHTNESS);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SCREEN_AUTO_BRIGHTNESS);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SCREEN_ORIENTATION);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SCREEN_TIMEOUT);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_TIMEFORMAT);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_UPPER_BUTTON_LONG_PRESS);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_LOWER_BUTTON_SHORT_PRESS);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_BUTTON_1_FUNCTION_SHORT);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_BUTTON_2_FUNCTION_SHORT);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_BUTTON_3_FUNCTION_SHORT);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_BUTTON_1_FUNCTION_LONG);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_BUTTON_2_FUNCTION_LONG);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_BUTTON_3_FUNCTION_LONG);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_BUTTON_1_FUNCTION_DOUBLE);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_BUTTON_2_FUNCTION_DOUBLE);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_BUTTON_3_FUNCTION_DOUBLE);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_VIBRATION_STRENGH_PERCENTAGE);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_POWER_MODE);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_CONNECTION_DURATION);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_LIFTWRIST_NOSHED);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_DISCONNECTNOTIF_NOSHED);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_BUTTON_BP_CALIBRATE);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_ALTITUDE_CALIBRATE);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_INACTIVITY_ENABLE);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_INACTIVITY_START);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_INACTIVITY_END);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_INACTIVITY_THRESHOLD);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_INACTIVITY_THRESHOLD_EXTENDED);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_INACTIVITY_MO);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_INACTIVITY_TU);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_INACTIVITY_WE);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_INACTIVITY_TH);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_INACTIVITY_FR);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_INACTIVITY_SA);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_INACTIVITY_SU);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_INACTIVITY_DND);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_INACTIVITY_DND_START);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_INACTIVITY_DND_END);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_AUTOHEARTRATE_SWITCH);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_AUTOHEARTRATE_SLEEP);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_AUTOHEARTRATE_INTERVAL);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_AUTOHEARTRATE_START);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_AUTOHEARTRATE_END);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_HEARTRATE_ACTIVITY_MONITORING);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_HEARTRATE_ALERT_ENABLED);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_HEARTRATE_STRESS_MONITORING);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_HEARTRATE_STRESS_RELAXATION_REMINDER);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_HEARTRATE_SLEEP_BREATHING_QUALITY_MONITORING);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SPO2_ALL_DAY_MONITORING);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SPO2_LOW_ALERT_THRESHOLD);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_HRV_ALL_DAY_MONITORING);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_NOAUTO);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_NOAUTO_START);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_NOAUTO_END);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_START);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_END);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_MO);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_TU);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_WE);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_TH);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_FR);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_SA);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_SU);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_LIFT_WRIST);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_NOT_WEAR);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_FIND_PHONE);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_FIND_PHONE_DURATION);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_AUTOLIGHT);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_LIGHT_DURATION_LONGER);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_AUTOREMOVE_MESSAGE);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_AUTOREMOVE_NOTIFICATIONS);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_PREVIEW_MESSAGE_IN_TITLE);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_CASIO_ALERT_EMAIL);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_CASIO_ALERT_SMS);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_CASIO_ALERT_CALL);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_CASIO_ALERT_CALENDAR);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_CASIO_ALERT_OTHER);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SCREEN_ON_ON_NOTIFICATIONS);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_WORKOUT_KEEP_SCREEN_ON);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_KEY_VIBRATION);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_OPERATING_SOUNDS);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_FAKE_RING_DURATION);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_ANTILOST_ENABLED);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_HYDRATION_SWITCH);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_HYDRATION_PERIOD);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_HYDRATION_DND);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_HYDRATION_DND_START);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_HYDRATION_DND_END);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_AMPM_ENABLED);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SOUNDS);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_CAMERA_REMOTE);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SCREEN_LIFT_WRIST);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SYNC_CALENDAR);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_CALENDAR_LOOKAHEAD_DAYS);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_BATTERY_POLLING_ENABLE);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_BATTERY_POLLING_INTERVAL);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_TIME_SYNC);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_BLUETOOTH_CALLS_ENABLED);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_DISPLAY_CALLER);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_NOTIFICATION_DELAY_CALLS);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_CALL_REJECT_METHOD);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_AUTO_REPLY_INCOMING_CALL);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SLEEP_MODE_SLEEP_SCREEN);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SLEEP_MODE_SMART_ENABLE);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_HYBRID_HR_DRAW_WIDGET_CIRCLES);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_HYBRID_HR_FORCE_WHITE_COLOR);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_HYBRID_HR_SAVE_RAW_ACTIVITY_FILES);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_HYBRID_HR_DANGEROUS_EXTERNAL_INTENTS);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_HYBRID_HR_ACTIVITY_RECOGNITION_RUNNING_ENABLED);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_HYBRID_HR_ACTIVITY_RECOGNITION_RUNNING_ASK_FIRST);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_HYBRID_HR_ACTIVITY_RECOGNITION_RUNNING_MINUTES);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_HYBRID_HR_ACTIVITY_RECOGNITION_BIKING_ENABLED);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_HYBRID_HR_ACTIVITY_RECOGNITION_BIKING_ASK_FIRST);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_HYBRID_HR_ACTIVITY_RECOGNITION_BIKING_MINUTES);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_HYBRID_HR_ACTIVITY_RECOGNITION_WALKING_ENABLED);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_HYBRID_HR_ACTIVITY_RECOGNITION_WALKING_ASK_FIRST);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_HYBRID_HR_ACTIVITY_RECOGNITION_WALKING_MINUTES);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_HYBRID_HR_ACTIVITY_RECOGNITION_ROWING_ENABLED);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_HYBRID_HR_ACTIVITY_RECOGNITION_ROWING_ASK_FIRST);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_HYBRID_HR_ACTIVITY_RECOGNITION_ROWING_MINUTES);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SONYSWR12_STAMINA);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SONYSWR12_LOW_VIBRATION);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SONYSWR12_SMART_INTERVAL);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_NOTHING_EAR1_INEAR);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_NOTHING_EAR1_AUDIOMODE);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_VOICE_FOCUS);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_VOLUME);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_LOCK_TOUCH);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_GAME_MODE);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_EQUALIZER);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_EQUALIZER_DOLBY);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_EQUALIZER_MODE);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_LEFT);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_RIGHT);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_LIVE_ANC);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_PRESSURE_RELIEF);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_PRO_ANC_LEVEL);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_SOUND);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_GALAXY_PRO_DOUBLE_TAP_EDGE);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_PRO_IN_EAR_DETECTION);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_PRO_VOICE_DETECT);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_PRO_VOICE_DETECT_DURATION);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_PRO_BALANCE);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_PRO_READ_NOTIFICATIONS_OUTLOUD);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_MODE_DURING_CALL);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_PRO_AMBIENT_VOLUME_RIGHT);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_PRO_AMBIENT_VOLUME_LEFT);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_PRO_AMBIENT_SOUND_TONE);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREFS_NOISE_CONTROL_WITH_ONE_EARBUD);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_MODE);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREFS_GALAXY_BUDS_SEAMLESS_CONNECTION);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_LEFT_SWITCH);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_RIGHT_SWITCH);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.MORNING_UPDATES_ENABLED);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.MORNING_UPDATES_CATEGORIES_SORTABLE);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.SHORTCUT_CARDS_SORTABLE);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_WATCHFACE);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SONY_AMBIENT_SOUND_CONTROL);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SONY_AMBIENT_SOUND_CONTROL_BUTTON_MODE);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SONY_FOCUS_VOICE);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SONY_AMBIENT_SOUND_LEVEL);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SONY_SOUND_POSITION);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SONY_SURROUND_MODE);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SONY_EQUALIZER_MODE);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SONY_EQUALIZER_BAND_400);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SONY_EQUALIZER_BAND_1000);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SONY_EQUALIZER_BAND_2500);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SONY_EQUALIZER_BAND_6300);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SONY_EQUALIZER_BAND_16000);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SONY_EQUALIZER_BASS);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SONY_AUDIO_UPSAMPLING);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SONY_TOUCH_SENSOR);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SONY_PAUSE_WHEN_TAKEN_OFF);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SONY_BUTTON_MODE_LEFT);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SONY_BUTTON_MODE_RIGHT);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SONY_QUICK_ACCESS_DOUBLE_TAP);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SONY_QUICK_ACCESS_TRIPLE_TAP);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SONY_AUTOMATIC_POWER_OFF);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SONY_NOTIFICATION_VOICE_GUIDE);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SONY_SPEAK_TO_CHAT);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SONY_SPEAK_TO_CHAT_SENSITIVITY);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SONY_SPEAK_TO_CHAT_FOCUS_ON_VOICE);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SONY_SPEAK_TO_CHAT_TIMEOUT);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SONY_CONNECT_TWO_DEVICES);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SONY_ADAPTIVE_VOLUME_CONTROL);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SONY_WIDE_AREA_TAP);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_AMBIENT_SOUND_CONTROL);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_WIND_NOISE_REDUCTION);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_TRANSPARENCY_VOCAL_MODE);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_ADAPTIVE_NOISE_CANCELLING);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_TOUCH_TONE);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_WEARING_TONE);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_WEARING_DETECTION);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_SINGLE_TAP_DISABLED);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_DOUBLE_TAP_DISABLED);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_TRIPLE_TAP_DISABLED);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_LONG_PRESS_DISABLED);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_SINGLE_TAP_ACTION_LEFT);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_SINGLE_TAP_ACTION_RIGHT);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_DOUBLE_TAP_ACTION_LEFT);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_DOUBLE_TAP_ACTION_RIGHT);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_TRIPLE_TAP_ACTION_LEFT);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_TRIPLE_TAP_ACTION_RIGHT);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_LONG_PRESS_ACTION_LEFT);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_CONTROL_LONG_PRESS_ACTION_RIGHT);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_VOICE_PROMPTS);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_BUTTON_BRIGHTNESS);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_AUTO_POWER_OFF);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_LDAC_MODE);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_ADAPTIVE_DIRECTION);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_EQUALIZER_PRESET);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_EQUALIZER_DIRECTION);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_EQUALIZER_BAND1_FREQ);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_EQUALIZER_BAND1_VALUE);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_EQUALIZER_BAND2_FREQ);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_EQUALIZER_BAND2_VALUE);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_EQUALIZER_BAND3_FREQ);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_EQUALIZER_BAND3_VALUE);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_EQUALIZER_BAND4_FREQ);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_EQUALIZER_BAND4_VALUE);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_EQUALIZER_BAND5_FREQ);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_EQUALIZER_BAND5_VALUE);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_EQUALIZER_BAND6_FREQ);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_EQUALIZER_BAND6_VALUE);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_EQUALIZER_BAND7_FREQ);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_EQUALIZER_BAND7_VALUE);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_EQUALIZER_BAND8_FREQ);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_EQUALIZER_BAND8_VALUE);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_EQUALIZER_BAND9_FREQ);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_EQUALIZER_BAND9_VALUE);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_MOONDROP_EQUALIZER_PRESET);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_MOONDROP_TOUCH_PLAY_PAUSE_EARBUD);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_MOONDROP_TOUCH_PLAY_PAUSE_TRIGGER);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_MOONDROP_TOUCH_MEDIA_PREV_EARBUD);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_MOONDROP_TOUCH_MEDIA_PREV_TRIGGER);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_MOONDROP_TOUCH_MEDIA_NEXT_EARBUD);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_MOONDROP_TOUCH_MEDIA_NEXT_TRIGGER);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_MOONDROP_TOUCH_CALL_PICK_HANG_EARBUD);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_MOONDROP_TOUCH_CALL_PICK_HANG_TRIGGER);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_MOONDROP_TOUCH_CALL_START_EARBUD);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_MOONDROP_TOUCH_CALL_START_TRIGGER);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_MOONDROP_TOUCH_ASSISTANT_EARBUD);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_MOONDROP_TOUCH_ASSISTANT_TRIGGER);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_MOONDROP_TOUCH_ANC_MODE_EARBUD);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_MOONDROP_TOUCH_ANC_MODE_TRIGGER);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_MISCALE_WEIGHT_UNIT);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_MISCALE_SMALL_OBJECTS);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_MIJIA_LYWSD_COMFORT_TEMPERATURE_LOWER);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_MIJIA_LYWSD_COMFORT_TEMPERATURE_UPPER);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_MIJIA_LYWSD_COMFORT_HUMIDITY_LOWER);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_MIJIA_LYWSD_COMFORT_HUMIDITY_UPPER);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_FEMOMETER_MEASUREMENT_MODE);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_QC35_NOISE_CANCELLING_LEVEL);
        addPreferenceHandlerFor("fitness_goal");
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_USER_FITNESS_GOAL_NOTIFICATION);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_USER_FITNESS_GOAL_SECONDARY);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_VITALITY_SCORE_7_DAY);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_VITALITY_SCORE_DAILY);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_UM25_SHOW_THRESHOLD_NOTIFICATION);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_UM25_SHOW_THRESHOLD);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_HOURLY_CHIME_ENABLE);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_HOURLY_CHIME_START);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_HOURLY_CHIME_END);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_WORKOUT_DETECTION_CATEGORIES);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_WORKOUT_DETECTION_ALERT);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_WORKOUT_DETECTION_SENSITIVITY);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_GPS_MODE_PRESET);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_GPS_BAND);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_GPS_COMBINATION);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_GPS_SATELLITE_SEARCH);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_AGPS_EXPIRY_REMINDER_ENABLED);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_AGPS_EXPIRY_REMINDER_TIME);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_ALWAYS_ON_DISPLAY_FOLLOW_WATCHFACE);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_ALWAYS_ON_DISPLAY_STYLE);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_WEARDIRECTION);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_WEARMODE);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_VOLUME);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_CROWN_VIBRATION);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_ALERT_TONE);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_COVER_TO_MUTE);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_VIBRATE_FOR_ALERT);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_TEXT_TO_SPEECH);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_OFFLINE_VOICE_RESPOND_TURN_WRIST);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_OFFLINE_VOICE_RESPOND_SCREEN_ON);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_OFFLINE_VOICE_RESPONSE_DURING_SCREEN_LIGHTING);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_OFFLINE_VOICE_LANGUAGE);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_VOICE_SERVICE_LANGUAGE);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_TEMPERATURE_SCALE_CF);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_PREFIX_NOTIFICATION_WITH_APP);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SLEEP_MODE_SCHEDULE_ENABLED);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SLEEP_MODE_SCHEDULE_START);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SLEEP_MODE_SCHEDULE_END);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_CLAP_HANDS_TO_WAKEUP_DEVICE);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_POWER_SAVING);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_HEARTRATE_AUTOMATIC_ENABLE);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SPO_AUTOMATIC_ENABLE);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_CYCLING_SENSOR_PERSISTENCE_INTERVAL);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_CYCLING_SENSOR_WHEEL_DIAMETER);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SPEAK_NOTIFICATIONS_FOCUS_EXCLUSIVE);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREFS_KEY_DEVICE_BLE_API_DEVICE_STATE);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREFS_KEY_DEVICE_BLE_API_DEVICE_READ_WRITE);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREFS_KEY_DEVICE_BLE_API_DEVICE_NOTIFY);
        addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREFS_KEY_DEVICE_BLE_API_PACKAGE);
        addPreferenceHandlerFor("lock");
        String sleepTimeState = prefs.getString(DeviceSettingsPreferenceConst.PREF_SLEEP_TIME, "off");
        boolean sleepTimeScheduled = sleepTimeState.equals("scheduled");
        final Preference sleepTimeInfo = findPreference(DeviceSettingsPreferenceConst.PREF_SLEEP_TIME);
        if (sleepTimeInfo != null) {
            sleepTimeInfo.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsFragment.11
                @Override // androidx.preference.Preference.OnPreferenceChangeListener
                public boolean onPreferenceChange(Preference preference, Object newVal) {
                    DeviceSpecificSettingsFragment.this.notifyPreferenceChanged(DeviceSettingsPreferenceConst.PREF_SLEEP_TIME);
                    return true;
                }
            });
        }
        final Preference sleepTimeStart = findPreference(DeviceSettingsPreferenceConst.PREF_SLEEP_TIME_START);
        if (sleepTimeStart == null) {
            str = DeviceSettingsPreferenceConst.PREF_CALENDAR_LOOKAHEAD_DAYS;
        } else {
            sleepTimeStart.setEnabled(sleepTimeScheduled);
            str = DeviceSettingsPreferenceConst.PREF_CALENDAR_LOOKAHEAD_DAYS;
            sleepTimeStart.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsFragment.12
                @Override // androidx.preference.Preference.OnPreferenceChangeListener
                public boolean onPreferenceChange(Preference preference, Object newVal) {
                    DeviceSpecificSettingsFragment.this.notifyPreferenceChanged(DeviceSettingsPreferenceConst.PREF_SLEEP_TIME_START);
                    return true;
                }
            });
        }
        final Preference sleepTimeEnd2 = findPreference(DeviceSettingsPreferenceConst.PREF_SLEEP_TIME_END);
        if (sleepTimeEnd2 == null) {
            str2 = DeviceSettingsPreferenceConst.PREF_FIND_PHONE_DURATION;
        } else {
            sleepTimeEnd2.setEnabled(sleepTimeScheduled);
            str2 = DeviceSettingsPreferenceConst.PREF_FIND_PHONE_DURATION;
            sleepTimeEnd2.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsFragment.13
                @Override // androidx.preference.Preference.OnPreferenceChangeListener
                public boolean onPreferenceChange(Preference preference, Object newVal) {
                    DeviceSpecificSettingsFragment.this.notifyPreferenceChanged(DeviceSettingsPreferenceConst.PREF_SLEEP_TIME_END);
                    return true;
                }
            });
        }
        Preference sleepTime = findPreference(DeviceSettingsPreferenceConst.PREF_SLEEP_TIME);
        if (sleepTime != null) {
            sleepTime.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsFragment.14
                @Override // androidx.preference.Preference.OnPreferenceChangeListener
                public boolean onPreferenceChange(Preference preference, Object newVal) {
                    boolean scheduled = "scheduled".equals(newVal.toString());
                    ((Preference) Objects.requireNonNull(sleepTimeStart)).setEnabled(scheduled);
                    ((Preference) Objects.requireNonNull(sleepTimeEnd2)).setEnabled(scheduled);
                    DeviceSpecificSettingsFragment.this.notifyPreferenceChanged(DeviceSettingsPreferenceConst.PREF_SLEEP_TIME);
                    return true;
                }
            });
        }
        String displayOnLiftState = prefs.getString(DeviceSettingsPreferenceConst.PREF_ACTIVATE_DISPLAY_ON_LIFT, "off");
        boolean displayOnLiftScheduled = displayOnLiftState.equals("scheduled");
        boolean displayOnLiftOff = displayOnLiftState.equals("off");
        Preference rotateWristCycleInfo2 = findPreference(MiBandConst.PREF_MI2_ROTATE_WRIST_TO_SWITCH_INFO);
        if (rotateWristCycleInfo2 == null) {
            sleepTimeEnd = sleepTimeEnd2;
        } else {
            sleepTimeEnd = sleepTimeEnd2;
            rotateWristCycleInfo2.setEnabled(!"off".equals(displayOnLiftState));
            rotateWristCycleInfo2.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsFragment.15
                @Override // androidx.preference.Preference.OnPreferenceChangeListener
                public boolean onPreferenceChange(Preference preference, Object newVal) {
                    DeviceSpecificSettingsFragment.this.notifyPreferenceChanged(MiBandConst.PREF_MI2_ROTATE_WRIST_TO_SWITCH_INFO);
                    return true;
                }
            });
        }
        Preference phoneSilentMode2 = findPreference(DeviceSettingsPreferenceConst.PREF_PHONE_SILENT_MODE);
        if (phoneSilentMode2 == null) {
            rotateWristCycleInfo = rotateWristCycleInfo2;
        } else {
            rotateWristCycleInfo = rotateWristCycleInfo2;
            phoneSilentMode2.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsFragment$$ExternalSyntheticLambda4
                @Override // androidx.preference.Preference.OnPreferenceChangeListener
                public final boolean onPreferenceChange(Preference preference, Object obj) {
                    return DeviceSpecificSettingsFragment.this.m526x8784acb6(preference, obj);
                }
            });
        }
        String alwaysOnDisplayState = prefs.getString(DeviceSettingsPreferenceConst.PREF_ALWAYS_ON_DISPLAY_MODE, "off");
        boolean alwaysOnDisplayScheduled = alwaysOnDisplayState.equals("scheduled");
        alwaysOnDisplayState.equals("off");
        final Preference alwaysOnDisplayStart = findPreference(DeviceSettingsPreferenceConst.PREF_ALWAYS_ON_DISPLAY_START);
        if (alwaysOnDisplayStart == null) {
            phoneSilentMode = phoneSilentMode2;
        } else {
            alwaysOnDisplayStart.setEnabled(alwaysOnDisplayScheduled);
            phoneSilentMode = phoneSilentMode2;
            alwaysOnDisplayStart.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsFragment.16
                @Override // androidx.preference.Preference.OnPreferenceChangeListener
                public boolean onPreferenceChange(Preference preference, Object newVal) {
                    DeviceSpecificSettingsFragment.this.notifyPreferenceChanged(DeviceSettingsPreferenceConst.PREF_ALWAYS_ON_DISPLAY_START);
                    return true;
                }
            });
        }
        final Preference alwaysOnDisplayEnd = findPreference(DeviceSettingsPreferenceConst.PREF_ALWAYS_ON_DISPLAY_END);
        if (alwaysOnDisplayEnd != null) {
            alwaysOnDisplayEnd.setEnabled(alwaysOnDisplayScheduled);
            alwaysOnDisplayEnd.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsFragment.17
                @Override // androidx.preference.Preference.OnPreferenceChangeListener
                public boolean onPreferenceChange(Preference preference, Object newVal) {
                    DeviceSpecificSettingsFragment.this.notifyPreferenceChanged(DeviceSettingsPreferenceConst.PREF_ALWAYS_ON_DISPLAY_END);
                    return true;
                }
            });
        }
        Preference alwaysOnDisplayMode = findPreference(DeviceSettingsPreferenceConst.PREF_ALWAYS_ON_DISPLAY_MODE);
        if (alwaysOnDisplayMode != null) {
            alwaysOnDisplayMode.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsFragment.18
                @Override // androidx.preference.Preference.OnPreferenceChangeListener
                public boolean onPreferenceChange(Preference preference, Object newVal) {
                    boolean scheduled = "scheduled".equals(newVal.toString());
                    "off".equals(newVal.toString());
                    alwaysOnDisplayStart.setEnabled(scheduled);
                    alwaysOnDisplayEnd.setEnabled(scheduled);
                    DeviceSpecificSettingsFragment.this.notifyPreferenceChanged(DeviceSettingsPreferenceConst.PREF_ALWAYS_ON_DISPLAY_MODE);
                    return true;
                }
            });
        }
        Preference displayOnLiftStart2 = findPreference(DeviceSettingsPreferenceConst.PREF_DISPLAY_ON_LIFT_START);
        if (displayOnLiftStart2 != null) {
            displayOnLiftStart2.setEnabled(displayOnLiftScheduled);
            displayOnLiftStart2.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsFragment.19
                @Override // androidx.preference.Preference.OnPreferenceChangeListener
                public boolean onPreferenceChange(Preference preference, Object newVal) {
                    DeviceSpecificSettingsFragment.this.notifyPreferenceChanged(DeviceSettingsPreferenceConst.PREF_DISPLAY_ON_LIFT_START);
                    return true;
                }
            });
        }
        Preference displayOnLiftEnd2 = findPreference(DeviceSettingsPreferenceConst.PREF_DISPLAY_ON_LIFT_END);
        if (displayOnLiftEnd2 == null) {
            displayOnLiftStart = displayOnLiftStart2;
        } else {
            displayOnLiftEnd2.setEnabled(displayOnLiftScheduled);
            displayOnLiftStart = displayOnLiftStart2;
            displayOnLiftEnd2.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsFragment.20
                @Override // androidx.preference.Preference.OnPreferenceChangeListener
                public boolean onPreferenceChange(Preference preference, Object newVal) {
                    DeviceSpecificSettingsFragment.this.notifyPreferenceChanged(DeviceSettingsPreferenceConst.PREF_DISPLAY_ON_LIFT_END);
                    return true;
                }
            });
        }
        final Preference displayOnLiftSensitivity = findPreference(DeviceSettingsPreferenceConst.PREF_DISPLAY_ON_LIFT_SENSITIVITY);
        if (displayOnLiftSensitivity == null) {
            displayOnLiftEnd = displayOnLiftEnd2;
        } else {
            displayOnLiftEnd = displayOnLiftEnd2;
            displayOnLiftSensitivity.setEnabled(!displayOnLiftOff);
            displayOnLiftSensitivity.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsFragment.21
                @Override // androidx.preference.Preference.OnPreferenceChangeListener
                public boolean onPreferenceChange(Preference preference, Object newVal) {
                    DeviceSpecificSettingsFragment.this.notifyPreferenceChanged(DeviceSettingsPreferenceConst.PREF_DISPLAY_ON_LIFT_SENSITIVITY);
                    return true;
                }
            });
        }
        Preference displayOnLift2 = findPreference(DeviceSettingsPreferenceConst.PREF_ACTIVATE_DISPLAY_ON_LIFT);
        if (displayOnLift2 != null) {
            displayOnLift = displayOnLift2;
            final Preference displayOnLift3 = displayOnLiftStart;
            final Preference alwaysOnDisplayMode2 = displayOnLiftEnd;
            str3 = str;
            final Preference alwaysOnDisplayEnd2 = rotateWristCycleInfo;
            str4 = str2;
            displayOnLift.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsFragment.22
                @Override // androidx.preference.Preference.OnPreferenceChangeListener
                public boolean onPreferenceChange(Preference preference, Object newVal) {
                    boolean scheduled = "scheduled".equals(newVal.toString());
                    boolean off = "off".equals(newVal.toString());
                    ((Preference) Objects.requireNonNull(displayOnLift3)).setEnabled(scheduled);
                    ((Preference) Objects.requireNonNull(alwaysOnDisplayMode2)).setEnabled(scheduled);
                    if (alwaysOnDisplayEnd2 != null) {
                        alwaysOnDisplayEnd2.setEnabled(!off);
                    }
                    if (displayOnLiftSensitivity != null) {
                        displayOnLiftSensitivity.setEnabled(!off);
                    }
                    DeviceSpecificSettingsFragment.this.notifyPreferenceChanged(DeviceSettingsPreferenceConst.PREF_ACTIVATE_DISPLAY_ON_LIFT);
                    return true;
                }
            });
        } else {
            str3 = str;
            str4 = str2;
            displayOnLift = displayOnLift2;
        }
        Preference worldClocks = findPreference(DeviceSettingsPreferenceConst.PREF_WORLD_CLOCKS);
        if (worldClocks != null) {
            worldClocks.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsFragment.23
                @Override // androidx.preference.Preference.OnPreferenceClickListener
                public boolean onPreferenceClick(Preference preference) {
                    Intent intent = new Intent(DeviceSpecificSettingsFragment.this.getContext(), (Class<?>) ConfigureWorldClocks.class);
                    intent.putExtra(GBDevice.EXTRA_DEVICE, DeviceSpecificSettingsFragment.this.device);
                    DeviceSpecificSettingsFragment.this.startActivity(intent);
                    return true;
                }
            });
        }
        Preference contacts = findPreference(DeviceSettingsPreferenceConst.PREF_CONTACTS);
        if (contacts != null) {
            contacts.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsFragment.24
                @Override // androidx.preference.Preference.OnPreferenceClickListener
                public boolean onPreferenceClick(Preference preference) {
                    Intent intent = new Intent(DeviceSpecificSettingsFragment.this.getContext(), (Class<?>) ConfigureContacts.class);
                    intent.putExtra(GBDevice.EXTRA_DEVICE, DeviceSpecificSettingsFragment.this.device);
                    DeviceSpecificSettingsFragment.this.startActivity(intent);
                    return true;
                }
            });
        }
        Preference widgets = findPreference(DeviceSettingsPreferenceConst.PREF_WIDGETS);
        if (widgets != null) {
            widgets.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsFragment$$ExternalSyntheticLambda5
                @Override // androidx.preference.Preference.OnPreferenceClickListener
                public final boolean onPreferenceClick(Preference preference) {
                    return DeviceSpecificSettingsFragment.this.m527xbb32d777(preference);
                }
            });
        }
        Preference calendarBlacklist = findPreference("blacklist_calendars");
        if (calendarBlacklist != null) {
            calendarBlacklist.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsFragment.25
                @Override // androidx.preference.Preference.OnPreferenceClickListener
                public boolean onPreferenceClick(Preference preference) {
                    Intent intent = new Intent(DeviceSpecificSettingsFragment.this.getContext(), (Class<?>) CalBlacklistActivity.class);
                    intent.putExtra(GBDevice.EXTRA_DEVICE, DeviceSpecificSettingsFragment.this.device);
                    DeviceSpecificSettingsFragment.this.startActivity(intent);
                    return true;
                }
            });
        }
        final int cannedRepliesSlotCount = coordinator.getCannedRepliesSlotCount(this.device);
        Preference cannedMessagesDismissCall = findPreference("canned_messages_dismisscall_send");
        if (cannedMessagesDismissCall != null) {
            cannedMessagesDismissCall.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsFragment.26
                @Override // androidx.preference.Preference.OnPreferenceClickListener
                public boolean onPreferenceClick(Preference preference) {
                    ArrayList<String> messages = new ArrayList<>();
                    for (int i2 = 1; i2 <= cannedRepliesSlotCount; i2++) {
                        String message = prefs.getString("canned_message_dismisscall_" + i2, null);
                        if (message != null && !message.equals("")) {
                            messages.add(message);
                        }
                    }
                    CannedMessagesSpec cannedMessagesSpec = new CannedMessagesSpec();
                    cannedMessagesSpec.type = 1;
                    cannedMessagesSpec.cannedMessages = (String[]) messages.toArray(new String[0]);
                    GBApplication.deviceService(DeviceSpecificSettingsFragment.this.device).onSetCannedMessages(cannedMessagesSpec);
                    return true;
                }
            });
            int i2 = cannedRepliesSlotCount + 1;
            while (true) {
                Preference contacts2 = contacts;
                if (i2 > 16) {
                    break;
                }
                Preference widgets2 = widgets;
                Preference cannedReplyPref = findPreference("canned_message_dismisscall_" + i2);
                if (cannedReplyPref != null) {
                    cannedReplyPref.setVisible(false);
                }
                i2++;
                contacts = contacts2;
                widgets = widgets2;
            }
        }
        Preference cannedMessagesGeneric = findPreference("canned_messages_generic_send");
        if (cannedMessagesGeneric != null) {
            cannedMessagesGeneric.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsFragment.27
                @Override // androidx.preference.Preference.OnPreferenceClickListener
                public boolean onPreferenceClick(Preference preference) {
                    ArrayList<String> messages = new ArrayList<>();
                    for (int i3 = 1; i3 <= cannedRepliesSlotCount; i3++) {
                        String message = prefs.getString("canned_reply_" + i3, null);
                        if (message != null && !message.equals("")) {
                            messages.add(message);
                        }
                    }
                    CannedMessagesSpec cannedMessagesSpec = new CannedMessagesSpec();
                    cannedMessagesSpec.type = 0;
                    cannedMessagesSpec.cannedMessages = (String[]) messages.toArray(new String[0]);
                    GBApplication.deviceService().onSetCannedMessages(cannedMessagesSpec);
                    return true;
                }
            });
            int i3 = cannedRepliesSlotCount + 1;
            while (i3 <= 16) {
                Preference cannedMessagesGeneric2 = cannedMessagesGeneric;
                Preference cannedReplyPref2 = findPreference("canned_reply_" + i3);
                if (cannedReplyPref2 != null) {
                    cannedReplyPref2.setVisible(false);
                }
                i3++;
                cannedMessagesGeneric = cannedMessagesGeneric2;
            }
        }
        EditTextPreference calendarLookahead = (EditTextPreference) findPreference(str3);
        if (calendarLookahead != null) {
            setInputTypeFor(str3, 2);
            calendarLookahead.setSummaryProvider(new GBSimpleSummaryProvider(requireContext().getString(C1661R.string.pref_summary_calendar_lookahead, "7"), C1661R.string.pref_summary_calendar_lookahead));
        }
        setInputTypeFor(HuamiConst.PREF_BUTTON_ACTION_BROADCAST_DELAY, 2);
        setInputTypeFor(HuamiConst.PREF_BUTTON_ACTION_PRESS_MAX_INTERVAL, 2);
        setInputTypeFor(HuamiConst.PREF_BUTTON_ACTION_PRESS_COUNT, 2);
        setInputTypeFor(MiBandConst.PREF_MIBAND_DEVICE_TIME_OFFSET_HOURS, 4098);
        setInputTypeFor(str4, 2);
        setInputTypeFor(DeviceSettingsPreferenceConst.PREF_RESERVER_ALARMS_CALENDAR, 2);
        setInputTypeFor(DeviceSettingsPreferenceConst.PREF_RESERVE_REMINDERS_CALENDAR, 2);
        setInputTypeFor(DeviceSettingsPreferenceConst.PREF_INACTIVITY_THRESHOLD, 2);
        setInputTypeFor(DeviceSettingsPreferenceConst.PREF_DEVICE_GPS_UPDATE_INTERVAL, 2);
        setInputTypeFor(DeviceSettingsPreferenceConst.PREF_BANGLEJS_TEXT_BITMAP_SIZE, 2);
        setInputTypeFor(DeviceSettingsPreferenceConst.PREF_AUTO_REPLY_INCOMING_CALL_DELAY, 2);
        setInputTypeFor(HPlusConstants.PREF_HPLUS_SCREENTIME, 2);
        new PasswordCapabilityImpl().registerPreferences(getContext(), coordinator.getPasswordCapability(), this);
        new HeartRateCapability().registerPreferences(getContext(), coordinator.getHeartRateMeasurementIntervals(), this);
        Set<String> deviceActionsFellSleepSelection = prefs.getStringSet(DeviceSettingsPreferenceConst.PREF_DEVICE_ACTION_FELL_SLEEP_SELECTIONS, Collections.emptySet());
        Preference deviceActionsFellSleep = findPreference(DeviceSettingsPreferenceConst.PREF_DEVICE_ACTION_FELL_SLEEP_SELECTIONS);
        final Preference deviceActionsFellSleepBroadcast = findPreference(DeviceSettingsPreferenceConst.PREF_DEVICE_ACTION_FELL_SLEEP_BROADCAST);
        boolean deviceActionsFellSleepSelectionBroadcast = deviceActionsFellSleepSelection.contains("BROADCAST");
        if (deviceActionsFellSleep != null) {
            deviceActionsFellSleep.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsFragment.28
                @Override // androidx.preference.Preference.OnPreferenceChangeListener
                public boolean onPreferenceChange(Preference preference, Object newVal) {
                    Set<String> newValSet = (Set) newVal;
                    boolean broadcast = newValSet.contains("BROADCAST");
                    ((Preference) Objects.requireNonNull(deviceActionsFellSleepBroadcast)).setEnabled(broadcast);
                    return true;
                }
            });
        }
        if (deviceActionsFellSleepBroadcast != null) {
            deviceActionsFellSleepBroadcast.setEnabled(deviceActionsFellSleepSelectionBroadcast);
        }
        Set<String> deviceActionsWokeUpSelection = prefs.getStringSet(DeviceSettingsPreferenceConst.PREF_DEVICE_ACTION_WOKE_UP_SELECTIONS, Collections.emptySet());
        Preference deviceActionsWokeUp = findPreference(DeviceSettingsPreferenceConst.PREF_DEVICE_ACTION_WOKE_UP_SELECTIONS);
        final Preference deviceActionsWokeUpBroadcast = findPreference(DeviceSettingsPreferenceConst.PREF_DEVICE_ACTION_WOKE_UP_BROADCAST);
        boolean deviceActionsWokeUpSelectionBroadcast = deviceActionsWokeUpSelection.contains("BROADCAST");
        if (deviceActionsWokeUp != null) {
            deviceActionsWokeUp.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsFragment.29
                @Override // androidx.preference.Preference.OnPreferenceChangeListener
                public boolean onPreferenceChange(Preference preference, Object newVal) {
                    Set<String> newValSet = (Set) newVal;
                    boolean broadcast = newValSet.contains("BROADCAST");
                    ((Preference) Objects.requireNonNull(deviceActionsWokeUpBroadcast)).setEnabled(broadcast);
                    return true;
                }
            });
        }
        if (deviceActionsWokeUpBroadcast != null) {
            deviceActionsWokeUpBroadcast.setEnabled(deviceActionsWokeUpSelectionBroadcast);
        }
        Set<String> deviceActionsStartNonWearSelection = prefs.getStringSet(DeviceSettingsPreferenceConst.PREF_DEVICE_ACTION_START_NON_WEAR_SELECTIONS, Collections.emptySet());
        Preference deviceActionsStartNonWear = findPreference(DeviceSettingsPreferenceConst.PREF_DEVICE_ACTION_START_NON_WEAR_SELECTIONS);
        final Preference deviceActionsStartNonWearBroadcast = findPreference(DeviceSettingsPreferenceConst.PREF_DEVICE_ACTION_START_NON_WEAR_BROADCAST);
        boolean deviceActionsStartNonWearSelectionBroadcast = deviceActionsStartNonWearSelection.contains("BROADCAST");
        if (deviceActionsStartNonWear != null) {
            deviceActionsStartNonWear.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsFragment.30
                @Override // androidx.preference.Preference.OnPreferenceChangeListener
                public boolean onPreferenceChange(Preference preference, Object newVal) {
                    Set<String> newValSet = (Set) newVal;
                    boolean broadcast = newValSet.contains("BROADCAST");
                    ((Preference) Objects.requireNonNull(deviceActionsStartNonWearBroadcast)).setEnabled(broadcast);
                    return true;
                }
            });
        }
        if (deviceActionsStartNonWearBroadcast != null) {
            deviceActionsStartNonWearBroadcast.setEnabled(deviceActionsStartNonWearSelectionBroadcast);
        }
        Preference activityInDeviceCard = findPreference(DeviceSettingsPreferenceConst.PREFS_ACTIVITY_IN_DEVICE_CARD);
        Preference activityInDeviceSteps = findPreference(DeviceSettingsPreferenceConst.PREFS_ACTIVITY_IN_DEVICE_CARD_STEPS);
        Preference activityInDeviceSleep = findPreference(DeviceSettingsPreferenceConst.PREFS_ACTIVITY_IN_DEVICE_CARD_SLEEP);
        Preference activityInDeviceDistance = findPreference(DeviceSettingsPreferenceConst.PREFS_ACTIVITY_IN_DEVICE_CARD_DISTANCE);
        Preference chartsTabsOrderSelection = findPreference(DeviceSettingsPreferenceConst.PREFS_DEVICE_CHARTS_TABS);
        Preference.OnPreferenceClickListener sendIntentRefreshDeviceListListener = new Preference.OnPreferenceClickListener() { // from class: id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsFragment.31
            @Override // androidx.preference.Preference.OnPreferenceClickListener
            public boolean onPreferenceClick(Preference arg0) {
                Intent refreshIntent = new Intent(DeviceManager.ACTION_REFRESH_DEVICELIST);
                LocalBroadcastManager.getInstance(DeviceSpecificSettingsFragment.this.getContext()).sendBroadcast(refreshIntent);
                return true;
            }
        };
        Preference[] preferencesInControlCenter = {activityInDeviceCard, activityInDeviceSteps, activityInDeviceSleep, activityInDeviceDistance, chartsTabsOrderSelection};
        int length = preferencesInControlCenter.length;
        int i4 = 0;
        while (i4 < length) {
            int i5 = length;
            Preference preferenceInControlCenter = preferencesInControlCenter[i4];
            if (preferenceInControlCenter != null) {
                preferenceInControlCenter.setOnPreferenceClickListener(sendIntentRefreshDeviceListListener);
            }
            i4++;
            length = i5;
        }
        if (chartsTabsOrderSelection != null) {
            ListPreference chartsTabsListPref = (ListPreference) chartsTabsOrderSelection;
            CharSequence[] entries2 = chartsTabsListPref.getEntries();
            CharSequence[] entryValues = chartsTabsListPref.getEntryValues();
            int i6 = 0;
            while (true) {
                Preference activityInDeviceDistance2 = activityInDeviceDistance;
                if (i6 >= entries2.length) {
                    break;
                }
                Preference chartsTabsOrderSelection2 = chartsTabsOrderSelection;
                if ("pai".equals(entryValues[i6].toString())) {
                    entries2[i6] = getString(coordinator.getPaiName());
                    break;
                } else {
                    i6++;
                    activityInDeviceDistance = activityInDeviceDistance2;
                    chartsTabsOrderSelection = chartsTabsOrderSelection2;
                }
            }
            chartsTabsListPref.setEntries(entries2);
        }
        Preference loyaltyCards = findPreference(LoyaltyCardsSettingsConst.PREF_KEY_LOYALTY_CARDS);
        if (loyaltyCards != null) {
            loyaltyCards.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsFragment$$ExternalSyntheticLambda6
                @Override // androidx.preference.Preference.OnPreferenceClickListener
                public final boolean onPreferenceClick(Preference preference) {
                    return DeviceSpecificSettingsFragment.this.m528xeee10238(preference);
                }
            });
        }
        Preference notificationSettings = findPreference(DeviceSettingsPreferenceConst.PREFS_PER_APP_NOTIFICATION_SETTINGS);
        if (notificationSettings != null) {
            notificationSettings.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsFragment$$ExternalSyntheticLambda7
                @Override // androidx.preference.Preference.OnPreferenceClickListener
                public final boolean onPreferenceClick(Preference preference) {
                    return DeviceSpecificSettingsFragment.this.m529x228f2cf9(preference);
                }
            });
        }
        if (this.deviceSpecificSettingsCustomizer != null) {
            this.deviceSpecificSettingsCustomizer.customizeSettings(this, prefs, rootKey);
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$setChangeListener$4$id-icapps-savera-activities-devicesettings-DeviceSpecificSettingsFragment */
    public /* synthetic */ boolean m526x8784acb6(Preference preference, Object newVal) {
        AudioManager audioManager = (AudioManager) requireContext().getSystemService("audio");
        GBApplication.deviceService(this.device).onChangePhoneSilentMode(audioManager.getRingerMode());
        return true;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$setChangeListener$5$id-icapps-savera-activities-devicesettings-DeviceSpecificSettingsFragment */
    public /* synthetic */ boolean m527xbb32d777(Preference preference) {
        Intent intent = new Intent(getContext(), (Class<?>) WidgetScreensListActivity.class);
        intent.putExtra(GBDevice.EXTRA_DEVICE, this.device);
        startActivity(intent);
        return true;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$setChangeListener$6$id-icapps-savera-activities-devicesettings-DeviceSpecificSettingsFragment */
    public /* synthetic */ boolean m528xeee10238(Preference preference) {
        Intent intent = new Intent(getContext(), (Class<?>) LoyaltyCardsSettingsActivity.class);
        intent.putExtra(GBDevice.EXTRA_DEVICE, getDevice());
        startActivity(intent);
        return true;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$setChangeListener$7$id-icapps-savera-activities-devicesettings-DeviceSpecificSettingsFragment */
    public /* synthetic */ boolean m529x228f2cf9(Preference preference) {
        Intent intent = new Intent(getContext(), (Class<?>) AppSpecificNotificationSettingsActivity.class);
        intent.putExtra(GBDevice.EXTRA_DEVICE, getDevice());
        startActivity(intent);
        return true;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static DeviceSpecificSettingsFragment newInstance(GBDevice device, DeviceSettingsActivity.MENU_ENTRY_POINTS applicationSpecificSettings) {
        DeviceCoordinator coordinator = device.getDeviceCoordinator();
        DeviceSpecificSettings deviceSpecificSettings = new DeviceSpecificSettings();
        if (applicationSpecificSettings.equals(DeviceSettingsActivity.MENU_ENTRY_POINTS.AUTH_SETTINGS)) {
            deviceSpecificSettings.addRootScreen(C1661R.xml.devicesettings_pairingkey_explanation);
            for (int s : coordinator.getSupportedDeviceSpecificAuthenticationSettings()) {
                deviceSpecificSettings.addRootScreen(s);
            }
        } else {
            if (coordinator.getSupportedLanguageSettings(device) != null) {
                deviceSpecificSettings.addRootScreen(C1661R.xml.devicesettings_language_generic);
            }
            DeviceSpecificSettings coordinatorDeviceSettings = coordinator.getDeviceSpecificSettings(device);
            if (coordinatorDeviceSettings != null) {
                deviceSpecificSettings.mergeFrom(coordinatorDeviceSettings);
            }
            int[] supportedAuthSettings = coordinator.getSupportedDeviceSpecificAuthenticationSettings();
            if (supportedAuthSettings != null && supportedAuthSettings.length > 0) {
                deviceSpecificSettings.addRootScreen(DeviceSpecificSettingsScreen.AUTHENTICATION, supportedAuthSettings);
            }
            deviceSpecificSettings.addRootScreen(DeviceSpecificSettingsScreen.CONNECTION, coordinator.getSupportedDeviceSpecificConnectionSettings());
            if (coordinator.getBatteryCount() > 0) {
                deviceSpecificSettings.addRootScreen(DeviceSpecificSettingsScreen.BATTERY);
            }
            if (coordinator.supportsActivityTracking()) {
                deviceSpecificSettings.addRootScreen(DeviceSpecificSettingsScreen.ACTIVITY_INFO, C1661R.xml.devicesettings_chartstabs, C1661R.xml.devicesettings_device_card_activity_card_preferences);
            }
            deviceSpecificSettings.addRootScreen(DeviceSpecificSettingsScreen.DEVELOPER, C1661R.xml.devicesettings_settings_third_party_apps);
            if (coordinator.getConnectionType().usesBluetoothLE()) {
                deviceSpecificSettings.addRootScreen(DeviceSpecificSettingsScreen.DEVELOPER, C1661R.xml.devicesettings_ble_api);
            }
        }
        DeviceSpecificSettingsCustomizer deviceSpecificSettingsCustomizer = coordinator.getDeviceSpecificSettingsCustomizer(device);
        String settingsFileSuffix = device.getAddress();
        DeviceSpecificSettingsFragment fragment = new DeviceSpecificSettingsFragment();
        fragment.setSettingsFileSuffix(settingsFileSuffix);
        fragment.setDeviceSpecificSettings(deviceSpecificSettings);
        fragment.setDeviceSpecificSettingsCustomizer(deviceSpecificSettingsCustomizer);
        fragment.setDevice(device);
        return fragment;
    }

    @Override // id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsHandler
    public void addPreferenceHandlerFor(String preferenceKey) {
        addPreferenceHandlerFor(preferenceKey, null);
    }

    @Override // id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsHandler
    public void addPreferenceHandlerFor(final String preferenceKey, final Preference.OnPreferenceChangeListener extraListener) {
        Preference pref = findPreference(preferenceKey);
        if (pref != null) {
            pref.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsFragment.32
                @Override // androidx.preference.Preference.OnPreferenceChangeListener
                public boolean onPreferenceChange(Preference preference, Object newVal) {
                    DeviceSpecificSettingsFragment.this.notifyPreferenceChanged(preferenceKey);
                    if (extraListener != null) {
                        return extraListener.onPreferenceChange(preference, newVal);
                    }
                    return true;
                }
            });
        }
    }

    @Override // id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsHandler
    public GBDevice getDevice() {
        return this.device;
    }

    @Override // id.icapps.savera.activities.AbstractPreferenceFragment
    protected Set<String> getPreferenceKeysWithSummary() {
        Set<String> keysWithSummary = new HashSet<>();
        keysWithSummary.add(DeviceSettingsPreferenceConst.PREF_INACTIVITY_THRESHOLD);
        keysWithSummary.add(DeviceSettingsPreferenceConst.PREF_DEVICE_ACTION_FELL_SLEEP_SELECTIONS);
        keysWithSummary.add(DeviceSettingsPreferenceConst.PREF_DEVICE_ACTION_START_NON_WEAR_SELECTIONS);
        keysWithSummary.add(DeviceSettingsPreferenceConst.PREF_DEVICE_ACTION_WOKE_UP_SELECTIONS);
        if (this.deviceSpecificSettingsCustomizer != null) {
            keysWithSummary.addAll(this.deviceSpecificSettingsCustomizer.getPreferenceKeysWithSummary());
        }
        return keysWithSummary;
    }

    @Override // id.icapps.savera.activities.AbstractPreferenceFragment
    protected void onSharedPreferenceChanged(Preference preference) {
        if (this.deviceSpecificSettingsCustomizer != null) {
            this.deviceSpecificSettingsCustomizer.onPreferenceChange(preference, this);
        }
    }
}
