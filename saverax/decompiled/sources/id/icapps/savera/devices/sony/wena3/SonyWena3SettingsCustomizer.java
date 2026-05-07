package id.icapps.savera.devices.sony.wena3;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.preference.Preference;
import id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsCustomizer;
import id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsHandler;
import id.icapps.savera.util.Prefs;
import java.util.Collections;
import java.util.Set;

/* loaded from: classes6.dex */
public class SonyWena3SettingsCustomizer implements DeviceSpecificSettingsCustomizer {
    public static final Parcelable.Creator<SonyWena3SettingsCustomizer> CREATOR = new Parcelable.Creator<SonyWena3SettingsCustomizer>() { // from class: id.icapps.savera.devices.sony.wena3.SonyWena3SettingsCustomizer.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public SonyWena3SettingsCustomizer createFromParcel(Parcel in) {
            return new SonyWena3SettingsCustomizer();
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public SonyWena3SettingsCustomizer[] newArray(int size) {
            return new SonyWena3SettingsCustomizer[size];
        }
    };

    @Override // id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsCustomizer
    public void customizeSettings(DeviceSpecificSettingsHandler handler, Prefs prefs, String rootKey) {
        handler.addPreferenceHandlerFor(SonyWena3SettingKeys.RICH_DESIGN_MODE);
        handler.addPreferenceHandlerFor(SonyWena3SettingKeys.LARGE_FONT_SIZE);
        handler.addPreferenceHandlerFor(SonyWena3SettingKeys.WEATHER_IN_STATUSBAR);
        handler.addPreferenceHandlerFor(SonyWena3SettingKeys.SMART_VIBRATION);
        handler.addPreferenceHandlerFor(SonyWena3SettingKeys.SMART_WAKEUP_MARGIN_MINUTES);
        handler.addPreferenceHandlerFor(SonyWena3SettingKeys.VIBRATION_STRENGTH);
        handler.addPreferenceHandlerFor(SonyWena3SettingKeys.LEFT_HOME_ICON);
        handler.addPreferenceHandlerFor(SonyWena3SettingKeys.CENTER_HOME_ICON);
        handler.addPreferenceHandlerFor(SonyWena3SettingKeys.RIGHT_HOME_ICON);
        handler.addPreferenceHandlerFor(SonyWena3SettingKeys.DAY_START_HOUR);
        handler.addPreferenceHandlerFor(SonyWena3SettingKeys.AUTO_POWER_SCHEDULE_KIND);
        handler.addPreferenceHandlerFor(SonyWena3SettingKeys.AUTO_POWER_SCHEDULE_START_HHMM);
        handler.addPreferenceHandlerFor(SonyWena3SettingKeys.AUTO_POWER_SCHEDULE_END_HHMM);
        handler.addPreferenceHandlerFor(SonyWena3SettingKeys.BUTTON_DOUBLE_PRESS_ACTION);
        handler.addPreferenceHandlerFor(SonyWena3SettingKeys.BUTTON_LONG_PRESS_ACTION);
        handler.addPreferenceHandlerFor(SonyWena3SettingKeys.MENU_ICON_CSV_KEY);
        handler.addPreferenceHandlerFor(SonyWena3SettingKeys.STATUS_PAGE_CSV_KEY);
    }

    @Override // id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsCustomizer
    public void onPreferenceChange(Preference preference, DeviceSpecificSettingsHandler handler) {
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
