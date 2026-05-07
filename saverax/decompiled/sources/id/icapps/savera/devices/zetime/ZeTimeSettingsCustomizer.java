package id.icapps.savera.devices.zetime;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.preference.Preference;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsCustomizer;
import id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsHandler;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.util.Prefs;
import java.util.Collections;
import java.util.Set;

/* loaded from: classes4.dex */
public class ZeTimeSettingsCustomizer implements DeviceSpecificSettingsCustomizer {
    public static final Parcelable.Creator<ZeTimeSettingsCustomizer> CREATOR = new Parcelable.Creator<ZeTimeSettingsCustomizer>() { // from class: id.icapps.savera.devices.zetime.ZeTimeSettingsCustomizer.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public ZeTimeSettingsCustomizer createFromParcel(Parcel in) {
            GBDevice device = (GBDevice) in.readParcelable(ZeTimeSettingsCustomizer.class.getClassLoader());
            return new ZeTimeSettingsCustomizer(device);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public ZeTimeSettingsCustomizer[] newArray(int size) {
            return new ZeTimeSettingsCustomizer[size];
        }
    };
    private final GBDevice device;

    public ZeTimeSettingsCustomizer(GBDevice device) {
        this.device = device;
    }

    @Override // id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsCustomizer
    public void onPreferenceChange(Preference preference, DeviceSpecificSettingsHandler handler) {
    }

    @Override // id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsCustomizer
    public void customizeSettings(DeviceSpecificSettingsHandler handler, Prefs prefs, String rootKey) {
        if (rootKey == null) {
            GBApplication.deviceService(this.device).onReadConfiguration("do_it");
        }
        handler.addPreferenceHandlerFor(ZeTimeConstants.PREF_DATE_FORMAT);
        handler.addPreferenceHandlerFor(ZeTimeConstants.PREF_SCREENTIME);
        handler.setInputTypeFor(ZeTimeConstants.PREF_SCREENTIME, 2);
        handler.addPreferenceHandlerFor(ZeTimeConstants.PREF_ANALOG_MODE);
        handler.addPreferenceHandlerFor(ZeTimeConstants.PREF_HANDMOVE_DISPLAY);
        handler.addPreferenceHandlerFor(ZeTimeConstants.PREF_SMS_SIGNALING);
        handler.addPreferenceHandlerFor(ZeTimeConstants.PREF_ANTI_LOSS_SIGNALING);
        handler.addPreferenceHandlerFor(ZeTimeConstants.PREF_CALENDAR_SIGNALING);
        handler.addPreferenceHandlerFor(ZeTimeConstants.PREF_CALL_SIGNALING);
        handler.addPreferenceHandlerFor(ZeTimeConstants.PREF_MISSED_CALL_SIGNALING);
        handler.addPreferenceHandlerFor(ZeTimeConstants.PREF_EMAIL_SIGNALING);
        handler.addPreferenceHandlerFor(ZeTimeConstants.PREF_INACTIVITY_SIGNALING);
        handler.addPreferenceHandlerFor(ZeTimeConstants.PREF_LOW_POWER_SIGNALING);
        handler.addPreferenceHandlerFor(ZeTimeConstants.PREF_SOCIAL_SIGNALING);
        handler.addPreferenceHandlerFor(ZeTimeConstants.PREF_ZETIME_HEARTRATE_ALARM);
        handler.addPreferenceHandlerFor(ZeTimeConstants.PREF_ZETIME_MAX_HEARTRATE);
        handler.addPreferenceHandlerFor(ZeTimeConstants.PREF_ZETIME_MIN_HEARTRATE);
        handler.setInputTypeFor(ZeTimeConstants.PREF_ZETIME_MAX_HEARTRATE, 2);
        handler.setInputTypeFor(ZeTimeConstants.PREF_ZETIME_MIN_HEARTRATE, 2);
        handler.addPreferenceHandlerFor(ZeTimeConstants.PREF_ACTIVITY_TRACKING);
        handler.addPreferenceHandlerFor(ZeTimeConstants.PREF_CALORIES_TYPE);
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
