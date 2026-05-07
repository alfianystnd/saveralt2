package id.icapps.savera.util;

import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.SettingsActivity;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;

/* loaded from: classes3.dex */
public class FormatUtils {
    public static String getFormattedDistanceLabel(double distance) {
        double distanceFeet = 3.2808399200439453d * distance;
        String unit = GBApplication.getContext().getString(C1661R.string.distance_format_meters);
        double distanceFormatted = distance;
        if (distance > 2000.0d) {
            distanceFormatted = distance / 1000.0d;
            unit = GBApplication.getContext().getString(C1661R.string.distance_format_kilometers);
        }
        String units = GBApplication.getPrefs().getString(SettingsActivity.PREF_MEASUREMENT_SYSTEM, GBApplication.getContext().getString(C1661R.string.p_unit_metric));
        if (units.equals(GBApplication.getContext().getString(C1661R.string.p_unit_imperial))) {
            unit = GBApplication.getContext().getString(C1661R.string.distance_format_feet);
            distanceFormatted = distanceFeet;
            if (distanceFeet > 6000.0d) {
                distanceFormatted = distanceFeet * 1.89393904292956E-4d;
                unit = GBApplication.getContext().getString(C1661R.string.distance_format_miles);
            }
        }
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(GBApplication.getLanguage());
        DecimalFormat df = new DecimalFormat(unit, symbols);
        return df.format(distanceFormatted);
    }
}
