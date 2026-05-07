package id.icapps.savera.devices.huami;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.preference.Preference;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsCustomizer;
import id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsHandler;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.service.devices.huami.HuamiVibrationPatternNotificationType;
import id.icapps.savera.util.Prefs;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/* loaded from: classes4.dex */
public class HuamiSettingsCustomizer implements DeviceSpecificSettingsCustomizer {
    public static final Parcelable.Creator<HuamiSettingsCustomizer> CREATOR = new Parcelable.Creator<HuamiSettingsCustomizer>() { // from class: id.icapps.savera.devices.huami.HuamiSettingsCustomizer.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public HuamiSettingsCustomizer createFromParcel(Parcel in) {
            GBDevice device = (GBDevice) in.readParcelable(HuamiSettingsCustomizer.class.getClassLoader());
            List<HuamiVibrationPatternNotificationType> vibrationPatternNotificationTypes = new ArrayList<>();
            in.readList(vibrationPatternNotificationTypes, HuamiVibrationPatternNotificationType.class.getClassLoader());
            return new HuamiSettingsCustomizer(device, vibrationPatternNotificationTypes);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public HuamiSettingsCustomizer[] newArray(int size) {
            return new HuamiSettingsCustomizer[size];
        }
    };
    final GBDevice device;
    final List<HuamiVibrationPatternNotificationType> vibrationPatternNotificationTypes;

    public HuamiSettingsCustomizer(GBDevice device, List<HuamiVibrationPatternNotificationType> vibrationPatternNotificationTypes) {
        this.device = device;
        this.vibrationPatternNotificationTypes = vibrationPatternNotificationTypes;
    }

    @Override // id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsCustomizer
    public void onPreferenceChange(Preference preference, DeviceSpecificSettingsHandler handler) {
    }

    @Override // id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsCustomizer
    public void customizeSettings(DeviceSpecificSettingsHandler handler, Prefs prefs, String rootKey) {
        final HuamiSettingsCustomizer huamiSettingsCustomizer = this;
        Preference hrAlertActivePref = handler.findPreference(DeviceSettingsPreferenceConst.PREF_HEARTRATE_ALERT_ACTIVE_HIGH_THRESHOLD);
        boolean z = false;
        if (hrAlertActivePref != null) {
            hrAlertActivePref.setVisible(false);
        }
        HuamiVibrationPatternNotificationType[] values = HuamiVibrationPatternNotificationType.values();
        int length = values.length;
        int i = 0;
        while (i < length) {
            HuamiVibrationPatternNotificationType notificationType = values[i];
            String typeKey = notificationType.name().toLowerCase(Locale.ROOT);
            if (!huamiSettingsCustomizer.vibrationPatternNotificationTypes.contains(notificationType)) {
                String screenKey = HuamiConst.PREF_HUAMI_VIBRATION_PROFILE_KEY_PREFIX + typeKey;
                Preference pref = handler.findPreference(screenKey);
                if (pref != null) {
                    pref.setVisible(z);
                }
            } else {
                handler.addPreferenceHandlerFor(HuamiConst.PREF_HUAMI_VIBRATION_PROFILE_PREFIX + typeKey);
                handler.addPreferenceHandlerFor(HuamiConst.PREF_HUAMI_VIBRATION_COUNT_PREFIX + typeKey);
                handler.setInputTypeFor(HuamiConst.PREF_HUAMI_VIBRATION_COUNT_PREFIX + typeKey, 2);
                final String tryPrefKey = HuamiConst.PREF_HUAMI_VIBRATION_TRY_PREFIX + typeKey;
                Preference tryPref = handler.findPreference(tryPrefKey);
                if (tryPref != null) {
                    tryPref.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: id.icapps.savera.devices.huami.HuamiSettingsCustomizer$$ExternalSyntheticLambda0
                        @Override // androidx.preference.Preference.OnPreferenceClickListener
                        public final boolean onPreferenceClick(Preference preference) {
                            return HuamiSettingsCustomizer.this.m668xf8f41312(tryPrefKey, preference);
                        }
                    });
                }
                String profilePrefKey = HuamiConst.PREF_HUAMI_VIBRATION_PROFILE_PREFIX + typeKey;
                String countPrefKey = HuamiConst.PREF_HUAMI_VIBRATION_COUNT_PREFIX + typeKey;
                final Preference countPref = handler.findPreference(countPrefKey);
                Preference.OnPreferenceChangeListener profilePrefListener = new Preference.OnPreferenceChangeListener() { // from class: id.icapps.savera.devices.huami.HuamiSettingsCustomizer$$ExternalSyntheticLambda1
                    @Override // androidx.preference.Preference.OnPreferenceChangeListener
                    public final boolean onPreferenceChange(Preference preference, Object obj) {
                        return HuamiSettingsCustomizer.lambda$customizeSettings$1(Preference.this, preference, obj);
                    }
                };
                profilePrefListener.onPreferenceChange(null, prefs.getString(profilePrefKey, "default"));
                handler.addPreferenceHandlerFor(profilePrefKey, profilePrefListener);
            }
            i++;
            z = false;
            huamiSettingsCustomizer = this;
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$customizeSettings$0$id-icapps-savera-devices-huami-HuamiSettingsCustomizer, reason: not valid java name */
    public /* synthetic */ boolean m668xf8f41312(String tryPrefKey, Preference preference) {
        GBApplication.deviceService(this.device).onSendConfiguration(tryPrefKey);
        return true;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ boolean lambda$customizeSettings$1(Preference countPref, Preference preference, Object newValue) {
        if (countPref != null) {
            countPref.setEnabled(!"default".equals(newValue));
        }
        return true;
    }

    @Override // id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsCustomizer
    public Set<String> getPreferenceKeysWithSummary() {
        return new HashSet();
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeParcelable(this.device, 0);
        dest.writeList(this.vibrationPatternNotificationTypes);
    }
}
