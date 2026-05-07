package id.icapps.savera.devices.huawei;

import android.content.SharedPreferences;
import android.os.Parcel;
import android.os.Parcelable;
import androidx.preference.ListPreference;
import androidx.preference.Preference;
import androidx.preference.SwitchPreferenceCompat;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsCustomizer;
import id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsHandler;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.service.devices.huawei.HuaweiWorkoutGbParser;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.Prefs;
import id.icapps.savera.util.XTimePreference;
import java.util.Collections;
import java.util.Set;

/* loaded from: classes15.dex */
public class HuaweiSettingsCustomizer implements DeviceSpecificSettingsCustomizer {
    public static final Parcelable.Creator<HuaweiSettingsCustomizer> CREATOR = new Parcelable.Creator<HuaweiSettingsCustomizer>() { // from class: id.icapps.savera.devices.huawei.HuaweiSettingsCustomizer.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public HuaweiSettingsCustomizer createFromParcel(Parcel parcel) {
            GBDevice device = (GBDevice) parcel.readParcelable(HuaweiSettingsCustomizer.class.getClassLoader());
            return new HuaweiSettingsCustomizer(device);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public HuaweiSettingsCustomizer[] newArray(int i) {
            return new HuaweiSettingsCustomizer[0];
        }
    };
    final HuaweiCoordinator coordinator;
    final GBDevice device;

    public HuaweiSettingsCustomizer(GBDevice device) {
        this.device = device;
        this.coordinator = ((HuaweiCoordinatorSupplier) this.device.getDeviceCoordinator()).getHuaweiCoordinator();
    }

    @Override // id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsCustomizer
    public void onPreferenceChange(Preference preference, DeviceSpecificSettingsHandler handler) {
        if (preference.getKey().equals(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB)) {
            String dndState = ((ListPreference) preference).getValue();
            XTimePreference dndStart = (XTimePreference) handler.findPreference(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_START);
            XTimePreference dndEnd = (XTimePreference) handler.findPreference(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_END);
            SwitchPreferenceCompat dndLifWrist = (SwitchPreferenceCompat) handler.findPreference(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_LIFT_WRIST);
            SwitchPreferenceCompat dndNotWear = (SwitchPreferenceCompat) handler.findPreference(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_NOT_WEAR);
            SharedPreferences sharedPrefs = GBApplication.getDeviceSpecificSharedPrefs(this.device.getAddress());
            boolean statusLiftWrist = sharedPrefs.getBoolean(DeviceSettingsPreferenceConst.PREF_LIFTWRIST_NOSHED, false);
            dndStart.setEnabled(dndState.equals("scheduled"));
            dndEnd.setEnabled(dndState.equals("scheduled"));
            dndLifWrist.setEnabled(statusLiftWrist && !dndState.equals("off"));
            dndNotWear.setEnabled(dndState.equals("off"));
        }
        if (preference.getKey().equals("huawei_reparse_workout_data") && ((SwitchPreferenceCompat) preference).isChecked()) {
            C2505GB.toast("Starting workout reparse", 0, 0);
            new HuaweiWorkoutGbParser(handler.getDevice()).parseAllWorkouts();
            C2505GB.toast("Workout reparse is complete", 0, 0);
            ((SwitchPreferenceCompat) preference).setChecked(false);
        }
        if (preference.getKey().equals(DeviceSettingsPreferenceConst.PREF_FORCE_OPTIONS)) {
            Preference dnd = handler.findPreference("screen_do_not_disturb");
            if (dnd != null) {
                dnd.setVisible(this.coordinator.supportsDoNotDisturb(handler.getDevice()));
            }
            ListPreference wearLocation = (ListPreference) handler.findPreference(DeviceSettingsPreferenceConst.PREF_WEARLOCATION);
            if (wearLocation != null) {
                wearLocation.setVisible(this.coordinator.supportsWearLocation(handler.getDevice()));
            }
            ListPreference heartRate = (ListPreference) handler.findPreference(DeviceSettingsPreferenceConst.PREF_HEARTRATE_AUTOMATIC_ENABLE);
            if (heartRate != null) {
                heartRate.setVisible(this.coordinator.supportsHeartRate(handler.getDevice()));
            }
            ListPreference spo2 = (ListPreference) handler.findPreference(DeviceSettingsPreferenceConst.PREF_SPO_AUTOMATIC_ENABLE);
            if (spo2 != null) {
                spo2.setVisible(this.coordinator.supportsSPo2(handler.getDevice()));
            }
        }
    }

