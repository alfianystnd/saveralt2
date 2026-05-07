package id.icapps.savera.activities.devicesettings;

import androidx.preference.PreferenceFragmentCompat;
import id.icapps.savera.activities.AbstractSettingsActivityV2;
import id.icapps.savera.impl.GBDevice;

/* loaded from: classes7.dex */
public class DeviceSettingsActivity extends AbstractSettingsActivityV2 {
    public static final String MENU_ENTRY_POINT = "MENU_ENTRY_POINT";

    /* loaded from: classes7.dex */
    public enum MENU_ENTRY_POINTS {
        DEVICE_SETTINGS,
        AUTH_SETTINGS,
        APPLICATION_SETTINGS
    }

    @Override // id.icapps.savera.activities.AbstractSettingsActivityV2
    protected String fragmentTag() {
        return "DEVICE_SPECIFIC_SETTINGS_FRAGMENT";
    }

    @Override // id.icapps.savera.activities.AbstractSettingsActivityV2
    protected PreferenceFragmentCompat newFragment() {
        GBDevice device = (GBDevice) getIntent().getParcelableExtra(GBDevice.EXTRA_DEVICE);
        MENU_ENTRY_POINTS menu_entry = (MENU_ENTRY_POINTS) getIntent().getSerializableExtra(MENU_ENTRY_POINT);
        return DeviceSpecificSettingsFragment.newInstance(device, menu_entry);
    }
}
