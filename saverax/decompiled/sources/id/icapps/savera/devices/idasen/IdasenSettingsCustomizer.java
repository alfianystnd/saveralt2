package id.icapps.savera.devices.idasen;

import android.os.Parcel;
import android.os.Parcelable;
import android.widget.EditText;
import androidx.preference.EditTextPreference;
import androidx.preference.Preference;
import id.icapps.savera.C1661R;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsCustomizer;
import id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsHandler;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.Prefs;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes15.dex */
public class IdasenSettingsCustomizer implements DeviceSpecificSettingsCustomizer {
    public static final Parcelable.Creator<IdasenSettingsCustomizer> CREATOR = new Parcelable.Creator<IdasenSettingsCustomizer>() { // from class: id.icapps.savera.devices.idasen.IdasenSettingsCustomizer.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public IdasenSettingsCustomizer createFromParcel(Parcel in) {
            return new IdasenSettingsCustomizer();
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public IdasenSettingsCustomizer[] newArray(int size) {
            return new IdasenSettingsCustomizer[size];
        }
    };
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) IdasenSettingsCustomizer.class);

    @Override // id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsCustomizer
    public void onPreferenceChange(Preference preference, DeviceSpecificSettingsHandler handler) {
    }

    @Override // id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsCustomizer
    public void customizeSettings(final DeviceSpecificSettingsHandler handler, Prefs prefs, String rootKey) {
        List<EditTextPreference> m584m;
        EditTextPreference prefMidHeight = (EditTextPreference) handler.findPreference(DeviceSettingsPreferenceConst.PREF_IDASEN_MID_HEIGHT);
        EditTextPreference prefSitHeight = (EditTextPreference) handler.findPreference(DeviceSettingsPreferenceConst.PREF_IDASEN_SIT_HEIGHT);
        EditTextPreference prefStandHeight = (EditTextPreference) handler.findPreference(DeviceSettingsPreferenceConst.PREF_IDASEN_STAND_HEIGHT);
        if (prefSitHeight == null || prefMidHeight == null || prefStandHeight == null) {
            return;
        }
        Preference.OnPreferenceChangeListener prefListener = new Preference.OnPreferenceChangeListener() { // from class: id.icapps.savera.devices.idasen.IdasenSettingsCustomizer$$ExternalSyntheticLambda2
            @Override // androidx.preference.Preference.OnPreferenceChangeListener
            public final boolean onPreferenceChange(Preference preference, Object obj) {
                return IdasenSettingsCustomizer.lambda$customizeSettings$0(DeviceSpecificSettingsHandler.this, preference, obj);
            }
        };
        m584m = IdasenSettingsCustomizer$$ExternalSyntheticBackport0.m584m(new Object[]{prefMidHeight, prefSitHeight, prefStandHeight});
        for (EditTextPreference pref : m584m) {
            pref.setOnBindEditTextListener(new EditTextPreference.OnBindEditTextListener() { // from class: id.icapps.savera.devices.idasen.IdasenSettingsCustomizer$$ExternalSyntheticLambda3
                @Override // androidx.preference.EditTextPreference.OnBindEditTextListener
                public final void onBindEditText(EditText editText) {
                    IdasenSettingsCustomizer.lambda$customizeSettings$1(editText);
                }
            });
            pref.setOnPreferenceChangeListener(prefListener);
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ boolean lambda$customizeSettings$0(DeviceSpecificSettingsHandler handler, Preference preference, Object newValue) {
        double val = Double.parseDouble(newValue.toString());
        if (val > 127.0d || val < 62.0d) {
            C2505GB.toast(handler.getContext(), C1661R.string.idasen_pref_value_warning, 0, 0);
            return false;
        }
        return true;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ void lambda$customizeSettings$1(EditText p) {
        p.setInputType(8194);
        p.setSelection(p.getText().length());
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
