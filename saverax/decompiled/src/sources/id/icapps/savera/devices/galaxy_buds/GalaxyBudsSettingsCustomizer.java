package id.icapps.savera.devices.galaxy_buds;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.preference.Preference;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsCustomizer;
import id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsHandler;
import id.icapps.savera.devices.miband.MiBandConst;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.util.Prefs;
import java.util.Collections;
import java.util.Set;

/* loaded from: classes8.dex */
public class GalaxyBudsSettingsCustomizer implements DeviceSpecificSettingsCustomizer {
    public static final Parcelable.Creator<GalaxyBudsSettingsCustomizer> CREATOR = new Parcelable.Creator<GalaxyBudsSettingsCustomizer>() { // from class: id.icapps.savera.devices.galaxy_buds.GalaxyBudsSettingsCustomizer.6
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public GalaxyBudsSettingsCustomizer createFromParcel(Parcel in) {
            GBDevice device = (GBDevice) in.readParcelable(GalaxyBudsSettingsCustomizer.class.getClassLoader());
            return new GalaxyBudsSettingsCustomizer(device);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public GalaxyBudsSettingsCustomizer[] newArray(int size) {
            return new GalaxyBudsSettingsCustomizer[size];
        }
    };
    final GBDevice device;

    public GalaxyBudsSettingsCustomizer(GBDevice device) {
        this.device = device;
    }

    @Override // id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsCustomizer
    public void onPreferenceChange(Preference preference, DeviceSpecificSettingsHandler handler) {
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    @Override // id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsCustomizer
    public void customizeSettings(final DeviceSpecificSettingsHandler handler, Prefs prefs, String rootKey) {
        char c;
        char c2;
        char c3;
        char c4;
        final Preference pref_galaxy_buds_pro_balance = handler.findPreference(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_PRO_BALANCE);
        if (pref_galaxy_buds_pro_balance != null) {
            pref_galaxy_buds_pro_balance.setSummary(String.valueOf(prefs.getInt(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_PRO_BALANCE, 16) - 16));
            pref_galaxy_buds_pro_balance.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: id.icapps.savera.devices.galaxy_buds.GalaxyBudsSettingsCustomizer.1
                @Override // androidx.preference.Preference.OnPreferenceChangeListener
                public boolean onPreferenceChange(Preference preference, Object newVal) {
                    String newValue = String.valueOf(((Integer) newVal).intValue() - 16);
                    pref_galaxy_buds_pro_balance.setSummary(newValue);
                    handler.notifyPreferenceChanged(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_PRO_BALANCE);
                    return true;
                }
            });
        }
        Preference pref_galaxy_buds_pro_noise_control = handler.findPreference(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_PRO_NOISE_CONTROL);
        String pref_galaxy_buds_pro_noise_control_value = prefs.getString(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_PRO_NOISE_CONTROL, "0");
        Preference pref_galaxy_buds_2_noise_control = handler.findPreference(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_2_NOISE_CONTROL);
        String pref_galaxy_buds_2_noise_control_value = prefs.getString(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_2_NOISE_CONTROL, "0");
        final Preference pref_galaxy_buds_pro_anc_level = handler.findPreference(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_PRO_ANC_LEVEL);
        final Preference pref_galaxy_buds_ambient_volume = handler.findPreference(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_AMBIENT_VOLUME);
        if (pref_galaxy_buds_pro_noise_control != null) {
            if (pref_galaxy_buds_pro_anc_level != null && pref_galaxy_buds_ambient_volume != null) {
                switch (pref_galaxy_buds_pro_noise_control_value.hashCode()) {
                    case 48:
                        if (pref_galaxy_buds_pro_noise_control_value.equals("0")) {
                            c4 = 0;
                            break;
                        }
                        c4 = 65535;
                        break;
                    case 49:
                        if (pref_galaxy_buds_pro_noise_control_value.equals(MiBandConst.MI_1)) {
                            c4 = 1;
                            break;
                        }
                        c4 = 65535;
                        break;
                    case 50:
                        if (pref_galaxy_buds_pro_noise_control_value.equals("2")) {
                            c4 = 2;
                            break;
                        }
                        c4 = 65535;
                        break;
                    default:
                        c4 = 65535;
                        break;
                }
                switch (c4) {
                    case 0:
                        pref_galaxy_buds_pro_anc_level.setEnabled(false);
                        pref_galaxy_buds_ambient_volume.setEnabled(false);
                        break;
                    case 1:
                        pref_galaxy_buds_pro_anc_level.setEnabled(true);
                        pref_galaxy_buds_ambient_volume.setEnabled(false);
                        break;
                    case 2:
                        pref_galaxy_buds_pro_anc_level.setEnabled(false);
                        pref_galaxy_buds_ambient_volume.setEnabled(true);
                        break;
                }
            }
            pref_galaxy_buds_pro_noise_control.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: id.icapps.savera.devices.galaxy_buds.GalaxyBudsSettingsCustomizer.2
                /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
                /* JADX WARN: Code restructure failed: missing block: B:25:0x0070, code lost:
                
                    return true;
                 */
                @Override // androidx.preference.Preference.OnPreferenceChangeListener
                /*
                    Code decompiled incorrectly, please refer to instructions dump.
                    To view partially-correct add '--show-bad-code' argument
                */
                public boolean onPreferenceChange(androidx.preference.Preference r5, java.lang.Object r6) {
                    /*
                        r4 = this;
                        id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsHandler r0 = r2
                        java.lang.String r1 = "pref_galaxy_buds_pro_noise_control"
                        r0.notifyPreferenceChanged(r1)
                        java.lang.String r0 = r6.toString()
                        int r1 = r0.hashCode()
                        r2 = 1
                        r3 = 0
                        switch(r1) {
                            case 48: goto L29;
                            case 49: goto L1f;
                            case 50: goto L15;
                            default: goto L14;
                        }
                    L14:
                        goto L33
                    L15:
                        java.lang.String r1 = "2"
                        boolean r0 = r0.equals(r1)
                        if (r0 == 0) goto L14
                        r0 = 2
                        goto L34
                    L1f:
                        java.lang.String r1 = "1"
                        boolean r0 = r0.equals(r1)
                        if (r0 == 0) goto L14
                        r0 = 1
                        goto L34
                    L29:
                        java.lang.String r1 = "0"
                        boolean r0 = r0.equals(r1)
                        if (r0 == 0) goto L14
                        r0 = 0
                        goto L34
                    L33:
                        r0 = -1
                    L34:
                        switch(r0) {
                            case 0: goto L5e;
                            case 1: goto L4b;
                            case 2: goto L38;
                            default: goto L37;
                        }
                    L37:
                        goto L70
                    L38:
                        androidx.preference.Preference r0 = r3
                        if (r0 == 0) goto L41
                        androidx.preference.Preference r0 = r3
                        r0.setEnabled(r3)
                    L41:
                        androidx.preference.Preference r0 = r4
                        if (r0 == 0) goto L70
                        androidx.preference.Preference r0 = r4
                        r0.setEnabled(r2)
                        goto L70
                    L4b:
                        androidx.preference.Preference r0 = r3
                        if (r0 == 0) goto L54
                        androidx.preference.Preference r0 = r3
                        r0.setEnabled(r2)
                    L54:
                        androidx.preference.Preference r0 = r4
                        if (r0 == 0) goto L70
                        androidx.preference.Preference r0 = r4
                        r0.setEnabled(r3)
                        goto L70
                    L5e:
                        androidx.preference.Preference r0 = r3
                        if (r0 == 0) goto L67
                        androidx.preference.Preference r0 = r3
                        r0.setEnabled(r3)
                    L67:
                        androidx.preference.Preference r0 = r4
                        if (r0 == 0) goto L70
                        androidx.preference.Preference r0 = r4
                        r0.setEnabled(r3)
                    L70:
                        return r2
                    */
                    throw new UnsupportedOperationException("Method not decompiled: id.icapps.savera.devices.galaxy_buds.GalaxyBudsSettingsCustomizer.AnonymousClass2.onPreferenceChange(androidx.preference.Preference, java.lang.Object):boolean");
                }
            });
        }
        if (pref_galaxy_buds_2_noise_control != null) {
            switch (pref_galaxy_buds_2_noise_control_value.hashCode()) {
                case 48:
                    if (pref_galaxy_buds_2_noise_control_value.equals("0")) {
                        c3 = 0;
                        break;
                    }
                    c3 = 65535;
                    break;
                case 49:
                    if (pref_galaxy_buds_2_noise_control_value.equals(MiBandConst.MI_1)) {
                        c3 = 1;
                        break;
                    }
                    c3 = 65535;
                    break;
                case 50:
                    if (pref_galaxy_buds_2_noise_control_value.equals("2")) {
                        c3 = 2;
                        break;
                    }
                    c3 = 65535;
                    break;
                default:
                    c3 = 65535;
                    break;
            }
            switch (c3) {
                case 0:
                case 1:
                    pref_galaxy_buds_ambient_volume.setEnabled(false);
                    break;
                case 2:
                    pref_galaxy_buds_ambient_volume.setEnabled(true);
                    break;
            }
            pref_galaxy_buds_2_noise_control.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: id.icapps.savera.devices.galaxy_buds.GalaxyBudsSettingsCustomizer.3
                /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
                /* JADX WARN: Code restructure failed: missing block: B:9:0x0044, code lost:
                
                    return true;
                 */
                @Override // androidx.preference.Preference.OnPreferenceChangeListener
                /*
                    Code decompiled incorrectly, please refer to instructions dump.
                    To view partially-correct add '--show-bad-code' argument
                */
                public boolean onPreferenceChange(androidx.preference.Preference r5, java.lang.Object r6) {
                    /*
                        r4 = this;
                        id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsHandler r0 = r2
                        java.lang.String r1 = "pref_galaxy_buds_2_noise_control"
                        r0.notifyPreferenceChanged(r1)
                        java.lang.String r0 = r6.toString()
                        int r1 = r0.hashCode()
                        r2 = 0
                        r3 = 1
                        switch(r1) {
                            case 48: goto L29;
                            case 49: goto L1f;
                            case 50: goto L15;
                            default: goto L14;
                        }
                    L14:
                        goto L33
                    L15:
                        java.lang.String r1 = "2"
                        boolean r0 = r0.equals(r1)
                        if (r0 == 0) goto L14
                        r0 = 2
                        goto L34
                    L1f:
                        java.lang.String r1 = "1"
                        boolean r0 = r0.equals(r1)
                        if (r0 == 0) goto L14
                        r0 = 1
                        goto L34
                    L29:
                        java.lang.String r1 = "0"
                        boolean r0 = r0.equals(r1)
                        if (r0 == 0) goto L14
                        r0 = 0
                        goto L34
                    L33:
                        r0 = -1
                    L34:
                        switch(r0) {
                            case 0: goto L3e;
                            case 1: goto L3e;
                            case 2: goto L38;
                            default: goto L37;
                        }
                    L37:
                        goto L44
                    L38:
                        androidx.preference.Preference r0 = r3
                        r0.setEnabled(r3)
                        goto L44
                    L3e:
                        androidx.preference.Preference r0 = r3
                        r0.setEnabled(r2)
                    L44:
                        return r3
                    */
                    throw new UnsupportedOperationException("Method not decompiled: id.icapps.savera.devices.galaxy_buds.GalaxyBudsSettingsCustomizer.AnonymousClass3.onPreferenceChange(androidx.preference.Preference, java.lang.Object):boolean");
                }
            });
        }
        Preference pref_galaxy_buds_touch_right = handler.findPreference(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_RIGHT);
        String pref_galaxy_buds_touch_right_value = prefs.getString(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_RIGHT, MiBandConst.MI_1);
        final Preference pref_galaxy_buds_touch_right_switch = handler.findPreference(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_RIGHT_SWITCH);
        if (pref_galaxy_buds_touch_right != null) {
            switch (pref_galaxy_buds_touch_right_value.hashCode()) {
                case 50:
                    if (pref_galaxy_buds_touch_right_value.equals("2")) {
                        c2 = 0;
                        break;
                    }
                default:
                    c2 = 65535;
                    break;
            }
            switch (c2) {
                case 0:
                    pref_galaxy_buds_touch_right_switch.setEnabled(true);
                    break;
                default:
                    pref_galaxy_buds_touch_right_switch.setEnabled(false);
                    break;
            }
            pref_galaxy_buds_touch_right.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: id.icapps.savera.devices.galaxy_buds.GalaxyBudsSettingsCustomizer.4
                @Override // androidx.preference.Preference.OnPreferenceChangeListener
                public boolean onPreferenceChange(Preference preference, Object newVal) {
                    char c5;
                    handler.notifyPreferenceChanged(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_RIGHT);
                    String obj = newVal.toString();
                    switch (obj.hashCode()) {
                        case 50:
                            if (obj.equals("2")) {
                                c5 = 0;
                                break;
                            }
                        default:
                            c5 = 65535;
                            break;
                    }
                    switch (c5) {
                        case 0:
                            pref_galaxy_buds_touch_right_switch.setEnabled(true);
                            return true;
                        default:
                            pref_galaxy_buds_touch_right_switch.setEnabled(false);
                            return true;
                    }
                }
            });
        }
        Preference pref_galaxy_buds_touch_left = handler.findPreference(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_LEFT);
        String pref_galaxy_buds_touch_left_value = prefs.getString(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_LEFT, MiBandConst.MI_1);
        final Preference pref_galaxy_buds_touch_left_switch = handler.findPreference(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_LEFT_SWITCH);
        if (pref_galaxy_buds_touch_left != null) {
            switch (pref_galaxy_buds_touch_left_value.hashCode()) {
                case 50:
                    if (pref_galaxy_buds_touch_left_value.equals("2")) {
                        c = 0;
                        break;
                    }
                default:
                    c = 65535;
                    break;
            }
            switch (c) {
                case 0:
                    pref_galaxy_buds_touch_left_switch.setEnabled(true);
                    break;
                default:
                    pref_galaxy_buds_touch_left_switch.setEnabled(false);
                    break;
            }
            pref_galaxy_buds_touch_left.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: id.icapps.savera.devices.galaxy_buds.GalaxyBudsSettingsCustomizer.5
                @Override // androidx.preference.Preference.OnPreferenceChangeListener
                public boolean onPreferenceChange(Preference preference, Object newVal) {
                    char c5;
                    handler.notifyPreferenceChanged(DeviceSettingsPreferenceConst.PREF_GALAXY_BUDS_TOUCH_LEFT);
                    String obj = newVal.toString();
                    switch (obj.hashCode()) {
                        case 50:
                            if (obj.equals("2")) {
                                c5 = 0;
                                break;
                            }
                        default:
                            c5 = 65535;
                            break;
                    }
                    switch (c5) {
                        case 0:
                            pref_galaxy_buds_touch_left_switch.setEnabled(true);
                            return true;
                        default:
                            pref_galaxy_buds_touch_left_switch.setEnabled(false);
                            return true;
                    }
                }
            });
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
