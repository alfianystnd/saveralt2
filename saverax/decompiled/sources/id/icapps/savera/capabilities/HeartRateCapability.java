package id.icapps.savera.capabilities;

import android.content.Context;
import androidx.preference.ListPreference;
import androidx.preference.Preference;
import androidx.preference.SwitchPreferenceCompat;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsHandler;
import java.util.List;

/* loaded from: classes4.dex */
public class HeartRateCapability {

    /* loaded from: classes4.dex */
    public enum MeasurementInterval {
        OFF(0, C1661R.string.off),
        SMART(-1, C1661R.string.smart),
        MINUTES_1(60, C1661R.string.interval_one_minute),
        MINUTES_5(300, C1661R.string.interval_five_minutes),
        MINUTES_10(600, C1661R.string.interval_ten_minutes),
        MINUTES_15(900, C1661R.string.interval_fifteen_minutes),
        MINUTES_30(1800, C1661R.string.interval_thirty_minutes),
        MINUTES_45(2700, C1661R.string.interval_forty_five_minutes),
        HOUR_1(3600, C1661R.string.interval_one_hour);

        private final int intervalSeconds;
        private final int label;

        MeasurementInterval(int intervalSeconds, int label) {
            this.intervalSeconds = intervalSeconds;
            this.label = label;
        }

        public int getIntervalSeconds() {
            return this.intervalSeconds;
        }

        public int getLabel() {
            return this.label;
        }

        public String getLabel(Context context) {
            return context.getString(this.label);
        }
    }

    public void registerPreferences(Context context, List<MeasurementInterval> intervals, final DeviceSpecificSettingsHandler handler) {
        Preference enableHeartrateSleepSupport = handler.findPreference(DeviceSettingsPreferenceConst.PREF_HEARTRATE_USE_FOR_SLEEP_DETECTION);
        if (enableHeartrateSleepSupport != null) {
            enableHeartrateSleepSupport.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: id.icapps.savera.capabilities.HeartRateCapability.1
                @Override // androidx.preference.Preference.OnPreferenceChangeListener
                public boolean onPreferenceChange(Preference preference, Object newVal) {
                    GBApplication.deviceService(handler.getDevice()).onEnableHeartRateSleepSupport(Boolean.TRUE.equals(newVal));
                    return true;
                }
            });
        }
        handler.addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_HEARTRATE_ALERT_ACTIVE_HIGH_THRESHOLD);
        handler.addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_HEARTRATE_ALERT_HIGH_THRESHOLD);
        handler.addPreferenceHandlerFor(DeviceSettingsPreferenceConst.PREF_HEARTRATE_ALERT_LOW_THRESHOLD);
        ListPreference heartrateMeasurementInterval = (ListPreference) handler.findPreference("heartrate_measurement_interval");
        final ListPreference heartrateAlertActiveHigh = (ListPreference) handler.findPreference(DeviceSettingsPreferenceConst.PREF_HEARTRATE_ALERT_ACTIVE_HIGH_THRESHOLD);
        final ListPreference heartrateAlertHigh = (ListPreference) handler.findPreference(DeviceSettingsPreferenceConst.PREF_HEARTRATE_ALERT_HIGH_THRESHOLD);
        final ListPreference heartrateAlertLow = (ListPreference) handler.findPreference(DeviceSettingsPreferenceConst.PREF_HEARTRATE_ALERT_LOW_THRESHOLD);
        final boolean hrAlertsNeedSmartOrOne = (heartrateAlertActiveHigh == null || heartrateAlertHigh == null || heartrateAlertLow == null || heartrateMeasurementInterval == null) ? false : true;
        if (hrAlertsNeedSmartOrOne) {
            boolean hrMonitoringIsSmartOrOne = heartrateMeasurementInterval.getValue().equals("60") || heartrateMeasurementInterval.getValue().equals("-1");
            heartrateAlertHigh.setEnabled(hrMonitoringIsSmartOrOne);
            heartrateAlertLow.setEnabled(hrMonitoringIsSmartOrOne);
            heartrateAlertActiveHigh.setEnabled(hrMonitoringIsSmartOrOne);
        }
        if (heartrateMeasurementInterval != null) {
            CharSequence[] entries = new CharSequence[intervals.size()];
            CharSequence[] values = new CharSequence[intervals.size()];
            for (int i = 0; i < intervals.size(); i++) {
                entries[i] = intervals.get(i).getLabel(context);
                values[i] = String.valueOf(intervals.get(i).getIntervalSeconds());
            }
            heartrateMeasurementInterval.setEntries(entries);
            heartrateMeasurementInterval.setEntryValues(values);
            final SwitchPreferenceCompat activityMonitoring = (SwitchPreferenceCompat) handler.findPreference(DeviceSettingsPreferenceConst.PREF_HEARTRATE_ACTIVITY_MONITORING);
            final SwitchPreferenceCompat heartrateAlertEnabled = (SwitchPreferenceCompat) handler.findPreference(DeviceSettingsPreferenceConst.PREF_HEARTRATE_ALERT_ENABLED);
            final SwitchPreferenceCompat stressMonitoring = (SwitchPreferenceCompat) handler.findPreference(DeviceSettingsPreferenceConst.PREF_HEARTRATE_STRESS_MONITORING);
            heartrateMeasurementInterval.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: id.icapps.savera.capabilities.HeartRateCapability.2
                @Override // androidx.preference.Preference.OnPreferenceChangeListener
                public boolean onPreferenceChange(Preference preference, Object newVal) {
                    GBApplication.deviceService(handler.getDevice()).onSetHeartRateMeasurementInterval(Integer.parseInt((String) newVal));
                    boolean isMeasurementIntervalEnabled = !newVal.equals("0");
                    if (activityMonitoring != null) {
                        activityMonitoring.setEnabled(isMeasurementIntervalEnabled);
                    }
                    if (heartrateAlertEnabled != null) {
                        heartrateAlertEnabled.setEnabled(isMeasurementIntervalEnabled);
                    }
                    if (hrAlertsNeedSmartOrOne) {
                        boolean hrMonitoringIsSmartOrOne2 = newVal.equals("60") || newVal.equals("-1");
                        heartrateAlertActiveHigh.setEnabled(hrMonitoringIsSmartOrOne2);
                        heartrateAlertHigh.setEnabled(hrMonitoringIsSmartOrOne2);
                        heartrateAlertLow.setEnabled(hrMonitoringIsSmartOrOne2);
                    }
                    if (stressMonitoring != null && !hrAlertsNeedSmartOrOne) {
                        stressMonitoring.setEnabled(isMeasurementIntervalEnabled);
                    }
                    return true;
                }
            });
            boolean isMeasurementIntervalEnabled = !heartrateMeasurementInterval.getValue().equals("0");
            if (activityMonitoring != null) {
                activityMonitoring.setEnabled(isMeasurementIntervalEnabled);
            }
            if (heartrateAlertEnabled != null) {
                heartrateAlertEnabled.setEnabled(isMeasurementIntervalEnabled);
            }
            if (stressMonitoring != null && !hrAlertsNeedSmartOrOne) {
                stressMonitoring.setEnabled(isMeasurementIntervalEnabled);
            }
        }
    }
}
