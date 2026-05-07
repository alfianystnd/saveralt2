package id.icapps.savera.devices.sony.headphones;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Parcel;
import android.os.Parcelable;
import androidx.preference.EditTextPreference;
import androidx.preference.ListPreference;
import androidx.preference.Preference;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import id.icapps.savera.R;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsCustomizer;
import id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsHandler;
import id.icapps.savera.devices.sony.headphones.prefs.AmbientSoundControl;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.DeviceType;
import id.icapps.savera.service.devices.sony.headphones.protocol.impl.v1.params.NoiseCancellingOptimizerStatus;
import id.icapps.savera.util.Prefs;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/* loaded from: classes13.dex */
public class SonyHeadphonesSettingsCustomizer implements DeviceSpecificSettingsCustomizer {
    public static final Parcelable.Creator<SonyHeadphonesSettingsCustomizer> CREATOR = new Parcelable.Creator<SonyHeadphonesSettingsCustomizer>() { // from class: id.icapps.savera.devices.sony.headphones.SonyHeadphonesSettingsCustomizer.3
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public SonyHeadphonesSettingsCustomizer createFromParcel(Parcel in) {
            GBDevice device = (GBDevice) in.readParcelable(SonyHeadphonesSettingsCustomizer.class.getClassLoader());
            return new SonyHeadphonesSettingsCustomizer(device);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public SonyHeadphonesSettingsCustomizer[] newArray(int size) {
            return new SonyHeadphonesSettingsCustomizer[size];
        }
    };
    private ProgressDialog ancOptimizerProgressDialog;
    final GBDevice device;

    public SonyHeadphonesSettingsCustomizer(GBDevice device) {
        this.device = device;
    }

    @Override // id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsCustomizer
    public void onPreferenceChange(Preference preference, DeviceSpecificSettingsHandler handler) {
        if (preference.getKey().equals(DeviceSettingsPreferenceConst.PREF_SONY_AUDIO_CODEC) && this.device.getType().equals(DeviceType.SONY_WH_1000XM3)) {
            boolean isSbcCodec = ((EditTextPreference) preference).getText().equalsIgnoreCase("sbc");
            List<Preference> prefsToDisable = Arrays.asList(handler.findPreference(DeviceSettingsPreferenceConst.PREF_SONY_EQUALIZER), handler.findPreference(DeviceSettingsPreferenceConst.PREF_SONY_EQUALIZER_MODE), handler.findPreference(DeviceSettingsPreferenceConst.PREF_SONY_EQUALIZER_BAND_400), handler.findPreference(DeviceSettingsPreferenceConst.PREF_SONY_EQUALIZER_BAND_1000), handler.findPreference(DeviceSettingsPreferenceConst.PREF_SONY_EQUALIZER_BAND_2500), handler.findPreference(DeviceSettingsPreferenceConst.PREF_SONY_EQUALIZER_BAND_6300), handler.findPreference(DeviceSettingsPreferenceConst.PREF_SONY_EQUALIZER_BAND_16000), handler.findPreference(DeviceSettingsPreferenceConst.PREF_SONY_EQUALIZER_BASS), handler.findPreference(DeviceSettingsPreferenceConst.PREF_SONY_SOUND_POSITION), handler.findPreference(DeviceSettingsPreferenceConst.PREF_SONY_SURROUND_MODE));
            for (Preference pref : prefsToDisable) {
                if (pref != null) {
                    pref.setEnabled(isSbcCodec);
                }
            }
        }
        if (preference.getKey().equals(DeviceSettingsPreferenceConst.PREF_SONY_NOISE_OPTIMIZER_STATUS)) {
            EditTextPreference optimizerStatusPreference = (EditTextPreference) preference;
            NoiseCancellingOptimizerStatus optimizerStatus = NoiseCancellingOptimizerStatus.valueOf(optimizerStatusPreference.getText().toUpperCase(Locale.ROOT));
            if (this.ancOptimizerProgressDialog != null) {
                switch (optimizerStatus) {
                    case FINISHED:
                    case NOT_RUNNING:
                        this.ancOptimizerProgressDialog.dismiss();
                        this.ancOptimizerProgressDialog = null;
                        return;
                    default:
                        this.ancOptimizerProgressDialog.setMessage(optimizerStatus.i18n(preference.getContext()));
                        return;
                }
            }
        }
    }

    @Override // id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsCustomizer
    public void customizeSettings(DeviceSpecificSettingsHandler handler, Prefs prefs, String rootKey) {
        SonyHeadphonesCoordinator coordinator = (SonyHeadphonesCoordinator) this.device.getDeviceCoordinator();
        ListPreference ambientSoundControl = (ListPreference) handler.findPreference(DeviceSettingsPreferenceConst.PREF_SONY_AMBIENT_SOUND_CONTROL);
        if (ambientSoundControl != null) {
            final Preference focusOnVoice = handler.findPreference(DeviceSettingsPreferenceConst.PREF_SONY_FOCUS_VOICE);
            final Preference ambientSoundLevel = handler.findPreference(DeviceSettingsPreferenceConst.PREF_SONY_AMBIENT_SOUND_LEVEL);
            Preference.OnPreferenceChangeListener ambientSoundControlPrefListener = new Preference.OnPreferenceChangeListener() { // from class: id.icapps.savera.devices.sony.headphones.SonyHeadphonesSettingsCustomizer.1
                @Override // androidx.preference.Preference.OnPreferenceChangeListener
                public boolean onPreferenceChange(Preference preference, Object newVal) {
                    boolean isAmbientSoundEnabled = AmbientSoundControl.Mode.AMBIENT_SOUND.name().toLowerCase(Locale.getDefault()).equals(newVal);
                    focusOnVoice.setEnabled(isAmbientSoundEnabled);
                    ambientSoundLevel.setEnabled(isAmbientSoundEnabled);
                    return true;
                }
            };
            ambientSoundControlPrefListener.onPreferenceChange(ambientSoundControl, ambientSoundControl.getValue());
            handler.addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_SONY_AMBIENT_SOUND_CONTROL, ambientSoundControlPrefListener);
        }
        Preference ancOptimizer = handler.findPreference("pref_sony_anc_optimizer");
        if (ancOptimizer != null) {
            ancOptimizer.setOnPreferenceClickListener(new AnonymousClass2(handler));
        }
        Preference speakToChatFocusVoice = handler.findPreference(DeviceSettingsPreferenceConst.PREF_SONY_SPEAK_TO_CHAT_FOCUS_ON_VOICE);
        if (speakToChatFocusVoice != null && !coordinator.supports(SonyHeadphonesCapabilities.SpeakToChatFocusOnVoice)) {
            speakToChatFocusVoice.setVisible(false);
        }
    }

