package id.icapps.savera.devices.soundcore.motion300;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.preference.ListPreference;
import androidx.preference.Preference;
import androidx.preference.SeekBarPreference;
import id.icapps.savera.R;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsCustomizer;
import id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsHandler;
import id.icapps.savera.devices.miband.MiBandConst;
import id.icapps.savera.service.devices.soundcore.motion300.SoundcoreMotion300Protocol;
import id.icapps.savera.util.Prefs;
import java.util.Collections;
import java.util.Set;

/* loaded from: classes7.dex */
public class SoundcoreMotion300SettingsCustomizer implements DeviceSpecificSettingsCustomizer {
    public static final Parcelable.Creator<SoundcoreMotion300SettingsCustomizer> CREATOR = new Parcelable.Creator<SoundcoreMotion300SettingsCustomizer>() { // from class: id.icapps.savera.devices.soundcore.motion300.SoundcoreMotion300SettingsCustomizer.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public SoundcoreMotion300SettingsCustomizer createFromParcel(Parcel in) {
            return new SoundcoreMotion300SettingsCustomizer();
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public SoundcoreMotion300SettingsCustomizer[] newArray(int size) {
            return new SoundcoreMotion300SettingsCustomizer[size];
        }
    };

    @Override // id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsCustomizer
    public void onPreferenceChange(Preference preference, DeviceSpecificSettingsHandler handler) {
        CharSequence preset;
        if (!preference.getKey().equals(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_EQUALIZER_PRESET) || (preset = ((ListPreference) preference).getEntry()) == null) {
            return;
        }
        Preference pref = handler.findPreference(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_EQUALIZER_CUSTOM);
        boolean customEnabled = preset.toString().equals(handler.getContext().getString(R.string.custom));
        if (pref != null) {
            pref.setEnabled(customEnabled);
        }
    }

    @Override // id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsCustomizer
    public void customizeSettings(final DeviceSpecificSettingsHandler handler, Prefs prefs, String rootKey) {
        ListPreference equalizerDirection = (ListPreference) handler.findPreference(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_EQUALIZER_DIRECTION);
        if (equalizerDirection != null) {
            boolean enabled = prefs.getBoolean(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_ADAPTIVE_DIRECTION, true);
            equalizerDirection.setVisible(enabled);
        }
        Preference equalizerReset = handler.findPreference(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_EQUALIZER_RESET);
        if (equalizerReset != null) {
            equalizerReset.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: id.icapps.savera.devices.soundcore.motion300.SoundcoreMotion300SettingsCustomizer$$ExternalSyntheticLambda0
                @Override // androidx.preference.Preference.OnPreferenceClickListener
                public final boolean onPreferenceClick(Preference preference) {
                    return SoundcoreMotion300SettingsCustomizer.this.m672x2c203683(handler, preference);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$customizeSettings$0$id-icapps-savera-devices-soundcore-motion300-SoundcoreMotion300SettingsCustomizer, reason: not valid java name */
    public /* synthetic */ boolean m672x2c203683(DeviceSpecificSettingsHandler handler, Preference pref) {
        return resetEqualizer(handler);
    }

    private boolean resetEqualizer(DeviceSpecificSettingsHandler handler) {
        for (int i = 0; i < SoundcoreMotion300Protocol.EQUALIZER_PREFS_FREQ.length; i++) {
            ListPreference prefFreq = (ListPreference) handler.findPreference(SoundcoreMotion300Protocol.EQUALIZER_PREFS_FREQ[i]);
            SeekBarPreference prefValue = (SeekBarPreference) handler.findPreference(SoundcoreMotion300Protocol.EQUALIZER_PREFS_VALUE[i]);
            prefValue.setValue(60);
            if (i < 7) {
                prefFreq.setValue("7");
            } else if (i == 7) {
                prefFreq.setValue("6");
            } else if (i == 8) {
                prefFreq.setValue(MiBandConst.MI_1);
            }
        }
        handler.notifyPreferenceChanged(DeviceSettingsPreferenceConst.PREF_SOUNDCORE_EQUALIZER_BAND9_FREQ);
        return true;
    }

    @Override // id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsCustomizer
    public Set<String> getPreferenceKeysWithSummary() {
        return Collections.emptySet();
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel dest, int flags) {
    }
}
