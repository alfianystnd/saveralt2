package id.icapps.savera.activities.devicesettings;

import android.os.Parcelable;
import androidx.preference.Preference;
import id.icapps.savera.util.Prefs;
import java.util.Set;

/* loaded from: classes7.dex */
public interface DeviceSpecificSettingsCustomizer extends Parcelable {
    void customizeSettings(DeviceSpecificSettingsHandler deviceSpecificSettingsHandler, Prefs prefs, String str);

    Set<String> getPreferenceKeysWithSummary();

    void onPreferenceChange(Preference preference, DeviceSpecificSettingsHandler deviceSpecificSettingsHandler);
}
