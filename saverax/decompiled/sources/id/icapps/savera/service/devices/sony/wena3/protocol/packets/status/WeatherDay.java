package id.icapps.savera.service.devices.sony.wena3.protocol.packets.status;

import id.icapps.savera.model.WeatherSpec;
import lineageos.weather.util.WeatherUtils;

/* loaded from: classes5.dex */
public class WeatherDay {
    public final Weather day;
    public final Weather night;
    public final int temperatureMaximum;
    public final int temperatureMinimum;

    public WeatherDay(Weather day, Weather night, int temperatureMaximum, int temperatureMinimum) {
        this.day = day;
        this.night = night;
        this.temperatureMaximum = (int) Math.round(WeatherUtils.celsiusToFahrenheit(temperatureMaximum - 273.15d));
        this.temperatureMinimum = (int) Math.round(WeatherUtils.celsiusToFahrenheit(temperatureMinimum - 273.15d));
    }

    public static WeatherDay fromSpec(WeatherSpec.Daily daily) {
        return new WeatherDay(Weather.fromOpenWeatherMap(daily.conditionCode), Weather.fromOpenWeatherMap(daily.conditionCode), daily.maxTemp, daily.minTemp);
    }
}
