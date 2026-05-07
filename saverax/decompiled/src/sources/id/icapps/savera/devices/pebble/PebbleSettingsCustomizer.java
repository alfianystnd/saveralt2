package id.icapps.savera.devices.pebble;

import android.os.Parcel;
import android.os.Parcelable;
import android.widget.EditText;
import androidx.preference.EditTextPreference;
import androidx.preference.Preference;
import id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsCustomizer;
import id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsHandler;
import id.icapps.savera.util.Prefs;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Locale;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes10.dex */
public class PebbleSettingsCustomizer implements DeviceSpecificSettingsCustomizer {
    public static final Parcelable.Creator<PebbleSettingsCustomizer> CREATOR = new Parcelable.Creator<PebbleSettingsCustomizer>() { // from class: id.icapps.savera.devices.pebble.PebbleSettingsCustomizer.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public PebbleSettingsCustomizer createFromParcel(Parcel in) {
            return new PebbleSettingsCustomizer();
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public PebbleSettingsCustomizer[] newArray(int size) {
            return new PebbleSettingsCustomizer[size];
        }
    };
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) PebbleSettingsCustomizer.class);
    private final SimpleDateFormat SDF = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());

    @Override // id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsCustomizer
    public void onPreferenceChange(Preference preference, DeviceSpecificSettingsHandler handler) {
    }

    @Override // id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsCustomizer
    public void customizeSettings(DeviceSpecificSettingsHandler handler, Prefs prefs, String rootKey) {
        EditTextPreference pref = (EditTextPreference) handler.findPreference("pebble_mtu_limit");
        if (pref == null) {
            return;
        }
        pref.setOnBindEditTextListener(new EditTextPreference.OnBindEditTextListener() { // from class: id.icapps.savera.devices.pebble.PebbleSettingsCustomizer$$ExternalSyntheticLambda0
            @Override // androidx.preference.EditTextPreference.OnBindEditTextListener
            public final void onBindEditText(EditText editText) {
                PebbleSettingsCustomizer.lambda$customizeSettings$0(editText);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ void lambda$customizeSettings$0(EditText p) {
        p.setInputType(2);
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
