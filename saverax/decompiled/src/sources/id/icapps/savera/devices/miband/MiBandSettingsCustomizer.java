package id.icapps.savera.devices.miband;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.preference.Preference;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsCustomizer;
import id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsHandler;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.NotificationSpec;
import id.icapps.savera.model.NotificationType;
import id.icapps.savera.util.Prefs;
import java.util.Collections;
import java.util.Set;

/* loaded from: classes9.dex */
public class MiBandSettingsCustomizer implements DeviceSpecificSettingsCustomizer {
    public static final Parcelable.Creator<MiBandSettingsCustomizer> CREATOR = new Parcelable.Creator<MiBandSettingsCustomizer>() { // from class: id.icapps.savera.devices.miband.MiBandSettingsCustomizer.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public MiBandSettingsCustomizer createFromParcel(Parcel in) {
            GBDevice device = (GBDevice) in.readParcelable(MiBandSettingsCustomizer.class.getClassLoader());
            return new MiBandSettingsCustomizer(device);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public MiBandSettingsCustomizer[] newArray(int size) {
            return new MiBandSettingsCustomizer[size];
        }
    };
    private final GBDevice device;

    public MiBandSettingsCustomizer(GBDevice device) {
        this.device = device;
    }

    @Override // id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsCustomizer
    public void onPreferenceChange(Preference preference, DeviceSpecificSettingsHandler handler) {
    }

    @Override // id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsCustomizer
    public void customizeSettings(DeviceSpecificSettingsHandler handler, Prefs prefs, String rootKey) {
        for (final NotificationType type : NotificationType.values()) {
            String countPrefKey = "mi_vibration_count_" + type.getGenericType();
            handler.setInputTypeFor(countPrefKey, 2);
            String tryPrefKey = "mi_try_" + type.getGenericType();
            Preference tryPref = handler.findPreference(tryPrefKey);
            if (tryPref != null) {
                tryPref.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: id.icapps.savera.devices.miband.MiBandSettingsCustomizer$$ExternalSyntheticLambda0
                    @Override // androidx.preference.Preference.OnPreferenceClickListener
                    public final boolean onPreferenceClick(Preference preference) {
                        return MiBandSettingsCustomizer.this.m671x97b553ec(type, preference);
                    }
                });
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$customizeSettings$0$id-icapps-savera-devices-miband-MiBandSettingsCustomizer, reason: not valid java name */
    public /* synthetic */ boolean m671x97b553ec(NotificationType type, Preference preference) {
        tryVibration(type);
        return true;
    }

    private void tryVibration(NotificationType type) {
        NotificationSpec spec = new NotificationSpec();
        spec.type = type;
        GBApplication.deviceService(this.device).onNotification(spec);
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
