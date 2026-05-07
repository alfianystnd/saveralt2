package id.icapps.savera.activities.workouts;

import id.icapps.savera.BuildConfig;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.SettingsActivity;
import id.icapps.savera.model.ActivitySummaryEntries;
import id.icapps.savera.util.DateTimeUtils;
import java.text.DecimalFormat;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes12.dex */
public class WorkoutValueFormatter {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) WorkoutValueFormatter.class);
    private boolean show_raw_data = false;

    /* renamed from: df */
    private final DecimalFormat f392df = new DecimalFormat("#.##");
    private final String units = GBApplication.getPrefs().getString(SettingsActivity.PREF_MEASUREMENT_SYSTEM, GBApplication.getContext().getString(C1661R.string.p_unit_metric));
    private final String UNIT_IMPERIAL = GBApplication.getContext().getString(C1661R.string.p_unit_imperial);

    public void toggleRawData() {
        this.show_raw_data = !this.show_raw_data;
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    public String formatValue(Object rawValue, String unit) {
        char c;
        if (rawValue == null) {
            return GBApplication.getContext().getString(C1661R.string.stats_empty_value);
        }
        if (ActivitySummaryEntries.UNIT_RAW_STRING.equals(unit)) {
            return String.valueOf(rawValue);
        }
        if ((rawValue instanceof CharSequence) || "string".equals(unit)) {
            try {
                return getStringResourceByName(String.valueOf(rawValue));
            } catch (Exception e) {
                LOG.error("Failed to get string resource by name for {}", rawValue);
                return String.valueOf(rawValue);
            }
        }
        if (!(rawValue instanceof Number)) {
            return String.valueOf(rawValue);
        }
        double value = ((Number) rawValue).doubleValue();
        if (!this.show_raw_data) {
            switch (unit.hashCode()) {
                case -1954120631:
                    if (unit.equals(ActivitySummaryEntries.UNIT_METERS_PER_SECOND)) {
                        c = 2;
                        break;
                    }
                    c = 65535;
                    break;
                case -1077557750:
                    if (unit.equals(ActivitySummaryEntries.UNIT_METERS)) {
                        c = 5;
                        break;
                    }
                    c = 65535;
                    break;
                case -817581395:
                    if (unit.equals(ActivitySummaryEntries.UNIT_SECONDS_PER_M)) {
                        c = 3;
                        break;
                    }
                    c = 65535;
                    break;
                case 3178:
                    if (unit.equals(ActivitySummaryEntries.UNIT_CM)) {
                        c = 1;
                        break;
                    }
                    c = 65535;
                    break;
                case 3420:
                    if (unit.equals(ActivitySummaryEntries.UNIT_KG)) {
                        c = 0;
                        break;
                    }
                    c = 65535;
                    break;
                case 424780578:
                    if (unit.equals(ActivitySummaryEntries.UNIT_SECONDS_PER_KM)) {
                        c = 4;
                        break;
                    }
                    c = 65535;
                    break;
                default:
                    c = 65535;
                    break;
            }
            switch (c) {
                case 0:
                    if (this.units.equals(this.UNIT_IMPERIAL)) {
                        value *= 2.204622507095337d;
                        unit = "lb";
                        break;
                    }
                    break;
                case 1:
                    if (this.units.equals(this.UNIT_IMPERIAL)) {
                        value *= 0.0328084d;
                        unit = "ft";
                        break;
                    }
                    break;
                case 2:
                    if (this.units.equals(this.UNIT_IMPERIAL)) {
                        value *= 2.236936d;
                        unit = "mi_h";
                        break;
                    } else {
                        value *= 3.6d;
                        unit = ActivitySummaryEntries.UNIT_KMPH;
                        break;
                    }
                case 3:
                    if (this.units.equals(this.UNIT_IMPERIAL)) {
                        value *= 26.822400000000002d;
                        unit = "minutes_mi";
                        break;
                    } else {
                        value *= 16.666666666666668d;
                        unit = "minutes_km";
                        break;
                    }
                case 4:
                    if (this.units.equals(this.UNIT_IMPERIAL)) {
                        value = (value / 60.0d) * 1.609344d;
                        unit = "minutes_mi";
                        break;
                    } else {
                        value /= 60.0d;
                        unit = "minutes_km";
                        break;
                    }
                case 5:
                    if (!this.units.equals(this.UNIT_IMPERIAL)) {
                        if (value > 2000.0d) {
                            value /= 1000.0d;
                            unit = ActivitySummaryEntries.UNIT_KILOMETERS;
                            break;
                        }
                    } else {
                        value *= 3.28084d;
                        unit = "ft";
                        if (value > 6000.0d) {
                            value *= 1.893939E-4d;
                            unit = "mi";
                            break;
                        }
                    }
                    break;
            }
        }
        if (!unit.equals(ActivitySummaryEntries.UNIT_SECONDS) || this.show_raw_data) {
            return (unit.equals("minutes_km") || unit.equals("minutes_mi")) ? String.format(Locale.getDefault(), "%d:%02d %s", Integer.valueOf((int) Math.floor(value)), Integer.valueOf((int) Math.round((value - ((int) Math.floor(value))) * 60.0d)), getStringResourceByName(unit)) : String.format("%s %s", this.f392df.format(value), getStringResourceByName(unit));
        }
        return DateTimeUtils.formatDurationHoursMinutes((long) value, TimeUnit.SECONDS);
    }

    public String getStringResourceByName(String aString) {
        int resId = GBApplication.getContext().getResources().getIdentifier(aString, "string", BuildConfig.APPLICATION_ID);
        if (resId == 0) {
            return aString;
        }
        return GBApplication.getContext().getString(resId);
    }
}
