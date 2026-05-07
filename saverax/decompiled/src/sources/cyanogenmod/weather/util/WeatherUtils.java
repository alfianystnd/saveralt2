package cyanogenmod.weather.util;

import java.text.DecimalFormat;

/* loaded from: classes19.dex */
public class WeatherUtils {
    public static double celsiusToFahrenheit(double celsius) {
        return (1.8d * celsius) + 32.0d;
    }

    public static double fahrenheitToCelsius(double fahrenheit) {
        return (fahrenheit - 32.0d) * 0.5555555555555556d;
    }

    public static String formatTemperature(double temperature, int tempUnit) {
        if (!isValidTempUnit(tempUnit)) {
            return null;
        }
        if (Double.isNaN(temperature)) {
            return "-";
        }
        DecimalFormat noDigitsFormat = new DecimalFormat("0");
        String noDigitsTemp = noDigitsFormat.format(temperature);
        if (noDigitsTemp.equals("-0")) {
            noDigitsTemp = "0";
        }
        StringBuilder formatted = new StringBuilder().append(noDigitsTemp).append("°");
        if (tempUnit == 1) {
            formatted.append("C");
        } else if (tempUnit == 2) {
            formatted.append("F");
        }
        return formatted.toString();
    }

    private static boolean isValidTempUnit(int unit) {
        switch (unit) {
            case 1:
            case 2:
                return true;
            default:
                return false;
        }
    }
}
