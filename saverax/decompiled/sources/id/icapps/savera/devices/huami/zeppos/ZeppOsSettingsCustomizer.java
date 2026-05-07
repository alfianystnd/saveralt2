package id.icapps.savera.devices.huami.zeppos;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.preference.EditTextPreference;
import androidx.preference.ListPreference;
import androidx.preference.Preference;
import id.icapps.savera.C1661R;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.activities.devicesettings.DeviceSettingsUtils;
import id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsHandler;
import id.icapps.savera.activities.loyaltycards.LoyaltyCardsSettingsConst;
import id.icapps.savera.capabilities.GpsCapability;
import id.icapps.savera.devices.huami.HuamiConst;
import id.icapps.savera.devices.huami.HuamiSettingsCustomizer;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.service.devices.huami.HuamiVibrationPatternNotificationType;
import id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsConfigService;
import id.icapps.savera.util.Prefs;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes9.dex */
public class ZeppOsSettingsCustomizer extends HuamiSettingsCustomizer {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) ZeppOsSettingsCustomizer.class);
    public static final Parcelable.Creator<ZeppOsSettingsCustomizer> CREATOR = new Parcelable.Creator<ZeppOsSettingsCustomizer>() { // from class: id.icapps.savera.devices.huami.zeppos.ZeppOsSettingsCustomizer.2
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public ZeppOsSettingsCustomizer createFromParcel(Parcel in) {
            GBDevice device = (GBDevice) in.readParcelable(ZeppOsSettingsCustomizer.class.getClassLoader());
            List<HuamiVibrationPatternNotificationType> vibrationPatternNotificationTypes = new ArrayList<>();
            in.readList(vibrationPatternNotificationTypes, HuamiVibrationPatternNotificationType.class.getClassLoader());
            return new ZeppOsSettingsCustomizer(device, vibrationPatternNotificationTypes);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public ZeppOsSettingsCustomizer[] newArray(int size) {
            return new ZeppOsSettingsCustomizer[size];
        }
    };

    public ZeppOsSettingsCustomizer(GBDevice device, List<HuamiVibrationPatternNotificationType> vibrationPatternNotificationTypes) {
        super(device, vibrationPatternNotificationTypes);
    }

    @Override // id.icapps.savera.devices.huami.HuamiSettingsCustomizer, id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsCustomizer
    public void customizeSettings(DeviceSpecificSettingsHandler handler, Prefs prefs, String rootKey) {
        super.customizeSettings(handler, prefs, rootKey);
        DeviceSettingsUtils.populateOrHideListPreference(HuamiConst.PREF_DISPLAY_ITEMS_SORTABLE, handler, prefs);
        DeviceSettingsUtils.populateOrHideListPreference(HuamiConst.PREF_SHORTCUTS_SORTABLE, handler, prefs);
        DeviceSettingsUtils.populateOrHideListPreference(HuamiConst.PREF_CONTROL_CENTER_SORTABLE, handler, prefs);
        DeviceSettingsUtils.populateOrHideListPreference(DeviceSettingsPreferenceConst.SHORTCUT_CARDS_SORTABLE, handler, prefs);
        DeviceSettingsUtils.populateOrHideListPreference(DeviceSettingsPreferenceConst.PREF_WATCHFACE, handler, prefs);
        DeviceSettingsUtils.populateOrHideListPreference(DeviceSettingsPreferenceConst.MORNING_UPDATES_CATEGORIES_SORTABLE, handler, prefs);
        DeviceSettingsUtils.populateOrHideListPreference(DeviceSettingsPreferenceConst.PREF_VOICE_SERVICE_LANGUAGE, handler, prefs);
        for (ZeppOsConfigService.ConfigArg config : ZeppOsConfigService.ConfigArg.values()) {
            if (config.getPrefKey() != null) {
                ZeppOsConfigService.ConfigType configType = config.getConfigType(null);
                if (configType == null) {
                    LOG.error("configType is null - this should never happen");
                    return;
                }
                switch (configType) {
                    case BYTE:
                    case BYTE_LIST:
                    case STRING_LIST:
                        DeviceSettingsUtils.populateOrHideListPreference(config.getPrefKey(), handler, prefs);
                        break;
                    case SHORT:
                    case INT:
                        hidePrefIfNoConfigSupported(handler, prefs, config.getPrefKey(), config.name());
                        enforceMinMax(handler, prefs, config);
                        break;
                    default:
                        hidePrefIfNoConfigSupported(handler, prefs, config.getPrefKey(), config.name());
                        break;
                }
            }
        }
        Map<String, List<String>> configScreens = new HashMap<String, List<String>>() { // from class: id.icapps.savera.devices.huami.zeppos.ZeppOsSettingsCustomizer.1
            {
                put(DeviceSettingsPreferenceConst.PREF_SCREEN_NIGHT_MODE, Arrays.asList(ZeppOsConfigService.ConfigArg.NIGHT_MODE_MODE.name(), ZeppOsConfigService.ConfigArg.NIGHT_MODE_SCHEDULED_START.name(), ZeppOsConfigService.ConfigArg.NIGHT_MODE_SCHEDULED_END.name()));
                put(DeviceSettingsPreferenceConst.PREF_SCREEN_SLEEP_MODE, Arrays.asList(ZeppOsConfigService.ConfigArg.SLEEP_MODE_SLEEP_SCREEN.name(), ZeppOsConfigService.ConfigArg.SLEEP_MODE_SMART_ENABLE.name()));
                put(DeviceSettingsPreferenceConst.PREF_SCREEN_LIFT_WRIST, Arrays.asList(ZeppOsConfigService.ConfigArg.LIFT_WRIST_MODE.name(), ZeppOsConfigService.ConfigArg.LIFT_WRIST_SCHEDULED_START.name(), ZeppOsConfigService.ConfigArg.LIFT_WRIST_SCHEDULED_END.name(), ZeppOsConfigService.ConfigArg.LIFT_WRIST_RESPONSE_SENSITIVITY.name()));
                put(DeviceSettingsPreferenceConst.PREF_SCREEN_PASSWORD, Arrays.asList(ZeppOsConfigService.ConfigArg.PASSWORD_ENABLED.name(), ZeppOsConfigService.ConfigArg.PASSWORD_TEXT.name()));
                put(DeviceSettingsPreferenceConst.PREF_SCREEN_ALWAYS_ON_DISPLAY, Arrays.asList(ZeppOsConfigService.ConfigArg.ALWAYS_ON_DISPLAY_MODE.name(), ZeppOsConfigService.ConfigArg.ALWAYS_ON_DISPLAY_SCHEDULED_START.name(), ZeppOsConfigService.ConfigArg.ALWAYS_ON_DISPLAY_SCHEDULED_END.name(), ZeppOsConfigService.ConfigArg.ALWAYS_ON_DISPLAY_FOLLOW_WATCHFACE.name(), ZeppOsConfigService.ConfigArg.ALWAYS_ON_DISPLAY_STYLE.name()));
                put(DeviceSettingsPreferenceConst.PREF_SCREEN_AUTO_BRIGHTNESS, Arrays.asList(ZeppOsConfigService.ConfigArg.SCREEN_AUTO_BRIGHTNESS.name()));
                put(DeviceSettingsPreferenceConst.PREF_SCREEN_HEARTRATE_MONITORING, Arrays.asList(ZeppOsConfigService.ConfigArg.HEART_RATE_ALL_DAY_MONITORING.name(), ZeppOsConfigService.ConfigArg.HEART_RATE_HIGH_ALERTS.name(), ZeppOsConfigService.ConfigArg.HEART_RATE_LOW_ALERTS.name(), ZeppOsConfigService.ConfigArg.HEART_RATE_ACTIVITY_MONITORING.name(), ZeppOsConfigService.ConfigArg.SLEEP_HIGH_ACCURACY_MONITORING.name(), ZeppOsConfigService.ConfigArg.SLEEP_BREATHING_QUALITY_MONITORING.name(), ZeppOsConfigService.ConfigArg.STRESS_MONITORING.name(), ZeppOsConfigService.ConfigArg.STRESS_RELAXATION_REMINDER.name(), ZeppOsConfigService.ConfigArg.SPO2_ALL_DAY_MONITORING.name(), ZeppOsConfigService.ConfigArg.SPO2_LOW_ALERT.name()));
                put(DeviceSettingsPreferenceConst.PREF_SCREEN_INACTIVITY_EXTENDED, Arrays.asList(ZeppOsConfigService.ConfigArg.INACTIVITY_WARNINGS_ENABLED.name(), ZeppOsConfigService.ConfigArg.INACTIVITY_WARNINGS_SCHEDULED_START.name(), ZeppOsConfigService.ConfigArg.INACTIVITY_WARNINGS_SCHEDULED_END.name(), ZeppOsConfigService.ConfigArg.INACTIVITY_WARNINGS_DND_ENABLED.name(), ZeppOsConfigService.ConfigArg.INACTIVITY_WARNINGS_DND_SCHEDULED_START.name(), ZeppOsConfigService.ConfigArg.INACTIVITY_WARNINGS_DND_SCHEDULED_END.name()));
                put(DeviceSettingsPreferenceConst.PREF_HEADER_GPS, Arrays.asList(ZeppOsConfigService.ConfigArg.WORKOUT_GPS_PRESET.name(), ZeppOsConfigService.ConfigArg.WORKOUT_GPS_BAND.name(), ZeppOsConfigService.ConfigArg.WORKOUT_GPS_COMBINATION.name(), ZeppOsConfigService.ConfigArg.WORKOUT_GPS_SATELLITE_SEARCH.name(), ZeppOsConfigService.ConfigArg.WORKOUT_AGPS_EXPIRY_REMINDER_ENABLED.name(), ZeppOsConfigService.ConfigArg.WORKOUT_AGPS_EXPIRY_REMINDER_TIME.name()));
                put(DeviceSettingsPreferenceConst.PREF_SCREEN_SOUND_AND_VIBRATION, Arrays.asList(ZeppOsConfigService.ConfigArg.VOLUME.name(), ZeppOsConfigService.ConfigArg.CROWN_VIBRATION.name(), ZeppOsConfigService.ConfigArg.ALERT_TONE.name(), ZeppOsConfigService.ConfigArg.COVER_TO_MUTE.name(), ZeppOsConfigService.ConfigArg.VIBRATE_FOR_ALERT.name(), ZeppOsConfigService.ConfigArg.TEXT_TO_SPEECH.name()));
                put(DeviceSettingsPreferenceConst.PREF_SCREEN_DO_NOT_DISTURB, Arrays.asList(ZeppOsConfigService.ConfigArg.DND_MODE.name(), ZeppOsConfigService.ConfigArg.DND_SCHEDULED_START.name(), ZeppOsConfigService.ConfigArg.DND_SCHEDULED_END.name()));
                put(DeviceSettingsPreferenceConst.PREF_HEADER_WORKOUT_DETECTION, Arrays.asList(ZeppOsConfigService.ConfigArg.WORKOUT_DETECTION_CATEGORY.name(), ZeppOsConfigService.ConfigArg.WORKOUT_DETECTION_ALERT.name(), ZeppOsConfigService.ConfigArg.WORKOUT_DETECTION_SENSITIVITY.name()));
                put(DeviceSettingsPreferenceConst.PREF_SCREEN_OFFLINE_VOICE, Arrays.asList(ZeppOsConfigService.ConfigArg.OFFLINE_VOICE_RESPOND_TURN_WRIST.name(), ZeppOsConfigService.ConfigArg.OFFLINE_VOICE_RESPOND_SCREEN_ON.name(), ZeppOsConfigService.ConfigArg.OFFLINE_VOICE_RESPONSE_DURING_SCREEN_LIGHTING.name(), ZeppOsConfigService.ConfigArg.OFFLINE_VOICE_LANGUAGE.name()));
                put(DeviceSettingsPreferenceConst.PREF_SCREEN_MORNING_UPDATES, Arrays.asList(DeviceSettingsPreferenceConst.MORNING_UPDATES_ENABLED, DeviceSettingsPreferenceConst.MORNING_UPDATES_CATEGORIES_SORTABLE));
            }
        };
        for (Map.Entry<String, List<String>> configScreen : configScreens.entrySet()) {
            hidePrefIfNoConfigSupported(handler, prefs, configScreen.getKey(), (String[]) configScreen.getValue().toArray(new String[0]));
        }
        DeviceSettingsUtils.hidePrefIfNoneVisible(handler, DeviceSettingsPreferenceConst.PREF_HEADER_APPS, Arrays.asList(LoyaltyCardsSettingsConst.PREF_KEY_LOYALTY_CARDS));
        DeviceSettingsUtils.hidePrefIfNoneVisible(handler, DeviceSettingsPreferenceConst.PREF_HEADER_TIME, Arrays.asList(DeviceSettingsPreferenceConst.PREF_TIMEFORMAT, DeviceSettingsPreferenceConst.PREF_DATEFORMAT, DeviceSettingsPreferenceConst.PREF_WORLD_CLOCKS));
        DeviceSettingsUtils.hidePrefIfNoneVisible(handler, DeviceSettingsPreferenceConst.PREF_HEADER_DISPLAY, Arrays.asList(HuamiConst.PREF_DISPLAY_ITEMS_SORTABLE, HuamiConst.PREF_SHORTCUTS_SORTABLE, HuamiConst.PREF_CONTROL_CENTER_SORTABLE, DeviceSettingsPreferenceConst.PREF_SCREEN_NIGHT_MODE, DeviceSettingsPreferenceConst.PREF_SCREEN_SLEEP_MODE, DeviceSettingsPreferenceConst.PREF_SCREEN_LIFT_WRIST, DeviceSettingsPreferenceConst.PREF_SCREEN_PASSWORD, DeviceSettingsPreferenceConst.PREF_SCREEN_ALWAYS_ON_DISPLAY, DeviceSettingsPreferenceConst.PREF_SCREEN_TIMEOUT, DeviceSettingsPreferenceConst.PREF_SCREEN_AUTO_BRIGHTNESS, DeviceSettingsPreferenceConst.PREF_SCREEN_BRIGHTNESS));
        DeviceSettingsUtils.hidePrefIfNoneVisible(handler, DeviceSettingsPreferenceConst.PREF_HEADER_HEALTH, Arrays.asList(DeviceSettingsPreferenceConst.PREF_SCREEN_HEARTRATE_MONITORING, DeviceSettingsPreferenceConst.PREF_SCREEN_INACTIVITY_EXTENDED, DeviceSettingsPreferenceConst.PREF_USER_FITNESS_GOAL_NOTIFICATION));
        DeviceSettingsUtils.hidePrefIfNoneVisible(handler, DeviceSettingsPreferenceConst.PREF_HEADER_WORKOUT, Arrays.asList(DeviceSettingsPreferenceConst.PREF_HEADER_GPS, DeviceSettingsPreferenceConst.PREF_WORKOUT_START_ON_PHONE, DeviceSettingsPreferenceConst.PREF_WORKOUT_SEND_GPS_TO_BAND, DeviceSettingsPreferenceConst.PREF_HEADER_WORKOUT_DETECTION, DeviceSettingsPreferenceConst.PREF_WORKOUT_KEEP_SCREEN_ON));
        DeviceSettingsUtils.hidePrefIfNoneVisible(handler, DeviceSettingsPreferenceConst.PREF_HEADER_AGPS, Arrays.asList(DeviceSettingsPreferenceConst.PREF_AGPS_EXPIRY_REMINDER_ENABLED, DeviceSettingsPreferenceConst.PREF_AGPS_EXPIRY_REMINDER_TIME, DeviceSettingsPreferenceConst.PREF_AGPS_UPDATE_TIME, DeviceSettingsPreferenceConst.PREF_AGPS_EXPIRE_TIME));
        setupGpsPreference(handler, prefs);
        setupButtonClickPreferences(handler);
    }

    @Override // id.icapps.savera.devices.huami.HuamiSettingsCustomizer, id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsCustomizer
    public Set<String> getPreferenceKeysWithSummary() {
        Set<String> preferenceKeysWithSummary = super.getPreferenceKeysWithSummary();
        preferenceKeysWithSummary.add(DeviceSettingsPreferenceConst.WIFI_HOTSPOT_SSID);
        preferenceKeysWithSummary.add(DeviceSettingsPreferenceConst.WIFI_HOTSPOT_PASSWORD);
        preferenceKeysWithSummary.add(DeviceSettingsPreferenceConst.WIFI_HOTSPOT_STATUS);
        preferenceKeysWithSummary.add(DeviceSettingsPreferenceConst.FTP_SERVER_ROOT_DIR);
        preferenceKeysWithSummary.add(DeviceSettingsPreferenceConst.FTP_SERVER_ADDRESS);
        preferenceKeysWithSummary.add(DeviceSettingsPreferenceConst.FTP_SERVER_USERNAME);
        preferenceKeysWithSummary.add(DeviceSettingsPreferenceConst.FTP_SERVER_STATUS);
        return preferenceKeysWithSummary;
    }

    private void setupGpsPreference(DeviceSpecificSettingsHandler handler, Prefs prefs) {
        ListPreference prefGpsPreset = (ListPreference) handler.findPreference(DeviceSettingsPreferenceConst.PREF_GPS_MODE_PRESET);
        final ListPreference prefGpsBand = (ListPreference) handler.findPreference(DeviceSettingsPreferenceConst.PREF_GPS_BAND);
        final ListPreference prefGpsCombination = (ListPreference) handler.findPreference(DeviceSettingsPreferenceConst.PREF_GPS_COMBINATION);
        final ListPreference prefGpsSatelliteSearch = (ListPreference) handler.findPreference(DeviceSettingsPreferenceConst.PREF_GPS_SATELLITE_SEARCH);
        if (prefGpsPreset != null) {
            Preference.OnPreferenceChangeListener onGpsPresetUpdated = new Preference.OnPreferenceChangeListener() { // from class: id.icapps.savera.devices.huami.zeppos.ZeppOsSettingsCustomizer$$ExternalSyntheticLambda0
                @Override // androidx.preference.Preference.OnPreferenceChangeListener
                public final boolean onPreferenceChange(Preference preference, Object obj) {
                    return ZeppOsSettingsCustomizer.lambda$setupGpsPreference$0(ListPreference.this, prefGpsCombination, prefGpsSatelliteSearch, preference, obj);
                }
            };
            handler.addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_GPS_MODE_PRESET, onGpsPresetUpdated);
            onGpsPresetUpdated.onPreferenceChange(prefGpsPreset, prefGpsPreset.getValue());
        }
        if (prefGpsBand != null && prefGpsCombination != null) {
            Preference.OnPreferenceChangeListener onGpsBandUpdate = new Preference.OnPreferenceChangeListener() { // from class: id.icapps.savera.devices.huami.zeppos.ZeppOsSettingsCustomizer$$ExternalSyntheticLambda1
                @Override // androidx.preference.Preference.OnPreferenceChangeListener
                public final boolean onPreferenceChange(Preference preference, Object obj) {
                    return ZeppOsSettingsCustomizer.lambda$setupGpsPreference$1(ListPreference.this, preference, obj);
                }
            };
            handler.addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_GPS_BAND, onGpsBandUpdate);
            boolean isCustomPreset = prefGpsPreset != null && GpsCapability.Preset.CUSTOM.name().toLowerCase(Locale.ROOT).equals(prefGpsPreset.getValue());
            if (isCustomPreset) {
                onGpsBandUpdate.onPreferenceChange(prefGpsPreset, prefGpsBand.getValue());
            }
        }
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        Preference prefAgpsUpdateTime = handler.findPreference(DeviceSettingsPreferenceConst.PREF_AGPS_UPDATE_TIME);
        if (prefAgpsUpdateTime != null) {
            long ts = prefs.getLong(DeviceSettingsPreferenceConst.PREF_AGPS_UPDATE_TIME, 0L);
            if (ts > 0) {
                prefAgpsUpdateTime.setSummary(sdf.format(new Date(ts)));
            } else {
                prefAgpsUpdateTime.setSummary(handler.getContext().getString(C1661R.string.unknown));
            }
        }
        Preference prefAgpsExpireTime = handler.findPreference(DeviceSettingsPreferenceConst.PREF_AGPS_EXPIRE_TIME);
        if (prefAgpsExpireTime != null) {
            long ts2 = prefs.getLong(DeviceSettingsPreferenceConst.PREF_AGPS_EXPIRE_TIME, 0L);
            if (ts2 > 0) {
                prefAgpsExpireTime.setSummary(sdf.format(new Date(ts2)));
            } else {
                prefAgpsExpireTime.setSummary(handler.getContext().getString(C1661R.string.unknown));
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ boolean lambda$setupGpsPreference$0(ListPreference prefGpsBand, ListPreference prefGpsCombination, ListPreference prefGpsSatelliteSearch, Preference preference, Object newVal) {
        GpsCapability.Band presetBand;
        GpsCapability.Combination presetCombination;
        GpsCapability.SatelliteSearch presetSatelliteSearch;
        boolean isCustomPreset = GpsCapability.Preset.CUSTOM.name().toLowerCase(Locale.ROOT).equals(newVal);
        GpsCapability.Preset preset = GpsCapability.Preset.valueOf(newVal.toString().toUpperCase(Locale.ROOT));
        switch (preset) {
            case ACCURACY:
                presetBand = GpsCapability.Band.DUAL_BAND;
                presetCombination = GpsCapability.Combination.ALL_SATELLITES;
                presetSatelliteSearch = GpsCapability.SatelliteSearch.ACCURACY_FIRST;
                break;
            case BALANCED:
                presetBand = GpsCapability.Band.SINGLE_BAND;
                presetCombination = GpsCapability.Combination.GPS_BDS;
                presetSatelliteSearch = GpsCapability.SatelliteSearch.ACCURACY_FIRST;
                break;
            case POWER_SAVING:
                presetBand = GpsCapability.Band.SINGLE_BAND;
                presetCombination = GpsCapability.Combination.LOW_POWER_GPS;
                presetSatelliteSearch = GpsCapability.SatelliteSearch.SPEED_FIRST;
                break;
            default:
                presetBand = null;
                presetCombination = null;
                presetSatelliteSearch = null;
                break;
        }
        if (prefGpsBand != null) {
            prefGpsBand.setEnabled(isCustomPreset);
            if (!isCustomPreset && presetBand != null) {
                prefGpsBand.setValue(presetBand.name().toLowerCase(Locale.ROOT));
            }
        }
        if (prefGpsCombination != null) {
            prefGpsCombination.setEnabled(isCustomPreset);
            if (!isCustomPreset && presetBand != null) {
                prefGpsCombination.setValue(presetCombination.name().toLowerCase(Locale.ROOT));
            }
        }
        if (prefGpsSatelliteSearch != null) {
            prefGpsSatelliteSearch.setEnabled(isCustomPreset);
            if (!isCustomPreset && presetBand != null) {
                prefGpsSatelliteSearch.setValue(presetSatelliteSearch.name().toLowerCase(Locale.ROOT));
                return true;
            }
            return true;
        }
        return true;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ boolean lambda$setupGpsPreference$1(ListPreference prefGpsCombination, Preference preference, Object newVal) {
        boolean isSingleBand = GpsCapability.Band.SINGLE_BAND.name().toLowerCase(Locale.ROOT).equals(newVal);
        prefGpsCombination.setEnabled(isSingleBand);
        return true;
    }

    private void setupButtonClickPreferences(final DeviceSpecificSettingsHandler handler) {
        List<Preference> wifiFtpButtons = Arrays.asList(handler.findPreference(DeviceSettingsPreferenceConst.PREF_BLUETOOTH_CALLS_PAIR), handler.findPreference(DeviceSettingsPreferenceConst.PREF_APP_LOGS_START), handler.findPreference(DeviceSettingsPreferenceConst.PREF_APP_LOGS_STOP), handler.findPreference(DeviceSettingsPreferenceConst.WIFI_HOTSPOT_START), handler.findPreference(DeviceSettingsPreferenceConst.WIFI_HOTSPOT_STOP), handler.findPreference(DeviceSettingsPreferenceConst.FTP_SERVER_START), handler.findPreference(DeviceSettingsPreferenceConst.FTP_SERVER_STOP), handler.findPreference("zepp_os_alexa_btn_trigger"), handler.findPreference("zepp_os_alexa_btn_send_simple"), handler.findPreference("zepp_os_alexa_btn_send_complex"));
        for (final Preference btn : wifiFtpButtons) {
            if (btn != null) {
                btn.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: id.icapps.savera.devices.huami.zeppos.ZeppOsSettingsCustomizer$$ExternalSyntheticLambda2
                    @Override // androidx.preference.Preference.OnPreferenceClickListener
                    public final boolean onPreferenceClick(Preference preference) {
                        return ZeppOsSettingsCustomizer.lambda$setupButtonClickPreferences$2(DeviceSpecificSettingsHandler.this, btn, preference);
                    }
                });
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ boolean lambda$setupButtonClickPreferences$2(DeviceSpecificSettingsHandler handler, Preference btn, Preference preference) {
        handler.notifyPreferenceChanged(btn.getKey());
        return true;
    }

    private void hidePrefIfNoConfigSupported(DeviceSpecificSettingsHandler handler, Prefs prefs, String prefToHide, String... supportedPref) {
        Preference pref = handler.findPreference(prefToHide);
        if (pref == null) {
            return;
        }
        for (String prefKey : supportedPref) {
            boolean deviceHasConfig = prefs.getBoolean(DeviceSettingsUtils.getPrefKnownConfig(prefKey), false);
            if (deviceHasConfig) {
                return;
            }
        }
        pref.setVisible(false);
    }

    private void enforceMinMax(DeviceSpecificSettingsHandler handler, Prefs prefs, ZeppOsConfigService.ConfigArg config) {
        String prefKey = config.getPrefKey();
        Preference pref = handler.findPreference(prefKey);
        if (pref == null || !(pref instanceof EditTextPreference)) {
            return;
        }
        int minValue = prefs.getInt(ZeppOsConfigService.getPrefMinKey(prefKey), Integer.MAX_VALUE);
        if (minValue == Integer.MAX_VALUE) {
            LOG.warn("Missing min value for {}", prefKey);
            return;
        }
        int maxValue = prefs.getInt(ZeppOsConfigService.getPrefMaxKey(prefKey), Integer.MIN_VALUE);
        if (maxValue == Integer.MAX_VALUE) {
            LOG.warn("Missing max value for {}", prefKey);
        } else {
            DeviceSettingsUtils.enforceMinMax((EditTextPreference) pref, minValue, maxValue);
        }
    }
}
