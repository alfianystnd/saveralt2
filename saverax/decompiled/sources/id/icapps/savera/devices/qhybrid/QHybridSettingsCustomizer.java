package id.icapps.savera.devices.qhybrid;

import android.content.Intent;
import android.os.Parcel;
import android.os.Parcelable;
import androidx.preference.Preference;
import id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsCustomizer;
import id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsHandler;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.util.Prefs;
import java.util.Collections;
import java.util.Set;

/* loaded from: classes13.dex */
public class QHybridSettingsCustomizer implements DeviceSpecificSettingsCustomizer {
    public static final Parcelable.Creator<QHybridSettingsCustomizer> CREATOR = new Parcelable.Creator<QHybridSettingsCustomizer>() { // from class: id.icapps.savera.devices.qhybrid.QHybridSettingsCustomizer.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public QHybridSettingsCustomizer createFromParcel(Parcel in) {
            return new QHybridSettingsCustomizer();
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public QHybridSettingsCustomizer[] newArray(int size) {
            return new QHybridSettingsCustomizer[size];
        }
    };

    @Override // id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsCustomizer
    public void onPreferenceChange(Preference preference, DeviceSpecificSettingsHandler handler) {
    }

    @Override // id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsCustomizer
    public void customizeSettings(final DeviceSpecificSettingsHandler handler, Prefs prefs, String rootKey) {
        Preference pref = handler.findPreference("pref_key_qhybrid_legacy");
        if (pref != null) {
            pref.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: id.icapps.savera.devices.qhybrid.QHybridSettingsCustomizer$$ExternalSyntheticLambda0
                @Override // androidx.preference.Preference.OnPreferenceClickListener
                public final boolean onPreferenceClick(Preference preference) {
                    return QHybridSettingsCustomizer.lambda$customizeSettings$0(DeviceSpecificSettingsHandler.this, preference);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ boolean lambda$customizeSettings$0(DeviceSpecificSettingsHandler handler, Preference preference) {
        Intent intent = new Intent(handler.getContext(), (Class<?>) QHybridConfigActivity.class);
        intent.putExtra(GBDevice.EXTRA_DEVICE, handler.getDevice());
        handler.getContext().startActivity(intent);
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