    @Override // id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsCustomizer
    public void customizeSettings(DeviceSpecificSettingsHandler handler, Prefs prefs, String rootKey) {
        handler.addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_FORCE_OPTIONS);
        handler.addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_FORCE_ENABLE_SMART_ALARM);
        handler.addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_FORCE_ENABLE_WEAR_LOCATION);
        handler.addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_FORCE_DND_SUPPORT);
        handler.addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_FORCE_ENABLE_HEARTRATE_SUPPORT);
        handler.addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_FORCE_ENABLE_SPO2_SUPPORT);
        handler.addPreferenceHandlerFor(HuaweiConstants.PREF_HUAWEI_WORKMODE);
        handler.addPreferenceHandlerFor(HuaweiConstants.PREF_HUAWEI_TRUSLEEP);
        handler.addPreferenceHandlerFor(HuaweiConstants.PREF_HUAWEI_DEBUG_REQUEST);
        handler.addPreferenceHandlerFor(HuaweiConstants.PREF_HUAWEI_CONTINUOUS_SKIN_TEMPERATURE_MEASUREMENT);
        Preference forceOptions = handler.findPreference(DeviceSettingsPreferenceConst.PREF_FORCE_OPTIONS);
        if (forceOptions != null) {
            boolean supportsSmartAlarm = this.coordinator.supportsSmartAlarm();
            boolean supportsWearLocation = this.coordinator.supportsWearLocation();
            boolean supportsHeartRate = this.coordinator.supportsHeartRate();
            boolean supportsSpO2 = this.coordinator.supportsSPo2();
            forceOptions.setVisible((supportsSmartAlarm && supportsWearLocation && supportsHeartRate && supportsSpO2) ? false : true);
            SwitchPreferenceCompat forceSmartAlarm = (SwitchPreferenceCompat) handler.findPreference(DeviceSettingsPreferenceConst.PREF_FORCE_ENABLE_SMART_ALARM);
            forceSmartAlarm.setVisible(!supportsSmartAlarm);
            SwitchPreferenceCompat forceWearLocation = (SwitchPreferenceCompat) handler.findPreference(DeviceSettingsPreferenceConst.PREF_FORCE_ENABLE_WEAR_LOCATION);
            forceWearLocation.setVisible(!supportsWearLocation);
            SwitchPreferenceCompat forceHeartRate = (SwitchPreferenceCompat) handler.findPreference(DeviceSettingsPreferenceConst.PREF_FORCE_ENABLE_HEARTRATE_SUPPORT);
            forceHeartRate.setVisible(!supportsHeartRate);
            SwitchPreferenceCompat forceSpO2 = (SwitchPreferenceCompat) handler.findPreference(DeviceSettingsPreferenceConst.PREF_FORCE_ENABLE_SPO2_SUPPORT);
            forceSpO2.setVisible(!supportsSpO2);
        }
        SwitchPreferenceCompat reparseWorkout = (SwitchPreferenceCompat) handler.findPreference("huawei_reparse_workout_data");
        if (reparseWorkout != null) {
            reparseWorkout.setVisible(false);
            if (this.coordinator.supportsWorkouts()) {
                reparseWorkout.setVisible(true);
            }
        }
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeParcelable(this.device, 0);
    }

    @Override // id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsCustomizer
    public Set<String> getPreferenceKeysWithSummary() {
        return Collections.emptySet();
    }
}