    /* renamed from: id.icapps.savera.devices.sony.headphones.SonyHeadphonesSettingsCustomizer$2, reason: invalid class name */
    /* loaded from: classes13.dex */
    class AnonymousClass2 implements Preference.OnPreferenceClickListener {
        final /* synthetic */ DeviceSpecificSettingsHandler val$handler;

        AnonymousClass2(DeviceSpecificSettingsHandler deviceSpecificSettingsHandler) {
            this.val$handler = deviceSpecificSettingsHandler;
        }

        @Override // androidx.preference.Preference.OnPreferenceClickListener
        public boolean onPreferenceClick(Preference preference) {
            if (SonyHeadphonesSettingsCustomizer.this.ancOptimizerProgressDialog != null) {
                return true;
            }
            final Context context = preference.getContext();
            new MaterialAlertDialogBuilder(context).setTitle(R.string.sony_anc_optimize_confirmation_title).setMessage(R.string.sony_anc_optimize_confirmation_description).setIcon(R.drawable.ic_hearing).setPositiveButton(R.string.start, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.devices.sony.headphones.SonyHeadphonesSettingsCustomizer.2.1
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialog, int whichButton) {
                    AnonymousClass2.this.val$handler.notifyPreferenceChanged(DeviceSettingsPreferenceConst.PREF_SONY_NOISE_OPTIMIZER_START);
                    SonyHeadphonesSettingsCustomizer.this.ancOptimizerProgressDialog = new ProgressDialog(context);
                    SonyHeadphonesSettingsCustomizer.this.ancOptimizerProgressDialog.setCancelable(false);
                    SonyHeadphonesSettingsCustomizer.this.ancOptimizerProgressDialog.setMessage(context.getString(R.string.sony_anc_optimizer_status_starting));
                    SonyHeadphonesSettingsCustomizer.this.ancOptimizerProgressDialog.setProgressStyle(0);
                    SonyHeadphonesSettingsCustomizer.this.ancOptimizerProgressDialog.setProgress(0);
                    SonyHeadphonesSettingsCustomizer.this.ancOptimizerProgressDialog.setButton(-2, context.getString(R.string.Cancel), new DialogInterface.OnClickListener() { // from class: id.icapps.savera.devices.sony.headphones.SonyHeadphonesSettingsCustomizer.2.1.1
                        @Override // android.content.DialogInterface.OnClickListener
                        public void onClick(DialogInterface dialog2, int which) {
                            dialog2.dismiss();
                            SonyHeadphonesSettingsCustomizer.this.ancOptimizerProgressDialog = null;
                            AnonymousClass2.this.val$handler.notifyPreferenceChanged(DeviceSettingsPreferenceConst.PREF_SONY_NOISE_OPTIMIZER_CANCEL);
                        }
                    });
                    SonyHeadphonesSettingsCustomizer.this.ancOptimizerProgressDialog.show();
                }
            }).setNegativeButton(android.R.string.cancel, (DialogInterface.OnClickListener) null).show();
            return true;
        }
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
        dest.writeParcelable(this.device, 0);
    }
}
