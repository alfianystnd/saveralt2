package id.icapps.savera.devices.xiaomi;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.preference.Preference;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.activities.devicesettings.DeviceSettingsUtils;
import id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsCustomizer;
import id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsHandler;
import id.icapps.savera.devices.huami.HuamiConst;
import id.icapps.savera.util.Prefs;
import java.util.Arrays;
import java.util.Collections;
import java.util.Set;

/* loaded from: classes11.dex */
public class XiaomiSettingsCustomizer implements DeviceSpecificSettingsCustomizer {
    public static final Parcelable.Creator<XiaomiSettingsCustomizer> CREATOR = new Parcelable.Creator<XiaomiSettingsCustomizer>() { // from class: id.icapps.savera.devices.xiaomi.XiaomiSettingsCustomizer.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public XiaomiSettingsCustomizer createFromParcel(Parcel in) {
            return new XiaomiSettingsCustomizer();
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public XiaomiSettingsCustomizer[] newArray(int size) {
            return new XiaomiSettingsCustomizer[size];
        }
    };

    @Override // id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsCustomizer
    public void onPreferenceChange(Preference preference, DeviceSpecificSettingsHandler handler) {
    }

    @Override // id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsCustomizer
    public void customizeSettings(DeviceSpecificSettingsHandler handler, Prefs prefs, String rootKey) {
        Preference activityMonitoringPref = handler.findPreference(DeviceSettingsPreferenceConst.PREF_HEARTRATE_ACTIVITY_MONITORING);
        if (activityMonitoringPref != null) {
            activityMonitoringPref.setVisible(false);
        }
        Preference hrAlertActivePref = handler.findPreference(DeviceSettingsPreferenceConst.PREF_HEARTRATE_ALERT_ACTIVE_HIGH_THRESHOLD);
        if (hrAlertActivePref != null) {
            hrAlertActivePref.setVisible(false);
        }
        DeviceSettingsUtils.populateOrHideListPreference(HuamiConst.PREF_DISPLAY_ITEMS_SORTABLE, handler, prefs);
        DeviceSettingsUtils.hidePrefIfNoneVisible(handler, DeviceSettingsPreferenceConst.PREF_HEADER_DISPLAY, Arrays.asList(HuamiConst.PREF_DISPLAY_ITEMS_SORTABLE, DeviceSettingsPreferenceConst.PREF_SCREEN_PASSWORD));
        DeviceSettingsUtils.hidePrefIfNoneVisible(handler, "pref_header_other", Arrays.asList(DeviceSettingsPreferenceConst.PREF_CONTACTS, DeviceSettingsPreferenceConst.PREF_CAMERA_REMOTE, "screen_events_forwarding", DeviceSettingsPreferenceConst.PREF_PHONE_SILENT_MODE));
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
