package id.icapps.savera.activities;

import android.os.Bundle;
import androidx.preference.ListPreference;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.devices.SleepAsAndroidFeature;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.util.C2505GB;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/* loaded from: classes5.dex */
public class SleepAsAndroidPreferencesActivity extends AbstractSettingsActivityV2 {
    @Override // id.icapps.savera.activities.AbstractSettingsActivityV2
    protected String fragmentTag() {
        return "SLEEPASANDROID_PREFERENCES_FRAGMENT";
    }

    @Override // id.icapps.savera.activities.AbstractSettingsActivityV2
    protected PreferenceFragmentCompat newFragment() {
        return new SleepAsAndroidPreferencesFragment();
    }

    /* loaded from: classes5.dex */
    public static class SleepAsAndroidPreferencesFragment extends AbstractPreferenceFragment {
        static final String FRAGMENT_TAG = "SLEEPASANDROID_PREFERENCES_FRAGMENT";

        @Override // androidx.preference.PreferenceFragmentCompat
        public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
            GBDevice device;
            setPreferencesFromResource(C1661R.xml.sleepasandroid_preferences, rootKey);
            ListPreference sleepAsAndroidSlots = (ListPreference) findPreference("sleepasandroid_alarm_slot");
            if (sleepAsAndroidSlots != null) {
                SleepAsAndroidPreferencesActivity.loadAlarmSlots(sleepAsAndroidSlots);
            }
            ListPreference sleepAsAndroidDevices = (ListPreference) findPreference("sleepasandroid_device");
            if (sleepAsAndroidDevices != null) {
                SleepAsAndroidPreferencesActivity.loadDevicesList(sleepAsAndroidDevices);
                sleepAsAndroidDevices.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: id.icapps.savera.activities.SleepAsAndroidPreferencesActivity.SleepAsAndroidPreferencesFragment.1
                    @Override // androidx.preference.Preference.OnPreferenceChangeListener
                    public boolean onPreferenceChange(Preference preference, Object newValue) {
                        GBDevice device2 = GBApplication.app().getDeviceManager().getDeviceByAddress(newValue.toString());
                        if (device2 != null) {
                            GBApplication.getPrefs().getPreferences().edit().putString("sleepasandroid_device", device2.getAddress()).apply();
                            Set<SleepAsAndroidFeature> supportedFeatures = device2.getDeviceCoordinator().getSleepAsAndroidFeatures();
                            SleepAsAndroidPreferencesFragment.this.findPreference("sleepasandroid_alarm_slot").setEnabled(supportedFeatures.contains(SleepAsAndroidFeature.ALARMS));
                            SleepAsAndroidPreferencesFragment.this.findPreference("pref_key_sleepasandroid_feat_alarms").setEnabled(supportedFeatures.contains(SleepAsAndroidFeature.ALARMS));
                            SleepAsAndroidPreferencesFragment.this.findPreference("pref_key_sleepasandroid_feat_notifications").setEnabled(supportedFeatures.contains(SleepAsAndroidFeature.NOTIFICATIONS));
                            SleepAsAndroidPreferencesFragment.this.findPreference("pref_key_sleepasandroid_feat_movement").setEnabled(supportedFeatures.contains(SleepAsAndroidFeature.ACCELEROMETER));
                            SleepAsAndroidPreferencesFragment.this.findPreference("pref_key_sleepasandroid_feat_hr").setEnabled(supportedFeatures.contains(SleepAsAndroidFeature.HEART_RATE));
                            SleepAsAndroidPreferencesFragment.this.findPreference("pref_key_sleepasandroid_feat_oximetry").setEnabled(supportedFeatures.contains(SleepAsAndroidFeature.OXIMETRY));
                            SleepAsAndroidPreferencesFragment.this.findPreference("pref_key_sleepasandroid_feat_spo2").setEnabled(supportedFeatures.contains(SleepAsAndroidFeature.SPO2));
                            ListPreference alarmSlots = (ListPreference) SleepAsAndroidPreferencesFragment.this.findPreference("sleepasandroid_alarm_slot");
                            if (alarmSlots != null) {
                                SleepAsAndroidPreferencesActivity.loadAlarmSlots(alarmSlots);
                                if (alarmSlots.getEntries().length > 0) {
                                    alarmSlots.setValueIndex(0);
                                    C2505GB.toast(SleepAsAndroidPreferencesFragment.this.getString(C1661R.string.alarm_slot_reset), 0, 2);
                                }
                            }
                        }
                        return false;
                    }
                });
            }
            String defaultDeviceAddr = GBApplication.getPrefs().getString("sleepasandroid_device", "");
            if (!defaultDeviceAddr.isEmpty() && (device = GBApplication.app().getDeviceManager().getDeviceByAddress(defaultDeviceAddr)) != null) {
                Set<SleepAsAndroidFeature> supportedFeatures = device.getDeviceCoordinator().getSleepAsAndroidFeatures();
                findPreference("sleepasandroid_alarm_slot").setEnabled(supportedFeatures.contains(SleepAsAndroidFeature.ALARMS));
                findPreference("pref_key_sleepasandroid_feat_alarms").setEnabled(supportedFeatures.contains(SleepAsAndroidFeature.ALARMS));
                findPreference("pref_key_sleepasandroid_feat_notifications").setEnabled(supportedFeatures.contains(SleepAsAndroidFeature.NOTIFICATIONS));
                findPreference("pref_key_sleepasandroid_feat_movement").setEnabled(supportedFeatures.contains(SleepAsAndroidFeature.ACCELEROMETER));
                findPreference("pref_key_sleepasandroid_feat_hr").setEnabled(supportedFeatures.contains(SleepAsAndroidFeature.HEART_RATE));
                findPreference("pref_key_sleepasandroid_feat_oximetry").setEnabled(supportedFeatures.contains(SleepAsAndroidFeature.OXIMETRY));
                findPreference("pref_key_sleepasandroid_feat_spo2").setEnabled(supportedFeatures.contains(SleepAsAndroidFeature.SPO2));
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void loadAlarmSlots(ListPreference sleepAsAndroidSlots) {
        GBDevice device;
        int maxAlarmSlots;
        if (sleepAsAndroidSlots != null) {
            String defaultDeviceAddr = GBApplication.getPrefs().getString("sleepasandroid_device", "");
            if (!defaultDeviceAddr.isEmpty() && (device = GBApplication.app().getDeviceManager().getDeviceByAddress(defaultDeviceAddr)) != null && (maxAlarmSlots = device.getDeviceCoordinator().getAlarmSlotCount(device)) > 0) {
                List<String> alarmSlots = new ArrayList<>();
                int reservedAlarmSlots = GBApplication.getPrefs().getInt(DeviceSettingsPreferenceConst.PREF_RESERVER_ALARMS_CALENDAR, 0);
                for (int i = reservedAlarmSlots + 1; i < maxAlarmSlots; i++) {
                    alarmSlots.add(String.valueOf(i));
                }
                sleepAsAndroidSlots.setEntryValues((CharSequence[]) alarmSlots.toArray(new String[0]));
                sleepAsAndroidSlots.setEntries((CharSequence[]) alarmSlots.toArray(new String[0]));
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void loadDevicesList(ListPreference sleepAsAndroidDevices) {
        List<GBDevice> devices = GBApplication.app().getDeviceManager().getDevices();
        List<String> deviceMACs = new ArrayList<>();
        List<String> deviceNames = new ArrayList<>();
        for (GBDevice dev : devices) {
            if (dev.getDeviceCoordinator().supportsSleepAsAndroid()) {
                deviceMACs.add(dev.getAddress());
                deviceNames.add(dev.getAliasOrName());
            }
        }
        sleepAsAndroidDevices.setEntryValues((CharSequence[]) deviceMACs.toArray(new String[0]));
        sleepAsAndroidDevices.setEntries((CharSequence[]) deviceNames.toArray(new String[0]));
    }
}
